# aistack

- run: 52695902269, attempt 1
- at: 2026-12-30T06:47:17Z
- commit: 3c66b4c3859bce94b36d317a209ed71267a57932
- result: success

## resolve

```
upstream base:   3.5.0
upstream newest: 3.5.0
version code: 720
version name: 3.5.0-720
release tag:  aistack/720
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
> Task :material3:bundleLibCompileToJarRelease
> Task :oauth:bundleLibCompileToJarRelease
> Task :mediagen:bundleLibCompileToJarRelease
> Task :speech:bundleLibCompileToJarRelease
> Task :terminal:bundleLibCompileToJarRelease
> Task :web:bundleLibCompileToJarRelease
> Task :ui:bundleLibCompileToJarRelease
> Task :workspace:bundleLibCompileToJarRelease
> Task :ai:prepareReleaseArtProfile
> Task :app:javaPreCompileGithubRelease
> Task :common:prepareReleaseArtProfile
> Task :document:prepareReleaseArtProfile
> Task :material3:prepareReleaseArtProfile
> Task :oauth:prepareReleaseArtProfile
> Task :mediagen:prepareReleaseArtProfile
> Task :search:prepareReleaseArtProfile
> Task :searchmob:prepareReleaseArtProfile
> Task :speech:prepareReleaseArtProfile
> Task :terminal:prepareReleaseArtProfile
> Task :web:prepareReleaseArtProfile
> Task :workspace:prepareReleaseArtProfile
> Task :ui:prepareReleaseArtProfile
> Task :ai:mapReleaseSourceSetPaths
> Task :app:processGithubReleaseNavigationResources
> Task :app:parseGithubReleaseLocalResources
> Task :ai:compileReleaseLibraryResources
> Task :ai:writeReleaseAarMetadata
> Task :app:generateGithubReleaseRFile
> Task :document:writeReleaseAarMetadata
> Task :common:writeReleaseAarMetadata
> Task :material3:writeReleaseAarMetadata
> Task :mediagen:writeReleaseAarMetadata
> Task :oauth:writeReleaseAarMetadata
> Task :search:writeReleaseAarMetadata
> Task :searchmob:writeReleaseAarMetadata
> Task :speech:writeReleaseAarMetadata
> Task :ui:writeReleaseAarMetadata
> Task :terminal:writeReleaseAarMetadata
> Task :web:writeReleaseAarMetadata
> Task :workspace:writeReleaseAarMetadata
> Task :app:compileGithubReleaseNavigationResources
> Task :app:mergeGithubReleaseArtProfile
> Task :app:createGithubReleaseCompatibleScreenManifests
> Task :ai:extractDeepLinksRelease
> Task :ai:processReleaseManifest
> Task :app:extractDeepLinksGithubRelease
> Task :common:extractDeepLinksRelease FROM-CACHE
> Task :common:processReleaseManifest
> Task :document:extractDeepLinksRelease FROM-CACHE
> Task :document:processReleaseManifest
> Task :material3:extractDeepLinksRelease FROM-CACHE
> Task :material3:processReleaseManifest
> Task :mediagen:extractDeepLinksRelease FROM-CACHE
> Task :mediagen:processReleaseManifest
> Task :oauth:extractDeepLinksRelease FROM-CACHE
> Task :oauth:processReleaseManifest
> Task :search:extractDeepLinksRelease FROM-CACHE
> Task :search:processReleaseManifest
> Task :searchmob:extractDeepLinksRelease FROM-CACHE
> Task :searchmob:processReleaseManifest
> Task :speech:extractDeepLinksRelease FROM-CACHE
> Task :speech:processReleaseManifest
> Task :terminal:extractDeepLinksRelease FROM-CACHE
> Task :app:checkGithubReleaseAarMetadata
> Task :ui:extractDeepLinksRelease FROM-CACHE
> Task :terminal:processReleaseManifest
> Task :web:extractDeepLinksRelease FROM-CACHE
> Task :ui:processReleaseManifest
> Task :workspace:extractDeepLinksRelease FROM-CACHE
> Task :workspace:processReleaseManifest
> Task :web:processReleaseManifest
> Task :common:mapReleaseSourceSetPaths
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
> Task :app:processGithubReleaseManifestForPackage
> Task :ai:extractProguardFiles
> Task :common:createFullJarRelease
> Task :common:extractProguardFiles
> Task :common:generateReleaseLintModel
> Task :common:prepareLintJarForPublish
> Task :app:mergeGithubReleaseAssets
> Task :app:compressGithubReleaseAssets
> Task :common:checkReleaseAarMetadata
> Task :common:extractDeepLinksForAarRelease
> Task :common:extractReleaseAnnotations
> Task :common:mergeReleaseConsumerProguardFiles
> Task :ai:generateReleaseLintVitalModel
> Task :common:writeReleaseLintModelMetadata
> Task :ai:prepareLintJarForPublish
> Task :ai:createFullJarRelease
> Task :common:mergeReleaseJavaResource
> Task :ai:generateReleaseLintModel
> Task :document:createFullJarRelease
> Task :document:extractProguardFiles
> Task :common:syncReleaseLibJars
> Task :common:bundleReleaseLocalLintAar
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
> Task :app:mergeGithubReleaseResources
> Task :speech:prepareLintJarForPublish
> Task :terminal:createFullJarRelease
> Task :terminal:extractProguardFiles
> Task :terminal:generateReleaseLintModel
> Task :terminal:prepareLintJarForPublish
> Task :ui:createFullJarRelease
> Task :ui:extractProguardFiles
> Task :search:compileReleaseKotlin
> Task :search:compileReleaseJavaWithJavac NO-SOURCE
> Task :search:mergeReleaseGeneratedProguardFiles
> Task :search:exportReleaseConsumerProguardFiles
> Task :search:bundleLibCompileToJarRelease
> Task :ui:generateReleaseLintModel
> Task :search:bundleLibRuntimeToJarRelease
> Task :search:processReleaseJavaRes
> Task :search:createFullJarRelease
> Task :search:generateReleaseLintModel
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
> Task :app:processGithubReleaseResources
> Task :terminal:extractDeepLinksForAarRelease FROM-CACHE
> Task :terminal:extractReleaseAnnotations
> Task :terminal:mergeReleaseConsumerProguardFiles
> Task :terminal:checkReleaseAarMetadata
> Task :terminal:mergeReleaseJavaResource
> Task :terminal:syncReleaseLibJars
> Task :terminal:bundleReleaseLocalLintAar
> Task :oauth:extractDeepLinksForAarRelease FROM-CACHE
> Task :oauth:extractReleaseAnnotations
> Task :oauth:mergeReleaseConsumerProguardFiles
> Task :oauth:checkReleaseAarMetadata
> Task :oauth:mergeReleaseJavaResource
> Task :oauth:syncReleaseLibJars
> Task :oauth:bundleReleaseLocalLintAar
> Task :searchmob:extractDeepLinksForAarRelease FROM-CACHE
> Task :searchmob:extractReleaseAnnotations
> Task :searchmob:mergeReleaseConsumerProguardFiles
> Task :searchmob:checkReleaseAarMetadata
> Task :searchmob:mergeReleaseJavaResource
> Task :ai:writeReleaseLintModelMetadata
> Task :searchmob:syncReleaseLibJars
> Task :searchmob:bundleReleaseLocalLintAar
> Task :common:lintVitalAnalyzeRelease
> Task :document:writeReleaseLintModelMetadata
> Task :document:lintVitalAnalyzeRelease
> Task :material3:writeReleaseLintModelMetadata
> Task :material3:lintVitalAnalyzeRelease
> Task :mediagen:writeReleaseLintModelMetadata
> Task :ai:lintVitalAnalyzeRelease
> Task :mediagen:lintVitalAnalyzeRelease
> Task :oauth:writeReleaseLintModelMetadata
> Task :searchmob:writeReleaseLintModelMetadata
> Task :oauth:lintVitalAnalyzeRelease
> Task :search:writeReleaseLintModelMetadata
> Task :app:kspGithubReleaseKotlin
> Task :search:lintVitalAnalyzeRelease
> Task :speech:writeReleaseLintModelMetadata
> Task :terminal:lintVitalAnalyzeRelease
> Task :terminal:writeReleaseLintModelMetadata
> Task :searchmob:lintVitalAnalyzeRelease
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
> Task :ui:lintVitalAnalyzeRelease
> Task :workspace:lintVitalAnalyzeRelease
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

BUILD SUCCESSFUL in 8m 11s
552 actionable tasks: 472 executed, 80 from cache
Configuration cache entry stored.
```

## tests

```
Calculating task graph as no cached configuration is available for tasks: :workspace:testDebugUnitTest :ai:testDebugUnitTest :app:testGithubDebugUnitTest
> Task :build-logic:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :build-logic:compileKotlin UP-TO-DATE
> Task :build-logic:compileJava NO-SOURCE
> Task :build-logic:pluginDescriptors UP-TO-DATE
> Task :build-logic:processResources UP-TO-DATE
> Task :build-logic:classes UP-TO-DATE
> Task :build-logic:jar UP-TO-DATE
> Task :app:preBuild UP-TO-DATE
> Task :common:preBuild UP-TO-DATE
> Task :app:preGithubDebugBuild UP-TO-DATE
> Task :common:preDebugBuild UP-TO-DATE
> Task :workspace:preBuild UP-TO-DATE
> Task :ai:preBuild UP-TO-DATE
> Task :workspace:preDebugBuild UP-TO-DATE
> Task :workspace:processDebugNavigationResources FROM-CACHE
> Task :workspace:generateDebugResources FROM-CACHE
> Task :common:generateDebugResources FROM-CACHE
> Task :workspace:preDebugUnitTestBuild UP-TO-DATE
> Task :workspace:javaPreCompileDebugUnitTest FROM-CACHE
> Task :ai:preDebugBuild UP-TO-DATE
> Task :workspace:javaPreCompileDebug FROM-CACHE
> Task :ai:generateDebugResources FROM-CACHE
> Task :app:generateGithubDebugBuildConfig
> Task :ai:processDebugNavigationResources FROM-CACHE
> Task :ai:generateDebugBuildConfig
> Task :workspace:packageDebugResources
> Task :workspace:parseDebugLocalResources FROM-CACHE
> Task :common:processDebugNavigationResources FROM-CACHE
> Task :common:packageDebugResources
> Task :ai:packageDebugResources
> Task :common:javaPreCompileDebug FROM-CACHE
> Task :common:parseDebugLocalResources FROM-CACHE
> Task :ai:javaPreCompileDebug FROM-CACHE
> Task :ai:preDebugUnitTestBuild UP-TO-DATE
> Task :ai:parseDebugLocalResources FROM-CACHE
> Task :workspace:generateDebugRFile FROM-CACHE
> Task :ai:generateDebugRFile FROM-CACHE
> Task :common:generateDebugRFile FROM-CACHE
> Task :ai:javaPreCompileDebugUnitTest FROM-CACHE
> Task :workspace:generateDebugUnitTestStubRFile
> Task :ai:extractDebugSupportedLocales FROM-CACHE
> Task :app:injectCrashlyticsMappingFileIdGithubDebug
> Task :app:injectCrashlyticsVersionControlInfoGithubDebug
> Task :app:processGithubDebugGoogleServices
> Task :app:extractGithubDebugSupportedLocales
> Task :ai:generateDebugUnitTestStubRFile
> Task :app:mapGithubDebugSourceSetPaths
> Task :common:extractDebugSupportedLocales FROM-CACHE
> Task :document:preBuild UP-TO-DATE
> Task :document:preDebugBuild UP-TO-DATE
> Task :material3:preBuild UP-TO-DATE
> Task :material3:preDebugBuild UP-TO-DATE
> Task :material3:extractDebugSupportedLocales FROM-CACHE
> Task :mediagen:preBuild UP-TO-DATE
> Task :mediagen:preDebugBuild UP-TO-DATE
> Task :document:extractDebugSupportedLocales FROM-CACHE
> Task :oauth:preBuild UP-TO-DATE
> Task :oauth:preDebugBuild UP-TO-DATE
> Task :mediagen:extractDebugSupportedLocales FROM-CACHE
> Task :search:preBuild UP-TO-DATE
> Task :search:preDebugBuild UP-TO-DATE
> Task :oauth:extractDebugSupportedLocales FROM-CACHE
> Task :searchmob:preBuild UP-TO-DATE
> Task :searchmob:preDebugBuild UP-TO-DATE
> Task :search:extractDebugSupportedLocales FROM-CACHE
> Task :speech:preBuild UP-TO-DATE
> Task :speech:preDebugBuild UP-TO-DATE
> Task :searchmob:extractDebugSupportedLocales FROM-CACHE
> Task :terminal:preBuild UP-TO-DATE
> Task :terminal:preDebugBuild UP-TO-DATE
> Task :speech:extractDebugSupportedLocales FROM-CACHE
> Task :ui:preBuild UP-TO-DATE
> Task :ui:preDebugBuild UP-TO-DATE
> Task :terminal:extractDebugSupportedLocales FROM-CACHE
> Task :web:buildWebUi UP-TO-DATE
> Task :web:preBuild UP-TO-DATE
> Task :web:preDebugBuild UP-TO-DATE
> Task :ui:extractDebugSupportedLocales FROM-CACHE
> Task :web:extractDebugSupportedLocales FROM-CACHE
> Task :app:generateGithubDebugResources FROM-CACHE
> Task :document:processDebugNavigationResources FROM-CACHE
> Task :workspace:extractDebugSupportedLocales FROM-CACHE
> Task :material3:processDebugNavigationResources FROM-CACHE
> Task :mediagen:processDebugNavigationResources FROM-CACHE
> Task :oauth:processDebugNavigationResources FROM-CACHE
> Task :search:processDebugNavigationResources FROM-CACHE
> Task :app:generateGithubDebugLocaleConfig FROM-CACHE
> Task :searchmob:processDebugNavigationResources FROM-CACHE
> Task :speech:processDebugNavigationResources FROM-CACHE
> Task :terminal:processDebugNavigationResources FROM-CACHE
> Task :ui:processDebugNavigationResources FROM-CACHE
> Task :web:processDebugNavigationResources FROM-CACHE
> Task :app:processGithubDebugNavigationResources
> Task :document:generateDebugResources FROM-CACHE
> Task :document:packageDebugResources
> Task :document:parseDebugLocalResources FROM-CACHE
> Task :document:generateDebugRFile FROM-CACHE
> Task :app:packageGithubDebugResources
> Task :app:parseGithubDebugLocalResources
> Task :app:generateGithubDebugRFile FROM-CACHE
> Task :document:javaPreCompileDebug FROM-CACHE
> Task :material3:generateDebugResources FROM-CACHE
> Task :material3:packageDebugResources
> Task :material3:parseDebugLocalResources FROM-CACHE
> Task :material3:generateDebugRFile FROM-CACHE
> Task :common:compileDebugKotlin
> Task :common:compileDebugJavaWithJavac NO-SOURCE
> Task :common:bundleLibCompileToJarDebug

> Task :workspace:compileDebugKotlin
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/workspace/src/main/java/me/rerere/workspace/sandbox/E2bEnvd.kt:200:52 Unused return value of 'runCatching'. It was coerced to 'Unit' due to a functional parameter type.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/workspace/src/main/java/me/rerere/workspace/sandbox/E2bEnvd.kt:204:13 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/workspace/src/main/java/me/rerere/workspace/sandbox/E2bEnvd.kt:314:95 Expression is unused.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/workspace/src/main/java/me/rerere/workspace/sandbox/SandboxShell.kt:143:13 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/workspace/src/main/java/me/rerere/workspace/sandbox/SandboxShell.kt:144:13 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/workspace/src/main/java/me/rerere/workspace/sandbox/SandboxShell.kt:162:9 Unused return value of 'runCatching'.

> Task :document:compileDebugKotlin
> Task :common:bundleLibRuntimeToJarDebug
> Task :common:processDebugJavaRes
> Task :document:compileDebugJavaWithJavac NO-SOURCE
> Task :document:bundleLibCompileToJarDebug
> Task :material3:javaPreCompileDebug FROM-CACHE
> Task :mediagen:generateDebugResources FROM-CACHE
> Task :mediagen:packageDebugResources
> Task :workspace:compileDebugJavaWithJavac NO-SOURCE
> Task :workspace:processDebugJavaRes
> Task :workspace:bundleLibRuntimeToJarDebug
> Task :mediagen:parseDebugLocalResources FROM-CACHE
> Task :workspace:bundleLibCompileToJarDebug
> Task :mediagen:generateDebugRFile FROM-CACHE
> Task :material3:compileDebugKotlin
> Task :material3:compileDebugJavaWithJavac NO-SOURCE
> Task :material3:bundleLibCompileToJarDebug
> Task :mediagen:javaPreCompileDebug FROM-CACHE
> Task :oauth:generateDebugResources FROM-CACHE
> Task :oauth:packageDebugResources
> Task :oauth:parseDebugLocalResources FROM-CACHE
> Task :oauth:generateDebugRFile FROM-CACHE
> Task :workspace:compileDebugUnitTestKotlin
> Task :workspace:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :workspace:processDebugUnitTestJavaRes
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
> Task :searchmob:writeDebugAarMetadata
> Task :speech:writeDebugAarMetadata
> Task :terminal:writeDebugAarMetadata
> Task :ui:writeDebugAarMetadata
> Task :web:writeDebugAarMetadata
> Task :workspace:writeDebugAarMetadata
> Task :app:checkGithubDebugAarMetadata
> Task :app:compileGithubDebugNavigationResources FROM-CACHE

> Task :ai:compileDebugKotlin
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/agent/AgentLoop.kt:311:65 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/Message.kt:24:35 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/Message.kt:375:66 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/StreamChunkHandler.kt:319:74 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/StreamChunkHandler.kt:356:66 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.

> Task :ai:compileDebugJavaWithJavac
> Task :ai:bundleLibRuntimeToJarDebug
> Task :ai:bundleLibCompileToJarDebug
> Task :app:mergeGithubDebugResources
> Task :ai:processDebugJavaRes
> Task :ui:compileDebugKotlin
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

> Task :ai:compileDebugUnitTestKotlin
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/test/java/me/rerere/ai/util/SseFailureTest.kt:91:60 Expression is unused.

> Task :terminal:compileDebugLibraryResources FROM-CACHE
> Task :ui:mapDebugSourceSetPaths
> Task :ui:compileDebugLibraryResources
> Task :web:mapDebugSourceSetPaths
> Task :web:compileDebugLibraryResources FROM-CACHE
> Task :workspace:mapDebugSourceSetPaths
> Task :workspace:compileDebugLibraryResources FROM-CACHE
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
> Task :ai:testDebugUnitTest
> Task :workspace:testDebugUnitTest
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

[Incubating] Problems report is available at: file:///home/runner/work/ai-stack/ai-stack/rikkahub/build/reports/problems/problems-report.html

BUILD SUCCESSFUL in 1m 56s
256 actionable tasks: 129 executed, 122 from cache, 5 up-to-date
Configuration cache entry stored.
```

## warnings

```
Every 'w:' line of the build logs (assemble, tests), one per line; a line present in both logs (the same source compiled twice) is printed once.

w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/workspace/src/main/java/me/rerere/workspace/sandbox/E2bEnvd.kt:200:52 Unused return value of 'runCatching'. It was coerced to 'Unit' due to a functional parameter type.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/workspace/src/main/java/me/rerere/workspace/sandbox/E2bEnvd.kt:204:13 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/workspace/src/main/java/me/rerere/workspace/sandbox/E2bEnvd.kt:314:95 Expression is unused.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/workspace/src/main/java/me/rerere/workspace/sandbox/SandboxShell.kt:143:13 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/workspace/src/main/java/me/rerere/workspace/sandbox/SandboxShell.kt:144:13 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/workspace/src/main/java/me/rerere/workspace/sandbox/SandboxShell.kt:162:9 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/agent/AgentLoop.kt:311:65 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/Message.kt:24:35 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/Message.kt:375:66 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/StreamChunkHandler.kt:319:74 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/ui/StreamChunkHandler.kt:356:66 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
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
no new Room schemas; main already has every exported version
```

## publish

```
https://github.com/thekidwhodoshit/ai-stack/releases/tag/aistack/720
```

## dispatch

```
(no output: the step did not run)
```

