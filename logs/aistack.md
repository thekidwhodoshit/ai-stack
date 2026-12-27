# aistack

- run: 52083629287, attempt 1
- at: 2026-12-27T09:02:31Z
- commit: 2a873dc4d6d8386a99a20563e3e56a8d2929a31a
- result: success

## resolve

```
upstream base:   3.4.1
upstream newest: 3.4.1
version code: 658
version name: 3.4.1-658
release tag:  aistack/658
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
> Task :web:exportReleaseConsumerProguardFiles
> Task :app:mapGithubReleaseSourceSetPaths
> Task :common:extractReleaseSupportedLocales FROM-CACHE
> Task :document:extractReleaseSupportedLocales FROM-CACHE
> Task :material3:extractReleaseSupportedLocales FROM-CACHE
> Task :mediagen:extractReleaseSupportedLocales FROM-CACHE
> Task :oauth:extractReleaseSupportedLocales FROM-CACHE
> Task :search:extractReleaseSupportedLocales FROM-CACHE
> Task :searchmob:extractReleaseSupportedLocales FROM-CACHE
> Task :speech:extractReleaseSupportedLocales FROM-CACHE
> Task :terminal:extractReleaseSupportedLocales FROM-CACHE
> Task :ui:extractReleaseSupportedLocales FROM-CACHE
> Task :web:extractReleaseSupportedLocales FROM-CACHE
> Task :workspace:extractReleaseSupportedLocales FROM-CACHE
> Task :app:generateGithubReleaseLocaleConfig FROM-CACHE
> Task :app:generateGithubReleaseResources FROM-CACHE
> Task :app:packageGithubReleaseResources
> Task :app:mergeGithubReleaseNativeLibs
> Task :app:processGithubReleaseNavigationResources FROM-CACHE
> Task :app:parseGithubReleaseLocalResources
> Task :app:generateGithubReleaseRFile FROM-CACHE
> Task :document:bundleLibCompileToJarRelease
> Task :mediagen:bundleLibCompileToJarRelease
> Task :oauth:bundleLibCompileToJarRelease
> Task :app:stripGithubReleaseDebugSymbols
> Task :search:bundleLibCompileToJarRelease
> Task :speech:bundleLibCompileToJarRelease
> Task :terminal:bundleLibCompileToJarRelease
> Task :ui:bundleLibCompileToJarRelease
> Task :web:bundleLibCompileToJarRelease
> Task :app:javaPreCompileGithubRelease FROM-CACHE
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
> Task :app:extractGithubReleaseNativeSymbolTables FROM-CACHE
> Task :app:mergeGithubReleaseArtProfile
> Task :ai:mapReleaseSourceSetPaths
> Task :ai:compileReleaseLibraryResources FROM-CACHE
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
> Task :app:checkGithubReleaseAarMetadata
> Task :app:compileGithubReleaseNavigationResources FROM-CACHE
> Task :app:mergeGithubReleaseNativeDebugMetadata
> Task :app:createGithubReleaseCompatibleScreenManifests
> Task :ai:extractDeepLinksRelease FROM-CACHE
> Task :ai:processReleaseManifest FROM-CACHE
> Task :app:extractDeepLinksGithubRelease FROM-CACHE
> Task :common:extractDeepLinksRelease FROM-CACHE
> Task :common:processReleaseManifest FROM-CACHE
> Task :document:extractDeepLinksRelease FROM-CACHE
> Task :document:processReleaseManifest FROM-CACHE
> Task :material3:extractDeepLinksRelease FROM-CACHE
> Task :material3:processReleaseManifest FROM-CACHE
> Task :mediagen:extractDeepLinksRelease FROM-CACHE
> Task :mediagen:processReleaseManifest FROM-CACHE
> Task :oauth:extractDeepLinksRelease FROM-CACHE
> Task :oauth:processReleaseManifest FROM-CACHE
> Task :search:extractDeepLinksRelease FROM-CACHE
> Task :search:processReleaseManifest FROM-CACHE
> Task :searchmob:extractDeepLinksRelease FROM-CACHE
> Task :searchmob:processReleaseManifest FROM-CACHE
> Task :speech:extractDeepLinksRelease FROM-CACHE
> Task :speech:processReleaseManifest FROM-CACHE
> Task :terminal:extractDeepLinksRelease FROM-CACHE
> Task :terminal:processReleaseManifest FROM-CACHE
> Task :ui:extractDeepLinksRelease FROM-CACHE
> Task :ui:processReleaseManifest FROM-CACHE
> Task :web:extractDeepLinksRelease FROM-CACHE
> Task :web:processReleaseManifest FROM-CACHE
> Task :workspace:extractDeepLinksRelease FROM-CACHE
> Task :workspace:processReleaseManifest FROM-CACHE
> Task :app:processGithubReleaseMainManifest
> Task :app:processGithubReleaseManifest
> Task :app:processGithubReleaseManifestForPackage
> Task :common:mapReleaseSourceSetPaths
> Task :common:compileReleaseLibraryResources FROM-CACHE
> Task :document:mapReleaseSourceSetPaths
> Task :document:compileReleaseLibraryResources FROM-CACHE
> Task :material3:mapReleaseSourceSetPaths
> Task :material3:compileReleaseLibraryResources FROM-CACHE
> Task :mediagen:mapReleaseSourceSetPaths
> Task :mediagen:compileReleaseLibraryResources FROM-CACHE
> Task :oauth:mapReleaseSourceSetPaths
> Task :oauth:compileReleaseLibraryResources FROM-CACHE
> Task :search:mapReleaseSourceSetPaths
> Task :search:compileReleaseLibraryResources FROM-CACHE
> Task :searchmob:mapReleaseSourceSetPaths
> Task :searchmob:compileReleaseLibraryResources FROM-CACHE
> Task :speech:mapReleaseSourceSetPaths
> Task :speech:compileReleaseLibraryResources FROM-CACHE
> Task :terminal:mapReleaseSourceSetPaths
> Task :terminal:compileReleaseLibraryResources FROM-CACHE
> Task :ui:mapReleaseSourceSetPaths
> Task :ui:compileReleaseLibraryResources FROM-CACHE
> Task :web:mapReleaseSourceSetPaths
> Task :web:compileReleaseLibraryResources FROM-CACHE
> Task :workspace:mapReleaseSourceSetPaths
> Task :workspace:compileReleaseLibraryResources FROM-CACHE
> Task :common:bundleLibRuntimeToJarRelease
> Task :document:bundleLibRuntimeToJarRelease
> Task :mediagen:bundleLibRuntimeToJarRelease
> Task :oauth:bundleLibRuntimeToJarRelease
> Task :search:bundleLibRuntimeToJarRelease
> Task :searchmob:bundleLibRuntimeToJarRelease
> Task :speech:bundleLibRuntimeToJarRelease
> Task :terminal:bundleLibRuntimeToJarRelease
> Task :ui:bundleLibRuntimeToJarRelease
> Task :web:bundleLibRuntimeToJarRelease
> Task :app:extractProguardFiles
> Task :ai:processReleaseJavaRes
> Task :common:processReleaseJavaRes
> Task :document:processReleaseJavaRes
> Task :mediagen:processReleaseJavaRes
> Task :oauth:processReleaseJavaRes
> Task :search:processReleaseJavaRes
> Task :searchmob:processReleaseJavaRes
> Task :speech:processReleaseJavaRes
> Task :terminal:processReleaseJavaRes NO-SOURCE
> Task :ui:processReleaseJavaRes
> Task :web:processReleaseJavaRes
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
> Task :app:mergeGithubReleaseAssets
> Task :app:compressGithubReleaseAssets FROM-CACHE
> Task :ai:extractProguardFiles
> Task :common:createFullJarRelease
> Task :common:extractProguardFiles
> Task :app:mergeGithubReleaseResources
> Task :common:generateReleaseLintModel
> Task :common:prepareLintJarForPublish
> Task :ai:generateReleaseLintVitalModel
> Task :common:checkReleaseAarMetadata
> Task :common:extractDeepLinksForAarRelease FROM-CACHE
> Task :common:extractReleaseAnnotations FROM-CACHE
> Task :common:mergeReleaseConsumerProguardFiles
> Task :common:mergeReleaseJavaResource
> Task :common:syncReleaseLibJars FROM-CACHE
> Task :common:bundleReleaseLocalLintAar
> Task :common:writeReleaseLintModelMetadata
> Task :ai:lintVitalAnalyzeRelease FROM-CACHE
> Task :ai:prepareLintJarForPublish
> Task :ai:createFullJarRelease
> Task :ai:generateReleaseLintModel
> Task :document:createFullJarRelease
> Task :document:extractProguardFiles
> Task :document:generateReleaseLintModel
> Task :document:prepareLintJarForPublish
> Task :material3:extractProguardFiles
> Task :material3:prepareLintJarForPublish
> Task :mediagen:createFullJarRelease
> Task :mediagen:extractProguardFiles
> Task :mediagen:generateReleaseLintModel
> Task :mediagen:prepareLintJarForPublish
> Task :oauth:createFullJarRelease
> Task :oauth:extractProguardFiles
> Task :oauth:generateReleaseLintModel
> Task :oauth:prepareLintJarForPublish
> Task :search:createFullJarRelease
> Task :search:extractProguardFiles
> Task :searchmob:createFullJarRelease
> Task :searchmob:extractProguardFiles
> Task :searchmob:generateReleaseLintModel
> Task :searchmob:prepareLintJarForPublish
> Task :search:generateReleaseLintModel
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
> Task :workspace:extractProguardFiles
> Task :workspace:prepareLintJarForPublish
> Task :search:checkReleaseAarMetadata
> Task :search:extractDeepLinksForAarRelease FROM-CACHE
> Task :search:extractReleaseAnnotations FROM-CACHE
> Task :search:mergeReleaseConsumerProguardFiles
> Task :search:mergeReleaseJavaResource
> Task :search:syncReleaseLibJars FROM-CACHE
> Task :search:bundleReleaseLocalLintAar
> Task :ai:checkReleaseAarMetadata
> Task :ai:extractDeepLinksForAarRelease FROM-CACHE
> Task :ai:extractReleaseAnnotations FROM-CACHE
> Task :ai:mergeReleaseConsumerProguardFiles
> Task :ai:mergeReleaseJavaResource
> Task :ai:syncReleaseLibJars FROM-CACHE
> Task :ai:bundleReleaseLocalLintAar
> Task :web:checkReleaseAarMetadata
> Task :web:extractDeepLinksForAarRelease FROM-CACHE
> Task :web:extractReleaseAnnotations FROM-CACHE
> Task :web:mergeReleaseConsumerProguardFiles
> Task :web:mergeReleaseJavaResource
> Task :web:syncReleaseLibJars FROM-CACHE
> Task :web:bundleReleaseLocalLintAar
> Task :document:checkReleaseAarMetadata
> Task :document:extractDeepLinksForAarRelease FROM-CACHE
> Task :document:extractReleaseAnnotations FROM-CACHE
> Task :document:mergeReleaseConsumerProguardFiles
> Task :document:mergeReleaseJavaResource
> Task :document:syncReleaseLibJars FROM-CACHE
> Task :document:bundleReleaseLocalLintAar
> Task :speech:checkReleaseAarMetadata
> Task :speech:extractDeepLinksForAarRelease FROM-CACHE
> Task :speech:extractReleaseAnnotations FROM-CACHE
> Task :speech:mergeReleaseConsumerProguardFiles
> Task :speech:mergeReleaseJavaResource
> Task :speech:syncReleaseLibJars FROM-CACHE
> Task :speech:bundleReleaseLocalLintAar
> Task :mediagen:checkReleaseAarMetadata
> Task :mediagen:extractDeepLinksForAarRelease FROM-CACHE
> Task :mediagen:extractReleaseAnnotations FROM-CACHE
> Task :mediagen:mergeReleaseConsumerProguardFiles
> Task :mediagen:mergeReleaseJavaResource
> Task :mediagen:syncReleaseLibJars FROM-CACHE
> Task :mediagen:bundleReleaseLocalLintAar
> Task :material3:checkReleaseAarMetadata
> Task :material3:extractDeepLinksForAarRelease FROM-CACHE
> Task :material3:extractReleaseAnnotations
> Task :ui:checkReleaseAarMetadata
> Task :ui:extractDeepLinksForAarRelease FROM-CACHE
> Task :ui:extractReleaseAnnotations FROM-CACHE
> Task :ui:mergeReleaseConsumerProguardFiles
> Task :ui:mergeReleaseJavaResource
> Task :ui:syncReleaseLibJars FROM-CACHE
> Task :ui:bundleReleaseLocalLintAar
> Task :workspace:checkReleaseAarMetadata
> Task :workspace:extractDeepLinksForAarRelease FROM-CACHE
> Task :workspace:extractReleaseAnnotations
> Task :terminal:checkReleaseAarMetadata
> Task :terminal:extractDeepLinksForAarRelease FROM-CACHE
> Task :terminal:extractReleaseAnnotations FROM-CACHE
> Task :terminal:mergeReleaseConsumerProguardFiles
> Task :app:processGithubReleaseResources
> Task :oauth:checkReleaseAarMetadata
> Task :oauth:extractDeepLinksForAarRelease FROM-CACHE
> Task :terminal:mergeReleaseJavaResource
> Task :oauth:extractReleaseAnnotations FROM-CACHE
> Task :oauth:mergeReleaseConsumerProguardFiles
> Task :terminal:syncReleaseLibJars FROM-CACHE
> Task :terminal:bundleReleaseLocalLintAar
> Task :oauth:mergeReleaseJavaResource
> Task :searchmob:checkReleaseAarMetadata
> Task :searchmob:extractDeepLinksForAarRelease FROM-CACHE
> Task :oauth:syncReleaseLibJars FROM-CACHE
> Task :searchmob:extractReleaseAnnotations FROM-CACHE
> Task :searchmob:mergeReleaseConsumerProguardFiles
> Task :oauth:bundleReleaseLocalLintAar
> Task :searchmob:mergeReleaseJavaResource
> Task :ai:writeReleaseLintModelMetadata
> Task :searchmob:syncReleaseLibJars FROM-CACHE
> Task :common:lintVitalAnalyzeRelease FROM-CACHE
> Task :searchmob:bundleReleaseLocalLintAar
> Task :document:lintVitalAnalyzeRelease FROM-CACHE
> Task :material3:writeReleaseLintModelMetadata
> Task :document:writeReleaseLintModelMetadata
> Task :mediagen:writeReleaseLintModelMetadata
> Task :mediagen:lintVitalAnalyzeRelease FROM-CACHE
> Task :oauth:writeReleaseLintModelMetadata
> Task :oauth:lintVitalAnalyzeRelease FROM-CACHE
> Task :search:writeReleaseLintModelMetadata
> Task :searchmob:writeReleaseLintModelMetadata
> Task :material3:compileReleaseKotlin
> Task :searchmob:lintVitalAnalyzeRelease FROM-CACHE
> Task :search:lintVitalAnalyzeRelease FROM-CACHE
> Task :speech:writeReleaseLintModelMetadata
> Task :speech:lintVitalAnalyzeRelease FROM-CACHE
> Task :terminal:writeReleaseLintModelMetadata
> Task :terminal:lintVitalAnalyzeRelease FROM-CACHE
> Task :ui:writeReleaseLintModelMetadata
> Task :ui:lintVitalAnalyzeRelease FROM-CACHE
> Task :web:writeReleaseLintModelMetadata
> Task :web:lintVitalAnalyzeRelease FROM-CACHE
> Task :workspace:writeReleaseLintModelMetadata
> Task :common:generateReleaseLintVitalModel
> Task :document:generateReleaseLintVitalModel
> Task :mediagen:generateReleaseLintVitalModel
> Task :oauth:generateReleaseLintVitalModel
> Task :searchmob:generateReleaseLintVitalModel
> Task :search:generateReleaseLintVitalModel
> Task :terminal:generateReleaseLintVitalModel
> Task :speech:generateReleaseLintVitalModel
> Task :web:generateReleaseLintVitalModel
> Task :ui:generateReleaseLintVitalModel
> Task :app:validateSigningGithubRelease
> Task :app:writeGithubReleaseAppMetadata
> Task :app:writeGithubReleaseSigningConfigVersions
> Task :app:collectGithubReleaseDependencies
> Task :workspace:compileReleaseKotlin
> Task :app:sdkGithubReleaseDependencyData
> Task :material3:compileReleaseJavaWithJavac NO-SOURCE
> Task :material3:mergeReleaseGeneratedProguardFiles
> Task :material3:exportReleaseConsumerProguardFiles
> Task :material3:processReleaseJavaRes
> Task :workspace:compileReleaseJavaWithJavac NO-SOURCE
> Task :material3:bundleLibCompileToJarRelease
> Task :material3:bundleLibRuntimeToJarRelease
> Task :workspace:mergeReleaseGeneratedProguardFiles
> Task :workspace:exportReleaseConsumerProguardFiles
> Task :workspace:bundleLibCompileToJarRelease
> Task :workspace:bundleLibRuntimeToJarRelease
> Task :workspace:processReleaseJavaRes
> Task :material3:generateReleaseLintModel
> Task :material3:createFullJarRelease
> Task :workspace:createFullJarRelease
> Task :material3:mergeReleaseConsumerProguardFiles
> Task :workspace:mergeReleaseConsumerProguardFiles
> Task :material3:mergeReleaseJavaResource
> Task :workspace:mergeReleaseJavaResource
> Task :workspace:generateReleaseLintModel
> Task :material3:syncReleaseLibJars
> Task :material3:bundleReleaseLocalLintAar
> Task :workspace:syncReleaseLibJars
> Task :workspace:bundleReleaseLocalLintAar
> Task :material3:generateReleaseLintVitalModel
> Task :workspace:generateReleaseLintVitalModel
> Task :workspace:lintVitalAnalyzeRelease
> Task :material3:lintVitalAnalyzeRelease
> Task :app:kspGithubReleaseKotlin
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
> Task :app:uploadCrashlyticsMappingFileGithubRelease
> Task :app:packageGithubRelease
> Task :app:assembleGithubRelease
> Task :app:createGithubReleaseApkListingFileRedirect

BUILD SUCCESSFUL in 10m 13s
552 actionable tasks: 352 executed, 200 from cache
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
> Task :workspace:preBuild UP-TO-DATE
> Task :common:preDebugBuild UP-TO-DATE
> Task :workspace:preDebugBuild UP-TO-DATE
> Task :app:preGithubDebugBuild UP-TO-DATE
> Task :ai:preBuild UP-TO-DATE
> Task :workspace:preDebugUnitTestBuild UP-TO-DATE
> Task :workspace:processDebugNavigationResources FROM-CACHE
> Task :ai:preDebugBuild UP-TO-DATE
> Task :workspace:javaPreCompileDebugUnitTest FROM-CACHE
> Task :workspace:javaPreCompileDebug FROM-CACHE
> Task :workspace:generateDebugResources FROM-CACHE
> Task :ai:processDebugNavigationResources FROM-CACHE
> Task :ai:generateDebugResources FROM-CACHE
> Task :ai:generateDebugBuildConfig
> Task :workspace:packageDebugResources FROM-CACHE
> Task :common:generateDebugResources FROM-CACHE
> Task :common:processDebugNavigationResources FROM-CACHE
> Task :workspace:parseDebugLocalResources FROM-CACHE
> Task :common:javaPreCompileDebug FROM-CACHE
> Task :ai:packageDebugResources
> Task :ai:parseDebugLocalResources FROM-CACHE
> Task :ai:javaPreCompileDebug FROM-CACHE
> Task :ai:preDebugUnitTestBuild UP-TO-DATE
> Task :workspace:generateDebugRFile FROM-CACHE
> Task :common:packageDebugResources
> Task :ai:javaPreCompileDebugUnitTest FROM-CACHE
> Task :ai:generateDebugRFile FROM-CACHE
> Task :common:parseDebugLocalResources FROM-CACHE
> Task :app:generateGithubDebugBuildConfig
> Task :common:generateDebugRFile FROM-CACHE
> Task :ai:extractDebugSupportedLocales FROM-CACHE
> Task :workspace:generateDebugUnitTestStubRFile FROM-CACHE
> Task :app:injectCrashlyticsMappingFileIdGithubDebug
> Task :app:injectCrashlyticsVersionControlInfoGithubDebug
> Task :app:processGithubDebugGoogleServices
> Task :app:extractGithubDebugSupportedLocales
> Task :app:mapGithubDebugSourceSetPaths
> Task :common:extractDebugSupportedLocales FROM-CACHE
> Task :document:preBuild UP-TO-DATE
> Task :document:preDebugBuild UP-TO-DATE
> Task :document:extractDebugSupportedLocales FROM-CACHE
> Task :material3:preBuild UP-TO-DATE
> Task :material3:preDebugBuild UP-TO-DATE
> Task :material3:extractDebugSupportedLocales FROM-CACHE
> Task :mediagen:preBuild UP-TO-DATE
> Task :mediagen:preDebugBuild UP-TO-DATE
> Task :mediagen:extractDebugSupportedLocales FROM-CACHE
> Task :oauth:preBuild UP-TO-DATE
> Task :oauth:preDebugBuild UP-TO-DATE
> Task :oauth:extractDebugSupportedLocales FROM-CACHE
> Task :search:preBuild UP-TO-DATE
> Task :search:preDebugBuild UP-TO-DATE
> Task :search:extractDebugSupportedLocales FROM-CACHE
> Task :searchmob:preBuild UP-TO-DATE
> Task :searchmob:preDebugBuild UP-TO-DATE
> Task :searchmob:extractDebugSupportedLocales FROM-CACHE
> Task :speech:preBuild UP-TO-DATE
> Task :speech:preDebugBuild UP-TO-DATE
> Task :speech:extractDebugSupportedLocales FROM-CACHE
> Task :terminal:preBuild UP-TO-DATE
> Task :terminal:preDebugBuild UP-TO-DATE
> Task :terminal:extractDebugSupportedLocales FROM-CACHE
> Task :ui:preBuild UP-TO-DATE
> Task :ui:preDebugBuild UP-TO-DATE
> Task :ui:extractDebugSupportedLocales FROM-CACHE
> Task :web:buildWebUi UP-TO-DATE
> Task :web:preBuild UP-TO-DATE
> Task :web:preDebugBuild UP-TO-DATE
> Task :web:extractDebugSupportedLocales FROM-CACHE
> Task :workspace:extractDebugSupportedLocales FROM-CACHE
> Task :app:generateGithubDebugLocaleConfig FROM-CACHE
> Task :app:generateGithubDebugResources FROM-CACHE
> Task :ai:generateDebugUnitTestStubRFile
> Task :document:processDebugNavigationResources FROM-CACHE
> Task :material3:processDebugNavigationResources FROM-CACHE
> Task :mediagen:processDebugNavigationResources FROM-CACHE
> Task :oauth:processDebugNavigationResources FROM-CACHE
> Task :search:processDebugNavigationResources FROM-CACHE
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
> Task :workspace:compileDebugJavaWithJavac NO-SOURCE
> Task :workspace:bundleLibRuntimeToJarDebug
> Task :workspace:bundleLibCompileToJarDebug
> Task :document:compileDebugKotlin
> Task :workspace:processDebugJavaRes
> Task :common:bundleLibRuntimeToJarDebug
> Task :common:processDebugJavaRes
> Task :document:compileDebugJavaWithJavac NO-SOURCE
> Task :document:bundleLibCompileToJarDebug
> Task :material3:javaPreCompileDebug FROM-CACHE
> Task :mediagen:generateDebugResources FROM-CACHE
> Task :mediagen:packageDebugResources
> Task :mediagen:parseDebugLocalResources FROM-CACHE
> Task :mediagen:generateDebugRFile FROM-CACHE
> Task :material3:compileDebugKotlin
> Task :material3:compileDebugJavaWithJavac NO-SOURCE
> Task :material3:bundleLibCompileToJarDebug
> Task :mediagen:javaPreCompileDebug FROM-CACHE
> Task :oauth:generateDebugResources FROM-CACHE
> Task :workspace:compileDebugUnitTestKotlin
> Task :workspace:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :workspace:processDebugUnitTestJavaRes
> Task :oauth:packageDebugResources
> Task :oauth:parseDebugLocalResources FROM-CACHE
> Task :oauth:generateDebugRFile FROM-CACHE
> Task :oauth:compileDebugKotlin
> Task :oauth:javaPreCompileDebug FROM-CACHE
> Task :oauth:compileDebugJavaWithJavac NO-SOURCE
> Task :oauth:bundleLibCompileToJarDebug
> Task :search:generateDebugResources FROM-CACHE
> Task :mediagen:compileDebugKotlin
> Task :mediagen:compileDebugJavaWithJavac NO-SOURCE
> Task :mediagen:bundleLibCompileToJarDebug
> Task :searchmob:generateDebugResources FROM-CACHE
> Task :search:packageDebugResources
> Task :search:parseDebugLocalResources FROM-CACHE
> Task :search:generateDebugRFile FROM-CACHE
> Task :searchmob:javaPreCompileDebug FROM-CACHE
> Task :searchmob:packageDebugResources
> Task :search:javaPreCompileDebug FROM-CACHE
> Task :searchmob:parseDebugLocalResources FROM-CACHE
> Task :speech:generateDebugResources FROM-CACHE
> Task :searchmob:generateDebugRFile FROM-CACHE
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
> Task :ai:compileDebugJavaWithJavac
> Task :ai:bundleLibRuntimeToJarDebug
> Task :ai:bundleLibCompileToJarDebug
> Task :app:mergeGithubDebugResources
> Task :ai:processDebugJavaRes
> Task :workspace:testDebugUnitTest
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
> Task :terminal:compileDebugLibraryResources FROM-CACHE
> Task :ui:mapDebugSourceSetPaths
> Task :ui:compileDebugLibraryResources
> Task :web:mapDebugSourceSetPaths
> Task :web:compileDebugLibraryResources FROM-CACHE
> Task :workspace:mapDebugSourceSetPaths
> Task :workspace:compileDebugLibraryResources FROM-CACHE
> Task :ai:compileDebugUnitTestKotlin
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
> Task :search:compileDebugKotlin
> Task :search:compileDebugJavaWithJavac NO-SOURCE
> Task :mediagen:processDebugJavaRes
> Task :oauth:bundleLibRuntimeToJarDebug
> Task :oauth:processDebugJavaRes
> Task :search:bundleLibCompileToJarDebug
> Task :search:bundleLibRuntimeToJarDebug
> Task :search:processDebugJavaRes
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
> Task :ai:testDebugUnitTest
> Task :app:kspGithubDebugKotlin
> Task :app:compileGithubDebugKotlin
> Task :app:processGithubDebugJavaRes
> Task :app:compileGithubDebugJavaWithJavac
> Task :app:bundleGithubDebugClassesToCompileJar
> Task :app:bundleGithubDebugClassesToRuntimeJar
> Task :app:kspGithubDebugUnitTestKotlin SKIPPED
> Task :app:compileGithubDebugUnitTestKotlin
> Task :app:compileGithubDebugUnitTestJavaWithJavac NO-SOURCE
> Task :app:processGithubDebugUnitTestJavaRes
> Task :app:testGithubDebugUnitTest

BUILD SUCCESSFUL in 2m 39s
256 actionable tasks: 127 executed, 124 from cache, 5 up-to-date
Configuration cache entry stored.
```

## warnings

```
Every 'w:' line of the build logs (assemble, tests), one per line; a line present in both logs (the same source compiled twice) is printed once.

(none)
```

## schemas

```
no new Room schemas; main already has every exported version
```

## publish

```
https://github.com/thekidwhodoshit/ai-stack/releases/tag/aistack/658
```

## dispatch

```
dispatch tag aistack-build-658 deleted
```

