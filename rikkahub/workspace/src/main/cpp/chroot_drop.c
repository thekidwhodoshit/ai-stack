// AIStack chroot drop-priv helper (WORKSPACE-DESIGN.md, "Seed trust" and the hardening
// queue).
//
// Shipped in the APK as libchroot_drop.so (an executable target named lib*.so so AGP
// packages it beside the other native libs), installed root-owned 0700 beside the wrapper
// (/data/local/linux/chroot-drop) and executed by the wrapper as root. It is the only
// executable the wrapper runs as root: it chroots into the jail root, drops supplementary
// groups, gid/uid and every capability, sets no_new_privs, optionally transitions the
// process into the app's SELinux context (the "untrusted_app transition") by writing it to
// the bound attr file /.attr/current, installs a seccomp blocklist and conservative
// rlimits, and execs the jail program with a minimal environment. Nothing from the seeded
// rootfs ever runs as root, and the rootfs needs no setpriv.
//
// Errors print with the wrapper's "chroot-run:" prefix and exit 125, so the app treats a
// failed helper like any wrapper rejection (PRoot fallback, logged in WorkspaceChroot).
//
// Usage: chroot-drop <root> <uid> <gid> <context|-> <program> [args...]

#include <errno.h>
#include <fcntl.h>
#include <grp.h>
#include <linux/audit.h>
#include <linux/filter.h>
#include <linux/seccomp.h>
#include <stddef.h>
#include <stdint.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/capability.h>
#include <sys/prctl.h>
#include <sys/resource.h>
#include <sys/socket.h>
#include <sys/syscall.h>
#include <unistd.h>

#ifndef PR_SET_NO_NEW_PRIVS
#define PR_SET_NO_NEW_PRIVS 38
#endif
#ifndef PR_CAP_AMBIENT
#define PR_CAP_AMBIENT 47
#endif
#ifndef PR_CAP_AMBIENT_CLEAR_ALL
#define PR_CAP_AMBIENT_CLEAR_ALL 4
#endif

#define HELPER_EXIT 125

#if defined(__aarch64__)
#define HELPER_AUDIT_ARCH AUDIT_ARCH_AARCH64
#elif defined(__x86_64__)
#define HELPER_AUDIT_ARCH AUDIT_ARCH_X86_64
#elif defined(__arm__)
#define HELPER_AUDIT_ARCH AUDIT_ARCH_ARM
#elif defined(__i386__)
#define HELPER_AUDIT_ARCH AUDIT_ARCH_I386
#else
#error "chroot-drop: unsupported architecture"
#endif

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

static struct sock_filter filter[512];
static int filter_len;

static void emit(struct sock_filter insn) {
    if (filter_len < (int) (sizeof(filter) / sizeof(filter[0]))) filter[filter_len++] = insn;
}

#define EMIT_STMT(code, k) emit((struct sock_filter) BPF_STMT((code), (k)))
#define EMIT_JUMP(code, k, jt, jf) emit((struct sock_filter) BPF_JUMP((code), (k), (jt), (jf)))
#define DENY_RETURN() \
    EMIT_STMT(BPF_RET | BPF_K, SECCOMP_RET_ERRNO | (EPERM & SECCOMP_RET_DATA))
#define DENY_SYSCALL(nr) \
    do { \
        EMIT_JUMP(BPF_JMP | BPF_JEQ | BPF_K, (nr), 0, 1); \
        DENY_RETURN(); \
    } while (0)

// A seccomp blocklist for the jail process: the kernel attack surface an AI agent's shell
// has no business touching (io_uring, eBPF, userfaultfd, perf, ptrace, process_vm, keyctl,
// the mount and namespace API, module loading, kexec, reboot, handle opens, chroot, the
// uid/gid/capability setters) plus socket() with AF_ALG / AF_PACKET / AF_VSOCK. Network
// (AF_INET/INET6/UNIX/NETLINK), fork/exec and everything else stay allowed. no_new_privs is
// already set, so installing the filter needs no capability.
static int install_seccomp(void) {
    filter_len = 0;
    EMIT_STMT(BPF_LD | BPF_W | BPF_ABS, offsetof(struct seccomp_data, arch));
    EMIT_JUMP(BPF_JMP | BPF_JEQ | BPF_K, HELPER_AUDIT_ARCH, 1, 0);
    EMIT_STMT(BPF_RET | BPF_K, SECCOMP_RET_KILL_PROCESS);
    EMIT_STMT(BPF_LD | BPF_W | BPF_ABS, offsetof(struct seccomp_data, nr));
#if defined(__x86_64__)
    // The x32 ABI shares AUDIT_ARCH_X86_64 with a syscall-number bit set; refuse it.
    EMIT_JUMP(BPF_JMP | BPF_JGE | BPF_K, 0x40000000, 0, 1);
    DENY_RETURN();
#endif
    // socket(2) with a blocked address family (args[0]).
#ifdef __NR_socket
    {
        int jump = filter_len;
        EMIT_JUMP(BPF_JMP | BPF_JEQ | BPF_K, __NR_socket, 0, 0);
        EMIT_STMT(BPF_LD | BPF_W | BPF_ABS, offsetof(struct seccomp_data, args[0]));
#ifdef AF_ALG
        EMIT_JUMP(BPF_JMP | BPF_JEQ | BPF_K, AF_ALG, 0, 1);
        DENY_RETURN();
#endif
#ifdef AF_PACKET
        EMIT_JUMP(BPF_JMP | BPF_JEQ | BPF_K, AF_PACKET, 0, 1);
        DENY_RETURN();
#endif
#ifdef AF_VSOCK
        EMIT_JUMP(BPF_JMP | BPF_JEQ | BPF_K, AF_VSOCK, 0, 1);
        DENY_RETURN();
#endif
        EMIT_STMT(BPF_LD | BPF_W | BPF_ABS, offsetof(struct seccomp_data, nr));
        filter[jump].jf = (unsigned char) (filter_len - jump - 1);
    }
#endif
#ifdef __NR_io_uring_setup
    DENY_SYSCALL(__NR_io_uring_setup);
#endif
#ifdef __NR_io_uring_enter
    DENY_SYSCALL(__NR_io_uring_enter);
#endif
#ifdef __NR_io_uring_register
    DENY_SYSCALL(__NR_io_uring_register);
#endif
#ifdef __NR_bpf
    DENY_SYSCALL(__NR_bpf);
#endif
#ifdef __NR_userfaultfd
    DENY_SYSCALL(__NR_userfaultfd);
#endif
#ifdef __NR_perf_event_open
    DENY_SYSCALL(__NR_perf_event_open);
#endif
#ifdef __NR_ptrace
    DENY_SYSCALL(__NR_ptrace);
#endif
#ifdef __NR_process_vm_readv
    DENY_SYSCALL(__NR_process_vm_readv);
#endif
#ifdef __NR_process_vm_writev
    DENY_SYSCALL(__NR_process_vm_writev);
#endif
#ifdef __NR_kcmp
    DENY_SYSCALL(__NR_kcmp);
#endif
#ifdef __NR_keyctl
    DENY_SYSCALL(__NR_keyctl);
#endif
#ifdef __NR_add_key
    DENY_SYSCALL(__NR_add_key);
#endif
#ifdef __NR_request_key
    DENY_SYSCALL(__NR_request_key);
#endif
#ifdef __NR_personality
    DENY_SYSCALL(__NR_personality);
#endif
#ifdef __NR_unshare
    DENY_SYSCALL(__NR_unshare);
#endif
#ifdef __NR_setns
    DENY_SYSCALL(__NR_setns);
#endif
#ifdef __NR_mount
    DENY_SYSCALL(__NR_mount);
#endif
#ifdef __NR_umount2
    DENY_SYSCALL(__NR_umount2);
#endif
#ifdef __NR_pivot_root
    DENY_SYSCALL(__NR_pivot_root);
#endif
#ifdef __NR_fsopen
    DENY_SYSCALL(__NR_fsopen);
#endif
#ifdef __NR_fsconfig
    DENY_SYSCALL(__NR_fsconfig);
#endif
#ifdef __NR_fsmount
    DENY_SYSCALL(__NR_fsmount);
#endif
#ifdef __NR_fspick
    DENY_SYSCALL(__NR_fspick);
#endif
#ifdef __NR_move_mount
    DENY_SYSCALL(__NR_move_mount);
#endif
#ifdef __NR_open_tree
    DENY_SYSCALL(__NR_open_tree);
#endif
#ifdef __NR_init_module
    DENY_SYSCALL(__NR_init_module);
#endif
#ifdef __NR_finit_module
    DENY_SYSCALL(__NR_finit_module);
#endif
#ifdef __NR_delete_module
    DENY_SYSCALL(__NR_delete_module);
#endif
#ifdef __NR_kexec_load
    DENY_SYSCALL(__NR_kexec_load);
#endif
#ifdef __NR_kexec_file_load
    DENY_SYSCALL(__NR_kexec_file_load);
#endif
#ifdef __NR_reboot
    DENY_SYSCALL(__NR_reboot);
#endif
#ifdef __NR_swapon
    DENY_SYSCALL(__NR_swapon);
#endif
#ifdef __NR_swapoff
    DENY_SYSCALL(__NR_swapoff);
#endif
#ifdef __NR_open_by_handle_at
    DENY_SYSCALL(__NR_open_by_handle_at);
#endif
#ifdef __NR_name_to_handle_at
    DENY_SYSCALL(__NR_name_to_handle_at);
#endif
#ifdef __NR_chroot
    DENY_SYSCALL(__NR_chroot);
#endif
#ifdef __NR_setuid
    DENY_SYSCALL(__NR_setuid);
#endif
#ifdef __NR_setreuid
    DENY_SYSCALL(__NR_setreuid);
#endif
#ifdef __NR_setresuid
    DENY_SYSCALL(__NR_setresuid);
#endif
#ifdef __NR_setgid
    DENY_SYSCALL(__NR_setgid);
#endif
#ifdef __NR_setregid
    DENY_SYSCALL(__NR_setregid);
#endif
#ifdef __NR_setresgid
    DENY_SYSCALL(__NR_setresgid);
#endif
#ifdef __NR_setgroups
    DENY_SYSCALL(__NR_setgroups);
#endif
#ifdef __NR_capset
    DENY_SYSCALL(__NR_capset);
#endif
#ifdef __NR_syslog
    DENY_SYSCALL(__NR_syslog);
#endif
    EMIT_STMT(BPF_RET | BPF_K, SECCOMP_RET_ALLOW);

    struct sock_fprog prog;
    prog.len = (unsigned short) filter_len;
    prog.filter = filter;
    if (prctl(PR_SET_SECCOMP, SECCOMP_MODE_FILTER, &prog, 0, 0) != 0) {
        return fail("PR_SET_SECCOMP");
    }
    return 0;
}

// Conservative rlimits for the jail: no core dumps, no locked memory, a single-file size
// cap so one runaway write cannot fill /data, and a fd cap. RLIMIT_NPROC is left alone (it
// is accounted per real UID and would throttle the app's own threads); CPU time is left
// alone (long builds are legitimate).
static void apply_rlimits(void) {
    struct rlimit rl;
    rl.rlim_cur = rl.rlim_max = 0;
    (void) setrlimit(RLIMIT_CORE, &rl);
    rl.rlim_cur = rl.rlim_max = 0;
    (void) setrlimit(RLIMIT_MEMLOCK, &rl);
    rl.rlim_cur = rl.rlim_max = (rlim_t) 8ULL * 1024 * 1024 * 1024;
    (void) setrlimit(RLIMIT_FSIZE, &rl);
    rl.rlim_cur = rl.rlim_max = 4096;
    (void) setrlimit(RLIMIT_NOFILE, &rl);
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

    // Ambient caps cleared; the bounding-set drop of the 683 helper is gone: the profile no
    // longer grants CAP_SETPCAP, and after setresuid the kernel clears
    // permitted/effective/ambient while no_new_privs blocks any gain on execve anyway.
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

    // After the transition (the write needs none of the blocked syscalls): seccomp and
    // rlimits, then the program.
    if (install_seccomp() != 0) return HELPER_EXIT;
    apply_rlimits();

    static char *const env[] = {
        "PATH=/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin",
        NULL,
    };
    execve(argv[5], &argv[5], env);
    return fail("execve");
}
