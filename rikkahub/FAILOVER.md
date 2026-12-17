# Provider failover — the app layer's retry loop

Work order for step 2 of V2-BACKLOG item 7. Step 1 (the error contract) is done and
merged: `HttpException` carries the status code.

**State (2026-12-17):** the design below was read off the source at `main` (240c335);
nothing is built yet. The facts were re-read from the code, not carried over from the
backlog.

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

The credential layer EXTENDS what is already there instead of introducing a second
mechanism. Concretely:

- **The `apiKey` string stays the key list.** No new credential-list field on the
  provider setting, no new editor: the existing text field that already holds several
  keys, split by the existing `splitKey` (whitespace and commas), is the list. The
  roulette keeps picking from it.
- **The health state is a cache file, like everything else that is cache.** The app
  already has `me.rerere.common.cache` (`CacheStore`, `SingleFileCacheStore`,
  `CacheEntry(value, expiresAt)`), and `OcrTransformer` is the precedent that uses it.
  The health store is a `SingleFileCacheStore` keyed by `providerId|key`, and the
  cache's own `expiresAt` IS the quarantine window — a quarantined entry simply expires
  at the end of it. No new persistence mechanism, no Room.
- **The providers already share state through that directory.** Each provider builds its
  own roulette (`KeyRoulette.lru(context)` in the OpenAI / Google / Claude providers), and
  the LRU state is shared through `cacheDir/lru_key_roulette.json` under a file lock. A
  second cache file next to it is read the same way by every instance — the app's
  classifier writes it, the providers read it, no plumbing between them.
- **Which key failed is the roulette's own record.** The LRU file already stores
  `lastUsedAt` per key; the key that was handed out last for a provider is the one to
  quarantine. That is a heuristic, but it is the heuristic the incumbent mechanism
  already has the data for, and it keeps the failure path out of the provider interface.
- **The account half stays single-credential.** `ProviderSetting.Account` carries one
  `OAuthCredential?` and that does not change: multi-account would be a token store
  rework, which is the opposite of staying close to the app's code. Account providers
  fail over through the MODEL layer only; the 401 refresh they already have stays as it
  is.

What this rules out, deliberately: a new credential-list data class on
`ProviderSetting`, per-key editing UI, a Room table for health, and multi-account OAuth.

## The rules (operator, 2026-12-15)

- 429 → quarantine the credential until the window lifts, then the next credential; when
  the entry has no credential left, the next list entry.
- 401 on an account → the HTTP authenticator refreshes and replays first; if it still
  comes back 401 the account is dead → next credential, then next list entry.
- 403 → advance the list WITHOUT burning a credential (the credential may be fine; the
  model or provider is not).
- limitReached (the app's own quota signal — `ProviderQuota.UsageLimits.limitReached`,
  with the per-window `UsageWindow.resetsAt`) → next credential, then next list entry.
- 5xx / network / 400 → NO failover. The network already retries via `RetryPolicy.NETWORK`.
- A failure with no status → no failover. Never a guess.

## The three risks this design exposed

1. **The history.** The app-level tool schema is uniform and each provider adapts it,
   but the RESPONSE parts are provider-shaped — which is why `ToolCall` / `ToolResult`
   exist and are now migrating to one `Tool` part. A failover after provider A's tool
   calls are already in the history hands provider B a history it may not read. The model
   layer needs a rule about WHEN a cross-provider switch is safe (e.g. only before the
   first tool call), not just a list.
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
  only between turns.

Settled by the 2026-12-17 shape decision: the credential list coexists with the `apiKey`
string (it IS the string), and the health state lives in a cache file next to the
roulette's LRU file, not in settings.
