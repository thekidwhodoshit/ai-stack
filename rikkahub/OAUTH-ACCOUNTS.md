# Multi-account OAuth — the fork's design, and how it maps here

Work order for making an account provider entry (ChatGPT, Grok) hold several signed-in
accounts and swap between them on a 402/429, the same way the API-key fallback does.

**State (2026-12-17):** the reference was READ, not guessed. Source:
`github.com/wuyhong715/rikkahub-agent-pure` at commit `3f34f07`. The foundation is IN and
compiles: `data/codex/CodexAccount.kt` (models), `CodexJson.kt` (identity + usage
parsers), `CodexCredentialStore.kt` (encrypted, keyed per entry), and
`CodexAccountRepository.kt` (list, round-robin acquire, refresh, usage fetch) plus
`CodexAccountRegistry` (one repository per entry). The registry is registered in DI, and
the ChatGPT path is WIRED: `ProviderAccountManager.startLogin` saves the new login into
the repository, `getCredential` acquires an account per request (a 401 replay marks the
rejected account invalid and acquires the next), and `logout` clears the entry's accounts.
The settings `credential` is still written as a display mirror for the old single-account
UI. **Remaining:** the account-list UI (the old section shows the mirror), and the
in-turn 429 swap for accounts — the fork rotates per request, not inside a failing turn,
so that is a design question, not a port.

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

## The selection model (operator, 2026-12-17, after the first build)

The fork's `acquireAccount()` advances the index on EVERY acquisition, so two accounts
alternate per request (A, B, A, B). The operator's model is different and simpler:

- use the current account until it FAILS, then advance to the next one;
- the next keeps being used until it fails, then advance again — with two accounts that
  means A until it fails, then B until it fails, then back to A;
- no timers, no quarantine window, no health clock: the pointer is the whole state.

That is the model to implement, for accounts and for API keys (the key quarantine window
is replaced by the same failing-pointer rule). Open detail: what "fails" means for an
account — the 401 path already marks the account INVALID; a 429 during a turn does not
mark anything today, because the repository only learns about usage from the usage fetch.

**Constraint for later:** the operator says a per-model fallback is planned for the
assistant (not in this note, not in the tracker — new information, shape not known). The
failing-pointer idea is NOT to be applied to that one.

## Open decisions

- ~~**Per provider type or per provider entry?**~~ **DECIDED 2026-12-17: per entry.** The
  fork keys the store per provider TYPE; we key it per provider ENTRY, so each ChatGPT tab
  holds its own accounts and no two tabs share a pool.
- What the swap does with usage: prefer the account with the most headroom, or strict
  round-robin like the fork? The fork is round-robin over available accounts.
- Whether the free-plan account is excluded outright when `limitReached`, or tried and
  quarantined like a key.
