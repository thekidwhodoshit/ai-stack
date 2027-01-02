# aistack

- run: 53228925955, attempt 1
- at: 2027-01-02T01:37:44Z
- commit: 353f3d4851a619ba51da3582124c2d34dde86b9d
- result: success

## resolve

```
upstream base:   3.5.1
upstream newest: 3.5.1
version code: 754
version name: 3.5.1-754
release tag:  aistack/754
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
> Task :ai:compileReleaseKotlin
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
> Task :app:generateGithubReleaseResources
> Task :workspace:compileReleaseKotlin
> Task :app:packageGithubReleaseResources
> Task :app:processGithubReleaseNavigationResources
> Task :app:mergeGithubReleaseNativeDebugMetadata
> Task :document:bundleLibCompileToJarRelease
> Task :material3:bundleLibCompileToJarRelease
> Task :mediagen:bundleLibCompileToJarRelease
> Task :oauth:bundleLibCompileToJarRelease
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
> Task :app:parseGithubReleaseLocalResources
> Task :app:generateGithubReleaseRFile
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
> Task :app:mergeGithubReleaseArtProfile
> Task :workspace:writeReleaseAarMetadata
> Task :web:writeReleaseAarMetadata
> Task :app:compileGithubReleaseNavigationResources FROM-CACHE
> Task :app:checkGithubReleaseAarMetadata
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
> Task :workspace:compileReleaseJavaWithJavac NO-SOURCE
> Task :workspace:mergeReleaseGeneratedProguardFiles
> Task :workspace:exportReleaseConsumerProguardFiles
> Task :workspace:bundleLibCompileToJarRelease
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
> Task :app:processGithubReleaseMainManifest
> Task :ui:compileReleaseLibraryResources FROM-CACHE
> Task :web:mapReleaseSourceSetPaths
> Task :web:compileReleaseLibraryResources FROM-CACHE
> Task :workspace:mapReleaseSourceSetPaths
> Task :workspace:compileReleaseLibraryResources FROM-CACHE
> Task :common:bundleLibRuntimeToJarRelease
> Task :document:bundleLibRuntimeToJarRelease
> Task :material3:bundleLibRuntimeToJarRelease
> Task :mediagen:bundleLibRuntimeToJarRelease
> Task :oauth:bundleLibRuntimeToJarRelease
> Task :app:processGithubReleaseManifest
> Task :searchmob:bundleLibRuntimeToJarRelease
> Task :app:processGithubReleaseManifestForPackage
> Task :terminal:bundleLibRuntimeToJarRelease
> Task :speech:bundleLibRuntimeToJarRelease
> Task :ui:bundleLibRuntimeToJarRelease
> Task :web:bundleLibRuntimeToJarRelease
> Task :app:extractProguardFiles
> Task :workspace:bundleLibRuntimeToJarRelease
> Task :common:processReleaseJavaRes
> Task :document:processReleaseJavaRes
> Task :material3:processReleaseJavaRes
> Task :mediagen:processReleaseJavaRes
> Task :oauth:processReleaseJavaRes
> Task :searchmob:processReleaseJavaRes
> Task :speech:processReleaseJavaRes
> Task :terminal:processReleaseJavaRes NO-SOURCE
> Task :ui:processReleaseJavaRes
> Task :workspace:processReleaseJavaRes
> Task :web:processReleaseJavaRes
> Task :ai:generateReleaseAssets UP-TO-DATE
> Task :ai:mergeReleaseAssets
> Task :app:generateGithubReleaseAssets UP-TO-DATE
> Task :common:generateReleaseAssets UP-TO-DATE
> Task :common:mergeReleaseAssets
> Task :document:generateReleaseAssets UP-TO-DATE
> Task :app:mergeGithubReleaseStartupProfile
> Task :material3:generateReleaseAssets UP-TO-DATE
> Task :document:mergeReleaseAssets
> Task :mediagen:generateReleaseAssets UP-TO-DATE
> Task :mediagen:mergeReleaseAssets
> Task :oauth:generateReleaseAssets UP-TO-DATE
> Task :material3:mergeReleaseAssets
> Task :search:generateReleaseAssets UP-TO-DATE
> Task :oauth:mergeReleaseAssets
> Task :searchmob:generateReleaseAssets UP-TO-DATE
> Task :search:mergeReleaseAssets
> Task :speech:generateReleaseAssets UP-TO-DATE
> Task :speech:mergeReleaseAssets
> Task :terminal:generateReleaseAssets UP-TO-DATE
> Task :terminal:mergeReleaseAssets
> Task :ui:generateReleaseAssets UP-TO-DATE
> Task :ui:mergeReleaseAssets
> Task :web:generateReleaseAssets UP-TO-DATE
> Task :searchmob:mergeReleaseAssets
> Task :workspace:generateReleaseAssets UP-TO-DATE
> Task :web:mergeReleaseAssets
> Task :workspace:mergeReleaseAssets
> Task :ai:extractProguardFiles
> Task :common:createFullJarRelease
> Task :common:extractProguardFiles
> Task :app:mergeGithubReleaseAssets
> Task :app:compressGithubReleaseAssets FROM-CACHE
> Task :common:prepareLintJarForPublish
> Task :common:checkReleaseAarMetadata
> Task :common:extractDeepLinksForAarRelease FROM-CACHE
> Task :common:generateReleaseLintModel
> Task :common:mergeReleaseConsumerProguardFiles
> Task :common:extractReleaseAnnotations FROM-CACHE
> Task :common:writeReleaseLintModelMetadata
> Task :ai:prepareLintJarForPublish
> Task :document:createFullJarRelease
> Task :document:extractProguardFiles
> Task :document:generateReleaseLintModel
> Task :document:prepareLintJarForPublish
> Task :material3:createFullJarRelease
> Task :material3:extractProguardFiles
> Task :common:mergeReleaseJavaResource
> Task :common:syncReleaseLibJars FROM-CACHE
> Task :common:bundleReleaseLocalLintAar
> Task :material3:prepareLintJarForPublish
> Task :mediagen:createFullJarRelease
> Task :mediagen:extractProguardFiles
> Task :material3:generateReleaseLintModel
> Task :mediagen:prepareLintJarForPublish
> Task :oauth:createFullJarRelease
> Task :oauth:extractProguardFiles
> Task :mediagen:generateReleaseLintModel
> Task :oauth:prepareLintJarForPublish
> Task :search:extractProguardFiles
> Task :searchmob:createFullJarRelease
> Task :searchmob:extractProguardFiles
> Task :searchmob:generateReleaseLintModel
> Task :oauth:generateReleaseLintModel
> Task :searchmob:prepareLintJarForPublish
> Task :search:prepareLintJarForPublish
> Task :speech:extractProguardFiles
> Task :speech:createFullJarRelease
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
> Task :workspace:generateReleaseLintModel
> Task :workspace:prepareLintJarForPublish
> Task :ui:generateReleaseLintModel
> Task :search:extractDeepLinksForAarRelease FROM-CACHE
> Task :search:checkReleaseAarMetadata
> Task :ai:extractDeepLinksForAarRelease FROM-CACHE
> Task :ai:checkReleaseAarMetadata
> Task :web:checkReleaseAarMetadata
> Task :web:extractDeepLinksForAarRelease FROM-CACHE
> Task :web:extractReleaseAnnotations FROM-CACHE
> Task :web:mergeReleaseConsumerProguardFiles
> Task :ai:extractReleaseAnnotations
> Task :document:checkReleaseAarMetadata
> Task :document:extractDeepLinksForAarRelease FROM-CACHE
> Task :document:extractReleaseAnnotations FROM-CACHE
> Task :document:mergeReleaseConsumerProguardFiles
> Task :web:mergeReleaseJavaResource
> Task :web:syncReleaseLibJars FROM-CACHE
> Task :web:bundleReleaseLocalLintAar
> Task :speech:checkReleaseAarMetadata
> Task :document:mergeReleaseJavaResource
> Task :speech:extractDeepLinksForAarRelease FROM-CACHE
> Task :document:syncReleaseLibJars FROM-CACHE
> Task :speech:extractReleaseAnnotations FROM-CACHE
> Task :document:bundleReleaseLocalLintAar
> Task :speech:mergeReleaseConsumerProguardFiles
> Task :mediagen:checkReleaseAarMetadata
> Task :speech:mergeReleaseJavaResource
> Task :mediagen:extractDeepLinksForAarRelease FROM-CACHE
> Task :mediagen:extractReleaseAnnotations FROM-CACHE
> Task :mediagen:mergeReleaseConsumerProguardFiles
> Task :speech:syncReleaseLibJars FROM-CACHE
> Task :speech:bundleReleaseLocalLintAar
> Task :mediagen:mergeReleaseJavaResource
> Task :material3:checkReleaseAarMetadata
> Task :material3:extractDeepLinksForAarRelease FROM-CACHE
> Task :material3:extractReleaseAnnotations FROM-CACHE
> Task :mediagen:syncReleaseLibJars FROM-CACHE
> Task :material3:mergeReleaseConsumerProguardFiles
> Task :mediagen:bundleReleaseLocalLintAar
> Task :material3:mergeReleaseJavaResource
> Task :material3:syncReleaseLibJars FROM-CACHE
> Task :material3:bundleReleaseLocalLintAar
> Task :ui:checkReleaseAarMetadata
> Task :ui:extractDeepLinksForAarRelease FROM-CACHE
> Task :ui:mergeReleaseConsumerProguardFiles
> Task :ui:extractReleaseAnnotations FROM-CACHE
> Task :workspace:checkReleaseAarMetadata
> Task :workspace:extractDeepLinksForAarRelease FROM-CACHE
> Task :workspace:extractReleaseAnnotations
> Task :workspace:mergeReleaseConsumerProguardFiles
> Task :workspace:mergeReleaseJavaResource
> Task :ui:mergeReleaseJavaResource
> Task :ui:syncReleaseLibJars FROM-CACHE
> Task :ui:bundleReleaseLocalLintAar
> Task :terminal:checkReleaseAarMetadata
> Task :terminal:extractDeepLinksForAarRelease FROM-CACHE
> Task :terminal:extractReleaseAnnotations FROM-CACHE
> Task :terminal:mergeReleaseConsumerProguardFiles
> Task :workspace:syncReleaseLibJars
> Task :terminal:mergeReleaseJavaResource
> Task :workspace:bundleReleaseLocalLintAar
> Task :terminal:syncReleaseLibJars FROM-CACHE
> Task :terminal:bundleReleaseLocalLintAar
> Task :oauth:checkReleaseAarMetadata
> Task :oauth:extractDeepLinksForAarRelease FROM-CACHE
> Task :oauth:mergeReleaseConsumerProguardFiles
> Task :oauth:extractReleaseAnnotations
> Task :oauth:mergeReleaseJavaResource
> Task :searchmob:checkReleaseAarMetadata
> Task :searchmob:extractDeepLinksForAarRelease FROM-CACHE
> Task :searchmob:extractReleaseAnnotations FROM-CACHE
> Task :searchmob:mergeReleaseConsumerProguardFiles
> Task :searchmob:mergeReleaseJavaResource
> Task :oauth:syncReleaseLibJars
> Task :oauth:bundleReleaseLocalLintAar
> Task :searchmob:syncReleaseLibJars FROM-CACHE
> Task :searchmob:bundleReleaseLocalLintAar
> Task :ai:writeReleaseLintModelMetadata
> Task :common:lintVitalAnalyzeRelease FROM-CACHE
> Task :document:writeReleaseLintModelMetadata
> Task :document:lintVitalAnalyzeRelease FROM-CACHE
> Task :material3:writeReleaseLintModelMetadata
> Task :material3:lintVitalAnalyzeRelease FROM-CACHE
> Task :mediagen:writeReleaseLintModelMetadata
> Task :mediagen:lintVitalAnalyzeRelease FROM-CACHE
> Task :oauth:writeReleaseLintModelMetadata
> Task :searchmob:writeReleaseLintModelMetadata
> Task :search:writeReleaseLintModelMetadata
> Task :searchmob:lintVitalAnalyzeRelease FROM-CACHE
> Task :speech:lintVitalAnalyzeRelease FROM-CACHE
> Task :speech:writeReleaseLintModelMetadata
> Task :terminal:lintVitalAnalyzeRelease FROM-CACHE
> Task :terminal:writeReleaseLintModelMetadata
> Task :ui:lintVitalAnalyzeRelease FROM-CACHE
> Task :ui:writeReleaseLintModelMetadata
> Task :web:lintVitalAnalyzeRelease FROM-CACHE
> Task :web:writeReleaseLintModelMetadata
> Task :app:mergeGithubReleaseResources
> Task :app:processGithubReleaseResources
> Task :workspace:writeReleaseLintModelMetadata
> Task :common:generateReleaseLintVitalModel
> Task :document:generateReleaseLintVitalModel
> Task :material3:generateReleaseLintVitalModel
> Task :mediagen:generateReleaseLintVitalModel
> Task :oauth:generateReleaseLintVitalModel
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
> Task :ai:processReleaseJavaRes
> Task :ai:mergeReleaseJavaResource
> Task :ai:compileReleaseJavaWithJavac
> Task :ai:mergeReleaseGeneratedProguardFiles
> Task :ai:exportReleaseConsumerProguardFiles
> Task :ai:bundleLibCompileToJarRelease
> Task :ai:bundleLibRuntimeToJarRelease
> Task :ai:generateReleaseLintVitalModel
> Task :oauth:lintVitalAnalyzeRelease
> Task :ai:createFullJarRelease
> Task :ai:generateReleaseLintModel
> Task :search:extractReleaseAnnotations
> Task :ai:mergeReleaseConsumerProguardFiles
> Task :ai:syncReleaseLibJars
> Task :ai:bundleReleaseLocalLintAar
> Task :workspace:lintVitalAnalyzeRelease
> Task :search:compileReleaseKotlin
> Task :search:compileReleaseJavaWithJavac NO-SOURCE
> Task :search:mergeReleaseGeneratedProguardFiles
> Task :search:exportReleaseConsumerProguardFiles
> Task :search:processReleaseJavaRes
> Task :search:bundleLibCompileToJarRelease
> Task :search:bundleLibRuntimeToJarRelease
> Task :search:generateReleaseLintModel
> Task :search:mergeReleaseConsumerProguardFiles
> Task :search:createFullJarRelease
> Task :search:mergeReleaseJavaResource
> Task :search:syncReleaseLibJars FROM-CACHE
> Task :search:bundleReleaseLocalLintAar
> Task :search:generateReleaseLintVitalModel
> Task :ai:lintVitalAnalyzeRelease
> Task :search:lintVitalAnalyzeRelease
> Task :app:kspGithubReleaseKotlin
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

BUILD SUCCESSFUL in 11m 23s
552 actionable tasks: 363 executed, 189 from cache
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
> Task :app:preGithubDebugBuild UP-TO-DATE
> Task :workspace:preBuild UP-TO-DATE
> Task :common:preBuild UP-TO-DATE
> Task :workspace:preDebugBuild UP-TO-DATE
> Task :workspace:preDebugUnitTestBuild UP-TO-DATE
> Task :workspace:javaPreCompileDebug FROM-CACHE
> Task :ai:preBuild UP-TO-DATE
> Task :workspace:generateDebugResources FROM-CACHE
> Task :ai:preDebugBuild UP-TO-DATE
> Task :workspace:processDebugNavigationResources FROM-CACHE
> Task :workspace:javaPreCompileDebugUnitTest FROM-CACHE
> Task :ai:processDebugNavigationResources FROM-CACHE
> Task :common:preDebugBuild UP-TO-DATE
> Task :ai:generateDebugBuildConfig FROM-CACHE
> Task :ai:generateDebugResources FROM-CACHE
> Task :common:generateDebugResources FROM-CACHE
> Task :common:processDebugNavigationResources FROM-CACHE
> Task :common:javaPreCompileDebug FROM-CACHE
> Task :workspace:packageDebugResources FROM-CACHE
> Task :common:packageDebugResources FROM-CACHE
> Task :ai:javaPreCompileDebug FROM-CACHE
> Task :ai:preDebugUnitTestBuild UP-TO-DATE
> Task :ai:packageDebugResources FROM-CACHE
> Task :workspace:parseDebugLocalResources FROM-CACHE
> Task :common:parseDebugLocalResources FROM-CACHE
> Task :ai:javaPreCompileDebugUnitTest FROM-CACHE
> Task :ai:parseDebugLocalResources FROM-CACHE
> Task :workspace:generateDebugRFile FROM-CACHE
> Task :app:generateGithubDebugBuildConfig
> Task :ai:generateDebugRFile FROM-CACHE
> Task :common:generateDebugRFile FROM-CACHE
> Task :ai:extractDebugSupportedLocales FROM-CACHE
> Task :workspace:generateDebugUnitTestStubRFile FROM-CACHE
> Task :app:injectCrashlyticsMappingFileIdGithubDebug
> Task :ai:generateDebugUnitTestStubRFile FROM-CACHE
> Task :common:compileDebugKotlin FROM-CACHE
> Task :app:injectCrashlyticsVersionControlInfoGithubDebug FROM-CACHE
> Task :common:compileDebugJavaWithJavac NO-SOURCE
> Task :app:processGithubDebugGoogleServices FROM-CACHE
> Task :common:processDebugJavaRes
> Task :common:bundleLibCompileToJarDebug
> Task :common:bundleLibRuntimeToJarDebug
> Task :app:extractGithubDebugSupportedLocales
> Task :app:mapGithubDebugSourceSetPaths
> Task :document:preBuild UP-TO-DATE
> Task :document:preDebugBuild UP-TO-DATE
> Task :common:extractDebugSupportedLocales FROM-CACHE
> Task :material3:preBuild UP-TO-DATE
> Task :material3:preDebugBuild UP-TO-DATE
> Task :document:extractDebugSupportedLocales FROM-CACHE
> Task :mediagen:preBuild UP-TO-DATE
> Task :mediagen:preDebugBuild UP-TO-DATE
> Task :mediagen:extractDebugSupportedLocales FROM-CACHE
> Task :oauth:preBuild UP-TO-DATE
> Task :oauth:preDebugBuild UP-TO-DATE
> Task :material3:extractDebugSupportedLocales FROM-CACHE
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
> Task :workspace:extractDebugSupportedLocales FROM-CACHE
> Task :app:generateGithubDebugResources FROM-CACHE
> Task :document:processDebugNavigationResources FROM-CACHE
> Task :material3:processDebugNavigationResources FROM-CACHE
> Task :app:generateGithubDebugLocaleConfig FROM-CACHE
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
> Task :document:packageDebugResources FROM-CACHE
> Task :document:parseDebugLocalResources FROM-CACHE
> Task :document:generateDebugRFile FROM-CACHE
> Task :document:compileDebugKotlin FROM-CACHE
> Task :document:javaPreCompileDebug FROM-CACHE
> Task :document:compileDebugJavaWithJavac NO-SOURCE
> Task :document:bundleLibCompileToJarDebug
> Task :material3:generateDebugResources FROM-CACHE
> Task :material3:packageDebugResources FROM-CACHE
> Task :material3:parseDebugLocalResources FROM-CACHE
> Task :material3:generateDebugRFile FROM-CACHE
> Task :material3:compileDebugKotlin FROM-CACHE
> Task :material3:javaPreCompileDebug FROM-CACHE
> Task :material3:compileDebugJavaWithJavac NO-SOURCE
> Task :material3:bundleLibCompileToJarDebug
> Task :mediagen:generateDebugResources FROM-CACHE
> Task :mediagen:packageDebugResources FROM-CACHE
> Task :mediagen:parseDebugLocalResources FROM-CACHE
> Task :mediagen:generateDebugRFile FROM-CACHE
> Task :mediagen:compileDebugKotlin FROM-CACHE
> Task :mediagen:javaPreCompileDebug FROM-CACHE
> Task :mediagen:compileDebugJavaWithJavac NO-SOURCE
> Task :mediagen:bundleLibCompileToJarDebug
> Task :oauth:generateDebugResources FROM-CACHE
> Task :oauth:packageDebugResources FROM-CACHE
> Task :oauth:parseDebugLocalResources FROM-CACHE
> Task :oauth:generateDebugRFile FROM-CACHE
> Task :app:packageGithubDebugResources
> Task :app:parseGithubDebugLocalResources
> Task :app:generateGithubDebugRFile FROM-CACHE
> Task :oauth:javaPreCompileDebug FROM-CACHE
> Task :search:generateDebugResources FROM-CACHE
> Task :search:packageDebugResources FROM-CACHE
> Task :search:parseDebugLocalResources FROM-CACHE
> Task :search:generateDebugRFile FROM-CACHE
> Task :searchmob:generateDebugResources FROM-CACHE
> Task :searchmob:packageDebugResources FROM-CACHE
> Task :searchmob:parseDebugLocalResources FROM-CACHE
> Task :searchmob:generateDebugRFile FROM-CACHE
> Task :searchmob:compileDebugKotlin FROM-CACHE
> Task :searchmob:javaPreCompileDebug FROM-CACHE
> Task :searchmob:compileDebugJavaWithJavac NO-SOURCE
> Task :searchmob:bundleLibCompileToJarDebug
> Task :search:javaPreCompileDebug FROM-CACHE
> Task :speech:generateDebugResources FROM-CACHE
> Task :speech:packageDebugResources FROM-CACHE
> Task :speech:parseDebugLocalResources FROM-CACHE
> Task :speech:generateDebugRFile FROM-CACHE
> Task :speech:compileDebugKotlin FROM-CACHE
> Task :speech:javaPreCompileDebug FROM-CACHE
> Task :speech:compileDebugJavaWithJavac NO-SOURCE
> Task :speech:bundleLibCompileToJarDebug
> Task :terminal:generateDebugResources FROM-CACHE
> Task :terminal:packageDebugResources FROM-CACHE
> Task :terminal:parseDebugLocalResources FROM-CACHE
> Task :terminal:generateDebugRFile FROM-CACHE
> Task :terminal:compileDebugKotlin NO-SOURCE
> Task :terminal:javaPreCompileDebug FROM-CACHE
> Task :terminal:compileDebugJavaWithJavac FROM-CACHE
> Task :terminal:bundleLibCompileToJarDebug
> Task :ui:generateDebugResources FROM-CACHE
> Task :ui:packageDebugResources FROM-CACHE
> Task :ui:parseDebugLocalResources FROM-CACHE
> Task :ui:generateDebugRFile FROM-CACHE
> Task :ui:compileDebugKotlin FROM-CACHE
> Task :ui:javaPreCompileDebug FROM-CACHE
> Task :ui:compileDebugJavaWithJavac NO-SOURCE
> Task :ui:bundleLibCompileToJarDebug
> Task :web:generateDebugResources FROM-CACHE
> Task :web:packageDebugResources FROM-CACHE
> Task :web:parseDebugLocalResources FROM-CACHE
> Task :web:generateDebugRFile FROM-CACHE
> Task :web:compileDebugKotlin FROM-CACHE
> Task :web:javaPreCompileDebug FROM-CACHE
> Task :web:compileDebugJavaWithJavac NO-SOURCE
> Task :web:bundleLibCompileToJarDebug
> Task :app:javaPreCompileGithubDebug FROM-CACHE
> Task :ai:mapDebugSourceSetPaths
> Task :ai:compileDebugLibraryResources FROM-CACHE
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
> Task :oauth:compileDebugKotlin
> Task :oauth:compileDebugJavaWithJavac NO-SOURCE
> Task :oauth:bundleLibCompileToJarDebug
> Task :app:createGithubDebugCompatibleScreenManifests
> Task :ai:extractDeepLinksDebug FROM-CACHE
> Task :ai:processDebugManifest FROM-CACHE
> Task :app:extractDeepLinksGithubDebug FROM-CACHE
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
> Task :oauth:compileDebugLibraryResources FROM-CACHE
> Task :search:mapDebugSourceSetPaths
> Task :search:compileDebugLibraryResources FROM-CACHE
> Task :searchmob:mapDebugSourceSetPaths
> Task :searchmob:compileDebugLibraryResources FROM-CACHE
> Task :speech:mapDebugSourceSetPaths
> Task :speech:compileDebugLibraryResources FROM-CACHE
> Task :terminal:mapDebugSourceSetPaths
> Task :terminal:compileDebugLibraryResources FROM-CACHE
> Task :ui:mapDebugSourceSetPaths
> Task :ui:compileDebugLibraryResources FROM-CACHE
> Task :web:mapDebugSourceSetPaths
> Task :web:compileDebugLibraryResources FROM-CACHE
> Task :workspace:mapDebugSourceSetPaths
> Task :workspace:compileDebugLibraryResources FROM-CACHE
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
> Task :workspace:compileDebugKotlin
> Task :workspace:compileDebugJavaWithJavac NO-SOURCE
> Task :workspace:bundleLibRuntimeToJarDebug
> Task :workspace:bundleLibCompileToJarDebug
> Task :workspace:processDebugJavaRes
> Task :app:mergeGithubDebugResources
> Task :workspace:compileDebugUnitTestKotlin
> Task :workspace:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :workspace:processDebugUnitTestJavaRes
> Task :app:processGithubDebugResources
> Task :ai:compileDebugKotlin
> Task :ai:processDebugJavaRes
> Task :ai:compileDebugJavaWithJavac
> Task :ai:bundleLibCompileToJarDebug
> Task :ai:bundleLibRuntimeToJarDebug

> Task :ai:compileDebugUnitTestKotlin
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/test/java/me/rerere/ai/util/SseFailureTest.kt:91:60 Expression is unused.

> Task :ai:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :ai:processDebugUnitTestJavaRes
> Task :search:compileDebugKotlin
> Task :search:compileDebugJavaWithJavac NO-SOURCE
> Task :search:processDebugJavaRes
> Task :search:bundleLibCompileToJarDebug
> Task :search:bundleLibRuntimeToJarDebug
> Task :ai:testDebugUnitTest
> Task :workspace:testDebugUnitTest
> Task :app:kspGithubDebugKotlin
> Task :app:compileGithubDebugKotlin
> Task :app:processGithubDebugJavaRes
> Task :app:compileGithubDebugJavaWithJavac
> Task :app:bundleGithubDebugClassesToRuntimeJar
> Task :app:bundleGithubDebugClassesToCompileJar
> Task :app:kspGithubDebugUnitTestKotlin SKIPPED
> Task :app:compileGithubDebugUnitTestKotlin
> Task :app:compileGithubDebugUnitTestJavaWithJavac NO-SOURCE
> Task :app:processGithubDebugUnitTestJavaRes
> Task :app:testGithubDebugUnitTest

[Incubating] Problems report is available at: file:///home/runner/work/ai-stack/ai-stack/rikkahub/build/reports/problems/problems-report.html

BUILD SUCCESSFUL in 2m 33s
256 actionable tasks: 98 executed, 153 from cache, 5 up-to-date
Configuration cache entry stored.
```

## warnings

```
Every 'w:' line of the build logs (assemble, tests), one per line; a line present in both logs (the same source compiled twice) is printed once.

w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/test/java/me/rerere/ai/util/SseFailureTest.kt:91:60 Expression is unused.
```

## schemas

```
no new Room schemas; main already has every exported version
```

## publish

```
https://github.com/thekidwhodoshit/ai-stack/releases/tag/aistack/754
```

## dispatch

```
dispatch tag aistack-build-753 deleted
```

