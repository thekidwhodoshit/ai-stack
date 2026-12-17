# Workspace transports, GitHub, and the local corpus — design

Working design (operator direction, 2026-12-15; revised 2026-12-17). Everything under
"verified" was read from the source; everything else is proposal or open question.

## What changed on 2026-12-17 (operator)

The operator's read: **the workspace is PRoot, and PRoot can install gh, ssh and the rest
of the toolchain — so the app does not need to build a sync feature at all.** Verified in
the source at commit `9aa0d92`:

- PRoot runs the REAL rootfs, not a copy: `ProotShellRunner.prootArgs` is
  `-r linuxDir -b filesDir:/workspace`, so `apk add` writes into the app's own storage and
  survives. `RootfsPatcher` already rewrites `/etc/resolv.conf`, `/etc/hosts`, `/etc/group`
  and chmods `/root` on every command — the app assumes the rootfs is writable.
- The app already has an interactive terminal in the workspace
  (`ProotShellRunner.terminalLaunch`, `USER=root`, `HOME` = the rootfs home), so
  `gh auth login`'s device flow is something the operator does in-app;
  `WorkspaceDetailVM.executeTerminalCommand` is a one-shot command box for the same thing.
- The file browser reaches the whole rootfs: `WorkspaceStorageArea.LINUX` maps to
  `/<path>`, so SSH keys and `~/.config/gh` can be dropped in as files.
- The image is operator-chosen at install time (`WorkspaceDetailVM.installRootfs(url)`), so
  whether `apk add gh` works depends on the image's package manager and repositories — an
  Alpine minirootfs carries apk but only busybox; `git` and `openssh-client` are in main
  and `gh` is in community.

**Decisions (operator, 2026-12-17):**

- **No app-side sync.** `sync_pull()` / `sync_push()` as structured tools are DROPPED, and
  so is the auto-sync (commit on save, debounced push). `git` / `gh` run in the workspace
  and the model calls them through `workspace_shell` — an app-side sync tool would be a
  second, worse implementation of `git pull` / `git push`.
- **The repo IS the two-way sync.** Two-way state = the workspace's own git repo plus a
  remote; the agent pulls and pushes it. Nothing in the app has to move data.
- **Conflict policy unchanged:** stop and surface. The model never force-pushes and never
  auto-resolves a conflict — it reports the conflicted files and stops.
- **Default backend: PRoot.** Termux stays a proposal but is off the critical path — apk
  already provides git/gh/ssh inside PRoot, so there is no need for a second app to install.

**Still open:** whether the app bootstraps the toolchain after a rootfs install, and
whether the app writes its notes back into the repo (the durable-memory question).

## What already exists (verified)

`rikkahub/workspace/` is not "SSH vs file access" — it is **one interface, two backends**:

- **`WorkspaceBackend`** — the transport contract: `listFiles` / `readText` / `writeText` /
  `importFile` / `deleteFile` per storage area, plus `executeCommand(command, cwd,
  timeoutMillis, stdin) → WorkspaceCommandResult` and `startBackgroundCommand(...)`.
  Two members matter for this design:
  - `localFile(area, path)` / `localAbsoluteFile(path)` are documented to return **null**
    when the environment has no host-side files ("没有本地落点的环境返回 null"). The
    abstraction already anticipates a backend whose files the app cannot reach directly.
  - `WorkspaceLayout` carries `writableRoots` / `approvalRoots` — the AI write-approval
    model, with path normalisation so `..` cannot escape a root.
- **`LocalWorkspaceBackend`** — commands run inside a **PRoot rootfs** (downloaded tar.gz /
  tar.xz, `RootfsInstaller` + `RootfsPatcher`, Alpine-style per the code comments), with
  `/workspace` as the file area and the whole rootfs exposed as the LINUX area. Writes go
  through the shell because PRoot-internal symlinks only resolve inside PRoot.
- **`ssh/`** — the other implementation of the same interface (password / private key auth,
  host-key verification, terminal sessions, background commands over SSH).

So the phone already runs a real Linux userspace and the agent already drives it.

## The actual gap: the package ecosystem, not the shell

A PRoot rootfs holds glibc/musl binaries. Termux's packages are built for **bionic on
Android**, so a Termux bootstrap cannot be dropped into a PRoot rootfs and expected to
run. That is the technical reason "swap the rootfs for Termux" and "use Termux as a
transport" are different plans:

| | PRoot rootfs (today) | Termux (proposed) |
|---|---|---|
| Runs on the device | yes | yes (a separate app the operator installs) |
| `git` | yes | yes |
| `gh` | **not in Alpine's repos** | yes |
| Package manager | apk (works if the rootfs is writable) | pkg/apt (Termux's own) |
| Where the files live | the app's own storage | Termux's sandbox — invisible to the app except through the channel |
| Credentials (gh auth) | on the device, app-side | on the device, in Termux |

*(2026-12-17: `gh` IS in Alpine's community repository — the row above predates that
check. Either way both columns end up able to install it, which is what removed the
Termux dependency from the critical path.)*

## Termux as a third backend — proposal, off the critical path

Not needed for git/gh/ssh: apk inside PRoot already provides them. Kept here as the
option for anything that needs a package ecosystem PRoot cannot match.

`TermuxWorkspaceBackend : WorkspaceBackend`, talking to the **Termux:API JSON-RPC server**
(the `com.termux.api` add-on, loopback socket, default 127.0.0.1:8787):

```json
→ {"id":1,"method":"Command","params":{"command":"git","arguments":["push","origin","main"]}}
← {"id":1,"result":{"output":"…","exitCode":0}}
```

- `executeCommand` maps to the `Command` method — stdout, stderr and exit code come back
  structured. No permission grant is needed (unlike the `RUN_COMMAND` intent, which needs
  `com.termux.permission.RUN_COMMAND` granted inside Termux).
- File operations go over the same channel as shell commands (`cat`, `printf`, `stat`),
  and `localFile` / `localAbsoluteFile` return **null** — which the interface already
  permits.
- `startBackgroundCommand` is not supported by the socket (`Command` returns when the
  command exits). Either keep the default "unsupported" behaviour, or use the
  `RUN_COMMAND` intent with a session id for streaming/interactive work — the intent is
  then the streaming sibling of the socket, not the primary transport.
- **Termux must be alive** for the socket to exist. The app must detect that and say
  "Termux isn't running" instead of failing as a generic IO error.
- The loopback socket is reachable by **any app on the device** — a real property to
  document rather than hide.

Three backends behind one interface: PRoot (hermetic, app-controlled), Termux (the real
toolbox), SSH (the homelab). The workspace pages, tools and approvals do not change shape.

## GitHub: commands on the workspace, not a client in the app

The operator's point — "Termux is Termux" — is that GitHub's value (PRs, Actions, issues)
should come from `git` and `gh` running where the repo already lives, using that machine's
own credentials. No app-side GitHub token, no GitHub API client, no MCP server required for
repo work.

**There is no app-side interface layer for it (operator, 2026-12-17).** The earlier
proposal — a small set of structured intents (`sync_pull()`, `sync_push()`, `open_pr()`,
`pr_status()`) so the model does not hand-write shell — is DROPPED. `git pull`,
`git push`, `gh pr create`, `gh pr checks` are shell commands the model runs through
`workspace_shell`, in the workspace, with that machine's own credentials. Structured
intents would only save tokens, at the cost of a second implementation to keep in step
with git's own semantics.

**Conflicts are the hard part and must not be papered over.** Push is additive and mostly
safe; pull can conflict. The policy: the model commits locally, pulls with a merge, and
**stops** on conflict, surfacing it to the operator or the agent. Auto-resolving is where
work gets lost. Never force-push. The app does not need to enforce this — it is the
model's behaviour, and the operator sees the result.

## RAG: the corpus is the workspace, so the index is disposable

The RAG item (V2-BACKLOG item 3) does not need a separate ingestion path: the corpus
is the workspace's files, read through `WorkspaceBackend.readText` — transport-agnostic, so
it works the same over PRoot, Termux or SSH.

- One collection per project/workspace; the file-backed store (one JSON per collection under
  `filesDir/rag/`) and keyword scoring in slice 1 stay as planned.
- Invalidation becomes incremental: the index tracks mtime/hash of the files it holds and
  re-reads what moved, instead of a one-shot ingest. That is only possible because the
  files are local to a workspace the app can watch.
- Slice 1 stays keyword-only: the ai module has no `/v1/embeddings` client, so semantic
  recall needs a new client before it can be promised.
- `.env`-style files and anything under the approval roots must be excluded from the
  index, and the index must ride the backup deliberately (it is derived data; the repo can
  be the durable store instead).

**The strongest version of "2-way"**: the repo becomes the durable, git-versioned memory
(markdown notes under something like `.aistack/`), and the collection store is a derived
cache that can be deleted and rebuilt. The existing per-assistant auto-consolidated memory
stays as short-range recall. This still needs the operator's decision, because it changes
what the app writes and where.

## Open decisions

1. ~~**Rootfs contents.**~~ Mostly settled by the 2026-12-17 pivot: apk inside PRoot is
   the package manager, and the toolchain (`git`, `gh`, `openssh-client`) is installable.
   What is left is whether the APP installs it (see 7) or the operator does.
2. ~~**Default local backend.**~~ **DECIDED 2026-12-17: PRoot.** Termux is not needed for
   git/gh/ssh — apk already provides them, and the operator does not want a second app to
   install.
3. **Approval roots over Termux.** `writableRoots` / `approvalRoots` are enforced by the
   app against paths it can resolve; over Termux the app can only resolve paths *through*
   the channel. What does "requires approval" mean for a file the app cannot stat? (Only
   matters if Termux comes back.)
4. **Where the gh credentials live** — `gh auth login` on the device (in the workspace
   terminal), per workspace, or a single device-wide login. The app needs no code either
   way; the terminal and the LINUX file area already reach the rootfs home.
5. ~~**Conflict policy.**~~ **DECIDED 2026-12-17: stop and surface.** Never force-push,
   never auto-resolve. The model reports the conflicted files and stops.
6. **Does the app write notes back into the repo?** (The durable-memory question — the
   strongest version of "2-way". Still open: it changes what the app writes and where.)
7. **Who installs the toolchain.** Options: (a) the app runs
   `apk add --no-cache git openssh-client gh` right after a rootfs install — one verifiable
   change, but it assumes an Alpine image with the community repository enabled, and the
   image URL is operator-chosen; (b) the operator runs it once in the workspace terminal;
   (c) the agent runs it when it needs git. Not yet decided.

## Also worth knowing

- The `RUN_COMMAND` intent is still useful: it supports **interactive sessions**
  (session ids) and returns results via a pending intent. It is the streaming/interactive
  sibling of the JSON-RPC socket, not a replacement for it.
- Licensing: Termux is GPLv3 and this fork is AGPL-3.0 — compatible, so running against
  Termux (or vendoring its pieces) is not a licensing problem here.
