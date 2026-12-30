# Multi-account OAuth — the fork's design, and how it maps here

**State after the workspace wipe (2026-12-30, build 723 device):** the per-entry encrypted
account state died with the app data — every ChatGPT entry reads "not signed in"
(`ProviderAccountManager`: `latest.credential ?: error(...)`) and OCR/other turns riding
the ChatGPT provider fail until a login. The first re-login returned
`400 auth.openai.com/api/accounts/oauth/token {"error":"invalid_grant"}` and a second,
clean (force-stop + fresh CustomTabs) attempt returned the SAME error — one-shot-replay
theories were wrong; it is deterministic. Root cause, from OpenAI's SIWC preview as
shipped now: the FIRST authorization-code exchange is refused with invalid_grant and the
protocol expects the client to discard the code and re-authorize ONCE with the already
issued client id. Mainline rikkahub does not implement this (upstream master is level
with 3.5.1); the flow shape matches `mafadzanharitz-max/rikkahub`'s
`shouldRetryAuthorizationCodeExchange` (used as the reference), and the surrounding
server-side turbulence is tracked in `openai/sign-in-with-chatgpt-devkit#5` (hourly
refresh `invalid_grant`="refresh_token_invalidated" for SIWC-registered clients — expect
a related symptom later). **Fixed for the next build:** `OAuthHttpClient` now throws
`OAuthTokenExchangeException(message, oauthError)` with the body's `error` field;
`ChatGPTAuth.shouldRetryAuthorizationCodeExchange` gates the retry; `loginChatGPT`
catches the first exchange's invalid_grant, reloads the registration persisted BEFORE the
exchange (`completeChatGPTLogin` already writes it first), and runs one fresh browser
authorization with the issued client id — never the same code/verifier. Tests: the retry
gate (retry once, only on invalid_grant) and the 400→typed-error mapping.

Work order for making an account provider entry (ChatGPT, Grok) hold several signed-in
accounts and swap between them on a 402/429, the same way the API-key fallback does.

**Built in source 2026-12-27 — the OAuth account quarantine (the 2026-12-22 decision):**
`CodexAccount` gains `quarantinedUntil: Long?` (persisted in the entry's encrypted account
state; old state files read as null); `CodexAccountRepository.quarantine(accountId,
untilMillis)`; `selectCodexAccountIndex` skips quarantined accounts and, when every account
is quarantined, takes the one whose quarantine ends first (only accounts that are otherwise
usable — enabled, not INVALID, usage not exhausted); `CodexAccount.isAvailable` is now
`isEligible && !isQuarantined`. `ProviderAccountManager` remembers the last ChatGPT account
handed out per entry and exposes `quarantineLastAccount(providerId, untilMillis)`; both
failover loops (`ChatService.runTurn`, `SubAgentTools`) call it beside
`KeyRoulette.quarantine` on `NEXT_KEY` with the same `keyQuarantineMinutes` window. A fresh
sign-in resets the quarantine (new `CodexAccount` row). Not surfaced in the account rows;
Grok keeps the single-credential path. Unit test `CodexAccountSelectionTest` covers the
selection. **Verified by the 663 build** (`aistack/663`, run 52262451091, commit
`348a5ee`): assemble 7m 43s, tests 2m, warnings `(none)`; `:app:compileGithubDebugUnitTestKotlin`
and `:app:testGithubDebugUnitTest` ran fresh, so the new test compiled and passed. Device
behaviour (a real 429 swapping to the next account and skipping the quarantined one for the
window) is not exercised on the phone yet.

**State (2026-12-17):** the reference was READ, not guessed. Source:
`github.com/wuyhong715/rikkahub-agent-pure` at commit `3f34f07`. The foundation is IN and
compiles: `data/codex/CodexAccount.kt` (models), `CodexJson.kt` (identity + usage
parsers), `CodexCredentialStore.kt` (encrypted, keyed per entry), and
`CodexAccountRepository.kt` (list, round-robin acquire, refresh, usage fetch) plus
`CodexAccountRegistry` (one repository per entry). The registry is registered in DI, and
the ChatGPT path is WIRED: `ProviderAccountManager.startLogin` saves the new login into
the repository, `getCredential` acquires an account per request (a 401 replay marks the
rejected account invalid and acquires the next), and `logout` clears the entry's accounts.
The settings `credential` is still written as a display mirror, and the provider tab now
shows the real thing: one row per account (email, plan from the id_token's
`chatgpt_plan_type`) with a per-row sign-out that deletes it, and the login row adds
another account. Grok keeps its single-credential rows; the login states are shared
through one helper.

**Remaining:** the in-turn 429 swap — it already works through the rotation (each retry
acquires the next account). Per-account usage row: BUILT 2026-12-18 — the 429 build
(`aistack/429`, run 50293518402) is green. The ChatGPT tab's account card shows each
account's own usage windows (primary/secondary, progress + reset time) from
`CodexAccount.usage`, refreshed through `refreshAll()` when the tab opens or the account
count changes; the separate entry-level `AccountUsage` card (the mirrored credential's
quota) is no longer shown for ChatGPT, so a stale mirror cannot pose as the entry's
quota. Grok keeps the single-credential card.

## What the fork has (file:line, read at 3f34f07)

- `app/.../data/codex/CodexCredentialStore.kt` (78 lines) — accounts persisted in an
  AES/GCM-encrypted file `codex_accounts.enc` under `noBackupFilesDir`, the key kept in
  the Android keystore (alias `rikkahub_codex_accounts`), atomic write via tmp + copy.
  The persisted state is `CodexAccountState(accounts, nextAccountIndex)`. Tokens are NOT
  in the settings JSON.
- `app/.../data/codex/CodexAccountRepository.kt` (258 lines) — the account list and its
  health. `CodexAccount(id, userId, name, email, chatgptAccountId, accessToken,
  refreshToken, expiresAt, enabled, tokenStatus, usage)`. The operations that matter:
  - `saveLogin(tokenJson)` — parses the identity from the id_token and upserts by
    (chatgptAccountId, userId-or-email), so signing in again refreshes the same account
    instead of duplicating it.
  - `acquireAccount()` — round-robins from `nextAccountIndex` through
    `selectCodexAccountIndex(accounts, startIndex)`, which skips unavailable accounts and
    returns null when none is left; the index advances after a successful pick.
  - `ensureFreshLocked` — refreshes 30 s before expiry; a 401 or `invalid_grant`
    marks the account INVALID.
  - `fetchUsageLocked` — GETs `chatgpt.com/backend-api/wham/usage` per account and stores
    the parsed snapshot on the account; a 401 marks it INVALID.
  - `markInvalid` / `setEnabled` / `delete` / `updateUsage` / `refreshAll`.
- `app/.../data/codex/CodexOAuthManager.kt` — the sign-in flow that ends in `saveLogin`.
- `app/.../ui/pages/setting/components/CodexProviderConfigure.kt` — the account section:
  `accounts` collected from the repository, one row per account, a sign-in action, and
  `canEnable = accounts.any { it.enabled && it.tokenStatus != INVALID }`.
- `di/DataSourceModule.kt:347` — repository/store/manager singletons; the repository backs
  the provider's auth.
- `data/gemini/*` and `data/grok/*` carry the same trio, so the pattern repeats per
  provider type.

## What our app already has

- `ai/.../providers/ChatGPTProvider.kt` — `getQuota` calls `parseCodexUsage` on the codex
  usage body: per-window `UsageWindow(usedPercent, windowMinutes, resetsAt)` plus
  `limitReached`. That is the usage tracking the operator pointed at, already parsed; the
  fork's addition is storing it PER ACCOUNT and using it for selection.
- `ai/.../provider/ProviderSetting.Account` — one `credential: OAuthCredential?`, stored
  with the settings; the app's `AccountCredentialProvider` (`fun interface`) refreshes it
  and replays once on a 401.
- The failover we just built: classifier, quarantine, the loop. For an account entry,
  `NEXT_KEY` means "next account" instead of "next key".

## The adaptation

1. **Storage.** A per-provider-ENTRY encrypted store (operator, 2026-12-17: "in one
   chatgpt subscription tab there can be multiple accounts" — one ChatGPT tab holds its
   own accounts, entries do not share). Same construction as `CodexCredentialStore`
   (AES/GCM + keystore key, `noBackupFilesDir`, atomic write), with the file name keyed by
   the entry id. The account list moves out of the settings JSON; the single `credential`
   field is migrated into the store on first read and then ignored.
2. **Repository.** Port `CodexAccountRepository` as the shape: list + `acquireAccount()`
   round-robin + per-account `usage` (fed by the existing `parseCodexUsage`) +
   `tokenStatus` + `enabled`. `AccountCredentialProvider` is implemented over it, so the
   provider code does not change shape.
3. **The swap.** `acquireAccount()` already rotates on the next request; the classifier's
   `NEXT_KEY` maps to it, and `markInvalid`/usage-limit replace our key quarantine.
   `fallbackEnabled` on the entry gates the rotation: off = only the first account.
4. **The UI.** The account section of the provider page becomes a list: sign in adds an
   account, each row shows email, plan, token state and its usage window with the reset
   time, with enable/delete. That is `CodexProviderConfigure`'s layout.

## The selection model (operator, 2026-12-17)

With A, B, C: start at A, then B, then C, then back to A — a plain rotation, advancing on
every use, looping. That is what the fork's `acquireAccount()` already does, and the key
roulette now does the same: the least-recently-used key is the next one, so a → b → c → a.
No timers, no quarantine window, no health clock: the rotation is the whole state, and a
429 just means the retry lands on the next key/account.


**Constraint for later:** the operator says a per-model fallback is planned for the
assistant (not in this note, not in the tracker — new information, shape not known). The
failing-pointer idea is NOT to be applied to that one.

## Open decisions

- ~~**Per provider type or per provider entry?**~~ **DECIDED 2026-12-17: per entry.** The
  fork keys the store per provider TYPE; we key it per provider ENTRY, so each ChatGPT tab
  holds its own accounts and no two tabs share a pool.
- ~~What the swap does with usage: prefer the account with the most headroom, or strict
  round-robin like the fork?~~ **DECIDED 2026-12-22 (operator): strict round-robin** over
  available accounts, like the fork.
- ~~Whether the free-plan account is excluded outright when `limitReached`, or tried and
  quarantined like a key.~~ **DECIDED 2026-12-22 (operator): quarantine like a key**
  (same mechanism + the preference-backed window as FAILOVER.md's 2026-12-22 decision).
