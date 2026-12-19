# SearchMob — integration direction

Working notes for the SearchMob work (operator direction, 2026-12-15). Verified against the
source on 2026-12-15: `FlintWave/SearchMob` at `e9ee5a4` (upstream), and this repo's
`rikkahub/search/` + `app/.../data/ai/tools/SearchTools.kt` at `e105c69c`.

## DECIDED 2026-12-15 (operator)

- **Shape: vendor it.** SearchMob's engine goes INTO the app and runs in-process — no second
  APK, no patch line, no SearXNG aliasing. The app owns its storage; the served browser page
  and the Glance widget are dropped or re-homed.
- **Order: deprecation cleanup first.** The SearchMob work waits until the deprecation sweep
  (item 5 in `V2-BACKLOG.md`) is finished.
- The page-read capability is fixed **in SearchMob** (an endpoint there, exposed through the
  app's provider), not with an app-side reader.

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

## What the integration gives up, and what it buys

- Gives up: the separate APK, the `apply-compat.sh` patch, the daily searchmob build, and the
  SearXNG shape the app currently borrows.
- Buys: the app's search service becomes SearchMob itself — no protocol translation, no
  `content`→`snippet` alias, no second app to keep installed and updated.

## Still open

- Does the served browser page survive the integration, or does the app's own search UI
  replace it?
- Where does SearchMob's storage land in the app — the app's own DataStore/Room, or
  SearchMob's SQLCipher database kept as-is?
- Which engine/ranking features come first: the plain fan-out, or the full personalization
  (rules, scopes, goggles, learned clicks)?
- The page-read endpoint's shape (and whether it reuses the engine's fetch path or the
  privacy-proxied client the app already has).

## STATUS 2026-12-18, later — extra keyless engines (BUILT in 442)

Operator: add extra free providers not in RikkaHub into SearchMob (Google as the example;
Gemini's list of free APIs considered). Keyless only — still no API keys anywhere. Probed
from the workspace before writing code: google.com search serves a JS-only `enablejs`
shell to non-JS clients (no scrape), brave.com/search 429/captcha, startpage Anubis PoW,
ecosia 403, metager captcha, yep/Qwant Cloudflare/403, swisscows SPA, webcrawler 403,
dogpile 202; **working keyless**: Keenable `/v1/search/public` (200), Parallel Search MCP
`search.parallel.ai/mcp` (initialize → tools/call 200), Google News RSS (200), Hacker
News Algolia JSON (200), Wiby JSON (200). Added as five AIStack adapters in the vendored
module (`org.searchmob.engine.adapters`, each marked "AIStack addition"): `KeenableAdapter`
(POST with X-Keenable-Title, own index, published_at), `ParallelAdapter` (MCP
initialize/initialized/tools-call, excerpts, publish_date), `GoogleNewsAdapter` (RSS,
pubDate RFC-1123; google.com web itself is not scrapable), `HackerNewsAdapter` (Algolia
stories, HN item fallback URL), `WibyAdapter` (small-web JSON). Wiring is the same
`engines` list in `SearchMobService`; all five require no key. You.com's keyless MCP also
answered (SSE, 100/day) but is not added yet.

## STATUS 2026-12-18 — vendored (BUILT in 440)

Built: the 440 build (`aistack/440`, run 50335582928, commit `60c580f`) is green. Its
warnings section carried one fork line from `PageReader` (`doc.body()?.` — jsoup 1.23's
`body()` is non-null), fixed in source; the three vendored `!!` remain. Device behaviour
is not exercised yet.

The engine is IN the app: new Gradle module `rikkahub/searchmob` (namespace
`org.searchmob`) holds the upstream engine core from `FlintWave/SearchMob` at `e9ee5a4` —
`engine/` (adapters, aggregate, bang, date, http, instant, query, rank, sort, summary,
vertical, `MetaSearchResultProvider`, `EngineRegistry`, `Region`, `MediaIntent`) and
`server/SearchResult.kt` + `server/SearchResultProvider.kt` (the provider contract and
`SearchOutcome`). `SearchServiceOptions.SearchMobOptions` (id only — operator,
2026-12-18: free engines only) and `SearchMobService` (in `:search`) wire it into the
app's search path; SearchMob shows in the add-provider list with no config fields. The
three keyed API adapters (Brave, Kagi, Mojeek API) are NOT vendored — only the engines
SearchMob already runs free: DuckDuckGo, Mojeek, Wikipedia, Marginalia, Mwmbl. The only
upstream divergence is the okhttp 5 adaptation: `Response.body` is non-null, so the
three `response.body ?: …` sites drop the elvis.

**Decisions taken for this first slice:** the served browser page, the Glance widget,
the SQLCipher history and SearchMob's encrypted-preference store are NOT ported — the
app's own settings/DataStore carry the config, and the app's own UI is the search UI.
Only the free engines are enabled (DuckDuckGo, Mojeek, Wikipedia, Marginalia, Mwmbl);
no API-key engines, no engine toggles. Sorting is `FRESH_RELEVANT`, vertical `WEB`,
personalization off. Not wired in this slice: personalization/rules/goggles (code
ported, no UI or storage yet), the AI-slop blocklist loader + its assets, the on-device
spell corrector + dictionary assets (the engine runs with `NoopSpellCorrector`), the
Wikipedia summary provider (ported, `summaryFetcher` left null), instant
answers/bangs. The page-read side is `org.searchmob.engine.read.PageReader`, an
AIStack addition in the vendored module (private-address guard, bounded read, jsoup
text extraction), exposed as `scrape_web` through `SearchMobService`.

The retired pieces are gone: `searchmob/` (the patch overlay) and
`.github/workflows/searchmob.yml` (the daily separate-APK build). Update drift note:
upstream SearchMob is not pinned by the app build — the vendored copy is the record of
`e9ee5a4`.

Built 2026-12-18: the 442 build (`aistack/442`, run 50392448211) is green at that tree;
its warnings section is the three vendored `!!` only (the PageReader jsoup warning from
the 440 build is gone). Device runtime for the five new engines is not exercised yet —
they were probed from the workspace only.

## STATUS 2026-12-18 (UTC) — result shaping and length settings (in source, not built)

Operator direction after the 442 device run: the engine pool is right but the output needs
shaping — collapse the repeats Google News produces, let every engine get a slot, use
repeats as a quality signal, and make the two tool lengths settable.

- **Title-key collapse** (`SearchMobService.collapseTitleDuplicates`): the aggregator
  already merges equal URLs (`UrlNormalizer`), but Google News returns an opaque
  `news.google.com/rss/articles/…` redirect URL that never equals the publisher link
  another engine returned (seen on device: the shattered.io Opensky story and its Google
  News copy both in one top 10). Titles are keyed by lowercase letters/digits only (min
  20 chars, so short generic titles do not merge); the best-ranked copy keeps the slot,
  the folded copies' engines are added to it, and a publisher URL replaces a redirect
  URL when the collapse hits one.
- **Per-engine floor** (`SearchMobService.applyEngineFloor`): every engine whose
  `engineStatus` is CONTRIBUTED gets at least one item inside `resultSize` — its
  best-ranked result (a corroborated one preferred) swaps in for the lowest-ranked item
  that is neither corroborated nor the last representative of another engine. **Repeats
  count as quality**: corroborated items (more than one engine row — URL consensus or a
  title collapse) are preferred as an engine's floor pick and never evicted.
- **Log line**: `search: <shown>/<pool> results for "<query>" collapsed=N floored=M
  (engine=STATUS, …)`; the `collapsed=`/`floored=` suffixes appear only when nonzero.
- **Lengths**: `SearchCommonOptions` gains `resultTextLength` (per-result text cap for
  search_web, default 0 = no limit) and `scrapeContentLength` (per-page content cap for
  scrape_web, default 20 000 = the old PageReader constant; 0 = no limit — the 2 MiB
  response read cap still applies). Both are in the Search settings Common Options card
  with a "Characters; 0 = no limit" hint and clamp at 0. `SearchMobService` passes
  `scrapeContentLength` into `PageReader.read(…, maxContentChars)`; `SearchTools` caps
  search item text and scraped content for every provider as well.

Not built yet: the next build verifies it.

## STATUS 2026-12-18 (UTC) — per-engine toggles (in source, not built)

Operator asked for the filtering option: per-engine toggles in the SearchMob provider config.
`SearchServiceOptions.SearchMobOptions` gains `disabledEngines: Set<String> = emptySet()`
(empty = everything on, so existing and new configs behave as before). `SearchMobService`
builds `EngineConfig(adapter.id, enabled = id !in disabledEngines)` for the registry and
refuses to run with every engine off ("All SearchMob engines are switched off; enable at
least one in the SearchMob settings"); `SearchMobService.engineChoices` exposes the ten
id/displayName pairs for the UI. `SettingSearchDetailPage` gets a `SearchMobOptions`
editor: an Engines heading with the description, then one switch row per engine
(displayName left, Switch right). Test Search on the same page goes through the same
options, so toggles are honored there too. The new string is English-only.

## STATUS 2026-12-19 — 451 verified on device (result shaping, lengths, toggles)

The 451 build (`aistack/451`, run 50415653157, commit `7e3efbd`) is green:
BUILD SUCCESSFUL in 7m 41s, 552 actionable tasks: 472 executed, 80 from cache (the
build cache is live; `--build-cache` in the workflow, and the app ships arm64-v8a only
— no ndk abiFilters, the splits include is arm64-v8a with universal off). Warnings:
the three vendored material3 `!!` plus the upstream `app/build.gradle.kts` srcDirs
deprecation, surfaced because the script recompiled.

Device run of 451 through search_web/scrape_web (operator set both length caps to 0
and result size 10):

- `search: 10/36 results for "Opensky 0.8.0 shattered.io" collapsed=1` — the
  shattered.io publisher row and its Google News copy folded into one; Wiby's
  fzakaria.com and the Google News DevClass item appear in the sqlite vacuum top 10
  (`10/53 … collapsed=1 floored=2`), the shape the 442 run lacked. "open source local
  first software" `10/215 … collapsed=1 floored=2`. "hello" `10/333 … collapsed=10
  floored=2` (ten same-title folds — worth a sanity look if a result ever looks like
  it swallowed two pages).
- Engine status on the device network: all ten engines report; the five added in 442
  — keenable, parallel, google-news, hackernews, wiby — are CONTRIBUTED (that closes
  the 442 "device runtime not exercised" item).
- **mojeek never contributed**: EMPTY in all four 451 searches, FAILED in the earlier
  ones; **marginalia FAILED in 3 of 4** 451 searches. duckduckgo EMPTY on one query
  (variance).
- Length caps at 0 = no limit: the Wikipedia SQLite scrape came back complete through
  the footer (>20k chars), snippets uncapped. The non-zero cap path is untested on
  device (same take() code as the old 20 000 constant).

## STATUS 2026-12-19 — Wikipedia summary wired (in source, not built)

The first of the unbuilt SearchMob features (operator: go ahead with them): the `summaryFetcher`
hook `MetaSearchResultProvider` took as null is now `WikiSummaryProvider(httpClient).fetch` —
SearchMob's own two-step OpenSearch + REST summary fetch, entity-like queries only, fail-soft,
running concurrently with the engine fan-out. The outcome's `summary` becomes the app
`SearchResult.answer` as markdown (`**title** — description`, the extract, the URL), which the
search tool UI already renders as an answer card and the model sees in the tool JSON.

## STATUS 2026-12-19 — instant answers and !bangs wired (in source, not built)

Second batch of the unbuilt search features: `SearchMobService.search` now resolves
`InstantAnswers.answer(query)` (calculator, unit conversion, base conversion, percentage —
pure on-device, from the vendored `instant/` package) and `Bangs.resolve(query)` (the
curated `!tag` table from `bang/`, first or last token, exact tag only) before the engine
fan-out. An instant answer short-circuits to `SearchResult(answer = "**expr** = result",
items = [])`; a bang short-circuits to one item whose url is the destination's own search
URL (or its home page with no terms) and whose text names the bang. Both log a
SearchMobService line so Diagnostics shows they fired. All engines off no longer blocks
these two (they run before the check).

## STATUS 2026-12-19 — sort and vertical settings (in source, not built)

Third batch: `SearchMobOptions` gains `sortMode` ("fresh" default, "relevance", "date" —
`SortMode.fromValue`) and `vertical` ("web" default, "news", "forums", "academic" —
`Vertical.fromValue`), which `SearchMobService.searchWithCorrection` now passes instead of
the hardcoded `FRESH_RELEVANT` / `WEB`. The provider page gets two segmented rows (Sort,
Vertical) above the engine toggles. Verticals are a bias, not a hard filter (upstream
contract: engines that honor `site:` are scoped, the rest still contribute); the two
AIStack adapters that declare `supportsSiteOperators = false` (HackerNews, Wiby) now send
`query.unscopedTerms` as that contract says, so a vertical's site: clause doesn't reach
them as literal text. Keenable/Parallel/Google News keep the scoped terms (they claim
site: support).

## STATUS 2026-12-19 — You.com keyless MCP added as the eleventh engine (in source, not built)

Operator-supplied details (Gemini): the ongoing keyless allowance lives only on
`https://api.you.com/mcp/free` (100 queries/day, shared with you-extract); it is stateless
Streamable HTTP (no handshake needed), reply is `application/json` or `text/event-stream`,
payload in `result.structuredContent` with the `result.content[0].text` JSON string as
fallback. Probed from the workspace: `initialize` and `tools/list` answered 200 (SSE;
server You.com 4.3.0), `you-search` input `{query, count(1-100, default 30), freshness,
highlights}`, output `{metadata, results:{web[], news[], knowledge[]}}` — web rows carry
`url, title, description, snippets[], page_age, ...`. Both `you-search` calls then came
back `isError: true` "Rate limited by You.com API" from this egress IP, so the success
path is written from the schema, not a live sample; the device network has to verify.

`YouComAdapter` in the vendored module (marked AIStack addition, id `youcom`, display
"You.com"): one JSON-RPC `tools/call` for `you-search` (count 10, `query.terms`), parses
the JSON or SSE reply, reads `results.web` + `results.news`, snippet from joined
`snippets` or `description`, `page_age` parsed as ISO instant or YYYY-MM-DD, and throws
on `isError`/JSON-RPC error so a rate limit shows as `FAILED` in the engine status.
Registered in SearchMobService's engines list; the settings toggles pick it up from
`engineChoices` automatically.

## STATUS 2026-12-19 — AI-slop blocklist wired (in source, not built)

The data was already on disk: the upstream clone at `/workspace/searchmob-upstream` (e9ee5a4)
carries `app/src/main/assets/blocklist/ai-slop-domains.txt.gz` (~1150 bare domains, 6.4 KB),
`allowlist.txt` (official AI-lab / dev-hub domains subtracted from the list) and `NOTICE`
(both sources CC0-1.0; built by `tools/build-slop-list.py`), plus
`engine/rank/AiSlopBlocklistLoader.kt`. All copied into the `:searchmob` module — no
network.

Wiring: `SearchService.init` now keeps the application context (`appContext`) so
`SearchMobService` can build `AiSlopBlocklistLoader`; `MetaSearchResultProvider` gets
`slopDomains = { slopLoader?.load() ?: emptySet() }` (lazy, the loader caches the set) and
`aiSlopMode = { serviceOptions.aiSlopMode }`. `SearchMobOptions.aiSlopMode` defaults to
"downrank" like upstream, with "hide" and "off"; the provider page gets a segmented row
(AI slop filter: Downrank / Hide / Off). `off` never loads the asset.

## STATUS 2026-12-19 — on-device spell corrector wired (in source, not built)

From the same upstream clone: the dictionary asset `assets/dict/words.txt.gz` (282 KB gz,
~61.5k weighted words, NOTICE: CC BY-SA 4.0 frequency data from hermitdave/FrequencyWords
plus public-domain name lists) and the implementation the vendored module lacked —
`correct/Dictionary.kt`, `Phonetics.kt`, `StringMetrics.kt`, `OnDeviceSpellCorrector.kt`,
`AssetDictionaryLoader.kt` (SpellCorrector.kt was already identical). Phonetics wraps
Apache Commons Codec's DoubleMetaphone, so `commons-codec = 1.23.0` (the same version the
upstream app pins) joins the version catalog and the `:searchmob` module dependencies.

Wiring: `SearchMobService` builds an `AssetDictionaryLoader` from the application context
and an `OnDeviceSpellCorrector(dictionary = { loader?.current() })`, passed to
`MetaSearchResultProvider`'s `corrector`; the first search after process start loads the
dictionary on Dispatchers.IO and caches it (later searches reuse it; no suggestion until
then). The outcome's `didYouMean` and `showingResultsFor` — previously dropped — now go
into `SearchResult.answer` next to the Wikipedia summary ("Showing results for **X**" /
"Did you mean **X**?") and into the SearchMobService Diagnostics line when present.

## STATUS 2026-12-19 — ranking rules, lenses and goggles wired (in source, not built)

Operator: go on the remaining batch. `SearchMobOptions` gains `rankingRules: RankingRules`
(the engine's own `@Serializable` model — domain rules, lenses, activeLens, goggles) and
`SearchMobService` passes `rankingRules = { serviceOptions.rankingRules }` to
`MetaSearchResultProvider`. `:search` now exposes `:searchmob` as `api` so the app UI can
use the engine's types (`DEFAULT_SAMPLE_LENSES`, `Goggles`, `RankRule`).

The SearchMob provider page gets three more controls after the engine toggles:
- **Lens**: FilterChips — None plus the five `DEFAULT_SAMPLE_LENSES` ("Academic & research",
  "Developer docs", "Recipes & cooking", "Reference & learning", "Less clutter"); picking
  one upserts it into `rankingRules.lenses` and sets `activeLens`, None clears it.
- **Domain rules**: a domain field + Pin / Raise / Lower / Block buttons (input normalized:
  lowercase, no scheme, no www., no path); existing rules list as `domain — rule` rows with
  a delete button (rule removed → back to normal).
- **Goggles**: a paste field + Apply, parsed with the vendored `Goggles.parse`
  (`$boost`/`$downrank`/`$discard` with `site=`), appended to `rankingRules.goggles`; Clear
  and a count row when non-empty.

NOT built: the learned-click personalization model (`Personalizer.reorder` /
`personalize = false` stays off) — the app has no click signal on search_web results to
learn from.
