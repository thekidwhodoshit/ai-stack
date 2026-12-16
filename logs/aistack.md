# aistack

- run: 49694263351, attempt 1
- at: 2026-12-16T01:45:42Z
- commit: 4db6d81e1adf6e1d6df43e057297c71b3e6afafb
- result: success

## resolve

```
upstream base:   3.4.0
upstream newest: 3.4.0
version code: 316
version name: 3.4.0-4db6d81
release tag:  aistack/4db6d81
```

## signing

```
signing key restored
```

## gservices

```
placeholder written; package_name must match the applicationId (dev.aistack) or the google-services plugin fails
```

## assemble

```
> Task :document:writeReleaseAarMetadata
> Task :material3:writeReleaseAarMetadata
> Task :mediagen:writeReleaseAarMetadata
> Task :oauth:writeReleaseAarMetadata
> Task :search:writeReleaseAarMetadata
> Task :speech:writeReleaseAarMetadata
> Task :terminal:writeReleaseAarMetadata
> Task :ui:writeReleaseAarMetadata
> Task :web:writeReleaseAarMetadata
> Task :workspace:writeReleaseAarMetadata
> Task :app:mergeGithubReleaseArtProfile
> Task :app:compileGithubReleaseNavigationResources
> Task :app:checkGithubReleaseAarMetadata
> Task :app:createGithubReleaseCompatibleScreenManifests
> Task :ai:extractDeepLinksRelease
> Task :ai:processReleaseManifest
> Task :app:extractDeepLinksGithubRelease
> Task :common:extractDeepLinksRelease
> Task :common:processReleaseManifest
> Task :document:extractDeepLinksRelease
> Task :document:processReleaseManifest
> Task :material3:extractDeepLinksRelease
> Task :app:packageGithubReleaseResources
> Task :material3:processReleaseManifest
> Task :mediagen:extractDeepLinksRelease
> Task :mediagen:processReleaseManifest
> Task :oauth:extractDeepLinksRelease
> Task :app:parseGithubReleaseLocalResources
> Task :oauth:processReleaseManifest
> Task :search:extractDeepLinksRelease
> Task :search:processReleaseManifest
> Task :speech:extractDeepLinksRelease
> Task :speech:processReleaseManifest
> Task :terminal:extractDeepLinksRelease
> Task :app:generateGithubReleaseRFile
> Task :terminal:processReleaseManifest
> Task :ui:extractDeepLinksRelease
> Task :web:extractDeepLinksRelease
> Task :ui:processReleaseManifest
> Task :web:processReleaseManifest
> Task :workspace:extractDeepLinksRelease
> Task :common:mapReleaseSourceSetPaths
> Task :workspace:processReleaseManifest
> Task :common:compileReleaseLibraryResources
> Task :document:mapReleaseSourceSetPaths
> Task :document:compileReleaseLibraryResources
> Task :material3:mapReleaseSourceSetPaths
> Task :material3:compileReleaseLibraryResources
> Task :mediagen:mapReleaseSourceSetPaths
> Task :mediagen:compileReleaseLibraryResources
> Task :oauth:mapReleaseSourceSetPaths
> Task :oauth:compileReleaseLibraryResources
> Task :search:mapReleaseSourceSetPaths
> Task :search:compileReleaseLibraryResources
> Task :speech:mapReleaseSourceSetPaths
> Task :speech:compileReleaseLibraryResources
> Task :terminal:mapReleaseSourceSetPaths
> Task :terminal:compileReleaseLibraryResources
> Task :ui:mapReleaseSourceSetPaths
> Task :ui:compileReleaseLibraryResources
> Task :web:mapReleaseSourceSetPaths
> Task :web:compileReleaseLibraryResources
> Task :workspace:mapReleaseSourceSetPaths
> Task :workspace:compileReleaseLibraryResources
> Task :common:bundleLibRuntimeToJarRelease
> Task :document:bundleLibRuntimeToJarRelease

> Task :ai:compileReleaseKotlin
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/Message.kt:303:30 'data class ToolCall : UIMessagePart' is deprecated. Use UIMessagePart.Tool instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/Message.kt:304:30 'data class ToolResult : UIMessagePart' is deprecated. Use UIMessagePart.Tool instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/Message.kt:305:30 'data object Search : UIMessagePart' is deprecated. Deprecated.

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
> Task :app:processGithubReleaseMainManifest
> Task :material3:processReleaseJavaRes
> Task :mediagen:processReleaseJavaRes
> Task :oauth:processReleaseJavaRes
> Task :speech:processReleaseJavaRes
> Task :terminal:processReleaseJavaRes NO-SOURCE
> Task :ui:processReleaseJavaRes
> Task :web:processReleaseJavaRes
> Task :workspace:processReleaseJavaRes
> Task :app:processGithubReleaseManifest
> Task :app:mergeGithubReleaseStartupProfile
> Task :ai:generateReleaseAssets UP-TO-DATE
> Task :ai:mergeReleaseAssets
> Task :app:generateGithubReleaseAssets UP-TO-DATE
> Task :common:generateReleaseAssets UP-TO-DATE
> Task :app:processGithubReleaseManifestForPackage
> Task :document:generateReleaseAssets UP-TO-DATE
> Task :common:mergeReleaseAssets
> Task :material3:generateReleaseAssets UP-TO-DATE
> Task :material3:mergeReleaseAssets
> Task :mediagen:generateReleaseAssets UP-TO-DATE
> Task :document:mergeReleaseAssets
> Task :oauth:generateReleaseAssets UP-TO-DATE
> Task :oauth:mergeReleaseAssets
> Task :search:generateReleaseAssets UP-TO-DATE
> Task :mediagen:mergeReleaseAssets
> Task :speech:generateReleaseAssets UP-TO-DATE
> Task :speech:mergeReleaseAssets
> Task :terminal:generateReleaseAssets UP-TO-DATE
> Task :search:mergeReleaseAssets
> Task :ui:generateReleaseAssets UP-TO-DATE
> Task :terminal:mergeReleaseAssets
> Task :web:generateReleaseAssets UP-TO-DATE
> Task :ui:mergeReleaseAssets
> Task :workspace:generateReleaseAssets UP-TO-DATE
> Task :web:mergeReleaseAssets
> Task :workspace:mergeReleaseAssets
> Task :ai:extractProguardFiles
> Task :common:createFullJarRelease
> Task :common:extractProguardFiles

> Task :ai:compileReleaseKotlin
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/UIMessagePart.kt:140:26 'data class ToolCall : UIMessagePart' is deprecated. Use UIMessagePart.Tool instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/UIMessagePart.kt:140:37 'data class ToolCall : UIMessagePart' is deprecated. Use UIMessagePart.Tool instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/UIMessagePart.kt:141:20 'constructor(toolCallId: String, toolName: String, arguments: String, approvalState: ToolApprovalState = ..., metadata: JsonObject? = ...): UIMessagePart.ToolCall' is deprecated. Use UIMessagePart.Tool instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/util/ErrorParser.kt:46:9 'when' is exhaustive so 'else' is redundant here.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/util/RequestLog.kt:55:11 Unused return value of 'getOrNull'.

> Task :app:mergeGithubReleaseAssets
> Task :ai:processReleaseJavaRes
> Task :common:generateReleaseLintModel
> Task :common:prepareLintJarForPublish
> Task :app:compressGithubReleaseAssets
> Task :common:extractDeepLinksForAarRelease
> Task :common:checkReleaseAarMetadata
> Task :common:mergeReleaseConsumerProguardFiles
> Task :common:extractReleaseAnnotations
> Task :common:writeReleaseLintModelMetadata
> Task :ai:prepareLintJarForPublish
> Task :document:createFullJarRelease
> Task :document:extractProguardFiles
> Task :document:generateReleaseLintModel
> Task :document:prepareLintJarForPublish
> Task :material3:createFullJarRelease
> Task :material3:extractProguardFiles
> Task :common:mergeReleaseJavaResource
> Task :common:syncReleaseLibJars
> Task :common:bundleReleaseLocalLintAar
> Task :ai:compileReleaseJavaWithJavac
> Task :ai:mergeReleaseGeneratedProguardFiles
> Task :ai:bundleLibCompileToJarRelease
> Task :ai:exportReleaseConsumerProguardFiles
> Task :material3:generateReleaseLintModel
> Task :ai:bundleLibRuntimeToJarRelease
> Task :ai:generateReleaseLintVitalModel
> Task :ai:createFullJarRelease
> Task :ai:generateReleaseLintModel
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
> Task :speech:generateReleaseLintModel
> Task :speech:prepareLintJarForPublish
> Task :terminal:createFullJarRelease
> Task :terminal:extractProguardFiles
> Task :terminal:generateReleaseLintModel
> Task :terminal:prepareLintJarForPublish
> Task :ui:createFullJarRelease
> Task :ui:extractProguardFiles
> Task :ui:generateReleaseLintModel
> Task :ui:prepareLintJarForPublish
> Task :web:createFullJarRelease
> Task :web:extractProguardFiles
> Task :web:generateReleaseLintModel
> Task :web:prepareLintJarForPublish
> Task :workspace:createFullJarRelease
> Task :workspace:extractProguardFiles
> Task :workspace:generateReleaseLintModel
> Task :workspace:prepareLintJarForPublish
> Task :search:checkReleaseAarMetadata
> Task :search:extractDeepLinksForAarRelease
> Task :search:extractReleaseAnnotations
> Task :ai:checkReleaseAarMetadata
> Task :app:mergeGithubReleaseResources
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
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/search/src/main/java/me/rerere/search/GrokSearchService.kt:136:74 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/search/src/main/java/me/rerere/search/LinkUpService.kt:107:74 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/search/src/main/java/me/rerere/search/LinkUpService.kt:151:74 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/search/src/main/java/me/rerere/search/MetasoSearchService.kt:76:44 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/search/src/main/java/me/rerere/search/MetasoSearchService.kt:97:46 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/search/src/main/java/me/rerere/search/PerplexitySearchService.kt:117:74 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/search/src/main/java/me/rerere/search/RikkaHubSearchService.kt:85:74 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/search/src/main/java/me/rerere/search/SearXNGService.kt:114:46 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/search/src/main/java/me/rerere/search/ZhipuSearchService.kt:75:44 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/search/src/main/java/me/rerere/search/ZhipuSearchService.kt:95:38 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.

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
> Task :app:kspGithubReleaseKotlin
> Task :app:collectGithubReleaseDependencies
> Task :app:sdkGithubReleaseDependencyData
> Task :app:validateSigningGithubRelease
> Task :app:writeGithubReleaseAppMetadata
> Task :app:writeGithubReleaseSigningConfigVersions
> Task :workspace:lintVitalAnalyzeRelease
> Task :ui:lintVitalAnalyzeRelease
> Task :app:compileGithubReleaseKotlin
w: Opt-in requirement marker 'androidx.navigation3.runtime.ExperimentalNavigation3Api' is unresolved. Make sure it's present in the module dependencies.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/github/java/me/rerere/rikkahub/phoneuse/GestureIndicator.kt:70:9 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/github/java/me/rerere/rikkahub/phoneuse/PhoneUseAccessibilityService.kt:116:62 'var isChecked: Boolean' is deprecated. Deprecated in Java.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/RikkaHubApp.kt:198:13 Unused return value of 'runCatching'. It was coerced to 'Unit' due to a functional parameter type.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/RouteActivity.kt:238:33 This declaration needs opt-in. Its usage should be marked with '@coil3.annotation.ExperimentalCoilApi' or '@OptIn(coil3.annotation.ExperimentalCoilApi::class)'
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/RouteActivity.kt:240:55 This declaration needs opt-in. Its usage should be marked with '@coil3.annotation.ExperimentalCoilApi' or '@OptIn(coil3.annotation.ExperimentalCoilApi::class)'
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/local/CalendarTool.kt:433:5 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/local/CalendarTool.kt:434:5 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/local/CalendarTool.kt:435:5 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/local/CalendarTool.kt:436:5 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/local/ScreenTimeTool.kt:271:5 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/local/ScreenTimeTool.kt:272:5 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/local/ScreenTimeTool.kt:273:5 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/local/ScreenTimeTool.kt:274:5 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/files/FilesManager.kt:379:13 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/files/MediaCreationFiles.kt:129:13 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/S3Sync.kt:28:41 Unused return value of 'getOrThrow'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/webdav/WebDavClient.kt:377:43 Unnecessary non-null assertion (!!) on a non-null receiver of type 'String'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/webdav/WebDavClient.kt:381:51 Unnecessary non-null assertion (!!) on a non-null receiver of type 'String'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/webdav/WebDavSync.kt:28:36 Unused return value of 'getOrThrow'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/components/ai/FilesPicker.kt:272:87 Unnecessary safe call on a receiver of non-null type 'WorkspaceEntity'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/components/ai/ModelList.kt:722:14 This declaration is in a preview state and can be changed in a backwards-incompatible manner with a best-effort migration. Its usage should be marked with '@kotlinx.coroutines.FlowPreview' or '@OptIn(kotlinx.coroutines.FlowPreview::class)' if you accept the drawback of relying on preview API
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/components/ai/completion/WorkspaceCompletionProvider.kt:165:15 Unused return value of 'fold'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/components/message/ChatMessageEditedFiles.kt:86:13 Unused return value of 'runCatching'. It was coerced to 'Unit' due to a functional parameter type.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/components/message/ChatMessageEditedFiles.kt:175:29 Unused return value of 'runCatching'. It was coerced to 'Unit' due to a functional parameter type.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/components/richtext/MaterialMarkdown.kt:210:25 Unused return value of 'runCatching'. It was coerced to 'Unit' due to a functional parameter type.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/components/ui/VideoPlayerDialog.kt:114:29 Unused return value of 'runCatching'. It was coerced to 'Unit' due to a functional parameter type.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/chat/ChatPage.kt:157:30 'fun currentWindowDpSize(): DpSize' is deprecated. Going to be removed in the next version. Prefer LocalWindowInfo instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/extensions/workspace/SshTerminalTransport.kt:88:31 Unused return value of 'runCatching'. It was coerced to 'Unit' due to a functional parameter type.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/extensions/workspace/WorkspaceDetailPage.kt:303:41 Unused return value of 'runCatching'. It was coerced to 'Unit' due to a functional parameter type.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/extensions/workspace/WorkspaceDetailVM.kt:94:42 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/extensions/workspace/WorkspaceStorageMountCard.kt:308:9 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/extensions/workspace/WorkspaceTerminalSession.kt:186:71 'static field SHOW_IMPLICIT: Int' is deprecated. Deprecated in Java.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/extensions/workspace/WorkspaceVM.kt:27:13 Unused return value of 'runCatching'. It was coerced to 'Unit' due to a functional parameter type.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/extensions/workspace/WorkspaceVM.kt:33:13 Unused return value of 'runCatching'. It was coerced to 'Unit' due to a functional parameter type.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/utils/ContextUtil.kt:85:16 'fun unsafeCheckOpNoThrow(p0: String, p1: Int, p2: String): Int' is deprecated. Deprecated in Java.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/utils/ContextUtil.kt:203:49 'static field ACTION_MEDIA_SCANNER_SCAN_FILE: String' is deprecated. Deprecated in Java.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/utils/ContextUtil.kt:256:49 'static field ACTION_MEDIA_SCANNER_SCAN_FILE: String' is deprecated. Deprecated in Java.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/web/NsdServiceRegistrar.kt:118:41 'val connectionInfo: WifiInfo!' is deprecated. Deprecated in Java.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/web/NsdServiceRegistrar.kt:119:35 'val ipAddress: Int' is deprecated. Deprecated in Java.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/web/routes/FilesRoutes.kt:69:26 'val dispose: () -> Unit' is deprecated. Use release instead.

> Task :app:processGithubReleaseJavaRes
> Task :app:compileGithubReleaseJavaWithJavac
> Task :app:mergeGithubReleaseGeneratedProguardFiles
> Task :app:mergeGithubReleaseJavaResource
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

[Incubating] Problems report is available at: file:///home/runner/work/ai-stack/ai-stack/rikkahub/build/reports/problems/problems-report.html

BUILD SUCCESSFUL in 7m 52s
516 actionable tasks: 516 executed
Configuration cache entry stored.
```

## publish

```
https://github.com/thekidwhodoshit/ai-stack/releases/tag/aistack/4db6d81
```

