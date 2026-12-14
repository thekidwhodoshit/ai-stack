#!/usr/bin/env bash
# Applies the SearXNG compatibility patch to a SearchMob checkout.
#
# Two edits, each asserted. The assertion is the point: a substitution that
# silently stops matching would produce a green build of an unpatched app,
# which fails later in RikkaHub as "Field 'content' is required" and reads
# like a SearchMob bug rather than a patch that did not apply.
#
# Usage: apply-compat.sh [path-to-checkout]
set -euo pipefail

root="${1:-.}"
result="$root/app/src/main/java/org/searchmob/server/SearchResult.kt"
server="$root/app/src/main/java/org/searchmob/server/SearchServer.kt"

fail() { echo "::error::$*"; exit 1; }

[ -f "$result" ] || fail "missing $result"
[ -f "$server" ] || fail "missing $server"

# 1. SearchResult gains `content`, mirroring `snippet`, because RikkaHub's
#    SearXNG client requires that key name and ignores anything else.
#    The pattern tolerates the declaration with or without its `= ""` default.
sed -i -E 's|^([[:space:]]*val snippet: String( = "")?,)|\1\n    val content: String = snippet,|' "$result"
grep -q 'val content: String = snippet' "$result" || fail "SearchResult.kt: content field NOT applied"

# 2. The server writes JSON through ContentNegotiation, whose default Json
#    instance may omit properties that equal their default - which `content`
#    always does. Setting encodeDefaults explicitly makes the field appear on
#    the wire regardless of what that default is. Harmless if already true.
sed -i 's|install(ContentNegotiation) { json() }|install(ContentNegotiation) { json(kotlinx.serialization.json.Json { encodeDefaults = true }) }|' "$server"
grep -q 'encodeDefaults = true' "$server" || fail "SearchServer.kt: encodeDefaults NOT applied"

echo "patch applied:"
git -C "$root" --no-pager diff --stat
