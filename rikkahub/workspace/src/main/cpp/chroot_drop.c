// AIStack chroot drop-priv helper (WORKSPACE-DESIGN.md, "Seed trust").
//
// Shipped in the APK as libchroot_drop.so (an executable target named lib*.so so AGP
// packages it beside the other native libs), installed root-owned 0700 beside the wrapper
// (/data/local/linux/chroot-drop) and executed by the wrapper as root. It is the only
// executable the wrapper runs as root: it chroots into the jail root, drops supplementary
// groups, gid/uid, the capability bounding set and every capability, sets no_new_privs,
// optionally transitions the process into the app's SELinux context (the "untrusted_app
// transition", WORKSPACE-DESIGN.md) by writing it to the bound attr file /.attr/current,
// and execs the jail program with a minimal environment. Nothing from the seeded rootfs
// ever runs as root, and the rootfs needs no setpriv.
//
// Errors print with the wrapper's "chroot-run:" prefix and exit 125, so the app treats a
// failed helper like any wrapper rejection (PRoot fallback, logged in WorkspaceChroot).
//
// Usage: chroot-drop <root> <uid> <gid> <context|-> <program> [args...]

#include <errno.h>
#include <fcntl.h>
#include <grp.h>
#include <stdint.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/capability.h>
#include <sys/prctl.h>
#include <unistd.h>

#ifndef PR_SET_NO_NEW_PRIVS
#define PR_SET_NO_NEW_PRIVS 38
#endif
#ifndef PR_CAPBSET_DROP
#define PR_CAPBSET_DROP 24
#endif
#ifndef PR_CAP_AMBIENT
#define PR_CAP_AMBIENT 47
#endif
#ifndef PR_CAP_AMBIENT_CLEAR_ALL
#define PR_CAP_AMBIENT_CLEAR_ALL 4
#endif

#define HELPER_EXIT 125

static int fail(const char *step) {
    fprintf(stderr, "chroot-run: drop helper: %s: %s\n", step, strerror(errno));
    return HELPER_EXIT;
}

static int parse_id(const char *text, long *out) {
    char *end = NULL;
    errno = 0;
    long value = strtol(text, &end, 10);
    if (errno != 0 || end == text || *end != '\0' || value < 1 || value > 65535) return -1;
    *out = value;
    return 0;
}

// The wrapper has already validated the context; check the shape again here: an app-domain
// context u:r:untrusted_app[_NN]:s0[:cNN,cNN,...] and nothing that could confuse anything
// downstream (the string is only written to /.attr/current).
static int valid_context(const char *ctx) {
    if (strncmp(ctx, "u:r:untrusted_app", 17) != 0) return 0;
    size_t n = strlen(ctx);
    if (n == 0 || n > 80) return 0;
    for (size_t i = 0; i < n; i++) {
        char c = ctx[i];
        int ok = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') ||
                 c == '_' || c == ':' || c == ',';
        if (!ok) return 0;
    }
    return 1;
}

int main(int argc, char **argv) {
    if (argc < 6) {
        fprintf(stderr, "chroot-run: drop helper: usage: chroot-drop <root> <uid> <gid> <context|-> <program> [args...]\n");
        return HELPER_EXIT;
    }
    const char *root = argv[1];
    if (strncmp(root, "/data/local/linux/", 18) != 0 || strstr(root, "..") != NULL) {
        fprintf(stderr, "chroot-run: drop helper: root rejected: %s\n", root);
        return HELPER_EXIT;
    }
    long uid = 0;
    long gid = 0;
    if (parse_id(argv[2], &uid) != 0 || parse_id(argv[3], &gid) != 0) {
        fprintf(stderr, "chroot-run: drop helper: bad uid/gid\n");
        return HELPER_EXIT;
    }
    const char *ctx = argv[4];
    if (strcmp(ctx, "-") != 0 && !valid_context(ctx)) {
        fprintf(stderr, "chroot-run: drop helper: context rejected: %s\n", ctx);
        return HELPER_EXIT;
    }
    if (argv[5][0] != '/') {
        fprintf(stderr, "chroot-run: drop helper: program must be an absolute path: %s\n", argv[5]);
        return HELPER_EXIT;
    }

    if (chroot(root) != 0) return fail("chroot");
    if (chdir("/") != 0) return fail("chdir");

    // Bounding set first (needs CAP_SETPCAP). Best effort: the profile no longer grants
    // CAP_SETPCAP, and with setresuid below clearing permitted/effective/ambient and
    // no_new_privs set the bounding set cannot gain anything on execve. Capabilities above
    // the kernel's last cap report EINVAL.
    for (int cap = 0; cap <= 63; cap++) {
        if (prctl(PR_CAPBSET_DROP, cap, 0, 0, 0) != 0 && errno != EINVAL && errno != EPERM) {
            return fail("PR_CAPBSET_DROP");
        }
    }

    if (prctl(PR_CAP_AMBIENT, PR_CAP_AMBIENT_CLEAR_ALL, 0, 0, 0) != 0 && errno != EINVAL) {
        return fail("PR_CAP_AMBIENT");
    }
    if (setgroups(0, NULL) != 0) return fail("setgroups");
    if (setresgid((gid_t) gid, (gid_t) gid, (gid_t) gid) != 0) return fail("setresgid");
    if (setresuid((uid_t) uid, (uid_t) uid, (uid_t) uid) != 0) return fail("setresuid");

    // Changing euid from 0 to nonzero clears permitted/effective/ambient; clear the
    // inheritable set too. Dropping capabilities is always allowed.
    struct __user_cap_header_struct header;
    struct __user_cap_data_struct data[2];
    memset(&header, 0, sizeof(header));
    memset(data, 0, sizeof(data));
    header.version = _LINUX_CAPABILITY_VERSION_3;
    if (capset(&header, data) != 0) return fail("capset");

    if (prctl(PR_SET_NO_NEW_PRIVS, 1, 0, 0, 0) != 0) return fail("PR_SET_NO_NEW_PRIVS");

    // The untrusted_app transition: /.attr is the wrapper's bind of /proc/<this pid>/attr,
    // and this process is the one that execs the jail program (same pid, same task), so a
    // fresh open and write here transitions the task itself. The kernel refuses the write
    // when the opener's mm is not the writer's, which is why the write is here and not in
    // the wrapper. A failed write is fatal: the program never runs in the ksu domain.
    if (strcmp(ctx, "-") != 0) {
        int fd = open("/.attr/current", O_WRONLY | O_CLOEXEC);
        if (fd < 0) return fail("open /.attr/current");
        size_t len = strlen(ctx);
        if (write(fd, ctx, len) != (ssize_t) len) {
            close(fd);
            return fail("write /.attr/current");
        }
        if (close(fd) != 0) return fail("close /.attr/current");
    }

    static char *const env[] = {
        "PATH=/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin",
        NULL,
    };
    execve(argv[5], &argv[5], env);
    return fail("execve");
}
