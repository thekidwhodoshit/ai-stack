# Deprecation notes — recipes for what is left

Working notes for the remaining deprecation cleanup, verified against the androidx source
and the app's own compiling code on 2026-12-15 (material3 1.5.0 / compose foundation as
pinned in `gradle/libs.versions.toml`). The tracker lives in `V2-BACKLOG.md` item 5;
this file holds the per-category recipe so the next pass does not re-derive it.

## What is already done (compile-verified in the 258 and 271 builds)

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
  Done and compile-verified: S3ConfigItems, WebDavTab, SettingPreferencesNetworkPage,
  SettingWebPage, WorkspaceSshEditorPage, SettingMcpDetailPage.
  Also done and compile-verified in the 290 build: ProviderConfigure (Route B),
  TTSProviderConfigure (Route A — its Volcengine API key is `singleLine = true`).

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
- `ui/pages/extensions/workspace/WorkspaceSshEditorPage.kt:481` — DONE (unbuilt)
- `ui/pages/setting/SettingMcpDetailPage.kt:579` — DONE (unbuilt)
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

## The noise bucket (not deprecations, same log)

**Closed (implemented 2026-12-16, awaiting the build):**

- `MigrationUtils.kt:85` — redundant cast: the compiler smart-casts the part to
  `JsonObject` at the top of the lambda, so the later `as? JsonObject` did nothing; the
  variable is declared `JsonObject` instead.
- `QuotaQueryOption.kt:176` — redundant downcast: `DEFAULT_PROVIDERS` holds API key
  providers only, so the lookup already has that type.
- `SettingsExt.kt:65` — unnecessary safe call: `selectedTTSProviderId` is a non-null
  `Uuid`.
- `ChatMessageReasoning.kt:234` — unnecessary `!!`: the title is non-null inside the
  branch, because the flag is derived from the null check.
- `Migration_11_12.kt:74` — the clock item: the insert's bind array mixes `String` and
  `Int`, so `arrayOf`'s reified `T` inferred the intersection `Comparable<*> & Serializable`,
  which reification cannot use and which becomes an error in Kotlin 2.6. `arrayOf<Any>(…)`
  names the type argument and binds the same values.
- the ai module's providers (16 sites, 4 files) — unnecessary safe calls on a non-null
  `ResponseBody`: okhttp 5's `Response.body` is non-null, so `response.body?.string()`
  and the elvis that guarded a null body were dead code. ClaudeProvider.kt:258/261/314/317,
  GoogleProvider.kt:153/222/225, ChatCompletionsAPI.kt:112/119,
  OpenAIProvider.kt:73/76/163/166/225/296/350 — plus OpenAIProvider.kt:211, a redundant
  `toString()` on a request body that is already a string.

**Still to do:**

- `!!` on non-null receivers: WebDavClient:377/381
- unnecessary safe calls: FilesPicker:272
- unresolved opt-in marker: `androidx.navigation3.runtime.ExperimentalNavigation3Api`
- unnecessary safe calls in the search module, on a non-null `ResponseBody`:
  GrokSearchService.kt:136, LinkUpService.kt:107/151, MetasoSearchService.kt:76/97,
  PerplexitySearchService.kt:117, RikkaHubSearchService.kt:85, SearXNGService.kt:114,
  ZhipuSearchService.kt:75/95
- ~24 unused `runCatching` / `getOrThrow` / `fold` returns — app: GestureIndicator:70,
  RikkaHubApp:198, CalendarTool:433-436, ScreenTimeTool:271-274, FilesManager:379,
  MediaCreationFiles:129, S3Sync:28, WebDavSync:28, ChatMessageEditedFiles:86/175,
  MaterialMarkdown:210, SshTerminalTransport:88, WorkspaceDetailPage:303,
  WorkspaceDetailVM:94, WorkspaceStorageMountCard:308, WorkspaceVM:27/33,
  VideoPlayerDialog:114, WorkspaceCompletionProvider:165 (unused `fold`); ai module:
  RequestLog:39.
- `oauth/OAuthLoopbackCallbackServer.kt:140` — unused return value of `runCatching`.

## Other deprecations (platform / upstream, decide separately)

- `ChatPage.kt:157` `currentWindowDpSize` → `LocalWindowInfo`
- `ContextUtil.kt:85/203/256` `unsafeCheckOpNoThrow`, `ACTION_MEDIA_SCANNER_SCAN_FILE`
- `PhoneUseAccessibilityService.kt:116` `isChecked`
- `NsdServiceRegistrar.kt:118/119` `WifiInfo.connectionInfo` / `ipAddress`
- `WorkspaceTerminalSession.kt:186` `SHOW_IMPLICIT`
- `web/routes/FilesRoutes.kt:69` `dispose` → `release`
- vendored ai module: `UIMessagePart.ToolCall` / `ToolResult` / `Search` → `UIMessagePart.Tool`
  (Message.kt:303-305, UIMessagePart.kt:140-141)
