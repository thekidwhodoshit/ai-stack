# Workspace transports, GitHub, and the local corpus — design

Working design (operator direction, 2026-12-15; revised 2026-12-17). Everything under
"verified" was read from the source; everything else is proposal or open question.

## The standing rule (operator, 2026-12-17)

**The workspace is PRoot, and PRoot is a full Linux userland. Anything a Linux userland
can do is not built into the app.** The operator's words: "at first when i made these plans
i did not realise how strong proot is."

This retires a whole class of plans — the app-side sync tools, the auto-sync, the Termux
third backend, the repo-as-durable-memory, the workspace's own file index. The agent
installs what it needs with apk and runs it through `workspace_shell`.

Verified in the source at commit `9aa0d92`:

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
  what apk can install depends on the image's package manager and repositories — an Alpine
  minirootfs carries apk but only busybox; `git` and `openssh-client` are in main and `gh`
  is in community.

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
  host-key verification, terminal sessions, background commands over SSH). SSH STAYS: it
  is a different machine, which a local userland cannot be.

So the phone already runs a real Linux userspace and the agent already drives it.

## Retired plans (operator, 2026-12-17)

- **Two-way sync and the structured git intents — DROPPED.** `sync_pull()` / `sync_push()`
  as app tools are gone, and so is the auto-sync (commit on save, debounced push). The
  repo IS the two-way sync: two-way state = the workspace's own git repo plus a remote,
  and the agent pulls and pushes it with `git` in the workspace. An app-side sync tool
  would be a second, worse implementation of `git pull` / `git push`.
- **The GitHub client — DROPPED, as it always should have been.** GitHub's value (PRs,
  Actions, issues) comes from `git` and `gh` running where the repo already lives, using
  that machine's own credentials. No app-side GitHub token, no app-side GitHub API client,
  no MCP server required for repo work. `gh pr create`, `gh pr checks`, `gh run list` are
  shell commands the model runs through `workspace_shell`.
- **Termux as a third backend — DROPPED.** apk inside PRoot provides the same packages, so
  there is no reason for the operator to install and keep a second app alive. Termux's
  JSON-RPC socket stays unbuilt; if a package ecosystem PRoot genuinely cannot match ever
  comes up, this section is the place to revive it. (Licensing note for that day: Termux
  is GPLv3 and this fork is AGPL-3.0 — compatible.)
- **The repo as the crew's durable memory — DROPPED.** The idea was that the repo becomes
  the git-versioned long-term memory (markdown under something like `.aistack/`) and the
  app's collection store becomes a derived cache. The app's own per-assistant
  auto-consolidated memory stays as it is.
- **The toolchain bootstrap — no app code.** The agent runs
  `apk add --no-cache git openssh-client gh` when it needs git. The app does not install
  packages after a rootfs install: the image is operator-chosen, so an Alpine assumption
  would be baked in for no reason.
- **The workspace file index — DROPPED** (see the RAG section: `rg` does the searching).

**Conflicts are the hard part and must not be papered over.** Push is additive and mostly
safe; pull can conflict. The policy: the model commits locally, pulls with a merge, and
**stops** on conflict, surfacing it to the operator or the agent. Auto-resolving is where
work gets lost. Never force-push. The app does not need to enforce this — it is the
model's behaviour, and the operator sees the result.

## RAG: the corpus is the workspace, the index is gone

The RAG item (V2-BACKLOG item 3) does not need a separate ingestion path: the corpus
is the workspace's files, read through `WorkspaceBackend.readText` — transport-agnostic, so
it works the same over PRoot or SSH.

- **Slice 1's index is DROPPED.** The old plan was a file-backed collection store (one
  JSON per collection under `filesDir/rag/`) plus keyword scoring in the app. A PRoot
  userland searches files better than the app ever will: keyword search is `rg` (or
  `grep`) run in the workspace through the backend. What stays app-side is the part PRoot
  cannot do — the **collection/grant model** (named corpora, per-assistant grants, the
  `search_docs` tool) and the shell-out that runs the search.
- Vector recall still needs a client the app does not have: the ai module has no
  `/v1/embeddings` path, so semantic recall needs one before it can be promised. That is
  unchanged.
- `.env`-style files and anything under the approval roots must be excluded from the
  search — the tool has to honour the same exclusions the approval model uses.
- The collection index no longer rides the backup, because there is no index.

## Open decisions

1. ~~**Rootfs contents.**~~ Settled: apk inside PRoot is the package manager, and the
   agent installs what it needs. No app code.
2. ~~**Default local backend.**~~ **DECIDED 2026-12-17: PRoot.** Termux dropped — apk
   already provides the packages, and the operator does not want a second app to install.
3. ~~**Approval roots over Termux.**~~ Moot — Termux is dropped.
4. **Where the gh credentials live** — `gh auth login` on the device (in the workspace
   terminal), per workspace, or a single device-wide login. No app code either way: the
   terminal and the LINUX file area already reach the rootfs home.
5. ~~**Conflict policy.**~~ **DECIDED 2026-12-17: stop and surface.** Never force-push,
   never auto-resolve. The model reports the conflicted files and stops.
6. ~~**Does the app write notes back into the repo?**~~ **DROPPED 2026-12-17** — the
   repo-as-durable-memory plan is retired.
7. ~~**Who installs the toolchain.**~~ **DECIDED 2026-12-17: the agent**, when it needs
   git. No app code.
8. **The RAG slice-1 shape** still needs the operator's nod on the smaller version: the
   collection/grant model plus a `search_docs` tool that shells out to `rg`, with no index
   and no embeddings. The item is deferred either way.
