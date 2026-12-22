# aistack

- run: 51100164423, attempt 1
- at: 2026-12-22T16:02:29Z
- commit: 73c372e5b85946d162996a84b6094e39ae443fb4
- result: success

## resolve

```
upstream base:   3.4.1
upstream newest: 3.4.1
version code: 589
version name: 3.4.1-589
release tag:  aistack/589
```

## signing

```
signing key restored
```

## gservices

```
placeholder written; package_name must match the applicationId (dev.aistack) or the google-services plugin fails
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
> Task :material3:extractReleaseSupportedLocales FROM-CACHE
> Task :mediagen:extractReleaseSupportedLocales FROM-CACHE
> Task :oauth:extractReleaseSupportedLocales
> Task :search:extractReleaseSupportedLocales
> Task :searchmob:extractReleaseSupportedLocales FROM-CACHE
> Task :speech:extractReleaseSupportedLocales FROM-CACHE
> Task :terminal:extractReleaseSupportedLocales FROM-CACHE
> Task :ui:extractReleaseSupportedLocales
> Task :web:extractReleaseSupportedLocales FROM-CACHE
> Task :workspace:extractReleaseSupportedLocales FROM-CACHE
> Task :app:generateGithubReleaseLocaleConfig
> Task :app:generateGithubReleaseResources
> Task :app:packageGithubReleaseResources
> Task :ui:compileReleaseKotlin
> Task :app:processGithubReleaseNavigationResources
> Task :app:parseGithubReleaseLocalResources
> Task :app:generateGithubReleaseRFile
> Task :document:bundleLibCompileToJarRelease
> Task :material3:bundleLibCompileToJarRelease
> Task :mediagen:bundleLibCompileToJarRelease
> Task :oauth:bundleLibCompileToJarRelease
> Task :speech:bundleLibCompileToJarRelease
> Task :terminal:bundleLibCompileToJarRelease
> Task :web:bundleLibCompileToJarRelease
> Task :workspace:bundleLibCompileToJarRelease
> Task :ui:compileReleaseJavaWithJavac NO-SOURCE
> Task :ui:mergeReleaseGeneratedProguardFiles
> Task :ui:exportReleaseConsumerProguardFiles
> Task :ui:bundleLibCompileToJarRelease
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
> Task :web:prepareReleaseArtProfile
> Task :workspace:prepareReleaseArtProfile
> Task :app:javaPreCompileGithubRelease
> Task :ai:mapReleaseSourceSetPaths
> Task :ai:compileReleaseLibraryResources
> Task :ai:writeReleaseAarMetadata
> Task :common:writeReleaseAarMetadata
> Task :document:writeReleaseAarMetadata
> Task :material3:writeReleaseAarMetadata
> Task :mediagen:writeReleaseAarMetadata
> Task :oauth:writeReleaseAarMetadata
> Task :search:writeReleaseAarMetadata
> Task :searchmob:writeReleaseAarMetadata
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
> Task :app:checkGithubReleaseDuplicateClasses
> Task :app:extractDeepLinksGithubRelease
> Task :common:extractDeepLinksRelease FROM-CACHE
> Task :ai:processReleaseManifest
> Task :document:extractDeepLinksRelease FROM-CACHE
> Task :common:processReleaseManifest
> Task :material3:extractDeepLinksRelease FROM-CACHE
> Task :document:processReleaseManifest
> Task :mediagen:extractDeepLinksRelease FROM-CACHE
> Task :material3:processReleaseManifest
> Task :oauth:extractDeepLinksRelease FROM-CACHE
> Task :mediagen:processReleaseManifest
> Task :search:extractDeepLinksRelease FROM-CACHE
> Task :search:processReleaseManifest
> Task :oauth:processReleaseManifest
> Task :searchmob:extractDeepLinksRelease FROM-CACHE
> Task :speech:extractDeepLinksRelease FROM-CACHE
> Task :searchmob:processReleaseManifest
> Task :speech:processReleaseManifest
> Task :terminal:extractDeepLinksRelease FROM-CACHE
> Task :ui:extractDeepLinksRelease FROM-CACHE
> Task :terminal:processReleaseManifest
> Task :ui:processReleaseManifest
> Task :web:extractDeepLinksRelease FROM-CACHE
> Task :workspace:extractDeepLinksRelease FROM-CACHE
> Task :web:processReleaseManifest
> Task :workspace:processReleaseManifest
> Task :common:mapReleaseSourceSetPaths
> Task :common:compileReleaseLibraryResources FROM-CACHE
> Task :document:mapReleaseSourceSetPaths
> Task :document:compileReleaseLibraryResources FROM-CACHE
> Task :material3:mapReleaseSourceSetPaths
> Task :material3:compileReleaseLibraryResources FROM-CACHE
> Task :mediagen:mapReleaseSourceSetPaths
> Task :mediagen:compileReleaseLibraryResources FROM-CACHE
> Task :oauth:mapReleaseSourceSetPaths
> Task :app:processGithubReleaseMainManifest
> Task :app:processGithubReleaseManifest
> Task :app:processGithubReleaseManifestForPackage
> Task :search:mapReleaseSourceSetPaths
> Task :oauth:compileReleaseLibraryResources
> Task :searchmob:mapReleaseSourceSetPaths
> Task :searchmob:compileReleaseLibraryResources FROM-CACHE
> Task :speech:mapReleaseSourceSetPaths
> Task :speech:compileReleaseLibraryResources FROM-CACHE
> Task :terminal:mapReleaseSourceSetPaths
> Task :terminal:compileReleaseLibraryResources FROM-CACHE
> Task :ui:mapReleaseSourceSetPaths
> Task :search:compileReleaseLibraryResources
> Task :web:mapReleaseSourceSetPaths
> Task :web:compileReleaseLibraryResources FROM-CACHE
> Task :workspace:mapReleaseSourceSetPaths
> Task :workspace:compileReleaseLibraryResources FROM-CACHE
> Task :ui:compileReleaseLibraryResources
> Task :common:bundleLibRuntimeToJarRelease
> Task :material3:bundleLibRuntimeToJarRelease
> Task :document:bundleLibRuntimeToJarRelease
> Task :oauth:bundleLibRuntimeToJarRelease
> Task :mediagen:bundleLibRuntimeToJarRelease
> Task :searchmob:bundleLibRuntimeToJarRelease
> Task :speech:bundleLibRuntimeToJarRelease
> Task :terminal:bundleLibRuntimeToJarRelease
> Task :ui:bundleLibRuntimeToJarRelease
> Task :web:bundleLibRuntimeToJarRelease
> Task :workspace:bundleLibRuntimeToJarRelease
> Task :app:extractProguardFiles
> Task :common:processReleaseJavaRes
> Task :ai:processReleaseJavaRes
> Task :material3:processReleaseJavaRes
> Task :document:processReleaseJavaRes
> Task :oauth:processReleaseJavaRes
> Task :mediagen:processReleaseJavaRes
> Task :searchmob:processReleaseJavaRes
> Task :terminal:processReleaseJavaRes NO-SOURCE
> Task :speech:processReleaseJavaRes
> Task :ui:processReleaseJavaRes
> Task :workspace:processReleaseJavaRes
> Task :web:processReleaseJavaRes
> Task :ai:generateReleaseAssets UP-TO-DATE
> Task :app:mergeGithubReleaseStartupProfile
> Task :app:generateGithubReleaseAssets UP-TO-DATE
> Task :common:generateReleaseAssets UP-TO-DATE
> Task :ai:mergeReleaseAssets
> Task :document:generateReleaseAssets UP-TO-DATE
> Task :common:mergeReleaseAssets
> Task :material3:generateReleaseAssets UP-TO-DATE
> Task :material3:mergeReleaseAssets
> Task :document:mergeReleaseAssets
> Task :mediagen:generateReleaseAssets UP-TO-DATE
> Task :oauth:generateReleaseAssets UP-TO-DATE
> Task :mediagen:mergeReleaseAssets
> Task :oauth:mergeReleaseAssets
> Task :search:generateReleaseAssets UP-TO-DATE
> Task :searchmob:generateReleaseAssets UP-TO-DATE
> Task :search:mergeReleaseAssets
> Task :speech:generateReleaseAssets UP-TO-DATE
> Task :searchmob:mergeReleaseAssets
> Task :terminal:generateReleaseAssets UP-TO-DATE
> Task :speech:mergeReleaseAssets
> Task :ui:generateReleaseAssets UP-TO-DATE
> Task :terminal:mergeReleaseAssets
> Task :web:generateReleaseAssets UP-TO-DATE
> Task :web:mergeReleaseAssets
> Task :workspace:generateReleaseAssets UP-TO-DATE
> Task :ui:mergeReleaseAssets
> Task :ai:extractProguardFiles
> Task :common:createFullJarRelease
> Task :common:extractProguardFiles
> Task :workspace:mergeReleaseAssets
> Task :common:generateReleaseLintModel
> Task :ai:compileReleaseJavaWithJavac
> Task :common:prepareLintJarForPublish
> Task :ai:mergeReleaseGeneratedProguardFiles
> Task :ai:exportReleaseConsumerProguardFiles
> Task :ai:bundleLibCompileToJarRelease
> Task :app:mergeGithubReleaseAssets
> Task :ai:bundleLibRuntimeToJarRelease
> Task :app:compressGithubReleaseAssets
> Task :common:checkReleaseAarMetadata
> Task :common:extractDeepLinksForAarRelease
> Task :app:mergeGithubReleaseResources
> Task :ai:generateReleaseLintVitalModel
> Task :common:mergeReleaseConsumerProguardFiles
> Task :common:mergeReleaseJavaResource
> Task :common:writeReleaseLintModelMetadata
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
> Task :common:extractReleaseAnnotations
> Task :common:syncReleaseLibJars
> Task :common:bundleReleaseLocalLintAar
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
> Task :app:processGithubReleaseResources
> Task :web:prepareLintJarForPublish
> Task :workspace:createFullJarRelease
> Task :workspace:extractProguardFiles
> Task :web:generateReleaseLintModel
> Task :workspace:prepareLintJarForPublish
> Task :search:checkReleaseAarMetadata
> Task :search:extractDeepLinksForAarRelease FROM-CACHE
> Task :workspace:generateReleaseLintModel
> Task :ai:checkReleaseAarMetadata
> Task :ai:extractDeepLinksForAarRelease FROM-CACHE
> Task :search:extractReleaseAnnotations
> Task :ai:extractReleaseAnnotations
> Task :ai:mergeReleaseConsumerProguardFiles
> Task :web:checkReleaseAarMetadata
> Task :ai:mergeReleaseJavaResource
> Task :web:extractDeepLinksForAarRelease FROM-CACHE
> Task :ai:syncReleaseLibJars
> Task :ai:bundleReleaseLocalLintAar
> Task :web:mergeReleaseConsumerProguardFiles
> Task :web:extractReleaseAnnotations
> Task :document:checkReleaseAarMetadata
> Task :document:extractDeepLinksForAarRelease FROM-CACHE
> Task :web:mergeReleaseJavaResource
> Task :document:extractReleaseAnnotations
> Task :document:mergeReleaseConsumerProguardFiles
> Task :document:mergeReleaseJavaResource
> Task :web:syncReleaseLibJars
> Task :web:bundleReleaseLocalLintAar
> Task :document:syncReleaseLibJars
> Task :document:bundleReleaseLocalLintAar
> Task :speech:checkReleaseAarMetadata
> Task :speech:extractDeepLinksForAarRelease FROM-CACHE
> Task :speech:mergeReleaseConsumerProguardFiles
> Task :speech:mergeReleaseJavaResource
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
> Task :speech:extractReleaseAnnotations
> Task :ui:extractDeepLinksForAarRelease FROM-CACHE
> Task :speech:syncReleaseLibJars
> Task :speech:bundleReleaseLocalLintAar
> Task :ui:mergeReleaseConsumerProguardFiles
> Task :ui:mergeReleaseJavaResource
> Task :workspace:checkReleaseAarMetadata
> Task :workspace:extractDeepLinksForAarRelease FROM-CACHE
> Task :workspace:extractReleaseAnnotations
> Task :workspace:mergeReleaseConsumerProguardFiles
> Task :workspace:mergeReleaseJavaResource
> Task :workspace:syncReleaseLibJars
> Task :workspace:bundleReleaseLocalLintAar
> Task :terminal:checkReleaseAarMetadata
> Task :terminal:extractDeepLinksForAarRelease FROM-CACHE
> Task :ui:extractReleaseAnnotations
> Task :terminal:extractReleaseAnnotations
> Task :terminal:mergeReleaseConsumerProguardFiles
> Task :terminal:mergeReleaseJavaResource
> Task :terminal:syncReleaseLibJars
> Task :terminal:bundleReleaseLocalLintAar
> Task :ui:syncReleaseLibJars
> Task :oauth:checkReleaseAarMetadata
> Task :oauth:extractDeepLinksForAarRelease FROM-CACHE
> Task :ui:bundleReleaseLocalLintAar
> Task :oauth:extractReleaseAnnotations
> Task :oauth:mergeReleaseConsumerProguardFiles
> Task :oauth:mergeReleaseJavaResource
> Task :searchmob:checkReleaseAarMetadata
> Task :searchmob:extractDeepLinksForAarRelease FROM-CACHE
> Task :oauth:syncReleaseLibJars
> Task :oauth:bundleReleaseLocalLintAar
> Task :searchmob:extractReleaseAnnotations
> Task :searchmob:mergeReleaseConsumerProguardFiles
> Task :searchmob:mergeReleaseJavaResource
> Task :ai:writeReleaseLintModelMetadata
> Task :searchmob:syncReleaseLibJars
> Task :searchmob:bundleReleaseLocalLintAar
> Task :search:compileReleaseKotlin
> Task :search:compileReleaseJavaWithJavac NO-SOURCE
> Task :search:mergeReleaseGeneratedProguardFiles
> Task :search:exportReleaseConsumerProguardFiles
> Task :search:bundleLibCompileToJarRelease
> Task :search:bundleLibRuntimeToJarRelease
> Task :search:processReleaseJavaRes
> Task :search:createFullJarRelease
> Task :search:generateReleaseLintModel
> Task :search:mergeReleaseConsumerProguardFiles
> Task :search:mergeReleaseJavaResource
> Task :search:syncReleaseLibJars
> Task :search:bundleReleaseLocalLintAar
> Task :common:lintVitalAnalyzeRelease
> Task :document:writeReleaseLintModelMetadata
> Task :ai:lintVitalAnalyzeRelease
> Task :document:lintVitalAnalyzeRelease
> Task :material3:writeReleaseLintModelMetadata
> Task :app:kspGithubReleaseKotlin
> Task :material3:lintVitalAnalyzeRelease
> Task :mediagen:writeReleaseLintModelMetadata
> Task :mediagen:lintVitalAnalyzeRelease
> Task :oauth:writeReleaseLintModelMetadata
> Task :searchmob:writeReleaseLintModelMetadata
> Task :oauth:lintVitalAnalyzeRelease
> Task :search:writeReleaseLintModelMetadata
> Task :search:lintVitalAnalyzeRelease
> Task :speech:writeReleaseLintModelMetadata
> Task :terminal:lintVitalAnalyzeRelease
> Task :terminal:writeReleaseLintModelMetadata
> Task :speech:lintVitalAnalyzeRelease
> Task :ui:writeReleaseLintModelMetadata
> Task :web:lintVitalAnalyzeRelease
> Task :web:writeReleaseLintModelMetadata
> Task :searchmob:lintVitalAnalyzeRelease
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

BUILD SUCCESSFUL in 14m 22s
552 actionable tasks: 472 executed, 80 from cache
Configuration cache entry stored.
```

## warnings

```
Every 'w:' line of the assemble log, one per line.

w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/material3/build.gradle.kts:9:20: 'fun srcDir(srcDir: Any): Any' is deprecated. Use `directories` mutable set instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/material3/material-color-utilities/kotlin/dynamiccolor/ColorSpec2025.kt:902:37 Unnecessary non-null assertion (!!) on a non-null receiver of type 'DynamicColor'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/material3/material-color-utilities/kotlin/dynamiccolor/ColorSpec2025.kt:1105:36 Unnecessary non-null assertion (!!) on a non-null receiver of type 'DynamicColor'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/material3/material-color-utilities/kotlin/dynamiccolor/ColorSpec2025.kt:1251:33 Unnecessary non-null assertion (!!) on a non-null receiver of type 'DynamicColor'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/workspace/src/main/java/me/rerere/workspace/ChrootOrphans.kt:39:26 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/workspace/src/main/java/me/rerere/workspace/ChrootOrphans.kt:49:24 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/workspace/src/main/java/me/rerere/workspace/RootfsPatcher.kt:148:13 Unused return value of 'runCatching'. It was coerced to 'Unit' due to a functional parameter type.
```

## schemas

```
no new Room schemas; main already has every exported version
```

## publish

```
https://github.com/thekidwhodoshit/ai-stack/releases/tag/aistack/589
```

## dispatch

```
dispatch tag aistack-build-589 deleted
```

