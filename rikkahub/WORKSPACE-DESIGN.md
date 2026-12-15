# Workspace transports, GitHub, and the local corpus — design

Working design (operator direction, 2026-12-15). Everything under "verified" was read from
the source at commit `bf4b8e9`; everything else is proposal or open question.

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

## Proposal: add Termux as a third backend, do not replace the local one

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

The missing piece is not the transport (it exists) but the **interface**: a small set of
structured intents over the backend, so the model does not hand-write shell:

- `sync_pull()` / `sync_push()` — the two-way git sync (commit on save, pull with merge,
  push on a debounce).
- `open_pr(title, body, base, head)` — maps to `gh pr create`.
- `pr_status()` / `run_status()` — maps to `gh pr checks` / `gh run list`, output streamed
  back through the existing background-command path.

**Conflicts are the hard part and must not be papered over.** Push is additive and mostly
safe; pull can conflict. The policy proposal: the app commits locally, pulls with a merge,
and **stops** on conflict, surfacing it to the operator or the agent. Auto-resolving is
where work gets lost. Never force-push.

## RAG: the corpus is the workspace, so the index is disposable

The RAG item (V2-BACKLOG item 3) does not need a separate ingestion path: the corpus is
the workspace's files, read through `WorkspaceBackend.readText` — transport-agnostic, so it
works the same over PRoot, Termux or SSH.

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
stays as short-range recall. This needs the operator's decision, because it changes what
the app writes and where.

## Open decisions

1. **Rootfs contents.** Which image and package set for the PRoot backend, and can `apk`
   install into it? (Determines whether `gh` is ever available without Termux.)
2. **Default local backend.** PRoot (hermetic, no external app) or Termux (the real
   toolbox, needs the operator to install and keep it alive)? Probably: Termux for
   "vibe coding" projects, PRoot for hermetic ones.
3. **Approval roots over Termux.** `writableRoots` / `approvalRoots` are enforced by the
   app against paths it can resolve; over Termux the app can only resolve paths *through*
   the channel. What does "requires approval" mean for a file the app cannot stat?
4. **Where the gh credentials live** — `gh auth login` on the device (Termux or the
   rootfs), per workspace, or a single device-wide login.
5. **Conflict policy** for the two-way sync (proposal above: stop and surface).
6. **Does the app write notes back into the repo?** (The durable-memory question.)

## Also worth knowing

- The `RUN_COMMAND` intent is still useful: it supports **interactive sessions**
  (session ids) and returns results via a pending intent. It is the streaming/interactive
  sibling of the JSON-RPC socket, not a replacement for it.
- Licensing: Termux is GPLv3 and this fork is AGPL-3.0 — compatible, so running against
  Termux (or vendoring its pieces) is not a licensing problem here.
