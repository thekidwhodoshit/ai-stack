# aistack

- run: 49985969077, attempt 1
- at: 2026-12-17T05:52:56Z
- commit: 0e0f1cac6f9e39ddcd1f389ce216b1358708e29b
- result: success

## resolve

```
upstream base:   3.4.0
upstream newest: 3.4.0
version code: 383
version name: 3.4.0-0e0f1ca
release tag:  aistack/0e0f1ca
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
> Task :app:injectCrashlyticsVersionControlInfoGithubRelease
> Task :app:processGithubReleaseGoogleServices
> Task :app:extractGithubReleaseSupportedLocales
> Task :app:mapGithubReleaseSourceSetPaths
> Task :common:extractReleaseSupportedLocales
> Task :document:extractReleaseSupportedLocales
> Task :material3:extractReleaseSupportedLocales
> Task :mediagen:extractReleaseSupportedLocales
> Task :oauth:extractReleaseSupportedLocales
> Task :search:extractReleaseSupportedLocales
> Task :speech:extractReleaseSupportedLocales
> Task :terminal:extractReleaseSupportedLocales
> Task :ui:extractReleaseSupportedLocales
> Task :web:extractReleaseSupportedLocales
> Task :workspace:extractReleaseSupportedLocales

> Task :terminal:compileReleaseJavaWithJavac
Note: /home/runner/work/ai-stack/ai-stack/rikkahub/terminal/src/main/java/com/termux/terminal/TerminalSession.java uses or overrides a deprecated API.
Note: Recompile with -Xlint:deprecation for details.

> Task :terminal:mergeReleaseGeneratedProguardFiles
> Task :terminal:exportReleaseConsumerProguardFiles
> Task :app:generateGithubReleaseResources
> Task :app:generateGithubReleaseLocaleConfig
> Task :app:processGithubReleaseNavigationResources
> Task :document:bundleLibCompileToJarRelease
> Task :material3:bundleLibCompileToJarRelease
> Task :mediagen:bundleLibCompileToJarRelease
> Task :speech:bundleLibCompileToJarRelease
> Task :terminal:bundleLibCompileToJarRelease
> Task :ui:bundleLibCompileToJarRelease
> Task :web:bundleLibCompileToJarRelease
> Task :workspace:bundleLibCompileToJarRelease
> Task :app:javaPreCompileGithubRelease
> Task :ai:prepareReleaseArtProfile
> Task :common:prepareReleaseArtProfile
> Task :app:packageGithubReleaseResources
> Task :oauth:compileReleaseKotlin
> Task :document:prepareReleaseArtProfile
> Task :oauth:compileReleaseJavaWithJavac NO-SOURCE
> Task :material3:prepareReleaseArtProfile
> Task :oauth:mergeReleaseGeneratedProguardFiles
> Task :oauth:bundleLibCompileToJarRelease
> Task :oauth:exportReleaseConsumerProguardFiles
> Task :mediagen:prepareReleaseArtProfile
> Task :oauth:prepareReleaseArtProfile
> Task :search:prepareReleaseArtProfile
> Task :speech:prepareReleaseArtProfile
> Task :terminal:prepareReleaseArtProfile
> Task :ui:prepareReleaseArtProfile
> Task :web:prepareReleaseArtProfile
> Task :workspace:prepareReleaseArtProfile
> Task :ai:mapReleaseSourceSetPaths
> Task :ai:compileReleaseLibraryResources
> Task :ai:writeReleaseAarMetadata
> Task :app:parseGithubReleaseLocalResources
> Task :common:writeReleaseAarMetadata
> Task :app:generateGithubReleaseRFile
> Task :document:writeReleaseAarMetadata
> Task :mediagen:writeReleaseAarMetadata
> Task :oauth:writeReleaseAarMetadata
> Task :material3:writeReleaseAarMetadata
> Task :speech:writeReleaseAarMetadata
> Task :search:writeReleaseAarMetadata
> Task :terminal:writeReleaseAarMetadata
> Task :ui:writeReleaseAarMetadata
> Task :web:writeReleaseAarMetadata
> Task :workspace:writeReleaseAarMetadata
> Task :app:compileGithubReleaseNavigationResources
> Task :app:mergeGithubReleaseArtProfile
> Task :app:createGithubReleaseCompatibleScreenManifests
> Task :ai:extractDeepLinksRelease
> Task :app:checkGithubReleaseAarMetadata
> Task :ai:processReleaseManifest
> Task :app:extractDeepLinksGithubRelease
> Task :common:extractDeepLinksRelease
> Task :document:extractDeepLinksRelease
> Task :common:processReleaseManifest
> Task :material3:extractDeepLinksRelease
> Task :document:processReleaseManifest
> Task :mediagen:extractDeepLinksRelease
> Task :material3:processReleaseManifest
> Task :oauth:extractDeepLinksRelease
> Task :mediagen:processReleaseManifest
> Task :oauth:processReleaseManifest
> Task :search:extractDeepLinksRelease
> Task :search:processReleaseManifest
> Task :speech:extractDeepLinksRelease
> Task :terminal:extractDeepLinksRelease
> Task :speech:processReleaseManifest
> Task :terminal:processReleaseManifest
> Task :ui:extractDeepLinksRelease
> Task :web:extractDeepLinksRelease
> Task :ui:processReleaseManifest
> Task :workspace:extractDeepLinksRelease
> Task :web:processReleaseManifest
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
> Task :app:processGithubReleaseMainManifest
> Task :speech:processReleaseJavaRes
> Task :terminal:processReleaseJavaRes NO-SOURCE
> Task :ui:processReleaseJavaRes
> Task :app:processGithubReleaseManifest
> Task :app:processGithubReleaseManifestForPackage
> Task :web:processReleaseJavaRes
> Task :workspace:processReleaseJavaRes
> Task :ai:generateReleaseAssets UP-TO-DATE
> Task :ai:mergeReleaseAssets
> Task :app:generateGithubReleaseAssets UP-TO-DATE
> Task :common:generateReleaseAssets UP-TO-DATE
> Task :app:mergeGithubReleaseStartupProfile
> Task :document:generateReleaseAssets UP-TO-DATE
> Task :common:mergeReleaseAssets
> Task :material3:generateReleaseAssets UP-TO-DATE
> Task :material3:mergeReleaseAssets
> Task :mediagen:generateReleaseAssets UP-TO-DATE
> Task :document:mergeReleaseAssets
> Task :oauth:generateReleaseAssets UP-TO-DATE
> Task :mediagen:mergeReleaseAssets
> Task :search:generateReleaseAssets UP-TO-DATE
> Task :oauth:mergeReleaseAssets
> Task :speech:generateReleaseAssets UP-TO-DATE
> Task :search:mergeReleaseAssets
> Task :terminal:generateReleaseAssets UP-TO-DATE
> Task :speech:mergeReleaseAssets
> Task :ui:generateReleaseAssets UP-TO-DATE
> Task :ui:mergeReleaseAssets
> Task :web:generateReleaseAssets UP-TO-DATE
> Task :terminal:mergeReleaseAssets
> Task :workspace:generateReleaseAssets UP-TO-DATE
> Task :web:mergeReleaseAssets
> Task :workspace:mergeReleaseAssets
> Task :ai:extractProguardFiles
> Task :common:createFullJarRelease
> Task :common:extractProguardFiles
> Task :app:mergeGithubReleaseAssets
> Task :common:generateReleaseLintModel
> Task :common:prepareLintJarForPublish
> Task :app:compressGithubReleaseAssets
> Task :common:extractDeepLinksForAarRelease
> Task :common:checkReleaseAarMetadata
> Task :common:extractReleaseAnnotations
> Task :common:mergeReleaseConsumerProguardFiles
> Task :common:writeReleaseLintModelMetadata
> Task :ai:prepareLintJarForPublish
> Task :document:createFullJarRelease
> Task :document:extractProguardFiles
> Task :document:generateReleaseLintModel
> Task :document:prepareLintJarForPublish
> Task :material3:createFullJarRelease
> Task :material3:extractProguardFiles
> Task :common:mergeReleaseJavaResource
> Task :material3:generateReleaseLintModel
> Task :material3:prepareLintJarForPublish
> Task :mediagen:createFullJarRelease
> Task :mediagen:extractProguardFiles
> Task :common:syncReleaseLibJars
> Task :common:bundleReleaseLocalLintAar
> Task :mediagen:generateReleaseLintModel
> Task :mediagen:prepareLintJarForPublish
> Task :oauth:createFullJarRelease
> Task :oauth:prepareLintJarForPublish
> Task :oauth:extractProguardFiles
> Task :search:extractProguardFiles
> Task :search:prepareLintJarForPublish
> Task :speech:createFullJarRelease
> Task :speech:extractProguardFiles
> Task :oauth:generateReleaseLintModel
> Task :speech:prepareLintJarForPublish
> Task :terminal:createFullJarRelease
> Task :speech:generateReleaseLintModel
> Task :terminal:prepareLintJarForPublish
> Task :terminal:extractProguardFiles
> Task :ui:createFullJarRelease
> Task :ui:extractProguardFiles
> Task :terminal:generateReleaseLintModel
> Task :ui:prepareLintJarForPublish
> Task :web:createFullJarRelease
> Task :web:extractProguardFiles
> Task :web:generateReleaseLintModel
> Task :web:prepareLintJarForPublish
> Task :workspace:createFullJarRelease
> Task :workspace:extractProguardFiles
> Task :workspace:generateReleaseLintModel
> Task :ui:generateReleaseLintModel
> Task :workspace:prepareLintJarForPublish
> Task :search:extractDeepLinksForAarRelease
> Task :search:checkReleaseAarMetadata
> Task :ai:extractDeepLinksForAarRelease
> Task :ai:checkReleaseAarMetadata
> Task :web:checkReleaseAarMetadata
> Task :web:extractDeepLinksForAarRelease
> Task :ai:extractReleaseAnnotations
> Task :web:mergeReleaseConsumerProguardFiles
> Task :web:extractReleaseAnnotations
> Task :document:checkReleaseAarMetadata
> Task :document:extractDeepLinksForAarRelease
> Task :document:extractReleaseAnnotations
> Task :document:mergeReleaseConsumerProguardFiles
> Task :document:mergeReleaseJavaResource
> Task :document:syncReleaseLibJars
> Task :web:mergeReleaseJavaResource
> Task :document:bundleReleaseLocalLintAar
> Task :web:syncReleaseLibJars
> Task :web:bundleReleaseLocalLintAar
> Task :speech:extractDeepLinksForAarRelease
> Task :speech:extractReleaseAnnotations
> Task :speech:mergeReleaseConsumerProguardFiles

> Task :ai:compileReleaseKotlin
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/provider/providers/claude/ClaudeProvider.kt:413:74 Unnecessary safe call on a receiver of non-null type 'Response'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/provider/providers/google/InteractionsAPI.kt:166:95 Unnecessary safe call on a receiver of non-null type 'Response'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/provider/providers/openai/ChatCompletionsAPI.kt:218:74 Unnecessary safe call on a receiver of non-null type 'Response'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/provider/providers/openai/ResponseAPI.kt:213:74 Unnecessary safe call on a receiver of non-null type 'Response'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/Message.kt:303:30 'data class ToolCall : UIMessagePart' is deprecated. Use UIMessagePart.Tool instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/Message.kt:304:30 'data class ToolResult : UIMessagePart' is deprecated. Use UIMessagePart.Tool instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/Message.kt:305:30 'data object Search : UIMessagePart' is deprecated. Deprecated.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/UIMessagePart.kt:140:26 'data class ToolCall : UIMessagePart' is deprecated. Use UIMessagePart.Tool instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/UIMessagePart.kt:140:37 'data class ToolCall : UIMessagePart' is deprecated. Use UIMessagePart.Tool instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/UIMessagePart.kt:141:20 'constructor(toolCallId: String, toolName: String, arguments: String, approvalState: ToolApprovalState = ..., metadata: JsonObject? = ...): UIMessagePart.ToolCall' is deprecated. Use UIMessagePart.Tool instead.

> Task :speech:checkReleaseAarMetadata
> Task :speech:mergeReleaseJavaResource
> Task :speech:syncReleaseLibJars
> Task :mediagen:checkReleaseAarMetadata
> Task :mediagen:extractDeepLinksForAarRelease
> Task :speech:bundleReleaseLocalLintAar
> Task :mediagen:extractReleaseAnnotations
> Task :mediagen:mergeReleaseConsumerProguardFiles
> Task :mediagen:mergeReleaseJavaResource
> Task :material3:checkReleaseAarMetadata
> Task :material3:extractDeepLinksForAarRelease
> Task :material3:extractReleaseAnnotations
> Task :material3:mergeReleaseConsumerProguardFiles
> Task :material3:mergeReleaseJavaResource
> Task :mediagen:syncReleaseLibJars
> Task :mediagen:bundleReleaseLocalLintAar
> Task :app:mergeGithubReleaseResources
> Task :material3:syncReleaseLibJars
> Task :ai:processReleaseJavaRes
> Task :material3:bundleReleaseLocalLintAar
> Task :ai:mergeReleaseJavaResource
> Task :ui:extractDeepLinksForAarRelease
> Task :ui:checkReleaseAarMetadata
> Task :ui:mergeReleaseConsumerProguardFiles
> Task :ui:extractReleaseAnnotations
> Task :workspace:checkReleaseAarMetadata
> Task :ui:mergeReleaseJavaResource
> Task :workspace:extractDeepLinksForAarRelease
> Task :workspace:extractReleaseAnnotations
> Task :workspace:mergeReleaseConsumerProguardFiles
> Task :workspace:mergeReleaseJavaResource
> Task :workspace:syncReleaseLibJars
> Task :ui:syncReleaseLibJars
> Task :workspace:bundleReleaseLocalLintAar
> Task :ui:bundleReleaseLocalLintAar
> Task :terminal:checkReleaseAarMetadata
> Task :terminal:extractDeepLinksForAarRelease
> Task :terminal:extractReleaseAnnotations
> Task :terminal:mergeReleaseConsumerProguardFiles
> Task :terminal:mergeReleaseJavaResource
> Task :terminal:syncReleaseLibJars
> Task :terminal:bundleReleaseLocalLintAar
> Task :oauth:extractDeepLinksForAarRelease
> Task :oauth:extractReleaseAnnotations
> Task :oauth:mergeReleaseConsumerProguardFiles
> Task :oauth:checkReleaseAarMetadata
> Task :oauth:mergeReleaseJavaResource
> Task :ai:writeReleaseLintModelMetadata
> Task :oauth:syncReleaseLibJars
> Task :oauth:bundleReleaseLocalLintAar
> Task :ai:compileReleaseJavaWithJavac
> Task :ai:bundleLibCompileToJarRelease
> Task :app:processGithubReleaseResources
> Task :ai:mergeReleaseGeneratedProguardFiles
> Task :ai:exportReleaseConsumerProguardFiles
> Task :ai:bundleLibRuntimeToJarRelease
> Task :ai:generateReleaseLintVitalModel
> Task :search:compileReleaseKotlin
> Task :search:compileReleaseJavaWithJavac NO-SOURCE
> Task :search:mergeReleaseGeneratedProguardFiles
> Task :search:exportReleaseConsumerProguardFiles
> Task :search:bundleLibCompileToJarRelease
> Task :common:lintVitalAnalyzeRelease
> Task :search:bundleLibRuntimeToJarRelease
> Task :search:processReleaseJavaRes
> Task :ai:createFullJarRelease
> Task :ai:generateReleaseLintModel
> Task :search:createFullJarRelease
> Task :search:generateReleaseLintModel
> Task :search:extractReleaseAnnotations
> Task :search:mergeReleaseConsumerProguardFiles
> Task :search:mergeReleaseJavaResource
> Task :search:syncReleaseLibJars
> Task :search:bundleReleaseLocalLintAar
> Task :ai:mergeReleaseConsumerProguardFiles
> Task :ai:syncReleaseLibJars
> Task :ai:bundleReleaseLocalLintAar
> Task :document:writeReleaseLintModelMetadata
> Task :document:lintVitalAnalyzeRelease
> Task :material3:writeReleaseLintModelMetadata
> Task :material3:lintVitalAnalyzeRelease
> Task :mediagen:writeReleaseLintModelMetadata
> Task :mediagen:lintVitalAnalyzeRelease
> Task :oauth:writeReleaseLintModelMetadata
> Task :ai:lintVitalAnalyzeRelease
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
> Task :app:processGithubReleaseJavaRes
> Task :app:compileGithubReleaseJavaWithJavac
> Task :app:mergeGithubReleaseGeneratedProguardFiles
> Task :app:generateGithubReleaseLintVitalReportModel
> Task :app:mergeGithubReleaseJavaResource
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

BUILD SUCCESSFUL in 8m 23s
516 actionable tasks: 516 executed
Configuration cache entry stored.
```

## warnings

```
Every 'w:' line of the assemble log, one per line.

w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/material3/material-color-utilities/kotlin/dynamiccolor/ColorSpec2025.kt:902:37 Unnecessary non-null assertion (!!) on a non-null receiver of type 'DynamicColor'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/material3/material-color-utilities/kotlin/dynamiccolor/ColorSpec2025.kt:1105:36 Unnecessary non-null assertion (!!) on a non-null receiver of type 'DynamicColor'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/material3/material-color-utilities/kotlin/dynamiccolor/ColorSpec2025.kt:1251:33 Unnecessary non-null assertion (!!) on a non-null receiver of type 'DynamicColor'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/provider/providers/claude/ClaudeProvider.kt:413:74 Unnecessary safe call on a receiver of non-null type 'Response'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/provider/providers/google/InteractionsAPI.kt:166:95 Unnecessary safe call on a receiver of non-null type 'Response'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/provider/providers/openai/ChatCompletionsAPI.kt:218:74 Unnecessary safe call on a receiver of non-null type 'Response'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/provider/providers/openai/ResponseAPI.kt:213:74 Unnecessary safe call on a receiver of non-null type 'Response'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/Message.kt:303:30 'data class ToolCall : UIMessagePart' is deprecated. Use UIMessagePart.Tool instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/Message.kt:304:30 'data class ToolResult : UIMessagePart' is deprecated. Use UIMessagePart.Tool instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/Message.kt:305:30 'data object Search : UIMessagePart' is deprecated. Deprecated.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/UIMessagePart.kt:140:26 'data class ToolCall : UIMessagePart' is deprecated. Use UIMessagePart.Tool instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/UIMessagePart.kt:140:37 'data class ToolCall : UIMessagePart' is deprecated. Use UIMessagePart.Tool instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/UIMessagePart.kt:141:20 'constructor(toolCallId: String, toolName: String, arguments: String, approvalState: ToolApprovalState = ..., metadata: JsonObject? = ...): UIMessagePart.ToolCall' is deprecated. Use UIMessagePart.Tool instead.
```

## publish

```
https://github.com/thekidwhodoshit/ai-stack/releases/tag/aistack/0e0f1ca
```

