# aistack

- run: 50392448211, attempt 1
- at: 2026-12-18T21:38:53Z
- commit: 125fdc6d0a8cc568c713ea99b2da19f964a65acb
- result: success

## resolve

```
upstream base:   3.4.0
upstream newest: 3.4.0
version code: 442
version name: 3.4.0-442
release tag:  aistack/442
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
> Task :mediagen:extractReleaseSupportedLocales
> Task :oauth:extractReleaseSupportedLocales
> Task :search:extractReleaseSupportedLocales
> Task :searchmob:extractReleaseSupportedLocales
> Task :speech:extractReleaseSupportedLocales
> Task :terminal:extractReleaseSupportedLocales
> Task :ui:extractReleaseSupportedLocales
> Task :web:extractReleaseSupportedLocales
> Task :workspace:extractReleaseSupportedLocales
> Task :app:checkGithubReleaseDuplicateClasses
> Task :app:generateGithubReleaseResources
> Task :app:generateGithubReleaseLocaleConfig
> Task :app:processGithubReleaseNavigationResources
> Task :document:bundleLibCompileToJarRelease
> Task :material3:bundleLibCompileToJarRelease
> Task :mediagen:bundleLibCompileToJarRelease
> Task :oauth:bundleLibCompileToJarRelease
> Task :speech:bundleLibCompileToJarRelease
> Task :terminal:bundleLibCompileToJarRelease
> Task :web:bundleLibCompileToJarRelease
> Task :workspace:bundleLibCompileToJarRelease
> Task :app:packageGithubReleaseResources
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
> Task :web:prepareReleaseArtProfile
> Task :workspace:prepareReleaseArtProfile
> Task :app:parseGithubReleaseLocalResources
> Task :app:generateGithubReleaseRFile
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
> Task :app:mergeGithubReleaseArtProfile
> Task :web:writeReleaseAarMetadata
> Task :workspace:writeReleaseAarMetadata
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
> Task :material3:processReleaseManifest
> Task :mediagen:extractDeepLinksRelease
> Task :mediagen:processReleaseManifest
> Task :oauth:extractDeepLinksRelease
> Task :oauth:processReleaseManifest
> Task :search:extractDeepLinksRelease
> Task :search:processReleaseManifest
> Task :searchmob:extractDeepLinksRelease
> Task :searchmob:processReleaseManifest
> Task :speech:extractDeepLinksRelease
> Task :speech:processReleaseManifest
> Task :terminal:extractDeepLinksRelease
> Task :terminal:processReleaseManifest
> Task :ui:extractDeepLinksRelease
> Task :ui:processReleaseManifest
> Task :web:extractDeepLinksRelease
> Task :ai:compileReleaseKotlin
> Task :web:processReleaseManifest
> Task :workspace:extractDeepLinksRelease
> Task :ui:compileReleaseKotlin
> Task :ui:compileReleaseJavaWithJavac NO-SOURCE
> Task :workspace:processReleaseManifest
> Task :ui:mergeReleaseGeneratedProguardFiles
> Task :ui:exportReleaseConsumerProguardFiles
> Task :ui:bundleLibCompileToJarRelease
> Task :common:mapReleaseSourceSetPaths
> Task :common:compileReleaseLibraryResources
> Task :document:mapReleaseSourceSetPaths
> Task :document:compileReleaseLibraryResources
> Task :ai:compileReleaseJavaWithJavac
> Task :material3:mapReleaseSourceSetPaths
> Task :ai:mergeReleaseGeneratedProguardFiles
> Task :ai:exportReleaseConsumerProguardFiles
> Task :ai:bundleLibCompileToJarRelease
> Task :ai:bundleLibRuntimeToJarRelease
> Task :material3:compileReleaseLibraryResources
> Task :mediagen:mapReleaseSourceSetPaths
> Task :mediagen:compileReleaseLibraryResources
> Task :oauth:mapReleaseSourceSetPaths
> Task :oauth:compileReleaseLibraryResources
> Task :search:mapReleaseSourceSetPaths
> Task :search:compileReleaseLibraryResources
> Task :searchmob:mapReleaseSourceSetPaths
> Task :searchmob:compileReleaseLibraryResources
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
> Task :app:processGithubReleaseMainManifest
> Task :searchmob:processReleaseJavaRes
> Task :speech:processReleaseJavaRes
> Task :terminal:processReleaseJavaRes NO-SOURCE
> Task :ui:processReleaseJavaRes
> Task :app:processGithubReleaseManifest
> Task :web:processReleaseJavaRes
> Task :workspace:processReleaseJavaRes
> Task :app:processGithubReleaseManifestForPackage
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
> Task :app:mergeGithubReleaseStartupProfile
> Task :search:mergeReleaseAssets
> Task :speech:generateReleaseAssets UP-TO-DATE
> Task :searchmob:generateReleaseAssets UP-TO-DATE
> Task :speech:mergeReleaseAssets
> Task :terminal:generateReleaseAssets UP-TO-DATE
> Task :searchmob:mergeReleaseAssets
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
> Task :app:mergeGithubReleaseAssets
> Task :common:generateReleaseLintModel
> Task :app:compressGithubReleaseAssets
> Task :common:prepareLintJarForPublish
> Task :ai:generateReleaseLintVitalModel
> Task :common:extractDeepLinksForAarRelease
> Task :common:checkReleaseAarMetadata
> Task :common:extractReleaseAnnotations
> Task :common:mergeReleaseConsumerProguardFiles
> Task :common:writeReleaseLintModelMetadata
> Task :ai:prepareLintJarForPublish
> Task :common:mergeReleaseJavaResource
> Task :ai:createFullJarRelease
> Task :ai:generateReleaseLintModel
> Task :common:syncReleaseLibJars
> Task :common:bundleReleaseLocalLintAar
> Task :document:createFullJarRelease
> Task :document:extractProguardFiles
> Task :document:generateReleaseLintModel
> Task :app:mergeGithubReleaseResources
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
> Task :searchmob:checkReleaseAarMetadata
> Task :searchmob:extractDeepLinksForAarRelease
> Task :searchmob:extractReleaseAnnotations
> Task :searchmob:mergeReleaseConsumerProguardFiles
> Task :searchmob:mergeReleaseJavaResource
> Task :searchmob:syncReleaseLibJars
> Task :searchmob:bundleReleaseLocalLintAar
> Task :ai:writeReleaseLintModelMetadata
> Task :app:processGithubReleaseResources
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
> Task :document:lintVitalAnalyzeRelease
> Task :material3:writeReleaseLintModelMetadata
> Task :material3:lintVitalAnalyzeRelease
> Task :mediagen:writeReleaseLintModelMetadata
> Task :mediagen:lintVitalAnalyzeRelease
> Task :oauth:writeReleaseLintModelMetadata
> Task :searchmob:writeReleaseLintModelMetadata
> Task :ai:lintVitalAnalyzeRelease
> Task :search:writeReleaseLintModelMetadata
> Task :oauth:lintVitalAnalyzeRelease
> Task :search:lintVitalAnalyzeRelease
> Task :speech:writeReleaseLintModelMetadata
> Task :terminal:lintVitalAnalyzeRelease
> Task :terminal:writeReleaseLintModelMetadata
> Task :app:kspGithubReleaseKotlin
> Task :searchmob:lintVitalAnalyzeRelease
> Task :ui:writeReleaseLintModelMetadata
> Task :speech:lintVitalAnalyzeRelease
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

BUILD SUCCESSFUL in 7m 9s
552 actionable tasks: 552 executed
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
https://github.com/thekidwhodoshit/ai-stack/releases/tag/aistack/442
```

