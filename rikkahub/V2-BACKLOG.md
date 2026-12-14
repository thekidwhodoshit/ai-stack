# Sub-agent line — v2 backlog

Small record of agreed-but-not-built work, newest thinking at the bottom.

> STATUS 2026-12-14: the repo became a fork. Upstream rikkahub 3.4.0 (commit
> 077924ae) was vendored into rikkahub/ as a subtree (3130e737) and the old
> apply-compat.sh edits landed as committed source (542c08e6); apply-compat.sh,
> patches/, and the patch-hash release scheme are retired. Builds are direct,
> releases keyed on the commit (aistack/<short sha>). The items below keep their
> original wording; where they say "patch fragment", read "source file under
> rikkahub/app".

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
  are per-definition grants; fine-grained per-tool control belongs to the dispatch
  `tools` narrowing and each MCP server's own config. A per-tool picker would go stale
  — server tool lists are dynamic — and would fight the per-dispatch argument.)*
- **Kill switch** — enable/disable the dispatch tool per assistant. Flagged as a gap
  during the first Invalid-request debugging: there was no way to A/B the tool from
  settings, only by rebuilding. *(SHIPPED 2026-12-12: subAgentEnabled + the Sub Agent
  card on the Basic page, along with worker picker, thinking level, step budget, return
  shape, prompt override, and the auto-approve toggle.)*
- Current interim answer for all of the above: the patch fragment *is* the config —
  edit `patches/subagent-tools.kt`, rebuild, reinstall.

*(CLOSED 2026-12-13: shipped as the global Sub Agents library + the per-assistant Sub
Agent page — define globally (worker, thinking, steps, return shape, prompt, MCP pool,
auto-approve, avatar, web search, workspaces), toggle per assistant. The toolset-preset
remainder was resolved by the scope decision above: the coarse grants ARE the preset
UI, and workspaces joined them via apply-compat.sh edit 11. Nothing left to build.)*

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
- **Online ingestion through dispatch**: a sub-agent gets `scrape_web` + a
  `rag_upsert(collection, title, content)` tool. The agentic part (navigate the site,
  judge what is worth keeping, summarize or quote) is the model's job at dispatch time;
  the mechanical part (chunk, embed, dedupe by content hash, store) is the tool's job.
  The operator or the dispatching model briefs a scribe: "index the docs at <URL> into
  <collection>".
- **Division of labor**: main models query granted collections directly for small
  lookups; heavy build-the-corpus jobs go through dispatch — the pure-mode split.
- **Slices**: (1) store + `search_docs` keyword-scoring only + a minimal manual/URL
  ingest — no embedding dependency, and the tool signature does not change when vectors
  arrive; (2) `ragCollections` on definitions + child-pool injection; (3) `rag_upsert` +
  agentic ingestion.
- **Real dependency**: embeddings need an `/v1/embeddings` client — the ai module's
  providers are chat-shaped. Verify before promising vector recall; the keyword-only
  slice ships without it.
- **Do not duplicate upstream memory**: memory stays per-assistant auto-consolidated
  notes; collections are the explicit, grantable, any-source corpus beside it.
- **Costs**: embedding spend scales with ingestion (dedupe by content hash +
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
  model alongside search_docs — manual ingest is the operator telling the model what to
  index, URL ingest is the model scraping then upserting. This pulls the slice-3 tool
  forward for the main model only; sub-agent grants remain slice 2.)*

*(STATUS 2026-12-14: slice 1 kickoff DEFERRED by the operator — RAG is not being built
right now. The recorded plan above stays the plan of record; file-backed, no decision
pending, just a go.)*

## 4. Sub Assistants UI restructure (operator request, 2026-12-14) — IN FLIGHT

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

## 5. App-wide backlog (operator request, 2026-12-14) — QUEUED

Agreed-but-not-built, ordered after item 4:

- **Performance optimization.** Untargeted so far — measure first (startup, chat
  scroll, dispatch overhead), then optimize what the numbers name.
- **Deprecation cleanup.** Sweep the app for deprecated API usage and clean it.
