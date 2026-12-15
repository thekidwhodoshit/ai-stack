# SearchMob — integration direction

Working notes for the SearchMob work (operator direction, 2026-12-15). Verified against the
source on 2026-12-15: `FlintWave/SearchMob` at `e9ee5a4` (upstream), and this repo's
`rikkahub/search/` + `app/.../data/ai/tools/SearchTools.kt` at `e105c69c`.

## The situation today

- The app talks to SearchMob **through the SearXNG provider**, pointed at
  `http://127.0.0.1:8787/api`. That works because `searchmob/apply-compat.sh` patches
  SearchMob to rename `snippet` → `content` so RikkaHub's SearXNG client (which wants
  `{"results":[{url,title,content}]}`) accepts the response.
- SearchMob is a **separate patched APK** on the device, built by the daily
  `.github/workflows/searchmob.yml` cron. It is the only remaining `apply-compat.sh` in
  the repo — the rest of the patch era was retired when upstream rikkahub was vendored.
- `SearXNGService.scrapingParameters()` returns `null` and its `scrape()` fails with
  "Scraping is not supported for SearXNG", so `SearchTools.kt` **never registers
  `scrape_web`** with that service selected — while the `search_web` description tells
  the model to "use scrape_web to verify the most relevant source". The model is pointed
  at a tool that does not exist. (RikkaHub's own service does not scrape either; Tavily,
  Exa, Jina, Firecrawl and Custom JS do.)

## What an app-side reader was, and why it was reverted

An app-side `PageScraper` (fetch + jsoup, private-address guard) was committed as
`927ed395` and reverted by `f7db4fb8` + `e105c69c` at the operator's direction: the
capability belongs in SearchMob, the way RikkaHub's own search service does it, and
SearchMob is to be integrated into the app directly instead. The history keeps the
commit, so it is re-appliable in one push if that route changes.

## SearchMob's shape (what integrating means)

Upstream SearchMob is an **Android application module**, not a library:

- Ktor CIO server with kotlinx.html pages, served on loopback (8787), network mode opt-in
- engine fan-out (`SearchResultProvider`), ranking rules, lenses/scopes, goggles,
  personalization (learned click model), instant answers, Wikipedia summary + thumbnail proxy
- Room + SQLCipher + Argon2id + biometric for its own preferences/history
- a Glance home-screen widget, its own Compose settings/app UI, and a served browser page
- the served pages read the **app's own** `R.string` resources and use `Context` for
  localization — that coupling matters if the code moves into another app

So the port splits cleanly in two:

- **Engine half (the valuable part):** provider, ranking, scopes, goggles, personalization,
  instant answers, the search API shape. Portable as a library module.
- **Shell half (droppable when the app hosts it):** the served browser page, the widget, the
  standalone app UI, its own storage/keystore. RikkaHub already runs its own embedded Ktor
  server for the web UI (`:web`), so a second server would need port handling.

## Two readings of "integrate SearchMob directly into RikkaHub"

- **(A) Native provider, no vendoring:** add a first-class `SearchMob` service type in
  `rikkahub/search` that speaks SearchMob's API directly (no SearXNG aliasing), so the
  `content`→`snippet` patch can retire and the app stops depending on the SearXNG shape.
  Small, keeps SearchMob a separate APK.
- **(B) Vendor the engine, run it in-process:** bring SearchMob's engine half into the app
  as a module and call it directly — no loopback server, no second APK, no patch line. The
  app owns its storage; the served browser page and the widget are dropped or re-homed.
  This is the "huge one".

(A) is a step toward (B); (B) subsumes it.

## The scrape capability (operator direction: fix it in SearchMob)

Add a page-read capability to SearchMob — an endpoint that fetches a URL and returns its
readable text (it already depends on jsoup and okhttp) — and expose it through the app's
provider the way Tavily/Jina do, so `scrape_web` exists for the SearchMob service. The
app-side reader stays out of it.

## Open decisions

- (A), (B), or (A) then (B)?
- Does the served browser page survive the integration, or does the app's own search UI
  replace it?
- Where does SearchMob's storage land in the app — the app's own DataStore/Room, or
  SearchMob's SQLCipher database kept as-is?
- Which engine/ranking features come first: the plain fan-out, or the full personalization
  (rules, scopes, goggles, learned clicks)?
