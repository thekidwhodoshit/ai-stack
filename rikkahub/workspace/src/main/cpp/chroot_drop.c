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
// It also carries the wrapper's MODE=kill / MODE=reap signal modes natively (--kill / --reap,
// hardening queue item 2): the same drop to the jailed uid, then the helper itself walks
// /proc and signals the pid tree - no seeded-tree /bin/sh runs in the ksu domain.
//
// And it gives one wrapper call its own mount namespace (--mountns <program>, hardening queue
// item 3): unshare(CLONE_NEWNS) and make every mount private, then exec the wrapper again in
// it - the wrapper's binds live in that namespace only and vanish with the call.
//
// After the untrusted_app transition write it detaches the /.attr bind (hardening queue item
// 4): a guard forked before the privilege drop (still root with the profile caps) umounts
// /.attr in the call's mount namespace as soon as the parent reports the write, so the jail
// never sees /proc/<pid>/attr mounted. Best effort - a refused umount leaves the bind for the
// wrapper's own cleanup, as before.
//
// Errors print with the wrapper's "chroot-run:" prefix and exit 125, so the app treats a
// failed helper like any wrapper rejection (PRoot fallback, logged in WorkspaceChroot).
//
// Usage: chroot-drop <root> <uid> <gid> <context|-> <program> [args...]
//        chroot-drop <root> <uid> <gid> - --kill <pid> [pid...]
//        chroot-drop <root> <uid> <gid> - --reap
//        chroot-drop --mountns /data/local/linux/<program> [args...]

#include <dirent.h>
#include <errno.h>
#include <fcntl.h>
#include <grp.h>
#include <linux/audit.h>
#include <linux/filter.h>
#include <linux/seccomp.h>
#include <signal.h>
#include <stddef.h>
#include <stdint.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/capability.h>
#include <sys/mount.h>
#include <sys/prctl.h>
#include <sys/resource.h>
#include <sys/socket.h>
#include <sys/syscall.h>
#include <sys/wait.h>
#include <time.h>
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
// CLONE_NEWNS comes from <sched.h> only with _GNU_SOURCE; the --mountns mode calls unshare
// through syscall(2) (the NDK headers do not declare unshare() without it either).
#ifndef CLONE_NEWNS
#define CLONE_NEWNS 0x00020000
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

// Native --kill / --reap (hardening queue item 2). The wrapper's MODE=kill / MODE=reap used
// to exec /bin/sh /act.sh out of the seeded rootfs - a dash and libc copied from the
// workspace's PRoot rootfs, running in the ksu domain (context -). The helper does the same
// work itself now: as the dropped uid it can read /proc/<pid>/stat and /proc/<pid>/root of
// the jailed processes (same uid), expands the PPid tree (--kill <pid>...) or picks every
// process rooted under WS_ROOT_PREFIX (--reap), then sends TERM, waits half a second and
// sends KILL. No seeded-tree binary runs in the ksu domain. No chroot either: the only
// paths opened here are under /proc (the wrapper runs us in the host namespace). Best effort
// like the script was - a pid that vanished or refuses the signal is skipped; exit is 0.

#define WS_ROOT_PREFIX "/data/local/linux/ws/"
#define MAX_TREE 4096
#define MAX_PID 4194304

static pid_t tree[MAX_TREE];
static int tree_len;

static int tree_has(pid_t pid) {
    for (int i = 0; i < tree_len; i++) {
        if (tree[i] == pid) return 1;
    }
    return 0;
}

static void tree_add(pid_t pid) {
    if (tree_len < MAX_TREE && !tree_has(pid)) tree[tree_len++] = pid;
}

static int parse_pid(const char *text, pid_t *out) {
    char *end = NULL;
    errno = 0;
    long value = strtol(text, &end, 10);
    if (errno != 0 || end == text || *end != '\0' || value < 1 || value > MAX_PID) return -1;
    *out = (pid_t) value;
    return 0;
}

static int numeric_name(const char *name) {
    if (*name == '\0') return 0;
    for (const char *p = name; *p; p++) {
        if (*p < '0' || *p > '9') return 0;
    }
    return 1;
}

// /proc/<pid>/stat is "pid (comm) state ppid ..." and comm may hold spaces or parens, so the
// fields are read from after the last ')'.
static int read_ppid(pid_t pid, pid_t *out) {
    char path[64];
    snprintf(path, sizeof(path), "/proc/%d/stat", (int) pid);
    int fd = open(path, O_RDONLY | O_CLOEXEC);
    if (fd < 0) return -1;
    char buf[1024];
    ssize_t n = read(fd, buf, sizeof(buf) - 1);
    close(fd);
    if (n <= 0) return -1;
    buf[n] = '\0';
    char *rp = strrchr(buf, ')');
    if (rp == NULL) return -1;
    char state = 0;
    long ppid = 0;
    if (sscanf(rp + 1, " %c %ld", &state, &ppid) != 2) return -1;
    if (ppid < 0 || ppid > MAX_PID) return -1;
    *out = (pid_t) ppid;
    return 0;
}

// The roots themselves plus every process that is (transitively) a child of one of them.
static int build_tree(const pid_t *roots, int nroots) {
    tree_len = 0;
    for (int i = 0; i < nroots; i++) tree_add(roots[i]);
    DIR *proc = opendir("/proc");
    if (proc == NULL) return -1;
    for (;;) {
        int changed = 0;
        rewinddir(proc);
        struct dirent *de;
        while ((de = readdir(proc)) != NULL) {
            if (!numeric_name(de->d_name)) continue;
            pid_t pid = 0;
            if (parse_pid(de->d_name, &pid) != 0 || tree_has(pid)) continue;
            pid_t ppid = 0;
            if (read_ppid(pid, &ppid) != 0 || !tree_has(ppid)) continue;
            tree_add(pid);
            changed = 1;
        }
        if (!changed || tree_len >= MAX_TREE) break;
    }
    closedir(proc);
    return 0;
}

// Every process whose /proc/<pid>/root resolves under the jail's workspace rootfs tree
// (/data/local/linux/ws/<root>/ - the shared root and the session roots).
static int build_reap_tree(void) {
    tree_len = 0;
    DIR *proc = opendir("/proc");
    if (proc == NULL) return -1;
    const size_t prefix_len = strlen(WS_ROOT_PREFIX);
    struct dirent *de;
    while ((de = readdir(proc)) != NULL) {
        if (!numeric_name(de->d_name)) continue;
        char path[64];
        snprintf(path, sizeof(path), "/proc/%s/root", de->d_name);
        char link[256];
        ssize_t n = readlink(path, link, sizeof(link) - 1);
        if (n <= 0) continue;
        link[n] = '\0';
        if (strncmp(link, WS_ROOT_PREFIX, prefix_len) != 0) continue;
        pid_t pid = 0;
        if (parse_pid(de->d_name, &pid) != 0) continue;
        tree_add(pid);
    }
    closedir(proc);
    return 0;
}

static int pid_order(const void *a, const void *b) {
    pid_t x = *(const pid_t *) a;
    pid_t y = *(const pid_t *) b;
    return (x > y) - (x < y);
}

static void signal_tree(int sig) {
    for (int i = 0; i < tree_len; i++) {
        (void) kill(tree[i], sig);
    }
}

static void pause_between_signals(void) {
    struct timespec ts;
    ts.tv_sec = 0;
    ts.tv_nsec = 500L * 1000 * 1000;
    (void) nanosleep(&ts, NULL);
}

static int run_kill(pid_t *roots, int nroots) {
    if (build_tree(roots, nroots) != 0) return fail("open /proc");
    signal_tree(SIGTERM);
    pause_between_signals();
    signal_tree(SIGKILL);
    return 0;
}

static int run_reap(void) {
    if (build_reap_tree() != 0) return fail("open /proc");
    if (tree_len == 0) {
        printf("reap: none\n");
        return 0;
    }
    qsort(tree, (size_t) tree_len, sizeof(tree[0]), pid_order);
    printf("reap:");
    for (int i = 0; i < tree_len; i++) printf(" %d", (int) tree[i]);
    printf("\n");
    signal_tree(SIGTERM);
    pause_between_signals();
    signal_tree(SIGKILL);
    return 0;
}

int main(int argc, char **argv) {
    // --mountns <program>: one wrapper call in its own private mount namespace (hardening
    // queue item 3). The wrapper is started by su in the global mount namespace (the
    // KernelSU profile) so the app data and the bind sources are visible. This unshares a
    // copy of that mount tree, makes every mount in it private (nothing the call mounts can
    // propagate back to the global namespace) and execs the program in it - same pid, same
    // fds, still root with the profile caps; no seccomp and no drop, the wrapper drops when
    // it runs the jail. The namespace ends with the last process of the call, so a wrapper
    // killed mid-call leaves no mounts behind. AISTACK_MOUNTNS=1 marks the second pass (the
    // wrapper re-execs itself through here once).
    if (argc >= 2 && strcmp(argv[1], "--mountns") == 0) {
        if (argc < 3 || strncmp(argv[2], "/data/local/linux/", 18) != 0 || strstr(argv[2], "..") != NULL) {
            fprintf(stderr, "chroot-run: drop helper: usage: chroot-drop --mountns /data/local/linux/<program> [args...]\n");
            return HELPER_EXIT;
        }
        if (syscall(__NR_unshare, CLONE_NEWNS) != 0) return fail("unshare");
        if (mount(NULL, "/", NULL, MS_REC | MS_PRIVATE, NULL) != 0) return fail("mount make-rprivate");
        static char *const ns_env[] = {
            "PATH=/system/bin",
            "AISTACK_MOUNTNS=1",
            NULL,
        };
        execve(argv[2], &argv[2], ns_env);
        return fail("execve");
    }
    if (argc < 6) {
        fprintf(stderr, "chroot-run: drop helper: usage: chroot-drop <root> <uid> <gid> <context|-> <program> [args...]\n"
                        "      or: chroot-drop <root> <uid> <gid> - --kill <pid> [pid...] | --reap\n"
                        "      or: chroot-drop --mountns /data/local/linux/<program> [args...]\n");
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

    // --kill / --reap are the helper's own signal modes: no program to exec, no chroot, and
    // no context (the caller is root in the ksu domain; the drop below is what matters).
    static pid_t roots[MAX_TREE];
    int nroots = 0;
    int native = 0;
    if (strcmp(argv[5], "--kill") == 0) {
        native = 1;
    } else if (strcmp(argv[5], "--reap") == 0) {
        native = 2;
    }
    if (native != 0) {
        if (strcmp(ctx, "-") != 0) {
            fprintf(stderr, "chroot-run: drop helper: %s takes no context\n", argv[5]);
            return HELPER_EXIT;
        }
        if (native == 1) {
            if (argc < 7) {
                fprintf(stderr, "chroot-run: drop helper: --kill needs a pid list\n");
                return HELPER_EXIT;
            }
            for (int i = 6; i < argc; i++) {
                pid_t pid = 0;
                if (parse_pid(argv[i], &pid) != 0 || nroots >= MAX_TREE) {
                    fprintf(stderr, "chroot-run: drop helper: bad pid list\n");
                    return HELPER_EXIT;
                }
                roots[nroots++] = pid;
            }
        } else if (argc != 6) {
            fprintf(stderr, "chroot-run: drop helper: --reap takes no arguments\n");
            return HELPER_EXIT;
        }
    } else if (argv[5][0] != '/') {
        fprintf(stderr, "chroot-run: drop helper: program must be an absolute path: %s\n", argv[5]);
        return HELPER_EXIT;
    }

    // The signal modes keep the host /proc (that is what they read); the exec mode chroots.
    if (native == 0) {
        if (chroot(root) != 0) return fail("chroot");
        if (chdir("/") != 0) return fail("chdir");
    }

    // The attr guard (hardening queue item 4): forked while still root with the profile caps,
    // it waits for the parent's /.attr/current write to land, then detaches the wrapper's
    // /.attr bind in this mount namespace (umount2) so the jail never sees /proc/<pid>/attr
    // mounted (untrusted_app gets EACCES on /.attr anyway). Best effort: if the fork or the
    // umount fails, the bind stays for the wrapper's own cleanup as before. The guard exits
    // at once; if the parent dies first its pipe end closes and the guard exits doing
    // nothing.
    pid_t attr_guard = -1;
    int attr_send = -1;
    int attr_done = -1;
    if (strcmp(ctx, "-") != 0) {
        int send_pipe[2] = { -1, -1 };
        int done_pipe[2] = { -1, -1 };
        if (pipe(send_pipe) == 0 && pipe(done_pipe) == 0) {
            pid_t pid = fork();
            if (pid == 0) {
                close(send_pipe[1]);
                close(done_pipe[0]);
                char ch = 0;
                if (read(send_pipe[0], &ch, 1) == 1) {
                    (void) umount2("/.attr", MNT_DETACH);
                }
                (void) write(done_pipe[1], "x", 1);
                _exit(0);
            }
            if (pid > 0) {
                close(send_pipe[0]);
                close(done_pipe[1]);
                attr_guard = pid;
                attr_send = send_pipe[1];
                attr_done = done_pipe[0];
            } else {
                close(send_pipe[0]);
                close(send_pipe[1]);
                close(done_pipe[0]);
                close(done_pipe[1]);
            }
        } else {
            if (send_pipe[0] >= 0) {
                close(send_pipe[0]);
                close(send_pipe[1]);
            }
            if (done_pipe[0] >= 0) {
                close(done_pipe[0]);
                close(done_pipe[1]);
            }
        }
    }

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
        // Detach /.attr now that the task is in the app's context: the guard umounts the
        // wrapper's bind in this namespace and reports back; the jail then finds no /.attr
        // at all. Best effort - a refused umount leaves the bind to the wrapper's cleanup.
        if (attr_guard > 0) {
            char ch = 'x';
            (void) write(attr_send, &ch, 1);
            close(attr_send);
            (void) read(attr_done, &ch, 1);
            close(attr_done);
            int status = 0;
            while (waitpid(attr_guard, &status, 0) < 0 && errno == EINTR) {
            }
        }
    }

    // After the transition (the write needs none of the blocked syscalls): seccomp and
    // rlimits, then the program - or, for --kill / --reap, the native signal walk.
    if (install_seccomp() != 0) return HELPER_EXIT;
    apply_rlimits();
    if (native == 1) return run_kill(roots, nroots);
    if (native == 2) return run_reap();

    static char *const env[] = {
        "PATH=/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin",
        NULL,
    };
    execve(argv[5], &argv[5], env);
    return fail("execve");
}
