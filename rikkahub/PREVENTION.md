# Prevention — how this repo keeps a fixed bug fixed

Written 2026-12-30 after one long day of fixes (uid-drift chroot, upstream sync, SIWC
login, dead SAF grants, Binder clipboard, reminder noise). The operator's ask: "more
tests and prevention from all of the bugs happening again". This file is the protocol
those bugs produced; it sits beside the design docs, not instead of them.

## The triage protocol (what worked, keep doing it)

1. **A red build is read, not guessed at.** Fetch the `logs` branch, read the failing
   step's tail, name cause + evidence BEFORE touching anything. Run 722 (upstream gate),
   run 727/733 (compile) were each one-line diagnoses.
2. **Upstream diff FIRST** — name-status + full diff — before any vendor sync. (In the
   workflow header; the 3.5.1 sync was 12 files, sized in one read because of it.)
3. **One change per build**, each with its own observable. When several fixes cannot be
   separated, give the app a self-describing failure instead: `chroot-check:` lines,
   `[aistack: <branch>]` prefixes, log lines that name the capability or the branch.
   Build 729's `[aistack: no registration persisted; retry skipped]` named its own bug.
4. **Device checklists gate anything touching device state.** `CHROOT-SETUP.md` holds
   the checklist (fg mode/uid, writes, /.attr, bg-kill 143, terminal, reap) and the
   KernelSU template — phone-side artifacts live in the repo or a wipe eats them.
5. **Probe the environment before believing a code theory.** /proc/self/status `Uid:`
   settled the chroot EACCES (app uid 10409, wrapper frozen to 10408) in one `grep`;
   `dumpsys`/`su --mount-master -c stat` exists precisely because plain su runs in a
   namespace that hides app data.
6. **Big live files are edited with shell appends / verified restores — and the diff is
   read before every commit and push.** A bad anchored edit zeroed WORKSPACE-DESIGN.md
   and got pushed once (7f8f906); restored in 29173a5. Check `git diff --stat` for
   implausible line counts before committing.
7. **Scratch files go outside the repo** (`/workspace/`, not `rikkahub/`) so they never
   pollute `git status`.

## Bug → class → guard (this session's ledger)

| Incident | Class | Guard that now exists |
|---|---|---|
| Chroot jail died at `cd /workspace` (uid drift 10408→10409 after reinstall) | environment fact frozen in code | jail uid read from `/proc/self/status` at bootstrap (§UID substitution); tests assert no bare 10408 in either script |
| KernelSU template lost with the wipe | device-only artifact | `CHROOT-SETUP.md`: template JSON, apply order, seed reset, checklist |
| Stale conversation workspace ids → no tools in old chats | pinned state pointing at dead rows | `liveWorkspaceAssistant` fallback (720); re-bind + one message verifies |
| SIWC login 400 `invalid_grant` on every attempt | upstream protocol drift | `ChatGPTAuth.shouldRetryAuthorizationCodeExchange` + typed `OAuthTokenExchangeException` + retry-once in `loginChatGPT`; reload reads `Settings.chatGPTRegistrations` (lastOrNull), pinned by `ChatGPTRegistrationStoreTest` |
| Backup page crashed (SecurityException on a dead SAF grant) | restored state outliving its permission | `runCatching` on the latest-auto-backup lookup; **not unit-testable on JVM** — device check: open Backup |
| AutoBackupWorker crash-loop on the same dead grant | unguarded platform call | `LocalBackupStore.write` returns null on any failure; worker logs one line |
| Logs-tab copy silently did nothing (profiler copy worked) | Binder transaction size limit + silent catch | copy/share capped at `MAX_CLIP_CHARS` with a dropped-count header; failure toast |
| Workspace reminders logged a stack trace per prompt build | normal condition logged as error | one-line debug; CancellationException still rethrown |
| Workspace file deletion followed symlinks into /sdcard (#2513, upstream 3.5.1) | delete_recursively following links | upstream `deleteRecursivelyNoFollow` + `SymlinkDeletionTest` + `DeleteTempDirTest` |
| Kotlin local function ordered after its caller (733 red) | compiler | caught by the build — that is the check |

## What runs where

- JVM unit tests (the dispatched build runs them: `:workspace:testDebugUnitTest`,
  `:ai:testDebugUnitTest`, `:app:testGithubDebugUnitTest`): every pure-Kotlin/ JVM-safe
  invariant belongs here. New in this batch: `ChatGPTRegistrationStoreTest` (app),
  `DeleteTempDirTest` (workspace).
- Host-side smoke checks for shell templates: `sh -n` / `bash -n` on the extracted
  wrapper and `tcc` for `chroot_drop.c` (see the chroot trail).
- Device checks: everything that touches Android state — chroot checklist,
  recorder/keystore, SAF, clipboard. If a fix depends on device state, write the one
  command that shows it (see rule 5) next to the fix's note.

## Before a release build

- one change, its tests, and its note in the same commit; build green is the compile
  check; the device check goes into the file the next person reads (`CHROOT-SETUP.md`,
  `OAUTH-ACCOUNTS.md`, the WORKSPACE-DESIGN trail).
- the dispatch tag's number is a label; the release tag `aistack/<versionCode>` is the
  truth (232 + commits).

## Addendum 2026-12-31 (workspace-backup stretch)

- **Kotlin nests block comments.** A KDoc that mentions a glob (`files/**`) opens a nested
  comment; the outer `/** … */` never closes and the compiler reports it far away
  ("Unclosed comment", enum-body syntax error, unresolved references all over the file —
  build 737 red from one comment line). Never write `/*` or `/**` inside a block comment;
  a plain `//` line is enough for notes on enum entries.
- **The anchored edit tool truncates big files to zero** (hit twice: WORKSPACE-DESIGN.md
  → restored in 29173a5; strings.xml 2254 lines → restored from HEAD, one string added
  via sed). Rule: edits to large files (strings.xml, the design doc, anything with
  thousands of lines) go through the shell (sed/append/heredoc) and the `git diff --stat`
  is read before every commit — an implausible line count means a truncation happened.
- **A long manual task on a composable scope dies with the page.** Export (zip + SAF
  copy) ran on the tab's `rememberCoroutineScope`; leaving the Backup page cancelled it
  mid-archive once workspaces made it slow. Long user-started work belongs on `AppScope`
  behind a small state machine the UI observes (LocalExportState: Idle/Running/Done +
  acknowledge); the screen only renders state, success/error toasts fire once from a
  LaunchedEffect on Done.
