# Deprecation notes — recipes for what is left

Working notes for the remaining deprecation cleanup, verified against the androidx source
and the app's own compiling code (material3 1.5.0 / compose foundation as pinned in
`gradle/libs.versions.toml`). The tracker lives in `V2-BACKLOG.md` item 5;
this file holds the per-category recipe so the next pass does not re-derive it.

**State (2026-12-17):** the 390 build (`aistack/202afa0`, run 50001923070) is GREEN and
published — versionCode 390, versionName `3.4.0-202afa0`. Its warnings section is the
complete list, and it carries THREE lines, all of them the vendored material-color-utilities
`!!` — upstream code the operator's rule leaves alone. Every warning this fork owns is
closed: the noise bucket, the twelve platform deprecations, the mDNS `allNetworks`
(suppressed, with the reason recorded in the source), the four unnecessary safe calls the
error contract introduced, and the six ai tool-part deprecations (the legacy read path
keeps the classes and loses the references). The list is now only what we do not touch.
The deprecation work is done; what the next passes are about is behaviour, not warnings.
*(2026-12-27: the vendored-code rule this paragraph leans on was dropped — the three
material3 `!!` are open work now, see the State note below.)*

**State (2026-12-25):** the warnings collector now reads `assemble.log` and `tests.log` and
prints a line present in both once (the same source compiled twice; 7532a7c). Since the
tests step compiles the workspace test sources, the section holds nine lines, all vendored
upstream code: the material3 `srcDir` deprecation + three `!!` in ColorSpec2025.kt,
`RootfsPatcher.kt:148` (from the 3.4.1 sync), and four `runCatching` lines in the vendored
3.4.0 workspace tests (SshJumpHostTest.kt:175/184, SshWorkspaceBackendTest.kt:382/429). The
620 build (run 51723200992) is green with exactly those nine; nothing fork-owned is in it.
The 625 build (run 51795220679, commit 99128b2; the Diagnostics Logs/Profiler tab split)
is green with the same nine lines — the page change added no warnings.

**State (2026-12-27):** the operator dropped the "vendored upstream code does not
diverge" rule — RikkaHub was already someone else's code when it was vendored, so the
whole tree is ours to change. Operator: "Remove the rule that is vendored code. And we
touch everything." Nothing is left alone for being vendored; what the old rule held
back is ordinary open work in "What is left" below (the three `!!` in ColorSpec2025.kt,
and `cleanupToolOutputs` in WORKSPACE-DESIGN.md). A patch to the material3 dir has to
be re-applied at the next vendor sync: its README says `kotlin/` is overwritten
wholesale from the upstream commit.

**State (2026-12-27, build 649):** the 649 build (`aistack/649`, run 52071343435, commit
`50e4e98`) is GREEN and published — the first build whose tests step runs
`:workspace:testDebugUnitTest :ai:testDebugUnitTest :app:testGithubDebugUnitTest` to
completion (assemble 7m 25s, tests 1m 57s; the app suite that failed one assertion in 648
— the `search_common` golden, 564 tests / 1 failed — is clean). The warnings section now
has sixteen lines, all in files the fork does not own originally: the three material3
`!!` above (open work since the rule drop), and thirteen from the first compilation of
the ai and app unit-test sources: `ai/src/test/.../MessageNoticeTest.kt:25:35`
(`toSortedMessageParts()` deprecated, "Only use for migration"), eleven
`Unused return value of 'getOrThrow'` in
`app/src/test/.../RemoteFileStoreTest.kt` (65/77/86/95/99/103/121/125/178/183/187), and
`app/src/test/.../SurrogateUtilsTest.kt:37:25` (`Unused return value of
'decodeFromString'`). None of the thirteen is fixed yet. The nine lines of the 12-25 list
(the material3
`srcDir` deprecation, `RootfsPatcher.kt:148`, the four workspace-test `runCatching`
lines) are not in this section because those tasks came from the build cache
(`:workspace:compileDebugUnitTestKotlin` and `:workspace:testDebugUnitTest` were
FROM-CACHE; the script compile was cached too), not because they were fixed — expect
them back when those tasks recompile.

**State (2026-12-27, build 654):** the 654 build (`aistack/654`, run 52078055319, commit
`2cbc113`) is GREEN and published — assemble 7m 10s, tests 1m 45s. Its warnings section
holds thirteen lines: the three ColorSpec2025.kt `!!` are gone (the fix in `2cbc113`;
`:material3:compileReleaseKotlin` and `:material3:compileDebugKotlin` both compiled
fresh), and the thirteen are the test-source lines 649 first showed —
`ai/src/test/.../MessageNoticeTest.kt:25:35` (`toSortedMessageParts()` deprecated),
the eleven `Unused return value of 'getOrThrow'` in
`app/src/test/.../RemoteFileStoreTest.kt` (65/77/86/95/99/103/121/125/178/183/187), and
`app/src/test/.../SurrogateUtilsTest.kt:37:25` (`decodeFromString`). The 12-25 list
(the material3 `srcDir` deprecation, `RootfsPatcher.kt:148`, the four workspace-test
`runCatching` lines) is still absent for the cache reason the 649 state names.

**State (2026-12-27, build 656):** the 656 build (`aistack/656`, run 52080317552, commit
`d7f7b82`) is GREEN and published — assemble 12m 29s, tests 3m 3s — and its warnings
section is `(none)`. The thirteen test-source lines are gone: `:ai:compileDebugUnitTestKotlin`
and `:app:compileGithubDebugUnitTestKotlin` compiled fresh and both suites pass. The fixes
in `d7f7b82`: `@Suppress("DEPRECATION")` on the legacy-ordering test in MessageNoticeTest
(it calls the migration-only `toSortedMessageParts()`), `.let { }` on the eleven discarded
`getOrThrow()` chains in RemoteFileStoreTest, and `.let { }` on the `assertThrows` lambda's
`decodeFromString` in SurrogateUtilsTest. `:material3:compileReleaseKotlin` and
`:material3:compileDebugKotlin` compiled fresh too — the ColorSpec2025 `!!` stay gone. The
12-25 list (the material3 `srcDir` deprecation, `RootfsPatcher.kt:148`, the four
workspace-test `runCatching` lines) is absent because `:workspace:compileDebugKotlin`,
`:workspace:compileDebugUnitTestKotlin` and the script compile came from the build cache:
not recompiled, not fixed — open work now that the vendored-code rule is gone.

**State (2026-12-27, build 658):** the 658 build (`aistack/658`, run 52083629287, commit
`2a873dc`) is GREEN and published — assemble 10m 13s, tests 2m 39s — and its warnings
section is `(none)`. The 12-25 list is gone with its tasks recompiled fresh:
`:workspace:compileDebugKotlin`, `:workspace:compileDebugUnitTestKotlin`,
`:workspace:testDebugUnitTest`, `:material3:compileReleaseKotlin` and
`:material3:compileDebugKotlin` all ran without FROM-CACHE, the configuration cache was
recalculated after the `material3/build.gradle.kts` edit, and `:ai:testDebugUnitTest` /
`:app:testGithubDebugUnitTest` pass. Nothing is left in the warnings list.

**State (2027-01-02, build 748):** the 748 build (`aistack/748`, run 53147741003, commit
`e210042`) is GREEN and published, and its warnings section is back: 29 distinct `w:`
lines, the identical list every successful build has published since the 729 run (`40d2df3`
through 743 `7fa4374` to 748 `39c65f4` on origin/logs) — nothing here is new code from 748.
None of it comes from the chroot removal or any deliberate post-sync work; every line
came in with the 3.5.0 vendor sync, except the one ListItem — a `1c2f7b0` conflict
repair that restored upstream's old shape. Three groups:

- **13 `TimeZone.currentSystemDefault()` + 6 deprecated `LocalDateTime.toInstant`
  overloads** ("Explicitly pass a TransitionHandler"), all in files untouched since the
  fork point: `MemoryConsolidator.kt` 371/375/388/390, `TemplateTransformer.kt` 26/31,
  `ThinkTagTransformer.kt` 68, `TimeReminderTransformer.kt` 35/41/47,
  `ChatboxImporter.kt` 697, `DeepSeekImporter.kt` 169, `HighlightCodeBlock.kt` 409,
  `Markdown.kt` 414, `DebugVM.kt` 122/128/152/185 (12 of the 13; the ai-module uses do
  not warn). The trigger is the pin bump the deliberate 3.5.0 sync made in `4c04753`:
  kotlinx-datetime 0.8.0 → 0.9.1 (`gradle/libs.versions.toml:32`), where these
  deprecations exist. The unit lesson applies before writing anything: read the pinned
  0.9.1 API — what `TimeZoneContext.System.currentTimeZone` returns and what
  `TransitionHandler` is for — not the kotlinx main branch; the replacement may change
  type and unit at once.
- **9 unused-result / unused-expression lines:**
  `workspace/.../sandbox/E2bEnvd.kt` 200/204/314 and `sandbox/SandboxShell.kt`
  143/144/162 (vendored 3.5.0 new files, `4c04753`), `data/files/DocumentReader.kt`
  83/91 (same sync), and `ui/pages/extensions/workspace/WorkspaceDetailPage.kt:333`
  (`731d9b3`, the chroot removal). Recipe as for the earlier `runCatching` buckets: end
  the chain in `.let { }` when the discarded value is meaningful.
- **1 deprecated `ListItem`** at `ui/components/ai/WorkspaceSelectSheet.kt:174`, restored
  verbatim in `1c2f7b0` when the 713 conflict fix put the headline row back. Same recipe
  as the 8-site ListItem bucket already closed here (trailing `content` lambda); re-check
  at the next vendor sync as long as upstream still writes the old shape.

So "nothing is left in the warnings list" (the 658 state above) stays true of the work
this file closed, and is false as a description of the current tree — the 29 are the
open list, and they are inputs to item 5's tracker in `V2-BACKLOG.md`, not new work
categories.

The 752 build (`aistack/752`, run 53224845518, commit `f994f15`, the CRAG confidence
gate) publishes the same 29 lines, unchanged — the gate adds none and closes none.

**State (2027-01-02, build 755): CLOSED and verified** — the 755 build (`aistack/755`,
run 53232276267, commit `5785706`) is GREEN and published, and its warnings section is
`(none)`, the first empty section since the 658 state above. The 29 were closed in
`353f3d4` (the 754 run is GREEN at assemble 11m 23s and in tests, published
`aistack/754`): `TimeZone.currentSystemDefault()` → `TimeZoneContext.System
.currentTimeZone()` at 18 sites (a pure rename per the pinned 0.9.1 sources —
`commonMain/TimeZone.kt:220-225`'s ReplaceWith agrees), `LocalDateTime.toInstant(tz)` →
`toInstant(tz, TransitionHandler.USE_OFFSET_BEFORE)` at 7 (the library's own pre-0.9
default and its ReplaceWith; same `kotlin.time.Instant`), the nine unused-result chains
ending in `.let { }` per the 658 recipe, and WorkspaceSelectSheet's `ListItem` moved to
the content-lambda overload (CardGroup.kt:294 is the in-tree example). The list hid
things twice more: five `currentSystemDefault` sites in the ai module never appeared in
any warnings section because those compiles were cached (fixed in the same pass — a site
missing from the log is not a closed site), and the fresh-again `:ai:testDebugUnitTest`
compile in 754 surfaced one line the list never carried — `SseFailureTest.kt:91`'s
trailing-`Unit` while body — closed in `5785706`, and confirmed gone by 755's `(none)`.
Item 5's tracker is empty again; what opens next is behaviour, not warnings.

## What is already done

- **Slider** (10 sites) → `Slider(state = …, onValueChange = { state.value = it; … })`.
  `rememberSliderState(value, steps, trackRange)`; the callback MUST write
  `state.value` itself or the thumb does not move.
- **ListItem** (8 sites) → headline became a trailing `content` lambda.
- **Bottom sheets** (2 sites) → `rememberBottomSheetState(initialValue = SheetValue.Hidden,
  enabledValues = setOf(Hidden, Expanded))` — the `enabledValues` set is what keeps a
  sheet from parking half-open (`skipPartiallyExpanded` used to do that).
- **Clipboard** (2 sites) → `LocalClipboard.current` + suspend
  `setClipEntry(ClipEntry(ClipData.newPlainText(label, text)))` on an existing scope.
- **Password fields** (8 of 8 sites) → `OutlinedSecureTextField` for the single-line
  secrets, the state-based `OutlinedTextField` with a masking `OutputTransformation`
  for the two multi-line ones — see Route A and Route B below.
  Compile-verified: the 290 build (ProviderConfigure, TTSProviderConfigure); the 316
  build compiles the whole app, so the other six are verified there too.
- **BasicTextField** (2 sites) → the state-based overload, compile-verified in the 297
  build.
- **Redundant casts / downcast / safe call / `!!`** → MigrationUtils.kt:85,
  QuotaQueryOption.kt:176, SettingsExt.kt:65, ChatMessageReasoning.kt:234.
- **Migration_11_12.kt:74** → the clock item's bind array names its type argument, so
  the reified intersection is gone.
- **The ai module's providers** (16 sites in 4 files) → unnecessary safe calls on a
  non-null `ResponseBody` (okhttp 5) and one redundant `toString()`.
- **The noise bucket** → closed and verified against the 354 build's complete list.

## Password fields — two routes, depending on the field

The deprecated things are the TYPES: `VisualTransformation` and
`PasswordVisualTransformation`. material3 1.5.0 ships `OutlinedSecureTextField`
(`androidx.compose.material3`), the outlined twin of `OutlinedTextField`, so the
outline, label cutout, error color, shape and trailing-icon slot all survive.

### Route A — single-line secrets: `OutlinedSecureTextField` (proven, 7 sites)

```kotlin
var passwordVisible by remember { mutableStateOf(false) }
val secretState = rememberTextFieldState(initialText = config.secretAccessKey)
LaunchedEffect(secretState.text) {
    val text = secretState.text.toString()
    if (text != config.secretAccessKey) {
        onUpdate(config.copy(secretAccessKey = text.trim()))
    }
}
OutlinedSecureTextField(
    state = secretState,
    textObfuscationMode = if (passwordVisible) TextObfuscationMode.Visible else TextObfuscationMode.Hidden,
    trailingIcon = { /* the reveal toggle, unchanged */ },
    // label / isError / shape / colors / modifier carry over as-is
)
```

- `TextObfuscationMode.Hidden` replaces `PasswordVisualTransformation()`; `.Visible`
  replaces `VisualTransformation.None`. `.System` (the default) honours the OS "show
  passwords" setting — `Hidden` is exact parity with the old always-masked field.
- The secure field is **single-line by construction** — the old `singleLine = true`
  goes away, and a multi-line secret CANNOT use this route.
- The field owns its text now, so the value is pushed out through `LaunchedEffect` on
  `state.text` instead of `onValueChange`. Trimmed on the way out, exactly as the old
  `onValueChange` did.
- `rememberTextFieldState(initialText = …)` only seeds the field on first composition —
  an external change to the setting does not re-seed the field. Fine for settings forms.

### Route B — multi-line secrets (2 sites, shipped and compile-verified in 290)

**What is verified (2026-12-15, against the pinned material3 1.5.0):**

- material3 1.5.0's state-based `OutlinedTextField` takes
  `outputTransformation: OutputTransformation?` — the parameter exists in the version
  the app pins. Evidence: androidx/androidx commit `524f4731` (2026-08-30) already
  carries it, and that commit is older than the 1.5.0-beta01 API snapshot (`1bb9580f`,
  2026-09-24), so 1.5.0 stable (2026-11-18) has it too. The 290 build confirms it:
  the field compiles and the deprecation warnings are gone.
- `androidx-main` is NOT the pinned version. On main the value-based overloads are
  deprecated (commit `aca5b7ea`, 2026-10-05); the pinned 1.5.0's are not — the app's
  own build log shows no deprecation warning at any of its value-based
  `OutlinedTextField` call sites. Read the pinned API, not main, before writing code.
- `OutlinedSecureTextField` cannot serve this route: foundation's `BasicSecureTextField`
  hardcodes `lineLimits = TextFieldLineLimits.SingleLine`, so the secure field is
  single-line by construction.
- `TextFieldLineLimits.MultiLine(minHeightInLines, maxHeightInLines)` is the
  multi-line form.
- `OutputTransformation` is a `fun interface` with `TextFieldBuffer.transformOutput()`;
  `TextFieldBuffer.length` and `TextFieldBuffer.replace(start, end, text)` are public.

**The recipe that shipped (ProviderConfigure.kt):**

```kotlin
val mask = remember(visible) {
    if (visible) {
        null
    } else {
        object : OutputTransformation {
            override fun TextFieldBuffer.transformOutput() {
                replace(0, length, "\u2022".repeat(length))
            }
        }
    }
}
OutlinedTextField(
    state = secretState,
    lineLimits = TextFieldLineLimits.MultiLine(
        minHeightInLines = minLines,
        maxHeightInLines = maxLines,
    ),
    outputTransformation = mask,
    trailingIcon = { /* the reveal toggle, unchanged */ },
)
```

- A NEW transformation instance per visibility state: foundation keys the transformed
  text on the transformation, so the reveal toggle re-masks the field immediately. The
  secure field does the same with `textObfuscationMode` — foundation builds its
  obfuscation `OutputTransformation` with `remember(textObfuscationMode, …)` — which is
  why that reveal toggle works.
- The mask is purely representational; the stored text is untouched. It replaces every
  character with a bullet, exactly like the old `PasswordVisualTransformation`, so a
  masked PEM still collapses to one line of bullets inside a 3-6 line field.
- The field owns its text now: the value is pushed out through
  `LaunchedEffect(state.text)`, and a value that changes from outside the field (the
  imported service-account JSON) is pushed back in with
  `state.setTextAndPlaceCursorAtEnd(value)` — otherwise the field would keep showing
  the old secret while the setting behind it changed.
- The field keeps the DEFAULT keyboard, as the old masked field did. The password IME
  belongs to the secure field's single-line route; a multi-line PEM must not take
  `KeyboardType.Password`, because that is the keyboard that has no newline key.
- `setTextAndPlaceCursorAtEnd` is an extension function: it needs
  `import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd`.

### Clearing a field programmatically

`setTextAndPlaceCursorAtEnd` EXISTS in the pinned compose version — it is an
**extension function**, so it needs
`import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd`. (A red
build once blamed a missing method; the method was there, the import was not.)

```kotlin
state.setTextAndPlaceCursorAtEnd("")
```

If the import is not wanted, the working alternative is to re-create the state:

```kotlin
var passwordEpoch by remember { mutableStateOf(0) }
val secretState = key(passwordEpoch) { rememberTextFieldState(initialText = draft) }
// Reset:
passwordEpoch++
draft = ""
```

Both writes land in one recomposition, so the re-created field seeds from the cleared
draft.

### Remaining sites (file:line from the 271 build log)

- `ui/components/ui/S3ConfigItems.kt:58` — DONE (271)
- `ui/pages/backup/tabs/WebDavTab.kt:137` — DONE (271)
- `ui/pages/setting/SettingPreferencesNetworkPage.kt:214/216` — DONE (271)
- `ui/pages/setting/SettingWebPage.kt:290/292` — DONE (271)
- `ui/pages/extensions/workspace/WorkspaceSshEditorPage.kt:481` — DONE (compiled in 316)
- `ui/pages/setting/SettingMcpDetailPage.kt:579` — DONE (compiled in 316)
- `ui/pages/setting/components/ProviderConfigure.kt:276` — DONE (Route B, compile-verified
  in the 290 build): one shared helper `textFieldItem(secret = true)` renders BOTH the
  API key (`maxLines = 3`) and the service-account private key (`minLines = 3, maxLines
  = 6`, a PEM) — both are multi-line, so `OutlinedSecureTextField` cannot replace them
- `ui/pages/setting/components/TTSProviderConfigure.kt:1276` — DONE (Route A, compile-
  verified in the 290 build): the field's shape was checked first and it is
  `singleLine = true`, so the secure field fits it exactly — the note's guess of
  "likely Route B" was wrong

What matters in a change here: the mask on load, the reveal toggle, the error colour.
The two Route B fields keep the default keyboard (see above), so the password IME is
the secure field's route only.

## BasicTextField → TextFieldState (2 sites) — compile-verified in the 297 build

`ui/components/ai/CompressContextDialog.kt:89` and `ui/pages/chat/ChatListPreview.kt:301`
used foundation's value-based `BasicTextField`. The state-based overload changes how input
is filtered and observed, so each site needed reading, not a find-and-replace:

- input filtering moves to `InputTransformation`
- `visualTransformation` → `OutputTransformation`
- `singleLine` / `maxLines` / `minLines` → `TextFieldLineLimits`
- `decorationBox` → `TextFieldDecorator`
- `keyboardActions` → `KeyboardActionHandler`
- observe changes with `snapshotFlow { state.text }`, not `onValueChange`

**What the state-based overload actually looks like** (foundation, verified against the
pinned version on 2026-12-15): the parameters are `state`, `lineLimits`,
`inputTransformation`, `outputTransformation`, `decorator` (a `TextFieldDecorator?`, not
the old `decorationBox`), `onKeyboardAction` (not `keyboardActions`), `scrollState`,
`readOnly`, `textStyle`, `keyboardOptions`, `cursorBrush`, `interactionSource`,
`onTextLayout`. `BasicSecureTextField` calls the overload with the full list, so that
call is the cheapest reference — no need to read foundation's `BasicTextField.kt`.

**The recipe that shipped:**

- The field owns its text: the value is pushed out through
  `LaunchedEffect(state.text)`, and a value changed from outside the field is pushed
  back in with `state.setTextAndPlaceCursorAtEnd(value)`. The search bar's clear button
  needs that, or the field would keep showing the old text while the parent's value is
  empty.
- The old `onValueChange` filter becomes an `InputTransformation`, written as an object
  expression:
  `object : InputTransformation { override fun TextFieldBuffer.transformInput() { … } }`.
  **Do not** call the `byValue` helper as `InputTransformation.byValue { … }`: `byValue`
  is a TOP-LEVEL extension function in `androidx.compose.foundation.text.input`, not a
  member of the interface, so the call needs its own import
  (`import androidx.compose.foundation.text.input.byValue`). Without it the compiler
  says "Unresolved reference 'byValue'" and then cannot type the lambda's parameters
  — that is exactly what the 295 build did.
- Inside the transformation the buffer holds the PROPOSED text (the current text with
  the edit applied). Rewrite it only when the filter actually changed something: a
  replacement always moves the caret, because the change tracker adjusts the
  selection. So: `replace(0, length, normalized)` followed by
  `placeCursorBeforeCharAt(length)` when it changed, and nothing at all when it did
  not — otherwise every keystroke would throw the caret to the front of the field.
- A programmatic write SKIPS the transformation — the counter's +/- buttons write into
  the state directly and do not have to re-normalize the text.
- `TextFieldLineLimits.SingleLine` replaces `singleLine = true`.
- Neither site had a `visualTransformation` or a `keyboardActions`, so there was no
  `OutputTransformation` or `KeyboardActionHandler` to write.

## Two file-level facts worth keeping

**The OAuth callback page's HTML escaping** (`oauth/OAuthLoopbackCallbackServer.kt`):
each entity is assembled from an ampersand and the entity body separately
(`"&" + "#38;"`). A literal ampersand followed by the entity name can be decoded before
it reaches the file — whatever touches the source can decode that pair back into a
bare ampersand on the way in, which would silently leave `escapeHtml` a no-op. The
numeric entities are equivalent to the named ones and cannot be lost that way. `&` is
escaped first, then `<`, `>`, `"` and `'`.

**The state-based BasicTextField** is not a find-and-replace of the value-based one: the
filter moves into an `InputTransformation`, the value is observed through the field
state (`LaunchedEffect(state.text)`), and a value changed from outside the field must be
pushed back with `state.setTextAndPlaceCursorAtEnd(value)` — otherwise the field keeps
showing the old text while the parent's value has changed. `decorator` replaces
`decorationBox` and `onKeyboardAction` replaces `keyboardActions`.

## The noise bucket (not deprecations, same log) — CLOSED and verified

**The rule the unused-result inspection follows:** it flags a discarded expression whose
value is meaningful. A `Result`-typed expression is flagged, and so is the unwrapped
value of a chain that ends in `getOrNull()` — **`getOrNull()` does not silence the
inspection, it only moves the warning onto the getOrNull call.** The 338 build says so
twice: GestureIndicator.kt:72 and OAuthLoopbackCallbackServer.kt:142, both chains whose
block returns Unit. The fix is the same in both cases: end the chain in `let { }`, which
makes the expression Unit and says in the source that the value is dropped on purpose.

A chain that has to PROPAGATE a failure keeps its `getOrThrow()` and gains a `let`
after it — RootfsInstaller.kt:214 is the example: a hard link that cannot be made must
fail the install, so the throw stays and only the discarded value is made explicit.

**The build log is truncated — a missing site is not a closed site.** The workflow
published only the last 400 lines of the assemble step (`tail -n 400`), so a module whose
Kotlin compile ran early fell outside the window: the 316 log looked as if it had no
oauth warning, and the 338 log did not show the `:workspace` module at all. Both modules
had sites. The workflow now publishes a `warnings` section — every `w:` line of the
assemble log, one per line — so the work order is complete and a site missing from the
log can no longer be mistaken for a closed one.

**The per-category fixes (all in source; the 354 build's list is the check):**

- unused `runCatching` / `getOrThrow` / `fold` results → the chain ends in `let { }`:
  RikkaHubApp:198, CalendarTool:433-436, ScreenTimeTool:271-274,
  FilesManager:379, MediaCreationFiles:129, S3Sync:28, WebDavSync:28,
  ChatMessageEditedFiles:86/175, MaterialMarkdown:210, SshTerminalTransport:88,
  WorkspaceDetailPage:303, WorkspaceDetailVM:94, WorkspaceStorageMountCard:308,
  WorkspaceVM:27/33, VideoPlayerDialog:114, WorkspaceCompletionProvider:165 (the fold),
  RequestLog:39.
- the two `getOrNull` chains the 316 log could not show → the chain ends in `let { }`:
  GestureIndicator:72 (the overlay removal — the 70514d3c commit changed it to
  `.getOrNull()`, which moved the warning instead of ending it) and
  OAuthLoopbackCallbackServer.kt:142 (the stop-server chain).
- the four `:workspace` chains the 341 build showed → the chain ends in `let { }`:
  RootfsInstaller.kt:214 (the hard-link chain keeps its getOrThrow — a link that cannot
  be made must fail the install), SshConnection.kt:115 (the stdin close), :203 (the kill
  signal) and SshConnectionPool.kt:43 (the idle sweep).
- the common cache's chains → the chain ends in `let { }`: LruCache.kt:41/64/103,
  PerKeyFileCacheStore.kt:41/47.
- the speech module's chains → the chain ends in `let { }`, and the safe calls on the
  non-null `ResponseBody` go away: DashScopeASRController.kt:139/155/356/357,
  DeepSeekASRController.kt:190/191/271/272, MiMoASRController.kt:257/298/299,
  OpenAIRealtimeASRController.kt:161/353/354, StepASRController.kt:436/437,
  VolcengineASRController.kt:138/248/249, ElevenLabsTTSProvider.kt:53,
  FishAudioTTSProvider.kt:61, GroqTTSProvider.kt:52, StepTTSProvider.kt:79/86,
  SystemTTSProvider.kt:112 (the TTS instance is assigned before the cancellation handler
  runs) and XAITTSProvider.kt:50.
- the redundant `else` in an exhaustive `when` → ai/util/ErrorParser.kt:46 and
  common/http/JsonExpression.kt:359: `JsonElement` is sealed (JsonObject, JsonArray,
  JsonPrimitive), so the else branch was unreachable code.
- the annotation the PDF extractor swallows → document/pdf/PdfTextExtractor.kt:85: an
  annotation that cannot be drawn must not break the page extraction.
- the platform's deprecated one-argument `onError` → speech SystemTTSProvider.kt:79: the
  override stays, with `@Suppress("OVERRIDE_DEPRECATION")`.
- `!!` on non-null receivers → WebDavClient:377/381 (`currentHref` is smart-cast by the
  `!= null` check).
- unnecessary safe calls → FilesPicker:272 (`showCwd` carries the null check, so
  `boundWorkspace` is non-null there).
- unnecessary safe calls in the ai module's stream failure bodies — the error contract
  passed `response?.code` into `parseErrorDetail`, but inside
  `if (!bodyRaw.isNullOrBlank())` the compiler proves `response` is non-null (`bodyRaw`
  came from `response?.body?.stringSafe()`), so the safe call is unnecessary:
  ChatCompletionsAPI.kt:218, ResponseAPI.kt:213, ClaudeProvider.kt:413,
  InteractionsAPI.kt:166. The 383 build surfaced these four; they are `response.code`
  now. The lesson: a smart cast through a safe-call chain is invisible in the source —
  the compiler's warning is the only thing that shows it.
- unnecessary safe calls in the search module, on a non-null `ResponseBody`:
  GrokSearchService.kt:136, LinkUpService.kt:107/151, MetasoSearchService.kt:76/97,
  PerplexitySearchService.kt:117, RikkaHubSearchService.kt:85, SearXNGService.kt:114,
  ZhipuSearchService.kt:75/95 — okhttp 5.5.1's `Response.body` is non-null.
- the unresolved opt-in marker → `app/build.gradle.kts` no longer names
  `androidx.navigation3.runtime.ExperimentalNavigation3Api`: navigation3-runtime 1.2.2
  has no such class (the compiler reports the marker as unresolved and applies no
  opt-in), and the app's nav3 usage reports no opt-in requirement, so the APIs in use
  are stable in the pinned version. If a later navigation3 needs one, the build says
  so as an error and the marker goes back into the module's opt-in list.
- the two opt-in requests the 316 log made → `app/build.gradle.kts` now opts into
  `kotlinx.coroutines.FlowPreview` (ModelList.kt) and
  `coil3.annotation.ExperimentalCoilApi` (RouteActivity.kt's image loader).

## Platform / upstream deprecations — CLOSED in source 2026-12-16, one fix pending verification

Each entry names the replacement the platform itself points at, and what stays the same:

- `common/http/AcceptLang.kt:61` `Configuration.locale` → `getLocales()`; the module's
  minSdk is 26, so the old API-level branch was dead code and went with it.
- `ui/components/Tooltip.kt:18` `rememberTooltipPositionProvider()` → the overload
  taking `TooltipAnchorPosition.Above`, which is exactly what the deprecation asks for.
- `app/.../web/routes/FilesRoutes.kt:69` ktor's `PartData.dispose` → `PartData.release`.
- `app/.../web/NsdServiceRegistrar.kt:118/119` `WifiInfo.connectionInfo` / `ipAddress`
  → the Wi-Fi network's `LinkProperties`; the network is still picked by transport
  (Wi-Fi only) and only IPv4 is taken, so the address is the same one the old int
  produced. The old path was redacted to 0 on API 31+ without location permission, so
  this also fixes that.
- `app/.../web/NsdServiceRegistrar.kt:124` `ConnectivityManager.allNetworks` —
  SUPPRESSED, with the reason recorded in the source (operator decision, 2026-12-17).
  This is the line the mDNS fix above introduced. The platform deprecated
  `getAllNetworks()` in API 31 for apps that poll it: "This method does not provide any
  notification of network state changes, forcing apps to call it repeatedly. This is
  inefficient and prone to race conditions." The objection does not apply here — the
  call happens ONCE, when the mDNS service is registered, and the answer is baked into
  `JmDNS.create(address, serviceName)` at that moment anyway. The platform's
  replacement, `registerNetworkCallback`, would turn the lookup into asynchronous state
  and change the registration path: the first callback would have to be awaited with a
  bound (it never fires when Wi-Fi is off, where today's answer is "abort"), and the
  callback would have to be unregistered on cleanup. The module's minSdk is 26, where
  the API is not deprecated at all, and it is not removed. So: leave it, suppress it,
  record why.
- `app/.../utils/ContextUtil.kt:85` `unsafeCheckOpNoThrow` → `checkOpNoThrow`: the
  platform deprecated the "unsafe" name in API 36, and both return the mode without
  throwing, so the usage is the same and the API-level branch went away with it.
- `app/.../utils/ContextUtil.kt:203/256` `ACTION_MEDIA_SCANNER_SCAN_FILE` →
  `MediaScannerConnection.scanFile`, which also drops the file:// Uri from the
  broadcast.
- `app/.../phoneuse/PhoneUseAccessibilityService.kt:116`
  `AccessibilityNodeInfo.isChecked` — kept, with the deprecation suppressed: the
  platform gives no equivalent at the pinned API level, and the value is only reported
  to the model, never acted on.
- `app/.../ui/pages/chat/ChatPage.kt:157` `currentWindowDpSize()` →
  `LocalWindowInfo.current.containerSize` (the adaptive helper's own deprecation names
  this); the wide-screen threshold is unchanged — BUT the two are not the same UNIT.
  `currentWindowDpSize()` returned a `DpSize`; `containerSize` is an `IntSize` in
  PIXELS. The replacement has to convert before comparing: `with(LocalDensity.current)
  { windowSize.width.toDp() }` against the `1100.dp` threshold. The 361 build failed
  exactly there — `Int.compareTo(Dp)` has no candidate, so the compiler reported
  `NONE_APPLICABLE` on `compareTo` at ChatPage.kt:160 — and the fix (commit `8cf92b3`)
  is in source but NOT yet compile-verified.
- `app/.../workspace/WorkspaceTerminalSession.kt:186`
  `InputMethodManager.SHOW_IMPLICIT` — the same flag value is passed directly: the
  platform's replacement is a new `ShowFlags` enum whose shape at the pinned API level
  is not established here, and the implicit-show semantics are what this call wants.
- `workspace/.../ssh/SshConnection.kt:307` JSch's `Session.setPassword` → dropped:
  with no password on the session, `UserAuthPassword` asks the `UserInfo` for it
  (`promptPassword` → yes, `getPassword` → the password), which `PasswordUserInfo`
  already answers, so the password-auth path is unchanged.

**The unit lesson from the 361 build:** a deprecation replacement can change the TYPE
and the UNIT at once. `currentWindowDpSize()` → `containerSize` is a `DpSize` → an
`IntSize`, so the threshold that was written in dp silently became a comparison
between pixels and dp. Read the replacement's type before swapping it in — the
compiler caught this one, but only because the old and new types differ.

## What is left

*(The operator dropped the vendored-code rule on 2026-12-27 — everything in the tree
is ours to change; see the state note at the top.)*

- `material3/material-color-utilities/kotlin/dynamiccolor/ColorSpec2025.kt:902/1105/1251`
  — three unnecessary `!!` on a non-null `DynamicColor` receiver (`secondaryDim!!`,
  `tertiaryDim!!`, `errorDim!!`) in the WATCH tone-delta pairs. **CLOSED and verified
  by the 654 build:** the three `!!` dropped in `2cbc113` (`secondaryDim`/`tertiaryDim`/
  `errorDim` are `override val …: DynamicColor`, non-null, so `!!` was redundant and the
  type is unchanged) and the 654 warnings section no longer has the lines. The dir's
  README no longer says 代码未做修改 and records the patch; `kotlin/` is overwritten
  wholesale from the upstream commit on a sync, so the patch has to be re-applied at the
  next re-vendor.
- the vendored ai module: `UIMessagePart.ToolCall` / `ToolResult` / `Search` →
  `UIMessagePart.Tool` (Message.kt:303-305, UIMessagePart.kt:140-141) — six warnings.
  **CLOSED and verified by the 390 build** (the warnings are gone). The shape change
  had already happened: every provider and stream decoder writes `UIMessagePart.Tool`
  today, serialized as `tool`. The three deprecated classes are the LEGACY wire format —
  `tool_call` / `tool_result` / `search` are the serial names old conversations in the
  database are stored with (the migration tables in `MigrationUtils.kt` and
  `PreferenceStoreV2Migration.kt` map the old class names onto them), and the live
  migration path reads them: `migrateToolParts` / `migrateToolMessages` in the ai module
  convert them into `Tool` parts. So they STAY. What the pass removed is the last of the
  legacy references: the dead `ToolCall.merge` (nothing calls it — `Tool.merge` is the
  live one) and the three legacy branches in the migration-only sort
  `toSortedMessageParts`, suppressed the same way the other legacy readers in that file
  are.
- the 12-25 list (hidden since 625 by the build cache): the material3 `srcDir`
  deprecation, `RootfsPatcher.kt:148`, and four `runCatching` lines in the workspace tests
  (SshJumpHostTest.kt:175/184, SshWorkspaceBackendTest.kt:382/429). **CLOSED and verified
  by the 658 build:** `material3/build.gradle.kts` uses `kotlin.directories.add(...)` (the
  AGP 9 replacement `ff72d68` already used for app's assets and llama-cpp's jniLibs) and
  the five `runCatching` chains end in `.let { }` (RootfsPatcher still skips a mode it
  cannot set; the tests still drop the result), all in `2a873dc`; the 658 build recompiled
  `:workspace:compileDebugKotlin`, `:workspace:compileDebugUnitTestKotlin` and the
  material3 compiles fresh and its warnings section is `(none)`.
- **The 729-748 list (29 lines), recorded in the 2027-01-02 state note above** — the
  kotlinx-datetime 0.9.1 datetime deprecations (13 + 6; read the pinned API before
  swapping, type and unit both), the 3.5.0-built-ins' unused-result chains
  (E2bEnvd/SandboxShell/DocumentReader, plus WorkspaceDetailPage:333), and the one
  deprecated `ListItem` at `WorkspaceSelectSheet.kt:174` (`1c2f7b0` restored the old
  shape). **CLOSED and verified by the 755 build** (warnings `(none)`; the fix commits
  are `353f3d4` + the cache-hidden `SseFailureTest.kt:91` straggler in `5785706` — see
  the 755 state note at the top).
