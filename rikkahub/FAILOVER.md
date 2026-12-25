# Provider failover — the app layer's retry loop

Work order for step 2 of V2-BACKLOG item 7. Step 1 (the error contract) is done and
merged: `HttpException` carries the status code.

**State (2026-12-17):** the design below was read off the source at `main` (240c335).
Build step 1 is in source (the roulette's `KeyEntry` health schema and `quarantine()`, and
the per-provider `fallbackEnabled` switch) and was verified by the 395 build. The switch
is OPT-IN: it defaults OFF. Build step 2, the classifier, is in source:
`app/.../data/ai/FailoverClassifier.kt` and its unit test — compiled, not wired to the
loop, and note that the build compiles tests but does not run them, so the classifier is
compile-verified only. Build step 3 is wired for the CHAT path: `ChatService.runTurn`'s
existing `while (true)` loop catches a failed run, asks the classifier, quarantines the
key and continues with the same request — bounded by `MAX_KEY_FAILOVERS` (2) so a
single-key entry cannot loop. The classifier now answers `NONE` for 401/403 (a wrong key
fails), and the cross-entry walk was removed with it.
**Amended 2026-12-20 (operator):** the classifier also answers `NEXT_KEY` for every 5xx
(500–599 — server overloaded 503, gateway 502/504, Anthropic 529). Extra requests and
repeat billing are acceptable now, so a 5xx takes the same chain as a 429: rotate the key
up to the bound, then the assistant / sub-agent fallback model.
**The fallback key is in** (2026-12-17): `fallbackApiKey` on the three `ApiKey`
variants (carried through a provider-type conversion), a second secret field in the
provider config shown when the switch is on, and a roulette pick that prefers healthy
primary keys and only uses the fallback when every primary is quarantined. All other
`next()` callers — listModels, quota, embeddings, images, the search module — keep the
empty default and are untouched.
**The crew's wrapper is in too** (2026-12-17): `SubAgentTools` runs the same loop —
classify, quarantine the worker's key, retry once per key up to the same bound, rethrow on
anything that is not a 429 — over the same roulette file, so a dispatch and a chat turn
agree on which keys are sick.
**Remaining:** the failover device checks are done (operator: the mid-stream 503 failover
reply and its `runTurn: failover` line; the 429 quarantine), and then multi-account OAuth
(the plan is above; read the forks first).
The facts were re-read from the code, not carried over from the backlog.

**Built 2026-12-24 — the quarantine is back, with the picker the 2026-12-22 decision asked
for (compiled in the 608 build: assemble green, run 51688813786; that run went red later
in its new tests step on the AGP 9 task name, not on this code). Device check done
2026-12-25 (operator): the Preferences → Network Rate-limit quarantine row and the 429
failover to the next key verified on the phone.** The roulette
cache entry is `KeyEntry(lastUsedAt, quarantinedUntil?)` again and `KeyRoulette` gains
`quarantine(providerId, untilMillis)`; `next()` skips live quarantines and, when every key
in the pool is quarantined, takes the one whose quarantine ends first. Both failover loops
(`ChatService.runTurn`, `SubAgentTools`) call
`classifyFailover(e, quarantineWindowMillis = settings.keyQuarantineMinutes * 60_000L)`
and on `NEXT_KEY` quarantine the last-picked key until `now + decision.quarantineMillis`.
The window is a preference: Preferences → Network → Rate-limit quarantine, 15 min / 1 h /
6 h / 24 h, default 1 h (`Settings.keyQuarantineMinutes`, DataStore key
`key_quarantine_minutes`; the row's labels are English strings in the page like the
app-lock rows, no translated resources). The `UsageLimits` path (real reset time) is still
not wired into either loop — nothing passes `limitReached` or a reset time there today;
when it lands it passes `resetsAt - now` as the window. Tests: `KeyRouletteTest` in the ai
module (rotation, fallback last, quarantine skip and expiry, all-quarantined
earliest-expiry, no recorded pick) and three new `FailoverClassifierTest` cases — compiled
only, like every other unit test.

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
  retries `IOException` only. A 5xx is not an IOException, so it does not retry at the
  network layer; since 2026-12-20 the failover classifier handles a 5xx instead (see
  "The rules").

## The two layers

- **Credential layer (inside one provider entry).** The entry owns N credentials — API
  keys (the `apiKey` string today) or OAuth accounts (`ProviderSetting.Account` carries a
  single `credential: OAuthCredential?`, so multi-account means a list, or a token store
  keyed by (provider, account)). Each credential needs a health state: healthy /
  rate-limited until <time> / needs re-auth.
- **Model layer (at the provider entry).** One switch per provider entry — "this entry
  may fail over" — and the target is DERIVED: the next enabled entry in
  `settings.providers` order whose model list contains the same model API id
  (`Model.modelId`). That is the operator's actual workaround today (registering the same
  provider twice and pointing assistants at each), expressed as one switch instead of a
  per-assistant list.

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
- **The model layer is a switch on the provider entry, and the target is derived**
  (operator, 2026-12-17 — this replaces the per-assistant fallback id an earlier revision
  of this note carried). Each provider entry gets one `fallbackEnabled: Boolean` and one
  switch row next to the existing `enabled` switch in the provider tab. When an entry's
  request fails with a failover status and the switch is on, the target is the next
  ENABLED entry in `settings.providers` order whose model list contains the same model
  API id (`Model.modelId`) — "the same model on another provider", which is the way the
  operator already works around limits today. The assistant and the sub-agent need no new
  fields; the two `fallbackModelId` fields added in `f596d77` are to be REMOVED when the
  switch lands (nothing reads them, and the settings JSON ignores unknown keys, so
  removal is safe).

What this rules out, deliberately: a second health store and its dependency, a
credential-list data class on `ProviderSetting`, per-key editing UI, multi-account OAuth,
a fallback-list editor, and a per-assistant fallback model field.

## The correction: the fallback is a KEY on the same entry (operator, 2026-12-17)

The model-layer shape above was my reading, not the operator's. What the operator asked
for is smaller and literal: **turning the fallback switch on gives you another KEY field
on the same provider entry.** The fallback is a credential, not another provider entry.

The operator also rejected the premise I built the credential layer on: the multi-key
support in `apiKey` (split by `KeyRoulette.splitKey` on whitespace and commas) is real in
the code but INVISIBLE in the app — there is no hint and no second field, so nobody can
find it. A feature you cannot see does not count as "the app already has it".

What this changes in the code that is already in the tree:

- KEEP: `fallbackEnabled` (the switch), the roulette's `KeyEntry` health state and
  `quarantine()`, the classifier, and the loop's quarantine-then-retry.
- ADD: `fallbackApiKey: String` on the three API-key variants (`ApiKey`), a fallback key
  field in the provider config that shows when the switch is on, and a roulette `next`
  that prefers the primary key(s) and uses the fallback only when every primary is
  quarantined or absent.
- REMOVE: `ChatRequestFactory.fallbackTurn` and the loop's NEXT_PROVIDER walk — the
  cross-entry fallback is not what was asked for. The switch is opt-in and OFF, so it is
  inert until it is flipped; the next change replaces it with the key field.
- Accounts have no key field, so the switch is hidden for account providers.

403 is settled: it fails (operator, 2026-12-17). Only rate limits fail over, so the
fallback key means "the quota ran out, use the other one", not "something is wrong, hide
it". (Amended 2026-12-20: 5xx fails over too — see "The rules".) The cross-entry walk
(`fallbackTurn`) and the classifier's `NEXT_PROVIDER` answer were removed the same day,
before either shipped in a build that could be turned on.

## The rules (operator, 2026-12-15; amended 2026-12-17 and 2026-12-20)

- 429 → swap to the next key. The rotation is the state: the pick takes the
  least-recently-used key, so A → B → C → A, and the fallback key is simply the last
  member of that rotation. No quarantine window, no timer (operator, 2026-12-17 — this
  replaced the one-hour window the first version carried). *(Amended 2026-12-22, built
  2026-12-24: a key that hits a 429 / 5xx is quarantined for the pickable window (default
  1 h) and the rotation skips it until then — see the top.)* 402 was briefly treated as a
  limit and removed the same day (not conventional; SandBase is going away). Only 429 and
  the 5xx below trigger a swap.
- limitReached (the app's own quota signal — `ProviderQuota.UsageLimits.limitReached`,
  with the per-window `UsageWindow.resetsAt`) → the same as 429.
- **401 / 403 → FAIL, no failover** (operator, 2026-12-17: "if the key is wrong it should
  just fail"). A wrong or revoked key is a configuration error, and silently switching to
  another key hides it. The account authenticator still refreshes and replays once before
  the 401 surfaces — that is the HTTP layer's own retry, not failover.
- **5xx → the same as 429** (operator, 2026-12-20: server overloaded 503 and the other
  server errors fail over too; extra requests and repeat billing are acceptable). The
  classifier answers `NEXT_KEY` for 500–599, so the key rotates and, once the bound is
  exhausted, the fallback model is tried.
- network / 400 → NO failover. The network already retries via `RetryPolicy.NETWORK`.
- A failure with no status → no failover. Never a guess.
- **Failover is allowed at ANY point in the turn, including after tool calls** (operator,
  2026-12-17). The earlier "only before the first tool call" idea was wrong: the operator
  uses tool calls constantly, so that rule would make failover almost never fire. The
  history is the app's unified `UIMessagePart.Tool` shape, and every provider's adapter
  converts it — the same conversion a provider switch between turns already relies on.
  The half-shown reply problem: since 2026-12-20 a retry CONTINUES the partial output instead
  of regenerating it — see the next bullet. (Before that, each attempt re-merged from the
  step's starting message and the half-shown reply was thrown away.)
- **Retries continue the partial output (operator, 2026-12-20).** Providers were seen to
  stream some output and only then fail (503/overloaded mid-stream, or the stream drops), and
  the operator wants the retry to keep what is already written rather than start over. Both
  retry layers now carry the partial text as a trailing assistant message:
  `AgentLoop.stream` replaces `withRetry` with its own loop — on a retryable failure it keeps
  the attempt's text (`continuableText`: the `Text` parts after `base`), resets usage/time on
  the carried copy, and the next try sends `continuationMessages(messages, carried)` (appended
  after the prepared messages, or merged into the prepared trailing assistant message when
  one exists) — the new chunks merge onto the carried message so the reply continues in
  place. `ChatService.runTurn` and `SubAgentTools` do the same at the failover layer: before
  retrying on the next key / fallback model they put `UIMessage.continuableReply()` — text,
  executed tools and notices only; partial reasoning (may lack signatures) and unfinished
  tool calls are dropped, and a reply with neither text nor an executed tool falls back to a
  plain retry — into `target.history` / `messages` (replacing a previously carried assistant
  message, never appending twice). Prompt caching is not hurt: the history prefix is
  byte-identical to the failed request (cache hits stay), only the partial text is new
  suffix input.
  *(AMENDED 2026-12-21 — operator on 534: a 503 mid-turn "just did the classic retry
  again". A tool loop's assistant message is tool calls only until the answer text appears,
  and `continuableReply()` used to return null unless there was text, so every failover in
  that state threw the whole turn away (Diagnostics: `runTurn: failover step=NEXT_KEY
  status=503` at 06:31:14, after the retry the turn's first two shell commands repeated).
  An executed tool now counts as continuable on its own — the carried message is the same
  assistant(tool calls) + tool results shape the normal next step sends.)*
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

1. **The data model.** The credential health state (in source: `KeyEntry` +
   `quarantine()`), and the provider entry's `fallbackEnabled` switch — which replaces the
   two `fallbackModelId` fields that were in source for one day. Settings only.
2. **The classifier.** One piece that takes the failure and returns the action: no
   failover / next credential / next provider, plus the health update that goes with it.
   Pure and testable, no UI.
3. **The app loop.** `ChatService.runTurn` and the crew's path call the classifier and
   rebuild the request: quarantine the key on 429/401, then the derived next entry on 403
   or when the key layer is exhausted. The ai module stays stateless.
4. **Nothing else.** The switch in step 1 is the whole UI — the model layer needs no
   picker and no editor.

Each step is its own build.

## Next after the key fallback: the same for OAuth (operator, 2026-12-17)

The operator wants the account providers to work the same way: one provider tab (ChatGPT,
Grok) can hold SEVERAL signed-in accounts, all in the same entry, and the request falls
over between them when one is rate-limited. They saw this working in the forks
(`rikkahub → ExTV/rikkahub-agent → wuyhong715/rikkahub-agent-pure`; see
`SUBAGENTS.md` §1 for the chain), so a reference implementation exists in public repos and
should be READ before this is designed, not reinvented.

This supersedes the "accounts stay single-credential" line above, which was written to keep
the first change small. What it will take, from what the code does today:

- `ProviderSetting.Account` carries ONE `credential: OAuthCredential?`, stored with the
  settings; multi-account means a credential LIST on the entry (or a token store keyed by
  (provider, account)), plus the sign-in flow adding accounts rather than replacing one.
- The account client's okhttp `Authenticator` refreshes per credential; with several
  credentials, a 429 moves to the next account, and a 401 that survives the refresh still
  fails (the same rule as keys: a wrong credential fails).
- The health state is the same idea as `KeyEntry`: quarantine an account until its limit
  resets, keyed by account id inside the entry.
- The UI is the provider tab's accounts section: add / label / remove accounts, each with
  its plan and its quarantine state.

## The assistant's model fallback (operator, 2026-12-17 — compiled in the 420 build)

Each assistant gets the same fallback switch, and the fallback is a MODEL, not a key: the
selected fallback model is used when the main model fails. It is picked from the whole
model list, so it can be:

- a different model on the same provider;
- the same model on a different provider — which sidesteps rikkahub treating the same
  model on two providers as two unrelated models;
- a different model on a different provider.

**The rotation model does NOT apply here** (the operator was explicit). The credential
rotation picks the next key/account inside one entry; this switches the model/provider at
the assistant level, which is a different mechanism.

**What is in source:** `Assistant.fallbackEnabled` + `Assistant.fallbackModelId`, the
assistant page's switch and model picker, `ChatRequestFactory.fallbackTurn` (rebuilds the
turn against the fallback model's provider and rebuilds the tools for that model), and
the chat loop's chain: a 429 rotates the keys up to the bound, and when the bound is hit
the turn rebuilds against the fallback model and retries there. With no fallback model
set, it rethrows as before. Already on the fallback model → no second hop, so it
terminates.

## Sub-agent model fallback (operator, 2026-12-18 — compiled in the 429 build)

Built 2026-12-18: the 429 build (`aistack/429`, run 50293518402) is green and carries it.
The same switch on each `SubAgentProfile` definition: `fallbackEnabled` +
`fallbackModelId`, the same switch and picker on the Sub Agent Basic page (whole model
list, including the same model on another provider). The dispatch loop in
`SubAgentTools` mirrors the chat loop: a 429 rotates the worker's keys up to
`MAX_KEY_FAILOVERS`, and when the bound is hit the worker is rebuilt against the
fallback model/provider and retried there; already on the fallback model, a deleted
model or a disabled provider rethrows as before. Tools and system prompt stay the same —
neither depends on the worker model.

## Decided 2026-12-22 (operator)

- **The quarantine window for a bare 429 is a user preference** (pickable in
  Preferences), default 1 hour; the `UsageLimits` path still uses the real reset time.
  Values chosen 2026-12-24: 15 min / 1 h / 6 h / 24 h, default 1 h; built the same day
  (see the top).
  Note: the tree's `KeyRoulette` (ai/.../util/KeyRoulette.kt) today is the plain LRU
  rotation with `fallbackApiKey` and has no `KeyEntry`/`quarantine` (the step-1 lines
  above are stale) — building the preference means building the quarantine with it.
- **Cross-provider switching keeps working as today** — it stays allowed once tool calls
  are in the history; tool calls are in every chat, so a provider-neutral-history
  restriction would turn it off in practice. No code change.

Settled by the 2026-12-17 shape decision: the credential list IS the `apiKey` string, the
health state lives in the roulette's own LRU file (no second store), and the model layer is
one `fallbackModelId` beside the existing single id.
