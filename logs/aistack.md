# aistack

- run: 50040795379, attempt 1
- at: 2026-12-17T11:30:52Z
- commit: f9ba97c861752ba84b71247462240c9abb33885d
- result: success

## resolve

```
upstream base:   3.4.0
upstream newest: 3.4.0
version code: 403
version name: 3.4.0-f9ba97c
release tag:  aistack/f9ba97c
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
> Task :oauth:parseReleaseLocalResources
> Task :oauth:generateReleaseRFile

> Task :terminal:compileReleaseJavaWithJavac
Note: /home/runner/work/ai-stack/ai-stack/rikkahub/terminal/src/main/java/com/termux/terminal/TerminalSession.java uses or overrides a deprecated API.
Note: Recompile with -Xlint:deprecation for details.

> Task :ui:compileReleaseKotlin
> Task :ui:compileReleaseJavaWithJavac NO-SOURCE
> Task :ui:mergeReleaseGeneratedProguardFiles
> Task :ui:exportReleaseConsumerProguardFiles
> Task :oauth:javaPreCompileRelease
> Task :terminal:mergeReleaseGeneratedProguardFiles
> Task :terminal:exportReleaseConsumerProguardFiles
> Task :app:generateGithubReleaseBuildConfig
> Task :ai:extractReleaseSupportedLocales
> Task :app:injectCrashlyticsMappingFileIdGithubRelease
> Task :app:extractGithubReleaseVersionControlInfo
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
> Task :app:generateGithubReleaseLocaleConfig
> Task :app:generateGithubReleaseResources
> Task :app:checkGithubReleaseDuplicateClasses
> Task :oauth:compileReleaseKotlin
> Task :oauth:compileReleaseJavaWithJavac NO-SOURCE
> Task :oauth:mergeReleaseGeneratedProguardFiles
> Task :oauth:exportReleaseConsumerProguardFiles
> Task :document:bundleLibCompileToJarRelease
> Task :material3:bundleLibCompileToJarRelease
> Task :mediagen:bundleLibCompileToJarRelease
> Task :oauth:bundleLibCompileToJarRelease
> Task :speech:bundleLibCompileToJarRelease
> Task :terminal:bundleLibCompileToJarRelease
> Task :ui:bundleLibCompileToJarRelease
> Task :web:bundleLibCompileToJarRelease
> Task :app:packageGithubReleaseResources
> Task :workspace:bundleLibCompileToJarRelease
> Task :ai:prepareReleaseArtProfile
> Task :common:prepareReleaseArtProfile
> Task :app:javaPreCompileGithubRelease
> Task :material3:prepareReleaseArtProfile
> Task :document:prepareReleaseArtProfile
> Task :oauth:prepareReleaseArtProfile
> Task :mediagen:prepareReleaseArtProfile
> Task :search:prepareReleaseArtProfile
> Task :speech:prepareReleaseArtProfile
> Task :terminal:prepareReleaseArtProfile
> Task :ui:prepareReleaseArtProfile
> Task :web:prepareReleaseArtProfile
> Task :workspace:prepareReleaseArtProfile
> Task :ai:mapReleaseSourceSetPaths
> Task :ai:compileReleaseLibraryResources
> Task :ai:writeReleaseAarMetadata
> Task :common:writeReleaseAarMetadata
> Task :document:writeReleaseAarMetadata
> Task :material3:writeReleaseAarMetadata
> Task :mediagen:writeReleaseAarMetadata
> Task :oauth:writeReleaseAarMetadata
> Task :search:writeReleaseAarMetadata
> Task :speech:writeReleaseAarMetadata
> Task :terminal:writeReleaseAarMetadata
> Task :app:processGithubReleaseNavigationResources
> Task :ui:writeReleaseAarMetadata
> Task :web:writeReleaseAarMetadata
> Task :workspace:writeReleaseAarMetadata
> Task :app:mergeGithubReleaseArtProfile
> Task :app:parseGithubReleaseLocalResources
> Task :app:compileGithubReleaseNavigationResources
> Task :app:generateGithubReleaseRFile
> Task :app:createGithubReleaseCompatibleScreenManifests
> Task :ai:extractDeepLinksRelease
> Task :app:checkGithubReleaseAarMetadata
> Task :app:extractDeepLinksGithubRelease
> Task :common:extractDeepLinksRelease
> Task :ai:processReleaseManifest
> Task :document:extractDeepLinksRelease
> Task :common:processReleaseManifest
> Task :document:processReleaseManifest
> Task :material3:extractDeepLinksRelease
> Task :mediagen:extractDeepLinksRelease
> Task :material3:processReleaseManifest
> Task :mediagen:processReleaseManifest
> Task :oauth:extractDeepLinksRelease
> Task :search:extractDeepLinksRelease
> Task :search:processReleaseManifest
> Task :oauth:processReleaseManifest
> Task :speech:extractDeepLinksRelease
> Task :terminal:extractDeepLinksRelease
> Task :speech:processReleaseManifest
> Task :ui:extractDeepLinksRelease
> Task :terminal:processReleaseManifest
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
> Task :ai:compileReleaseKotlin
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
> Task :speech:processReleaseJavaRes
> Task :terminal:processReleaseJavaRes NO-SOURCE
> Task :ui:processReleaseJavaRes
> Task :web:processReleaseJavaRes
> Task :workspace:processReleaseJavaRes
> Task :app:processGithubReleaseMainManifest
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
> Task :app:processGithubReleaseManifest
> Task :app:processGithubReleaseManifestForPackage
> Task :ai:extractProguardFiles
> Task :common:createFullJarRelease
> Task :common:extractProguardFiles
> Task :app:mergeGithubReleaseAssets
> Task :app:compressGithubReleaseAssets
> Task :common:prepareLintJarForPublish
> Task :common:checkReleaseAarMetadata
> Task :common:extractDeepLinksForAarRelease
> Task :common:extractReleaseAnnotations
> Task :common:mergeReleaseConsumerProguardFiles
> Task :common:generateReleaseLintModel
> Task :common:writeReleaseLintModelMetadata
> Task :ai:prepareLintJarForPublish
> Task :document:createFullJarRelease
> Task :document:extractProguardFiles
> Task :common:mergeReleaseJavaResource
> Task :document:generateReleaseLintModel
> Task :document:prepareLintJarForPublish
> Task :common:syncReleaseLibJars
> Task :material3:createFullJarRelease
> Task :material3:extractProguardFiles
> Task :common:bundleReleaseLocalLintAar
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
> Task :material3:generateReleaseLintModel
> Task :speech:extractProguardFiles
> Task :speech:prepareLintJarForPublish
> Task :terminal:createFullJarRelease
> Task :terminal:extractProguardFiles
> Task :terminal:generateReleaseLintModel
> Task :terminal:prepareLintJarForPublish
> Task :ui:createFullJarRelease
> Task :ui:extractProguardFiles
> Task :speech:generateReleaseLintModel
> Task :ui:prepareLintJarForPublish
> Task :web:createFullJarRelease
> Task :web:extractProguardFiles
> Task :web:generateReleaseLintModel
> Task :web:prepareLintJarForPublish
> Task :workspace:createFullJarRelease
> Task :workspace:extractProguardFiles
> Task :ui:generateReleaseLintModel
> Task :workspace:prepareLintJarForPublish
> Task :workspace:generateReleaseLintModel
> Task :search:extractDeepLinksForAarRelease
> Task :search:checkReleaseAarMetadata
> Task :ai:checkReleaseAarMetadata
> Task :ai:extractDeepLinksForAarRelease
> Task :web:checkReleaseAarMetadata
> Task :web:extractDeepLinksForAarRelease
> Task :web:extractReleaseAnnotations
> Task :web:mergeReleaseConsumerProguardFiles
> Task :ai:extractReleaseAnnotations
> Task :document:checkReleaseAarMetadata
> Task :document:extractDeepLinksForAarRelease
> Task :document:extractReleaseAnnotations
> Task :document:mergeReleaseConsumerProguardFiles
> Task :document:mergeReleaseJavaResource
> Task :document:syncReleaseLibJars
> Task :document:bundleReleaseLocalLintAar
> Task :web:mergeReleaseJavaResource
> Task :speech:checkReleaseAarMetadata
> Task :speech:extractDeepLinksForAarRelease
> Task :web:syncReleaseLibJars
> Task :speech:extractReleaseAnnotations
> Task :web:bundleReleaseLocalLintAar
> Task :speech:mergeReleaseConsumerProguardFiles
> Task :speech:mergeReleaseJavaResource
> Task :mediagen:checkReleaseAarMetadata
> Task :mediagen:extractDeepLinksForAarRelease
> Task :mediagen:extractReleaseAnnotations
> Task :mediagen:mergeReleaseConsumerProguardFiles
> Task :speech:syncReleaseLibJars
> Task :speech:bundleReleaseLocalLintAar
> Task :mediagen:mergeReleaseJavaResource
> Task :material3:checkReleaseAarMetadata
> Task :ai:processReleaseJavaRes
> Task :mediagen:syncReleaseLibJars
> Task :mediagen:bundleReleaseLocalLintAar
> Task :material3:extractDeepLinksForAarRelease
> Task :material3:extractReleaseAnnotations
> Task :material3:mergeReleaseConsumerProguardFiles
> Task :material3:mergeReleaseJavaResource
> Task :ai:mergeReleaseJavaResource
> Task :material3:syncReleaseLibJars
> Task :material3:bundleReleaseLocalLintAar
> Task :ui:checkReleaseAarMetadata
> Task :ui:extractDeepLinksForAarRelease
> Task :ui:mergeReleaseConsumerProguardFiles
> Task :ui:mergeReleaseJavaResource
> Task :workspace:checkReleaseAarMetadata
> Task :workspace:extractDeepLinksForAarRelease
> Task :ui:extractReleaseAnnotations
> Task :workspace:extractReleaseAnnotations
> Task :workspace:mergeReleaseConsumerProguardFiles
> Task :workspace:mergeReleaseJavaResource
> Task :ui:syncReleaseLibJars
> Task :ui:bundleReleaseLocalLintAar
> Task :workspace:syncReleaseLibJars
> Task :workspace:bundleReleaseLocalLintAar
> Task :terminal:checkReleaseAarMetadata
> Task :terminal:extractDeepLinksForAarRelease
> Task :terminal:mergeReleaseConsumerProguardFiles
> Task :terminal:extractReleaseAnnotations
> Task :terminal:mergeReleaseJavaResource
> Task :oauth:checkReleaseAarMetadata
> Task :oauth:extractDeepLinksForAarRelease
> Task :terminal:syncReleaseLibJars
> Task :terminal:bundleReleaseLocalLintAar
> Task :oauth:mergeReleaseConsumerProguardFiles
> Task :app:mergeGithubReleaseResources
> Task :oauth:extractReleaseAnnotations
> Task :oauth:mergeReleaseJavaResource
> Task :ai:writeReleaseLintModelMetadata
> Task :ai:compileReleaseJavaWithJavac
> Task :oauth:syncReleaseLibJars
> Task :ai:mergeReleaseGeneratedProguardFiles
> Task :ai:exportReleaseConsumerProguardFiles
> Task :ai:bundleLibCompileToJarRelease
> Task :ai:bundleLibRuntimeToJarRelease
> Task :ai:generateReleaseLintVitalModel
> Task :app:processGithubReleaseResources
> Task :ai:createFullJarRelease
> Task :ai:generateReleaseLintModel
> Task :search:extractReleaseAnnotations
> Task :ai:mergeReleaseConsumerProguardFiles
> Task :ai:syncReleaseLibJars
> Task :ai:bundleReleaseLocalLintAar
> Task :oauth:bundleReleaseLocalLintAar
> Task :search:compileReleaseKotlin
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
> Task :ai:lintVitalAnalyzeRelease
> Task :document:lintVitalAnalyzeRelease
> Task :material3:writeReleaseLintModelMetadata
> Task :material3:lintVitalAnalyzeRelease
> Task :mediagen:writeReleaseLintModelMetadata
> Task :mediagen:lintVitalAnalyzeRelease
> Task :oauth:writeReleaseLintModelMetadata
> Task :search:writeReleaseLintModelMetadata
> Task :oauth:lintVitalAnalyzeRelease
> Task :speech:writeReleaseLintModelMetadata
> Task :terminal:lintVitalAnalyzeRelease
> Task :terminal:writeReleaseLintModelMetadata
> Task :app:kspGithubReleaseKotlin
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

BUILD SUCCESSFUL in 10m
516 actionable tasks: 516 executed
Configuration cache entry stored.
```

## warnings

```
Every 'w:' line of the assemble log, one per line.

w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/material3/material-color-utilities/kotlin/dynamiccolor/ColorSpec2025.kt:902:37 Unnecessary non-null assertion (!!) on a non-null receiver of type 'DynamicColor'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/material3/material-color-utilities/kotlin/dynamiccolor/ColorSpec2025.kt:1105:36 Unnecessary non-null assertion (!!) on a non-null receiver of type 'DynamicColor'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/material3/material-color-utilities/kotlin/dynamiccolor/ColorSpec2025.kt:1251:33 Unnecessary non-null assertion (!!) on a non-null receiver of type 'DynamicColor'.
```

## publish

```
https://github.com/thekidwhodoshit/ai-stack/releases/tag/aistack/f9ba97c
```

