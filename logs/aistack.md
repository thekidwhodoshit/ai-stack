# aistack

- run: 52641009909, attempt 1
- at: 2026-12-30T00:08:13Z
- commit: 1c2f7b09eadb1467cb14ebe8e9bc5c169a7576df
- result: failure

## resolve

```
upstream base:   3.5.0
upstream newest: 3.5.0
version code: 714
version name: 3.5.0-714
release tag:  aistack/714
```

## signing

```
signing key restored
```

## gservices

```
placeholder written; package names must match the applicationId (dev.aistack) and the debug suffix (dev.aistack.debug) or the google-services plugin fails
```

## qairt

```
qairt 2.53.0.261127 / HTP v73 jniLibs:
total 115732
-rwxr-xr-x 1 runner runner  5124200 Nov 30 06:46 libQnnHtp.so
-rwxr-xr-x 1 runner runner 91626176 Nov 30 06:46 libQnnHtpPrepare.so
-rwxr-xr-x 1 runner runner 13813000 Nov 30 06:46 libQnnHtpV73Skel.so
-rwxr-xr-x 1 runner runner   815952 Nov 30 06:46 libQnnHtpV73Stub.so
-rwxr-xr-x 1 runner runner  1996232 Nov 30 06:46 libQnnIr.so
-rwxr-xr-x 1 runner runner   796248 Nov 30 06:46 libQnnSaver.so
-rwxr-xr-x 1 runner runner  4319192 Nov 30 06:46 libQnnSystem.so
```

## assemble

```
> Task :mediagen:bundleLibCompileToJarRelease
> Task :oauth:bundleLibCompileToJarRelease
> Task :speech:bundleLibCompileToJarRelease
> Task :terminal:bundleLibCompileToJarRelease
> Task :ui:bundleLibCompileToJarRelease
> Task :web:bundleLibCompileToJarRelease
> Task :workspace:bundleLibCompileToJarRelease
> Task :app:processGithubReleaseNavigationResources
> Task :app:javaPreCompileGithubRelease
> Task :ai:prepareReleaseArtProfile
> Task :common:prepareReleaseArtProfile
> Task :document:prepareReleaseArtProfile
> Task :material3:prepareReleaseArtProfile
> Task :mediagen:prepareReleaseArtProfile
> Task :oauth:prepareReleaseArtProfile
> Task :search:prepareReleaseArtProfile
> Task :searchmob:prepareReleaseArtProfile
> Task :speech:prepareReleaseArtProfile
> Task :terminal:prepareReleaseArtProfile
> Task :ui:prepareReleaseArtProfile
> Task :app:parseGithubReleaseLocalResources
> Task :web:prepareReleaseArtProfile
> Task :workspace:prepareReleaseArtProfile
> Task :app:generateGithubReleaseRFile
> Task :ai:mapReleaseSourceSetPaths
> Task :ai:compileReleaseLibraryResources
> Task :ai:writeReleaseAarMetadata
> Task :common:writeReleaseAarMetadata
> Task :app:checkGithubReleaseDuplicateClasses
> Task :material3:writeReleaseAarMetadata
> Task :document:writeReleaseAarMetadata
> Task :mediagen:writeReleaseAarMetadata
> Task :oauth:writeReleaseAarMetadata
> Task :search:writeReleaseAarMetadata
> Task :speech:writeReleaseAarMetadata
> Task :searchmob:writeReleaseAarMetadata
> Task :terminal:writeReleaseAarMetadata
> Task :web:writeReleaseAarMetadata
> Task :ui:writeReleaseAarMetadata
> Task :workspace:writeReleaseAarMetadata
> Task :app:compileGithubReleaseNavigationResources
> Task :app:mergeGithubReleaseArtProfile
> Task :app:createGithubReleaseCompatibleScreenManifests
> Task :ai:extractDeepLinksRelease
> Task :ai:processReleaseManifest
> Task :app:extractDeepLinksGithubRelease
> Task :common:extractDeepLinksRelease FROM-CACHE
> Task :app:checkGithubReleaseAarMetadata
> Task :document:extractDeepLinksRelease FROM-CACHE
> Task :common:processReleaseManifest
> Task :material3:extractDeepLinksRelease FROM-CACHE
> Task :document:processReleaseManifest
> Task :mediagen:extractDeepLinksRelease FROM-CACHE
> Task :mediagen:processReleaseManifest
> Task :oauth:extractDeepLinksRelease FROM-CACHE
> Task :material3:processReleaseManifest
> Task :search:extractDeepLinksRelease FROM-CACHE
> Task :search:processReleaseManifest
> Task :oauth:processReleaseManifest
> Task :searchmob:extractDeepLinksRelease FROM-CACHE
> Task :speech:extractDeepLinksRelease FROM-CACHE
> Task :searchmob:processReleaseManifest
> Task :terminal:extractDeepLinksRelease FROM-CACHE
> Task :terminal:processReleaseManifest
> Task :ui:extractDeepLinksRelease FROM-CACHE
> Task :speech:processReleaseManifest
> Task :web:extractDeepLinksRelease FROM-CACHE
> Task :ui:processReleaseManifest
> Task :workspace:extractDeepLinksRelease FROM-CACHE
> Task :web:processReleaseManifest
> Task :common:mapReleaseSourceSetPaths
> Task :workspace:processReleaseManifest
> Task :common:compileReleaseLibraryResources FROM-CACHE
> Task :document:mapReleaseSourceSetPaths
> Task :document:compileReleaseLibraryResources FROM-CACHE
> Task :material3:mapReleaseSourceSetPaths
> Task :material3:compileReleaseLibraryResources FROM-CACHE
> Task :mediagen:mapReleaseSourceSetPaths
> Task :mediagen:compileReleaseLibraryResources FROM-CACHE
> Task :oauth:mapReleaseSourceSetPaths
> Task :oauth:compileReleaseLibraryResources
> Task :search:mapReleaseSourceSetPaths
> Task :search:compileReleaseLibraryResources
> Task :searchmob:mapReleaseSourceSetPaths
> Task :searchmob:compileReleaseLibraryResources FROM-CACHE
> Task :speech:mapReleaseSourceSetPaths
> Task :speech:compileReleaseLibraryResources FROM-CACHE
> Task :terminal:mapReleaseSourceSetPaths
> Task :terminal:compileReleaseLibraryResources FROM-CACHE
> Task :ui:mapReleaseSourceSetPaths
> Task :ui:compileReleaseLibraryResources
> Task :web:mapReleaseSourceSetPaths
> Task :web:compileReleaseLibraryResources FROM-CACHE
> Task :workspace:mapReleaseSourceSetPaths
> Task :workspace:compileReleaseLibraryResources FROM-CACHE
> Task :common:bundleLibRuntimeToJarRelease
> Task :document:bundleLibRuntimeToJarRelease
> Task :material3:bundleLibRuntimeToJarRelease
> Task :mediagen:bundleLibRuntimeToJarRelease
> Task :oauth:bundleLibRuntimeToJarRelease
> Task :searchmob:bundleLibRuntimeToJarRelease
> Task :speech:bundleLibRuntimeToJarRelease
> Task :terminal:bundleLibRuntimeToJarRelease
> Task :ui:bundleLibRuntimeToJarRelease
> Task :web:bundleLibRuntimeToJarRelease
> Task :workspace:bundleLibRuntimeToJarRelease
> Task :app:extractProguardFiles
> Task :ai:processReleaseJavaRes
> Task :common:processReleaseJavaRes
> Task :document:processReleaseJavaRes
> Task :material3:processReleaseJavaRes
> Task :mediagen:processReleaseJavaRes
> Task :oauth:processReleaseJavaRes
> Task :searchmob:processReleaseJavaRes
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
> Task :searchmob:generateReleaseAssets UP-TO-DATE
> Task :searchmob:mergeReleaseAssets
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
> Task :app:processGithubReleaseMainManifest
> Task :app:processGithubReleaseManifest
> Task :app:mergeGithubReleaseAssets
> Task :app:processGithubReleaseManifestForPackage
> Task :ai:extractProguardFiles
> Task :common:createFullJarRelease
> Task :common:extractProguardFiles
> Task :app:compressGithubReleaseAssets
> Task :common:prepareLintJarForPublish
> Task :common:checkReleaseAarMetadata
> Task :common:extractDeepLinksForAarRelease
> Task :common:extractReleaseAnnotations
> Task :common:mergeReleaseConsumerProguardFiles
> Task :common:mergeReleaseJavaResource
> Task :common:syncReleaseLibJars
> Task :common:bundleReleaseLocalLintAar
> Task :common:writeReleaseLintModelMetadata
> Task :common:generateReleaseLintModel
> Task :ai:generateReleaseLintVitalModel
> Task :ai:prepareLintJarForPublish
> Task :ai:createFullJarRelease
> Task :ai:generateReleaseLintModel
> Task :document:createFullJarRelease
> Task :document:extractProguardFiles
> Task :document:generateReleaseLintModel
> Task :document:prepareLintJarForPublish
> Task :material3:createFullJarRelease
> Task :material3:extractProguardFiles
> Task :material3:generateReleaseLintModel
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
> Task :searchmob:createFullJarRelease
> Task :searchmob:extractProguardFiles
> Task :searchmob:generateReleaseLintModel
> Task :searchmob:prepareLintJarForPublish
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
> Task :search:compileReleaseKotlin
> Task :search:compileReleaseJavaWithJavac NO-SOURCE
> Task :search:mergeReleaseGeneratedProguardFiles
> Task :search:exportReleaseConsumerProguardFiles
> Task :search:bundleLibCompileToJarRelease
> Task :web:generateReleaseLintModel
> Task :search:bundleLibRuntimeToJarRelease
> Task :search:processReleaseJavaRes
> Task :search:createFullJarRelease
> Task :search:generateReleaseLintModel
> Task :web:prepareLintJarForPublish
> Task :workspace:createFullJarRelease
> Task :app:mergeGithubReleaseResources
> Task :workspace:extractProguardFiles
> Task :workspace:generateReleaseLintModel
> Task :workspace:prepareLintJarForPublish
> Task :search:checkReleaseAarMetadata
> Task :search:extractDeepLinksForAarRelease FROM-CACHE
> Task :search:extractReleaseAnnotations
> Task :search:mergeReleaseConsumerProguardFiles
> Task :search:mergeReleaseJavaResource
> Task :search:syncReleaseLibJars
> Task :search:bundleReleaseLocalLintAar
> Task :ai:checkReleaseAarMetadata
> Task :ai:extractDeepLinksForAarRelease FROM-CACHE
> Task :ai:extractReleaseAnnotations
> Task :ai:mergeReleaseConsumerProguardFiles
> Task :ai:mergeReleaseJavaResource
> Task :ai:syncReleaseLibJars
> Task :ai:bundleReleaseLocalLintAar
> Task :web:checkReleaseAarMetadata
> Task :web:extractDeepLinksForAarRelease FROM-CACHE
> Task :web:extractReleaseAnnotations
> Task :web:mergeReleaseConsumerProguardFiles
> Task :web:mergeReleaseJavaResource
> Task :web:syncReleaseLibJars
> Task :web:bundleReleaseLocalLintAar
> Task :document:checkReleaseAarMetadata
> Task :document:extractDeepLinksForAarRelease FROM-CACHE
> Task :document:extractReleaseAnnotations
> Task :document:mergeReleaseConsumerProguardFiles
> Task :document:mergeReleaseJavaResource
> Task :document:syncReleaseLibJars
> Task :document:bundleReleaseLocalLintAar
> Task :speech:checkReleaseAarMetadata
> Task :speech:extractDeepLinksForAarRelease FROM-CACHE
> Task :speech:extractReleaseAnnotations
> Task :speech:mergeReleaseConsumerProguardFiles
> Task :speech:mergeReleaseJavaResource
> Task :speech:syncReleaseLibJars
> Task :speech:bundleReleaseLocalLintAar
> Task :mediagen:checkReleaseAarMetadata
> Task :mediagen:extractDeepLinksForAarRelease FROM-CACHE
> Task :mediagen:extractReleaseAnnotations
> Task :mediagen:mergeReleaseConsumerProguardFiles
> Task :mediagen:mergeReleaseJavaResource
> Task :mediagen:syncReleaseLibJars
> Task :mediagen:bundleReleaseLocalLintAar
> Task :material3:checkReleaseAarMetadata
> Task :material3:extractDeepLinksForAarRelease FROM-CACHE
> Task :material3:extractReleaseAnnotations
> Task :material3:mergeReleaseConsumerProguardFiles
> Task :material3:mergeReleaseJavaResource
> Task :material3:syncReleaseLibJars
> Task :material3:bundleReleaseLocalLintAar
> Task :ui:checkReleaseAarMetadata
> Task :ui:extractDeepLinksForAarRelease FROM-CACHE
> Task :ui:extractReleaseAnnotations
> Task :ui:mergeReleaseConsumerProguardFiles
> Task :ui:mergeReleaseJavaResource
> Task :ui:syncReleaseLibJars
> Task :ui:bundleReleaseLocalLintAar
> Task :workspace:checkReleaseAarMetadata
> Task :workspace:extractDeepLinksForAarRelease FROM-CACHE
> Task :workspace:extractReleaseAnnotations
> Task :workspace:mergeReleaseConsumerProguardFiles
> Task :workspace:mergeReleaseJavaResource
> Task :workspace:syncReleaseLibJars
> Task :workspace:bundleReleaseLocalLintAar
> Task :terminal:checkReleaseAarMetadata
> Task :terminal:extractDeepLinksForAarRelease FROM-CACHE
> Task :terminal:extractReleaseAnnotations
> Task :terminal:mergeReleaseConsumerProguardFiles
> Task :terminal:mergeReleaseJavaResource
> Task :terminal:syncReleaseLibJars
> Task :terminal:bundleReleaseLocalLintAar
> Task :oauth:checkReleaseAarMetadata
> Task :oauth:extractDeepLinksForAarRelease FROM-CACHE
> Task :oauth:extractReleaseAnnotations
> Task :oauth:mergeReleaseConsumerProguardFiles
> Task :oauth:mergeReleaseJavaResource
> Task :oauth:syncReleaseLibJars
> Task :oauth:bundleReleaseLocalLintAar
> Task :searchmob:checkReleaseAarMetadata
> Task :searchmob:extractDeepLinksForAarRelease FROM-CACHE
> Task :searchmob:extractReleaseAnnotations
> Task :searchmob:mergeReleaseConsumerProguardFiles
> Task :searchmob:mergeReleaseJavaResource
> Task :searchmob:syncReleaseLibJars
> Task :searchmob:bundleReleaseLocalLintAar
> Task :ai:writeReleaseLintModelMetadata
> Task :app:processGithubReleaseResources
> Task :common:lintVitalAnalyzeRelease
> Task :document:writeReleaseLintModelMetadata
> Task :document:lintVitalAnalyzeRelease
> Task :material3:writeReleaseLintModelMetadata
> Task :ai:lintVitalAnalyzeRelease
> Task :material3:lintVitalAnalyzeRelease
> Task :mediagen:writeReleaseLintModelMetadata
> Task :mediagen:lintVitalAnalyzeRelease
> Task :oauth:writeReleaseLintModelMetadata
> Task :searchmob:writeReleaseLintModelMetadata
> Task :app:kspGithubReleaseKotlin
> Task :oauth:lintVitalAnalyzeRelease
> Task :search:writeReleaseLintModelMetadata
> Task :search:lintVitalAnalyzeRelease
> Task :speech:writeReleaseLintModelMetadata
> Task :terminal:lintVitalAnalyzeRelease
> Task :terminal:writeReleaseLintModelMetadata
> Task :speech:lintVitalAnalyzeRelease
> Task :ui:writeReleaseLintModelMetadata
> Task :searchmob:lintVitalAnalyzeRelease
> Task :web:writeReleaseLintModelMetadata
> Task :web:lintVitalAnalyzeRelease
> Task :workspace:writeReleaseLintModelMetadata
> Task :common:generateReleaseLintVitalModel
> Task :document:generateReleaseLintVitalModel
> Task :material3:generateReleaseLintVitalModel
> Task :mediagen:generateReleaseLintVitalModel
> Task :oauth:generateReleaseLintVitalModel
> Task :search:generateReleaseLintVitalModel
> Task :searchmob:generateReleaseLintVitalModel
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
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/MemoryConsolidator.kt:371:35 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/MemoryConsolidator.kt:375:40 'fun LocalDateTime.toInstant(timeZone: TimeZone, youShallNotPass: OverloadMarker = ...): Instant' is deprecated. Explicitly pass a TransitionHandler to `toInstant` calls.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/MemoryConsolidator.kt:388:35 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/MemoryConsolidator.kt:390:38 'fun LocalDateTime.toInstant(timeZone: TimeZone, youShallNotPass: OverloadMarker = ...): Instant' is deprecated. Explicitly pass a TransitionHandler to `toInstant` calls.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/TemplateTransformer.kt:26:33 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/TemplateTransformer.kt:31:47 'fun LocalDateTime.toInstant(timeZone: TimeZone, youShallNotPass: OverloadMarker = ...): Instant' is deprecated. Explicitly pass a TransitionHandler to `toInstant` calls.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/ThinkTagTransformer.kt:68:39 'fun LocalDateTime.toInstant(timeZone: TimeZone, youShallNotPass: OverloadMarker = ...): Instant' is deprecated. Explicitly pass a TransitionHandler to `toInstant` calls.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/ThinkTagTransformer.kt:68:69 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/TimeReminderTransformer.kt:35:23 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/TimeReminderTransformer.kt:41:49 'fun LocalDateTime.toInstant(timeZone: TimeZone, youShallNotPass: OverloadMarker = ...): Instant' is deprecated. Explicitly pass a TransitionHandler to `toInstant` calls.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/TimeReminderTransformer.kt:47:54 'fun LocalDateTime.toInstant(timeZone: TimeZone, youShallNotPass: OverloadMarker = ...): Instant' is deprecated. Explicitly pass a TransitionHandler to `toInstant` calls.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/files/DocumentReader.kt:83:9 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/files/DocumentReader.kt:91:49 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/importer/ChatboxImporter.kt:697:81 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/importer/DeepSeekImporter.kt:169:59 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/components/ai/WorkspaceSelectSheet.kt:174:5 'fun ListItem(headlineContent: ComposableFunction0<Unit>, modifier: Modifier = ..., overlineContent: ComposableFunction0<Unit>? = ..., supportingContent: ComposableFunction0<Unit>? = ..., leadingContent: ComposableFunction0<Unit>? = ..., trailingContent: ComposableFunction0<Unit>? = ..., colors: ListItemColors = ..., tonalElevation: Dp = ..., shadowElevation: Dp = ...): Unit' is deprecated. Use the overload where `headlineContent` is now a trailing `content` lambda.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/components/richtext/HighlightCodeBlock.kt:409:77 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/components/richtext/Markdown.kt:414:81 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/debug/DebugVM.kt:122:77 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/debug/DebugVM.kt:128:77 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/debug/DebugVM.kt:152:37 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/debug/DebugVM.kt:185:37 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/extensions/workspace/WorkspaceDetailPage.kt:334:41 Unused return value of 'runCatching'. It was coerced to 'Unit' due to a functional parameter type.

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
> Task :app:uploadCrashlyticsMappingFileGithubRelease
> Task :app:packageGithubRelease
> Task :app:assembleGithubRelease
> Task :app:createGithubReleaseApkListingFileRedirect

[Incubating] Problems report is available at: file:///home/runner/work/ai-stack/ai-stack/rikkahub/build/reports/problems/problems-report.html

BUILD SUCCESSFUL in 9m 37s
552 actionable tasks: 472 executed, 80 from cache
Configuration cache entry stored.
```

## tests

```
> Task :mediagen:generateDebugResources FROM-CACHE
> Task :mediagen:packageDebugResources
> Task :mediagen:parseDebugLocalResources FROM-CACHE
> Task :mediagen:generateDebugRFile FROM-CACHE
> Task :material3:compileDebugKotlin
> Task :material3:compileDebugJavaWithJavac NO-SOURCE
> Task :material3:bundleLibCompileToJarDebug
> Task :mediagen:javaPreCompileDebug FROM-CACHE
> Task :oauth:generateDebugResources FROM-CACHE
> Task :oauth:packageDebugResources
> Task :oauth:parseDebugLocalResources FROM-CACHE
> Task :oauth:generateDebugRFile FROM-CACHE
> Task :oauth:compileDebugKotlin
> Task :oauth:javaPreCompileDebug FROM-CACHE
> Task :oauth:compileDebugJavaWithJavac NO-SOURCE
> Task :oauth:bundleLibCompileToJarDebug
> Task :search:generateDebugResources FROM-CACHE
> Task :search:packageDebugResources
> Task :search:parseDebugLocalResources FROM-CACHE
> Task :search:generateDebugRFile FROM-CACHE
> Task :searchmob:generateDebugResources FROM-CACHE
> Task :searchmob:packageDebugResources
> Task :searchmob:parseDebugLocalResources FROM-CACHE
> Task :searchmob:generateDebugRFile FROM-CACHE
> Task :workspace:compileDebugUnitTestKotlin
> Task :workspace:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :workspace:processDebugUnitTestJavaRes
> Task :mediagen:compileDebugKotlin
> Task :mediagen:compileDebugJavaWithJavac NO-SOURCE
> Task :mediagen:bundleLibCompileToJarDebug
> Task :searchmob:javaPreCompileDebug FROM-CACHE
> Task :search:javaPreCompileDebug FROM-CACHE
> Task :speech:generateDebugResources FROM-CACHE
> Task :speech:packageDebugResources
> Task :speech:parseDebugLocalResources FROM-CACHE
> Task :speech:generateDebugRFile FROM-CACHE
> Task :searchmob:compileDebugKotlin
> Task :searchmob:compileDebugJavaWithJavac NO-SOURCE
> Task :searchmob:bundleLibCompileToJarDebug
> Task :speech:javaPreCompileDebug FROM-CACHE
> Task :terminal:generateDebugResources FROM-CACHE
> Task :terminal:packageDebugResources
> Task :terminal:parseDebugLocalResources FROM-CACHE
> Task :terminal:generateDebugRFile FROM-CACHE
> Task :terminal:compileDebugKotlin NO-SOURCE
> Task :terminal:javaPreCompileDebug FROM-CACHE
> Task :terminal:compileDebugJavaWithJavac FROM-CACHE
> Task :terminal:bundleLibCompileToJarDebug
> Task :ui:generateDebugResources FROM-CACHE
> Task :ui:packageDebugResources
> Task :ui:parseDebugLocalResources FROM-CACHE
> Task :ui:generateDebugRFile FROM-CACHE
> Task :speech:compileDebugKotlin
> Task :speech:compileDebugJavaWithJavac NO-SOURCE
> Task :speech:bundleLibCompileToJarDebug
> Task :ui:javaPreCompileDebug FROM-CACHE
> Task :web:generateDebugResources FROM-CACHE
> Task :web:packageDebugResources
> Task :web:parseDebugLocalResources FROM-CACHE
> Task :web:generateDebugRFile FROM-CACHE
> Task :web:compileDebugKotlin
> Task :web:javaPreCompileDebug FROM-CACHE
> Task :web:compileDebugJavaWithJavac NO-SOURCE
> Task :web:bundleLibCompileToJarDebug
> Task :app:javaPreCompileGithubDebug FROM-CACHE
> Task :ai:mapDebugSourceSetPaths
> Task :ai:compileDebugLibraryResources
> Task :ai:writeDebugAarMetadata
> Task :common:writeDebugAarMetadata
> Task :document:writeDebugAarMetadata
> Task :material3:writeDebugAarMetadata
> Task :mediagen:writeDebugAarMetadata
> Task :oauth:writeDebugAarMetadata
> Task :search:writeDebugAarMetadata

> Task :ai:compileDebugKotlin
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/agent/AgentLoop.kt:311:65 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/Message.kt:24:35 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/Message.kt:375:66 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/StreamChunkHandler.kt:319:74 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/StreamChunkHandler.kt:356:66 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.

> Task :searchmob:writeDebugAarMetadata
> Task :speech:writeDebugAarMetadata
> Task :terminal:writeDebugAarMetadata
> Task :ui:writeDebugAarMetadata
> Task :web:writeDebugAarMetadata
> Task :workspace:writeDebugAarMetadata
> Task :app:checkGithubDebugAarMetadata
> Task :app:compileGithubDebugNavigationResources FROM-CACHE
> Task :ai:compileDebugJavaWithJavac
> Task :ai:bundleLibRuntimeToJarDebug
> Task :ai:bundleLibCompileToJarDebug
> Task :ui:compileDebugKotlin
> Task :ai:processDebugJavaRes
> Task :app:mergeGithubDebugResources
> Task :ui:compileDebugJavaWithJavac NO-SOURCE
> Task :ui:bundleLibCompileToJarDebug
> Task :app:createGithubDebugCompatibleScreenManifests
> Task :ai:extractDeepLinksDebug FROM-CACHE
> Task :ai:processDebugManifest FROM-CACHE
> Task :app:extractDeepLinksGithubDebug
> Task :common:extractDeepLinksDebug FROM-CACHE
> Task :common:processDebugManifest FROM-CACHE
> Task :document:extractDeepLinksDebug FROM-CACHE
> Task :document:processDebugManifest FROM-CACHE
> Task :material3:extractDeepLinksDebug FROM-CACHE
> Task :material3:processDebugManifest FROM-CACHE
> Task :mediagen:extractDeepLinksDebug FROM-CACHE
> Task :mediagen:processDebugManifest FROM-CACHE
> Task :oauth:extractDeepLinksDebug FROM-CACHE
> Task :oauth:processDebugManifest FROM-CACHE
> Task :search:extractDeepLinksDebug FROM-CACHE
> Task :search:processDebugManifest FROM-CACHE
> Task :searchmob:extractDeepLinksDebug FROM-CACHE
> Task :searchmob:processDebugManifest FROM-CACHE
> Task :speech:extractDeepLinksDebug FROM-CACHE
> Task :speech:processDebugManifest FROM-CACHE
> Task :terminal:extractDeepLinksDebug FROM-CACHE
> Task :terminal:processDebugManifest FROM-CACHE
> Task :ui:extractDeepLinksDebug FROM-CACHE
> Task :ui:processDebugManifest FROM-CACHE
> Task :web:extractDeepLinksDebug FROM-CACHE
> Task :web:processDebugManifest FROM-CACHE
> Task :workspace:extractDeepLinksDebug FROM-CACHE
> Task :workspace:processDebugManifest FROM-CACHE
> Task :app:processGithubDebugMainManifest
> Task :app:processGithubDebugManifest
> Task :app:processGithubDebugManifestForPackage
> Task :common:mapDebugSourceSetPaths
> Task :common:compileDebugLibraryResources FROM-CACHE
> Task :document:mapDebugSourceSetPaths
> Task :document:compileDebugLibraryResources FROM-CACHE
> Task :material3:mapDebugSourceSetPaths
> Task :material3:compileDebugLibraryResources FROM-CACHE
> Task :mediagen:mapDebugSourceSetPaths
> Task :mediagen:compileDebugLibraryResources FROM-CACHE
> Task :oauth:mapDebugSourceSetPaths
> Task :oauth:compileDebugLibraryResources
> Task :search:mapDebugSourceSetPaths
> Task :search:compileDebugLibraryResources
> Task :searchmob:mapDebugSourceSetPaths
> Task :searchmob:compileDebugLibraryResources FROM-CACHE
> Task :speech:mapDebugSourceSetPaths
> Task :speech:compileDebugLibraryResources FROM-CACHE
> Task :terminal:mapDebugSourceSetPaths
> Task :terminal:compileDebugLibraryResources FROM-CACHE
> Task :ui:mapDebugSourceSetPaths
> Task :ui:compileDebugLibraryResources
> Task :web:mapDebugSourceSetPaths
> Task :web:compileDebugLibraryResources FROM-CACHE
> Task :workspace:mapDebugSourceSetPaths
> Task :workspace:compileDebugLibraryResources FROM-CACHE

> Task :ai:compileDebugUnitTestKotlin
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/test/java/me/rerere/ai/util/SseFailureTest.kt:91:60 Expression is unused.

> Task :ai:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :ai:processDebugUnitTestJavaRes
> Task :app:processGithubDebugResources
> Task :app:preGithubDebugUnitTestBuild UP-TO-DATE
> Task :app:javaPreCompileGithubDebugUnitTest FROM-CACHE
> Task :document:bundleLibRuntimeToJarDebug
> Task :document:processDebugJavaRes
> Task :material3:bundleLibRuntimeToJarDebug
> Task :material3:processDebugJavaRes
> Task :mediagen:bundleLibRuntimeToJarDebug
> Task :mediagen:processDebugJavaRes
> Task :oauth:bundleLibRuntimeToJarDebug
> Task :oauth:processDebugJavaRes
> Task :searchmob:bundleLibRuntimeToJarDebug
> Task :searchmob:processDebugJavaRes
> Task :speech:bundleLibRuntimeToJarDebug
> Task :speech:processDebugJavaRes
> Task :terminal:bundleLibRuntimeToJarDebug
> Task :terminal:processDebugJavaRes NO-SOURCE
> Task :ui:bundleLibRuntimeToJarDebug
> Task :ui:processDebugJavaRes
> Task :web:bundleLibRuntimeToJarDebug
> Task :web:processDebugJavaRes
> Task :search:compileDebugKotlin
> Task :search:compileDebugJavaWithJavac NO-SOURCE
> Task :search:processDebugJavaRes
> Task :search:bundleLibCompileToJarDebug
> Task :search:bundleLibRuntimeToJarDebug
> Task :workspace:testDebugUnitTest
> Task :ai:testDebugUnitTest
> Task :app:kspGithubDebugKotlin
> Task :app:compileGithubDebugKotlin
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/MemoryConsolidator.kt:371:35 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/MemoryConsolidator.kt:375:40 'fun LocalDateTime.toInstant(timeZone: TimeZone, youShallNotPass: OverloadMarker = ...): Instant' is deprecated. Explicitly pass a TransitionHandler to `toInstant` calls.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/MemoryConsolidator.kt:388:35 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/MemoryConsolidator.kt:390:38 'fun LocalDateTime.toInstant(timeZone: TimeZone, youShallNotPass: OverloadMarker = ...): Instant' is deprecated. Explicitly pass a TransitionHandler to `toInstant` calls.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/TemplateTransformer.kt:26:33 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/TemplateTransformer.kt:31:47 'fun LocalDateTime.toInstant(timeZone: TimeZone, youShallNotPass: OverloadMarker = ...): Instant' is deprecated. Explicitly pass a TransitionHandler to `toInstant` calls.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/ThinkTagTransformer.kt:68:39 'fun LocalDateTime.toInstant(timeZone: TimeZone, youShallNotPass: OverloadMarker = ...): Instant' is deprecated. Explicitly pass a TransitionHandler to `toInstant` calls.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/ThinkTagTransformer.kt:68:69 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/TimeReminderTransformer.kt:35:23 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/TimeReminderTransformer.kt:41:49 'fun LocalDateTime.toInstant(timeZone: TimeZone, youShallNotPass: OverloadMarker = ...): Instant' is deprecated. Explicitly pass a TransitionHandler to `toInstant` calls.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/TimeReminderTransformer.kt:47:54 'fun LocalDateTime.toInstant(timeZone: TimeZone, youShallNotPass: OverloadMarker = ...): Instant' is deprecated. Explicitly pass a TransitionHandler to `toInstant` calls.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/files/DocumentReader.kt:83:9 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/files/DocumentReader.kt:91:49 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/importer/ChatboxImporter.kt:697:81 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/importer/DeepSeekImporter.kt:169:59 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/components/ai/WorkspaceSelectSheet.kt:174:5 'fun ListItem(headlineContent: ComposableFunction0<Unit>, modifier: Modifier = ..., overlineContent: ComposableFunction0<Unit>? = ..., supportingContent: ComposableFunction0<Unit>? = ..., leadingContent: ComposableFunction0<Unit>? = ..., trailingContent: ComposableFunction0<Unit>? = ..., colors: ListItemColors = ..., tonalElevation: Dp = ..., shadowElevation: Dp = ...): Unit' is deprecated. Use the overload where `headlineContent` is now a trailing `content` lambda.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/components/richtext/HighlightCodeBlock.kt:409:77 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/components/richtext/Markdown.kt:414:81 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/debug/DebugVM.kt:122:77 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/debug/DebugVM.kt:128:77 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/debug/DebugVM.kt:152:37 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/debug/DebugVM.kt:185:37 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/extensions/workspace/WorkspaceDetailPage.kt:334:41 Unused return value of 'runCatching'. It was coerced to 'Unit' due to a functional parameter type.

> Task :app:processGithubDebugJavaRes
> Task :app:compileGithubDebugJavaWithJavac
> Task :app:bundleGithubDebugClassesToCompileJar
> Task :app:kspGithubDebugUnitTestKotlin SKIPPED
> Task :app:bundleGithubDebugClassesToRuntimeJar
> Task :app:compileGithubDebugUnitTestKotlin
> Task :app:compileGithubDebugUnitTestJavaWithJavac NO-SOURCE
> Task :app:processGithubDebugUnitTestJavaRes

> Task :app:testGithubDebugUnitTest

ProviderAccountManagerTest > refresh uses the issued client id FAILED
    java.lang.IllegalStateException at ProviderAccountManagerTest.kt:286

ProviderAccountManagerTest > logout reports an unconfirmed revocation but still signs out FAILED
    java.security.KeyStoreException at KeyStore.java:879
        Caused by: java.security.KeyStoreException at KeyStore.java:879
            Caused by: java.security.NoSuchAlgorithmException at GetInstance.java:159

ProviderCategoryTest > every built-in and recommended provider has a category FAILED
    java.lang.AssertionError at ProviderCategoryTest.kt:14

665 tests completed, 3 failed, 1 skipped

> Task :app:testGithubDebugUnitTest FAILED

[Incubating] Problems report is available at: file:///home/runner/work/ai-stack/ai-stack/rikkahub/build/reports/problems/problems-report.html

FAILURE: Build failed with an exception.

* What went wrong:
Execution failed for task ':app:testGithubDebugUnitTest'.
> There were failing tests. See the report at: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/build/reports/tests/testGithubDebugUnitTest/index.html

* Try:
> Run with --scan to get full insights from a Build Scan (powered by Develocity).

* Exception is:
org.gradle.api.tasks.TaskExecutionException: Execution failed for task ':app:testGithubDebugUnitTest'.
	at org.gradle.api.internal.tasks.execution.ExecuteActionsTaskExecuter.lambda$executeIfValid$1(ExecuteActionsTaskExecuter.java:135)
	at org.gradle.internal.Try$Failure.ifSuccessfulOrElse(Try.java:288)
	at org.gradle.api.internal.tasks.execution.ExecuteActionsTaskExecuter.executeIfValid(ExecuteActionsTaskExecuter.java:133)
	at org.gradle.api.internal.tasks.execution.ExecuteActionsTaskExecuter.execute(ExecuteActionsTaskExecuter.java:121)
	at org.gradle.api.internal.tasks.execution.ProblemsTaskPathTrackingTaskExecuter.execute(ProblemsTaskPathTrackingTaskExecuter.java:41)
	at org.gradle.api.internal.tasks.execution.ResolveTaskExecutionModeExecuter.execute(ResolveTaskExecutionModeExecuter.java:51)
	at org.gradle.api.internal.tasks.execution.FinalizePropertiesTaskExecuter.execute(FinalizePropertiesTaskExecuter.java:46)
	at org.gradle.api.internal.tasks.execution.SkipTaskWithNoActionsExecuter.execute(SkipTaskWithNoActionsExecuter.java:57)
	at org.gradle.api.internal.tasks.execution.SkipOnlyIfTaskExecuter.execute(SkipOnlyIfTaskExecuter.java:74)
	at org.gradle.api.internal.tasks.execution.CatchExceptionTaskExecuter.execute(CatchExceptionTaskExecuter.java:36)
	at org.gradle.api.internal.tasks.execution.EventFiringTaskExecuter$1.executeTask(EventFiringTaskExecuter.java:77)
	at org.gradle.api.internal.tasks.execution.EventFiringTaskExecuter$1.call(EventFiringTaskExecuter.java:55)
	at org.gradle.api.internal.tasks.execution.EventFiringTaskExecuter$1.call(EventFiringTaskExecuter.java:52)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:210)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:205)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.call(DefaultBuildOperationRunner.java:54)
	at org.gradle.api.internal.tasks.execution.EventFiringTaskExecuter.execute(EventFiringTaskExecuter.java:52)
	at org.gradle.execution.plan.DefaultNodeExecutor.executeLocalTaskNode(DefaultNodeExecutor.java:55)
	at org.gradle.execution.plan.DefaultNodeExecutor.execute(DefaultNodeExecutor.java:34)
	at org.gradle.execution.taskgraph.DefaultTaskExecutionGraph$InvokeNodeExecutorsAction.execute(DefaultTaskExecutionGraph.java:355)
	at org.gradle.execution.taskgraph.DefaultTaskExecutionGraph$InvokeNodeExecutorsAction.execute(DefaultTaskExecutionGraph.java:343)
	at org.gradle.execution.taskgraph.DefaultTaskExecutionGraph$BuildOperationAwareExecutionAction.lambda$execute$0(DefaultTaskExecutionGraph.java:339)
	at org.gradle.internal.operations.CurrentBuildOperationRef.with(CurrentBuildOperationRef.java:84)
	at org.gradle.execution.taskgraph.DefaultTaskExecutionGraph$BuildOperationAwareExecutionAction.execute(DefaultTaskExecutionGraph.java:339)
	at org.gradle.execution.taskgraph.DefaultTaskExecutionGraph$BuildOperationAwareExecutionAction.execute(DefaultTaskExecutionGraph.java:328)
	at org.gradle.execution.plan.DefaultPlanExecutor$ExecutorWorker.execute(DefaultPlanExecutor.java:459)
	at org.gradle.execution.plan.DefaultPlanExecutor$ExecutorWorker.run(DefaultPlanExecutor.java:376)
	at org.gradle.internal.concurrent.ExecutorPolicy$CatchAndRecordFailures.onExecute(ExecutorPolicy.java:64)
	at org.gradle.internal.concurrent.AbstractManagedExecutor$1.run(AbstractManagedExecutor.java:47)
Caused by: org.gradle.api.internal.exceptions.MarkedVerificationException: There were failing tests. See the report at: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/build/reports/tests/testGithubDebugUnitTest/index.html
	at org.gradle.api.tasks.testing.AbstractTestTask.executeTests(AbstractTestTask.java:615)
	at org.gradle.api.tasks.testing.Test.executeTests(Test.java:760)
	at com.android.build.gradle.tasks.factory.AndroidUnitTest.executeTests(AndroidUnitTest.java:204)
	at org.gradle.internal.reflect.JavaMethod.invoke(JavaMethod.java:125)
	at org.gradle.api.internal.project.taskfactory.StandardTaskAction.doExecute(StandardTaskAction.java:58)
	at org.gradle.api.internal.project.taskfactory.StandardTaskAction.execute(StandardTaskAction.java:51)
	at org.gradle.api.internal.project.taskfactory.StandardTaskAction.execute(StandardTaskAction.java:29)
	at org.gradle.api.internal.tasks.execution.TaskExecution$3.run(TaskExecution.java:259)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.api.internal.tasks.execution.TaskExecution.executeAction(TaskExecution.java:244)
	at org.gradle.api.internal.tasks.execution.TaskExecution.executeActions(TaskExecution.java:227)
	at org.gradle.api.internal.tasks.execution.TaskExecution.executeWithPreviousOutputFiles(TaskExecution.java:210)
	at org.gradle.api.internal.tasks.execution.TaskExecution.execute(TaskExecution.java:176)
	at org.gradle.internal.execution.steps.ExecuteStep.executeInternal(ExecuteStep.java:167)
	at org.gradle.internal.execution.steps.ExecuteStep.access$000(ExecuteStep.java:47)
	at org.gradle.internal.execution.steps.ExecuteStep$1.call(ExecuteStep.java:137)
	at org.gradle.internal.execution.steps.ExecuteStep$1.call(ExecuteStep.java:134)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:210)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:205)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.call(DefaultBuildOperationRunner.java:54)
	at org.gradle.internal.execution.steps.ExecuteStep.execute(ExecuteStep.java:134)
	at org.gradle.internal.execution.steps.ExecuteStep$Mutable.execute(ExecuteStep.java:80)
	at org.gradle.internal.execution.steps.CancelExecutionStep.execute(CancelExecutionStep.java:42)
	at org.gradle.internal.execution.steps.TimeoutStep.executeWithoutTimeout(TimeoutStep.java:75)
	at org.gradle.internal.execution.steps.TimeoutStep.execute(TimeoutStep.java:55)
	at org.gradle.internal.execution.steps.PreCreateOutputParentsStep.execute(PreCreateOutputParentsStep.java:51)
	at org.gradle.internal.execution.steps.PreCreateOutputParentsStep.execute(PreCreateOutputParentsStep.java:29)
	at org.gradle.internal.execution.steps.RemovePreviousOutputsStep.executeMutable(RemovePreviousOutputsStep.java:67)
	at org.gradle.internal.execution.steps.RemovePreviousOutputsStep.executeMutable(RemovePreviousOutputsStep.java:39)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.BroadcastChangingOutputsStep.execute(BroadcastChangingOutputsStep.java:42)
	at org.gradle.internal.execution.steps.BroadcastChangingOutputsStep.execute(BroadcastChangingOutputsStep.java:24)
	at org.gradle.internal.execution.steps.CaptureOutputsAfterExecutionStep.execute(CaptureOutputsAfterExecutionStep.java:69)
	at org.gradle.internal.execution.steps.CaptureOutputsAfterExecutionStep.execute(CaptureOutputsAfterExecutionStep.java:46)
	at org.gradle.internal.execution.steps.ResolveInputChangesStep.executeMutable(ResolveInputChangesStep.java:39)
	at org.gradle.internal.execution.steps.ResolveInputChangesStep.executeMutable(ResolveInputChangesStep.java:28)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.BuildCacheStep.executeWithoutCache(BuildCacheStep.java:189)
	at org.gradle.internal.execution.steps.BuildCacheStep.executeAndStoreInCache(BuildCacheStep.java:145)
	at org.gradle.internal.execution.steps.BuildCacheStep.lambda$executeWithCache$4(BuildCacheStep.java:104)
	at org.gradle.internal.execution.steps.BuildCacheStep.lambda$executeWithCache$5(BuildCacheStep.java:104)
	at org.gradle.internal.Try$Success.map(Try.java:170)
	at org.gradle.internal.execution.steps.BuildCacheStep.executeWithCache(BuildCacheStep.java:88)
	at org.gradle.internal.execution.steps.BuildCacheStep.lambda$execute$0(BuildCacheStep.java:75)
	at org.gradle.internal.Either$Left.fold(Either.java:116)
	at org.gradle.internal.execution.caching.CachingState.fold(CachingState.java:62)
	at org.gradle.internal.execution.steps.BuildCacheStep.execute(BuildCacheStep.java:74)
	at org.gradle.internal.execution.steps.BuildCacheStep.execute(BuildCacheStep.java:49)
	at org.gradle.internal.execution.steps.StoreExecutionStateStep.executeMutable(StoreExecutionStateStep.java:46)
	at org.gradle.internal.execution.steps.StoreExecutionStateStep.executeMutable(StoreExecutionStateStep.java:35)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.SkipUpToDateStep.executeBecause(SkipUpToDateStep.java:75)
	at org.gradle.internal.execution.steps.SkipUpToDateStep.lambda$execute$2(SkipUpToDateStep.java:53)
	at org.gradle.internal.execution.steps.SkipUpToDateStep.execute(SkipUpToDateStep.java:53)
	at org.gradle.internal.execution.steps.SkipUpToDateStep.execute(SkipUpToDateStep.java:35)
	at org.gradle.internal.execution.steps.legacy.MarkSnapshottingInputsFinishedStep.execute(MarkSnapshottingInputsFinishedStep.java:37)
	at org.gradle.internal.execution.steps.legacy.MarkSnapshottingInputsFinishedStep.execute(MarkSnapshottingInputsFinishedStep.java:27)
	at org.gradle.internal.execution.steps.ResolveMutableCachingStateStep.executeDelegate(ResolveMutableCachingStateStep.java:70)
	at org.gradle.internal.execution.steps.ResolveMutableCachingStateStep.executeDelegate(ResolveMutableCachingStateStep.java:32)
	at org.gradle.internal.execution.steps.AbstractResolveCachingStateStep.execute(AbstractResolveCachingStateStep.java:69)
	at org.gradle.internal.execution.steps.AbstractResolveCachingStateStep.execute(AbstractResolveCachingStateStep.java:37)
	at org.gradle.internal.execution.steps.ResolveChangesStep.executeMutable(ResolveChangesStep.java:63)
	at org.gradle.internal.execution.steps.ResolveChangesStep.executeMutable(ResolveChangesStep.java:34)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.ValidateStep$Mutable.executeDelegate(ValidateStep.java:79)
	at org.gradle.internal.execution.steps.ValidateStep$Mutable.executeDelegate(ValidateStep.java:65)
	at org.gradle.internal.execution.steps.ValidateStep.execute(ValidateStep.java:105)
	at org.gradle.internal.execution.steps.ValidateStep$Mutable.execute(ValidateStep.java:65)
	at org.gradle.internal.execution.steps.CaptureMutableStateBeforeExecutionStep.executeMutable(CaptureMutableStateBeforeExecutionStep.java:86)
	at org.gradle.internal.execution.steps.CaptureMutableStateBeforeExecutionStep.execute(CaptureMutableStateBeforeExecutionStep.java:65)
	at org.gradle.internal.execution.steps.CaptureMutableStateBeforeExecutionStep.execute(CaptureMutableStateBeforeExecutionStep.java:45)
	at org.gradle.internal.execution.steps.SkipEmptyMutableWorkStep.executeWithNonEmptySources(SkipEmptyMutableWorkStep.java:210)
	at org.gradle.internal.execution.steps.SkipEmptyMutableWorkStep.executeMutable(SkipEmptyMutableWorkStep.java:90)
	at org.gradle.internal.execution.steps.SkipEmptyMutableWorkStep.executeMutable(SkipEmptyMutableWorkStep.java:53)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.legacy.MarkSnapshottingInputsStartedStep.execute(MarkSnapshottingInputsStartedStep.java:38)
	at org.gradle.internal.execution.steps.LoadPreviousExecutionStateStep.executeMutable(LoadPreviousExecutionStateStep.java:36)
	at org.gradle.internal.execution.steps.LoadPreviousExecutionStateStep.executeMutable(LoadPreviousExecutionStateStep.java:23)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.HandleStaleOutputsStep.executeMutable(HandleStaleOutputsStep.java:77)
	at org.gradle.internal.execution.steps.HandleStaleOutputsStep.executeMutable(HandleStaleOutputsStep.java:43)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.AssignMutableWorkspaceStep.lambda$executeMutable$0(AssignMutableWorkspaceStep.java:34)
	at org.gradle.api.internal.tasks.execution.TaskExecution$4.withWorkspace(TaskExecution.java:305)
	at org.gradle.internal.execution.steps.AssignMutableWorkspaceStep.executeMutable(AssignMutableWorkspaceStep.java:30)
	at org.gradle.internal.execution.steps.AssignMutableWorkspaceStep.executeMutable(AssignMutableWorkspaceStep.java:21)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.ChoosePipelineStep.execute(ChoosePipelineStep.java:40)
	at org.gradle.internal.execution.steps.ChoosePipelineStep.execute(ChoosePipelineStep.java:23)
	at org.gradle.internal.execution.steps.ExecuteWorkBuildOperationFiringStep.lambda$execute$2(ExecuteWorkBuildOperationFiringStep.java:67)
	at org.gradle.internal.execution.steps.ExecuteWorkBuildOperationFiringStep.execute(ExecuteWorkBuildOperationFiringStep.java:67)
	at org.gradle.internal.execution.steps.ExecuteWorkBuildOperationFiringStep.execute(ExecuteWorkBuildOperationFiringStep.java:39)
	at org.gradle.internal.execution.steps.IdentityCacheStep.execute(IdentityCacheStep.java:46)
	at org.gradle.internal.execution.steps.IdentityCacheStep.execute(IdentityCacheStep.java:34)
	at org.gradle.internal.execution.steps.IdentifyStep.execute(IdentifyStep.java:56)
	at org.gradle.internal.execution.steps.IdentifyStep.execute(IdentifyStep.java:38)
	at org.gradle.internal.execution.impl.DefaultExecutionEngine$1.execute(DefaultExecutionEngine.java:68)
	at org.gradle.api.internal.tasks.execution.ExecuteActionsTaskExecuter.executeIfValid(ExecuteActionsTaskExecuter.java:132)
	... 30 more


BUILD FAILED in 2m 8s
256 actionable tasks: 129 executed, 122 from cache, 5 up-to-date
Configuration cache entry stored.
```

## warnings

```
Every 'w:' line of the build logs (assemble, tests), one per line; a line present in both logs (the same source compiled twice) is printed once.

w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/agent/AgentLoop.kt:311:65 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/Message.kt:24:35 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/Message.kt:375:66 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/StreamChunkHandler.kt:319:74 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/StreamChunkHandler.kt:356:66 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/workspace/src/main/java/me/rerere/workspace/sandbox/E2bEnvd.kt:200:52 Unused return value of 'runCatching'. It was coerced to 'Unit' due to a functional parameter type.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/workspace/src/main/java/me/rerere/workspace/sandbox/E2bEnvd.kt:204:13 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/workspace/src/main/java/me/rerere/workspace/sandbox/E2bEnvd.kt:314:95 Expression is unused.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/workspace/src/main/java/me/rerere/workspace/sandbox/SandboxShell.kt:143:13 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/workspace/src/main/java/me/rerere/workspace/sandbox/SandboxShell.kt:144:13 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/workspace/src/main/java/me/rerere/workspace/sandbox/SandboxShell.kt:162:9 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/MemoryConsolidator.kt:371:35 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/MemoryConsolidator.kt:375:40 'fun LocalDateTime.toInstant(timeZone: TimeZone, youShallNotPass: OverloadMarker = ...): Instant' is deprecated. Explicitly pass a TransitionHandler to `toInstant` calls.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/MemoryConsolidator.kt:388:35 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/MemoryConsolidator.kt:390:38 'fun LocalDateTime.toInstant(timeZone: TimeZone, youShallNotPass: OverloadMarker = ...): Instant' is deprecated. Explicitly pass a TransitionHandler to `toInstant` calls.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/TemplateTransformer.kt:26:33 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/TemplateTransformer.kt:31:47 'fun LocalDateTime.toInstant(timeZone: TimeZone, youShallNotPass: OverloadMarker = ...): Instant' is deprecated. Explicitly pass a TransitionHandler to `toInstant` calls.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/ThinkTagTransformer.kt:68:39 'fun LocalDateTime.toInstant(timeZone: TimeZone, youShallNotPass: OverloadMarker = ...): Instant' is deprecated. Explicitly pass a TransitionHandler to `toInstant` calls.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/ThinkTagTransformer.kt:68:69 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/TimeReminderTransformer.kt:35:23 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/TimeReminderTransformer.kt:41:49 'fun LocalDateTime.toInstant(timeZone: TimeZone, youShallNotPass: OverloadMarker = ...): Instant' is deprecated. Explicitly pass a TransitionHandler to `toInstant` calls.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/TimeReminderTransformer.kt:47:54 'fun LocalDateTime.toInstant(timeZone: TimeZone, youShallNotPass: OverloadMarker = ...): Instant' is deprecated. Explicitly pass a TransitionHandler to `toInstant` calls.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/files/DocumentReader.kt:83:9 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/files/DocumentReader.kt:91:49 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/importer/ChatboxImporter.kt:697:81 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/importer/DeepSeekImporter.kt:169:59 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/components/ai/WorkspaceSelectSheet.kt:174:5 'fun ListItem(headlineContent: ComposableFunction0<Unit>, modifier: Modifier = ..., overlineContent: ComposableFunction0<Unit>? = ..., supportingContent: ComposableFunction0<Unit>? = ..., leadingContent: ComposableFunction0<Unit>? = ..., trailingContent: ComposableFunction0<Unit>? = ..., colors: ListItemColors = ..., tonalElevation: Dp = ..., shadowElevation: Dp = ...): Unit' is deprecated. Use the overload where `headlineContent` is now a trailing `content` lambda.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/components/richtext/HighlightCodeBlock.kt:409:77 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/components/richtext/Markdown.kt:414:81 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/debug/DebugVM.kt:122:77 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/debug/DebugVM.kt:128:77 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/debug/DebugVM.kt:152:37 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/debug/DebugVM.kt:185:37 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/extensions/workspace/WorkspaceDetailPage.kt:334:41 Unused return value of 'runCatching'. It was coerced to 'Unit' due to a functional parameter type.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/test/java/me/rerere/ai/util/SseFailureTest.kt:91:60 Expression is unused.
```

## schemas

```
(no output: the step did not run)
```

## publish

```
(no output: the step did not run)
```

## dispatch

```
dispatch tag aistack-build-714 deleted
```

