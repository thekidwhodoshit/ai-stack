# Chroot / KernelSU setup — phone-side facts (restored 2026-12-30)

Why this file: the AIStack KernelSU template and the chroot seed state lived only on the
phone. The workspace wipe took them; chroot then broke in two separate ways (a lost
profile and a re-issued app uid) and cost a device round-trip each. If a wipe hurts
twice, the artifact belongs here.

## The AIStack KSU profile template (device-side, not in the app)

Working values verified by the 690 device check (WORKSPACE-DESIGN.md @ 3c66b4c; the
7-cap set since 687, and the 690/692-716 checks ran on it):

UID 0 / GID 0, Groups none, caps 7:
`DAC_OVERRIDE, CHOWN, SETUID, SETGID, SYS_CHROOT, SYS_ADMIN, MKNOD`,
Mount namespace **Global**, NO_NEW_PRIVS on, context `u:r:ksu:s0`.

JSON in current KernelSU template format (names for caps/flags per upstream
TemplateViewModel.generateTemplates):

```json
{
  "id": "AIStack",
  "name": "AIStack",
  "author": "thekidwhodoshit",
  "description": "dev.aistack su for the chroot workspace runner; 7 caps (687) + Global ns",
  "uid": 0,
  "gid": 0,
  "groups": [],
  "capabilities": [
    "CAP_DAC_OVERRIDE",
    "CAP_CHOWN",
    "CAP_SETUID",
    "CAP_SETGID",
    "CAP_SYS_CHROOT",
    "CAP_SYS_ADMIN",
    "CAP_MKNOD"
  ],
  "context": "u:r:ksu:s0",
  "namespace": "GLOBAL",
  "flags": ["NO_NEW_PRIVS"]
}
```

If the manager build rejects names (older versions used numeric bits), set the same
values in the profile editor UI; the 7 checkboxes are named exactly as above.
The old 9-cap set (`SETPCAP`, `FOWNER`) is obsolete (687).

## Apply procedure

1. Import/apply the template to `dev.aistack`. KernelSU snapshots a template into the
   app's profile at ASSIGNMENT time — after every template edit it must be re-applied,
   or the phone keeps the old snapshot.
2. Mount namespace must be Global: a non-Global namespace hides app data
   (`/data/user/0/dev.aistack`), the wrapper's app-files bind cannot land, and the jail
   then cd's into its bare root-owned 0700 mountpoint.
3. Reset the seed when in doubt (it lives under /data, so it survives app
   uninstall/reinstall):
   `su -c 'rm -rf /data/local/linux/ws'` — or just let the marker bump re-seed.
4. Toggle chroot for the workspace and run the checklist (below) BEFORE calling it
   working. Failure lines are in logcat: `chroot:` / `chroot-run:` / `chroot-bootstrap:`
   / `chroot-check:`.

## The jail uid follows the app uid (device run 2026-12-30, fix in build 722)

The jail must drop to the app's own uid: `/workspace` is a bind of the app-owned
filesDir (0700) and `/tmp` is the app-owned temp dir; hidepid=2 also shows the app
only its own `/proc`. The wrapper template and the seed hardcoded **10408** — true
for the install every earlier device run used. The workspace wipe reinstalled the app
and Android issued a **new uid (10409)**, so every chroot exec booted, then died at
the harness `cd /workspace` with `Permission denied` (app-side file reads unaffected).
722 reads `/proc/self/status` `Uid:` at bootstrap and substitutes it as `§UID` into
the wrapper and seed scripts; the seed marker bumps so the next call re-seeds.
Diagnose the same way next time: `su --mount-master -c 'stat -c "%u" /data/user/0/dev.aistack/files'`
(the plain `su` in Termux runs in its own namespace and sees "No such file or
directory").

## Probe checklist (gate every chroot change)

1. fg: `echo mode=$WORKSPACE_MODE uid=$(id -u)` → `mode=chroot`, uid = the app's uid.
2. `ls /` and `rg --version` work from the seed.
3. Write lands in `/root` and in `/workspace` (the real files dir).
4. `ls -la /.attr` empty and `cat /.attr/current` No-such-file (item 4 detach; not EACCES).
5. Terminal tab: shell alive; in it `: <&9` fails (no session-lock fd in the jail).
6. Background: start a sleeper, kill it → exit 143; session dir gone (reap).
7. No `chroot-check: ... failed` lines in logcat.

Known open (not chroot-gated): the workspace/terminal page wait has no bound — when
the jail path fails the page spins "loading workspaces" forever. Bounded waits that
surface the error are the next app change.

## Open after template restore

- Re-run the checklist on a scratch workspace first; keep chroot OFF for the main
  ai-stack workspace until the checklist passes end to end.
