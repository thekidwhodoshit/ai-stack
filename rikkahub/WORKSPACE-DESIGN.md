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
  (2026-12-26: that command box had no UI left in the tree - nothing called
  `executeTerminalCommand` or rendered its state - so its VM state and the Chinese error
  fallback were removed; the terminal page covers the same need.)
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

## RAG: retrieval over the workspace itself (operator, 2026-12-17)

The corpus IS the workspace. The operator's decision (2026-12-17): retrieval runs over
the workspace's content, it is switched per workspace, and a workspace grant brings the
retrieval with it. The named-corpus machinery of the original design is retired —
no collection store, no collection list on the assistant, no separate grant, no index.

- **The grant is the workspace.** `Assistant.workspaceIds` and
  `SubAgentProfile.workspaceIds` already exist, and `ChatToolFactory` already injects
  each granted workspace's tools under a `wsp_<workspace>_` prefix. A per-workspace
  switch decides whether that workspace also gets retrieval, so there is nothing new to
  grant.
- **Retrieval is a PRE-STEP, not a call the model makes** (operator, 2026-12-17): before
  every workspace tool call in a workspace whose switch is on, the app retrieves from
  that workspace and puts the result in front of the model — the "get the wiki first,
  then act" shape. The retrieval runs through the workspace backend (`executeCommand`),
  the same path the shell tool uses, so it works identically over PRoot and over SSH;
  `rg` where the image has it, `grep` as the fallback. Whether the model can ALSO call
  the search explicitly is not decided; the pre-step is the decision.
- **The switch defaults OFF** (operator, 2026-12-17): retrieval is opt-in per workspace,
  never forced. A workspace with the switch off behaves exactly as it does now.
- **What it returns.** File:line matches with context, the same shape as any other
  workspace tool's output, under the same 32KB truncation the child pool applies.
- **Keyword only.** The ai module has no `/v1/embeddings` path, so this is keyword
  retrieval, not semantic recall: the model searches, judges what is relevant, and cites
  what it reads. Semantic recall needs an embeddings client the app does not have, and
  that is unchanged.
  *(CORRECTED 2026-12-19, checked against the tree: the ai module does carry an embedding
  API — `Provider.generateEmbedding` with a default "not supported" error and
  `EmbeddingGenerationParams(input: List<String>, dimensions)` /
  `EmbeddingGenerationResult(embeddings)` — and `OpenAIProvider` implements it as a POST
  to `{baseUrl}/embeddings` (only provider that does; `ModelType.EMBEDDING` exists for
  the model list). Nothing calls it: no index, no store, nothing embedded. The pre-step
  built in 982cded/8da9162 stays keyword-only; vector recall would need a caller, a place
  to keep vectors, and one of those providers configured — a separate decision.)*
- **Exclusions.** `.env`-style files and everything under the approval roots stay out of
  the results — the search must not be a way to read files that the approval model would
  otherwise gate. A match line is already content, so the roots are excluded outright
  rather than gated behind an approval.
- **The corpus is the workspace's FILE AREA ONLY — `/workspace`, never the root.**
  `WorkspaceLayout.workspaceDir` is `/workspace` inside the rootfs, the same path the
  shell tool's cwd is; the LINUX area is the entire rootfs (`WorkspaceStorageArea.LINUX`
  maps to `/<path>`). The search root is `/workspace` and nothing else: not `/`, not the
  rootfs home, not the mounted storage directories. The home is where the deploy key and
  any gh credentials live, so keeping the search inside `/workspace` keeps those out of
  the model's reach — and a repository becomes searchable by being cloned into
  `/workspace`, which is where the workspace's own files live.
- **"Process my repo" is a workspace action, not an app feature.** A repository becomes
  searchable by being cloned into the workspace (git over ssh, with the deploy key for
  private repositories). If a distilled corpus is wanted, a dispatched sub-agent reads
  the tree and writes condensed markdown into the workspace — that markdown is then part
  of the same corpus. There is no app-side ingest path.
- **Query (decided 2026-12-19):** the latest user message plus the tool call's own text
  arguments (the shell command / the path). Code-shaped tokens from the arguments
  (snake_case, camelCase, UPPER_CONST, filenames, flags, 3+ digit codes) fill the first
  slots, then content words from the user message; lowercase alnum tokens, min 3 chars
  (short allowlist: id, ip, db, fs, io, os, pr, rg, sh, ts, ui, vm), a compact English +
  prompt-boilerplate stopword list, at most 5 terms, OR-matched fixed-string (`-F -e`),
  ranked by how many distinct terms a file hits. A term that hits more than 30 files is
  dropped as too broad (DF guard). A tool call that is itself a search (rg/grep/find)
  skips the pre-step.
- **Budget (decided 2026-12-19 — Gemini's numbers nudged up a notch, operator: not too
  conservative, not too much):** per call — up to 6 files (ranked by distinct-term hits;
  excess dropped whole), 3 matching lines per file (`-m 3`), no context lines, lines
  clipped at 200 chars, files over 512 KB skipped, hard cap 3,200 chars on a line
  boundary with a `[+N more; use rg/read_file]` tail when clipped; per user turn — 10,000
  chars across all calls, then no more injection until the next turn; a block with zero
  new hits is omitted. Fixed ceiling (no scaling with the context window). Session dedupe
  — per-conversation seen set (path -> line numbers, plus each file's mtime), invalidated
  when write_file/edit_file touches the file, expiring after 10 user turns or on history
  compaction; dedupe at injection time only, past tool results are never rewritten
  (KV-cache safety). Search flags: `rg -n -H --no-heading -S -F -m 3 -M 200
  --max-columns-preview --max-filesize 512K -g '!.git' -g '!node_modules' -g '!*.lock'
  -g '!.ssh' -g '!.env*'` (plus `--max-depth 6 -j 2` for PRoot), `grep -rIn` fallback.
  Block format: a `[workspace retrieval: N matches for "..."]` header then
  `path:line: text` lines. If it feels noisy, tune in this order: query filtering and the
  DF guard (30 -> 20 files), then require 2 distinct query terms per file when the query
  has 3+ terms, then trim the caps (files 6 -> 4, per-call 3,200 -> 2,400).
- **Slices (decided 2026-12-19):** (1) the per-workspace switch + plumbing — column,
  migration, domain field, repository setter, WorkspaceDetailPage toggle; (2) the
  retrieval behavior — query building, search, dedupe, budget, delivery, log.

## Open decisions

1. ~~**Rootfs contents.**~~ Settled: apk inside PRoot is the package manager, and the
   agent installs what it needs. No app code.
2. ~~**Default local backend.**~~ **DECIDED 2026-12-17: PRoot.** Termux dropped — apk
   already provides the packages, and the operator does not want a second app to install.
3. ~~**Approval roots over Termux.**~~ Moot — Termux is dropped.
4. ~~**Where the gh credentials live.**~~ **DECIDED 2026-12-17: a deploy key,
   read-write, no API auth.** The workspace's git transport is a repository-scoped deploy
   key over ssh. Read-write, because the agent commits and pushes branches — a read-only
   key would strand every change on the device — and the operator can revoke the key or
   drop it back to read-only at any time. A GitHub deploy key is read or read-write:
   write implies read, there is no write-only variant, and the agent needs to read
   anyway. No API auth: a deploy key cannot call the GitHub API, so `gh pr create`,
   release edits and workflow dispatch are not available from the workspace. That is the
   intended shape — builds are dispatched by the operator (standing rule), and the
   agent's git work is commits and branches. If PR creation by the agent is wanted
   later, the path is `gh auth login` in the workspace terminal (device-wide, revocable),
   which the PRoot rule allows, since the workspace is a full userland.
5. ~~**Conflict policy.**~~ **DECIDED 2026-12-17: stop and surface.** Never force-push,
   never auto-resolve. The model reports the conflicted files and stops.
6. ~~**Does the app write notes back into the repo?**~~ **DROPPED 2026-12-17** — the
   repo-as-durable-memory plan is retired.
7. ~~**Who installs the toolchain.**~~ **DECIDED 2026-12-17: the agent**, when it needs
   git. No app code.
8. ~~**The RAG slice-1 shape.**~~ **DECIDED 2026-12-17: retrieval over the workspace
   itself, switched per workspace** — see the RAG section above. The named-corpus
   machinery is retired; the workspace grant is the corpus grant. The item stays
   DEFERRED in the build order: the shape is what was decided, not the timing.

*(STATUS 2026-12-19: the RAG item is no longer deferred — the operator said plan it,
picked the recommendations above (latest user message + call args as the query; the four
acting tools, not shell_output/kill; prepend to the tool result; no explicit search tool
in slice 1) and took Gemini's budget numbers as recorded in the RAG bullet. Two builds:
the switch + plumbing first, the retrieval behavior second.)*

*(BUILT-READY 2026-12-19, slice 1 in source: `WorkspaceEntity.retrieval_enabled` default 0 with
AutoMigration 35→36, DAO/repository `setRetrievalEnabled`, VM method, and a Workspace Retrieval
card with the "Retrieve before tool calls" switch on the workspace Basic tab — shown for PRoot
and SSH workspaces alike. The three new strings have all eight translations. Slice 2 is the
retrieval behavior itself.)*

*(BUILT-READY 2026-12-19, slice 2 in source: `WorkspaceRetrieval` in `data/ai/tools` — query from
the call's arguments + the latest user message, the rg/grep script with the DF guard, the
budget/dedupe/turn state, and the `[workspace retrieval: N matches for "..."]` block prepended
to the first text part of the tool result; `createWorkspaceTools` wraps the four acting tools
when the workspace switch is on, `ChatToolFactory`/`SubAgentTools` pass the latest-user-message
provider, write/edit invalidate the dedupe entry for the touched file. mtime tracking is not
implemented — the write/edit invalidation covers the app's own edits.)*

## Vector layer over the keyword pre-step (planned 2026-12-19, Gemini's numbers, operator)

A narrow gap-filler on top of the keyword pre-step, never a second pipeline: with a per-workspace
embedding model selected and a usable index, a pre-step may add up to 2 semantic hits to the same
block; anything unavailable falls back to keyword-only. The keyword budget is unchanged (6 files /
3 lines / 3,200 chars per call / 10,000 per turn).

- **Model & setting (operator):** per-workspace `retrieval_embedding_model` column on workspaces,
  picked in the Workspace Retrieval card from `ModelType.EMBEDDING` models (None = keyword-only);
  DB 36→37 via a manual `Migration_36_37` (`36.json` was only exported on the runner, not in the
  repo; the build workflow now commits any new schema JSON back to main after a green build, so
  later bumps can go back to AutoMigration — 36.json itself is gone, so Migration_35_36/36_37 stay). Calls go through `OpenAIProvider.generateEmbedding` (`POST {baseUrl}/embeddings`); NIM
  requires `input_type: "passage"|"query"` — sent via `EmbeddingGenerationParams.customBody`
  (provider host check, e.g. `integrate.api.nvidia.com`); `dimensions: 1024` for models that
  accept it (`nemotron-3.5-embed-8b`: 4096 native, Matryoshka 128–4096), retry once without on a
  400; vectors L2-normalized client-side (guard norm 0).
- **Storage (operator): app-side, unreachable by the workspace** —
  `filesDir/vector/<workspaceId>/`: `vectors.bin` (packed little-endian float32, scanned as one
  flat FloatArray) + `manifest.json` ({schemaVersion, modelId, dimensions, inputTypeMode,
  chunkLines, chunkOverlap, maxChunkChars}; per file relPath → size, mtimeMs, optional sha256,
  chunkRange). PRoot binds only `filesDir/workspaces/<root>/files` as `/workspace`. Not backed
  up; deleted with the workspace; builds go to a staging dir then atomic rename.
- **What gets embedded:** workspace file area only; listing via
  `git ls-files --cached --others --exclude-standard` in a git repo, else pruned find; hard
  exclude `.git`, `node_modules`, `dist`, `build`, `*.lock`, `.ssh`, `.env*`, `*.pem`, `*.key`,
  `hosts.yml` (credentials are never POSTed). Skip files > 128 KB, > 30 chunks/file, binaries
  (NUL byte in first 4–8 KB), avg line length > 250. Chunks 50 lines / 10 overlap, hard cap
  2,000 chars split on newlines, fold a trailing tail < 15 lines into the previous chunk if
  under the cap; skip chunks < 80 non-whitespace chars; prepend `path/to/file.ext\n` (no line
  numbers). Max 3,000 chunks/workspace; batch 32 inputs (≤ ~24k tokens), concurrency 1–2; halve
  the batch on 400/413, backoff on 429/5xx.
- **Staleness:** manifest diff against a listing (cached 15–30 s); ≤ 3 files & ≤ 20 chunks →
  re-embed inline, bigger/missing/model-or-params-changed → keyword-only (or stale index for the
  rest) while a background build runs, staging then rename; deleted/changed paths filtered in
  memory; optional pause on metered data.
- **Query:** latest user message (~250 chars) + minimal tool target (~100 chars), ≤ 400 chars
  total — not the keyword term bag; `input_type: "query"` on NIM; LRU 48 entries / 15 min cache;
  single-flight map by normalized query (parallel tool calls → 1 request); 1.5 s timeout → fall
  back; don't skip just because keyword found nothing; skip when < 300 chars of the turn budget
  remain, when the call is rg/grep/find, or when the cached vector already returned only seen
  chunks.
- **Scoring & blend:** dot product on normalized vectors; threshold 0.45 (0.35–0.55), optional
  relative floor top1 − 0.12; top-K 10 chunks (1/file; 2/file only if sparse). Of the 6 file
  slots: up to 2 semantic, elastic (keyword keeps 4–6); semantic displaces a 1-term keyword hit
  only above minScore + 0.08. Same-file check: drop a semantic hit within ±5 lines of a keyword
  line, keep if > 40 lines away. Render:
  `path:start-end [semantic]: <best preview line>` (1–2 lines, ≤ 250 chars; preview = the line
  in the chunk with highest lexical overlap, else first non-comment heading/signature); score
  logged internally only.
- **Dedupe:** semantic hits tracked as start..end ranges (≥ 50% overlap suppresses), same
  10-turn / write-edit invalidation; an exact keyword line still passes through a previously
  injected semantic range.
- **Diagnostics & cost:** log top1/rank3/rank6 similarity, per-source follow-through counts and
  outcome counters (below_threshold, deduped, displaced_keyword, cache_hit, singleflight_hit,
  timeout_fallback, stale_filtered), stat time / embedding RTT / dot-product time separately.
  Ingest ~1k–2k chunks × ~400 tok ≈ 400–800k tokens (≈ $0.006–0.016 at $0.015–0.02/M, $0 on a
  free tier); a query is 40–120 tokens; a per-turn cache + single-flight keeps an 8-call turn
  at 1–3 embedding requests.
- **Slices:** (1) per-workspace embedding-model column + Migration_36_37 + picker in the
  Workspace Retrieval card; (2) chunker + manifest + embed/store + background build; (3) query
  embed (cache/single-flight/timeout) + scoring + blend/render + range dedupe + Diagnostics.
- **No provider-limit handling (operator, 2026-12-19):** no backoff on 429/5xx, no batch
  halving on 400/413, no metered-data pause — if an embedding call fails it logs in Diagnostics
  and that pre-step falls back to keyword-only; "no harm".
- **NVIDIA hosted embedding screen (2026-12-19):** integrate.api.nvidia.com answers HTTP 422
  `input rejected by content safety screening` for any input containing `data:` (case-insensitive),
  deterministically, and one such chunk fails the whole 32-input batch (operator's curl tests and
  the Dec 2026 forum report; `data :` passes). `embedTexts` replaces the colon with ` :` in the
  string sent for embedding on nvidia hosts only — workspace files and stored previews keep the
  original text — and logs `embedding: rewrote data: in N/M inputs`.

*(BUILT-READY 2026-12-19, vector slice 1 in source: `WorkspaceEntity.retrieval_embedding_model`
(TEXT, null = keyword-only), AppDatabase 37 with a manual `Migration_36_37` (36.json is not in
the repo), DAO/repository/VM setters, and an "Embedding model" row in the Workspace Retrieval
card using the existing `ModelSelector` filtered to `ModelType.EMBEDDING` with clear = None.
The two new strings have all eight translations. Nothing reads the column yet — slice 2 is
the chunker/store/build.)*

*(BUILT-READY 2026-12-19, vector slice 2 in source: `WorkspaceVector` in `data/ai/tools` — file
listing via `git ls-files --cached --others --exclude-standard | xargs stat` (bare `find` outside a
repo) with the credential/vendor exclusions and 128 KB cap; the 50-lines/10-overlap chunker
(2,000-char cap, 80 non-ws min, <15-line tail fold, comment-skipping preview); `embedTexts` via
`OpenAIProvider.generateEmbedding` (batches of 32, dimensions 1024 with one retry without, NIM
`input_type` through `customBody`, L2-normalize); `buildIndex` with the 3,000-chunk / 30-per-file
caps, docs/src-before-tests ordering, atomic staging rename into `filesDir/vector/<workspaceId>/`;
`requestBuild` background job per workspace; workspace delete and embedding-model change drop the
index. No caller yet — slice 3 wires the pre-step to it.)*

*(BUILT-READY 2026-12-19, vector slice 3 in source: the pre-step's semantic layer —
`WorkspaceRetrieval.semanticHits`: index compatibility check (schema/model/chunk params),
cached listing diff (≤3 files inline via `WorkspaceVector.updateIndexFiles`, else stale-filtered
index + background `requestBuild`), query = latest user message (250 chars) + tool target
(100 chars) ≤ 400, `embedTexts(inputType="query")` through an LRU-48/15-min cache with a
single-flight map and a 1.5 s timeout (timeout → keyword-only), dot product with floor 0.45 +
top1−0.12, top-10 candidates one per file (two only when sparse), up to 2 semantic slots of the
6-file budget rendering `path:start-end [semantic]: preview`, displacing only a 1-term keyword
file at score ≥ floor+0.08, same-file ±40 lines rule, range dedupe at ≥50% overlap, and the
`semantic: …` Diagnostics stats (cache_hit, singleflight_hit, timeout_fallback, threshold_ok,
sims, deduped, displaced). The wrapper passes the workspace's embedding model id.)*

*(FIXED 2026-12-19 in source: the first live Diagnostics showed `semantic: stale=357` on every
`c28ef11b` call — `buildIndex` only recorded files that produced chunks (and stopped at the
3,000-chunk cap), so the pre-step's listing diff saw every skipped or post-cap listed file as
changed (`old == null`), marked it stale and fired `requestBuild` on each call (c28ef11b: 945
listed vs 588 indexed; a3d9b47b: 4,216 vs 580). `manifest.files` now gets a row for every listed
file — `chunkCount = 0` for cap/unreadable/minified/no-chunk files — and `updateIndexFiles`
re-adds skipped changed files with `chunkCount = 0` under the same minified check.)*

*(2026-12-20, operator: embed only the CHANGED files — the background build is now incremental
too. `buildIndex` checks the saved index first: when its manifest is compatible (schema, model,
chunk params) it diffs the fresh listing against `manifest.files` and re-chunks/re-embeds only
the changed/new files' chunks, drops the deleted files and reuses every other row's saved vector
(`updateIndexIncremental`; fresh chunks stop at `MAX_CHUNKS`, leftover files recorded with
`chunkCount = 0`); the 3-file / 20-chunk inline budget (`updateIndexFiles`) stays as the
synchronous small-diff path. The incremental run logs `update: … re-embedded N chunks (C
changed, D deleted, kept K) in X ms`; `build: indexed …` is now only a missing/incompatible
index. Before this any change touching >3 files fired `requestBuild` and re-embedded all 6000
chunks: 519's batched LiteRT call did not move the ~120 ms per-chunk NPU cost (13 of 188
batches hit the 1024 signature and fell back to per-item, the rest cost the same), so the
failover commit (stale=6, 20:17) and the updater commit (stale=15, 20:50) each cost ~12 min.)*

*(2026-12-20, from the Gemini model survey: the LiteRT provider now asks EmbeddingGemma 2 for
Matryoshka-truncated 256-dim vectors (`EmbeddingOptions(outputSize = 256)`, verified present in
litertlm-android 0.21.0's EmbeddingConfig.kt; the engine re-normalizes when normalize = true) —
the all-files index drops from ~120–170 MB to ~40–55 MB and scans 3× faster, for a small quality
dip; `SCHEMA_VERSION` 4→5 so the index rebuilds at the new dims. The always-failing
`maxInputLength = 2048` NPU/CPU attempts are gone (the bundle's metadata max_input_length is
1024 — the engine picks the smallest signature ≥ the requested value and rejects anything above
the metadata; the plain attempt succeeded in the 519 log after the 2048 one failed), which drops
the `embedding engine init failed on NPU (...2048 exceeds...1024...)` W line. Also confirmed
from the SDK source at v0.21.0: `computeEmbedding`/`computeEmbeddingBatch` are `synchronized`
on the engine, so the background build and a query embed simply queue behind each other (that
queue wait is the 1.5 s `timeout_fallback` seen during builds). Survey answers: on SM8550/HTP
v73 the embeddinggemma-2 family has three `_Qualcomm_SM8550.litertlm` bundles (270m text, 440m
text+vision, 740m text+vision+audio — ours is the smallest and fastest); the other community
embeddings (LFM2.5-350M, granite-311m, Nemotron-3-1B) have no SM8550 NPU build; SM8550 chat
bundles exist (Gemma3-1B-IT q4 ekv1280, gemma-3-270m-it q8, Gemma3-270m QAT Q8_S) but the local
provider is embeddings-only today.)*

*(2026-12-20, operator: index ALL files, and make the build gentle — the 6000-chunk cap is gone
(`MAX_CHUNKS`, `MAX_CHUNKS_PER_FILE = 30`, `MAX_FILE_BYTES = 128 KB` removed; `SCHEMA_VERSION`
3→4 so the old index rebuilds once). The only filter left is text-vs-not: `binaryPath` drops
non-text extensions from the listing (images, archives, fonts, `.so`/`.jar`/`.apk`, audio/video,
db/keystore) and `looksBinary` skips content with NUL/control bytes or a UTF-8 replacement-char
share; `excludedPath` (`.git`, `node_modules`, `dist`, `build`, `.ssh`, `.env*`, `.*lock`,
`hosts.yml`, `.pem`, `.key`) and the minified check stay. The workspace's text corpus is ~4150
files / 1.54M lines / 86 MB → an estimated ~40–60k chunks, ~120–170 MB of vectors.bin, ~80–120
min of NPU time for the first build. Neither the index nor the LiteRT engine stays in RAM when
unused (operator, 2026-12-20): `loadedIndex` reads vectors.bin fresh per call and keeps it only
for the call that uses it (the pre-step or a build), and `LitertLocalProvider` closes its
`EmbeddingEngine` as soon as the last embedding call returns — a whole build holds it open
through `holdEngine`/`releaseEngine` (one hold around `embedAll`, one per `embedTexts`), so the
engine is torn down when the build or the query embed finishes. The background build pauses
between 32-chunk batches and
backs off by battery temperature (`buildBatchPauseMs`: 1 s normally, 8 s at ≥40 °C, 30 s at
≥43 °C, from the sticky `ACTION_BATTERY_CHANGED` `EXTRA_TEMPERATURE`) so the phone can stay in
a pocket while it works.)*

*(RESUMABLE FULL BUILD 2026-12-21 (operator: the first all-files build kept dying with the
app): the full build now persists what it embeds in `filesDir/vector/<ws>.build/` as a
chunk-keyed cache — `vectors.part` holds one record per embedded chunk (32-byte SHA-256 key
of model id + the exact text embedded for it, followed by the dims × little-endian float32
vector) and `meta.json` the model, chunk params, dimensions and input type. The next build
re-chunks the workspace as usual, hashes each chunk text and embeds only the chunks with no
record yet — `build: K/N chunks cached, embedding M`, then the usual `build: indexed … in …
ms` and the partial dir is deleted — so a kill mid-build costs only the batches since the
last one and workspace edits between runs are fine: a changed file's chunks are re-embedded,
every untouched chunk keeps its vector, and chunk order may change freely because lookups
are by key, not by row (this workspace is the repo the assistant edits, so a plan
fingerprint would have invalidated almost every resume). A torn last record is truncated
off. A different model or chunk params wipes the cache and starts from chunk 0;
`deleteIndex` (workspace deleted, model changed) removes it too and the pre-step never
reads it. The LiteRT engine is held once across the whole batch loop; the 32-chunk batches
and temperature pacing are unchanged.)*

*(TUNED 2026-12-19, operator: semantic finds the right files better than term match — `SEMANTIC_SLOTS`
2→3, `DISPLACE_MARGIN` 0.08→0.04 (a semantic hit now pushes out a 1-term keyword file from 0.49
up), `MAX_CHUNKS` 3,000→6,000 (a3d9b47b had only 580 of its 4,216 listed files inside the 3,000
cap). Keyword budget, `MAX_LINES_PER_FILE` and the 0.45 / top1−0.12 floors unchanged.)*

*(2026-12-19: the pre-step now runs only for `workspace_read_file` and `workspace_shell` —
`workspace_write_file`/`workspace_edit_file`'s block was computed before the edit and arrived
after it; they keep their wrapper for `invalidateFile` only.)*

*(FUSED 2026-12-19, after Claude/Gemini/DeepSeek answers: the slot/displacement heuristic is
replaced by file-level weighted RRF — k=12 over a 25-file keyword pool and the top-25 semantic
candidates (one chunk/file) — plus quotas (≥1 semantic file when the lane returned hits, ≥2
keyword files when the pool has two, ≤3 semantic-only files; all six from one lane when the
other is empty). A file in both lanes renders once: keyword lines first, its semantic range only
if >40 lines from every keyword line. Lines are packed round-robin across the selected files.
`dual=N` replaces `displaced=N` in the `inject:` stats. Seen in the three answers but not yet
taken: adaptive semantic floor/noise baseline, keyword IDF/sub-token/definition ranking and
`rg -m 12`, char-based chunk truncation, rerank (all three said skip rerank).)*

*(QUERY 2026-12-19: the semantic query is the user message alone; the tool target joins only
when the message is under 25 chars (so the LRU/first-flight cache hits across the calls of one
turn instead of embedding a different command every time), and the file a `workspace_read_file`
call is about to return is excluded from both lanes (`excludePath`).)*

*(FLOOR 2026-12-19: the semantic floor is adaptive — `max(0.40, top1 − 0.10, bg + 0.08)` where
`bg` is the 50th-highest chunk score of the query (or the lowest when fewer than 50 chunks); the
`threshold_ok` stat now logs `floor=` and `bg=` too. Replaces the fixed 0.45 / top1 − 0.12.)*

*(KEYWORDS 2026-12-19, from the three answers: the tokenizer also splits snake_case; the search
script prints `#DF term df` lines (file count per kept term) before a `\001` sentinel and the
Kotlin side weights matched terms by df bucket (≤3: 3.0, 4–10: 1.8, 11–20: 1.0, 21–30: 0.5;
>30 still dropped), adds +1.0 when a matched term appears in the path and +0.5 for a
declaration/config-key line, returns up to 12 matches per file (`rg`/`grep -m 12`) and greedily
picks the 3 lines covering the most distinct terms (declaration lines first, earlier line on
ties).)*

*(CHUNKER 2026-12-19: a chunk's recorded line range now ends where the 2,000-char cap actually
stopped the window, instead of always claiming start + 50 lines; a line longer than the cap on
its own is skipped and the window after an over-long line skips it rather than re-reading the
same lines; `SCHEMA_VERSION` 2→3 so indexes rebuild with the corrected ranges.)*

*(FOLLOW 2026-12-19: calibration logging from the three answers — the pre-step remembers each
injected file with its lane (kw / sem / both) and semantic score; `observeToolCall` (called from
the tool wrapper for every wrapped workspace call) counts tool calls and logs
`follow: lane=… score=… path=… age=…` when a later read/write/edit targets an injected file
within 3 calls; older pointers are dropped. Use the follow rate per lane/score to set the
floor.)*

*(LOCAL EMBEDDING EXPERIMENT 2026-12-20 RESULT (fire-and-forget workflow `llama-exp.yml`, since
removed, release `llama-exp/b13527`): on the 8 Gen 2 the nomic-embed-text-v1.5
embedding graph runs on Hexagon HTP — 0.391 s vs 3.266 s CPU for 480 tokens / 40 seqs (8.3×),
180 tokens/s; cosine vs CPU 0.99888 and the top-3 retrieval ranking preserved; f16 and Q8_0
agree; needs `search_query:`/`search_document:` prefixes, mean pooling, and outputs are not
unit-norm (L2-normalise client-side). HTP needed libcdsprpc.so + vendor.qti.hardware.dsp@1.0.so
+ libvmmem.so from /vendor/lib64 in Termux. Route chosen by operator: llama.cpp/GGUF (Q4, HF
downloads, one runtime for chat + embeddings) over LiteRT-LM.)*

*(LOCAL LLM RUNTIME — STEP 1 2026-12-20: new `rikkahub/llama-cpp` module — `LlamaCppJni`
(JNI, `llama_jni.cpp`) + `LlamaCppEmbedder` (loads a GGUF via `llama_model_load_from_file` with
n_gpu_layers, context with `embeddings=true` + pooling, `llama_batch_ext` + `llama_process`
DECODE→encode fallback, `llama_get_embeddings_seq`, L2-normalises in Kotlin). `aistack.yml`
gains a step that builds pinned llama.cpp b13527 + the bridge with the snapdragon toolchain
image (CPU + OpenCL + Hexagon) and copies libllama/libggml*/libggml-hexagon/libggml-htp-v73/
libadreno-opencl-kernels/libllamajni into llama-cpp's jniLibs before assemble; `llama` is a new
log section. No provider UI yet — next: local provider + model management tab (HF search/GGUF
metadata, local import), then chat JNI. FOLLOW-UP (operator, 2026-12-20): cache the built
llama.cpp .so files (jniLibs) keyed on LLAMA_CPP_REF + hash of llama-cpp/src/main/cpp so
unchanged builds restore them instead of recompiling in docker every run.)*

*(LOCAL LLM RUNTIME — STEP 2a 2026-12-20: the local GGUF embedding path end-to-end —
`LlamaModelStore` (`filesDir/llama-models/*.gguf`, `local:<file>` ids, import/list/resolve/
delete), `LlamaCppEmbedder(device=…)` selects a llama.cpp device by name substring (`HTP` for
the Hexagon NPU, `GPUOpenCL` for Adreno; gpuLayers 99; empty = CPU) via a NULL-terminated
`llama_model_params.devices`, `WorkspaceVector.embedTexts` branches on the `local:` prefix to
`embedTextsLocal` (embedder cached per file name+mtime, nomic-embed models get the
`search_query:`/`search_document:` prefixes, vectors L2-normalised in Kotlin), and the Workspace
Retrieval card gains a "Local GGUF model" row: Import GGUF (SAF → importModel → selects
`local:<name>`) + Clear (shown only when a local model is selected). Four new strings in all
nine catalogs. Still missing: HuggingFace download tab, model list/delete UI, chat provider.)*

*(LOCAL LLM RUNTIME — STEP 2a FIX 2026-12-20: the first device run of the local GGUF path (501)
crashed in `System.loadLibrary("llamajni")` — `UnsatisfiedLinkError: dlopen failed: library
"libOpenCL.so" not found: needed by .../libggml-opencl.so`. With GGML_BACKEND_DL off, the
snapdragon preset links every backend into libggml.so, and libggml-opencl.so has DT_NEEDED
libOpenCL.so, which an app's linker namespace does not have (Termux worked because it is not an
app-namespace 34 process and the vendor libs were copied into its lib dir). Decision: the in-app
build configures with `-DGGML_OPENCL=OFF` and no longer packages libggml-opencl.so /
libadreno-opencl-kernels.so; CPU stays, Hexagon stays in the build but its `dlopen("libcdsprpc.so")`
is expected to fail the same way from the app namespace — the first run's logcat line
`device 'HTP' not found; using llama.cpp's default device set` vs `device 'HTP' selected for
offload` says which.)*

*(LITE RT EMBEDDING — DIRECTION 2026-12-20 (operator): the NPU embedding engine goes to LiteRT,
and its UI is a provider tab, not a Workspace Retrieval row ("like pure"). The Android 12+
namespace block is per-library and lifted by `<uses-native-library>` in the app manifest —
llama.rn/PocketPal declare `libOpenCL.so` + `libcdsprpc.so` there; the S23+ lists libOpenCL.so
in /vendor/etc/public.libraries.txt, libcdsprpc.so still unconfirmed. Engine: LiteRT CompiledModel
(`com.google.ai.edge.litert:litert` + `com.google.ai.edge.litert:litert-npu-runtime-qualcomm`,
two plugins) + the seven QAIRT files for HTP v73 (libQnnHtp/QnnSystem/QnnHtpV73Skel/Stub/Prepare/
QnnIr/QnnSaver, ~117 MB) from QAIRT 2.52.0.261104, the LiteRT 2.4.1 pin (flutter_litert
`doc/android_compiled_model_npu.md`, validated on SM8550/v73); `useLegacyPackaging = true`
(already on in app); alternative to compare: `com.qualcomm.qti:qnn-runtime` +
`qnn-litert-delegate` (Maven Central, Interpreter + QnnDelegate). Model:
litert-community/embeddinggemma-300m → `embeddinggemma-300M_seq512_mixed-precision.qualcomm.sm8550.tflite`
(190 MB, int4+int8; input 512 int32 = bos text eos padded 0, output 768 floats) +
`sentencepiece.model` (4.7 MB) — tokenizer is ours to supply. UI: provider entry/tab as in pure
(`ProviderSetting.LiteRtLocal`: provider list → configure → models, `LiteRtCatalog` +
`ModelInstall`); the current "Local GGUF model" row in the Retrieval card stays as is for now.
Index identity: the model id must carry the backend (`litert:…-npu` vs `-cpu`) because NPU
mixed-precision vectors drift from CPU; `IndexManifest.modelId` already forces the rebuild.
Note: pure's `local-llm` is LiteRT-LM (`litertlm-android:0.13.1`, `.litertlm` chat bundles) —
its AAR ships libLiteRt.so / libLiteRtClGlAccelerator.so / liblitertlm_jni.so, no QNN libs and
no uses-native-library, so its `System.loadLibrary("qnn_delegate_jni")` probe cannot pick QNN:
copy the provider-tab pattern, not the engine.)*

*(LLAMA.CPP REMOVED 2026-12-20 (operator): the local GGUF runtime is gone from the app — the
`rikkahub/llama-cpp` module (JNI bridge, embedder, model store), the `local:` branch in
WorkspaceVector, the "Local GGUF model" row in the Workspace Retrieval card (4 strings × 9
catalogs), the `:llama-cpp` Gradle dependency, and the workflow's `llama` job / LLAMA_CPP_REF /
llama-jni + llama-log artifacts / LICENSE-llama.cpp + source archive release assets / `llama`
log section. Reasons: the 501 crash (libOpenCL.so not in the app namespace), CPU embeddings
slow enough to lag the phone, and the NPU path is LiteRT now. A workspace still holding
`local:…` in retrieval_embedding_model is ignored (not a UUID) and runs keyword-only until a
provider model is picked.)*

*(LITE RT SLICE A 2026-12-20: dependencies + CI plumbing only, no embedding code path yet.
Pins: `com.google.ai.edge.litert:litert:2.4.1` + `:litert-npu-runtime-qualcomm:2.4.1` (Google
Maven; the NPU AAR sha256 bcdb085afef54baea3624fa6effc98c0535a06aad97e969f7e87b25303e8599d
ships libLiteRtCompilerPlugin_Qualcomm.so + libLiteRtDispatch_Qualcomm.so and its manifest
declares `<uses-native-library android:name="libcdsprpc.so" android:required="false"/>`, so the
manifest merge does that part) and QAIRT 2.52.0.261104 (sha256 e4c88416…, ~3 GB zip from
softwarecenter.qualcomm.com — the pair flutter_litert validates on SM8550). The build job
fetches QAIRT, extracts the seven HTP v73 files into gitignored
`app/src/main/jniLibs-qairt/arm64-v8a` (added as a jniLibs srcDir; useLegacyPackaging is
already on so everything extracts to nativeLibraryDir where LiteRT scans), caches that dir
under `qairt-2.52.0.261104-htp-v73`, and adds a `qairt` log section. Next: the engine slice
(embeddinggemma-300M_seq512_mixed-precision.qualcomm.sm8550.tflite + sentencepiece.model,
provider tab).)*

*(LITE RT SLICE B — EMBEDDING ENGINE + PROVIDER TAB 2026-12-20 (operator: "go ahead"): the
engine is LiteRT-LM `com.google.ai.edge.litertlm:litertlm-android:0.21.0`, whose
`EmbeddingEngine` runs EmbeddingGemma 2 `.litertlm` bundles (tokenizer inside); model picked
for SM8550: `litert-community/embeddinggemma-2-text-270m-litert-lm` →
`embeddinggemma-2-text-270m_Qualcomm_SM8550.litertlm` (HTP v73 precompiled, Apache-2.0; the
CPU bundle is the universal fallback). v0.21.0's WORKSPACE pins LiteRT 2.5.0 + QAIRT
2.53.0.261127, and its POM pulls litert-gpu/litert-ynnpack 2.5.0 with litert excluded — the
app's `litert:2.5.0` supplies libLiteRt.so that liblitertlm_jni.so links; slice A's pins move
2.4.1/2.52.0.261104 → 2.5.0/2.53.0.261127 (zip sha256 8984f54e…). Provider:
`ProviderSetting.LiteRtLocal` (`@SerialName("litert_local")`, id `7a3f0c9e-…`, default entry
"Local · LiteRT"), `LitertLocalProvider` registered as `litert_local` — `generateEmbedding`
runs `Backend.NPU(nativeLibraryDir)` then falls back to CPU; `Model.modelId = litert:<file>`
under `filesDir/litert-models/` (`LitertModelStore`; import via SAF in
`ProviderConfigureLiteRt`); `EmbeddingGenerationParams.inputType` picks the EmbeddingGemma 2
task prefix (`task: search result | query: ` / `title: none | text: `). WorkspaceVector needs
no local branch: the workspace embedding model is an ordinary provider Model UUID.)*

*(LITE RT SLICE B FIX 2026-12-20: 507 failed in `:app:mergeGithubReleaseNativeLibs` — two
`lib/arm64-v8a/libLiteRt.so` inputs, from `litert-2.5.0` and `litert-ynnpack-2.5.0`, and
`litert-ynnpack` is a transitive of `litertlm-android` 0.21.0 (its POM excludes `litert` from
`litert-gpu` for exactly this reason). Fix: drop the explicit `:litert` dependency; the
`libLiteRt.so` that `liblitertlm_jni.so` links now comes from `litert-ynnpack`'s AAR. The
`litert = "2.5.0"` version stays for `litert-npu-runtime-qualcomm`.)*

*(LITE RT SLICE B FIX 2 2026-12-20: 508 failed in `:ai:compileReleaseKotlin` — the LiteRtLocal
KDoc wrote `filesDir/litert-models/*.litertlm`, and Kotlin block comments nest, so the `/*` in
`*.litertlm` opened a nested comment that swallowed the rest of ProviderSetting.kt (Unresolved
reference `LiteRtLocal` everywhere, "Unclosed comment" at EOF). Reworded to `<name>.litertlm`.)*

*(LITE RT PROVIDER TAB REMOVED + ON-DEMAND MODEL DOWNLOAD 2026-12-20 (operator): there is only
one local model, so the Local · LiteRT provider tab is gone — `SettingProviderPage` filters
`ProviderSetting.LiteRtLocal` out of the providers list, `ProviderConfigureLiteRt` (models list
+ SAF import) is deleted and its four `setting_provider_litert_*` strings dropped from the nine
catalogs. The built-in descriptor lives in `DefaultProviders` (`LITERT_EMBEDDING_MODEL`, fixed
id `3f6d9b1c-…`, `litert:embeddinggemma-2-text-270m_Qualcomm_SM8550.litertlm`, "EmbeddingGemma
2 270m (NPU)"); `SettingsNormalization.withBuiltInDefaults` adds it to the LiteRtLocal provider
when a settings has no model with that modelId (an imported one with the same modelId is kept,
so its Model.id and the workspace reference stay valid) and `DEFAULT_PROVIDERS` carries it for
fresh installs. In the workspace Retrieval card, picking the local model — or the card's "not
downloaded" row — asks first (`AlertDialog`), then
`WorkspaceDetailVM.downloadLocalEmbeddingModel` streams the bundle from
`huggingface.co/litert-community/embeddinggemma-2-text-270m-litert-lm` (207,896,576 bytes,
Apache-2.0) into `filesDir/litert-models` through `.partial` + rename and reports progress; the
row shows `Downloading… N%`, an error row on failure, and disappears once the file is in the
store. Seven new `workspace_detail_retrieval_local_*` strings in the nine catalogs. Later the
same day the picker itself is gone (operator: "the embedding model choosing is still there. It
should be gone"): the Retrieval card has no `ModelSelector`; `WorkspaceTools` always uses
`LITERT_EMBEDDING_MODEL_ID` when retrieval is on, `SettingsNormalization` sets LiteRtLocal's
models to exactly `[LITERT_EMBEDDING_MODEL]` (replacing an old imported same-modelId entry so
the fixed id exists in existing settings), flipping the retrieval switch on without the file
opens the download dialog, and the card shows the model row ("Embedding model / EmbeddingGemma
2 270m (NPU)") or the download / progress / error rows instead;
`WorkspaceDetailVM.setRetrievalEmbeddingModel` removed, `workspace_detail_retrieval_embedding_desc`
reworded in the nine catalogs.)*

*(NVIDIA `data:` REWRITE REMOVED 2026-12-20 (operator): the content-screen workaround in
WorkspaceVector — rewriting `data:` to `data :` in NVIDIA embedding inputs plus its
`embedding: rewrote data: …` Diagnostics line — is gone; the NVIDIA `input_type` custom body
stays.)*

*(LITE RT NPU EMBEDDING — FIRST DEVICE RUN 2026-12-20: 511 on the S23+ with
`embeddinggemma-2-text-270m_Qualcomm_SM8550.litertlm` imported → `LitertLocalProvider:
embedding engine on NPU: …` at 18:15:31.8 (NPU init passed: Backend.NPU(nativeLibraryDir),
dispatch lib and QAIRT 2.53 matched), then ~4 s later the process died and restarted
(`DiagnosticLog: ----- app started -----` 18:15:35.6) with no app-level error — a native
crash or a process kill during the first embed batch (buildIndex → embedAll →
computeEmbedding). No crash trace yet (Diagnostics ring only holds app Log). Added trace
lines around computeEmbedding (inputs/type/maxChars, progress every 8) for the next run;
the deciding evidence is `adb logcat -d -b crash` (signal + lib) and the litert/qnn lines.)*

*(LITE RT NPU EMBEDDING — CRASH DIAGNOSED 2026-12-20: the 511 crash was not the NPU. Tombstone:
`SIGABRT`, abort message `No pending exception expected: java.lang.ClassNotFoundException:
com.google.ai.edge.litertlm.InputData$Audio`; backtrace `art::Thread::AssertNoPendingException`
← `JNI::FindClass` ← `liblitertlm_jni.so` `nativeComputeEmbedding+52` ←
`LitertLocalProvider.generateEmbedding`. R8 shrinking (release `optimization.enable`) removed the
`InputData` subclasses the Kotlin code never references (only `InputData.Text` is used);
the native code FindClass-es `InputData$Audio` by name, gets null + a pending
ClassNotFoundException, and ART aborts when JNI returns. `-dontobfuscate` keeps names but not
classes. Fix: `-keep class com.google.ai.edge.litertlm.** { *; }` in
`app/src/main/keepRules/rikkahub.keep` (AGP 9 combines that dir into R8's rules; pure carries
the same rule for its local-llm). With the keep rule the JNI entry never ran on the NPU yet —
the next build is the first real HTP compute test.)*

*(LITE RT NPU EMBEDDING — FIRST SUCCESSFUL RUN + LENGTH LIMIT 2026-12-20: 517 with the keep
rule: `embedding engine on NPU: …`, batches of 32 through the engine (`embedding 1/32 … 32/32
ok (dims=768)`), ~24 batches in ~90 s (~3.5 s per 32 chunks, ~110 ms per ~500-token chunk),
then `build failed … ComputeEmbedding failed: INVALID_ARGUMENT … Input sequence length (1652)
exceeds maximum supported signature length (1024)`. LiteRT-LM's `EmbeddingMetadata.max_input_length`
is 1024, so the engine loads only signatures up to 1024 (the bundle has 128…8192; issue
#4179); dense 2000-char chunks exceed 1024 tokens. Fix: `EmbeddingEngineConfig(maxInputLength
= 2048)` — attempts NPU, NPU without override, CPU with/without — and `embedOne` trims a text
proportionally when the error still names a token overflow (then retries).)*

*(LITE RT NPU EMBEDDING — INDEX BUILT 2026-12-20: 518 finished the build — `build: indexed 1127
files (3092 listed without chunks), 6000 chunks, dims=768 in 735463 ms` (~122 ms/chunk; the
SM8550 bundle appears to carry no signature above 1024, so the maxInputLength=2048 attempt is
rejected and the NPU-without-override one wins — `over 1024 tokens … trimming` lines show
embedOne trimming the dense chunks). The semantic lane then returned `[semantic]` hits in a
tool result. Operator: 735 s is too slow and the per-batch / per-8-input trace lines flood
Diagnostics. Change: `computeEmbeddingBatch` — one native call per 32-input batch (LiteRT-LM
groups text-only requests into the bundle's batched signatures), with the per-item trim path as
the overflow fallback; logs cut to the engine line + one `embedding: trimmed K/N inputs`
summary per call.)*

## The chroot runner — root for the jail, never for the agent (planned 2026-12-21)

**The goal.** PRoot is ptrace-based: every syscall takes a trap. On the S23+ (SM-S916B,
5.15.197, temporary root kept on S916BXXUAGZIF via DirtyFrag) the same rootfs can run as an
ext4 loop image under `/data/local/linux/rootfs.img` (outside the app's private dir, so
app upgrades keep it), mounted in a private mount namespace and entered with `chroot` —
native speed. Root is used by a fixed launcher for one instant (mount, drop, lock); the
agent shell never sees uid 0.

**Where it plugs in.** `WorkspaceShellRunner` (`workspace/src/main/java/me/rerere/workspace/
WorkspaceShellRunner.kt`: `execute` / `startBackground` / `terminalLaunch`) has
`ProotShellRunner` today; the chroot runner is a sibling (`ChrootShellRunner`) used when
root + the image are present, falling back to PRoot when they are not.
`LocalWorkspaceBackend` keeps the same interface.

**The wrapper.** `su` runs one fixed, root-owned 0700 script outside the workspace
(`/data/local/tmp/…`); the command travels on stdin as data — never `su -c "<AI string>"`.
Inside: `unshare -m`, loop-mount the image `nosuid,nodev,exec,noatime`, minimal tmpfs `/dev`
(null/zero/urandom + pts), no `/data` / `/sdcard` / `/system` / `/dev/block`, then
`setpriv --reuid --regid --clear-groups --inh-caps=-all --ambient-caps=-all
--bounding-set=-all --no-new-privs --reset-env` and `exec /bin/sh -c "$cmd"`. No su/sudo
inside the image. `id -Z` inside the jail is `u:r:su:s0` (the uid drop does not change the
SELinux domain) — SELinux is not the boundary, the mount list is.

**Network:** off by default — no gid 3003 (aid_inet) / 3004 (aid_net_raw); the
paranoid-network check reads the process groups. Network runs get an allowlisted route or
go to the homelab.

**Ownership, A vs B — gated on one device check.**
- A: chroot drops to the app UID (10408:10408 on the S23+; its workspace dirs are
  `u:object_r:app_data_file:s0:c152,c257,c512,c768`) and `/workspace` is the app's own
  `filesDir/workspaces/<root>/files` bind-mounted in — the app keeps `localFiles=true`
  (file browser, SAF provider, FileProvider sharing unchanged); the LINUX area has no host
  path and goes through the runner.
- B: a dedicated unprivileged uid inside the image owns everything; `sshd`/HTTP on
  127.0.0.1 and the app's existing SSH backend (`localFiles=false`, as SSH today).
- The gate: a file created by `su → chroot --userspec=10408:10408` in the app's dir must
  carry the app's MCS categories. The first device attempt failed on the chroot binary
  (busybox `chroot` has no `--userspec`; use Termux GNU coreutils or `setpriv` inside).
  Not yet answered.

**Decisions (operator, 2026-12-21).** The deploy key stays in the jail (the workspace home
as today — the SSH/gh credentials are not moved out). The per-call cost of
`su + unshare -m + binds + setpriv + sh` per `workspace_shell` call is unknown — measure it
once the wrapper runs (`time true` through the wrapper vs PRoot); if it matters, the
daemon design (B: one long-lived process holding the namespace, app talks over 127.0.0.1
via the SSH backend) is the answer.

**The ceiling.** Keeping temp root means the 5.15.197 kernel stays unpatched (DirtyFrag /
Copy Fail), so the jail bounds LLM mistakes, `rm -rf`, and casual app-data reads, not
hostile code. Untrusted repos / MCP servers go to the homelab over the existing SSH
backend.

**Slices.** 1. `ChrootShellRunner` skeleton + root/image detection + fallback (no change
without root). 2. Rootfs location + idempotent bootstrap (mount checks, namespace, mounts).
3. File access for the LINUX area + terminal launch through the launcher. 4. This doc.

**Status (2026-12-21).** Slice 2 is built (557) and live on the device:
`workspace/src/main/java/me/rerere/workspace/ChrootShellRunner.kt`, wired ahead of
`ProotShellRunner` in `RepositoryModule` (Diagnostics tag `WorkspaceChroot`).

- **Detection**: `availability()` asks the first existing `su` candidate
  (`/system/bin/su`, `/data/adb/ksu/bin/su`) for `id -u` (fixed probe, 2 s timeout) once per
  process; a device without a su binary never runs anything.
- **Bootstrap** (once per process per workspace, idempotent): a constant `su -c` command
  reads the wrapper from stdin and writes the root-owned 0700
  `/data/local/linux/chroot-run.sh` (shared); then `su -c 'sh -s'` gets the seed script,
  which derives the workspace root from `$SRC` (`.../workspaces/<root>/linux`) and uses a
  **per-workspace rootfs** `/data/local/linux/ws/<root>/root` (the wrapper derives `<root>`
  from the request's FILES path the same way) with marker
  `/data/local/linux/ws/<root>/.seeded`. The seed exits early only when the marker and
  `<root>/{bin/sh,tmp,var/tmp}` all exist (a killed or partial copy is wiped and redone)
  and otherwise copies **that workspace's own** PRoot rootfs there (so each workspace keeps
  its own rootfs contents — tools, `/root/.ssh`, …), replaces the `.l2s.*` links that point
  back into the app rootfs with real copies, creates `tmp`/`var/tmp` when the source has
  none (`WorkspaceManager.cleanupAllTempDirs` deletes the PRoot rootfs's tmp at app start),
  chowns root and chmods: directories 755, `/tmp` + `/var/tmp` 1777, the workspace dir 0700,
  then writes the marker. The seed also appends `workspace:x:10408:10408::/root:/bin/bash`
  to `/etc/passwd` and `workspace:x:10408:` to `/etc/group` when missing (id/ssh look the
  uid up; ssh refuses to run for an unknown uid) and `chmod 644 /etc/resolv.conf`
  (RootfsPatcher wrote it 0600 root; DNS needs a readable resolver).
  The app's KernelSU profile needs `CAP_CHOWN` + `CAP_FOWNER` for `cp -a`'s
  chown, the directory chmod on app-owned files and the final chown, and `CAP_MKNOD` for the
  wrapper's `/dev` tmpfs nodes — KernelSU snapshots a template into the app's profile at
  assignment time, so after editing the `AIStack` template it must be re-applied to
  `dev.aistack`.
  Ownership: the **system tree stays
  root-owned** (the wrapper runs `<root>/usr/bin/setpriv` as root, so an agent-writable rootfs
  would let the shell replace it); the jail's `/root` home, `/tmp` and the bind-mounted
  `/workspace` are writable by 10408 like PRoot was. Consequence: `apk add`/`apt` into the
  system tree no longer works inside chroot (it still does in the PRoot fallback; in chroot
  the agent installs under `/workspace` or `/root`, and root-level setup — packages, `/etc`
  — belongs in the PRoot rootfs, which is the seed source). Re-seeding after PRoot-side
  changes: delete `/data/local/linux/ws/<root>/` and restart (design for automation in
  "Re-seed automation" below, planned 2026-12-28). The
  old shared `/data/local/linux/root` is obsolete.
- **Execute**: the request is ONE stdin line of seven base64 fields
  `FILES CWD CMD STDIN MOUNTS MODE SESSION` ("-" = empty) ending in `\n` (EOF without a newline makes the
  wrapper's `read` return nonzero); the `su -c` string is the constant wrapper path
  only, never AI input. The wrapper resolves the per-workspace rootfs from FILES
  (`/data/local/linux/ws/<root>/root`), binds the files dir at its `workspace/`, mounts a
  minimal tmpfs on its `dev/` with `mknod`'ed null/zero/full/random/urandom (and `tty`, slice 3) and a 1777
  `dev/shm` (Android toybox `mount` only autodetects a bind for reg-on-reg / dir-on-dir, so
  binding `/dev/null` fell into its losetup path; this needs **CAP_MKNOD** in the profile),
  binds the context's
  extra bind mounts (`/skills`, `/upload`, …), runs `chroot /usr/bin/setpriv --reuid=10408
  --regid=10408 --clear-groups --inh-caps=-all --ambient-caps=-all --bounding-set=-all
  --no-new-privs --reset-env /bin/sh -c <script>`, and an EXIT trap unmounts everything (the
  next call also unmounts before binding, so a killed wrapper cannot wedge the rootfs).
  `cwd` is validated (no leading `/`, no `..`, no quote or
  newline); the app serializes foreground calls with a lock because `/workspace` is one
  mount point on the shared rootfs (sessions get their own root, slice 3).
- **Fallback**: PRoot when su is unavailable/refused, the bootstrap fails, the wrapper exits
  125 with the last stderr line starting `chroot-run:` (earlier noise on stderr is fine), or
  the process cannot start. A timeout kills only the `su` process (children may finish on
  their own and the next call cleans the mounts). Background commands and the terminal are
  on PRoot until the workspace opts in and until slice 3 (below); a background start that
  does not get its session pid file falls back to PRoot too.
- Logs: `chroot: root available (<su>)` / `chroot: unavailable (<reason>)`,
  `chroot-bootstrap: seeded …` or `rootfs present`, `chroot: wrapper rejected the call …`,
  `chroot: workspace l2s repair …`.
  Unit tests in `workspace/src/test/.../ChrootShellRunnerTest.kt` cover detection, fallback
  delegation, the request encoding and the script constants; `WorkspaceL2sRepairTest`
  covers the workspace `.l2s` repair.

**Opt-in (2026-12-21, operator).** The chroot runner is opt-in per workspace: the workspace's
Basic page gains a "Chroot runner (experimental)" switch (next to Compatibility mode, inside
the rootfs card) that is only shown while Developer mode is on (`Settings.developerMode`,
`WorkspaceDetailPage.kt`). `WorkspaceEntity.chrootEnabled` (column `chroot_enabled`, default
0, hand-written `Migration_38_39`) is the only gate: until it is on, `execute`,
`startBackground` and `terminalLaunch` all delegate to the PRoot runner without probing su
(`WorkspaceShellContext.useChroot` / `WorkspaceTerminalContext.useChroot`). The Rootfs install
button stays: the chroot rootfs is seeded from the PRoot rootfs and PRoot is the fallback.
Turning developer mode off only hides the switch; the stored flag keeps governing execution.

**PRoot fallback switch (2026-12-22, operator).** The fallback to PRoot is now per workspace: a
second switch directly under the chroot switch (`workspace_detail_chroot_fallback`, developer
mode only, enabled only while the chroot switch is on) decides what a chroot failure does.
`WorkspaceEntity.chrootFallbackEnabled` (column `chroot_fallback_enabled`, default 1,
hand-written `Migration_39_40`, AppDatabase version 40) is plumbed as
`WorkspaceShellContext.fallbackToProot` / `WorkspaceTerminalContext.fallbackToProot` through
`WorkspaceRepository.backendOf`, `LocalWorkspaceBackend`, `WorkspaceManager` and
`WorkspaceTerminalSessionManager`. **On (default, existing behaviour):** root unavailable,
bootstrap failure, wrapper rejection or exec failure run the call on PRoot as before. **Off:**
the failure is returned instead of silently changing the execution environment — `execute`
returns exit code 125 with an empty stdout and `stderr = "chroot: <reason> (PRoot fallback
disabled)"`, `startBackground` and `terminalLaunch` throw
`ChrootUnavailableException("chroot: <reason> (PRoot fallback disabled)")` (the model sees the
message, the terminal tab shows it as its start error). Reasons: `root unavailable (<detect
reason>)`, `rootfs bootstrap failed`, `exec failed (<message>)`, `wrapper rejected the call
(<wrapper stderr>)`, `background wrapper rejected the call (<log tail>)`, `background exec
failed (<message>)`. Diagnostics logs `chroot: <reason>; PRoot fallback disabled` (the old
`…; falling back to PRoot` lines are unchanged when the switch is on). The switch only applies
when the chroot switch is on: with chroot off a call is a PRoot call, not a chroot failure.
Unit tests cover the refusal on all three entry points and that the switch is ignored with
chroot off. Device-verified (operator).

**Runner mode in the environment (2026-12-22).** Scripts can tell which runner is executing
them without guessing: `ProotShellRunner` exports `WORKSPACE_MODE=proot` (in its `env -i`
base vars, so exec, background and terminal all get it) and the chroot wrapper exports
`WORKSPACE_MODE=chroot` (`env -i` for the terminal, the `SCRIPT` exports for exec and
background). A chroot request that falls back runs through `ProotShellRunner` with the same
context (`useChroot` still true), so it gets `WORKSPACE_MODE=proot` **and**
`WORKSPACE_CHROOT_FALLBACK=1` — a script can never read `chroot` while the command is on
PRoot. When the variable is unset (outside the app, e.g. CI) the structural probe is `/proc`:
PRoot mounts the host `/proc`, the chroot leaves it an empty dir, so
`[ -r /proc/self/status ]` means proot and its absence means chroot; `/data` is not a signal
(nothing binds it). Convention for scripts:

```sh
workspace_mode() {
  if [ -n "${WORKSPACE_MODE:-}" ]; then echo "$WORKSPACE_MODE"; return; fi
  if [ -r /proc/self/status ]; then echo proot; else echo chroot; fi
}
```

Read the variable first; only PRoot can install into the system tree (`apk`/`apt`), so a
PRoot-only job checks `workspace_mode` and exits with a message on chroot instead of trying.
Scripts report their own mode in a header line (`mode: $(workspace_mode)`) rather than the
runner printing a banner into every command's output.

**`/tmp` is the workspace temp dir in both runners (2026-12-22).** The 576 device log showed
the first chroot-only break of a feature that works on PRoot: `WorkspaceVector.listFiles`
writes `/tmp/rikkahub-list-<id>.txt` in the jail and the app reads it through
`resolveRootfsPath`; the chroot wrapper binds `/tmp` to the workspace temp dir (`$WDIR/tmp`)
while `resolveRootfsPath` resolved `/tmp` to `<rootfs>/tmp`, so listing failed
(`read failed: File does not exist: /tmp/rikkahub-list-<root>.txt`, `build: no files`, the
vector index stayed empty, `sem=0/0`). Fixed by making `/tmp` the same host dir on both
runners: `ProotShellRunner.prootArgs` now binds `tempDir:/tmp` (its exec/background pid files
and background logs live under `tempDir/rikkahub/...` instead of `<rootfs>/tmp/rikkahub/...`;
the in-jail paths and the `logPath` shown to the model are unchanged) and
`WorkspaceManager.resolveRootfsPath` maps `/tmp[/…]` to `tempDir(root)`. Scratch writes under
`/tmp` (`rikkahub-list-*`, `rikkahub-df-*`) are now readable by the app on either runner and
wiped by `cleanupAllTempDirs` at app start. Device-verified (operator).

**Slice 3 — background commands and the terminal in the jail (2026-12-21).** Source-verified
(unit tests written, not run by CI); no device run yet. `execute` still uses the shared
per-workspace rootfs under `execLock`, but the mounts there are global: the next foreground
call's trap unmounts `/workspace` and `/dev` under a running consumer. So a background
command or a terminal tab gets a **private session root**
`/data/local/linux/ws/<root>/sessions/<id>/root`: real dirs for the mount points
(`workspace`, `tmp`, `root`, `dev`) plus one relative symlink per top-level entry of the
shared rootfs into `/shared` (a bind of `/data/local/linux/ws/<root>/root`). No copy: the
system tree is the same root-owned files, `/root` is bound from the shared rootfs (writes
persist), `/tmp` is the workspace temp dir and `/dev` is a fresh tmpfs. Session ids come
from the app (`bg-<taskId>`, `term-<8 hex>`) and are charset-validated by the wrapper.

- **Request**: `MODE` is `exec`, `term`, `forget` or `kill`; `SESSION` is `-` (shared
  rootfs, foreground) or a session id. `exec` + a session is a background command (same
  script as a foreground call, no stdin); `kill` carries a validated pid list in `CMD`.
- **Long-lived process**: for session modes the wrapper writes the session's pid file
  (`sessions/<id>/pid`, for debugging), takes an **flock on `sessions/<id>/lock`** (fd 9,
  inherited across the exec and by every child) and then `exec`s `chroot … setpriv … /bin/sh`,
  so the process pid is the jailed shell's and the exit status is the command's.
  **mksh closes `exec n>` fds on exec (2026-12-23, device probe):** `/system/bin/sh` is
  mksh, which marks fds above 2 opened by `exec n>` close-on-exec for every child command —
  a plain `exec 9>` + `flock -n 9` gets EBADF in `flock`, and the exec'd shell would lose
  the lock (a live session reading as dead). fd 9 is passed with a dup-self redirection
  `9>&9` (mksh IODUPSELF clears close-on-exec for that one command): `flock -n 9 9>&9` and
  `exec chroot … 9>&9` on both session exec sites; confirmed on device that `9>&9` reaches
  a child and crosses `exec`. An EXIT trap
  `purge_session`s the session if setup fails before the exec; a successful `exec` replaces
  the shell, so the trap does not run. Session mounts stay attached after the shell exits
  and are removed by the **stale-session sweep** at the start of every wrapper call: a
  session whose lock is free (`flock -n 8 8<lock` succeeds — the test child's fd closes on
  exit, so a free lock is not kept) is unmounted (all `/proc/mounts` entries under its dir,
  deepest first) and `rm -rf`'d — only after re-reading `/proc/mounts` and finding nothing
  left, so a stuck bind can never turn `rm -rf` into a delete of `/workspace`. A session
  dir without a `lock` file (made before the lock protocol) is treated as stale. If
  `flock` is missing nothing is swept (leaving a dir is safer than unmounting a live one).
  **Device check 2026-12-25 (operator):** with the terminal tab open the session
  (`term-2444f085` under workspace `a3d9b47b…`, ten mounts incl. the tmpfs `/dev`) stayed
  listed across a foreground workspace shell call (the lock held); after the tab was closed
  one foreground call (an `id` run) swept it — the next check showed the `sessions` dir
  empty and `grep sessions /proc/mounts` empty.
  **Why not `/proc/<pid>` (564 device bug, 2026-12-22):** the first sweep checked
  `[ -d /proc/$pid ]`, but Android mounts `/proc` with `gid=3009,hidepid=2` and the wrapper
  runs as uid 0 with the AIStack profile caps (no `CAP_SYS_PTRACE`, groups none) — a
  uid-10408 shell's `/proc/<pid>` is invisible to it, so every live terminal/background
  session read as dead: the next wrapper call (any foreground `workspace_shell`) unmounted
  the live session's `/dev`, `/tmp`, `/root`, `/skills`… (the shell's root and cwd keep
  `shared` and `workspace` busy, so those stayed and the dir printed
  `chroot-run: session kept (mounts active)` on every later call). Observed on device: two
  `bash -i` processes alive (`Ss+`, ppid = the app) while `/proc/mounts` showed only
  `shared` and `workspace` left under their session dirs. The lock is owned by the session's
  processes only, so no visibility of other uids is needed.
- **Background command**: `ChrootShellRunner.startBackground` writes the request, waits for
  the pid file the jailed shell writes at `/tmp/rikkahub/chroot/<session>.pid` (the
  workspace temp dir on the host; uid 10408 writes it as the first line of SCRIPT, so root
  never writes into the agent-writable dir) right before `cd`/the command, and returns
  `ChrootBackgroundCommand`; no pid file
  and an exited process means the wrapper rejected the call → PRoot fallback, the wrapper's
  stderr (flattened to 300 chars) is logged. The log is `$TMPDIR/rikkahub/background/<id>.log`,
  shown to the model as `/tmp/rikkahub/background/<id>.log` like PRoot's. `kill` →
  `terminateChroot` (`ChrootTermination.kt`): the app walks same-uid `/proc/<pid>/stat` PPid
  from the jail pid and sends the tree to the wrapper's `MODE=kill` request
  (`ChrootShellRunner.runKillRequest`), where the wrapper chroots into the workspace rootfs,
  `setpriv`s to 10408 and runs `kill -TERM`, `sleep 0.5`, `kill -KILL` (same uid and domain
  as the targets). **Why not from the app (2026-12-23 device run):** the jailed shell is
  `u:r:ksu:s0`; KernelSU's policy gives other domains only `ksu:process sigchld`, so the
  app's `Os.kill` got EPERM and `terminateChroot` silently signalled nothing (the task stayed
  running, pid alive); the root wrapper cannot do it either - no `CAP_KILL` in the AIStack
  profile (uid 0 vs 10408) and hidepid hides uid-10408 `/proc` from it. A uid-10408
  ksu-domain shell (what `MODE=kill` execs) can: it killed the stuck shell on device.
  **596 kill.log explained it:** the app's tree walk returned only the root pid (it cannot
  read `/proc/<pid>/stat` of ksu-domain tasks), and the helper's `kill ... 2>/dev/null`
  failed inside the chroot (no `/dev` mounted there): a failed redirection skips the command,
  so both kills never ran while the wrapper exited 0. Fixed in 597: `MODE=kill` builds a
  private root at `/data/local/linux/.kill.$$` (binds of the rootfs's bin/lib/usr plus
  `/proc`), setprivs to 10408 and runs `kill.sh`, which walks `/proc/<pid>/stat` itself to
  expand the PPid tree from the given pids (the app now sends only the root pid), then
  TERM / `sleep 0.5` / KILL, no `/dev/null` redirects.
  **597 probe:** the helper now ran and died with SIGSEGV (exit 139); bisected from Termux full
  root on the same private chroot: bare dash/setpriv fine, `--no-new-privs`, caps flags and
  `--bounding-set=-all` fine, only `setpriv --reset-env` segfaults without `/etc` in the minimal
  root (A/B/D/E=0, C=139). Fixed in 599: the kill helper's setpriv drops `--reset-env` (kill.sh
  sets its own PATH). **599 verified on device:** setpriv (no --reset-env) + kill.sh in the
  private root signalled the session - kill #1 root=20583 ok=true (only the KILL pass's harmless
  `No such process` stderr), both the shell and its sleep child gone, task killed exit 143 (TERM);
  600 removes the temporary kill.log diagnostics and the onResult plumbing.
  **600 reaper test (force-stop with a jailed sleep running):** the app process died, the orphan
  stayed alive, and Diagnostics showed no `chroot: reaped` line - the app-side scan cannot read
  `/proc/<pid>/root` (or `/proc/<pid>/stat`) of ksu-domain tasks (SELinux), same denial as the old
  tree walk; hidepid still lets the app LIST the uid-10408 pids. So scanning moved into the
  wrapper: `MODE=reap` (no CMD) reuses the private chroot, binds /proc, setprivs to 10408 and runs
  a reap script that readlinks `/proc/<pid>/root` (a shell command, not a coreutils builtin),
  picks every process rooted under `/data/local/linux/ws/`, prints `reap: <pids>` (or
  `reap: none`) and then TERM / sleep 0.5 / KILL; `ChrootShellRunner.runReapRequest` returns the
  count and `reapOrphanedChrootProcesses` tries each workspace's files dir until one answers. The
  orphan pids were killed by hand for that test. Built in 601. **Device check 2026-12-25
  (operator):** a jailed background `sleep 600` (pid 28425, tool task f74ebcb8) survived a
  force-stop; the next app start logged `chroot: reaped 2 orphaned jail process(es)`
  (10:46:36) and a foreground `kill -0 28425` said `No such process`. The
  jail has no pid namespace: a command that daemonises (reparents to init) escapes the tree
  walk, and `execute` timeouts still only kill `su` (slice 2 note).
- **Terminal**: the process on the pty is `su -c <wrapper>` (`LocalPtyTransport` in
  `ChrootTerminalTransport`, app module). The wrapper sees `[ -t 0 ]`, runs `stty -echo`,
  prints the handshake marker `ESC ] 0 ; chroot-ready BEL` and only then `read`s the request
  line; it restores echo after the read. The transport (`ChrootTerminalTransport`) swallows
  output up to and including the marker, writes the request line, then passes everything
  through and lets user input through only after the request went out (input typed earlier
  is queued, ≤ 4 KB) — so typing can never be read as the request and the request is never
  echoed. If the marker does not appear within 4 KB (su refused, wrapper died) the captured
  output is passed to the terminal and the request is never sent. Then the wrapper `exec`s
  `setpriv … /usr/bin/env -i HOME=/root PATH=… TERM=xterm-256color LANG=C.UTF-8
  LC_ALL=C.UTF-8 USER=workspace /bin/sh -c 'cd /workspace; exec /bin/bash -i'` (or `/bin/sh`
  when the rootfs has no bash). `/dev/tty` (char 5:0) is now in the jail's `/dev` so the
  interactive shell can take the terminal (`setpgid` + `tcsetpgrp` succeed because the shell
  is still in the pty's session) and ssh/less/git prompts can open it. No automatic PRoot
  fallback once the pty is up: a wrapper rejection shows in the terminal; `availability()`
  and bootstrap failures at `terminalLaunch` time still fall back to the PRoot launch.
  `terminalLaunch` may run the bootstrap, so the session manager calls it on
  `Dispatchers.IO`.
- **Bootstrap** is now entered from execute, background and terminal: `ensureBootstrapped`
  serializes it (`bootstrapLock`) instead of relying on `execLock`; the `.l2s` repair runs
  once per process per workspace for all three.
- **564 device run (2026-12-22)** — the terminal path works: the switch on, a tab opened,
  `id` → `uid=10408(workspace)`, prompt `workspace@localhost:/workspace$`, `tty` says "not a
  tty" (expected: `ttyname()` needs `/proc/self/fd`, the jail has no `/proc`), `sleep 100` +
  `^C` interrupts the job and bash returns to the prompt, `set -o | grep monitor` → `on`
  (job control is on; bash is the pty's session leader and owns the terminal). One reported
  "frozen" was a CTRL-latched paste (the terminal page's CTRL extra key stays latched until
  tapped again; a pasted `s` with CTRL on is `^S` = XOFF and stops tty output in cooked
  mode), not the runner — a second tab did not freeze. What the run did expose: the
  stale-session sweep used `/proc/<pid>` and therefore tore down live sessions (see "Why not
  `/proc/<pid>`" above); fixed in 565 with the flock lock.
- **564 background-command run (2026-12-22)**: `workspace_shell` with `run_in_background`
  returned a task id and the task finished with exit code 0, but its `id` printed
  `uid=0(root) gid=0(root) groups=0(root),1077(...),3003(...)…` — the PRoot fake root, i.e.
  the chroot background start had fallen back to PRoot. Cause: `ChrootShellRunner.startBackground`
  set `.redirectInput(File("/dev/null"))` on the `su` process while also writing the request
  line to its stdin; the wrapper read EOF from /dev/null, died with `incomplete request`, never
  wrote the session pid file, and the app fell back to PRoot as designed. Fixed: no
  redirectInput on that process (the request is the pipe); the wrapper sets the jail's own
  stdin to /dev/null itself in its `exec chroot … < /dev/null`. Not yet re-run on device
  (needs the next build).
- **564 run, 17:08 app process (after the app was killed while gaming)**: every chroot call
  fell back to PRoot with `chroot: wrapper rejected the call (mount:
  '/data/user/0/dev.aistack/files/tool_outputs'->'…/root/tool_outputs': No such file or
  directory chroot-run: bind failed: /tool_outputs)` — the *source* dir was gone. Upstream's
  `RikkaHubApp.cleanupToolOutputs()` (IO coroutine at app start) does
  `File(filesDir, "tool_outputs").deleteRecursively()` and deletes the **directory**; Koin's
  `bindMounts` only `mkdirs()` it when `WorkspaceManager` is first built, so whether the dir
  survives the start is a race (it survived earlier starts, not this one). PRoot never noticed
  because `ProotShellRunner.prootArgs` adds `-b` only `if (mount.source.exists())`; the
  wrapper's extra-mount loop tried the bind unconditionally and died, so every call fell back
  to PRoot (the operator's log shows the rejections from 17:08:44 on; the switch was never
  off). Fixed in the wrapper: a mount whose source does not exist is skipped, like PRoot
  (storage mounts are still checked by `WorkspaceManager.requireMountsAvailable` before the
  request is built). The app re-creates `tool_outputs` on demand when a tool spills output.
  `cleanupToolOutputs` was left alone under the vendored-code rule (dropped 2026-12-27);
  **PATCHED 2026-12-28:** it now recreates the empty `tool_outputs` directory right after
  the wipe (`dir.mkdirs()`), so the `/tool_outputs` bind source exists from app start — the
  Koin `bindMounts` mkdirs only ran when `WorkspaceManager` was first built, which is the
  race the 17:08 run lost. The wipe itself stays upstream's: spilled outputs and parked
  sub-agent transcripts (`subagent-*.md`) are still deleted on every launch. **Verified by
  the 672 build** (`aistack/672`, run 52304259628, commit `f6ac1d2`): assemble 11m 16s,
  tests 3m 6s, warnings `(none)`; `:app:compileGithubReleaseKotlin` and
  `:app:compileGithubDebugKotlin` ran and the unit tests pass; operator installed 672 on
  the phone 2026-12-28. The cold-start state (empty `tool_outputs` dir present right after
  a restart) is not separately probed on the device.

**Root assumptions and fragility (2026-12-22, operator: "the app was never built with root in
mind").** The chroot runner bolts root onto an app that assumes it owns its files, that its
files carry its own SELinux label, that its process lives while it holds state, and that
creating/deleting its own directories at any time is harmless. What breaks, what is already
fixed and what is still open:

- **The app process can die at any moment** (it was killed while gaming, 17:08 run). Per-process
  state — the su probe, bootstrap states, the `.l2s` repair set, reinstalling the wrapper — is
  rebuilt on the next start, which is fine. What is not: **background commands in the jail keep
  running**. They have no pty, so nothing SIGHUPs them when the app dies; they inherited the
  session lock fd, so the flock sweep sees the session as live forever and never unmounts or
  removes it — the orphan and its session dir stay pinned until reboot. PRoot background jobs
  also outlive the app, but they hold no mounts and no lock. **FIXED 2026-12-22:** an app-start
  reaper (`workspace/.../ChrootOrphans.kt`, called from `RikkaHubApp.onCreate` on the IO scope)
  scans `/proc`, and for every same-uid process whose `/proc/<pid>/root` resolves under
  `/data/local/linux/ws/` (the app can read same-uid `/proc/<pid>/root` + `status`; the root
  wrapper cannot, hidepid) groups the pids by workspace root and signals them through the
  wrapper's `MODE=kill` request (the app cannot signal ksu-domain processes itself - see the
  background-kill note above); logs `chroot: reaped N orphaned jail process(es)` under tag
  `WorkspaceChroot` when it hit any. Killing the shells releases the session flocks; the next
  chroot wrapper call's stale-session sweep unmounts and removes the sessions. The app-side
  `/proc` scan was replaced in 601 by the wrapper's `MODE=reap` (reaper note above), which
  is device-checked 2026-12-25.
- **Root writes through agent-writable paths — FIXED 2026-12-22.** The background start used
  to write the session pid file as root at `$TMPDIR/rikkahub/chroot/<session>.pid`, where
  `$TMPDIR` is mounted as the jail's `/tmp` and owned by uid 10408, so a jailed process could
  replace the dir with a symlink and turn the root `printf >` into a root write at a chosen
  path. Now root writes nothing into the workspace temp dir: the pid file is written by the
  jailed shell itself as the first line of its SCRIPT (`mkdir -p /tmp/rikkahub/chroot` +
  `printf '%s\n' "$$" > /tmp/rikkahub/chroot/<session>.pid`, uid 10408, into its own /tmp)
  right before `cd`/the command; `$$` there is the exec chain's pid, i.e. the jailed shell's.
  The app still creates `tempDir/rikkahub/chroot` as 10408 and deletes a stale pid file
  before the start, so a symlink planted in the temp dir can only redirect a write the jail
  could already make itself. `sessions/<id>/pid` (root-written into the root-owned session
  dir) is unrelated and unchanged.
- **SELinux label mix.** Files made inside the jail carry the ksu domain's label
  (`app_data_file` without the app's MCS categories, slice-2 device finding); files made by the
  app or by PRoot carry the app's categories. Cross-mode access breaks in places: the two
  symlinks the vendor sync created inside the jail (`rikkahub/.claude/skills`,
  `rikkahub/web-ui/AGENTS.md`) fail `readlink` and open-through with EACCES from PRoot while
  direct reads of regular jail-made files work; `git status` in PRoot lists them as modified and
  `git add -A` fails on them (in the chroot they are fine). Consistent with the missing MCS
  categories (not yet confirmed with `ls -Z` on device). Mitigation: the SELinux-domain
  hardening decision (shell transition to `untrusted_app`) or a relabel pass; until then a
  workspace should stay on one runner. **Open.**
- **Upstream cleanup code knows nothing about the chroot's dependencies.** `cleanupToolOutputs`
  deletes `filesDir/tool_outputs` on every start (the bind source vanished → strict bind fail →
  PRoot fallback; fixed by skipping missing sources); `deleteWorkspace` deletes
  `workspaces/<root>` but leaves `/data/local/linux/ws/<root>` — the seeded rootfs, a full copy,
  plus its sessions — behind forever, root-owned so the app cannot clean it. **FIXED
  2026-12-22:** the wrapper has a third `MODE=forget` — it derives `ws/<root>` from FILES like
  the other modes (FILES and the rootfs checks are skipped, the request carries no CMD/SESSION),
  runs the normal stale-session sweep, refuses a session whose lock is still held (`session in
  use`), purges the rest with `purge_session`, `rm -rf`s the ws dir and prints
  `chroot-forget: removed <wsdir>`. `WorkspaceShellRunner.forgetWorkspace(linuxDir)` is a
  no-op by default and `ChrootShellRunner` overrides it (needs root; skipped silently without
  it) to send that request on stdin through `su -c <wrapper>` under `execLock`, logging the
  wrapper's answer or rejection; `WorkspaceManager.deleteWorkspace` calls it before removing
  the workspace dir. Device check 599 (operator): deleting a workspace logged
  `chroot-forget: removed /data/local/linux/ws/91a76e71-…`.
- **Root configuration the app cannot see — FIXED 2026-12-22.** KernelSU's `su` path and
  classic-su toggle, the AIStack profile caps (SYS_ADMIN, MKNOD, CHOWN, FOWNER,
  SETUID/SETGID/SETPCAP/SYS_CHROOT, DAC_OVERRIDE), the Global mount namespace, the per-uid
  grant, hidepid (no `/proc/<pid>` of a uid-10408 process from the wrapper). Any of them
  missing or edited used to degrade to PRoot with one `chroot: wrapper rejected the call (…)`
  line. The bootstrap script now runs a self-check on every call (before the rootfs-present
  shortcut): in a scratch dir `/data/local/linux/.check.$$` it tries each primitive and logs
  `chroot-check: <capability> failed (<detail>)` per failure — `scratch dir (DAC_OVERRIDE)`,
  `mount namespace (Global)` (`ls $SRC/..`), `bind mount (SYS_ADMIN)`, `tmpfs mount
  (SYS_ADMIN)`, `mknod (MKNOD)`, `chown (CHOWN)`, `chmod others file (FOWNER)`, `chroot
  (SYS_CHROOT)` — then prints `chroot-check: FAILED: …` and exits 1 (the app logs it as
  `chroot: rootfs seed failed (… )`, 600 chars, and falls back to PRoot). Passing prints
  nothing. Device-verified (operator): every chroot call since 592 takes the passing path.
- **Global mounts.** Mounts are device-wide; there is one app process (no `android:process`),
  the in-process `execLock` serializes foreground calls, sessions are per-root; a killed
  wrapper's foreground mounts are cleared by the next call's umount-before-bind. A second
  Android user would share `/data/local/linux` (workspace roots are UUIDs; low risk). Noted.
- **Seed trust and the ksu jail domain** stand as recorded above: the rootfs the wrapper runs
  as root is copied from the agent-writable PRoot rootfs, and jailed processes keep
  `u:r:ksu:s0` (network on, same-uid ptrace not closed). **DECIDED 2026-12-22 (operator):**
  the jail shell transitions to `untrusted_app` (same domain + MCS categories as the app,
  fixing the label mix and following app policy for network/ptrace), with "one runner per
  workspace" as the fallback if the transition cannot be made to work on this KernelSU
  build; seed trust by not executing seeded-tree binaries as root (host toybox
  `chroot --userspec` / host `setpriv`, if a device probe confirms the flags) else by
  hash-verifying `usr/bin/setpriv` (+ its libs) against hashes recorded at rootfs-install
  time and refusing chroot on mismatch. Also decided 2026-12-22: keep the 256-dim MRL
  embedding (revisit only on bad hit rates); sweep unreferenced `.litertlm` bundles from
  `filesDir/litert-models`; automate re-seeding when the PRoot rootfs changes; defer the
  SearchMob integration questions. The seed-trust and untrusted_app code items are not
  built yet.
  **Probed 2026-12-23 (operator, `su --mount-master`):** host toybox 0.8.13-android
  `chroot` is `chroot NEWROOT [COMMAND [ARG...]]` - no `--userspec`; no host `setpriv`
  (`/system/bin/sh: setpriv: inaccessible or not found`); `/system/bin/runcon` exists
  (toybox, `runcon CONTEXT COMMAND [ARGS...]`); `/data/user/0/dev.aistack` is
  `u:object_r:app_data_file:s0:c152,c257,c512,c768`, so the app's MCS categories are
  c152,c257,c512,c768.
  **Probed on device 2026-12-23 (untrusted_app / seed trust):** dyntransition from
  `u:r:ksu:s0` works for all four candidate domains (`untrusted_app`, `_34`, `_32`, `_30`)
  by writing the context to `/proc/self/attr/current` (rc=0, `id` shows the new context);
  `runcon` fails with `exec sh: Permission denied` because app domains have no `entrypoint`
  on `shell_exec` (apps enter their domain via setcon, not exec). Everything under
  `/data/local/linux` (rootfs tree, `bin/sh`, `usr/bin/setpriv`, the jail `/root`) is
  `system_data_file:s0` and the app domain cannot touch it: an untrusted_app jail needs a
  seed-time relabel (rootfs tree -> `system_file`, jail `/root` -> `app_data_file`) plus
  labels for the per-session root and the tmpfs `/dev` nodes, and it loses `execve` on
  `app_data_file` (targetSdk 37 has no `execute_no_trans`; scripts through an interpreter
  still run, binaries and `.git/hooks` do not). The "open an attr fd before exec, write
  after" trick is refused: `proc_pid_attr_write` returns EPERM when `file->private_data`
  (the opener's `mm`) differs from `current->mm`, and exec replaces the mm - the write has
  to be a fresh open by the final process, e.g. binding `/proc/$$/attr` into the chroot
  before an in-place `exec chroot` (same pid/task).
  **Built so far:** the `.litertlm` sweep - `LitertModelStore.sweepUnreferenced` (deletes
  every file in `filesDir/litert-models` except `EMBEDDING_NAME`) called from `RikkaHubApp`
  at app start, log line `swept unreferenced litert models: <names>`. Compiled in the 608
  build (assemble green, run 51688813786). Device check 2026-12-25 (operator): a dummy
  `files/litert-models/stale.litertlm` was created, the app force-stopped and reopened;
  Diagnostics logged `swept unreferenced litert models: stale.litertlm` at app start and the
  dummy was gone while `embeddinggemma-2-text-270m_Qualcomm_SM8550.litertlm` stayed.
  **Probed on device 2026-12-27 (label probe, step 1 — done, two runs):** the first
  `ls -laZ` ran with no chroot session open, so every
  `/data/local/linux/ws/*/sessions/*/root` path printed `No such file or directory` and only
  the shared trees showed (top level and `bin`/`lib`/`sbin` symlinks
  `u:object_r:system_data_file:s0` root:root; each tree's `root/` `drwx------ u0_a408:u0_a408
  u:object_r:system_data_file:s0`; no probe file). The second run had a chroot terminal
  session open (`term-ce45508b` in `a3d9b47b…`) with `echo probe > /root/probe.txt` and
  `echo probe > /workspace/probe.txt` run inside the jail (`id` = uid 10408):
  - the session root `sessions/term-ce45508b/root` is `system_data_file:s0` root:root;
    `bin`, `boot`, `data`, `etc`, `home`, `lib`, `media`, `mnt`, `opt`, `proc`, `run`,
    `sbin`, `srv`, `storage`, `sys`, `usr`, `var` are relative symlinks to `shared/<name>`,
    labeled `system_data_file:s0`; `shared` is the bind of the workspace's shared rootfs
    (`system_data_file:s0` root:root);
  - the session's tmpfs `/dev`: the dir and `null`/`zero`/`full`/`random`/`urandom`/`tty`/
    `shm` are all `u:object_r:tmpfs:s0` root:root (`crw-rw-rw-`, `shm` 1777);
  - the session's `root` is the shared tree's `root/` bind: `drwx------
    u0_a408:u0_a408 u:object_r:system_data_file:s0`, and the jail-created `root/probe.txt`
    is `u0_a408:u0_a408 u:object_r:system_data_file:s0` — it shows at both
    `ws/a3d9b47b…/root/root/probe.txt` and `sessions/term-ce45508b/root/root/probe.txt`;
  - the session's `workspace`, `tmp`, `skills`, `builtin_skills`, `tool_outputs`, `upload`
    are the app binds: dirs `u0_a408:u0_a408 u:object_r:app_data_file:s0:c152,c257,c512,c768`;
    the jail-created `workspace/probe.txt` is `u0_a408:u0_a408 u:object_r:app_data_file:s0`
    — the app's MCS categories are on the dir, not on the file the jail made;
  - the 3b6f0afb tree showed a chroot call's binds attached when the probe ran: `dev`
    `u:object_r:tmpfs:s0`, and its `workspace`/`tmp`/`skills`/`builtin_skills`/
    `tool_outputs`/`upload` labeled `app_data_file:s0:c152,c257,c512,c768`.
  For the untrusted_app transition: the system tree, the session root and its symlinks are
  `system_data_file:s0` (not `system_file`); the jail `/root` is `system_data_file:s0`
  although app-uid-owned; the tmpfs `/dev` is `tmpfs:s0` (needs a `context=` mount option
  or a relabel); the app-bound dirs already carry the app's `app_data_file` categories, and
  a file the jail creates inside them gets `app_data_file:s0` without categories.

**PLANNED 2026-12-23 — untrusted_app jail shell + seed trust (operator: plan it, do not
build yet).** Two separate changes, each its own build and device check.

- *Seed trust* (prerequisite, design still open). The probe ruled out the host-tool branch
  (toybox 0.8.13 `chroot` has no `--userspec`, no host `setpriv`). The recorded fallback -
  hash-verify `usr/bin/setpriv` (+ its libs) against hashes recorded at rootfs-install time
  and refuse the chroot on mismatch - has a hole: a stock Alpine image has no setpriv (it is
  apk-installed in PRoot after install, so there is nothing to record at install time), and
  a PRoot-side `apk upgrade` of util-linux/musl changes the hashes and would make the seed
  refuse the chroot. Option A: hash-verify as decided (record at install, missing manifest
  refuses the seed, PRoot apk upgrades of those files refuse chroot until re-install).
  Option B: ship our own drop-priv helper in the APK (native lib like `libproot_exec.so`),
  installed root-owned beside the wrapper and bind-mounted into the jail: drops
  groups/gid/uid, clears caps, sets no_new_privs, execs the jail shell - no seeded-tree
  binary runs as root and `setpriv` is not needed in the rootfs at all. Recommendation: B.
- *untrusted_app transition* (after seed trust):
  1. Probe the labels the wrapper creates today (run a terminal/background session now that
     the lock fix is in): `ls -Z` of the session root, its top-level symlinks, the tmpfs
     `/dev` nodes, `/root`, and files the jail creates in `/root` and `/workspace`.
     **DONE 2026-12-27** — the label probe note above.
  2. Seed relabel: `chcon -R u:object_r:system_file:s0 $ROOT` (system tree), jail `/root` ->
     `app_data_file`; session creation relabels its own root/symlinks and `/dev` nodes
     (tmpfs may need a `context=` mount option instead of chcon). Verify from an
     untrusted_app shell that the rootfs is readable+executable and `/root` + `/workspace`
     are writable; PRoot/chroot cross-reads clean.
  3. Wiring: the app reads its own context from `/proc/self/attr/current` and sends it as an
     8th validated request field (the device decides `untrusted_app` vs `untrusted_app_34`;
     no guessing). The wrapper binds `/proc/$$/attr` to `$CHROOT_ROOT/.attr` - same task
     only, so the wrapper must `exec chroot` in place: the non-session path either switches
     to an in-place exec with next-call cleanup plus a stale `.in.*` sweep, or forks a
     child `sh` that binds its own pid's attr dir; the in-jail script writes the context to
     `/.attr/current` at the top (a fresh open after exec - the fd-across-exec route is
     refused by `proc_pid_attr_write`'s opener-mm check).
  4. Acceptance (one device checklist): `id`/`pwd`/`cat /proc/self/attr/current` in the jail
     show uid 10408 and the app's context; git/rg run from the rootfs; files written in the
     jail carry the app's categories and read/write from PRoot and back; background and
     terminal sessions hold the lock; workspace binaries are known not to execve (scripts
     through an interpreter do, `.git/hooks` do not) - documented as a limit.
  5. Fallback if any step fails: keep the ksu jail and pin a workspace to one runner (no
     silent chroot<->PRoot switching per workspace), so the label mix never crosses.

**DECIDED 2026-12-24 (operator): seed trust is Option B — the APK-shipped drop-priv
helper.** No seeded-tree binary runs as root: the helper (a native lib shipped in the APK
like `libproot_exec.so`) is installed root-owned beside the wrapper and bind-mounted into
the jail; it drops groups/gid/uid, clears caps, sets no_new_privs and execs the jail shell,
so `setpriv` is not needed in the rootfs at all and the PRoot-writable tree is never
executed as root. Option A (hash-verify `usr/bin/setpriv` + libs) is dropped: a stock
Alpine image has no setpriv to record at install time, and a PRoot-side `apk upgrade` of
util-linux/musl would make the seed refuse the chroot. Nothing built yet; next step is the
label probe (step 1 above) with a chroot terminal/background session, then the relabel and
the wiring, one change per build.

**557 device run — chroot works.** With `CAP_MKNOD` in dev.aistack's profile the wrapper ran
end to end: `id` = `uid=10408(10408) gid=10408(10408) groups=10408(10408)`, `pwd` =
`/workspace`, `/dev` is the tmpfs with the mknod'ed nodes, a probe file lands 10408:10408 in
the bind, `/root` + `/skills` + `/upload` are 10408-owned, `/tmp` 1777, no `/proc`. Timings
inside the jail: `rg -l` over rikkahub 74 ms, bash spawn ~1.2 ms, `git status` 15 ms (PRoot
was ~700 / ~22 / ~877 ms).

**PRoot `.l2s.*` artefacts in the workspace files.** The workspace repo's `.git/objects` was
full of proot `--link2symlink` symlinks (6,890 links whose targets are absolute
`/data/data/dev.aistack/files/...` paths, plus the hidden `.l2s.*` backing files); PRoot
resolves them, a chroot cannot — `git log` in the jail failed with `bad object HEAD`.
Repaired in place by dereferencing: each link replaced by a copy of its resolved `.l2s.*`
target (`cp -p`), then the hidden files deleted; `git fsck` clean afterwards.

The repair is automatic now: `WorkspaceL2sRepair.repair(filesDir, root)` runs once per
process per workspace, from `ChrootShellRunner.execute`, before the first wrapper call that
workspace makes (not in the rootfs seed; the PRoot fallback doesn't need it). It is
content-driven and idempotent so a manual repair (or a partial one) cannot break the
automatic pass, and vice versa:
- only symlinks whose absolute target contains `/.l2s.` and maps under the workspace's
  files dir are touched (`/workspaces/<root>/files/` marker in the target string, so both
  `/data/data/<pkg>` and `/data/user/0/<pkg>` forms map); relative links and links outside
  the workspace are left alone;
- the link chain is followed (max 16 hops), the replacement is atomic (temp file
  `.aistack-l2s-*.tmp` + rename in the same dir, POSIX mode and mtime copied), and the
  temp is cleaned up;
- a link that cannot be resolved is left as-is and counted; `.l2s.*` entries an unresolved
  link still maps to are kept;
- leftover `.l2s.*` entries (including ones a manual pass already dereferenced but did not
  delete) and stray temp files from an interrupted run are removed;
- a second run is a no-op; there is no persistent "done" marker (only an in-memory
  per-process set), so new artefacts copied into the workspace are picked up next process.
Log: `chroot: workspace l2s repair <root>: fixed=N removed=M unresolved=K` (only when any
count is non-zero). Tests: `workspace/src/test/.../WorkspaceL2sRepairTest.kt`.

**Device findings (operator, 2026-12-21) that revise the plan above:**

- Ownership option **A works**: `chroot --userspec=10408:10408` creates files as
  10408:10408 with `u:object_r:app_data_file:s0` (no MCS categories) and the app's own shell
  (`u:r:untrusted_app:s0:…`) read/wrote/deleted them — no `chcon` needed.
- A plain **directory rootfs** at `/data/local/linux/root` works; the ext4 loop image mount
  failed EIO on this device, so `/data/local/linux/rootfs.img` is not usable as tested.
- **`unshare -m` leaks mounts** on this device (shared propagation; toybox `mount` has no
  `--make-rprivate`), so the private-namespace wrapper above is not usable as written. The
  feasibility run used `su --mount-master` + the directory rootfs — that is the shape slice 2
  should implement; mounts there are global, so the mount list and the root-owned 0700
  `/data/local/linux` are the boundary.
- Timing in chroot: `rg -l` over the repo 65 ms vs PRoot 699 ms; spawn+exit 22 ms (`git
  status` errored `bad object HEAD` on the copy — the PRoot rootfs's `.l2s.*` absolute
  hardlink symlinks dangle in a copy; seed with `cp -aL` or reinstall).
- su path answered (operator, 2026-12-21, KernelSU Settings screenshot): **"Classic SU
  command" is enabled** ("Allow Root access via /system/bin/su, in new processes", default),
  so `/system/bin/su` exists; it is already the first candidate `ChrootShellRunner` probes,
  `/data/adb/ksu/bin/su` stays second.
- KernelSU root is granted to `dev.aistack`; `/system/bin/su` is the KernelSU classic su
  (5 MB, root:root, no `/data/adb/ksu/bin/su`). Template "AIStack" saved: UID 0 / GID 0,
  Groups None, caps `DAC_OVERRIDE, SETGID, SETUID, SETPCAP, SYS_CHROOT, SYS_ADMIN`,
  Mount namespace **Global**, `NO_NEW_PRIVS`, `u:r:ksu:s0` (SETPCAP so setpriv can drop
  the bounding set).
- **App mount namespaces hide app data**: plain `su -c` from Termux saw only `com.termux`
  and `com.google.android.gms` under `/data/user/0`; `su --mount-master` (the Global
  namespace) showed the full list and `/data/user/0/dev.aistack` (drwx------, 10408:10408,
  `files/workspaces/<ws>/linux` is the PRoot rootfs). The runner must run its `su` in the
  Global namespace (the AIStack template above) to reach the bind source and make mounts.
- **Rootfs directories are 0700**: `RootfsInstaller` applies tar modes to `FILE` entries only
  (`applyMode` at `RootfsInstaller.kt:151`; `DIRECTORY` just calls `mkdirs()`), so every
  directory in the PRoot rootfs was created under the app umask as 0700. A plain `cp -a` copy
  to `/data/local/linux/root` keeps that, and a chroot process dropped to 10408 cannot
  traverse `/` — glibc reports `libc.so.6: cannot open shared object file: Permission denied`
  (the chroot shell as root works; it just has Android's PATH, so it needs its own). Fix after
  seeding: `find <root> -type d -exec chmod 755 {} +` and `chmod 1777 <root>/tmp
  <root>/var/tmp`; keep `/data/local/linux` itself 0700 root:root. The slice-2 bootstrap
  does all of this.
- **Smoke test passed** (operator, 2026-12-21): after the directory chmod,
  `chroot /usr/bin/setpriv --reuid=10408 --regid=10408 … /bin/sh` printed
  `uid=10408 gid=10408 groups=10408` and created `10408:10408 u:object_r:app_data_file:s0`
  (no MCS categories) in the workspace; the device was then cleaned back (rootfs, temp
  scripts and mounts removed), and slice-2 bootstrap recreates the rootfs from workspace
  `a3d9b47b-a23c-47f6-81f5-84d6d47a662d` (the one holding `ai-stack`). `setpriv` is present
  at `/usr/bin/setpriv` (util-linux, 68 KB).
- KernelSU applies the profile in the kernel: UID/GID, SELinux domain, and
  `cap_effective = cap_permitted = cap_bset = profile caps`; the NO_NEW_PRIVS flag is
  `TIF_KSU_DISABLE_ESCAPE_WITH_ROOT` (only blocks a second `su`, not Linux NNP) — so a uid-0
  shell keeps the profile caps across exec (app_profile.c), and the inner `setpriv
  --no-new-privs` gives the agent shell real NNP with no caps.
- **Two device-run bugs found on 553** (2026-12-21): `WorkspaceManager.cleanupAllTempDirs`
  removes the PRoot rootfs's `tmp`/`var/tmp` at app start, so the seed's `cp -a` had no
  `tmp` and the wrapper could not create its stdin temp file there; the seed now creates
  them. And toybox `mount` only autodetects file binds for reg-on-reg / dir-on-dir, so
  `mount --bind /dev/null <file>` went down its losetup path — the wrapper now mounts a
  tmpfs and `mknod`s the device nodes (profile needs `CAP_MKNOD`).
- **556 run** (with `CAP_MKNOD` finally in dev.aistack's profile): the wrapper got through
  tmpfs, mknod and chroot; dash ran inside the jail and wrote into the `/workspace` bind,
  but `/usr/bin/{id,ls,head,cat}` were `Permission denied` while `grep` ran. The seed's
  `.l2s.*` replacement loop used plain `cp` under `umask 077`, so the files it dereferenced
  ended up 0700 root-owned and 10408 could not exec them. The loop now uses `cp -p` and the
  marker moved (`.seeded.v2`, later per-workspace) so the already-seeded rootfs is redone
  once.

**Feedback from the other workspaces' runs (2026-12-21).** The shared chroot rootfs (seeded
from the first workspace, a3d9b47b) stripped the other workspaces of their own rootfs
contents — the Godot install `/opt/godot/...` and python3 from their PRoot rootfs, the ssh
config in `/root/.ssh` — and the jail's `/etc` needed fixes: 10408 had no `/etc/passwd`
entry (id name lookup fails, and ssh refuses: `No user exists for uid 10408`),
`/etc/resolv.conf` was 0600 root so DNS failed (`getent hosts github.com` empty), and
`/dev/shm` was missing. Handled: per-workspace rootfs + seed passwd/group/resolv fixes +
wrapper `dev/shm`. Notes:
- **Network is not off in the jail.** The other assistant reached github.com by IP
  (`curl --resolve github.com:443:… → 200`); the missing inet group does not block sockets
  because SELinux stays `u:r:ksu:s0` (the design's "no network via groups" claim is wrong —
  the SELinux-domain work is the lever that would actually close it).
- `/proc` stays unmounted on purpose (a procfs inside the chroot is an escape surface via
  `/proc/PID/root`); tools that read `/proc/meminfo` etc. adapt (the sharded test runner's
  default mode guards for it; `--process` does not).
- Their `.git/objects` had the same PRoot `.l2s.*` breakage (725 and 146 links in two repos)
  — repaired by hand compatibly; the automatic `WorkspaceL2sRepair` pass treats an
  already-repaired tree as a no-op.

**Jail boundary — what holds and what does not (2026-12-21).** The jail is a chroot plus a
uid drop, not a kernel sandbox:

- Holds: the shell runs as 10408:10408 with no supplementary groups (the missing inet group
  turned out NOT to block sockets in practice — the ksu SELinux domain allows them; see the
  feedback note above), `setpriv` clears inheritable/ambient/bounding caps and sets real
  `no_new_privs` (setuid
  files and file caps gain nothing); the system tree inside the rootfs is root-owned, so the
  agent cannot replace `setpriv`, `/bin/sh`, the loader or libc that the wrapper executes as
  root; the jail's `/root` and the tmpfs `/tmp` are the only writable places besides the
  `/workspace` bind; no `/proc`, `/sys` or `/dev/block` inside (an empty rootfs `/proc`, a
  tmpfs `/dev` with five nodes); no fd or cwd pointing outside the chroot is inherited, and
  the wrapper's request is data on stdin with validated fields (fixed `FILES` pattern, cwd
  without `/`, `..`, quote, newline; fixed mount targets). The stdin temp file lives in
  `/data/local/linux/` (0700 root, outside the jail) because the jail's `/tmp` is 1777 — a
  planted symlink there named for a guessed `$$` would have turned the root redirection
  into a root write.
- Does not hold: **SELinux stays `u:r:ksu:s0`** (setuid does not change the domain), so
  SELinux is not a second wall — the boundary is DAC + chroot + the root-owned rootfs. A
  kernel bug reachable from uid 10408 is still root (the phone keeps temporary root on an
  unpatched 5.15.197); untrusted code goes to the homelab over SSH. A host `/proc` must
  never be mounted into the jail (a uid-matching dumpable process's `/proc/PID/root` is a
  chroot escape); the jail has no procfs. The seed trusts the PRoot rootfs as its source,
  and under PRoot the fake root can write that tree — a tampered `/usr/bin/setpriv`/libc
  would be copied root-owned and later run as root by the wrapper; hardening to schedule:
  verify (hash) the handful of executables/libs the wrapper runs against known copies
  before seeding, or seed from the original rootfs archive.

**Tool layers beyond RAG (survey, 2026-12-21).** Everything a Linux userland can do stays
in the workspace; the app's MCP client is SSE / streamable HTTP only (`McpConfig.kt:74,85`)
and the workspace shares the app's netns, so a server on 127.0.0.1 in the workspace can be
added as an MCP server. Sandboxes: the workspace is the sandbox; heavy compute = homelab
over SSH. Constrained decoding: no local generation (llama.cpp removed 2026-12-20, LiteRT
embeddings only) — n/a. SQL/graph/memory servers (Graphiti, Cognee, Letta, Mem0): Linux
servers in the workspace on 127.0.0.1 → MCP. CAG: no local KV cache; provider prompt
caching + prefix stability is the analog. LSP: language servers + agent-lsp in the
workspace → MCP. Browser: Playwright MCP in the workspace. Prompt eval / fine-tuning:
homelab tooling, not app features.

## Retrieval directory — narrow the corpus to a folder inside /workspace (2026-12-21, operator)

The workspace Retrieval card gains a **Directory** row: the retrieval pre-step and the vector
index can be scoped to one folder inside `/workspace` (e.g. `ai-stack/rikkahub`), typed or
chosen in a dialog that browses only `/workspace`. Empty / `/workspace` = the whole file area
(the default; `WorkspaceEntity.retrievalDir` is null). `WorkspaceRetrievalDir.normalize`
rejects `/` and any path outside `/workspace` or with `..` segments, so the filter can never
leave the file area; the dialog checks `test -d './<dir>'` and disables Save on a missing
folder (`Not a folder inside /workspace` / `Folder does not exist`). Saving runs the same
check in `WorkspaceDetailVM.setRetrievalDir` (stores null for the default) and discards the
index (`WorkspaceRepository.setRetrievalDir` → `WorkspaceVector.deleteIndex`) because the
index is over the directory.

At use time the configured dir is re-checked once per 30 s
(`WorkspaceVector.resolveRetrievalRoot`, `test -d` cached per workspace+dir): if the folder was
deleted after it was chosen the pre-step and the build fall back to `/workspace` — no error,
just a Diagnostics line `retrieval dir <dir> is gone; using /workspace`. `retrieval_dir` is
column 38 (`Migration_37_38`, hand-written like 36→37); `VectorManifest.rootDir` records the
root so an index built for another folder is incompatible and rebuilds, and listings/paths
stay workspace-relative (`<root>/...`) so keyword lines, semantic ranges and `read_file`
pointers all speak the same path space. `WorkspaceVector.listFiles` and the keyword search
script run with `cwd = root`; the listing cache is keyed `workspaceId|root`.
**Device-checked 2026-12-25 (operator):** the Directory dialog — browsing, the
`Not a folder inside /workspace` and `Folder does not exist` rejections with Save disabled,
saving, reopening/restart and the `Use /workspace` reset. The deleted-folder fallback is
device-checked too: with the Directory set to `test` and that folder deleted, a workspace
shell call logged `retrieval dir test is gone; using /workspace (a3d9b47b…)` at 11:23:22,
injected keyword hits from the whole /workspace (`inject: kw=3 sem=0/0 files=3`), and — the
old index belonged to the deleted root — the index rebuilt for root "" (`semantic:
index=missing`; `list: … parsed=4166`, `build: 0/24215 chunks cached, embedding 24215` on
the NPU, `engine: released at turn end`).

## Retrieval performance pass (2026-12-21)

- **The loaded index stays in memory for the turn, not per call.** `WorkspaceVector.loadedIndex`
  used to re-read `vectors.bin` (~50 MB at 256 dims / ~50k chunks) on every workspace tool call;
  it is now cached: refreshed by every pre-step (`touchTurnHold`), held for the whole turn by
  `ChatService.runTurn` (`beginTurnHold` / `endTurnHold` on the assistant's granted workspaces,
  ref-counted across conversations — released when the last turn ends; an unheld entry is
  dropped after a 60 s idle TTL by the same 30 s sweeper that releases the engines, log line
  `index: released after idle`, and the sweeper starts whenever an index is cached or touched —
  so a copy seeded by `saveIndex` after a build, or one loaded for a workspace outside the
  parent's turn hold (a sub-agent's own workspace), does not sit in RAM waiting for the next
  call), seeded by `saveIndex` so a finished build is warm at once and dropped by `deleteIndex`.
- **The LiteRT engine is held for the turn** (`touchTurnHold` → `holdEngine` on the embedded
  model provider, released at `endTurnHold`; the same 30 s sweeper releases a hold that has
  been quiet for 2 min) — the first semantic query of a turn no longer pays the NPU model load
  again.
- **The keyword DF pass runs in parallel**: the per-term `rg -l | wc -l` counts are background
  subshells writing `/tmp/rikkahub-df-$$-$i`, collected after `wait` — one scan's wall time
  instead of one scan per term; the `#DF term n` output is unchanged (sh -n + a functional test
  with rg pass).

- **The pre-step's folder check rides along in the search call; its shell calls have their own span
  names (2026-12-25).** A due retrieval-dir check used to be its own `shell` round trip
  (`test -d './<dir>'`) right before the keyword search's `shell` round trip — two wrapper calls
  at ~0.9–1 s each in the profiler capture. Now `WorkspaceRetrieval.retrieve` asks
  `WorkspaceVector.cachedRetrievalRoot` for the cached answer; when a check is due and a keyword
  search runs, `searchScript(terms, rootCheck = <dir>)` prints `#ROOT ok` and cds into the folder
  (else `#ROOT -`, the search runs from the workspace root) as the first line of the same call;
  the marker line is dropped before the `#DF`/sentinel parsing and
  `WorkspaceVector.recordRetrievalRoot` stores the answer and logs the same `retrieval dir ...`
  lines `resolveRetrievalRoot` logged. A semantic-only call (no terms) with a due check still runs
  the standalone `test -d`. `WorkspaceRepository.executeCommand` takes a `span` name: the
  pre-step's search is `retrieval.shell`, its standalone dir check `retrieval.dir`, and the vector
  listing's list and cleanup calls `vector.list.shell`, so `shell` holds only the model's own
  calls. Dry-run of the generated script under sh on a fake workspace (folder, missing folder,
  folder with a space, folder with a quote): marker, `#DF` line, sentinel and matches all as
  expected. Compiled in the 612 build (run 51713667668, assemble green). **Device capture
  2026-12-25 (operator, 612 profiler, root=ai-stack, 3154 files):** spans `retrieval` 1 call
  2.3 s, `retrieval.shell` 1 call 505 ms, `vector.list` 2 calls 2.0 s (max 1.0 s),
  `vector.list.shell` 4 calls 1.9 s (max 604 ms), `embed` 1 call 22.2 s / 93 chunks, `shell`
  1 call 780 ms (the model's own `git status`); slow (>= 1 s): `vector.list 1.0 s
  root=ai-stack` and `embed 22.2 s  93 chunks`; counters `vector.list.files=3154`,
  `embed.chunks=93`. No `retrieval.dir` span: after the app restart the due folder check was
  folded into `retrieval.shell` (`#ROOT ok`, root stayed `ai-stack`). The deleted-folder
  `#ROOT -` branch ran 2026-12-25: Diagnostics logged `retrieval dir test is gone; using
  /workspace (…)` from the folded call and the keyword block came from the whole /workspace.

- **The non-git listing find now prunes the excluded dirs (2026-12-25).** The listing notes
  above say "else pruned find" but `listScript`'s fallback was a plain `find . -type f` that
  stat'ed `.git`/`node_modules`/`dist`/`build`/`.ssh` and wrote them into the listing file only
  for `excludedPath` to drop them in Kotlin (a big `node_modules` could push the listing toward
  the 8 MB `MAX_LIST_CHARS` cap). The fallback now prunes those five names
  (`find . \( -name .git -o -name node_modules -o -name dist -o -name build -o -name .ssh \)
  -prune -o -type f -exec stat ...`); the git branch (`git ls-files --cached --others
  --exclude-standard`) already omits `.git` and ignored files. Dry-run in the workspace shell
  on a fake tree: only the kept file was printed, the five pruned dirs absent. Compiled in
  the 618 build (run 51720630103, assemble green).

## Re-seed automation — the chroot rootfs follows the PRoot rootfs (planned 2026-12-28)

Operator decision 2026-12-22: "automate re-seeding when the PRoot rootfs changes". Facts
read from the source at `main` (`0155556`); the rest is proposal.

### What exists today (verified)

- `ChrootShellRunner.ensureBootstrapped(su, linuxDir)` runs once per process per workspace
  (`bootstrapStates` memo): installs the wrapper, then runs `BOOTSTRAP_SCRIPT` with
  `SRC=<filesDir/workspaces/<root>/linux>` (that workspace's PRoot rootfs).
- `BOOTSTRAP_SCRIPT` exits early ("chroot-bootstrap: rootfs present") when
  `/data/local/linux/ws/<root>/.seeded` exists and `<ws>/root/bin/sh` and
  `<ws>/root/{tmp,var/tmp}` exist; otherwise it `rm -rf`s `<ws>/root`, `cp -a`s `$SRC/.`
  into it, repairs `.l2s.*` links, chmods/chowns, adds the passwd/group entry, chmods
  `resolv.conf` 644 and writes the marker.
- `ProotShellRunner` calls `RootfsPatcher.patch(linuxDir)` on every PRoot command, but the
  patch only writes what is missing (content checks) and its tmp `chmod`
  (`Files.setAttribute(..., "unix:mode", ...)`) changes ctime, not mtime — a steady PRoot
  rootfs does not change by itself. `WorkspaceManager.cleanupAllTempDirs` deletes the PRoot
  rootfs's `tmp` and `var/tmp` at every app start, and PRoot commands write temp files
  there.
- `ChrootShellRunner.forgetWorkspace(linuxDir)` (device-verified 599) sends the wrapper's
  `MODE=forget`: it runs the stale-session sweep, refuses while a session's flock is held
  (`session in use`), then `rm -rf`s `/data/local/linux/ws/<root>`.
- Today re-seeding is manual: delete `/data/local/linux/ws/<root>/` and restart.

### Proposal

1. **Detect the change app-side with a fingerprint of the PRoot rootfs.** A pure function
   walks `linuxDir` and hashes, in sorted relative-path order: regular files
   `(path, size, mtime)`, symlinks `(path, target)`, directories `(path)` — SHA-256 over
   those lines. It skips the PRoot rootfs's top-level `tmp` and `var/tmp` (wiped at app
   start, written by PRoot temp files). One tree walk, once per process per workspace at
   the moment bootstrap runs today; off the main thread.
2. **Store the fingerprint app-side**: `filesDir/workspaces/<root>/.chroot-seed` (app-owned,
   next to `linux/` and `files/`; `/data/local/linux` is root-owned and the app cannot
   write there). Written after a successful bootstrap.
3. **Bootstrap flow** in `ensureBootstrapped`:
   - compute the fingerprint and read the stored one;
   - no stored value (first run of this build) → baseline: run the normal bootstrap, write
     the fingerprint, no re-seed (an existing seeded rootfs stays in use);
   - equal → normal bootstrap (the script's marker check behaves as today);
   - different → re-seed: after the wrapper install, `forget` the workspace's chroot dir
     through the wrapper's `MODE=forget`, then run `BOOTSTRAP_SCRIPT` (no marker → seeds
     from `$SRC`), then write the new fingerprint;
   - `forget` refused because a live session holds the lock → log
     `chroot: reseed deferred (<root>: session in use)`, keep the current rootfs, and
     retry on the next chroot call (the process remembers the deferred state rather than
     caching "bootstrapped ok" forever).
4. **Logs**: `chroot: reseed <root> (PRoot rootfs changed)` before; the existing
   `chroot-bootstrap: seeded …` after; a refusal as above. Fingerprint file rewrite failure
   is logged and ignored (the next call would just re-seed again).

### Decisions (operator, 2026-12-28)

1. **Full replacement** — a re-seed replaces the whole chroot rootfs from the PRoot rootfs;
   chroot `/root` writes are lost, `/workspace` is the app bind and unaffected.
2. **Fingerprint skips top-level `tmp` and `var/tmp` only.**
3. **Deferred re-seed retries on the next chroot call** after the live session ends (a
   deferred outcome is not memoized).
4. **Trigger only when the chroot is next used** (bootstrap); no timer, no app-start work.
5. Device check — below.

### Built in source 2026-12-28

- `workspace/.../RootfsFingerprint.kt` — SHA-256 over the PRoot rootfs tree (sorted lines:
  `f|path|size|mtime`, `l|path|target`, `d|path`; top-level `tmp` and `var/tmp` skipped).
- `ChrootShellRunner.bootstrap` — after the wrapper install: compute the fingerprint, read
  `filesDir/workspaces/<root>/.chroot-seed`; no stored value → baseline (normal seed, write
  the file); equal → normal bootstrap; different → log `chroot: reseed <root> (PRoot rootfs
  changed)`, run the wrapper's `MODE=forget` (`reseedForget`, the same sweep / in-use
  refusal / rm -rf as `forgetWorkspace`), then the seed script (no marker → seeds from
  `$SRC`) and write the new fingerprint. A refused forget logs
  `chroot: reseed forget rejected (...)` and `chroot: reseed deferred (<root>)`, keeps the
  current rootfs and returns DEFERRED (`bootstrapStates` not written, so the next chroot
  call tries again). `RootfsFingerprintTest` covers stability, add/change, tmp exclusion,
  symlink target and delete. **Verified by the 666 build** (`aistack/666`, run
  52278057504, commit `a84bf88`): assemble 10m 35s, tests 2m 38s, warnings `(none)`;
  `:workspace:compileDebugKotlin`, `:workspace:compileDebugUnitTestKotlin` and
  `:workspace:testDebugUnitTest` ran fresh, so `RootfsFingerprintTest` compiled and passed;
  `:ai:testDebugUnitTest` and `:app:testGithubDebugUnitTest` ran too. The device check
  below passed on 669 (see the 2026-12-28 device test notes at the end of this section).

**Device check (decision 5), how to run it:** pick a workspace with the chroot runner on
(Developer mode → workspace Basic → Chroot runner). Make the PRoot rootfs change: switch
the chroot runner off (so workspace shell calls run on PRoot), run `apk add jq` in the
workspace shell, switch the runner back on. Then make the next chroot call (a shell call or
the terminal tab). Diagnostics (tag `WorkspaceChroot`) should log `chroot: reseed <root>
(PRoot rootfs changed)`, `chroot-forget: removed /data/local/linux/ws/<root>` and
`chroot-bootstrap: seeded /data/local/linux/ws/<root>/root from ...`; inside the jail
`which jq` succeeds without deleting `/data/local/linux/ws/<root>/` by hand.

**Device test 2026-12-28 (666, aistack workspace) and the memo fix (build 669):** the first
chroot call on 666 set the baseline (`chroot-bootstrap: rootfs present`). A PRoot call
(written `/reseed-probe.txt` into the PRoot rootfs with the switch off), the switch back
on, and the next chroot call ran in the jail (uid 10408, `WORKSPACE_MODE=chroot`) but did
not re-seed: `/reseed-probe.txt` was absent. Cause: `bootstrapStates` memoized the
baseline bootstrap for the app process, so the fingerprint comparison only ran on the
first chroot call of a process. Fix: every PRoot delegation in `ChrootShellRunner`
(`useChroot` off, or the fallback in `executeFailed` / `backgroundFailed` /
`terminalFailed` / `startBackground` / `terminalLaunch`) and `forgetWorkspace` drop the
workspace's memo, `WorkspaceShellRunner` gains a default no-op `rootfsChanged(linuxDir)`
(`ChrootShellRunner` overrides it to drop the memo) and `RootfsInstaller` calls
`WorkspaceManager.rootfsChanged(root)` after replacing the rootfs, so the next chroot call
re-runs the bootstrap fingerprint check in the same process. **Verified by the 669 build**
(`aistack/669`, run 52287586091, commit `734db0e`): assemble 7m 21s, tests 1m 58s,
warnings `(none)`; `:workspace:compileDebugKotlin`, `:workspace:compileDebugUnitTestKotlin`
and `:workspace:testDebugUnitTest` ran fresh and the device test above was run on 669.

**Device test 2026-12-28 on 669 (aistack workspace) — the re-seed fired on the first chroot
call after upgrading:** the file written into the PRoot rootfs while the switch was off
(`/reseed-probe.txt`, 13 bytes, root:root, mode 600, mtime 11:35) is present in the chroot
rootfs and the jail's `/` has mtime 12:33 (the copy); `cat /reseed-probe.txt` as uid 10408
returns Permission denied only because the probe was created 600 root (it shows in
`ls -la /`). A second chroot call in the same process did not re-seed again (`/` still
12:33). The same-process no-restart path (switch off, PRoot change, switch on) is the
remaining half of the check.

**Device test 2026-12-28 on 669 — same-process half (no restart): PASSED.** With the app
process already running 669: switch off → PRoot call wrote `/reseed-probe2.txt` (14 bytes,
root:root, 644, 12:37) → switch on → the next chroot call re-seeded without an app restart
(`/` mtime 12:37), `/reseed-probe2.txt` is present in the jail and `cat` as uid 10408 prints
`prroot-probe2`; `/reseed-probe.txt` from the earlier PRoot rootfs is still there. A second
chroot call did not re-seed again (`/` still 12:37). The re-seed automation device check is
complete.

**Probe cleanup 2026-12-28 (672 on the phone):** the two probes were removed from the PRoot
rootfs with the Chroot runner off (`rm -f /reseed-probe.txt /reseed-probe2.txt`, PRoot uid 0:
both `removed`). With the runner back on, the next chroot call re-seeded the cleaned tree —
Diagnostics (`WorkspaceChroot`) logged `chroot: reseed a3d9b47b-… (PRoot rootfs changed)`,
`chroot-forget: removed /data/local/linux/ws/a3d9b47b-…` and `chroot-bootstrap: seeded
/data/local/linux/ws/a3d9b47b-…/root from /data/user/0/dev.aistack/files/workspaces/a3d9b47b-…/linux`
— the jail's `/` carries the post-rm PRoot mtime (14:04:55 UTC) and neither probe exists in
the jail.

**Seed trust — Option B built in source 2026-12-28 (next build).** The wrapper no longer
runs `$ROOT/usr/bin/setpriv` — or anything else from the seeded rootfs — as root: it runs
the APK's drop-priv helper instead (the operator decision of 2026-12-24, implemented).
- `workspace/src/main/cpp/chroot_drop.c` → `libchroot_drop.so`: a CMake executable target
  (`OUTPUT_NAME libchroot_drop.so`, written to the library output directory) added to
  `:workspace/src/main/cpp/CMakeLists.txt`, so AGP builds it with the runner's NDK for
  every ABI and packages it beside the other native libs (the lib*.so naming is the same
  packaging path the prebuilt `libproot_exec.so` uses). It is a normal bionic PIE
  executable, run on the host side by the wrapper as root, not from inside the jail.
- `ChrootShellRunner` takes `nativeLibraryDir` (RepositoryModule passes
  `context.applicationInfo.nativeLibraryDir`); `bootstrap` installs the helper right after
  the wrapper with the fixed command `cat > /data/local/linux/chroot-drop && chmod 700 &&
  chown 0:0` (the binary on `su`'s stdin, like the wrapper text). A missing helper or a
  missing `nativeLibraryDir` fails the bootstrap with `chroot: drop helper missing (…)`, so
  the workspace falls back to PRoot (or returns the reason with the fallback off).
- The helper's CLI is `<root> <uid> <gid> <program> [args...]`: it validates the root
  under `/data/local/linux/`, calls `chroot(root)` and `chdir("/")` itself, drops the
  capability bounding set (`PR_CAPBSET_DROP` 0..63; needs the profile's SETPCAP), clears
  ambient caps, `setgroups(0)`, `setresgid`/`setresuid` to 10408, zeroes all caps with
  `capset`, sets `PR_SET_NO_NEW_PRIVS`, and `execve`s the program with a minimal environment
  (PATH only — every call site sets what it needs). Errors print
  `chroot-run: drop helper: <step>: <err>` and exit 125, so the app's existing
  wrapper-rejection check (fallback to PRoot, logged in WorkspaceChroot) handles them as-is.
- Wrapper: `HELPER=/data/local/linux/chroot-drop`; the rootfs check
  `[ -x "$ROOT/usr/bin/setpriv" ] || die "setpriv missing in rootfs"` became
  `[ -x "$HELPER" ] || die "drop helper missing"`; every invocation is now
  `"$HELPER" "$CHROOT_ROOT" 10408 10408 …` for exec, background (`exec`, fd 9 kept) and the
  terminal (`exec`), and `"$HELPER" "$K" 10408 10408 /bin/sh /act.sh $ARGS` for
  `MODE=kill`/`MODE=reap`. Nothing else in the wrapper changed: no new mounts, no cleanup
  or session changes (the `--reset-env` note and the `/usr/bin/env -i` line stay as they
  were).
- Refinement of the recorded wording: the helper does the `chroot(2)` itself instead of
  being bind-mounted into the jail. That way it runs against Android's own linker and libc
  (like `su` and the wrapper), needs no static link and adds no mount inside the rootfs; the
  trust property is the same — the only binary run as root is the APK's, installed
  root-owned 0700 under `/data/local/linux`, and the seeded tree is only ever executed after
  the drop.
- CI: after the assemble Gradle run succeeds, the assemble step checks
  `unzip -l <arm64 apk> | grep -q 'lib/arm64-v8a/libchroot_drop.so'` and fails the build
  when the file is missing — a green build then proves the helper is in the APK, not just
  compiled (if AGP's executable packaging ever changes, the build goes red instead of every
  chroot call silently falling back to PRoot).
- Unit tests: `ChrootShellRunnerTest` no longer looks for `setpriv` in the wrapper (asserts
  `$HELPER` in each exec path and `drop helper missing`), and adds two bootstrap tests: the
  helper bytes reach `su`'s stdin and a missing helper fails the bootstrap and falls back to
  PRoot.
- Verified in source only (local `sh -n` of the extracted wrapper/bootstrap scripts; no NDK
  or device here). The next dispatched build compiles the helper and runs the APK assert.
- Device check: install the build, Chroot runner on for the aistack workspace, run a shell
  call (`id`, `pwd`), a background command and the terminal tab: uid 10408,
  `WORKSPACE_MODE=chroot`, no `drop helper missing` in Diagnostics. To prove the rootfs
  needs no setpriv: with the runner off `mv /usr/bin/setpriv /usr/bin/setpriv.bak` in the
  PRoot rootfs, switch the runner on (the re-seed runs) and run a chroot call — it must
  still work. Kill a background command from the app (MODE=kill) and confirm it ends.

**678 build (run 52321201208, commit `1045756`, failed in tests — test-only): assemble was
green** (`BUILD SUCCESSFUL in 10m 46s`): the runner's NDK compiled `chroot_drop.c` for all
ABIs and the new APK assert passed (the step never printed `the release APK has no
lib/arm64-v8a/libchroot_drop.so`), so `lib/arm64-v8a/libchroot_drop.so` is packaged —
AGP 9.4.1 does package a `lib*.so`-named executable target. `:workspace:testDebugUnitTest`
failed on one assertion: `ChrootShellRunnerTest > wrapper and bootstrap scripts are fully
substituted` at `ChrootShellRunnerTest.kt:372` expected
`exec "$HELPER" "$CHROOT_ROOT" 10408 10408 /usr/bin/env -i` as one string, but the wrapper
breaks the terminal exec with a backslash continuation before `/usr/bin/env`. Test-only
fix: the assertion is now the exec prefix ending in `\` plus the
`/usr/bin/env -i HOME=/root PATH=…` line (every script literal the test asserts was
checked against the extracted wrapper/bootstrap text before pushing). The helper itself
was not touched; the next build (679) is the test step's check.

**679 build (run 52397806649, commit `89bd205`, green): assemble 8m 9s, tests 1m 53s,
warnings (none), release `aistack/679` published.** `:workspace:testDebugUnitTest` ran and
passed (94 tests) after the assertion fix, and the assemble step's APK assert passed again.
Installed on the phone.

**Seed trust device check on 679 (aistack workspace, a3d9b47b-…) — PASSED:**
- shell call: `id` = `uid=10408(workspace) gid=10408(workspace) groups=10408(workspace)`,
  `pwd` = `/workspace`, `$WORKSPACE_MODE` = `chroot` (the new wrapper refuses without the
  helper, so a chroot-mode result means the helper ran);
- `su -c 'ls -lZ /data/local/linux/'` (root shell, after that first chroot call):
  `chroot-drop` `-rwx------ root root u:object_r:system_data_file:s0` 7368 bytes and
  `chroot-run.sh` `-rwx------ root root u:object_r:system_data_file:s0` 17424 bytes (the
  679 wrapper text), same fresh mtime, `ws/` beside them;
- background command: ran on a session root (`bg mode=chroot uid=10408`), pid file
  `bg-aa463335.pid` in `/tmp/rikkahub/chroot/`, ended by `workspace_shell_kill` with exit
  code 143 (SIGTERM, i.e. the `MODE=kill` request through the helper, not a forced kill);
- terminal tab: `id` = uid 10408, `$WORKSPACE_MODE` = `chroot`, clean `exit`;
- setpriv proof: runner off → `mv /usr/bin/setpriv /usr/bin/setpriv.bak` in PRoot (rootfs
  `/` mtime moved to 23:38:34 UTC) → runner on → the next shell call re-seeded (the jail's
  `/` has the same mtime, 23:38:34.579913710) and ran in chroot: `id` = uid 10408,
  `/usr/bin/setpriv` absent, only `/usr/bin/setpriv.bak` (68024 bytes). The rootfs needs no
  setpriv.

**untrusted_app transition built in source 2026-12-29 (next build 681).** The ksu jail
runs the shell in the app's own SELinux context; the relabel, the request field and the
`/.attr` bind from the 2026-12-23 plan (steps 2 and 3) land together, because either half
alone breaks the jail.
- *Relabel (seed and sessions).* `BOOTSTRAP_SCRIPT`: after the chown, the seeded tree is
  relabeled `system_file` (`find -type d / -type f` with `chcon u:object_r:system_file:s0`,
  `find -type l` with `chcon -h`), the jail home `$ROOT/root` to `app_data_file`
  (10408-owned). The marker moves `.seeded` → `.seeded.v3`, so an existing install re-seeds
  once on the first chroot call after the upgrade (the PRoot rootfs fingerprint is
  unchanged; the missing marker is what forces the seed). Sessions: the session root
  `$SROOT` is chcon'd `system_file` before the symlinks are created (they inherit it; the
  `.attr` name is skipped by the link loop), the shared bind shows the rootfs labels, and
  the tmpfs `/dev` nodes are relabeled after mknod: `null_device`, `zero_device`,
  `full_device`, `random_device`, `urandom_device`, `owntty_device` (tty), and `/dev/shm`
  `app_data_file`. A failed chcon on a required node or on the seed tree fails the seed
  (bootstrap FAILED → PRoot fallback); `full` and `tty` chcon are best-effort.
- *Why `system_file`.* Checked in AOSP main sepolicy: `private/domain.te` has
  `allow { appdomain coredomain } system_file:file { execute read open getattr map };`,
  `allow domain { system_file … }:dir r_dir_perms;` and `allow domain system_file:lnk_file
  { getattr read };`; `private/app.te` adds `allow appdomain system_file:file x_file_perms;`
  (which brings `execute_no_trans`) and `allow appdomain system_file:lnk_file { getattr open
  read };`. Writes are neverallowed (`neverallow appdomain system_file_type:dir_file_class_set
  { create write … }`). So a `system_file` tree is readable, executable and not writable by
  untrusted_app. `domain.te` grants every domain rw to `null_device`, `zero_device`,
  `random_device` and `owntty_device` (full is not granted — `/dev/full` stays denied).
  KernelSU's `ksu` domain is permissive with `mlstrustedsubject` and allow-all
  (KernelSU `kernel/selinux/rules.c`), so the chcon calls and the categorized transition
  are not blocked by policy (to be confirmed on the device).
- *Request line*: 8 fields, `FILES CWD CMD STDIN MOUNTS MODE SESSION CONTEXT`. CONTEXT is
  the app's own `/proc/self/attr/current` read once per process (`ChrootShellRunner.appContext`;
  empty + `chroot: app context unavailable (…)` when unreadable). The wrapper validates it
  (`u:r:untrusted_app[_*]:s0[:c…]`, charset `[A-Za-z0-9_:,]`, ≤ 80 chars) and dies
  `context rejected` otherwise; empty means no transition (ksu, as before). kill/reap/forget
  send no context.
- *Transition (helper).* `chroot-drop <root> <uid> <gid> <context|-> <program> [args…]`:
  after chroot, the cap drop and `no_new_privs`, when a context is given it opens
  `/.attr/current` fresh, writes the context (the kernel's opener-mm check needs the task
  itself to open and write) and fails closed on any error (exit 125, `chroot-run: drop
  helper: …`) before `execve`, so the jail program never runs in the ksu domain. The helper
  validates the context prefix/charset again.
- *`/.attr` bind.* When a context is requested the wrapper binds `/proc/<pid>/attr` to
  `$CHROOT_ROOT/.attr`: for term and background the wrapper itself (it execs the helper, so
  the pid is the same across both execs); for foreground calls a child `/system/bin/sh`
  (new pid) binds its own attr dir, then execs the helper and the shell — the parent keeps
  the EXIT trap (which now also umounts and rmdirs `$ROOT/.attr`) and the exit status.
  Sessions' `.attr` bind is removed by `purge_session` like the other session mounts.
- *kill/reap* stays in the ksu domain (context `-`): ksu is permissive + mlstrustedsubject,
  so reading `/proc/<pid>/stat|root` and signalling untrusted_app:s0:c… processes is
  expected to work; the app's `destroyForcibly` remains the fallback.
- *Known limit (from the plan).* Binaries inside the workspace (`app_data_file`) no longer
  execve under untrusted_app (`execute_no_trans` is not granted on app_data_file);
  scripts through an interpreter still run, `.git/hooks` do not.
- Verified in source only: extracted wrapper/bootstrap pass `sh -n` and `bash -n`; the unit
  tests' 73 script literals were checked against the extracted scripts; the build compiles
  the helper and runs the tests.
- Device check: install 681, runner on. The PRoot rootfs fingerprint is unchanged, so no `chroot: reseed …`; the missing
  `.seeded.v3` marker makes the seed re-copy and relabel (`chroot-bootstrap: seeded …`); the
  jail then
  runs `id` = uid 10408, `cat /.attr/current` = `u:r:untrusted_app:s0:c…` (the app's context),
  `echo $WORKSPACE_MODE` = chroot, `ls /` and `rg --version` work (read + exec), and writing
  in `/root` and `/workspace` works. Terminal tab: same. Background command + kill: ends.
  Diagnostics: no `wrapper rejected the call (chroot-run: drop helper: …)` and no
  `attr bind failed`. If the seed's chcon is denied the log names the failing chcon line
  (`chroot-bootstrap: chcon … failed`) and the workspace falls back to PRoot.

**681 build (run 52415605431, commit `511a010`, green): assemble 7m 28s, tests 1m 47s,
warnings (none), release `aistack/681` published.** The NDK compiled the changed helper
(`<context|->` argument), `:workspace:testDebugUnitTest` ran and passed with the 8-field
request and the new script assertions, and the APK assert passed. Device check next (see
the untrusted_app transition section above): first chroot call should log
`chroot-bootstrap: seeded …` (the `.seeded.v3` marker re-seeds once) and the jail should
show `cat /.attr/current` = the app's context.

**681 device run: the seed finished, the wrapper died on `/dev/urandom`; relabel speeds up
(683).** From the Diagnostics (tag `WorkspaceChroot`) of the first 681 chroot call:
07:36:43 `chroot: root available (/system/bin/su)` → 07:45:03 `chroot-bootstrap: seeded …`
→ 07:45:04 `chroot: wrapper rejected the call (chcon: '…/root/dev/urandom' to
u:object_r:urandom_device:s0: Invalid argument chroot-run: chcon urandom failed); falling
back to PRoot` — the command ran on PRoot (`WORKSPACE_MODE=proot`, uid 0). `su -c ls -lZ`
afterwards: the tree is `system_file`, `usr/bin/dash` `system_file`, `/root` and
`/root/root` (empty) `app_data_file`, `/data/local/linux/ws/<root>/.seeded.v3` present,
`chroot-drop` 8288 bytes / `chroot-run.sh` 20117 bytes (681 texts). So the relabel and the
marker bump work; three fixes for 683:
- *Node labels from the phone, not from AOSP names.* `su -c 'ls -lZ /dev/null /dev/zero
  /dev/full /dev/random /dev/urandom /dev/tty'`: `null_device`, `zero_device`,
  `random_device`, `random_device` (urandom — this policy has no `urandom_device`, chcon to
  it is EINVAL), `device` (full), `owntty_device` (tty). The wrapper now chcons urandom
  `random_device`, full `device` (best effort), tty `owntty_device` (best effort).
- *Seed relabel in one process.* `find … -exec chcon … {} +` on toybox forks one chcon per
  file — 16k files took ~500 s (the 07:36:43 → 07:45:03 gap; the PRoot rootfs walk itself
  is 16,082 entries). The seed now runs `chcon -Rh u:object_r:system_file:s0 "$ROOT"` and
  `chcon -Rh u:object_r:app_data_file:s0 "$ROOT/root"` (toybox chcon `-R` recurses
  in-process, `-h` uses lsetfilecon and never follows symlinks). The marker bumps to
  `.seeded.v4` so the new seed (with the fast chcon pass) runs once
  even where 681 already seeded the tree.
- Note for the next check: if the seed step is still slow, the log line between `root
  available` and `seeded` tells whether it was the seed or something else (the fingerprint
  walk was measured at 1.3 s under PRoot).

**683 build (run 52423105730, commit `ad027e3`, green): assemble 10m, tests 2m 45s,
warnings (none), release `aistack/683` published.** `:workspace:testDebugUnitTest` ran and
passed with the phone-label / `chcon -Rh` changes, APK assert passed. Device check next.

**683 device check (aistack workspace) — the untrusted_app transition is live.**
- Diagnostics: 08:36:05 `chroot: root available (/system/bin/su)` → 08:36:34
  `chroot-bootstrap: seeded …` (29 s for the `.seeded.v4` seed including `chcon -Rh` on
  both trees; 681's `find -exec chcon` seed took ~500 s) → 08:36:35 `chroot: workspace l2s
  repair a3d9b47b-…: fixed=18 removed=36 unresolved=0`. No warning lines.
- In the jail: `WORKSPACE_MODE=chroot`, `id` = `uid=10408(workspace) gid=10408(workspace)
  groups=10408(workspace)`, `ls /` lists the tree, `rg --version` → `ripgrep 15.1.0`,
  writes in `/root/trans-test.txt` and `/workspace/trans-test.txt` both landed.
- Domain proof: `su -c 'ls -lZ /data/local/linux/ws/a3d9b47b-…/root/root/trans-test.txt'`
  → `-rw-r--r-- u0_a408 u0_a408 u:object_r:app_data_file:s0:c152,c257,c512,c768` — the
  app's MCS categories on a file the jail created: the creator ran as
  `untrusted_app:s0:c152,c257,c512,c768`, not ksu.
- `cat /.attr/current` inside the jail (and `ls /.attr`) is `Permission denied`: untrusted_app
  cannot open proc attr files (`ls -Z` inside the jail prints `?` for the same reason), so
  the in-jail readback from the plan is not available; the file-label check replaces it.
- Background session: `bg mode=chroot uid=10408` logged, pid file `bg-ffd2a4e7.pid` in
  `/tmp/rikkahub/chroot/`, `workspace_shell_kill` ended it with exit code 143 — MODE=kill
  from the ksu-domain kill helper reaches untrusted_app processes.
- Still to check: the terminal tab (uid and a written file's label) and the PRoot cross-read
  (runner off: read the jail-created `/workspace/trans-test.txt`; the old label-mix failure
  on `rikkahub/.claude/skills` / `rikkahub/web-ui/AGENTS.md` is pre-683 files and stays).

**683 device check — remaining items, passed.** Terminal tab: `id` = uid 10408 and
`echo x > /root/term-test.txt` inside the tab; `su -c 'ls -lZ
/data/local/linux/ws/a3d9b47b-…/root/root/term-test.txt'` from Termux (the su command must
run from Termux, not from inside the jail where it just asks for a password) →
`u:object_r:app_data_file:s0:c152,c257,c512,c768`. Cross-mode, runner off (PRoot, app
domain): `cat /workspace/trans-test.txt` printed `ws-write` (the jail-created file reads
from PRoot — the label mix is gone for post-683 files) and PRoot wrote
`/workspace/proot-test.txt`; runner back on: the jail read it (`proot-write`) and wrote
`jail-test2.txt`. Test files removed from /workspace and /root afterwards. The ksu-era
symlinks `rikkahub/.claude/skills` / `rikkahub/web-ui/AGENTS.md` are still reported modified
by `git status` in PRoot (created before the transition; recreate in-chroot to fix).

**KernelSU profile trimmed to 7 caps — SETPCAP and FOWNER dropped (next build 687).** The
AIStack template on the phone goes from nine caps to
`DAC_OVERRIDE, CHOWN, SETUID, SETGID, SYS_CHROOT, SYS_ADMIN, MKNOD` (re-apply the template
to `dev.aistack`; the profile is device-side, not in the repo). What changed in source:
- *SETPCAP*: only the helper's `PR_CAPBSET_DROP` loop used it. `chroot-drop` now treats
  `EPERM` there as best effort (after `setresuid` the kernel clears
  permitted/effective/ambient and `no_new_privs` is set, so the bounding set cannot gain
  anything on execve).
- *FOWNER*: the seed's `cp -a` keeps the app's 10408 ownership, so the directory chmods
  used to run before `chown -R 0:0`; the seed now chowns `$ROOT` first and chmods after
  (root without FOWNER can chmod only what it owns). The wrapper's `chmod 1777 "$TMPDIR"`
  (the app's dir) is now `chown 0:0 "$TMPDIR" && chmod 1777 "$TMPDIR"`. The self-check's
  `chmod others file (FOWNER)` probe is removed; its other probes (DAC_OVERRIDE, Global
  namespace, SYS_ADMIN bind + tmpfs, MKNOD, CHOWN, SYS_CHROOT) stay.
- Marker `.seeded.v4` → `.seeded.v5` (one re-seed applies the reordered seed).
- What the remaining caps still back: SYS_ADMIN (mounts/umount), SYS_CHROOT (helper,
  kill/reap chroot), MKNOD (`/dev` nodes), CHOWN (seed/session chowns), SETUID/SETGID
  (helper drop), DAC_OVERRIDE (reading the app-owned PRoot rootfs, `$TMPDIR`/binds under
  app-owned dirs). SETUID/SETGID failures would surface as `chroot-run: drop helper:
  setgroups/setresgid/setresuid: Operation not permitted`.
- Device check: change the template to the 7 caps and re-apply it to dev.aistack, then a
  chroot call from a fresh app process: expect `chroot-bootstrap: seeded …` (v5 re-seed)
  and the normal `id` = uid 10408; no `chroot-check: … failed` line. Then a background
  command + kill and the terminal tab as before. If a removed cap is still needed the
  log names it (`chroot-check: chmod others file` no longer exists; look for `chown
  (CHOWN)`, or a helper failure).

**688 — seed no-follow (symlink hardening after the Gemini review).** The seed runs
root-side on a tree copied from the agent-writable PRoot rootfs; before this, every
`chown`/`chmod`/`>>` in the seed followed symlinks, so a planted link at a fixed path could
redirect a root write outside the tree — e.g. a `root` symlink in the PRoot rootfs pointing
at `/data/local/linux/chroot-run.sh` got the wrapper chowned to 10408 on the next seed, and
the app could then rewrite the root-run wrapper (root in ksu on the next `su -c`). Fix:
- `for p in root etc/passwd etc/group etc/resolv.conf tmp var/tmp`: a symlink at any of
  those fixed paths is unlinked before the seed touches them (`$ROOT/root` is created by
  the `mkdir -p` line so the home dir still exists).
- `chown -hR 0:0 "$ROOT"` and `chown -hR 10408:10408 "$ROOT/root"` (toybox `-h` =
  lchown); the `/root` chown/chmod is guarded with `[ ! -L ]` too.
- the passwd/group appends and the resolv.conf chmod are guarded with `[ ! -L ]`.
- setuid/setgid bits cp -a carried over are stripped:
  `find "$ROOT" -type f -perm /6000 -exec chmod ug-s {} +` (NNP already blocks them; second
  lock; toybox find's `-perm /MODE` matches only those files, so no per-file chown storm).
- marker `.seeded.v5` → `.seeded.v6` (one re-seed).
Defense-in-depth queue kept from the review (each its own build, order after 688):
1. `chroot-drop`: delete the dead `PR_CAPBSET_DROP` loop (no CAP_SETPCAP now → EPERM every
   call); seccomp blocklist before execve (NNP set → no caps needed): io_uring*, bpf,
   userfaultfd, perf_event_open, ptrace, process_vm_readv/writev, kcmp, keyctl/add_key/
   request_key, personality, unshare, setns, mount, umount2, pivot_root, fsopen/fsconfig/
   fsmount/move_mount/open_tree, init_module/finit_module/delete_module, kexec*,
   reboot, swapon/swapoff, open_by_handle_at/name_to_handle_at, chroot, setuid family,
   capset, socket(AF_ALG/AF_PACKET/AF_VSOCK); rlimits (CORE 0, FSIZE, NOFILE).
2. native kill/reap in `chroot-drop` (today `"$HELPER" "$K" 10408 10408 "-" /bin/sh
   /act.sh` runs the seeded tree's dash+libc in the permissive ksu domain).
3. private mount namespace: `unshare(CLONE_NEWNS)` + `mount(NULL, "/", NULL, MS_REC |
   MS_PRIVATE, NULL)` in the helper before exec'ing the wrapper, so mounts are per-call and
   vanish at exit (the Global ns is still needed to start, to see app data).
4. session lock held outside the jail (fd 9 reaches the jailed shell, which can
   `flock(9, LOCK_UN)`); `/.attr` detach after the dyntransition write if the kernel allows
   it (untrusted_app already gets EACCES on `/.attr`).
5. keep the "unnecessary" defense in depth on the list too (operator: likes it): noexec/
   nosuid/ro mount flags, stricter path validation, etc. — to be picked up after the above.

**687 and 688 builds green.** 688 (run 52437922341, commit `bbf6521`): assemble 7m 51s,
tests 1m 54s, warnings (none), release `aistack/688` published; `:workspace:compileDebugUnitTestKotlin`
ran fresh with the new assertions. 687 (the 7-cap source changes) also published
(`aistack/687`). Device check next: install 688 (carries both), edit the AIStack KernelSU
template to `DAC_OVERRIDE, CHOWN, SETUID, SETGID, SYS_CHROOT, SYS_ADMIN, MKNOD` and
re-apply it to dev.aistack; the first chroot call should log `chroot-bootstrap: seeded …`
(the `.seeded.v6` re-seed) and run as uid 10408 with no `chroot-check: … failed` line;
then background + kill and the terminal tab.

**688 device run: the 7-cap profile broke the seed at chmod/chcon on the 10408-owned
/home; reorder (next build 690).** With the template at the 7 caps the seed failed:
`chmod: chmod '…/root/root' to 0700: Operation not permitted` and `chcon: '…/root/root'
to u:object_r:system_file:s0: Operation not permitted` (also .bashrc, .profile) — chmod
and the `security.selinux` xattr on a file root does not own are EPERM without
CAP_FOWNER. The 688 seed chowned `/root` to 10408 before the chmod 700 and the
`chcon -Rh system_file "$ROOT"` (which walks into `/root`), so the seed exited 1 and
the call fell back to PRoot (fail-closed as designed). Fix: chmod 700 and both chcon
passes (system_file tree, then app_data_file home) run while root still owns the tree;
`chown -hR 10408:10408 "$ROOT/root"` is the last step before the marker. Marker
`.seeded.v6` → `.seeded.v7` (one re-seed); a unit test asserts the chcon precedes the
chown. Source-verified only — the next dispatched build is the check.

**690 build (run 52443222747, commit `c0193fa`, green): assemble 8m 2s, tests 1m 56s,
warnings (none), release `aistack/690` published.** `:workspace:testDebugUnitTest` ran and
passed with the chcon-before-chown ordering assertion. Device check next with the 7-cap
profile: install 690, first chroot call re-seeds (`.seeded.v7`) and must come up uid 10408
with no `chroot-check: … failed` and no chmod/chcon EPERM in the seed.

**690 device check with the 7-cap profile (`DAC_OVERRIDE, CHOWN, SETUID, SETGID,
SYS_CHROOT, SYS_ADMIN, MKNOD`) — PASSED.** The reordered seed (690) ran cleanly: the
first call came up `WORKSPACE_MODE=chroot`, uid 10408, `ls /` and `rg --version` work,
writes in `/root` and `/workspace` land, `/.attr` is EACCES (transition active); no
`chroot-check: … failed`, no chmod/chcon EPERM. 688's failure was the chown-before-chmod
order, fixed in 690.

**692 — bootstrap back-off (operator: 3 failures in a row → 10 minutes).** The bootstrap
(seeding and wrapper/helper loading) could be re-attempted on every call — every PRoot
fallback drops the per-process bootstrap memo (`forgetBootstrapState`), so a broken seed
re-ran on each call (the 688 device run: one failed seed per call). `ChrootShellRunner`
now keeps per-workspace (linuxDir path) consecutive-failure count and a back-off deadline,
in memory only (an app restart retries at once): three failed bootstraps in a row (Any
outcome FAILED from `bootstrap()`) log `chroot: bootstrap failed 3 times in a row for
<root>; backing off for 10 minutes` once and skip the bootstrap for ten minutes
(`BOOTSTRAP_FAILURE_LIMIT = 3`, `BOOTSTRAP_BACKOFF_MS = 10 min`). While backed off,
`execute`, `startBackground` and `terminalLaunch` do not run `su`/the seed and fall back
to PRoot (or return the reason with the fallback off). A successful bootstrap (`READY`, or
a chroot call that gets past the bootstrap) resets the count; after the deadline the next
call tries again with a fresh count. Wrapper rejections after a successful bootstrap are
not counted (they are cheap and clear when the cause is fixed). Unit tests: three failing
bootstraps → the fourth `execute` makes no `su` call and still returns the PRoot result,
with the warn once; and a success between failures resets the count. Source-verified only
— the next dispatched build is the check.

**692 red in tests on the new reset-count test; 693 green with the test fix.** 692
(`ea5ef84`, run 52447657520): assemble 7m 29s, `:workspace:testDebugUnitTest` failed once
— `a successful bootstrap resets the failure count` (ComparisonFailure at
ChrootShellRunnerTest.kt:536): after a successful bootstrap the per-process memo keeps the
bootstrap from re-running, so the post-reset failing execute went straight to the wrapper
("ok") instead of the seed — the test's premise, not the code. 693 (`e082e57`, run
52508637336): assemble 6m 51s, tests 1m 43s, warnings (none), release `aistack/693`
published; the test drops the memo with `rootfsChanged` before each post-reset failing
attempt and asserts both reach the seed.

**Hardening queue item 1 — `chroot-drop`: dead bounding-set drop removed, seccomp
blocklist and rlimits added (next build).** From the Gemini review, defense-in-depth pass:
- *Removed*: the `PR_CAPBSET_DROP` loop (with the 7-cap profile there is no CAP_SETPCAP, so
  every call was EPERM and tolerated — dead code). `setresuid` clears
  permitted/effective/ambient and `no_new_privs` blocks any gain on execve; the ambient
  clear, `setgroups(0)`, `setresgid`/`setresuid`, `capset` zero and `PR_SET_NO_NEW_PRIVS`
  stay.
- *seccomp*: `install_seccomp()` (after the attr transition, before `execve`; NNP is
  already set so no cap is needed) installs a classic BPF blocklist returning EPERM:
  io_uring_setup/enter/register, bpf, userfaultfd, perf_event_open, ptrace,
  process_vm_readv/writev, kcmp, keyctl/add_key/request_key, personality, unshare, setns,
  mount, umount2, pivot_root, fsopen/fsconfig/fsmount/fspick/move_mount/open_tree,
  init_module/finit_module/delete_module, kexec_load/kexec_file_load, reboot, swapon,
  swapoff, open_by_handle_at/name_to_handle_at, chroot, setuid/setreuid/setresuid/
  setgid/setregid/setresgid/setgroups/capset, syslog, and `socket(AF_ALG | AF_PACKET |
  AF_VSOCK)` (args[0] checked). Everything else stays allowed (AF_INET/INET6/UNIX/NETLINK,
  fork/exec, …). An arch mismatch is `SECCOMP_RET_KILL_PROCESS`; x86_64 also refuses the
  x32 bit (0x40000000). The program is built per ABI with `#ifdef __NR_…` from the NDK
  headers, so the four ABI builds of the helper compile the same source.
- *rlimits* (`apply_rlimits()`, best effort): RLIMIT_CORE 0, RLIMIT_MEMLOCK 0,
  RLIMIT_FSIZE 8 GiB (one runaway write cannot fill /data), RLIMIT_NOFILE 4096.
  RLIMIT_NPROC is left alone (per real UID 10408 — would throttle the app's threads) and
  RLIMIT_CPU too (long builds are legitimate).
- The `/.attr` transition write still runs before the filter (it needs open/write only).
- Source-verified only: the helper is compiled by the NDK in the next build; the device
  check is a chroot call (`id`, `rg --version`, a write) plus trying a blocked syscall —
  e.g. `python3` is not in this rootfs, use `unshare -m true` (expect EPERM) or `mount`
  (EPERM) inside the jail.

**695 build (run 52512871275, commit `be5411d`, green): assemble 6m 39s, tests 1m 55s,
warnings (none), release `aistack/695` published.** The NDK compiled the seccomp/rlimits
helper for every ABI (the application register in the log is clean). Device check next:
chroot call (`id`, `rg --version`, a write) plus `unshare -m true` and `mount` inside the
jail expecting EPERM.

**Decision 2026-12-29 (operator): the workspace-exec limitation stays, documented.** Another
agent's workspace hit it on 693: scripts/hooks in `/workspace` fail with 126 since the
jail moved to `untrusted_app` (683) — `app_data_file` has `execute` but no
`execute_no_trans` under targetSdk 37, so direct `execve` of workspace files (scripts with
a shebang included; git hooks, which git execve's) is EACCES. PRoot always behaved this
way (it is untrusted_app too); the ksu-domain jail (pre-683) was the exception. Workaround
kept: run scripts through the interpreter (`sh hook.sh`), `--no-verify`, and keep anything
that must be exec'd in the rootfs (`system_file`). The alternative — dyntransitioning the
jail to the legacy `untrusted_app_27` domain (which has `app_data_file:file
execute_no_trans`) — was offered and declined: it loosens the domain back to Android-8
rules. Not revisited.

**695 device probe (from the app's own shell tool, after install): the seccomp filter is
live.** `WORKSPACE_MODE=chroot`, uid 10408; `rg --version` (ripgrep 15.1.0), `git --version`
(2.53.0) and `getent hosts example.com` (DNS over sockets) all work; writes in `/tmp` land;
`setarch aarch64 true` → `failed to set personality to aarch64: Operation not permitted`
(personality is an unprivileged syscall when not blocked, so the EPERM is the seccomp
filter — the phone is on 695) and `unshare -m true` → `Operation not permitted`; `mount`
only complains about the missing mtab (`/proc` is not mounted in the jail, as designed);
a `chmod +x` script in `/tmp` still exits 126 (`Permission denied`) — the accepted
app_data_file exec limit, unchanged.
**Hardening queue item 2 — native `--kill` / `--reap` in `chroot-drop` (next build).** The
wrapper's `MODE=kill` / `MODE=reap` used to build a private root under
`/data/local/linux/.kill.$$` (binds of the workspace rootfs's bin/lib/usr plus `/proc`),
enter it through the drop helper and run `/bin/sh /act.sh` — a dash and libc copied from
the workspace's PRoot rootfs, in the permissive ksu domain. That was the last path where
seeded-tree code ran outside the untrusted_app jail. The helper does the walk itself now:
- Two native modes on the helper CLI: `chroot-drop <root> <uid> <gid> - --kill <pid>...` and
  `chroot-drop <root> <uid> <gid> - --reap` (context must be `-`; uid/gid are the usual
  10408; `--kill` needs at least one pid, `--reap` takes none). Same drop as exec mode
  (`setgroups`/`setresgid`/`setresuid`, capset zero, NNP), then the same seccomp blocklist
  and rlimits, then the walk in C: `/proc/<pid>/stat` (ppid read after the last `)`, so a
  comm with spaces or parens is fine), the PPid tree expanded to a fixed point for `--kill`
  (the given pids plus every transitive child, MAX_TREE 4096, MAX_PID 4194304), and for
  `--reap` `readlink` of `/proc/<pid>/root` with every process whose root starts with
  `/data/local/linux/ws/` picked. `kill(SIGTERM)`, `nanosleep` 0.5 s, `kill(SIGKILL)`,
  best effort (a vanished or unsignallable pid is skipped), exit 0. `--reap` prints
  `reap: <pids>` sorted (or `reap: none`) exactly as the script did; `--kill` prints
  nothing. A malformed call or an unopenable `/proc` is 125 with the usual
  `chroot-run: drop helper:` line.
- No chroot for the signal modes: the helper reads the host `/proc` (the only paths it
  opens); the wrapper passes `$ROOT` for the prefix check and the existing rootfs guard
  only. Every syscall the walk needs (open/read/close/readlink/getdents64/kill/nanosleep)
  is allowed by the seccomp blocklist from item 1.
- The wrapper's kill/reap block no longer creates `.kill.$$`, binds anything or writes
  `act.sh`; it keeps its pid-list validation (`kill takes no session`, `kill takes a pid
  list`, `pid list too long`, `bad pid list`, `reap takes no command`) and then calls the
  helper (`"$HELPER" "$ROOT" 10408 10408 "-" --kill $CMD` / `... --reap`) and exits with
  its status. `runKillRequest` / `runReapRequest` are unchanged (same request line, same
  `reap:` report parsing). `ChrootTermination.kt` / `ChrootOrphans.kt` comments updated.
- Tests: the wrapper-literal assertions now check the `--kill` / `--reap` invocations and
  that `/act.sh`, `KILLEOF`, `REAPEOF` and `/data/local/linux/.kill.` are gone. The wrapper
  passes `sh -n` and `bash -n`.
- Source-verified only: the NDK compiles the helper in the next dispatched build; a tcc
  syntax check against host headers here was clean (only that check's long-standing
  implicit `setresgid`/`setresuid` warnings, which the NDK build does not have). Device
  check after install, under the 7-cap profile: a background command whose `kill` ends with
  exit 143 (the 683 check), the terminal tab opened once, and a `reap` at app start after a
  force-stop with a jailed sleep running (no `chroot-run: drop helper:` lines in the log).
**The ksu-era symlinks cannot be unlinked from the jail either (2026-12-29, tried from the
assistant's shell in the chroot).** The suggested in-chroot recreate fails at the rm step:
with `WORKSPACE_MODE=chroot` (uid 10408, untrusted_app with the app's MCS categories),
`rm rikkahub/.claude/skills` and `rm rikkahub/web-ui/AGENTS.md` return `Permission denied`
and `mv` the same; the old links are pre-683 ksu-domain files (`?` in `ls -lZ`). Fresh
links in the same directories work: `ln -s ../.agents/skills .claude/skills-new` shows
`lrwxrwxrwx+` and `readlink` reads it (`../.agents/skills`). So the unlink has to come
from the ksu domain: from Termux, `su -c 'rm /data/user/0/dev.aistack/files/workspaces/<root>/files/ai-stack/rikkahub/.claude/skills /data/user/0/dev.aistack/files/workspaces/<root>/files/ai-stack/rikkahub/web-ui/AGENTS.md'`
(the `<root>` is the workspace dir that holds `ai-stack/rikkahub`; `restorecon -R` on the
two paths from the same `su` is the fallback if the rm is refused), then run the two
`ln -s` in the jail or PRoot - the new links take the app's label and read from both
sides. Corrects the "(created before the transition; recreate in-chroot to fix)" note in
the 683 check.
**ksu-era symlinks fixed from the jail by the directory swap (2026-12-29).** The unlink of
the two old links stays EACCES from the jail (see the note above), but the *directory* that
holds a link is app-labelled and can be renamed: `mv .claude /workspace/ksu-trash-claude`
(rename within the /workspace bind, not to /tmp — that crosses mounts and GNU mv falls into
its copy fallback, which then fails on the unreadable link), `mkdir .claude`, `ln -s
../.agents/skills .claude/skills`; then the same for `web-ui` (rename to
`/workspace/ksu-trash-web-ui`, `mkdir web-ui`, move every entry back except `AGENTS.md`,
`ln -s CLAUDE.md web-ui/AGENTS.md`). The fresh links show `lrwxrwxrwx+`, `readlink` and
open-through work, and `git status` in the jail is clean with the same tracked blobs
(120000 `2b7a412` / `681311e`). The two old links sit outside the repo at
`/workspace/ksu-trash-claude` and `/workspace/ksu-trash-web-ui` — still un-unlinkable
from the jail, removable from root (Termux `su`) or left.
**Trash removed, and `su -M` is what sees the app data (2026-12-29, from Termux).** A plain
`su` from Termux inherits a masked mount namespace whose `/data/user/0` lists only
`com.google.android.gms` and `com.termux`, so the earlier find/`ls` matched nothing;
`su -M` (KernelSU mount master) shows the real `/data/user/0`. The aistack workspace files
dir is `/data/user/0/dev.aistack/files/workspaces/a3d9b47b-a23c-47f6-81f5-84d6d47a662d/files`
(the same a3d9b47b root as the 683 notes); `su -M -c 'rm -rf .../files/ksu-trash-claude
.../files/ksu-trash-web-ui'` removed both trash dirs. `/workspace` is back to four entries
(`ai-stack probe.txt rikkahub-agent-pure searchmob-upstream`); the fresh
`.claude/skills` / `web-ui/AGENTS.md` still read (`lrwxrwxrwx+`) and `git status` is clean.
**700 build (run 52531710125, commit `20b7a1a`, green): assemble 7m 37s, tests 1m 51s,
warnings (none), release `aistack/700` published** (APK `aistack-3.4.1-700.apk` +
`aistack-3.4.1-700-source.tar.gz`); dispatch tag deleted. `:workspace:compileDebugUnitTestKotlin`
and `:workspace:testDebugUnitTest` ran and passed with the new `--kill` / `--reap` wrapper
assertions. The published log is the 400-line tail of the Gradle output, so the NDK's
chroot_drop compile lines are not in it; the green assemble is the compile check (no
warnings). Device check next with 700 under the 7-cap profile: chroot `id`/`rg`/write, a
background command + kill (expect exit 143, no `chroot-run: drop helper:` line), the
terminal tab once, and a reap at app start after a force-stop with a jailed sleep running.
**700 device probe (after install) — the native kill/reap works, the 7-cap gaps close.**
- *From the app's own shell tool in the jail (foreground call):* `WORKSPACE_MODE=chroot`,
  uid 10408; `rg --version` (ripgrep 15.1.0), `git --version` (2.53.0), `getent hosts
  example.com` (IPv6 answer) fine; writes in `/tmp` and `/workspace` landed (probe files
  removed); `unshare -m true` and `setarch aarch64 true` both EPERM — the seccomp filter
  is live in 700.
- *Background command + kill, 7-cap profile:* started `echo bg-start; sleep 600` as a
  background task (`bg-start` in the task log, pid 26825 in
  `/tmp/rikkahub/chroot/bg-88248bc7.pid`), then killed it: exit code 143 (TERM), and
  `kill -0 26825` from the jail says `No such process`. This is the native `--kill` mode
  on device (no seeded-tree `/bin/sh`, no `.kill.$$` dir) — the first background+kill run
  under the 7-cap profile (683 ran it at 9 caps).
- *Terminal tab:* opened once, `id` → `uid=10408(workspace) gid=10408(workspace)
  groups=10408(workspace)` (operator paste).
- *Reap:* a jailed background `sleep 900` was running (task 417aee7c) when the app was
  force-stopped; on reopen the app logged `chroot: reaped 2 orphaned jail process(es)`
  (operator paste, tag WorkspaceChroot) — the native `--reap` mode. After the restart
  `/tmp/rikkahub` is gone (the temp dir cleanup at app start) and the background task
  registry reports the old task unknown ("Background commands do not survive app
  restarts").
- Still not individually exercised: the other blocked syscalls and the rlimits (FSIZE
  8 GiB, NOFILE 4096); the untrusted_app_27 fallback stays declined; hardening queue items
  3+ (private mount namespace, session lock outside the jail, /.attr detach, the
  defense-in-depth list) and the bootstrap back-off (unit-tested only) remain as noted.
**700 probe, second pass — the seccomp blocklist and the rlimits, exercised from the jail
(2026-12-29, app shell tool).** Nothing here needed a toolchain: the rootfs's perl 5.40 has
`syscall(NR, args...)`, and bash's `ulimit` reads the limits with getrlimit directly
(`prlimit` cannot: it reads `/proc/<pid>/limits` and the jail has no `/proc`).
- *seccomp*: a raw-syscall sweep with the arm64 numbers (from linux-libc-dev's
  `asm-generic/unistd.h`) returned `-1 EPERM` for every entry of the 695 blocklist —
  io_uring_setup/enter/register (425/426/427), bpf 280, userfaultfd 282, perf_event_open
  241, ptrace 117, process_vm_readv/writev 270/271, kcmp 272, keyctl 219, add_key 217,
  request_key 218, personality 92, unshare 97, setns 268, open_tree 428, move_mount 429,
  fsopen 430, fsconfig 431, fsmount 432, fspick 433, name_to_handle_at 264,
  open_by_handle_at 265, setuid 146, setreuid 145, setresuid 147, setgid 144, setregid
  143, setresgid 149, setgroups 159, capset 91, syslog 116, chroot 51, mount 40, umount2
  39, pivot_root 41, init_module 105, finit_module 273, delete_module 106, kexec_load
  104, kexec_file_load 294, reboot 142, swapon 224, swapoff 225, and socket() with
  AF_ALG 38, AF_VSOCK 40, AF_PACKET 17. Control: `socket(AF_INET, SOCK_STREAM, 0)` → fd 3.
  Some of those would be EPERM anyway (mount, chroot, reboot, syslog, capset, setgroups,
  kill a foreign pid); the clean proofs of the *filter* are the calls that succeed or fail
  with something other than EPERM for an unprivileged uid: unshare(0) (no-op), personality
  (query), setuid/setresuid/setgid/setresgid(10408) (no-op), ptrace(PTRACE_TRACEME),
  process_vm_readv on self (EINVAL), name_to_handle_at, socket(AF_ALG) — all EPERM here.
  (Android's zygote seccomp may also block some of the list; the filter's own effect is
  established by the clean proofs and by the filter living in the helper.)
- *rlimits* (`ulimit -a` in the jail): core 0, memlock 0, file size 8388608 (1 KiB blocks =
  8 GiB), open files 4096, max user processes 23763, cpu unlimited — exactly the 695
  values. `ulimit -n 8192` → `cannot modify limit: Operation not permitted` (hard = 4096).
- *NOFILE exercised:* a bash `exec {fd}</dev/null` loop fails at fd #4087 (4086 opened
  + the shell's own) with EMFILE.
- *FSIZE exercised:* `dd if=/dev/zero of=/tmp/fsize_probe.bin bs=1M count=9000` wrote
  exactly 8589934592 bytes and died with `File size limit exceeded` (SIGXFSZ); the file was
  removed (df back to 86G used of 223G).
**700 probe, third pass — the bootstrap back-off triggered on device (2026-12-29).** The
lever: the wrapper path replaced by a directory (from Termux, `su -M -c 'mv
/data/local/linux/chroot-run.sh /data/local/linux/chroot-run.sh.bak && mkdir
/data/local/linux/chroot-run.sh'`), so the bootstrap's `cat > /data/local/linux/chroot-run.sh`
fails (exit 1, `Is a directory`) and every bootstrap attempt is a FAILED outcome.
- After a force-stop + reopen (the bootstrap memo is per process), four shell calls from the
  app: calls 1-3 each logged `chroot: wrapper install failed (exit=1: /system/bin/sh: can't
  create /data/local/linux/chroot-run.sh: Is a directory)` and returned on PRoot
  (`WORKSPACE_MODE=proot`, uid 0, `/proc` readable); the third logged `chroot: bootstrap
  failed 3 times in a row for a3d9b47b-a23c-47f6-81f5-84d6d47a662d; backing off for 10
  minutes` (logcat, tag WorkspaceChroot, 21:37:43.403); call 4 inside the window logged
  nothing — no bootstrap, no `su` — and returned on PRoot. Two other workspace roots
  (`3b6f0afb-…`, `c28ef11b-…`) that hit the broken wrapper in the same window showed the same
  3-then-back-off pattern.
- Restore (`rmdir` + `mv` back) and a force-stop + reopen: `WORKSPACE_MODE=chroot`, uid
  10408, `/proc` unreadable (the jail) — the counts and back-off live in memory only.
- Observation (not a defect in this test): while the per-process bootstrap memo is true (a
  process that already bootstrapped successfully), a wrapper that fails at exec is not a
  bootstrap failure — `su -c /data/local/linux/chroot-run.sh` returns 126 raw (`can't
  execute: Is a directory`) with no PRoot fallback, and the memo stays; the calls only
  re-enter the bootstrap after a restart (or another path that drops the memo).
**Hardening queue item 3 — one private mount namespace per wrapper call (next build).** The
wrapper ran in the global mount namespace (the KernelSU profile's "Mount namespace: Global"
is what makes the app data and the bind sources visible), so every bind it made (`/workspace`,
`/tmp`, the extra mounts, the tmpfs `/dev`, the `/.attr` bind, the session roots) existed in
the global namespace until the EXIT trap ran or the stale-session sweep removed them — a
wrapper killed mid-call (SIGKILL, process death) left them behind, and any process could
see them.
- `chroot-drop --mountns /data/local/linux/<program> [args...]`: new helper mode. Validates
  the path prefix, `syscall(__NR_unshare, CLONE_NEWNS)` (the NDK headers declare `unshare`
  and `CLONE_NEWNS` only with _GNU_SOURCE, so the syscall is called directly and the
  constant is defined in the file), then `mount(NULL, "/", NULL, MS_REC | MS_PRIVATE, NULL)`
  so nothing mounted under it propagates back to the global namespace, then
  `execve(argv[2], &argv[2], {"PATH=/system/bin", "AISTACK_MOUNTNS=1"})`. No seccomp, no
  drop, no chroot: the process stays uid 0 with the profile caps (a uid-0 exec keeps
  permitted/effective = bounding set = the 7 caps) and the wrapper execs the helper again
  for the real call. Errors print `chroot-run: drop helper: unshare: …` /
  `mount make-rprivate: …` and exit 125 → the app's wrapper-rejection path → PRoot fallback.
- The wrapper's first action (after PATH / die / dec, before the tty handling):
  `[ -x /data/local/linux/chroot-drop ] || die "drop helper missing"`, then, unless
  `AISTACK_MOUNTNS` is set, `exec /data/local/linux/chroot-drop --mountns "$0" "$@"`. Same
  pid, same fds: the request line on stdin, the tty (term mode) and the pid the `.attr` bind
  uses (`/proc/$$/attr`) are unchanged; `exec` replaces the script so the exit status is
  still the call's. The marker comes from the helper's fixed env, not the caller.
- Consequences: the wrapper's mounts are private to the call and vanish when the last
  process of the call tree exits — a killed wrapper leaves no mounts. The new namespace is a
  copy of the global tree, so the app data binds work; `/proc` is the same procfs (the
  native kill/reap modes walk it in their own namespace). The stale-session sweep and
  `purge_session` now read the call's own `/proc/mounts` — no leftover mounts from dead
  calls, a dead session's dir is plain files by then. Upgrade caveat: a stale
  global-namespace mount left by a pre-703 crash is no longer visible to the sweep; `su -M
  -c 'grep /data/local/linux /proc/mounts'` should show nothing, umount any old leftovers by
  hand.
- Tests: the wrapper-literal assertions check the re-exec line, `[ -z "$AISTACK_MOUNTNS" ]`
  and that `--mountns` comes before the first `mount --bind`; the wrapper passes `sh -n` and
  `bash -n`; a tcc host syntax check of the helper is clean (only the long-standing
  `setresgid`/`setresuid` warnings of that check).
- Source-verified only: the NDK compiles the helper in the next build. Device check: a
  foreground chroot call still comes up `WORKSPACE_MODE=chroot`, uid 10408 (a PRoot fallback
  with `wrapper rejected the call (… drop helper: unshare: …)` would mean the ksu domain or
  the profile caps refuse unshare(CLONE_NEWNS) and the item needs reworking); a background
  sleep + kill works; from Termux `su -M -c 'grep /data/local/linux /proc/mounts'` shows
  nothing while a chroot call or a background session is running (the mounts are private to
  the call); the terminal tab works; reap still works.
**707 build (run 52549255960, commit `c404b85`, green): assemble 10m 24s, tests 2m 29s,
warnings (none), release `aistack/707` published** (APK + source tarball); dispatch tag
deleted. `:workspace:compileDebugUnitTestKotlin` fresh and `:workspace:testDebugUnitTest`
passed with the `--mountns` wrapper assertions. The published log is the 400-line tail, so
the NDK's chroot_drop compile lines are not in it; the green assemble is the compile check.
Device check next: install 707, a foreground chroot call must still come up
`WORKSPACE_MODE=chroot` uid 10408 (a PRoot fallback with
`wrapper rejected the call (… drop helper: unshare: …)` would mean unshare(CLONE_NEWNS) is
refused in the ksu domain); then background + kill, terminal tab, reap, and from Termux
`su -M -c 'grep /data/local/linux /proc/mounts'` shows nothing while a chroot call or a
background session is running.
**707 device probe (after install) — the private mount namespace works, every mode on 707.**
- *Foreground call (app shell tool, first call after install):* `WORKSPACE_MODE=chroot`,
  uid 10408 — so `unshare(CLONE_NEWNS)` + make-rprivate + re-exec succeeded in the ksu
  domain; `rg --version` (ripgrep 15.1.0) fine, writes in `/tmp` and `/workspace` landed
  (probe files removed); `unshare -m true` in the jail is EPERM (the seccomp filter).
- *Mounts are private to the call:* with a jailed background sleep running (task 95db64f3),
  from Termux `su -M -c 'grep /data/local/linux /proc/mounts'` → `count=0` (the session's
  binds live in its own namespace); after the kill and the next foreground call the same
  check is still 0 and `sessions/` under `ws/a3d9b47b-…` is empty (the dead session's dir
  was swept).
- *Background + kill:* task 95db64f3 (`bg707-start; sleep 900`) started, killed → exit 143
  (TERM), pid 14712 from `/tmp/rikkahub/chroot/bg-95db64f3.pid` gone (`kill: No such
  process`).
- *Terminal tab:* opened once, `id` → `uid=10408(workspace) gid=10408(workspace)
  groups=10408(workspace)`.
- *Reap:* jailed background sleep (task 35f301a7) running at force-stop; on reopen the app
  logged `chroot: reaped 2 orphaned jail process(es)` (22:56:31.067, tag WorkspaceChroot;
  the Diagnostics log also shows `chroot: root available (/system/bin/su)` and
  `chroot-bootstrap: rootfs present`). After the reopen the shell is `mode=chroot` uid
  10408 and `/tmp/rikkahub` is gone (temp dir cleanup at app start).
- (Unrelated: another workspace's `ws/c28ef11b-…/sessions/` had a live `bg-b7e7ecda`
  session during the check.)
**Hardening queue item 4 — the session lock stays outside the jail; `/.attr` detached after
the transition (next build).**
- *Session lock keeper.* The session's lock fd (9) was inherited by the jailed shell (`exec …
  9>&9`), so the shell — or anything it ran — could release its own session's lock
  (`flock(9, LOCK_UN)`) and make a live session look dead to the sweep, which would then
  purge the dir under it. Now the wrapper forks: the child closes fd 9 (`exec 9>&-`), binds
  its own `/proc/<pid>/attr`, execs the helper and so is the jailed shell — its pid (the
  app's pid file, the kill tree), the pty for `term` and the exit status are the child's;
  the parent stays outside the jail as the keeper, holds fd 9 (the flock is on that open
  file description, so the child closing its copy does not release it), waits for the child
  (`wait $!`), exits with its status and its EXIT trap purges the session dir. The pid in
  `sessions/<id>/pid` is the keeper's now (it was only for debugging). The lock is released
  only when the keeper exits, i.e. after the jailed shell has exited or the keeper dies.
- *Child's own `/proc/<pid>/attr`.* `$$` stays the keeper's pid in a subshell, so the
  session child takes its pid from mksh's `$BASHPID` (pid of the shell or subshell; checked
  in mksh R59: sub=3457 vs main=3456); on a shell without it, the shell's own `read` of
  `/proc/self/stat`; an empty value is `die "attr pid failed"`. The foreground path is
  unchanged (its child `sh` already binds `/proc/$$/attr` itself; the wrapper-level bind
  that only served the session/term path is gone).
- *`/.attr` detach.* In the helper, when a context is given, a guard is forked right after
  the chroot, before the drop (still root with the profile caps): it blocks on a pipe; the
  parent writes one byte after the `/.attr/current` write succeeds, the guard
  `umount2("/.attr", MNT_DETACH)` in the call's mount namespace (the wrapper's
  `$CHROOT_ROOT/.attr` bind), reports on a second pipe and exits; the parent waits for the
  report and for the guard before seccomp/rlimits/execve. If the fork or the pipes fail, or
  the umount is refused, nothing changes — the bind stays for the wrapper's cleanup as
  before. If the parent dies first, the guard's read returns EOF and it exits doing nothing.
- Tests: wrapper-literal assertions updated (the `/proc/$SELF/attr` mount, `/proc/$$/attr`
  in `$R`, the `$BASHPID`/`STATLINE` fallback, `exec 9>&-`, `wait $!`, `exec 9>&-` before
  the attr mount, no `9>&9` on the exec lines); the wrapper passes `sh -n` and `bash -n`; a
  tcc host syntax check of the helper is clean (only the usual `setresgid`/`setresuid`
  warnings of that check).
- Source-verified only: the NDK compiles the helper in the next dispatched build. Device
  check: a foreground call still comes up `WORKSPACE_MODE=chroot` uid 10408; the terminal
  tab and a background command still work (keeper + child) and `id` in the terminal is
  10408; kill still ends a background command with 143 and the session dir is purged when
  it ends; reap after a force-stop still works; inside the jail `ls -la /.attr` is now an
  empty directory and `cat /.attr/current` says No such file or directory (the bind was
  detached after the transition) instead of EACCES; and inside the terminal
  `ls /proc/self/fd` shows no fd 9 (or `: <&9` fails).
**Vendor sync to rikkahub 3.5.0 (2026-12-29) — the 710 build failed at the upstream gate
(3.5.0 released).** Applied as a tree-level 3-way merge of upstream 3.4.1 → 3.5.0 onto
`rikkahub/` (no upstream history in this graph): base = upstream 3.4.1, theirs = upstream
3.5.0 (43 commits, 250 files, +13173/-2140), ours = main. 31 content conflicts + 4
delete/modify, resolved as below; `UPSTREAM_BASE_TAG` bumped to 3.5.0 in the workflow (the
deliberate-sync bump), README and the workflow header record the sync, the app build
gradle fallbacks move to 204 / "3.5.0".
- *Upstream features that landed:* multi-workspace for the assistant (`workspaceId` +
  `extraWorkspaceIds`, `Assistant.workspaceIds` extension, `BoundWorkspaces`, tools carry a
  required `workspace` label parameter), cloud sandbox workspaces (`:workspace` sandbox
  backend, E2B), MCP client migrated to mcp4k (new MCP UI, icons, MCP skills), ChatGPT
  login via registration/SIWC (`ChatGPTRegistration`, `chatGPTAccountsFor`,
  `completeChatGPTLogin`), auto-approval by a fast model (`ToolApprovalReviewer`), long
  attachments read by tool (`DocumentReader`), memory export/import, AnySearch, provider
  categories, message quoting/branching, JSON request bodies (`toJsonRequestBody`),
  `sseFailure`/`toHttpException` error helpers, Room schema 36.
- *Conflicts resolved:*
  - `libs.versions.toml`: apache-sshd 2.21.0 + our litert pins; commons-codec kept, old
    mcp-kotlin-sdk dropped for mcp4k.
  - `ai/…/ErrorParser.kt`: upstream's new file (statusCode/retryAfter/limitSource,
    `toHttpException`, `sseFailure`) with our `IllegalStateException` parent and the
    statusCode-threading `parseErrorDetail(statusCode)`; `HttpException` keeps the
    combined doc.
  - `ClaudeProvider` / `ChatCompletionsAPI` / `ResponseAPI`: upstream's
    `toJsonRequestBody()` / `toHttpException` / `sseFailure` paths with our
    `keyRoulette.next(…, fallbackApiKey)` arg and `CompatCapture.dump` calls kept.
  - `ProviderQuota.kt`: Grok/ChatGPT branches from upstream plus our LiteRtLocal.
  - `Assistant.kt`: `autoApprove` (ours) + `workspaceId`/`extraWorkspaceIds` (upstream).
    Our `Assistant.workspaceIds: Set<Uuid>` field is gone — it collided with upstream's
    `Assistant.workspaceIds` extension (a member would shadow it); the main assistant's
    multi-workspace grant is now upstream's model. `AssistantWorkspacePage` and its route
    and the two strings are removed (upstream's assistant workspace sheet replaces it);
    `SubAgentProfile.workspaceIds` stays for sub-agents.
  - `WorkspaceEntity`/`WorkspaceDAO`/`AppDatabase`: our retrieval (3) and chroot (2)
    columns and queries + upstream's sandbox_config/sandbox_id; DB `version = 41` with
    `AutoMigration(40 → 41)` (adds the two nullable sandbox columns; upstream's
    `AutoMigration(35 → 36)` is NOT taken — our 35→36 is the manual migration);
    36.json comes from upstream.
  - `WorkspaceTools.kt`: upstream's multi-workspace tool set; our RAG pre-step wrapper
    rewritten for it — target resolved per call from the tool's own `WorkspaceTargets`
    (writable set for write/edit), retrieval gated on the targeted workspace's switch,
    `WorkspaceRetrieval.retrieve`/`observeToolCall`/`invalidateFile` with the target's id,
    layout and retrievalDir.
  - `ChatToolFactory.kt`: `readyWorkspacesOf(assistant, workspaceCwd)` +
    `createWorkspaceTools(workspaces, …, latestUserMessage = { latestUserText(conversationId) })`;
    our autoApprove gate kept ahead of upstream's truncation (local workspace → location
    label); `createWorkspaceToolsIfReady` dropped, `latestUserText` kept.
  - `SubAgentTools.kt`: `buildWorkspaceTools(profile.workspaceIds, …)` builds the
    `BoundWorkspace` list (READY workspaces with a layout) and calls upstream's
    `createWorkspaceTools(workspaces, …)` once — the per-workspace `wsp_*` renaming is
    gone (upstream's `workspace` parameter + labels do that job).
  - `ChatService.kt`: `var turn = createContext(settings, conversation, target.history)` +
    our `keyFailovers`; the AgentEvent when gets upstream's `ReviewingApprovals` arm once
    beside Retrying/Finished (the merge had duplicated them).
  - `ProviderAccountManager.kt` / `ProviderConfigure.kt`: upstream's registration-based
    ChatGPT login with our per-entry account repository — `loginChatGPT(providerId,
    registration, context)` passes providerId into `completeChatGPTLogin(…, providerId?)`
    (null = no repository save, so the upstream tests calling `completeChatGPTLogin`
    directly don't touch the keystore); a granted login is saved with `saveLogin(token)`;
    `logout` deletes the entry's repository accounts before upstream's clear+revoke;
    ProviderConfigure keeps our multi-account list UI (CodexAccountRegistry rows + usage
    windows + `accountLoginItem`), `plan = null` for the ChatGPT header (credential.plan
    is gone), `ChatGPTAuth.planDisplayName` restored (upstream dropped it; our rows use
    it). `ProviderAccountManagerTest.kt` = upstream's tests with the 4-arg manager, the
    `accounts` registry, and our two Grok refresh tests (ChatGPT refresh goes through the
    repository now).
  - `WorkspaceRepository.backendOf`: upstream's when{} (ssh/sandbox/local) with our
    `useChroot`/`fallbackToProot` args on `manager.backend`.
  - smaller: AppModule imports (ours + DocumentReader), SettingsNormalization import,
    FilesManager delete (`runCatching{…}.let{}` + `documentReader.forget`), ContextUtil
    (common Log + MimeTypeMap), SearchService (SearchMobOptions + AnySearchOptions),
    SettingProviderPage (LiteRtLocal hidden + category filter), SettingMcpDetailPage
    imports, WorkspaceDetailPage (`openFile`), WorkspaceDetailVM init (ours +
    upstream's startsOnAccess), WorkspaceFileEditorPage (`toWorkspaceError`, dead strings
    removed), README.md kept as ours.
  - keep-deleted: AGENTS.md, README_ZH_CN.md, README_ZH_TW.md, docs/sponsors/api-mart.png.
- Source-verified only: the next dispatched build is the compile check.
**Sync fix chain and 716 green (2026-12-30).** 711 failed compiling (`ChrootShellRunner.kt:1264
Unresolved reference 'BASHPID'` — a raw `$BASHPID`/`$$` inside the item 4 wrapper comment's
Kotlin raw string; 710 never compiled, so it surfaced then); 712 at
`ChatCompletionsAPI.kt:203 stringSafe` (import missing for the CompatCapture line kept from
our side); 713 at the leftover `>>>>>>> T` in `ProviderAccountManager.kt:186`,
`SubAgentTools.kt:406` (new `AgentEvent.ReviewingApprovals` arm), `ChatService.kt:782`
(`workspaceIds` now the synced extension — import), `WorkspaceSelectSheet.kt:174` (the row's
`headlineContent` lost in the conflict) and a duplicate `import … R` in
`WorkspaceFileEditorPage.kt`; 714 assembled and failed 3 of 665 unit tests (`getCredential`
for ChatGPT now falls through to the settings credential when the per-entry repository has
no accounts, `deleteAll` no-ops on an empty repository — its write needs the keystore — and
`LITERT_LOCAL_PROVIDER_ID` joined the category map); 715 at `deleteAll`'s early return in an
expression body (block body now). **716 (run 52651385706, commit `77a8212`) is green:**
assemble 8m 40s, tests 1m 58s (all pass), release `aistack/716` published (APK + source),
dispatch tag deleted, and the workflow exported Room schema **41.json and pushed it to
main** (main is now the schemas commit ahead of the built one — established practice).
The warnings list came to ~35 lines, all vendored upstream with the sync: the
`kotlinx-datetime` `currentSystemDefault()`/`toInstant` deprecations across ai/app, the
sandbox files' unused `runCatching` returns (E2bEnvd/SandboxShell), DocumentReader,
WorkspaceDetailPage and WorkspaceSelectSheet leftovers. Open work, none blocking: install
716 on the phone (it carries Room 40→41, the item 4 keeper + `/.attr` detach that never
reached a device, and upstream's multi-workspace/sandbox UI), then the item 4 device probe:
session lock outside the jail (the jail shell must have no fd 9 — in the terminal
`: <&9` fails), `ls -la /.attr` empty with `cat /.attr/current` No-such-file instead of
EACCES, foreground/background/kill/terminal/reap all still working.

**720 installed; chroot EACCES solved as uid drift; 722 is the fix (2026-12-30).** 720
carried the `liveWorkspaceAssistant` fallback of 3c66b4c and the workspace tools render in
new chats. The workspace wipe had also deleted the device-side AIStack KernelSU template —
phone-side artifacts now live in `CHROOT-SETUP.md` (template JSON, apply steps, probe
checklist), never on the phone alone. With the template re-applied and the mount namespace
Global, chroot STILL failed every exec call at the harness's `cd /workspace` with
`Permission denied` (app-side file reads unaffected; the workspace/terminal page hung on
its unbounded startup-marker wait — bounded waits that surface the error are the NEXT
app change, one per build). Cause, measured: `/proc/self/status` in the app reports
**Uid 10409** — the wipe reinstalled the app and Android issued a new uid, while the
wrapper template dropped the jail to a frozen 10408; the `/workspace` bind target is the
app-owned filesDir (0700), and every device run in this file happened while the app was
10408, which is when the number got pinned. Fix (next build): `readAppUid()` reads
`/proc/self/status` at bootstrap and substitutes it as `§UID` into the wrapper and
bootstrap templates (the five drop-target execs, the seed passwd/group lines, the `/root`
chown, the self-check chown probe); the seed marker bumps `.seeded.v7`→`.seeded.v8` so the
next call re-seeds automatically; the tests keep the substituted-form assertions with a
fixture uid (30999) and add the tripwire that no bare 10408 survives either script.
ChrootTermination/ChrootOrphans needed no code change (their drops run inside the
wrapper). Process rule learned twice over on this line: device re-runs gate every chroot
change (the checklist in `CHROOT-SETUP.md`), and phone-side artifacts go in the repo.

**Vendor sync to rikkahub 3.5.1 (2026-12-30) — the 722 dispatch failed at the upstream
gate (3.5.1 released the same morning).** New operator rule, recorded because it paid:
read the upstream diff FIRST — name-status plus the full diff — before merging anything.
3.5.0→3.5.1 was 12 files, +203/−28: one root cause plus fallout. New
`workspace/FileDeletion.kt` with `File.deleteRecursivelyNoFollow()` (walkFileTree, never
follows links — Kotlin's `deleteRecursively` followed a rootfs symlink pointing at
/sdcard and deleted real phone storage, #2513), swapped in at every call site
(RikkaHubApp temp dirs, FilesManager, BuiltinSkills, SkillManager, DocumentsProvider,
RootfsInstaller, WorkspaceFileSystem, `WorkspaceManager.deleteWorkspace` and
`cleanupAllTempDirs` with a link-guard on the temp dirs and `/var`), plus
`WorkspaceDetailVM.init` now always calling `loadWorkspace()` (the terminal page reuses
the VM and never onResumes — upstream's "terminal stuck loading" fix). Merge: tree-level
3-way on `rikkahub/` (base 3.5.0, theirs 3.5.1, ours main): 5 files identical to base
took theirs as-is (BuiltinSkills, WorkspaceDocumentsProvider, WorkspaceFileSystem,
FileDeletion, SymlinkDeletionTest); FilesManager/SkillManager/RootfsInstaller merged
clean; 4 conflicts resolved — build.gradle fallbacks 205/"3.5.1" in the fork's
property form, RikkaHubApp import (both: NoFollow + our reapOrphanedChrootProcesses),
WorkspaceDetailVM init (our litert line + upstream's `loadWorkspace()`),
`WorkspaceManager.deleteWorkspace` (our forgetWorkspace/rootfsChanged kept around
NoFollow). `UPSTREAM_BASE_TAG` 3.5.1, workflow header and README record the sync.
Source-verified only — the next dispatched build compiles the sync (and carries the
still-unverified uid fix already on main).

**723 installed; the chroot checklist PASSES on device (2026-12-30).** `aistack/723`
(sync + the uid fix in one tree) published and installed; the operator confirmed the
stuck-loading workspace page is gone with upstream's VM fix (our planned bounded-wait
commit is cancelled unless a spin returns). First chroot device run since the uid fix,
via the agent's own workspace tools: fg `mode=chroot uid=10409` — the app's CURRENT uid,
so `readAppUid`/`§UID` prove end to end; the seed re-ran itself (marker v8); `ls /` +
`rg` work; `/root` and `/workspace` writes land and a file written app-side reads
byte-identical through the jail (one real bind, owner 10409); `/.attr` is an empty dir
with `cat /.attr/current` No-such-file — the item 4 keeper + detach work on device for
the first time; `git log`/`status` healthy in the jail (repo + the .claude/web-ui
symlink seam) and `ssh -T git@github.com` authenticates FROM INSIDE THE JAIL (network
passes seccomp, deploy key + DNS good); background sleeper killed from the app → exit
143, process gone, log written (the bg session's pid file lingered in
`/tmp/rikkahub/chroot/` — harmless, swept later, watch once). Not yet probed: the
terminal tab and the force-stop reap (operator-side). CHROOT-SETUP.md's checklist now
carries the results.

**Workspace files in the backup archive — BUILT (agreed 2026-12-30, shipped in builds 738 + 739).** The
'no workspace backup' problem from the 2026-12-30 handoff, made concrete by reading the
backup code. `BackupManager.createBackup` (local export, WebDAV, S3 and the
AutoBackupWorker all share it) zips `settings.json` + optional DB snapshot + optional
attachments (`files/<upload|skills|fonts|media_creation>/…`); `stageRestore` +
`PendingRestore` publish restores journaled, per-file atomic, before Koin starts.
What's missing is each workspace's file area: `files/workspaces/<root>/files/**` (base
`filesDir/workspaces`, RepositoryModule). Never the rest of `<root>/`: `linux/` (PRoot
rootfs — re-installable by design) and `tmp/` stay out.
- *Item*: a third `BackupItem.WORKSPACES` (both enums) → checkbox beside Database /
  Files in every item list (manual export + auto backup, which already reads
  `webDavConfig.items`). Default ON — this is the thing the request asks for.
- *Archive*: entries `files/workspaces/<root>/files/<rel>`; regular files only;
  symlinks skipped (zip cannot store a link, and following one reads through wherever
  it points — the #2513 class; agents can plant links); empty dirs lost (v1).
- *Restore*: `stageRestore(includeWorkspaces)` gains a predicate that accepts exactly
  `files/workspaces/<root>/files/<non-empty rel>` (root matches the workspace regex,
  no `..`, `resolveInside` as today). Nothing downstream changes — PendingRestore's
  journal, originals-rollback and files/ mapping are already generic. Old backups
  restore as before; new workspace entries are skipped-not-failed by pre-item builds.
- *Weight*: measured on the phone's own workspace (the ai-stack clone): 117.8 MB, 2047
  files, `.git` 50.4 MB of it. Default-on makes every backup ~100 MB+ per active
  workspace. Decision: include `.git` too (local branches/unpushed commits are then
  safe; default) or skip it (repos with remotes re-clone — smaller). `keepCount` (5)
  multiplies it either way.
- *After restore*: the workspace DB row comes with the DATABASE item, the files come
  back; the PRoot rootfs is not backed up — reinstall it from the workspace page.

**Chroot removed — operator decision, 2026-12-31.** After it was finally verified end to
end (build 723: uid fix, full checklist, terminal, force-stop reap), the operator removed
chroot: the benefit never outweighed the rooted wrapper, the hand-applied KernelSU
profile, the device-side seed and the uid coupling — and PRoot carries every workspace
feature on its own. Gone in this build: ChrootShellRunner, ChrootTermination,
ChrootOrphans, ChrootHealth (+ChrootHealthStore/ChrootHealthRegistry), ChrootTerminalTransport,
RootfsFingerprint, WorkspaceL2sRepair, chroot_drop.c and its CMake target; the
useChroot/fallbackToProot plumbing through WorkspaceManager / LocalWorkspaceBackend /
ProotShellRunner (WORKSPACE_CHROOT_FALLBACK gone; WORKSPACE_MODE stays proot-only); the
workspace chroot switches + health row + strings; the repository/DAO setters; the
view-model calls; the startup orphan reap; and CHROOT-SETUP.md (in git history). The app
now needs no root for anything. DB 41→42: AutoMigration drops chroot_enabled /
chroot_fallback_enabled from workspaces. /data/local/linux and the KernelSU profile on
existing devices are leftover root-owned files outside the app's reach — harmless; delete
by hand if wanted (su -c 'rm -rf /data/local/linux', drop the AIStack profile). The
sections above stay as history.
