# Provider failover — the app layer's retry loop

Work order for step 2 of V2-BACKLOG item 7. Step 1 (the error contract) is done and
merged: `HttpException` carries the status code.

**State (2026-12-17):** the design below was read off the source at `main` (240c335).
Build step 1 (the data model) is in source: the roulette's `KeyEntry` health schema and
`quarantine()`, and `fallbackModelId` on the assistant and on the sub-agent profile —
in the tree, not built yet, and not wired to any behaviour. Steps 2-4 are below. The
facts were re-read from the code, not carried over from the backlog.

## The seam

- The provider call lives in the ai module: `AgentLoop.stream` calls
  `request.provider.streamText(request.providerSetting, messages, params)` and
  `AgentLoop.generate` calls `request.provider.generateText(...)`, both inside
  `withRetry(request.retry, ...)`.
- `withRetry` retries ONLY `IOException` — `RetryPolicy.retryOn` defaults to
  `{ it is IOException }` — and the app feeds it `turn.settings.retryPolicy()`. So a 429,
  a 401 or a 403 is not retried today: it surfaces as the `HttpException` the error
  contract now carries a status on.
- The loop that would own the failover is the app's. `ChatService.runTurn` builds a
  `ChatTurnContext` once (`requestFactory.createContext`) and then, inside its
  `while (true)` loop, calls `requestFactory.createAgent(turn, ...)` per iteration and
  `runAgent(request, hooks)`. That loop already exists — it is where compression and
  regeneration re-enter — so a failover is one more reason to build the request again.
- `runAgent` is also called by `SubAgentTools` (the crew's path) and by
  `MemoryConsolidator`. A failover that only lived in `ChatService` would not cover the
  crew, so the classifier and the loop belong in a piece both callers use.

## What already exists — do not duplicate

- **The key list.** `ai/util/KeyRoulette.kt`: `next(keys: String, providerId: String)`
  splits a provider's `apiKey` string on whitespace and commas and picks one (random by
  default, LRU with `lru(context)`, persisted in `cacheDir/lru_key_roulette.json`, 24h
  expiry). The chat path calls it with `providerSetting.apiKey`, so ONE provider entry
  can already hold several keys. What is missing is the health state and the failover
  trigger, not the list.
- **The 401 refresh.** `ai/provider/providers/AccountAuth.kt`: the account client's okhttp
  `Authenticator` refreshes the token on a 401 and replays the request ONCE. A 401 that
  comes back after that is a DEAD credential, and the failover must not re-implement the
  refresh.
- **The network retry.** `ai/agent/Retry.kt`: `RetryPolicy.NETWORK` (3 tries, 1s/2s/4s)
  retries `IOException` only. A 5xx is not an IOException, so it does not retry today and
  must not trigger a failover either.

## The two layers

- **Credential layer (inside one provider entry).** The entry owns N credentials — API
  keys (the `apiKey` string today) or OAuth accounts (`ProviderSetting.Account` carries a
  single `credential: OAuthCredential?`, so multi-account means a list, or a token store
  keyed by (provider, account)). Each credential needs a health state: healthy /
  rate-limited until <time> / needs re-auth.
- **Model layer (at the assistant and the sub-agent).** An ordered list of model ids the
  request falls back through. `Assistant.chatModelId` and `SubAgentProfile.modelId` are
  the anchors (both `Uuid?`, null = the global default). A model id already spans
  providers, so this layer is what expresses "same model, different provider", which the
  provider tab structurally cannot.

## The shape: stay inside the app's existing code (operator, 2026-12-17)

The credential layer extends what the app already has; it does not add a second store.

- **The `apiKey` string stays the key list.** Same text field, same whitespace/comma
  split, same roulette. No new credential-list field, no key editor.
- **The health state lives in the roulette's OWN cache file** —
  `cacheDir/lru_key_roulette.json`. Today it is `Map<providerId, Map<key, lastUsedAt>>`;
  the entry becomes `Map<providerId, Map<key, KeyEntry>>` with
  `KeyEntry(lastUsedAt: Long, quarantinedUntil: Long? = null)`. That file is already
  read and written by every provider under a lock, and it is a CACHE — a format change
  simply resets the rotation order (the LRU already filters by expiry), so there is no
  migration to write and nothing to preserve. No `me.rerere.common.cache` dependency, no
  second file, no new class: one file's schema and the class that owns it.
- **The pick skips live quarantines**, and when every key is quarantined it takes the one
  whose quarantine ends first — the request still goes out and the limit is re-confirmed,
  instead of the app going silent.
- **Which key failed is the roulette's own last pick**, which the file already records as
  `lastUsedAt`.
- **Accounts stay single-credential.** `ProviderSetting.Account` keeps its one
  `OAuthCredential?`, the 401 refresh stays where it is, and account providers fail over
  through the MODEL layer only. No multi-account, no token-store rework.
- **The model layer is ONE fallback id, not a list.** `Assistant.chatModelId` and
  `SubAgentProfile.modelId` are single `Uuid?` today; the closest change is one more
  `fallbackModelId: Uuid?` beside each, filled by the same model picker in the same
  place. A list is the sketch's shape, but it needs a list editor and ordering UI — the
  largest single change in the whole design — and one fallback already covers the case
  the failover exists for: the primary is limited or dead, use the other entry. A list,
  if wanted, is a later deliberate step, not the first build.

What this rules out, deliberately: a second health store and its dependency, a
credential-list data class on `ProviderSetting`, per-key editing UI, multi-account OAuth,
and a fallback-list editor.

## The rules (operator, 2026-12-15; amended 2026-12-17)

- 429 → quarantine the credential until the window lifts, then the next credential; when
  the entry has no credential left, the next entry.
- 401 on an account → the HTTP authenticator refreshes and replays first; if it still
  comes back 401 the account is dead → next credential, then next entry.
- 403 → advance WITHOUT burning a credential (the credential may be fine; the model or
  provider is not).
- limitReached (the app's own quota signal — `ProviderQuota.UsageLimits.limitReached`,
  with the per-window `UsageWindow.resetsAt`) → next credential, then next entry.
- 5xx / network / 400 → NO failover. The network already retries via `RetryPolicy.NETWORK`.
- A failure with no status → no failover. Never a guess.
- **Failover is allowed at ANY point in the turn, including after tool calls** (operator,
  2026-12-17). The earlier "only before the first tool call" idea was wrong: the operator
  uses tool calls constantly, so that rule would make failover almost never fire. The
  history is the app's unified `UIMessagePart.Tool` shape, and every provider's adapter
  converts it — the same conversion a provider switch between turns already relies on.
  The half-shown reply problem is already handled by the loop's retry semantics: each
  attempt re-merges from the step's starting message, so a retried step never appends to
  what was already displayed (see `AgentLoop.stream`'s comment).
- **The quarantine window is 1 hour for now**, configurable later (operator,
  2026-12-17). The `UsageLimits` path knows the real reset time and uses it; a bare 429
  does not.

## The three risks this design exposed

1. **The history — RESOLVED by the tool-part migration.** The risk was that the RESPONSE
   parts were provider-shaped (`ToolCall` / `ToolResult`). The 390 build closed that: the
   parts are the unified `UIMessagePart.Tool`, serialized as `tool`, and every provider's
   adapter converts them. A cross-provider switch mid-turn is therefore the same
   conversion as a provider switch between turns, which the app already allows.
2. **The entries are not interchangeable.** `Model.abilities` (TOOL/REASONING),
   `Model.type` (CHAT/IMAGE/EMBEDDING) and `Model.contextLength` differ per entry, so a
   fallback that cannot run the assistant's tools is not a fallback.
3. **The note names a LAYER.** "key 2" (credential layer) versus "model X on provider Y"
   (model layer) — the current message-note shape only fits the credential layer.

## Build order

1. **The data model.** The credential list on the provider entry with its health state,
   and the ordered fallback model list on the assistant and on the sub-agent profile.
   Settings only — no behaviour yet.
2. **The classifier.** One piece that takes the failure and returns the action: no
   failover / next credential / next model, plus the health update that goes with it.
   Pure and testable, no UI.
3. **The app loop.** `ChatService.runTurn` and the crew's path call the classifier and
   rebuild the request. The ai module stays stateless.
4. **The UI.** The provider page's Accounts/Keys section, and a fallback list editor next
   to the model picker on the assistant and on the sub-agent profile.

Each step is its own build.

## Still open

- the quarantine window's default (the 2026-12-15 sketch proposed an hour; the
  `UsageLimits` path has the real reset time, the 429 path does not);
- whether a cross-provider switch is allowed at all once a tool call is in the history, or
  only between turns. The closest-to-app answer is one condition: switch before the
  assistant message has any tool part, since that is when the history is still
  provider-neutral.

Settled by the 2026-12-17 shape decision: the credential list IS the `apiKey` string, the
health state lives in the roulette's own LRU file (no second store), and the model layer is
one `fallbackModelId` beside the existing single id.
