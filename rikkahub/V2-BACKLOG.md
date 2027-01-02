# Sub-agent line — v2 backlog

Small record of agreed-but-not-built work, newest thinking at the bottom.

> STATUS 2026-12-14: the repo became a fork. Upstream rikkahub 3.4.0 (commit
> 077924ae) was vendored into rikkahub/ as a subtree (3130e737) and the old
> apply-compat.sh edits landed as committed source (542c08e6); apply-compat.sh,
> patches/, and the patch-hash release scheme are retired. Builds are direct,
> releases keyed on the commit (aistack/<short sha>). The items below keep their
> original wording; where they say "patch fragment", read "source file under
> rikkahub/app".

> STATUS 2026-12-17: the workspace is PRoot, and PRoot is a full Linux userland — anything
> a Linux userland can do is NOT built into the app. The agent installs what it needs with
> apk and runs it through `workspace_shell`. That retired the app-side sync tools, the
> auto-sync, the Termux third backend, the repo-as-durable-memory and the app-side file
> index. `WORKSPACE-DESIGN.md` holds what stands and what was dropped.

> STATUS 2026-12-27: the operator dropped the "vendored upstream code does not diverge"
> rule — RikkaHub was already someone else's code when it was vendored, so the whole tree
> is ours to change. Operator: "Remove the rule that is vendored code. And we touch
> everything." Nothing is left alone for being vendored; what the rule held back in item 5
> (the three material3 `!!` in ColorSpec2025.kt) and `cleanupToolOutputs` in
> `WORKSPACE-DESIGN.md` is ordinary open work. The vendor sync and its drift gate are
> unchanged — they are about version pinning, not about what may be edited.

## 1. Sub-agent configuration UI (operator request, 2026-12-12) — CLOSED

v1 has no settings surface: the dispatch tool is unconditional, the sub's system prompt
is code, and the worker model must be named on every dispatch. What the UI version
should cover, modeled on patterns rikkahub already has (assistant detail pages, model
pickers, the Local Tools toggles):

- **Worker model profiles** — named entries: model + system prompt + toolset preset +
  default return shape. Decision 2 (no default worker) stays: profiles make naming cheap
  without adding a fallback. Per-assistant "preferred profile" is fine; a silent global
  default is not.
- **Visible, editable sub system prompt** — today it lives only in
  `rikkahub/patches/subagent-tools.kt` (`childSystemPrompt(shape)`), alongside the
  dispatch tool's own description. The operator should be able to read and adjust both
  without rebuilding.
- **Toolset presets** — reuse the per-group / per-tool toggle UI so approving a dispatch
  isn't the first time the operator sees what the sub would get.
  *(Scope decided 2026-12-13: the preset UI stays coarse — MCP servers and web search
  are per-definition grants; fine-grained per-tool control belongs in the dispatch
  `tools` narrowing and each MCP server's own config. A per-tool picker would go stale
  — server tool lists are dynamic — and would fight the per-dispatch argument.)*
- **Kill switch** — enable/disable the dispatch tool per assistant. Flagged as a gap
  during the first Invalid-request debugging: there was no way to A/B the tool from
  settings, only by rebuilding. *(SHIPPED 2026-12-12: subAgentEnabled + the Sub Agent
  card on the Basic page, along with worker picker, thinking level, step budget, return
  shape, prompt override, and the auto-approve toggle.)*
- Current interim answer for all of the above: the patch fragment *is* the config —
  edit `patches/subagent-tools.kt`, rebuild, reinstall.

*(CLOSED 2026-12-13: shipped as the global Sub Assistants library + the per-assistant
Sub Assistants page — define globally (worker, thinking, steps, return shape, prompt,
MCP pool, auto-approve, avatar, web search, workspaces), toggle per assistant. The
toolset-preset remainder was resolved by the scope decision above: the coarse grants ARE
the preset UI, and workspaces joined them via apply-compat.sh edit 11. Nothing left to
build.)*

## 2. Sub-agent-only MCP servers (operator request, 2026-12-12) — CLOSED

**Want:** MCP servers whose tools the MAIN model never sees — only dispatched subs can
be granted them — selected per assistant. The operator's use case: repo-touching MCP
tools available to the crew, invisible to the front office.

**Design (worked out, ready to implement):**

- Field: `subAgentMcpServers: Set<Uuid> = emptySet()` on Assistant.
- Semantics: a server in `mcpServers` stays main-facing (main + subs can use it). A
  server in `subAgentMcpServers` but NOT in `mcpServers` is **sub-only**: excluded from
  the parent's declared tools, grantable only through a dispatch.
- `ChatToolFactory.createTools`: split the MCP block — parent list keeps
  `assistant.mcpServers` tools as-is; `subOnlyMcpTools =
  mcpManager.getAllAvailableTools(assistant.copy(mcpServers = subAgentMcpServers -
  mcpServers))` builds the sub-only pool (name-validate like mainline does). The
  dispatch factory gains a `subOnlyPool` parameter; the child's grant pool is
  `grantedPool + subOnlyPool`.
- **Discoverability:** the main model can't see sub-only tool names (they're not
  declared to it), so the dispatch tool's `description` — rebuilt per request —
  appends the grantable sub-only tool names. The model grants them by name in `tools`.
- **UI:** `McpPicker` is hardwired to `assistant.mcpServers` (reads and toggles that
  exact field), so it needs a variant taking the selected set + toggle callbacks, or an
  inline picker composable in the fragment. Server list source: `AssistantBasicContent`
  has no `McpServerConfig` list — plumb it through `AssistantDetailVM` (add a flow) or
  read from the settings store.
- **Known v1 acceptance:** sub-only MCP tools bypass the parent's 32KB output-truncation
  wrapper (the wrapper wraps the parent list; the sub-only pool is passed unwrapped).
  Flooding stays contained to the child context; the return shape caps what reaches the
  parent. Wrapping the sub-only pool the same way is a follow-up line, not a blocker.
- **Status quo note:** without this, subs already inherit the assistant's MCP selection
  exactly (grant pool = parent list), and the MCP server's own token scoping remains the
  repo-access boundary. The gap this closes is specifically "subs have MCP, main model
  does not".

*(SHIPPED 2026-12-13: subAgentMcpServers on Assistant, the sub-only pool in
ChatToolFactory's MCP block (apply-compat.sh edit 2), the per-definition pool rebuild
in the dispatch tool, and the grantable-names publication in the dispatch description.
FOLLOW-UP CLOSED 2026-12-13: the dispatch fragment mirrors upstream's output truncation
for the whole child pool — results over 32KB of text park under /tool_outputs with a
4KB preview inline, armed only when the child has a shell tool to read the spill files,
search_web exempt like upstream.)*

## 3. RAG collections (operator request, 2026-12-13)

**Want:** retrieval-augmented generation that is NOT a local-file indexer. The corpus
is named **collections**, grantable at both levels of the agent hierarchy and fed from
online sources through sub-agent retrieval.

**Design (agreed, not built):**

- **Collection store**: chunks + embeddings in Room (new entity + migration; vectors as
  blobs). A few thousand chunks cosine-scanned in Kotlin is fine — no vector DB.
- **Main-model access**: a `search_docs(collection, query, k)` tool built in
  `ChatToolFactory` when the assistant has the collection toggled — the same gate shape
  as the MCP server picks.
- **Sub-agent access**: `ragCollections: Set<String>` on SubAgentProfile, injected into
  the child pool per dispatch — the `enableWebSearch` pattern again. The definition
  carries it, never inherited.
- **Online ingestion through dispatch**: a sub-agent gets `scrape_web` +
  `rag_upsert(collection, title, content)` tool. The agentic part (navigate the site,
  judge what is worth keeping, summarize or quote) is the model's job at dispatch time;
  the mechanical part (chunk, embed, dedupe by content hash, store) is the tool's job.
  The operator or the dispatching model briefs a scribe: "index the docs at <URL> into
  <collection>".
- **Division of labor:** main models query granted collections directly for small
  lookups; heavy build-the-corpus jobs go through dispatch — the pure-mode split.
- **Slices:** (1) store + `search_docs` keyword-scoring only + a minimal manual/URL
  ingest — no embedding dependency, and the tool signature does not change when vectors
  arrive; (2) `ragCollections` on definitions + child-pool injection; (3) `rag_upsert` +
  agentic ingestion.
- **Real dependency:** embeddings need an `/v1/embeddings` client — the ai module's
  providers are chat-shaped. Verify before promising vector recall; the keyword-only
  slice ships without it.
- **Do not duplicate upstream memory:** memory stays per-assistant auto-consolidated
  notes; collections are the explicit, grantable, any-source corpus beside it.
- **Costs:** embedding spend scales with ingestion (dedupe by content hash +
  per-collection caps keep it sane); scraped-page quality is the classic web-RAG weak
  point — the dispatching sub-agent judging what to keep is the mitigation.

*(Slice 1 kickoff 2026-12-13 — decisions made before building:)*

- *(Storage: FILE-BACKED, not Room, for the keyword slice — one JSON file per collection
  under `filesDir/rag/`, loaded in memory; a few hundred chunks score instantly and the
  `search_docs` signature does not change if the store later moves to Room for vectors.
  Room surgery (entity + version bump + migration + backup schema interactions) is not
  worth it for keyword-only recall. The `rag/` folder must join BackupManager's
  ATTACHMENT_FOLDERS (+ a FileFolders constant) so collections ride the backup.)*
- *(Embeddings check, verified 2026-12-13: the ai module has NO /v1/embeddings path —
  provider backends are chatgpt/claude/google/grok/openai chat only, and nothing
  embedding-named exists anywhere in the module (agent/core/provider/registry/ui/util
  all listed). Vector recall requires a new client; keyword-only slice 1 is the only
  option without one, exactly as planned.)*
- *(Ingest for slice 1: `rag_upsert(collection, title, content)` granted to the MAIN
  model alongside search_docs — manual ingest is the operator telling the model to
  index it, URL ingest is the model scraping then upserting. This pulls the slice-3 tool
  forward for the main model only; sub-agent grants remain slice 2.)*

*(STATUS 2026-12-14: slice 1 kickoff DEFERRED by the operator — RAG is not being built
right now. The recorded plan above stays the plan of record; file-backed, no decision
pending, just a go.)*

*(SUPERSEDED 2026-12-17 — the operator's standing rule: the workspace is PRoot, and
anything a Linux userland can do is not built into the app. So slice 1's file-backed
collection store and its keyword-scoring index are DROPPED — keyword search over a corpus
is `rg` (or `grep`) run in the workspace through the backend. What stays app-side is what
PRoot cannot do: the collection/grant model (named corpora, per-assistant grants, the
`search_docs` tool) and the shell-out that runs the search. Vector recall still needs an
embeddings client the ai module does not have, so slice 1 stays keyword-only either way.
The repo-as-durable-memory plan is dropped too — the app's own per-assistant memory
stays. The item stays DEFERRED; see `WORKSPACE-DESIGN.md`.)*
*(RESOLVED 2026-12-17 (shape): the corpus IS the workspace. The operator's decision is
retrieval over the workspace's content, switched per workspace, with the workspace grant
bringing the retrieval with it. The named-corpus machinery of the original design is
retired: no collection store, no collection list on the assistant, no separate grant, no
index. What stays app-side is one per-workspace switch and the retrieval itself: a
PRE-STEP that fires before every workspace tool call in a workspace whose switch is on
(operator's decision — the "wiki first, then act" shape), running `rg` (or `grep`)
through the workspace backend, so it works the same over PRoot and over SSH. The switch
defaults OFF: retrieval is opt-in per workspace, never forced. The search root is the
workspace's FILE AREA ONLY (`/workspace`), never the root, never
the rootfs home, never the mounted storage directories — so the deploy key and any gh
credentials, which live in the home, stay out of the model's reach. Keyword only,
because the ai module still has no embeddings client: the model searches,
judges relevance and cites what it reads. `.env`-style files and the approval roots stay
out of the results, so the search cannot become a way around the approval model. A
repository becomes searchable by being cloned into `/workspace` — "process my repo" is
a workspace action, not an app feature. The item stays DEFERRED in the build order;
only the shape was decided. Still open for whoever builds it: what the pre-step searches
for — the tool call's own arguments are the only query source at that moment.)*

## 4. Sub Assistants UI restructure (operator request, 2026-12-14) — CLOSED

The global library's inline editor (one scrolling column in SubAgentsPage.kt) becomes
a detail hub mirroring the assistant detail page: big header (136dp avatar with hero
animation, name, worker-model chip, prompt preview), then nav card groups —
**Model**: Basic (worker model, thinking, steps, return shape, auto-approve, web
search), Prompt — and **Access**: MCP servers, Workspaces. Four real routes
(Screen.SubAgentDetail/Basic/Prompt/Mcp/Workspace), pages under
ui/pages/subagents/, live per-change updates like the assistant pages (no draft +
save button). The list page becomes list-only. Operator-facing strings rename to
"Sub Assistants"; code identifiers (SubAgentProfile, Screen.SubAgents, the dispatch
description's "sub-agent") stay — the model-facing wording is unchanged.

*(SHIPPED 2026-12-14: the detail hub and its four tabs are live on device; the list
page's inline editor was removed afterwards — the card's overflow "Edit" item was its
last entry point — so the list is list-only and editing lives entirely in the hub.)*

## 5. App-wide backlog (operator request, 2026-12-14) — QUEUED

Agreed-but-not-built, ordered after item 4:

- **Performance optimization.** Untargeted so far — measure first (startup, chat
  scroll, dispatch overhead), then optimize what the numbers name.
- **Deprecation cleanup.** Sweep the app for deprecated API usage and clean it.
  *(IN FLIGHT 2026-12-15: done and compile-verified — Slider (10 sites, moved to
  SliderState), ListItem (8 sites, trailing content lambda), bottom sheets
  (rememberBottomSheetState), clipboard (LocalClipboard). Password fields are all
  migrated (8 of 8): the single-line ones to OutlinedSecureTextField, the two
  multi-line provider secrets to the state-based field with a masking
  OutputTransformation — compile-verified in the 290 build. The two BasicTextField
  sites (the compress-context counter, the message-overview search box) moved to the
  state-based overload — compile-verified in the 297 build. Also closed: the two
  redundant casts, the unnecessary safe call in SettingsExt, the unnecessary !! in
  ChatMessageReasoning, and Migration_11_12.kt's reified-intersection warning (an
  error from Kotlin 2.6 on).*
  *(CLOSED AND VERIFIED 2026-12-16: the 354 build (`aistack/d8490b8`) is green and its
  warnings section — every compiler warning of the build, which the workflow now
  publishes because the old 400-line log window hid whole modules — carries no noise-bucket
  warning at all. Closed: the unused runCatching/getOrThrow/fold results (~40 sites across
  20 files), WebDavClient's two !! on non-null receivers, FilesPicker's unnecessary safe
  call, the search module's ten unnecessary safe calls on a non-null ResponseBody, the
  unresolved navigation3 opt-in marker, ErrorParser's and JsonExpression's redundant else
  in an exhaustive when, the speech module's chains and safe calls, and the two opt-in
  requests the build log made (FlowPreview, Coil's ExperimentalCoilApi). The
  platform/upstream list is closed in source as well — currentWindowDpSize →
  LocalWindowInfo's container size, unsafeCheckOpNoThrow → checkOpNoThrow,
  ACTION_MEDIA_SCANNER_SCAN_FILE → MediaScannerConnection.scanFile, WifiInfo's
  connectionInfo/ipAddress → the Wi-Fi network's LinkProperties, ktor's dispose →
  release, JSch's setPassword → the UserInfo path, the locale field → getLocales(), the
  tooltip's position provider → the TooltipAnchorPosition overload. Two remain by the
  operator's rule (rikkahub's own code goes, upstream's does not): material3's three !!
  in vendored material-color-utilities, and the ai module's own
  UIMessagePart.ToolCall / ToolResult / Search → UIMessagePart.Tool — that one is a shape
  change in the message-part model, so it wants its own pass.
  `DEPRECATION-NOTES.md` holds the per-site work order with file:line references, the
  recipe each category needed, the pinned-version facts (material3 1.5.0's state-based
  OutlinedTextField takes outputTransformation; the secure field is single-line by
  construction), the two file-level facts (the OAuth callback page's escaping, the
  state-based BasicTextField), the unused-result rule (end the chain in `let { }` when
  the discarded value is meaningful) and the log-truncation lesson (a site missing from
  the log is not a closed site).)*
  *(UPDATED 2026-12-17: the 361 build `aistack/06e3144` is the check for the
  platform/upstream list. Its warnings section carries NO platform-deprecation warning —
  only the vendored material3 `!!` and the ai module's tool-part warnings — so those
  replacements are compile-clean. The build itself FAILED to compile, on the chat page's
  wide-screen check: `LocalWindowInfo.current.containerSize` is in PIXELS while the old
  `currentWindowDpSize()` was in dp, so the replacement compared an `Int` against
  `1100.dp` and the compiler reported `NONE_APPLICABLE` on `compareTo` at
  ChatPage.kt:160. Fixed in `8cf92b3` (px→dp through `LocalDensity`), pending the next
  build.)*
  *(UPDATED 2026-12-17, later: the 369 build `aistack/9aa0d92` (run 49959449347) is GREEN
  and published — versionCode 369. Its warnings section carries the material-color-utilities
  `!!` ×3, the ai module's tool-part warnings ×6, and one platform site the failed 361
  build had hidden: the mDNS registrar's `ConnectivityManager.allNetworks` (the `:app`
  module failed to compile there, and a module that fails never emits its warnings — the
  361 log's nine `w:` lines are all from the `ai` module and none from
  `rikkahub/app/src`). The operator's decision on that site (2026-12-17): leave it and
  suppress it, with the reason recorded in the source. The platform deprecated
  `getAllNetworks()` in API 31 for apps that poll it; this call happens once, at mDNS
  registration, and the address is bound into `JmDNS.create(address, serviceName)` at
  that moment anyway. The platform's `registerNetworkCallback` replacement would make
  the lookup asynchronous and change the registration path, and the module's minSdk is
  26, where the API is not deprecated and not removed. Its own build is the check.)*
  *(UPDATED 2026-12-17, later still: the 383 build `aistack/0e0f1ca` (run 49985969077) is
  GREEN and published — versionCode 383, and it is the first build of the merged error
  contract and of the mDNS suppression. The mDNS site is GONE from the warnings list (the
  suppression works), and the list is now: the material-color-utilities `!!` ×3, the ai
  module's tool-part warnings ×6, and four unnecessary safe calls that the error contract
  itself introduced — `response?.code` where the compiler proves `response` is non-null
  inside `if (!bodyRaw.isNullOrBlank())`, because `bodyRaw` came from
  `response?.body?.stringSafe()`. Fixed in source; their own build is the check.)*
  *(UPDATED 2026-12-17, the tool-part pass: reading the source changed the plan. The shape
  change already happened — every provider and stream decoder writes `UIMessagePart.Tool`
  today, and the new part is serialized as `tool`. `ToolCall` / `ToolResult` / `Search`
  are the LEGACY wire format: they carry the serial names `tool_call` / `tool_result` /
  `search` that old conversations in the database are stored with (the migration tables in
  `MigrationUtils.kt` and `PreferenceStoreV2Migration.kt` map the old class names onto
  them), and the live migration path reads them — `migrateToolParts` /
  `migrateToolMessages` in the ai module convert them into `Tool` parts. So the classes
  STAY; what the pass removes is the last of the legacy references: the dead
  `ToolCall.merge` (nothing calls it — the new `Tool.merge` is the live one) and the
  three legacy branches in the migration-only sort `toSortedMessageParts`, suppressed the
  same way the other legacy readers in that file are. Six warnings, two edits, and the
  old conversations keep loading.)*
  *(CLOSED AND VERIFIED 2026-12-17: the 390 build `aistack/202afa0` (run 50001923070) is
  GREEN and published — versionCode 390. Its warnings section carries THREE lines, all of
  them the vendored material-color-utilities `!!` — upstream code the operator's rule
  leaves alone. Every warning the fork owns is closed: the noise bucket, the twelve
  platform deprecations, the mDNS `allNetworks` (suppressed, reason recorded in the
  source), the four unnecessary safe calls the error contract introduced, and the six ai
  tool-part deprecations. The deprecation cleanup is DONE — the remaining passes are about
  behaviour, not warnings.)*
  *(UPDATED 2026-12-27: the operator dropped the vendored-code rule; the three
  material-color-utilities `!!` the rule left alone are open work again — the sites are
  in `DEPRECATION-NOTES.md` "What is left".)*
  *(CORRECTED 2027-01-02: that 2026-12-27 sentence is stale in the tree as it stands —
  the three `!!` were dropped in `2cbc113` and verified by the 654 build, and item 5
  holds no open deprecation work: the tool-part pass closed at the 390 build, the `!!`
  at 654. What IS open is the 29-line warnings list the 3.5.0 sync produced —
  kotlinx-datetime 0.8.0 → 0.9.1 datetime deprecations, sandbox/DocumentReader
  unused-result chains, one restored-verbatim `ListItem` — recorded in the 2027-01-02
  state note in `DEPRECATION-NOTES.md` "What is left". That list is its own pass, not
  this item's remaining work.)*
  *(CLOSED 2027-01-02: that 29-line pass was built in `353f3d4` (published `aistack/754`)
  plus the cache-hidden `SseFailureTest.kt:91` straggler in `5785706`; the 755 build
  (`aistack/755`, run 53232276267) is GREEN with warnings `(none)` — the first empty
  section since 658. Item 5 again holds no open work.)*

## 6. Scheduled auto backup (operator request, 2026-12-15) — CLOSED

**Want:** backup is a reminder today — the app nags and the operator taps it. Want the
backup to run itself at an interval, so settings, conversations and attachments
survive without remembering to do it.

**Seam (verified 2026-12-15, read at commit 8c1da232):**

- `BackupVM.backup()` → `webDavSync.backup(settings.webDavConfig)` then
  `recordBackupTime()`; `BackupVM.backupToS3()` → `s3Sync.backupToS3(settings.s3Config)`
  then `recordBackupTime()`; `exportToFile()` → `webDavSync.prepareBackupFile(config)`
  (the payload builder) then `recordBackupTime()`.
- `recordBackupTime()` writes `settings.backupReminderConfig.lastBackupTime` — the
  reminder config already carries the timing, so the auto-backup settings belong in
  that same config rather than a new settings root.
- So the automatic job does NOT need a second backup implementation: it calls the same
  `WebDavSync.backup` / `S3Sync.backupToS3` with the same config, and writes the same
  `lastBackupTime`.

**Design:**

- **Trigger:** a WorkManager periodic worker (the app already depends on
  androidx.work) running that same call. Periodic work is approximate — the OS defers
  it and doze mode stretches it — so exact alarms (SCHEDULE_EXACT_ALARM on Android 12+)
  are not worth it for a backup.
- **Settings:** destination (the same WebDAV / S3 targets the backup page already
  offers) + interval (off / 6h / daily / weekly) + the same "include attachments"
  choice the manual action has, stored on `backupReminderConfig`. The backup page shows
  when the last auto backup ran, so a deferred job is visible rather than silent.
- **Defaults (operator decision 2026-12-15):** OFF by default — the operator turns it on
  in settings. Any network, silent retry with backoff, one file per destination
  overwritten, last-run timestamp on the backup page.
- **Decided 2026-12-18 (operator: close item 6 out):** a stale backup DOES run when the
  app opens (or when the auto-backup settings change) — the scheduler queues a one-time
  catch-up run (`auto_backup_catchup`, KEEP, CONNECTED) whenever the last success is
  older than the interval or there has never been one. A failure DOES notify: after 3
  consecutive failures on its own `auto_backup` channel, and the count resets and the
  notification clears on the next success; a skipped (unconfigured) destination is not a
  failure. The encryption/password question is closed by fact: this tree has no backup
  file encryption (the WebDAV password is basic-auth transport config, and the worker
  already passes the same config). Also fixed while here: the scheduler filtered out
  the startup placeholder settings (`init = true`), which it had been applying as
  "disabled" — cancelling the persisted periodic work and resetting its anchor on every
  app start. In source, unbuilt.

*(IN FLIGHT 2026-12-17: the automatic backup can also write LOCALLY (operator): the
destination list is WebDAV / S3 / Local, each destination using the same configuration the
manual path uses. Local is a folder the operator picks in the backup page (SAF tree URI,
persisted in `backupReminderConfig.autoBackup.localFolderUri`), and the payload is written
into it through `DocumentsContract` (`LocalBackupStore`) under its own timestamped name
`backup_<time>_<random>.zip` — every run leaves its own file, nothing is overwritten,
matching how RikkaHub's own backups accumulate. With no folder chosen the run is skipped.
The Import/Export tab's "restore the automatic backup" row lists that folder and restores
the newest file, with a confirmation. **Open:** how many local copies to keep — pruning
the oldest beyond N is a small follow-up.)*
*(DECIDED 2026-12-18, operator: how many backups to keep is a SETTING on the auto
backup config — `keepCount`, choices 3 / 5 / 10 / 20, default 5 — shown for every
destination and enforced after each successful automatic upload: local via
`LocalBackupStore.prune`, WebDAV / S3 via their own list + delete calls. The folder
picker lives on the local tab (`ImportExportTab`) beside the restore row, not on the
Reminder tab. BUILT 2026-12-18: the 429 build (`aistack/429`, run 50293518402) is green
with the first cut, and the 432 build (`aistack/432`, run 50299710732, commit aadd05f) is
green with this correction; its warnings section is the three vendored `!!` only. Device
behaviour since verified (operator).)*
*(BUILD ORDER 2026-12-17, operator: this is the next build target — then the ai module's
tool-part migration, then the failover's app layer and UI. The error contract, step 1 of
the failover, is merged into `main` (see item 7) and still unbuilt.)*
*(RED 2026-12-17: the first build of the auto backup (run 49998103779, commit `7f7b99c`)
FAILED to compile with four errors — two real, two cascades. `PeriodicWorkRequestBuilder`
wants a `Long` and `intervalHours` is an `Int`: Kotlin widens integer *literals* to Long,
not variables. And the worker's `S3Sync` import pointed at the `s3` subpackage, which
holds `S3Client` / `S3Config` / `AwsSignatureV4` — the class itself is in `data/sync`, the
same package as the worker, so the import was both wrong and unnecessary. The cascades:
`setConstraints` on a builder whose type could not be resolved, and the Koin
`worker { }` call missing the `s3Sync` argument. Fixed in source; the next build is the
check. The lesson worth keeping: I read the WorkManager API out of the pinned artifact
before writing the code, and the JVM descriptor said `J` — a long — and I still passed an
`Int` variable. Reading the API is not the same as using it: the types have to be carried
into the call, and the compiler checks what the code says, not what the artifact said.)*
*(IN FLIGHT 2026-12-17: implemented on `main` and COMPILED — the 390 build
(`aistack/202afa0`, run 50001923070) is green and carries it. Its runtime behaviour is
untested: there is no device here, so the worker's first run, the WorkManager schedule and
the backup page's last-run stamp are the operator's to exercise. What it is: a WorkManager
periodic worker (`data/sync/AutoBackupWorker.kt`) calling the same `WebDavSync.backup` /
`S3Sync.backupToS3` the manual button calls, with the same config, and writing the same
`lastBackupTime` — there is no second backup implementation. The settings live on
`backupReminderConfig.autoBackup`: enabled (default OFF), interval (6h / daily / weekly),
destination (WebDAV / S3), and the last automatic backup time; the backup page shows that
time next to the switch. The scheduler (`data/sync/AutoBackupScheduler.kt`) watches the
settings flow and enqueues or cancels one unique periodic work;
`ExistingPeriodicWorkPolicy.UPDATE` keeps the original schedule anchor, so re-aligning
on every process start cannot reset the timer and starve the backup. Network constraint
CONNECTED, exponential backoff from 30 minutes on an IOException, other failures end the
run. A destination that is not configured is skipped, not failed. The worker waits for
the settings to finish loading (`awaitLoaded()`) before reading them, because the flow's
first value can still be the placeholder one. The backup content is NOT chosen again
here — the automatic backup reuses the destination's own items setting, so it covers
exactly what the manual backup covers.
**One deviation from the sketch above:** "one file per destination overwritten" is not
what the code does — the manual backup writes a timestamped file (`backup_*.zip`) and the
listing keeps them, so the automatic backup accumulates files the same way. Pruning old
files unattended is not implemented: deleting the operator's backups without being asked
is worse than leaving them. That decision is open.)*

## 7. Multi-account / multi-key fallback per provider (operator request, 2026-12-15)

**Want:** one provider entry holds several credentials — several OAuth accounts for a
free-tier endpoint, several API keys for a key-based endpoint — and the request path
falls over to the next when one is rate-limited. Today the operator works around it
by registering the same provider twice ("ChatGPT(main)", "ChatGPT(sub)" in the
providers list) and pointing different assistants at each.

**What already exists (verified 2026-12-15, read at commit 1bd425cc):**

- `ProviderSetting` is already split in two: `ApiKey` (openai / google / claude —
  `apiKey: String`, `baseUrl`, `quotaQuery`) and `Account` (chatgpt / grok — a single
  `credential: OAuthCredential?`, and no baseUrl so a token can never be sent to a
  third-party address).
- `AccountCredentialProvider.getCredential(setting, rejectedAccessToken)` already
  exists: the app layer refreshes a token on demand, and a token the server rejected
  with 401 forces a refresh (the parameter's own doc says exactly that).
- `ProviderQuota.UsageLimits` already carries `limitReached: Boolean` plus per-window
  `resetsAt` — for account providers the app can already see "this account is over its
  limit, and this is when it lifts".
- `QuotaQuery`'s doc says a multi-key provider "picks one of the keys, rotating like
  the chat request does" — so key rotation may already exist in the request path.
  TO CONFIRM by reading the provider request code before building on it.

**The gap that matters — error classification (what the operator asked to see before
choosing the failover trigger):**

- The ai module's error type is `HttpException(message)` — a message string with NO
  status code. `parseErrorDetail()` only digs a human-readable string out of the JSON
  body (error / detail / message / description). Nothing in the error path knows "this
  was a 429"; a provider seeing a non-2xx response throws that string.
- So today the only machine-readable limit signal is the quota path
  (`UsageLimits.limitReached` + `resetsAt`), and the only machine-readable auth signal
  is the 401-driven refresh in `AccountCredentialProvider`.
- Proposal: give the ai module's error a status code so the pipeline can classify.

*(DECIDED 2026-12-15 — operator: failover triggers on **429**, on **401/403**, and on
the app's built-in **limitReached** quota signal. 5xx and network errors do NOT fail
over — they are not credential-specific, and failing over on them would multiply
traffic. 400 / other does not fail over either. Build order: auto backup (item 6)
first, this item second.)*
*(AMENDED 2026-12-20 — operator: 5xx fails over too, e.g. server overloaded 503; extra
requests and repeat billing are acceptable now. `classifyFailover` answers `NEXT_KEY` for
500–599 beside 429 / limitReached, so the same chain runs: rotate the key, then the
fallback model. `FAILOVER.md` holds the rule and the code.)*

**Design (sketch, decisions pending):**

- **Credential list on the provider entry:** each credential is labelled and carries a
  state (healthy / rate-limited until <time> / needs re-auth). API keys are the easy
  case — a list of strings on the provider. OAuth accounts are the heavy case: each
  account needs its own token and refresh cycle, and the oauth module stores one token
  per provider today, so multi-account means keying the token store by (provider,
  account) instead of provider.
- **Failover point:** the switch has to happen before the first token is emitted.
  Once a stream has produced content, swapping credentials mid-stream would duplicate
  or contradict what the operator already sees, so a late rate-limit is surfaced as an
  error instead. The failover therefore lives in the request pipeline (ai module), not
  in the UI.
- **Rotation policy:** sticky primary — use credential 1 until it fails — with a
  rate-limited credential quarantined for a window so the next request does not start
  with it again.
- **Model availability:** models stay attached to the provider entry. If two accounts
  of one free tier do not expose the same models, a fallback can fail on a model the
  second account cannot serve; per-account model exclusions are an open decision.
- **UI:** the provider detail page gets an Accounts/Keys section — add an OAuth account
  (run the OAuth flow again for a second account), add a key, label, reorder, delete,
  see the rate-limited state and when it lifts. The providers list shows how many
  credentials an entry has.
- **Open decisions:** the quarantine window; and whether a switch is surfaced to the
  operator (a note on the message) or silent.
- **Defaults proposed if the operator does not say:** both credential types in scope
  (operator decision), failover on 429 / 401 / 403 / limitReached, a dead credential
  quarantined for an hour, and the switch recorded on the message rather than
  announced.

*(EXTENSION AGREED 2026-12-17 — operator: the failover design goes into THIS item as
two layers, not as a new item — a CREDENTIAL layer inside one provider entry and a
MODEL layer at the assistant / sub-agent. The facts below were re-read from the source
at commit `1fd2be5`; nothing here is carried over from an earlier reading.)*

**The two layers**

- **Credential layer (inside one provider entry):** the entry owns N credentials — API
  keys or OAuth accounts — each with its own health state (healthy / quarantined until
  <time> / needs re-auth). The list lives on the provider setting, so the provider tab
  is where it is edited.
- **Model layer (at the assistant / sub-agent):** an ordered list of model ids the
  request falls back through. A model id already spans providers — `Settings.findModelById`
  searches every provider's model list and `Model.findProvider` finds the owning entry —
  so this layer is what expresses "same model, different provider", which the provider
  tab structurally cannot.

**What the source says (read 2026-12-17 at commit `1fd2be5`)**

- The API-key half of the credential layer ALREADY EXISTS, in a crude form:
  `ai/util/KeyRoulette.kt` splits a provider's `apiKey` string on whitespace/commas and
  picks one — `DefaultKeyRoulette` at random, `LruKeyRoulette` least-recently-used,
  persisted to `cacheDir/lru_key_roulette.json` and keyed by `providerId`. `OpenAIProvider`
  holds one and hands it to `ChatCompletionsAPI` / `ResponseAPI`; the same
  `keyRoulette.next(providerSetting.apiKey, providerSetting.id.toString())` call is in
  `listModels`, `getQuota`, `generateEmbedding`, `generateImage` and `editImage`. So one
  provider entry can already hold several keys — what is missing is the HEALTH STATE per
  key and the failover trigger, not the list itself.
- The account half does NOT: `ProviderSetting.Account` carries a single
  `credential: OAuthCredential?`, stored with the settings, so there is one token per
  provider entry today. Multi-account means either a list of credentials on the entry or
  keying the store by (provider, account).
- The 401-on-an-account refresh ALREADY EXISTS at the HTTP layer:
  `ai/provider/providers/AccountAuth.kt` installs an okhttp `Authenticator` that, on a
  401, calls `AccountCredentialProvider.getCredential(setting, rejectedAccessToken =
  rejected)` and replays the request ONCE (`response.priorResponse != null` means "already
  retried"). The failover loop must NOT re-implement the refresh; it treats a 401 that
  survived the authenticator as a DEAD account and moves on.
- The error contract is the blocker: `ai/util/ErrorParser.kt`'s `HttpException(message)`
  carries no status code, and `parseErrorDetail()` only digs a human-readable string out
  of the body. The providers are not even uniform — `OpenAIProvider` throws `HttpException`
  on some paths and plain `error("Failed to …: ${response.code} …")` (an
  IllegalStateException with the code in the MESSAGE) on others. The status exists at
  every call site (okhttp `response.code`) and is thrown away.
- The app layer already has a retry contract to build on: `ai/agent/Retry.kt`'s
  `RetryPolicy(maxRetries, initialDelay, retryOn)`, with `RetryPolicy.NETWORK` (3 tries,
  1s/2s/4s) retrying ONLY `IOException`. Network faults are already handled there; a 5xx
  is not an IOException, so it does not retry today.
- The loop that would own the failover is the app's: `ChatService.runTurn` →
  `ChatRequestFactory.createAgent` → `runAgent` (`ai/agent`). The ai module is stateless
  by design and the list lives with the assistant, so the loop belongs in the app layer,
  not in the provider.

**Routing rules (the operator's 2026-12-15 decision, with the account/refresh case split out)**

- 429 → quarantine the credential until the window lifts, then the next credential; when
  the entry has no credential left, the next list entry.
- 401 on an account → the HTTP authenticator refreshes and replays first; if it still
  comes back 401 the account is dead → next credential, then next list entry.
- 403 → advance the list WITHOUT burning a credential (the credential may be fine; the
  model or provider is not).
- limitReached (the app's own quota signal — `ProviderQuota.UsageLimits.limitReached`,
  with the per-window `UsageWindow.resetsAt`) → next credential, then next list entry.
- 5xx → the same as 429 (amended 2026-12-20, see the DECIDED note above); network / 400 →
  NO failover. Network already retries via `RetryPolicy.NETWORK`.

**What the two layers expose that the single-layer sketch did not**

1. **The cross-provider risk is the HISTORY.** The app-level tool schema is uniform and
   each provider adapts it, but the RESPONSE parts are provider-shaped — which is why
   `ToolCall` / `ToolResult` exist and are migrating to one `Tool` part. A failover after
   provider A's tool calls are already in the history hands provider B a history it may
   not read. So the model layer needs a rule about WHEN a cross-provider switch is safe
   (e.g. only before the first tool call), not just a list.
2. **The entries are not interchangeable.** `Model.abilities` (TOOL/REASONING),
   `Model.type` (CHAT/IMAGE/EMBEDDING) and `Model.contextLength` differ per entry, so
   the fallback list must be validated against the assistant's tools — a fallback that
   cannot run the assistant's tools is not a fallback.
3. **The message note now names a LAYER:** "key 2" (credential layer) versus "model X on
   provider Y" (model layer). The current note shape only fits the credential layer.

**Cost, in order**

1. **The ai module's error contract FIRST** — `HttpException` gains a status code, every
   provider's error site passes the code through (today some throw `HttpException`,
   others throw `error(...)` with the code in the message), and `parseErrorDetail()` keeps
   its human-readable detail. Without this the classifier has nothing to read. This is the
   next build target (operator, 2026-12-17) and it stays SEPARATE from the tool-part
   migration — one verifiable change each.
2. **Then the app layer owns the retry loop** — the credential and model lists are read
   there; the ai module stays stateless.
3. **Then the UI** — a list editor next to the model picker on the assistant and on the
   sub-agent profile; `chatModelId` gains an ordered `fallbackChatModelIds`,
   `SubAgentProfile.modelId` the same.

**Still open**

- the quarantine window (the 2026-12-15 sketch proposed an hour);
- whether the credential list REPLACES the existing multi-key string in `apiKey` (it
  already holds several keys) or coexists with it — the roulette's `splitKey` is the
  incumbent;
- where the per-key health state is persisted (the roulette's cache file is per provider
  today, 24h expiry);
- whether a cross-provider switch is allowed at all once a tool call is in the history, or
  only between turns.

*(IN FLIGHT 2026-12-17, step 2: the failover's app layer is DESIGNED, not built. The work
order is `FAILOVER.md` on `main`, with the facts re-read from the source at `240c335`: the
seam (`ChatService.runTurn`'s existing `while (true)` loop rebuilds the request per
iteration, and `runAgent` is also called by the crew's path and by the memory
consolidator, so the classifier has to be shared), what already exists and must not be
duplicated (the key list in `KeyRoulette`, the one-shot 401 refresh in the account
client's okhttp `Authenticator`, the network-only retry in `RetryPolicy`), the two
layers, the operator's routing rules, the three risks the design exposed, and a
four-step build order where each step is its own build.)*
*(DECIDED 2026-12-17, the shape — revised twice the same day, operator: stay inside the
app's existing code and change it as little as possible. The `apiKey` string IS the
credential list; the health state goes into the roulette's OWN cache file
(`cacheDir/lru_key_roulette.json`), whose entry grows from `lastUsedAt` to
`KeyEntry(lastUsedAt, quarantinedUntil?)` — the file is a cache, so a format change just
resets the rotation order and needs no migration. The pick skips live quarantines and,
when all keys are quarantined, takes the one that ends first so a request still goes out.
Which key failed is the roulette's last pick. Accounts stay single-credential and fail over
through the model layer only. The MODEL layer is a per-provider `fallbackEnabled` switch in
the provider tab, with the target derived: the next enabled entry serving the same model
API id (`Model.modelId`), in `settings.providers` order. No per-assistant list and no
per-assistant field — the two `fallbackModelId` fields added in `f596d77` are to be
removed when the switch lands. Both revisions came from the operator pushing for the
closest, smallest shape: first from a second health store to the roulette's own file, then
from a per-assistant fallback field to a provider-tab switch.)*
*(IN FLIGHT 2026-12-17: step 1 of the cost list above — the error contract — is MERGED into
`main` (merge commit `692a425`; the conversion was committed as `6a2a5da` on
`feature/error-contract`, cut from `main` at `dfd3d67`, and that branch is retired — the
work lives on `main` now). The conversion is DONE in source: `HttpException` carries
`statusCode` and stays an `IllegalStateException`, so the old `error(...)` catch sites
keep working; `parseErrorDetail()` takes the code; `fetchBody` throws it with the
response code, which already covers Grok and the quota-query path. Every provider site
that has an HTTP status now throws `HttpException` with it — OpenAIProvider's six
non-2xx paths, plus the chat-completions, responses, claude, google and vertex paths,
including the stream `onFailure` bodies, which pass the response code into
`parseErrorDetail`. The Google service-account token endpoint was converted too: it was
an `IllegalStateException` with the code in the message, and a 401/403 there is exactly
the credential case this exists for. What still carries no status: the four stream
decoders (their errors arrive as SSE events on a stream that was already accepted with
200, so there is no HTTP status to carry), `GoogleProvider.listModels` (returns an empty
list on a non-2xx — existing behaviour, deliberately not changed), and the two parse
failures of a 200 response. Nothing is compile-verified yet: the next dispatched build is
the check. `ERROR-CONTRACT.md` on `main` holds the full list and the rule that was
applied.)*
*(BUILT 2026-12-24, source-verified only: the 429 / 5xx quarantine and its pickable window —
`KeyEntry(lastUsedAt, quarantinedUntil)` in the roulette cache, `KeyRoulette.quarantine()`,
`next()` skipping live quarantines (all quarantined → earliest expiry), the classifier's
`quarantineMillis` with `quarantineWindowMillis` (default 1 h), both loops quarantining the
last-picked key, and Preferences → Network → Rate-limit quarantine with 15 min / 1 h / 6 h /
24 h (default 1 h, `Settings.keyQuarantineMinutes`). See `FAILOVER.md` top. Compiled in the
608 build (assemble green, run 51688813786); that run's new tests step failed on the AGP 9
unit-test task name, not on this code. Device check done 2026-12-25 (operator): the row and
the 429 failover verified on the phone.)*

## 8. In-app diagnostics — the app keeps no log we can read (operator, 2026-12-17)

**Want:** when something fails behind the scenes, see what happened without adb.

**Why it is here now:** the 402 spending-limit hunt needed a temporary marker appended to
the error text (`HTTP 402, no failover`) to learn which branch had fired. That is a
workaround, not a system.

**What exists:** `Log.*` calls go to logcat, and a normal Android app cannot read logcat
back — `READ_LOGS` is not a permission an ordinary app gets. `CrashHandler.install` logs
uncaught exceptions and records a crash flag for safe mode; nothing is persisted. The
failover path logs its decision, the HTTP status and the swap count; the roulette logs
which pool it picked and never the key; the auto backup worker and the workspace paths log
through the same `android.util.Log`. All of it is invisible after the fact.

**Shape (proposal, not decided):**

- a small log facade the existing `Log.*` call sites can keep using, ring-buffered in
  memory (last N lines) and optionally spilled to a bounded file;
- a viewer behind Settings → developer mode, with per-tag filter and copy/share;
- the log must never contain secrets: API keys and tokens stay out (request bodies carry
  them — mask before logging), and the roulette's "pool only, never the key" rule is the
  precedent;
- the crash handler can write the buffer's tail with the crash so a post-mortem exists.

**Open:** memory-only (lost on restart) versus a file (survives a crash); the size cap;
whether a failure surfaces the relevant tail on the next launch instead of staying behind
a setting.

*(BUILT 2026-12-18: the 436 build (`aistack/436`, run 50316626845, commit df31b0b) is
green and carries it; its warnings section is the three vendored `!!` only, so the
facade swap added no warnings. The facade is `me.rerere.common.android.Log`
(`common/.../DiagnosticLog.kt`) — same shape as `android.util.Log` (v/d/i/w/e) so every
call site kept its call, and the 97 Kotlin files in app/ai/search/speech that imported
`android.util.Log` now import the facade (the `ui` and `oauth` modules have no `:common`
dependency and keep logcat; same for `terminal`'s Java LocalPtyTransport); it still
forwards to logcat. Storage is a 600-entry in-memory ring mirroring
`filesDir/diagnostics/log.txt` (bounded at 512 KB, rewritten from the ring; not in
`ATTACHMENT_FOLDERS`, so backups do not carry it). `Log.init` runs first in
`RikkaHubApp.onCreate`, loads the previous session back and writes a session marker. Secrets
are redacted before anything is kept: Bearer tokens, `sk-…` keys, JWTs, and
`key|token|password|secret|authorization =|: value`. The viewer is `Screen.Diagnostics`
(`ui/pages/diagnostics/DiagnosticsPage.kt`): tag filter chips, copy / share / clear,
1 s refresh, selectable monospace text — behind a new Developer mode switch in
Settings > Preferences > General (the `Settings.developerMode` field already existed with
no UI), which reveals the Diagnostics row in Settings > About next to Request Logs. The
crash handler flushes the queued writes (max 1 s) after recording the uncaught exception,
so the tail is on disk before the process dies. Decisions: file-backed (not memory-only),
600 records / 512 KB cap, no auto-surface on next launch — the log stays in the viewer.
With the log in place the temporary UI markers are gone too (operator, 2026-12-18):
`ChatService.runTurn` no longer appends `(HTTP <code>, no failover)` or
`(HTTP <code>, retried N times)` to the error text — the provider's error is rethrown
as-is and the step/status/keyFailovers facts live in the `Log.w` line.)*

*(UPDATED 2026-12-25: the Diagnostics page is now two tabs — Logs (tag chips + log list)
and Profiler (the switch row + the report in its own `verticalScroll`), using the app's
`PagerTabs` + `HorizontalPager` pattern; the top bar actions follow the selected tab
(copy / share / clear for Logs, copy / reset for Profiler) and `diagnostics_page_logs` is
new in the nine catalogs. Operator request: the profiler block sat above the log list in
one column and a long report pushed the log view down. Compiled green in the 625 build
(`aistack/625`, run 51795220679, commit 99128b2; assemble 11m 35s, tests 45s, the same
nine upstream warnings). Device check done 2026-12-26 (operator): the card layout and the two tabs look good on build 643.)*

## 9. In-app updater (operator request, 2026-12-20) — CLOSED

The fork removed upstream's update checks (the app never phones home about versions); the
operator wants an AIStack updater back, "like the old updater from the author": detect a new
version on GitHub, notify, download the APK from GitHub, install it in place (no more manual
downloads). Verified facts to build on:

- Repo `thekidwhodoshit/ai-stack` is public; `GET https://api.github.com/repos/thekidwhodoshit/ai-stack/releases/latest`
  answers 200 without auth. Releases are tagged `aistack/<versionCode>` (`versionCode = 232 +
  commits`), the APK asset is `aistack-3.4.0-<versionCode>.apk`, plus `SHA256SUMS`,
  `mapping.txt`, the source tarball. Release body is empty (title + assets only).
- The app has `BuildConfig.VERSION_CODE` / `VERSION_NAME` (`app/build.gradle.kts`), so "newer"
  is simply the release tag number vs `VERSION_CODE`.
- The APK is signed with the same key and the same applicationId (`dev.aistack`), so an
  in-place update installs over the running app.
- Installing needs `<uses-permission android:name="android.permission.REQUEST_INSTALL_PACKAGES"/>`
  plus the system "install unknown apps" grant (PackageInstaller session or ACTION_VIEW intent);
  downloaded APK goes to app storage with a FileProvider URI.
- Scope to settle before building: check on launch vs settings → About row (or both), a
  notification like the old updater, whether to verify against `SHA256SUMS`, and where the
  download lives (cacheDir vs filesDir, cleanup after install).

*(IN SOURCE 2026-12-20, branch `in-app-updater` — operator: look at upstream rikkahub's own
updater and follow it. Upstream 3.4.0 (`app/.../utils/UpdateChecker.kt` +
`ui/components/ui/UpdateCard.kt`) polls `updates.rikka-ai.com` for `UpdateInfo(version,
publishedAt, changelog, downloads)`, shows the dismissal "new version found" card in
`ChatDrawer` and `ProfilePage` (gated by `IS_PLAY_STORE`, `settings.init` and
`displaySetting.updateCheckDisabledUntilEpochMillis`), and downloads the picked APK with
`DownloadManager` into public Downloads (completed notification visible) — no install call
of its own; the user taps the notification and the system installer updates over
`dev.aistack`. The fork restores that flow with two changes: the source is
`releases/latest` of this repo mapped into the same `UpdateInfo` (tag `aistack/<code>` →
`versionCode`, release title → `version`, the `.apk` asset → the download), and "newer" is
`info.versionCode > BuildConfig.VERSION_CODE` instead of the semver `Version` compare (our
`3.4.0-<code>` versionName would sort as a prerelease). `AppModule` provides `UpdateChecker`,
`ChatVM`/`ProfileVM` expose `updateState`, the drawer's empty update block and the profile
page's tiles render `UpdateCard`; one new string `update_download_failed` in the nine
catalogs. The AAB/Play flavor stays off. Fixed after 523 showed "Check update failed …
$.body": GitHub sends `"body": null` for the empty notes file, so `GitHubRelease.body` is
nullable and the Json builder sets `coerceInputValues = true`. Later 2026-12-20 (operator:
no Downloads clutter, no notifications to rely on): `downloadUpdate` no longer uses
`DownloadManager` — it streams the APK into `cacheDir/updates/` itself (partial + rename)
while `UpdateChecker.downloadState` drives an in-card `LinearProgressIndicator` /
`Downloading… N%`; when done the card shows an **Install update** row whose
`installUpdate()` hands the file to the system installer via the FileProvider
(`FileProvider.getUriForFile`, `ACTION_VIEW` + `application/vnd.android.package-archive`,
`REQUEST_INSTALL_PACKAGES` declared in the manifest; the system asks its own
"install unknown apps" question the first time). The cached APK is deleted by the next
successful check once `versionCode <= BuildConfig.VERSION_CODE` (and stale files go when a
new download starts), so the file is discarded after the update. Strings:
`update_card_downloading` reworded to `Downloading… %1$d%%`, `update_card_install` and
`update_card_download_failed` added, `update_download_failed` dropped; the same pass fixed
the mojibake the previous string insert (4e852a8) had written into the non-English
`workspace_detail_retrieval_local_*` translations (perl without `use utf8`).)*

*(2026-12-21, operator: "also can we also have update within the about page? (sth to click
on in about that check for updates)"): the About page's first card group gets a **Check for
updates** row (hidden in the Play flavor; `Icons.Refresh01`): tapping it calls
`UpdateChecker.refresh()`, which bumps a `refreshTrigger` StateFlow that `updateState` now
flatMapLatest's `checkUpdate()` from (so a check can be re-run instead of only the first
collect); the row's supporting text shows `Checking…` / `Up to date` / `New version found
X` / the error message, and when the check finds a newer version the same `UpdateCard`
renders under the card group (tap → the bottom sheet with the download row, progress and
Install update). Three strings in the nine catalogs: `about_page_check_updates`,
`about_page_checking_updates`, `about_page_up_to_date`.)*

*(CLOSED 2026-12-25 (operator): the About page update card was confirmed working on device — the 599 build showed the 600 update — and the updater has been merged into main as `454eea2`. The branch `in-app-updater` is retired.)*

## 10. UI polish pass (operator, 2026-12-25/26) — DONE, VERIFIED ON DEVICE

Operator: many fork-added screens did not fit the app's look. Fixed through builds 625-643; all
verified on device 2026-12-26 on build 643 ("everything is fine and looks pretty good").

- Diagnostics: Logs / Profiler tabs, log entries as Request-Logs-style cards, profiler as
  CardGroup blocks (switch, CPU / Memory, Spans, Slow calls, Counters); 11 new strings in the
  nine catalogs.
- Updater: new-version card and sheet in the 20dp CardGroup language; the download flow is one
  animated CardGroup (APK row -> Downloading... N% with bar -> emphasized Install update row ->
  error) and the card shows a progress bar while downloading. Android's own "Updating" screen
  after the installer handoff is system UI, untouched.
- Settings copy: app-lock and rate-limit quarantine rows localized and shortened, lock rows
  reordered (Developer mode last), long workspace explanations shortened (nine catalogs).
- Sub-assistants: six pages localized (44 strings), switchItem grant rows, ExtensionEmptyState
  empty states, library card mirrors AssistantItem, Basic page mirrors AssistantBasicPage with
  separated CardGroups (identity / model / sampling / fallback / capabilities); Temperature,
  Top P and Max Tokens added; tags over the shared assistantTags table (TagsInput, shared
  TagsFilterRow, card chips, cleanupUnusedTags counts sub-agents as tag users).
- Main assistant: Max steps (AgentRequest.maxSteps), Web search row, Auto-approve
  (ChatToolFactory clears needsApproval for the run).
- App lock / settings lock strings localized; ChatGPT account rows + per-account usage
  CardGroups; workspace file editor copy localized; terminal tab header compacted; dead
  one-shot command box removed from WorkspaceDetailVM.

## 11. Cross-assistant talk (operator request, 2026-12-27) — PLANNED, decisions taken, not built

Two features: (1) the main assistant and its sub-assistants talk to each other mid-run (and
sub ↔ sub), so a stuck sub asks instead of running its step budget out; a finished sub can
be resumed by a message; (2) cross-session: conversations reach each other with
`list_agents` / `send_message`. `AGENT-TALK.md` holds the design: §4 the operator's
decisions (2026-12-27 — async dispatch default, idle conversation opens a turn on a sub
message, no user ↔ sub talk yet, cross-session open by default across chats and
assistants, subs finish on their own, simple → complex, sub-assistants first) and §5 the
seven slices. The operator approved the plan 2026-12-27; building starts when the operator
says go, slice 1 first.
*(IN FLIGHT 2027-01-02, slice 1 — async dispatch + report as a notice: the dispatch tool's
child loop moved verbatim into runChild (SubAgentTools.kt) and runs detached in
SubAgentRunManager (service/, modelled on BackgroundShellManager: app-scope job, foreground
hold via ChatGenerationForegroundService, per-conversation registry, `-2` on name
collisions, in-memory records — the transcript file is the persisted record).
dispatch_subagent returns
`[sub-agent <name> started, task=<id>, worker=<model>] [transcript: …]`; the finish report
posts through ChatService.postNotice as key `subagent:<taskId>`, title
`sub-agent <name> finished (<reason>)` — the exact body the synchronous tool result used to
carry. Failure = a "failed" notice, never a crash; STOPPED on conversation deletion posts
nothing. The dispatcher still returns its started line synchronously, so the parent is free
immediately; wait_subagent arrives in slice 5. Source-verified only; the check is the next
dispatched build.)*

## 12. Agent reliability / retrieval upgrades (operator's 7-layer list, 2026-12-31) — QUEUED

Evaluated against the tree before queueing. Source: the operator's "RAG only fixes one
failure mode" list (7 layers of small-model reliability work), mapped to what AIStack has.

**Already in the tree — do not rebuild:**
- *Output compression (layer 4):* tool results over 32KB park under `/tool_outputs` with an
  inline preview + grep hint (`ChatToolFactory.truncateOutput:163`, `SubAgentTools:728`
  for the child pool); streams cap at 128KB; DocumentReader for long attachments;
  checkpoint summaries at the 0.8 auto-compress threshold collapse old turns.
- *Sub-agent isolation (layer 1):* `dispatch_subagent` = throwaway worker, distilled
  report back.
- *Durable notes (layer 7):* `WorkspaceReminderTransformer` injects `~/.agents/AGENTS.md`,
  `/workspace/AGENTS.md`, the cwd AGENTS.md + os-release.
- *Hybrid retrieval (layer 2, half):* `WorkspaceRetrieval.kt` — IDF keyword lane + semantic
  lane (embeddinggemma QNN, cosine, 15-min cache, single-flight), weighted RRF (k = 12)
  over a 25-file pool, line-range dedupe, and a noise baseline (50th-highest chunk score,
  `BASELINE_RANK`) that already gates junk; embedding failure degrades to keyword-only.
- *Structural (layer 3, partial):* the jail shell covers it — rg/git/jq/python via apk;
  no AST-map tool needed (rg + line-range reads is the recommended path).

**Not applicable:** GBNF / constrained decoding (layer 5) and a llama.cpp `--rerank`
model — chat inference is vendor APIs (no sampling control), local LiteRT is embeddings
only.

**Queued, ranked by payoff per unit of work:**
1. **CRAG-style confidence gate** (small): when the best fused score does not clear the
   existing noise baseline, inject one line — "no confident workspace match for X; fall
   back to `workspace_shell` rg" — instead of weak snippets. Rides
   `WorkspaceRetrieval`'s baseline; stops the model synthesizing from junk.
   *(BUILT AND PUBLISHED 2027-01-02: the 752 build (`aistack/752`, run 53224845518, commit
   `f994f15`) is GREEN — assemble 8m 8s, tests 1m 45s with `:app:testGithubDebugUnitTest`
   compiled fresh. The gate: `SemanticResult.noiseGateFired` is set only where the adaptive
   floor filtered everything (`below_threshold`), so other empty returns stay "could not
   run". When that verdict fired and the keyword lane's strongest fresh file sits under
   `KEYWORD_CONFIDENT_SCORE` = 2.0 on the same 0.5-3.0 IDF scale the ranking uses
   (`keywordFileScore`, extracted unchanged and unit-tested in
   `WorkspaceRetrievalConfidenceTest`), retrieve() returns the one line
   "[workspace retrieval: no confident match for X; fall back to workspace_shell rg]"
   counted against the turn budget, no pointers injected. Keyword-only workspaces (no
   embedding model) keep the old behaviour: no baseline, no gate. 751 was green at
   assemble but red in tests: the first test expected 3.0 for a bare rare-term hit on a
   `val envdHolder = envd` line, and DECLARATION_LINE counts `val` as a declaration (+0.5
   -> 3.5); the expectation was fixed in `f994f15`, the function was right. Device
   behaviour not yet verified.)*
2. **Dynamic tool shortlist per turn** (medium): embed tool descriptions with the same
   embeddinggemma model, inject the top 5–8 matching schemas (+ always-on basics) instead
   of the full enabled set — fixes wrong-tool-choice + schema bloat once MCP servers pile
   up. Pure app-side.
   *(BUILT AND PUBLISHED 2027-01-02: the 758 build (`aistack/758`, run 53234961253, commit
   `4e372e2`) is GREEN — assemble 7m 53s, tests 1m 43s, warnings `(none)`, no new Room
   schemas. `ToolShortlist` in the tools package: always-on = workspace_* + read_document +
   dispatch_subagent; an eligible set under ELIGIBLE_THRESHOLD (10) ships the full set, so
   a plain assistant is untouched. Embeddings use the only embedding model
   (LITERT_EMBEDDING_MODEL_ID, WorkspaceTools.kt:91's decision) — query lane for the
   latest user message, passage lane for `name: description`, description vectors cached
   per process. Shortlist = top SHORTLIST_SIZE (6) by cosine, ties by name. Degrade rules
   = the retrieval pre-step's: blank query / threshold / any embedding failure → the full
   set. The dispatcher's child pool is captured before shortlisting, so children keep
   every tool. Device behaviour not yet verified.)*
3. **Verify-on-stop hook** (design-sized, changes the agent loop): after the final
   message, run a deterministic check (a command named in AGENTS.md, or a verifier
   sub-dispatch that must pass) before the agent may declare victory; errors feed back
   for another pass.
4. Query polish for retrieval (cheap, incremental): sub-query decomposition / metadata
   hints (paths, dates) before the search.
