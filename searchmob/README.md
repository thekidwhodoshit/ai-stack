# searchmob — the SearchMob patch line

A one-shot patch overlay for [FlintWave/SearchMob](https://github.com/FlintWave/SearchMob),
applied at build time by `apply-compat.sh` and published by
`.github/workflows/searchmob.yml`.

## What the change does

RikkaHub's SearXNG provider requests `<base>/search?q=<q>&format=json` and parses exactly
`{"results":[{"url","title","content"}]}`. SearchMob serves JSON at `/api/search` with
`{"title","url","snippet","engine","publishedMillis"}` — the patch renames `snippet` to
`content` so the two speak the same shape. Point RikkaHub's SearXNG URL at
`http://127.0.0.1:8787/api` and it works.

The patch belongs in the APK and not in RikkaHub: rebuilding RikkaHub produces an APK
with a different signature, which Android refuses to install over the official app.

## Build

`searchmob.yml` runs daily, resolves the newest upstream release tag, and exits
immediately if this repo already has a release for it. Otherwise it checks out
`FlintWave/SearchMob` at the pinned commit, applies `apply-compat.sh`, builds
`assembleDebug`, and publishes the APK, the patched source archive, and `SHA256SUMS`.

The patch is asserted: `apply-compat.sh` exits non-zero if either substitution stops
matching, because a silent miss would ship an unpatched APK that fails later with
`Field 'content' is required` and reads like a SearchMob bug.

## Planned changes

None currently.
