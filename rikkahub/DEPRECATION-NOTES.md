# Deprecation notes — recipes for what is left

Working notes for the remaining deprecation cleanup, verified against the androidx source
on 2026-12-15 (material3 1.5.0 / compose foundation as pinned in
`gradle/libs.versions.toml`). The tracker lives in `V2-BACKLOG.md` item 5; this file
holds the per-category recipe so the next pass does not re-derive it.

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
- **Password fields** (4 of 8 sites) → `OutlinedSecureTextField` — see the recipe below.

## Password fields — the recipe (4 sites left)

The deprecated things are the TYPES: `VisualTransformation` and
`PasswordVisualTransformation`. material3 1.5.0 ships `OutlinedSecureTextField`
(`androidx.compose.material3`), the outlined twin of `OutlinedTextField`, so the
outline, label cutout, error color, shape and trailing-icon slot all survive.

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
- The secure field is single-line by construction (the old `singleLine = true` goes away).
- The field owns its text now, so the value is pushed out through `LaunchedEffect` on
  `state.text` instead of `onValueChange`. Trimmed on the way out, exactly as the old
  `onValueChange` did.
- `rememberTextFieldState(initialText = …)` only seeds the field on first composition —
  an external change to the setting does not re-seed the field. Fine for settings forms.

### Clearing a field programmatically — DO NOT

`TextFieldState.setTextAndPlaceCursorAtEnd(text)` does **not** exist in the pinned
compose version, even though the deprecation guidance text mentions it (it cost a red
build). The working shape is to re-create the state instead:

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
- `ui/pages/extensions/workspace/WorkspaceSshEditorPage.kt:481`
- `ui/pages/setting/SettingMcpDetailPage.kt:579`
- `ui/pages/setting/components/ProviderConfigure.kt:276`
- `ui/pages/setting/components/TTSProviderConfigure.kt:1276`

On-device check after the sweep: mask on load, the reveal toggle flips to plain text,
the IME stays a password keyboard, and the error state still paints red.

## BasicTextField → TextFieldState (2 sites) — NOT mechanical

`ui/components/ai/CompressContextDialog.kt:89` and `ui/pages/chat/ChatListPreview.kt:301`
use foundation's value-based `BasicTextField`. The state-based overload changes how input
is filtered and observed, so each site needs reading, not a find-and-replace:

- input filtering moves to `InputTransformation`
- `visualTransformation` → `OutputTransformation`
- `singleLine` / `maxLines` / `minLines` → `TextFieldLineLimits`
- `decorationBox` → `TextFieldDecorator`
- `keyboardActions` → `KeyboardActionHandler`
- observe changes with `snapshotFlow { state.text }`, not `onValueChange`

## The noise bucket (not deprecations, same log)

- ~24 unused `runCatching` / `getOrThrow` / `fold` returns — app: GestureIndicator:70,
  RikkaHubApp:198, CalendarTool:433-436, ScreenTimeTool:271-274, FilesManager:379,
  MediaCreationFiles:129, S3Sync:28, WebDavSync:28, ChatMessageEditedFiles:86/175,
  MaterialMarkdown:210, SshTerminalTransport:88, WorkspaceDetailPage:303,
  WorkspaceDetailVM:94, WorkspaceStorageMountCard:308, WorkspaceVM:27/33,
  VideoPlayerDialog:114, WorkspaceCompletionProvider:165 (unused `fold`); ai module:
  RequestLog:39.
- redundant casts: MigrationUtils:85, QuotaQueryOption:176
- `!!` on non-null receivers: WebDavClient:377/381, ChatMessageReasoning:234
- unnecessary safe calls: SettingsExt:65, FilesPicker:272
- unresolved opt-in marker: `androidx.navigation3.runtime.ExperimentalNavigation3Api`
- **clock item:** `data/db/migrations/Migration_11_12.kt:74` — reified intersection type,
  an error in Kotlin 2.6.

## Other deprecations (platform / upstream, decide separately)

- `ChatPage.kt:157` `currentWindowDpSize` → `LocalWindowInfo`
- `ContextUtil.kt:85/203/256` `unsafeCheckOpNoThrow`, `ACTION_MEDIA_SCANNER_SCAN_FILE`
- `PhoneUseAccessibilityService.kt:116` `isChecked`
- `NsdServiceRegistrar.kt:118/119` `WifiInfo.connectionInfo` / `ipAddress`
- `WorkspaceTerminalSession.kt:186` `SHOW_IMPLICIT`
- `web/routes/FilesRoutes.kt:69` `dispose` → `release`
- vendored ai module: `UIMessagePart.ToolCall` / `ToolResult` / `Search` → `UIMessagePart.Tool`
  (Message.kt:303-305, UIMessagePart.kt:140-141)
