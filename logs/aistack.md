# aistack

- run: 49201932132, attempt 1
- at: 2026-12-14T03:05:44Z
- upstream tag: 3.4.0
- result: success

## resolve

```
upstream tag: 3.4.0
upstream commit: 077924ae2cb4057fb8821e741bf5beb6970af5de
patch id:    pda361f7b
release tag: aistack/3.4.0-pda361f7b
```

## patch

```
registered upstream/app/src/main/java/me/rerere/rikkahub/data/ai/tools/ChatToolFactory.kt
repackaged upstream/app/build.gradle.kts
captured upstream/ai/src/main/java/me/rerere/ai/provider/providers/openai/ChatCompletionsAPI.kt
labelled upstream/app/src/main/AndroidManifest.xml
settings upstream/app/src/main/java/me/rerere/rikkahub/data/model/Assistant.kt
subagent library upstream/app/src/main/java/me/rerere/rikkahub/data/datastore/Settings.kt
subagent fields upstream/app/src/main/java/me/rerere/rikkahub/data/datastore/SettingsFields.kt
subagent keys upstream/app/src/main/java/me/rerere/rikkahub/data/datastore/PreferencesStore.kt
detail entry upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/assistant/detail/AssistantDetailPage.kt
settings row upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/setting/SettingPage.kt
applock settings upstream/app/src/main/java/me/rerere/rikkahub/data/datastore/Settings.kt
applocked upstream/app/src/main/java/me/rerere/rikkahub/RouteActivity.kt
applock ui upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/setting/SettingPreferencesGeneralPage.kt
basic workspace dropdown removed upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/assistant/detail/AssistantBasicPage.kt
patches applied:
 .../providers/openai/ChatCompletionsAPI.kt         |  10 +-
 ai/src/main/java/me/rerere/ai/util/RequestLog.kt   |  31 ++++++
 app/build.gradle.kts                               |   4 +-
 app/src/main/AndroidManifest.xml                   |   4 +-
 .../main/java/me/rerere/rikkahub/RouteActivity.kt  | 105 +++++++++++++++++++++
 .../rikkahub/data/ai/tools/ChatToolFactory.kt      |  56 ++++++++++-
 .../rikkahub/data/datastore/PreferencesStore.kt    |  11 +++
 .../me/rerere/rikkahub/data/datastore/Settings.kt  |  10 ++
 .../rikkahub/data/datastore/SettingsFields.kt      |  11 +++
 .../me/rerere/rikkahub/data/model/Assistant.kt     |  46 +++++++++
 .../pages/assistant/detail/AssistantBasicPage.kt   |  21 -----
 .../pages/assistant/detail/AssistantDetailPage.kt  |  14 +++
 .../rikkahub/ui/pages/setting/SettingPage.kt       |   7 ++
 .../pages/setting/SettingPreferencesGeneralPage.kt |  64 +++++++++++++
 14 files changed, 368 insertions(+), 26 deletions(-)
```

## signing

```
signing key restored
```

## gservices

```
placeholder written; package_name must match the patched applicationId (dev.aistack) or the google-services plugin fails
```

## assemble

```
> Task :web:mapReleaseSourceSetPaths
> Task :web:compileReleaseLibraryResources
> Task :workspace:mapReleaseSourceSetPaths
> Task :workspace:compileReleaseLibraryResources
> Task :common:bundleLibRuntimeToJarRelease
> Task :document:bundleLibRuntimeToJarRelease
> Task :material3:bundleLibRuntimeToJarRelease
> Task :mediagen:bundleLibRuntimeToJarRelease
> Task :oauth:bundleLibRuntimeToJarRelease
> Task :speech:bundleLibRuntimeToJarRelease
> Task :terminal:bundleLibRuntimeToJarRelease
> Task :ui:bundleLibRuntimeToJarRelease
> Task :web:bundleLibRuntimeToJarRelease
> Task :workspace:bundleLibRuntimeToJarRelease
> Task :app:extractProguardFiles
> Task :common:processReleaseJavaRes
> Task :document:processReleaseJavaRes
> Task :material3:processReleaseJavaRes
> Task :mediagen:processReleaseJavaRes
> Task :oauth:processReleaseJavaRes
> Task :speech:processReleaseJavaRes
> Task :terminal:processReleaseJavaRes NO-SOURCE
> Task :ui:processReleaseJavaRes
> Task :web:processReleaseJavaRes
> Task :workspace:processReleaseJavaRes
> Task :app:mergeGithubReleaseStartupProfile
> Task :ai:generateReleaseAssets UP-TO-DATE
> Task :ai:mergeReleaseAssets
> Task :app:generateGithubReleaseAssets UP-TO-DATE
> Task :common:generateReleaseAssets UP-TO-DATE
> Task :common:mergeReleaseAssets
> Task :document:generateReleaseAssets UP-TO-DATE
> Task :document:mergeReleaseAssets
> Task :material3:generateReleaseAssets UP-TO-DATE
> Task :material3:mergeReleaseAssets
> Task :mediagen:generateReleaseAssets UP-TO-DATE
> Task :mediagen:mergeReleaseAssets
> Task :oauth:generateReleaseAssets UP-TO-DATE
> Task :oauth:mergeReleaseAssets
> Task :search:generateReleaseAssets UP-TO-DATE
> Task :search:mergeReleaseAssets
> Task :speech:generateReleaseAssets UP-TO-DATE
> Task :speech:mergeReleaseAssets
> Task :terminal:generateReleaseAssets UP-TO-DATE
> Task :terminal:mergeReleaseAssets
> Task :ui:generateReleaseAssets UP-TO-DATE
> Task :ui:mergeReleaseAssets
> Task :web:generateReleaseAssets UP-TO-DATE
> Task :web:mergeReleaseAssets
> Task :workspace:generateReleaseAssets UP-TO-DATE
> Task :workspace:mergeReleaseAssets
> Task :app:mergeGithubReleaseAssets
> Task :app:processGithubReleaseMainManifest
> Task :app:processGithubReleaseManifest
> Task :app:compressGithubReleaseAssets
> Task :ai:extractProguardFiles
> Task :app:processGithubReleaseManifestForPackage
> Task :common:extractProguardFiles
> Task :common:createFullJarRelease
> Task :common:prepareLintJarForPublish
> Task :common:checkReleaseAarMetadata
> Task :common:extractDeepLinksForAarRelease
> Task :common:extractReleaseAnnotations
> Task :common:mergeReleaseConsumerProguardFiles
> Task :common:mergeReleaseJavaResource

> Task :ai:compileReleaseKotlin
w: file:///home/runner/work/ai-stack/ai-stack/upstream/ai/src/main/java/me/rerere/ai/provider/providers/claude/ClaudeProvider.kt:258:78 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/ai/src/main/java/me/rerere/ai/provider/providers/claude/ClaudeProvider.kt:261:40 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/ai/src/main/java/me/rerere/ai/provider/providers/claude/ClaudeProvider.kt:314:86 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/ai/src/main/java/me/rerere/ai/provider/providers/claude/ClaudeProvider.kt:317:36 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/ai/src/main/java/me/rerere/ai/provider/providers/google/GoogleProvider.kt:153:41 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/ai/src/main/java/me/rerere/ai/provider/providers/google/GoogleProvider.kt:222:86 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/ai/src/main/java/me/rerere/ai/provider/providers/google/GoogleProvider.kt:225:36 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/ai/src/main/java/me/rerere/ai/provider/providers/openai/ChatCompletionsAPI.kt:112:42 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/ai/src/main/java/me/rerere/ai/provider/providers/openai/ChatCompletionsAPI.kt:119:36 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/ai/src/main/java/me/rerere/ai/provider/providers/openai/OpenAIProvider.kt:73:78 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/ai/src/main/java/me/rerere/ai/provider/providers/openai/OpenAIProvider.kt:76:40 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/ai/src/main/java/me/rerere/ai/provider/providers/openai/OpenAIProvider.kt:163:82 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/ai/src/main/java/me/rerere/ai/provider/providers/openai/OpenAIProvider.kt:166:36 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/ai/src/main/java/me/rerere/ai/provider/providers/openai/OpenAIProvider.kt:211:60 Redundant call of conversion method.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/ai/src/main/java/me/rerere/ai/provider/providers/openai/OpenAIProvider.kt:225:82 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/ai/src/main/java/me/rerere/ai/provider/providers/openai/OpenAIProvider.kt:296:78 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/ai/src/main/java/me/rerere/ai/provider/providers/openai/OpenAIProvider.kt:350:74 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/ai/src/main/java/me/rerere/ai/ui/Message.kt:303:30 'data class ToolCall : UIMessagePart' is deprecated. Use UIMessagePart.Tool instead.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/ai/src/main/java/me/rerere/ai/ui/Message.kt:304:30 'data class ToolResult : UIMessagePart' is deprecated. Use UIMessagePart.Tool instead.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/ai/src/main/java/me/rerere/ai/ui/Message.kt:305:30 'data object Search : UIMessagePart' is deprecated. Deprecated.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/ai/src/main/java/me/rerere/ai/ui/UIMessagePart.kt:140:26 'data class ToolCall : UIMessagePart' is deprecated. Use UIMessagePart.Tool instead.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/ai/src/main/java/me/rerere/ai/ui/UIMessagePart.kt:140:37 'data class ToolCall : UIMessagePart' is deprecated. Use UIMessagePart.Tool instead.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/ai/src/main/java/me/rerere/ai/ui/UIMessagePart.kt:141:20 'constructor(toolCallId: String, toolName: String, arguments: String, approvalState: ToolApprovalState = ..., metadata: JsonObject? = ...): UIMessagePart.ToolCall' is deprecated. Use UIMessagePart.Tool instead.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/ai/src/main/java/me/rerere/ai/util/ErrorParser.kt:46:9 'when' is exhaustive so 'else' is redundant here.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/ai/src/main/java/me/rerere/ai/util/RequestLog.kt:39:9 Unused return value of 'runCatching'.

> Task :common:syncReleaseLibJars
> Task :common:bundleReleaseLocalLintAar
> Task :common:writeReleaseLintModelMetadata
> Task :ai:prepareLintJarForPublish
> Task :document:createFullJarRelease
> Task :document:extractProguardFiles
> Task :common:generateReleaseLintModel
> Task :document:generateReleaseLintModel
> Task :document:prepareLintJarForPublish
> Task :material3:extractProguardFiles
> Task :material3:createFullJarRelease
> Task :material3:prepareLintJarForPublish
> Task :mediagen:createFullJarRelease
> Task :mediagen:extractProguardFiles
> Task :mediagen:generateReleaseLintModel
> Task :mediagen:prepareLintJarForPublish
> Task :oauth:createFullJarRelease
> Task :oauth:extractProguardFiles
> Task :oauth:generateReleaseLintModel
> Task :oauth:prepareLintJarForPublish
> Task :search:extractProguardFiles
> Task :search:prepareLintJarForPublish
> Task :speech:createFullJarRelease
> Task :speech:extractProguardFiles
> Task :ai:processReleaseJavaRes
> Task :material3:generateReleaseLintModel
> Task :speech:prepareLintJarForPublish
> Task :terminal:createFullJarRelease
> Task :terminal:extractProguardFiles
> Task :terminal:generateReleaseLintModel
> Task :terminal:prepareLintJarForPublish
> Task :speech:generateReleaseLintModel
> Task :ui:createFullJarRelease
> Task :ui:extractProguardFiles
> Task :ui:prepareLintJarForPublish
> Task :web:createFullJarRelease
> Task :web:extractProguardFiles
> Task :web:generateReleaseLintModel
> Task :ui:generateReleaseLintModel
> Task :workspace:createFullJarRelease
> Task :workspace:extractProguardFiles
> Task :workspace:generateReleaseLintModel
> Task :ai:compileReleaseJavaWithJavac
> Task :workspace:prepareLintJarForPublish
> Task :web:prepareLintJarForPublish
> Task :ai:mergeReleaseGeneratedProguardFiles
> Task :ai:bundleLibCompileToJarRelease
> Task :ai:exportReleaseConsumerProguardFiles
> Task :ai:bundleLibRuntimeToJarRelease
> Task :ai:generateReleaseLintVitalModel
> Task :ai:createFullJarRelease
> Task :ai:generateReleaseLintModel
> Task :search:checkReleaseAarMetadata
> Task :search:extractDeepLinksForAarRelease
> Task :app:mergeGithubReleaseResources
> Task :search:extractReleaseAnnotations
> Task :ai:checkReleaseAarMetadata
> Task :ai:extractDeepLinksForAarRelease
> Task :ai:extractReleaseAnnotations
> Task :ai:mergeReleaseConsumerProguardFiles
> Task :ai:mergeReleaseJavaResource
> Task :ai:syncReleaseLibJars
> Task :ai:bundleReleaseLocalLintAar
> Task :web:checkReleaseAarMetadata
> Task :web:extractDeepLinksForAarRelease
> Task :web:extractReleaseAnnotations
> Task :web:mergeReleaseConsumerProguardFiles
> Task :web:mergeReleaseJavaResource
> Task :web:syncReleaseLibJars
> Task :web:bundleReleaseLocalLintAar
> Task :document:checkReleaseAarMetadata
> Task :document:extractDeepLinksForAarRelease
> Task :document:extractReleaseAnnotations
> Task :document:mergeReleaseConsumerProguardFiles
> Task :document:mergeReleaseJavaResource
> Task :document:syncReleaseLibJars
> Task :document:bundleReleaseLocalLintAar
> Task :speech:checkReleaseAarMetadata
> Task :speech:extractDeepLinksForAarRelease
> Task :speech:extractReleaseAnnotations
> Task :speech:mergeReleaseConsumerProguardFiles
> Task :speech:mergeReleaseJavaResource
> Task :speech:syncReleaseLibJars
> Task :speech:bundleReleaseLocalLintAar
> Task :mediagen:checkReleaseAarMetadata
> Task :mediagen:extractDeepLinksForAarRelease
> Task :mediagen:extractReleaseAnnotations
> Task :mediagen:mergeReleaseConsumerProguardFiles
> Task :mediagen:mergeReleaseJavaResource
> Task :mediagen:syncReleaseLibJars
> Task :mediagen:bundleReleaseLocalLintAar
> Task :material3:checkReleaseAarMetadata
> Task :material3:extractDeepLinksForAarRelease
> Task :material3:extractReleaseAnnotations
> Task :material3:mergeReleaseConsumerProguardFiles
> Task :material3:mergeReleaseJavaResource
> Task :material3:syncReleaseLibJars
> Task :material3:bundleReleaseLocalLintAar
> Task :ui:checkReleaseAarMetadata
> Task :ui:extractDeepLinksForAarRelease
> Task :ui:extractReleaseAnnotations
> Task :ui:mergeReleaseConsumerProguardFiles
> Task :ui:mergeReleaseJavaResource
> Task :ui:syncReleaseLibJars
> Task :ui:bundleReleaseLocalLintAar
> Task :workspace:checkReleaseAarMetadata
> Task :workspace:extractDeepLinksForAarRelease
> Task :workspace:extractReleaseAnnotations
> Task :workspace:mergeReleaseConsumerProguardFiles
> Task :workspace:mergeReleaseJavaResource
> Task :workspace:syncReleaseLibJars
> Task :workspace:bundleReleaseLocalLintAar
> Task :terminal:checkReleaseAarMetadata
> Task :terminal:extractDeepLinksForAarRelease
> Task :terminal:extractReleaseAnnotations
> Task :terminal:mergeReleaseConsumerProguardFiles
> Task :terminal:mergeReleaseJavaResource
> Task :terminal:syncReleaseLibJars
> Task :terminal:bundleReleaseLocalLintAar
> Task :oauth:checkReleaseAarMetadata
> Task :oauth:extractDeepLinksForAarRelease
> Task :oauth:extractReleaseAnnotations
> Task :oauth:mergeReleaseConsumerProguardFiles
> Task :oauth:mergeReleaseJavaResource
> Task :oauth:syncReleaseLibJars
> Task :oauth:bundleReleaseLocalLintAar
> Task :ai:writeReleaseLintModelMetadata
> Task :app:processGithubReleaseResources

> Task :search:compileReleaseKotlin
w: file:///home/runner/work/ai-stack/ai-stack/upstream/search/src/main/java/me/rerere/search/GrokSearchService.kt:136:74 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/search/src/main/java/me/rerere/search/LinkUpService.kt:107:74 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/search/src/main/java/me/rerere/search/LinkUpService.kt:151:74 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/search/src/main/java/me/rerere/search/MetasoSearchService.kt:76:44 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/search/src/main/java/me/rerere/search/MetasoSearchService.kt:97:46 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/search/src/main/java/me/rerere/search/PerplexitySearchService.kt:117:74 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/search/src/main/java/me/rerere/search/RikkaHubSearchService.kt:85:74 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/search/src/main/java/me/rerere/search/SearXNGService.kt:114:46 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/search/src/main/java/me/rerere/search/ZhipuSearchService.kt:75:44 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/search/src/main/java/me/rerere/search/ZhipuSearchService.kt:95:38 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.

> Task :search:compileReleaseJavaWithJavac NO-SOURCE
> Task :search:mergeReleaseGeneratedProguardFiles
> Task :search:exportReleaseConsumerProguardFiles
> Task :search:bundleLibCompileToJarRelease
> Task :common:lintVitalAnalyzeRelease
> Task :search:bundleLibRuntimeToJarRelease
> Task :search:processReleaseJavaRes
> Task :search:createFullJarRelease
> Task :search:generateReleaseLintModel
> Task :search:mergeReleaseConsumerProguardFiles
> Task :search:mergeReleaseJavaResource
> Task :search:syncReleaseLibJars
> Task :search:bundleReleaseLocalLintAar
> Task :document:writeReleaseLintModelMetadata
> Task :document:lintVitalAnalyzeRelease
> Task :material3:writeReleaseLintModelMetadata
> Task :ai:lintVitalAnalyzeRelease
> Task :material3:lintVitalAnalyzeRelease
> Task :mediagen:writeReleaseLintModelMetadata
> Task :mediagen:lintVitalAnalyzeRelease
> Task :oauth:writeReleaseLintModelMetadata
> Task :oauth:lintVitalAnalyzeRelease
> Task :search:writeReleaseLintModelMetadata
> Task :speech:writeReleaseLintModelMetadata
> Task :terminal:lintVitalAnalyzeRelease
> Task :terminal:writeReleaseLintModelMetadata
> Task :search:lintVitalAnalyzeRelease
> Task :ui:writeReleaseLintModelMetadata
> Task :web:lintVitalAnalyzeRelease
> Task :web:writeReleaseLintModelMetadata
> Task :app:kspGithubReleaseKotlin
> Task :speech:lintVitalAnalyzeRelease
> Task :workspace:writeReleaseLintModelMetadata
> Task :common:generateReleaseLintVitalModel
> Task :document:generateReleaseLintVitalModel
> Task :material3:generateReleaseLintVitalModel
> Task :mediagen:generateReleaseLintVitalModel
> Task :oauth:generateReleaseLintVitalModel
> Task :search:generateReleaseLintVitalModel
> Task :speech:generateReleaseLintVitalModel
> Task :terminal:generateReleaseLintVitalModel
> Task :ui:generateReleaseLintVitalModel
> Task :web:generateReleaseLintVitalModel
> Task :workspace:generateReleaseLintVitalModel
> Task :app:collectGithubReleaseDependencies
> Task :app:sdkGithubReleaseDependencyData
> Task :app:validateSigningGithubRelease
> Task :app:writeGithubReleaseAppMetadata
> Task :app:writeGithubReleaseSigningConfigVersions
> Task :workspace:lintVitalAnalyzeRelease
> Task :ui:lintVitalAnalyzeRelease
> Task :app:compileGithubReleaseKotlin
w: Opt-in requirement marker 'androidx.navigation3.runtime.ExperimentalNavigation3Api' is unresolved. Make sure it's present in the module dependencies.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/github/java/me/rerere/rikkahub/phoneuse/GestureIndicator.kt:70:9 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/github/java/me/rerere/rikkahub/phoneuse/PhoneUseAccessibilityService.kt:116:62 'var isChecked: Boolean' is deprecated. Deprecated in Java.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/RikkaHubApp.kt:198:13 Unused return value of 'runCatching'. It was coerced to 'Unit' due to a functional parameter type.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/RouteActivity.kt:227:33 This declaration needs opt-in. Its usage should be marked with '@coil3.annotation.ExperimentalCoilApi' or '@OptIn(coil3.annotation.ExperimentalCoilApi::class)'
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/RouteActivity.kt:229:55 This declaration needs opt-in. Its usage should be marked with '@coil3.annotation.ExperimentalCoilApi' or '@OptIn(coil3.annotation.ExperimentalCoilApi::class)'
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/data/ai/tools/local/CalendarTool.kt:433:5 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/data/ai/tools/local/CalendarTool.kt:434:5 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/data/ai/tools/local/CalendarTool.kt:435:5 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/data/ai/tools/local/CalendarTool.kt:436:5 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/data/ai/tools/local/ScreenTimeTool.kt:271:5 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/data/ai/tools/local/ScreenTimeTool.kt:272:5 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/data/ai/tools/local/ScreenTimeTool.kt:273:5 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/data/ai/tools/local/ScreenTimeTool.kt:274:5 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/data/datastore/SettingsExt.kt:65:33 Unnecessary safe call on a receiver of non-null type 'Uuid'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/data/db/migrations/MigrationUtils.kt:85:45 Cast is redundant.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/data/db/migrations/Migration_11_12.kt:74:33 Type argument for reified type parameter 'T' was inferred to the intersection of ['Comparable<*>' & 'Serializable']. Reification of an intersection type results in the common supertype being used. This may lead to subtle issues and an explicit type argument is encouraged. This will become an error in language version 2.6. See: https://youtrack.jetbrains.com/issue/KTLC-399
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/data/files/FilesManager.kt:379:13 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/data/files/MediaCreationFiles.kt:129:13 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/data/sync/S3Sync.kt:28:41 Unused return value of 'getOrThrow'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/data/sync/webdav/WebDavClient.kt:377:43 Unnecessary non-null assertion (!!) on a non-null receiver of type 'String'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/data/sync/webdav/WebDavClient.kt:381:51 Unnecessary non-null assertion (!!) on a non-null receiver of type 'String'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/data/sync/webdav/WebDavSync.kt:28:36 Unused return value of 'getOrThrow'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/components/ai/AssistantPicker.kt:218:5 'fun ListItem(headlineContent: ComposableFunction0<Unit>, modifier: Modifier = ..., overlineContent: ComposableFunction0<Unit>? = ..., supportingContent: ComposableFunction0<Unit>? = ..., leadingContent: ComposableFunction0<Unit>? = ..., trailingContent: ComposableFunction0<Unit>? = ..., colors: ListItemColors = ..., tonalElevation: Dp = ..., shadowElevation: Dp = ...): Unit' is deprecated. Use the overload where `headlineContent` is now a trailing `content` lambda.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/components/ai/BackgroundTasksSheet.kt:96:22 'fun rememberModalBottomSheetState(skipPartiallyExpanded: Boolean = ..., confirmValueChange: (SheetValue) -> Boolean = ...): SheetState' is deprecated. Use rememberBottomSheetState with Hidden initial value.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/components/ai/CompressContextDialog.kt:89:25 'fun BasicTextField(value: String, onValueChange: (String) -> Unit, modifier: Modifier = ..., enabled: Boolean = ..., readOnly: Boolean = ..., textStyle: TextStyle = ..., keyboardOptions: KeyboardOptions = ..., keyboardActions: KeyboardActions = ..., singleLine: Boolean = ..., maxLines: Int = ..., minLines: Int = ..., visualTransformation: VisualTransformation = ..., onTextLayout: (TextLayoutResult) -> Unit = ..., interactionSource: MutableInteractionSource? = ..., cursorBrush: Brush = ..., decorationBox: ComposableFunction1<ComposableFunction0<Unit>, Unit> = ...): Unit' is deprecated. Use the BasicTextField(state: TextFieldState, ...) overload instead. To migrate: create a TextFieldState via rememberTextFieldState(initialText) in composition or TextFieldState(initialText) in a state holder; read text from state.text and update it programmatically via state.edit { ... } or state.setTextAndPlaceCursorAtEnd(text); observe text changes for side effects via snapshotFlow { state.text }.collect { ... }; and replace onValueChange input filtering with InputTransformation, visualTransformation with OutputTransformation (or BasicSecureTextField for passwords), singleLine/maxLines/minLines with TextFieldLineLimits, decorationBox with TextFieldDecorator, and keyboardActions with KeyboardActionHandler. See https://developer.android.com/develop/ui/compose/text/migrate-state-based for full migration guidance.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/components/ai/FilesPicker.kt:272:87 Unnecessary safe call on a receiver of non-null type 'WorkspaceEntity'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/components/ai/ModelList.kt:722:14 This declaration is in a preview state and can be changed in a backwards-incompatible manner with a best-effort migration. Its usage should be marked with '@kotlinx.coroutines.FlowPreview' or '@OptIn(kotlinx.coroutines.FlowPreview::class)' if you accept the drawback of relying on preview API
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/components/ai/WorkspaceCwdPicker.kt:128:21 'fun ListItem(headlineContent: ComposableFunction0<Unit>, modifier: Modifier = ..., overlineContent: ComposableFunction0<Unit>? = ..., supportingContent: ComposableFunction0<Unit>? = ..., leadingContent: ComposableFunction0<Unit>? = ..., trailingContent: ComposableFunction0<Unit>? = ..., colors: ListItemColors = ..., tonalElevation: Dp = ..., shadowElevation: Dp = ...): Unit' is deprecated. Use the overload where `headlineContent` is now a trailing `content` lambda.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/components/ai/WorkspaceSelectSheet.kt:90:13 'fun ListItem(headlineContent: ComposableFunction0<Unit>, modifier: Modifier = ..., overlineContent: ComposableFunction0<Unit>? = ..., supportingContent: ComposableFunction0<Unit>? = ..., leadingContent: ComposableFunction0<Unit>? = ..., trailingContent: ComposableFunction0<Unit>? = ..., colors: ListItemColors = ..., tonalElevation: Dp = ..., shadowElevation: Dp = ...): Unit' is deprecated. Use the overload where `headlineContent` is now a trailing `content` lambda.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/components/ai/WorkspaceSelectSheet.kt:120:5 'fun ListItem(headlineContent: ComposableFunction0<Unit>, modifier: Modifier = ..., overlineContent: ComposableFunction0<Unit>? = ..., supportingContent: ComposableFunction0<Unit>? = ..., leadingContent: ComposableFunction0<Unit>? = ..., trailingContent: ComposableFunction0<Unit>? = ..., colors: ListItemColors = ..., tonalElevation: Dp = ..., shadowElevation: Dp = ...): Unit' is deprecated. Use the overload where `headlineContent` is now a trailing `content` lambda.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/components/ai/completion/WorkspaceCompletionProvider.kt:165:15 Unused return value of 'fold'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/components/message/ChatMessageEditedFiles.kt:86:13 Unused return value of 'runCatching'. It was coerced to 'Unit' due to a functional parameter type.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/components/message/ChatMessageEditedFiles.kt:175:29 Unused return value of 'runCatching'. It was coerced to 'Unit' due to a functional parameter type.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/components/message/ChatMessageNerdLine.kt:138:22 'fun rememberModalBottomSheetState(skipPartiallyExpanded: Boolean = ..., confirmValueChange: (SheetValue) -> Boolean = ...): SheetState' is deprecated. Use rememberBottomSheetState with Hidden initial value.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/components/message/ChatMessageReasoning.kt:234:42 Unnecessary non-null assertion (!!) on a non-null receiver of type 'String'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/components/richtext/MaterialMarkdown.kt:210:25 Unused return value of 'runCatching'. It was coerced to 'Unit' due to a functional parameter type.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/components/ui/CardGroup.kt:294:5 'fun ListItem(headlineContent: ComposableFunction0<Unit>, modifier: Modifier = ..., overlineContent: ComposableFunction0<Unit>? = ..., supportingContent: ComposableFunction0<Unit>? = ..., leadingContent: ComposableFunction0<Unit>? = ..., trailingContent: ComposableFunction0<Unit>? = ..., colors: ListItemColors = ..., tonalElevation: Dp = ..., shadowElevation: Dp = ...): Unit' is deprecated. Use the overload where `headlineContent` is now a trailing `content` lambda.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/components/ui/S3ConfigItems.kt:58:57 'fun interface VisualTransformation : Any' is deprecated. The TextField flavors that use VisualTransformation are deprecated. Please refer to OutputTransformation.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/components/ui/S3ConfigItems.kt:58:88 'constructor(mask: Char = ...): PasswordVisualTransformation' is deprecated. The TextField flavors that use VisualTransformation are deprecated. Please refer to BasicSecureTextField and other SecureTextField composables for password inputs.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/components/ui/UpdateCard.kt:167:29 'fun ListItem(headlineContent: ComposableFunction0<Unit>, modifier: Modifier = ..., overlineContent: ComposableFunction0<Unit>? = ..., supportingContent: ComposableFunction0<Unit>? = ..., leadingContent: ComposableFunction0<Unit>? = ..., trailingContent: ComposableFunction0<Unit>? = ..., colors: ListItemColors = ..., tonalElevation: Dp = ..., shadowElevation: Dp = ...): Unit' is deprecated. Use the overload where `headlineContent` is now a trailing `content` lambda.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/components/ui/VideoPlayerDialog.kt:114:29 Unused return value of 'runCatching'. It was coerced to 'Unit' due to a functional parameter type.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/assistant/detail/AssistantBasicPage.kt:475:21 'fun Slider(value: Float, onValueChange: (Float) -> Unit, modifier: Modifier = ..., enabled: Boolean = ..., valueRange: ClosedFloatingPointRange<Float> = ..., steps: Int = ..., onValueChangeFinished: (() -> Unit)? = ..., colors: SliderColors = ..., interactionSource: MutableInteractionSource = ...): Unit' is deprecated. Use the Slider overload that accepts SliderState, onValueChange, and onValueChangeFinished instead.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/WebDavTab.kt:137:65 'fun interface VisualTransformation : Any' is deprecated. The TextField flavors that use VisualTransformation are deprecated. Please refer to OutputTransformation.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/WebDavTab.kt:137:96 'constructor(mask: Char = ...): PasswordVisualTransformation' is deprecated. The TextField flavors that use VisualTransformation are deprecated. Please refer to BasicSecureTextField and other SecureTextField composables for password inputs.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/chat/ChatListPreview.kt:301:17 'fun BasicTextField(value: String, onValueChange: (String) -> Unit, modifier: Modifier = ..., enabled: Boolean = ..., readOnly: Boolean = ..., textStyle: TextStyle = ..., keyboardOptions: KeyboardOptions = ..., keyboardActions: KeyboardActions = ..., singleLine: Boolean = ..., maxLines: Int = ..., minLines: Int = ..., visualTransformation: VisualTransformation = ..., onTextLayout: (TextLayoutResult) -> Unit = ..., interactionSource: MutableInteractionSource? = ..., cursorBrush: Brush = ..., decorationBox: ComposableFunction1<ComposableFunction0<Unit>, Unit> = ...): Unit' is deprecated. Use the BasicTextField(state: TextFieldState, ...) overload instead. To migrate: create a TextFieldState via rememberTextFieldState(initialText) in composition or TextFieldState(initialText) in a state holder; read text from state.text and update it programmatically via state.edit { ... } or state.setTextAndPlaceCursorAtEnd(text); observe text changes for side effects via snapshotFlow { state.text }.collect { ... }; and replace onValueChange input filtering with InputTransformation, visualTransformation with OutputTransformation (or BasicSecureTextField for passwords), singleLine/maxLines/minLines with TextFieldLineLimits, decorationBox with TextFieldDecorator, and keyboardActions with KeyboardActionHandler. See https://developer.android.com/develop/ui/compose/text/migrate-state-based for full migration guidance.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/chat/ChatPage.kt:157:30 'fun currentWindowDpSize(): DpSize' is deprecated. Going to be removed in the next version. Prefer LocalWindowInfo instead.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/extensions/workspace/SshTerminalTransport.kt:88:31 Unused return value of 'runCatching'. It was coerced to 'Unit' due to a functional parameter type.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/extensions/workspace/WorkspaceDetailPage.kt:303:41 Unused return value of 'runCatching'. It was coerced to 'Unit' due to a functional parameter type.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/extensions/workspace/WorkspaceDetailVM.kt:94:42 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/extensions/workspace/WorkspaceSshEditorPage.kt:481:45 'fun interface VisualTransformation : Any' is deprecated. The TextField flavors that use VisualTransformation are deprecated. Please refer to OutputTransformation.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/extensions/workspace/WorkspaceSshEditorPage.kt:481:76 'constructor(mask: Char = ...): PasswordVisualTransformation' is deprecated. The TextField flavors that use VisualTransformation are deprecated. Please refer to BasicSecureTextField and other SecureTextField composables for password inputs.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/extensions/workspace/WorkspaceStorageMountCard.kt:308:9 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/extensions/workspace/WorkspaceTerminalSession.kt:186:71 'static field SHOW_IMPLICIT: Int' is deprecated. Deprecated in Java.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/extensions/workspace/WorkspaceVM.kt:27:13 Unused return value of 'runCatching'. It was coerced to 'Unit' due to a functional parameter type.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/extensions/workspace/WorkspaceVM.kt:33:13 Unused return value of 'runCatching'. It was coerced to 'Unit' due to a functional parameter type.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/history/HistoryPage.kt:294:9 'fun ListItem(headlineContent: ComposableFunction0<Unit>, modifier: Modifier = ..., overlineContent: ComposableFunction0<Unit>? = ..., supportingContent: ComposableFunction0<Unit>? = ..., leadingContent: ComposableFunction0<Unit>? = ..., trailingContent: ComposableFunction0<Unit>? = ..., colors: ListItemColors = ..., tonalElevation: Dp = ..., shadowElevation: Dp = ...): Unit' is deprecated. Use the overload where `headlineContent` is now a trailing `content` lambda.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/imggen/ImgGenPage.kt:548:28 'val LocalClipboardManager: ProvidableCompositionLocal<ClipboardManager>' is deprecated. Use LocalClipboard instead which supports suspend functions.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/setting/SettingMcpDetailPage.kt:579:80 'fun interface VisualTransformation : Any' is deprecated. The TextField flavors that use VisualTransformation are deprecated. Please refer to OutputTransformation.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/setting/SettingMcpDetailPage.kt:579:111 'constructor(mask: Char = ...): PasswordVisualTransformation' is deprecated. The TextField flavors that use VisualTransformation are deprecated. Please refer to BasicSecureTextField and other SecureTextField composables for password inputs.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/setting/SettingPreferencesGeneralPage.kt:193:29 'fun Slider(value: Float, onValueChange: (Float) -> Unit, modifier: Modifier = ..., enabled: Boolean = ..., valueRange: ClosedFloatingPointRange<Float> = ..., steps: Int = ..., onValueChangeFinished: (() -> Unit)? = ..., colors: SliderColors = ..., interactionSource: MutableInteractionSource = ...): Unit' is deprecated. Use the Slider overload that accepts SliderState, onValueChange, and onValueChangeFinished instead.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/setting/SettingPreferencesGeneralPage.kt:309:29 'fun Slider(value: Float, onValueChange: (Float) -> Unit, modifier: Modifier = ..., enabled: Boolean = ..., valueRange: ClosedFloatingPointRange<Float> = ..., steps: Int = ..., onValueChangeFinished: (() -> Unit)? = ..., colors: SliderColors = ..., interactionSource: MutableInteractionSource = ...): Unit' is deprecated. Use the Slider overload that accepts SliderState, onValueChange, and onValueChangeFinished instead.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/setting/SettingPreferencesGeneralPage.kt:335:29 'fun Slider(value: Float, onValueChange: (Float) -> Unit, modifier: Modifier = ..., enabled: Boolean = ..., valueRange: ClosedFloatingPointRange<Float> = ..., steps: Int = ..., onValueChangeFinished: (() -> Unit)? = ..., colors: SliderColors = ..., interactionSource: MutableInteractionSource = ...): Unit' is deprecated. Use the Slider overload that accepts SliderState, onValueChange, and onValueChangeFinished instead.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/setting/SettingPreferencesGeneralPage.kt:358:25 'fun Slider(value: Float, onValueChange: (Float) -> Unit, modifier: Modifier = ..., enabled: Boolean = ..., valueRange: ClosedFloatingPointRange<Float> = ..., steps: Int = ..., onValueChangeFinished: (() -> Unit)? = ..., colors: SliderColors = ..., interactionSource: MutableInteractionSource = ...): Unit' is deprecated. Use the Slider overload that accepts SliderState, onValueChange, and onValueChangeFinished instead.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/setting/SettingPreferencesNetworkPage.kt:214:29 'fun interface VisualTransformation : Any' is deprecated. The TextField flavors that use VisualTransformation are deprecated. Please refer to OutputTransformation.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/setting/SettingPreferencesNetworkPage.kt:216:29 'constructor(mask: Char = ...): PasswordVisualTransformation' is deprecated. The TextField flavors that use VisualTransformation are deprecated. Please refer to BasicSecureTextField and other SecureTextField composables for password inputs.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/setting/SettingPreferencesUIPage.kt:164:25 'fun Slider(value: Float, onValueChange: (Float) -> Unit, modifier: Modifier = ..., enabled: Boolean = ..., valueRange: ClosedFloatingPointRange<Float> = ..., steps: Int = ..., onValueChangeFinished: (() -> Unit)? = ..., colors: SliderColors = ..., interactionSource: MutableInteractionSource = ...): Unit' is deprecated. Use the Slider overload that accepts SliderState, onValueChange, and onValueChangeFinished instead.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/setting/SettingPreferencesUIPage.kt:339:25 'fun Slider(value: Float, onValueChange: (Float) -> Unit, modifier: Modifier = ..., enabled: Boolean = ..., valueRange: ClosedFloatingPointRange<Float> = ..., steps: Int = ..., onValueChangeFinished: (() -> Unit)? = ..., colors: SliderColors = ..., interactionSource: MutableInteractionSource = ...): Unit' is deprecated. Use the Slider overload that accepts SliderState, onValueChange, and onValueChangeFinished instead.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/setting/SettingThemePage.kt:323:5 'fun ListItem(headlineContent: ComposableFunction0<Unit>, modifier: Modifier = ..., overlineContent: ComposableFunction0<Unit>? = ..., supportingContent: ComposableFunction0<Unit>? = ..., leadingContent: ComposableFunction0<Unit>? = ..., trailingContent: ComposableFunction0<Unit>? = ..., colors: ListItemColors = ..., tonalElevation: Dp = ..., shadowElevation: Dp = ...): Unit' is deprecated. Use the overload where `headlineContent` is now a trailing `content` lambda.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/setting/SettingThemePage.kt:590:21 'fun Slider(value: Float, onValueChange: (Float) -> Unit, modifier: Modifier = ..., enabled: Boolean = ..., valueRange: ClosedFloatingPointRange<Float> = ..., steps: Int = ..., onValueChangeFinished: (() -> Unit)? = ..., colors: SliderColors = ..., interactionSource: MutableInteractionSource = ...): Unit' is deprecated. Use the Slider overload that accepts SliderState, onValueChange, and onValueChangeFinished instead.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/setting/SettingThemePage.kt:601:21 'fun Slider(value: Float, onValueChange: (Float) -> Unit, modifier: Modifier = ..., enabled: Boolean = ..., valueRange: ClosedFloatingPointRange<Float> = ..., steps: Int = ..., onValueChangeFinished: (() -> Unit)? = ..., colors: SliderColors = ..., interactionSource: MutableInteractionSource = ...): Unit' is deprecated. Use the Slider overload that accepts SliderState, onValueChange, and onValueChangeFinished instead.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/setting/SettingThemePage.kt:612:21 'fun Slider(value: Float, onValueChange: (Float) -> Unit, modifier: Modifier = ..., enabled: Boolean = ..., valueRange: ClosedFloatingPointRange<Float> = ..., steps: Int = ..., onValueChangeFinished: (() -> Unit)? = ..., colors: SliderColors = ..., interactionSource: MutableInteractionSource = ...): Unit' is deprecated. Use the Slider overload that accepts SliderState, onValueChange, and onValueChangeFinished instead.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/setting/SettingWebPage.kt:79:28 'val LocalClipboardManager: ProvidableCompositionLocal<ClipboardManager>' is deprecated. Use LocalClipboard instead which supports suspend functions.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/setting/SettingWebPage.kt:287:37 'fun interface VisualTransformation : Any' is deprecated. The TextField flavors that use VisualTransformation are deprecated. Please refer to OutputTransformation.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/setting/SettingWebPage.kt:289:37 'constructor(mask: Char = ...): PasswordVisualTransformation' is deprecated. The TextField flavors that use VisualTransformation are deprecated. Please refer to BasicSecureTextField and other SecureTextField composables for password inputs.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/setting/components/ProviderConfigure.kt:276:56 'constructor(mask: Char = ...): PasswordVisualTransformation' is deprecated. The TextField flavors that use VisualTransformation are deprecated. Please refer to BasicSecureTextField and other SecureTextField composables for password inputs.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/setting/components/ProviderConfigure.kt:276:92 'fun interface VisualTransformation : Any' is deprecated. The TextField flavors that use VisualTransformation are deprecated. Please refer to OutputTransformation.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/setting/components/QuotaQueryOption.kt:176:95 Cast is redundant.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/setting/components/TTSProviderConfigure.kt:1276:52 'fun interface VisualTransformation : Any' is deprecated. The TextField flavors that use VisualTransformation are deprecated. Please refer to OutputTransformation.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/setting/components/TTSProviderConfigure.kt:1276:83 'constructor(mask: Char = ...): PasswordVisualTransformation' is deprecated. The TextField flavors that use VisualTransformation are deprecated. Please refer to BasicSecureTextField and other SecureTextField composables for password inputs.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/share/handler/ShareHandlerPage.kt:98:21 'fun ListItem(headlineContent: ComposableFunction0<Unit>, modifier: Modifier = ..., overlineContent: ComposableFunction0<Unit>? = ..., supportingContent: ComposableFunction0<Unit>? = ..., leadingContent: ComposableFunction0<Unit>? = ..., trailingContent: ComposableFunction0<Unit>? = ..., colors: ListItemColors = ..., tonalElevation: Dp = ..., shadowElevation: Dp = ...): Unit' is deprecated. Use the overload where `headlineContent` is now a trailing `content` lambda.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/utils/ContextUtil.kt:85:16 'fun unsafeCheckOpNoThrow(p0: String, p1: Int, p2: String): Int' is deprecated. Deprecated in Java.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/utils/ContextUtil.kt:203:49 'static field ACTION_MEDIA_SCANNER_SCAN_FILE: String' is deprecated. Deprecated in Java.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/utils/ContextUtil.kt:256:49 'static field ACTION_MEDIA_SCANNER_SCAN_FILE: String' is deprecated. Deprecated in Java.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/web/NsdServiceRegistrar.kt:118:41 'val connectionInfo: WifiInfo!' is deprecated. Deprecated in Java.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/web/NsdServiceRegistrar.kt:119:35 'val ipAddress: Int' is deprecated. Deprecated in Java.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/web/routes/FilesRoutes.kt:69:26 'val dispose: () -> Unit' is deprecated. Use release instead.

> Task :app:processGithubReleaseJavaRes
> Task :app:mergeGithubReleaseJavaResource
> Task :app:compileGithubReleaseJavaWithJavac
> Task :app:mergeGithubReleaseGeneratedProguardFiles
> Task :app:generateGithubReleaseLintVitalReportModel
> Task :app:expandGithubReleaseArtProfileWildcards
> Task :app:produceGithubReleaseComposeMapping
> Task :app:reportGithubReleaseComposeMappingErrors
> Task :app:lintVitalAnalyzeGithubRelease
> Task :app:minifyGithubReleaseWithR8
> Task :app:lintVitalReportGithubRelease
> Task :app:lintVitalGithubRelease
> Task :app:convertShrunkResourcesToBinaryGithubRelease
> Task :app:optimizeGithubReleaseResources
> Task :app:mergeGithubReleaseComposeMapping
> Task :app:compileGithubReleaseArtProfile
> Task :app:packageGithubRelease
> Task :app:assembleGithubRelease
> Task :app:createGithubReleaseApkListingFileRedirect
> Task :app:uploadCrashlyticsMappingFileGithubRelease

[Incubating] Problems report is available at: file:///home/runner/work/ai-stack/ai-stack/upstream/build/reports/problems/problems-report.html

BUILD SUCCESSFUL in 7m 9s
516 actionable tasks: 516 executed
Configuration cache entry stored.
```

## publish

```
https://github.com/thekidwhodoshit/ai-stack/releases/tag/aistack/3.4.0-pda361f7b
```

