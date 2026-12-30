# aistack

- run: 52764135565, attempt 1
- at: 2026-12-30T13:55:57Z
- commit: 1f0296338a6787d2888a6e52ff1558526b9c7e67
- result: cancelled

## resolve

```
upstream base:   3.5.1
upstream newest: 3.5.1
version code: 728
version name: 3.5.1-728
release tag:  aistack/728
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
> Task :oauth:preBuild UP-TO-DATE
> Task :oauth:preReleaseBuild UP-TO-DATE
> Task :oauth:mergeReleaseJniLibFolders
> Task :oauth:mergeReleaseNativeLibs NO-SOURCE
> Task :oauth:copyReleaseJniLibsProjectOnly
> Task :search:preBuild UP-TO-DATE
> Task :search:preReleaseBuild UP-TO-DATE
> Task :search:mergeReleaseJniLibFolders
> Task :search:mergeReleaseNativeLibs NO-SOURCE
> Task :search:copyReleaseJniLibsProjectOnly
> Task :searchmob:preBuild UP-TO-DATE
> Task :searchmob:preReleaseBuild UP-TO-DATE
> Task :mediagen:copyReleaseJniLibsProjectOnly
> Task :speech:preBuild UP-TO-DATE
> Task :speech:preReleaseBuild UP-TO-DATE
> Task :ai:copyReleaseJniLibsProjectOnly
> Task :terminal:preBuild UP-TO-DATE
> Task :terminal:preReleaseBuild UP-TO-DATE
> Task :searchmob:mergeReleaseJniLibFolders
> Task :speech:mergeReleaseJniLibFolders
> Task :speech:mergeReleaseNativeLibs NO-SOURCE
> Task :searchmob:mergeReleaseNativeLibs NO-SOURCE
> Task :searchmob:copyReleaseJniLibsProjectOnly
> Task :speech:copyReleaseJniLibsProjectOnly
> Task :app:mergeGithubReleaseJniLibFolders

> Task :terminal:configureCMakeRelWithDebInfo[arm64-v8a]
Checking the license for package CMake 3.22.1 in /usr/local/lib/android/sdk/licenses
License for package CMake 3.22.1 accepted.
Preparing "Install CMake 3.22.1 v.3.22.1".
"Install CMake 3.22.1 v.3.22.1" ready.
Installing CMake 3.22.1 in /usr/local/lib/android/sdk/cmake/3.22.1
"Install CMake 3.22.1 v.3.22.1" complete.
"Install CMake 3.22.1 v.3.22.1" finished.

> Task :terminal:configureCMakeRelWithDebInfo[x86]
> Task :terminal:configureCMakeRelWithDebInfo[x86_64]
> Task :terminal:configureCMakeRelWithDebInfo[armeabi-v7a]
> Task :terminal:buildCMakeRelWithDebInfo[armeabi-v7a]
> Task :terminal:buildCMakeRelWithDebInfo[x86_64]
> Task :ui:preBuild UP-TO-DATE
> Task :ui:preReleaseBuild UP-TO-DATE
> Task :terminal:mergeReleaseJniLibFolders
> Task :terminal:buildCMakeRelWithDebInfo[arm64-v8a]
> Task :workspace:preBuild UP-TO-DATE
> Task :workspace:preReleaseBuild UP-TO-DATE
> Task :terminal:buildCMakeRelWithDebInfo[x86]
> Task :ui:mergeReleaseJniLibFolders
> Task :ui:mergeReleaseNativeLibs NO-SOURCE
> Task :ui:copyReleaseJniLibsProjectOnly
> Task :terminal:mergeReleaseNativeLibs
> Task :terminal:copyReleaseJniLibsProjectOnly
> Task :workspace:configureCMakeRelWithDebInfo[arm64-v8a]
> Task :workspace:configureCMakeRelWithDebInfo[armeabi-v7a]
> Task :workspace:configureCMakeRelWithDebInfo[x86]
> Task :workspace:buildCMakeRelWithDebInfo[arm64-v8a]
> Task :workspace:buildCMakeRelWithDebInfo[armeabi-v7a]
> Task :workspace:mergeReleaseJniLibFolders
> Task :ai:generateReleaseBuildConfig FROM-CACHE
> Task :ai:generateReleaseResources FROM-CACHE
> Task :ai:packageReleaseResources FROM-CACHE
> Task :workspace:buildCMakeRelWithDebInfo[x86]
> Task :ai:processReleaseNavigationResources FROM-CACHE
> Task :common:generateReleaseResources FROM-CACHE
> Task :common:packageReleaseResources FROM-CACHE
> Task :common:processReleaseNavigationResources FROM-CACHE
> Task :workspace:configureCMakeRelWithDebInfo[x86_64]
> Task :workspace:buildCMakeRelWithDebInfo[x86_64]
> Task :workspace:mergeReleaseNativeLibs
> Task :workspace:copyReleaseJniLibsProjectOnly
> Task :common:javaPreCompileRelease FROM-CACHE
> Task :ai:javaPreCompileRelease FROM-CACHE
> Task :search:generateReleaseResources FROM-CACHE
> Task :search:packageReleaseResources FROM-CACHE
> Task :search:processReleaseNavigationResources FROM-CACHE
> Task :common:parseReleaseLocalResources FROM-CACHE
> Task :ai:parseReleaseLocalResources FROM-CACHE
> Task :common:generateReleaseRFile FROM-CACHE
> Task :ai:generateReleaseRFile FROM-CACHE
> Task :searchmob:generateReleaseResources FROM-CACHE
> Task :searchmob:packageReleaseResources FROM-CACHE
> Task :searchmob:processReleaseNavigationResources FROM-CACHE
> Task :searchmob:parseReleaseLocalResources FROM-CACHE
> Task :searchmob:generateReleaseRFile FROM-CACHE
> Task :search:parseReleaseLocalResources FROM-CACHE
> Task :search:generateReleaseRFile FROM-CACHE
> Task :searchmob:javaPreCompileRelease FROM-CACHE
> Task :search:javaPreCompileRelease FROM-CACHE
> Task :document:generateReleaseResources FROM-CACHE
> Task :document:packageReleaseResources FROM-CACHE
> Task :document:processReleaseNavigationResources FROM-CACHE
> Task :document:parseReleaseLocalResources FROM-CACHE
> Task :document:generateReleaseRFile FROM-CACHE
> Task :common:compileReleaseKotlin FROM-CACHE
> Task :common:compileReleaseJavaWithJavac NO-SOURCE
> Task :searchmob:compileReleaseKotlin FROM-CACHE
> Task :searchmob:compileReleaseJavaWithJavac NO-SOURCE
> Task :common:bundleLibCompileToJarRelease
> Task :searchmob:bundleLibCompileToJarRelease
> Task :document:javaPreCompileRelease FROM-CACHE
> Task :speech:generateReleaseResources FROM-CACHE
> Task :document:compileReleaseKotlin FROM-CACHE
> Task :document:compileReleaseJavaWithJavac NO-SOURCE
> Task :document:mergeReleaseGeneratedProguardFiles
> Task :speech:packageReleaseResources FROM-CACHE
> Task :speech:processReleaseNavigationResources FROM-CACHE
> Task :document:exportReleaseConsumerProguardFiles
> Task :speech:parseReleaseLocalResources FROM-CACHE
> Task :speech:javaPreCompileRelease FROM-CACHE
> Task :mediagen:generateReleaseResources FROM-CACHE
> Task :speech:generateReleaseRFile FROM-CACHE
> Task :mediagen:packageReleaseResources FROM-CACHE
> Task :mediagen:processReleaseNavigationResources FROM-CACHE
> Task :mediagen:parseReleaseLocalResources FROM-CACHE
> Task :mediagen:generateReleaseRFile FROM-CACHE
> Task :mediagen:compileReleaseKotlin FROM-CACHE
> Task :mediagen:javaPreCompileRelease FROM-CACHE
> Task :mediagen:compileReleaseJavaWithJavac NO-SOURCE
> Task :speech:compileReleaseKotlin FROM-CACHE
> Task :mediagen:mergeReleaseGeneratedProguardFiles
> Task :speech:compileReleaseJavaWithJavac NO-SOURCE
> Task :speech:mergeReleaseGeneratedProguardFiles
> Task :mediagen:exportReleaseConsumerProguardFiles
> Task :common:mergeReleaseGeneratedProguardFiles
> Task :speech:exportReleaseConsumerProguardFiles
> Task :material3:generateReleaseResources FROM-CACHE
> Task :common:exportReleaseConsumerProguardFiles
> Task :material3:processReleaseNavigationResources FROM-CACHE
> Task :material3:javaPreCompileRelease FROM-CACHE
> Task :material3:packageReleaseResources FROM-CACHE
> Task :material3:parseReleaseLocalResources FROM-CACHE
> Task :ui:generateReleaseResources FROM-CACHE
> Task :material3:generateReleaseRFile FROM-CACHE
> Task :ui:packageReleaseResources FROM-CACHE
> Task :ui:processReleaseNavigationResources FROM-CACHE
> Task :ui:parseReleaseLocalResources FROM-CACHE
> Task :ai:compileReleaseKotlin FROM-CACHE
> Task :ui:generateReleaseRFile FROM-CACHE

> Task :web:buildWebUi
$ react-router build && tsx copy.ts
[36mvite v7.3.3 [32mbuilding client environment for production...[36m[39m
transforming...

> Task :material3:compileReleaseKotlin FROM-CACHE
> Task :material3:compileReleaseJavaWithJavac NO-SOURCE
> Task :material3:mergeReleaseGeneratedProguardFiles
> Task :material3:exportReleaseConsumerProguardFiles
> Task :ui:javaPreCompileRelease FROM-CACHE
> Task :workspace:generateReleaseResources FROM-CACHE
> Task :workspace:packageReleaseResources FROM-CACHE
> Task :workspace:processReleaseNavigationResources FROM-CACHE
> Task :workspace:parseReleaseLocalResources FROM-CACHE
> Task :ui:compileReleaseKotlin FROM-CACHE
> Task :ui:compileReleaseJavaWithJavac NO-SOURCE
> Task :ui:mergeReleaseGeneratedProguardFiles
> Task :workspace:generateReleaseRFile FROM-CACHE
> Task :ui:exportReleaseConsumerProguardFiles
> Task :workspace:javaPreCompileRelease FROM-CACHE
> Task :terminal:generateReleaseResources FROM-CACHE
> Task :terminal:packageReleaseResources FROM-CACHE
> Task :terminal:processReleaseNavigationResources FROM-CACHE
> Task :terminal:parseReleaseLocalResources FROM-CACHE
> Task :terminal:generateReleaseRFile FROM-CACHE
> Task :terminal:compileReleaseKotlin NO-SOURCE
> Task :terminal:javaPreCompileRelease FROM-CACHE
> Task :terminal:compileReleaseJavaWithJavac FROM-CACHE
> Task :terminal:mergeReleaseGeneratedProguardFiles
> Task :terminal:exportReleaseConsumerProguardFiles
> Task :oauth:generateReleaseResources FROM-CACHE
> Task :oauth:packageReleaseResources FROM-CACHE
> Task :oauth:processReleaseNavigationResources FROM-CACHE
> Task :oauth:parseReleaseLocalResources FROM-CACHE
> Task :oauth:generateReleaseRFile FROM-CACHE
> Task :ai:compileReleaseJavaWithJavac FROM-CACHE
> Task :ai:bundleLibCompileToJarRelease
> Task :search:compileReleaseKotlin FROM-CACHE
> Task :search:compileReleaseJavaWithJavac NO-SOURCE
> Task :search:mergeReleaseGeneratedProguardFiles
> Task :search:exportReleaseConsumerProguardFiles
> Task :ai:mergeReleaseGeneratedProguardFiles
> Task :ai:exportReleaseConsumerProguardFiles
> Task :oauth:javaPreCompileRelease FROM-CACHE
> Task :searchmob:mergeReleaseGeneratedProguardFiles
> Task :searchmob:exportReleaseConsumerProguardFiles
> Task :ai:bundleLibRuntimeToJarRelease

> Task :web:buildWebUi
[33mapp/components/ui/sonner.tsx (1:0): Error when using sourcemap for reporting an error: Can't resolve original location of error.[39m
[33mapp/components/ui/drawer.tsx (1:0): Error when using sourcemap for reporting an error: Can't resolve original location of error.[39m
[33mapp/components/ui/sidebar.tsx (1:0): Error when using sourcemap for reporting an error: Can't resolve original location of error.[39m
[33mapp/components/extended/conversation.tsx (1:0): Error when using sourcemap for reporting an error: Can't resolve original location of error.[39m
[33mapp/components/ui/tooltip.tsx (1:0): Error when using sourcemap for reporting an error: Can't resolve original location of error.[39m
[33mapp/components/ui/sheet.tsx (1:0): Error when using sourcemap for reporting an error: Can't resolve original location of error.[39m
[33mapp/components/ui/checkbox.tsx (1:0): Error when using sourcemap for reporting an error: Can't resolve original location of error.[39m

> Task :app:checkGithubReleaseDuplicateClasses
> Task :app:generateGithubReleaseBuildConfig
> Task :ai:extractReleaseSupportedLocales FROM-CACHE
> Task :app:injectCrashlyticsMappingFileIdGithubRelease
> Task :app:extractGithubReleaseVersionControlInfo
> Task :app:injectCrashlyticsVersionControlInfoGithubRelease FROM-CACHE
> Task :app:processGithubReleaseGoogleServices FROM-CACHE
> Task :app:extractGithubReleaseSupportedLocales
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
> Task :workspace:extractReleaseSupportedLocales FROM-CACHE
> Task :app:generateGithubReleaseResources FROM-CACHE
> Task :document:bundleLibCompileToJarRelease
> Task :material3:bundleLibCompileToJarRelease
> Task :mediagen:bundleLibCompileToJarRelease
> Task :search:bundleLibCompileToJarRelease
> Task :speech:bundleLibCompileToJarRelease
> Task :terminal:bundleLibCompileToJarRelease
> Task :ui:bundleLibCompileToJarRelease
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
> Task :workspace:prepareReleaseArtProfile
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
> Task :workspace:writeReleaseAarMetadata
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
> Task :workspace:extractDeepLinksRelease FROM-CACHE
> Task :workspace:processReleaseManifest FROM-CACHE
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
> Task :workspace:mapReleaseSourceSetPaths
> Task :workspace:compileReleaseLibraryResources FROM-CACHE
> Task :common:bundleLibRuntimeToJarRelease
> Task :document:bundleLibRuntimeToJarRelease
> Task :material3:bundleLibRuntimeToJarRelease
> Task :mediagen:bundleLibRuntimeToJarRelease
> Task :search:bundleLibRuntimeToJarRelease
> Task :searchmob:bundleLibRuntimeToJarRelease
> Task :speech:bundleLibRuntimeToJarRelease
> Task :terminal:bundleLibRuntimeToJarRelease
> Task :ui:bundleLibRuntimeToJarRelease
> Task :app:extractProguardFiles
> Task :ai:processReleaseJavaRes
> Task :common:processReleaseJavaRes
> Task :document:processReleaseJavaRes
> Task :material3:processReleaseJavaRes
> Task :mediagen:processReleaseJavaRes
> Task :search:processReleaseJavaRes
> Task :searchmob:processReleaseJavaRes
> Task :speech:processReleaseJavaRes
> Task :terminal:processReleaseJavaRes NO-SOURCE
> Task :ui:processReleaseJavaRes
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

> Task :web:buildWebUi
[33mapp/components/ui/select.tsx (1:0): Error when using sourcemap for reporting an error: Can't resolve original location of error.[39m

> Task :ui:mergeReleaseAssets
> Task :web:generateReleaseAssets UP-TO-DATE
> Task :workspace:generateReleaseAssets UP-TO-DATE
> Task :workspace:mergeReleaseAssets
> Task :ai:extractProguardFiles
> Task :common:createFullJarRelease
> Task :common:extractProguardFiles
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
> Task :material3:createFullJarRelease
> Task :material3:extractProguardFiles
> Task :material3:generateReleaseLintModel
> Task :material3:prepareLintJarForPublish
> Task :mediagen:createFullJarRelease
> Task :mediagen:extractProguardFiles
> Task :mediagen:generateReleaseLintModel
> Task :mediagen:prepareLintJarForPublish
> Task :oauth:extractProguardFiles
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
```

## tests

```
(no output: the step did not run)
```

## warnings

```
Every 'w:' line of the build logs (assemble, tests), one per line; a line present in both logs (the same source compiled twice) is printed once.

(tests.log missing: the step did not run)
(none)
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
dispatch tag aistack-build-728 deleted
```

