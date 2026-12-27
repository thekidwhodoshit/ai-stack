# aistack

- run: 52071343435, attempt 1
- at: 2026-12-27T07:02:05Z
- commit: 50e4e9880f5cc61016ccb0cf1ffe2bb8fc906153
- result: success

## resolve

```
upstream base:   3.4.1
upstream newest: 3.4.1
version code: 649
version name: 3.4.1-649
release tag:  aistack/649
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
> Task :terminal:extractDeepLinksRelease FROM-CACHE
> Task :speech:processReleaseManifest FROM-CACHE
> Task :ui:extractDeepLinksRelease FROM-CACHE
> Task :workspace:extractDeepLinksRelease FROM-CACHE
> Task :ui:processReleaseManifest FROM-CACHE
> Task :terminal:processReleaseManifest FROM-CACHE
> Task :document:mapReleaseSourceSetPaths
> Task :common:mapReleaseSourceSetPaths
> Task :workspace:processReleaseManifest FROM-CACHE
> Task :document:compileReleaseLibraryResources FROM-CACHE
> Task :common:compileReleaseLibraryResources FROM-CACHE
> Task :material3:mapReleaseSourceSetPaths
> Task :mediagen:mapReleaseSourceSetPaths
> Task :oauth:mapReleaseSourceSetPaths
> Task :material3:compileReleaseLibraryResources FROM-CACHE
> Task :mediagen:compileReleaseLibraryResources FROM-CACHE
> Task :searchmob:mapReleaseSourceSetPaths
> Task :search:mapReleaseSourceSetPaths
> Task :oauth:compileReleaseLibraryResources FROM-CACHE
> Task :searchmob:compileReleaseLibraryResources FROM-CACHE
> Task :search:compileReleaseLibraryResources FROM-CACHE
> Task :speech:mapReleaseSourceSetPaths
> Task :terminal:mapReleaseSourceSetPaths
> Task :ui:mapReleaseSourceSetPaths
> Task :speech:compileReleaseLibraryResources FROM-CACHE
> Task :terminal:compileReleaseLibraryResources FROM-CACHE
> Task :ui:compileReleaseLibraryResources FROM-CACHE
> Task :workspace:mapReleaseSourceSetPaths
> Task :workspace:compileReleaseLibraryResources FROM-CACHE
> Task :common:bundleLibRuntimeToJarRelease
> Task :document:bundleLibRuntimeToJarRelease
> Task :material3:bundleLibRuntimeToJarRelease
> Task :oauth:bundleLibRuntimeToJarRelease
> Task :mediagen:bundleLibRuntimeToJarRelease
> Task :searchmob:bundleLibRuntimeToJarRelease
> Task :terminal:bundleLibRuntimeToJarRelease
> Task :speech:bundleLibRuntimeToJarRelease
> Task :search:bundleLibRuntimeToJarRelease
> Task :workspace:bundleLibRuntimeToJarRelease
> Task :ui:bundleLibRuntimeToJarRelease
> Task :common:processReleaseJavaRes
> Task :app:extractProguardFiles
> Task :ai:processReleaseJavaRes
> Task :material3:processReleaseJavaRes
> Task :mediagen:processReleaseJavaRes
> Task :oauth:processReleaseJavaRes
> Task :document:processReleaseJavaRes
> Task :speech:processReleaseJavaRes
> Task :search:processReleaseJavaRes
> Task :terminal:processReleaseJavaRes NO-SOURCE
> Task :searchmob:processReleaseJavaRes
> Task :ui:processReleaseJavaRes
> Task :ai:generateReleaseAssets UP-TO-DATE
> Task :workspace:processReleaseJavaRes
> Task :app:generateGithubReleaseAssets UP-TO-DATE
> Task :common:generateReleaseAssets UP-TO-DATE
> Task :common:mergeReleaseAssets
> Task :document:generateReleaseAssets UP-TO-DATE
> Task :ai:mergeReleaseAssets
> Task :material3:generateReleaseAssets UP-TO-DATE
> Task :document:mergeReleaseAssets
> Task :mediagen:generateReleaseAssets UP-TO-DATE
> Task :material3:mergeReleaseAssets
> Task :oauth:generateReleaseAssets UP-TO-DATE
> Task :mediagen:mergeReleaseAssets
> Task :search:generateReleaseAssets UP-TO-DATE
> Task :oauth:mergeReleaseAssets
> Task :search:mergeReleaseAssets
> Task :searchmob:generateReleaseAssets UP-TO-DATE
> Task :speech:generateReleaseAssets UP-TO-DATE
> Task :speech:mergeReleaseAssets
> Task :app:mergeGithubReleaseStartupProfile
> Task :terminal:generateReleaseAssets UP-TO-DATE
> Task :ui:generateReleaseAssets UP-TO-DATE
> Task :terminal:mergeReleaseAssets
> Task :web:generateReleaseAssets UP-TO-DATE
> Task :workspace:generateReleaseAssets UP-TO-DATE
> Task :ui:mergeReleaseAssets
> Task :searchmob:mergeReleaseAssets
> Task :ai:extractProguardFiles
> Task :workspace:mergeReleaseAssets
> Task :common:extractProguardFiles
> Task :common:createFullJarRelease
> Task :common:prepareLintJarForPublish
> Task :common:extractDeepLinksForAarRelease FROM-CACHE
> Task :common:checkReleaseAarMetadata
> Task :common:mergeReleaseConsumerProguardFiles
> Task :common:extractReleaseAnnotations FROM-CACHE
> Task :common:writeReleaseLintModelMetadata
> Task :ai:prepareLintJarForPublish
> Task :ai:createFullJarRelease
> Task :document:createFullJarRelease
> Task :document:extractProguardFiles
> Task :common:mergeReleaseJavaResource
> Task :common:syncReleaseLibJars FROM-CACHE
> Task :common:bundleReleaseLocalLintAar
> Task :common:generateReleaseLintModel
> Task :document:generateReleaseLintModel
> Task :ai:generateReleaseLintVitalModel
> Task :ai:generateReleaseLintModel
> Task :document:prepareLintJarForPublish
> Task :material3:extractProguardFiles
> Task :material3:createFullJarRelease
> Task :material3:prepareLintJarForPublish
> Task :mediagen:createFullJarRelease
> Task :mediagen:extractProguardFiles
> Task :mediagen:generateReleaseLintModel
> Task :mediagen:prepareLintJarForPublish
> Task :oauth:createFullJarRelease
> Task :material3:generateReleaseLintModel
> Task :oauth:prepareLintJarForPublish
> Task :oauth:extractProguardFiles
> Task :search:createFullJarRelease
> Task :search:extractProguardFiles
> Task :searchmob:createFullJarRelease
> Task :searchmob:extractProguardFiles
> Task :oauth:generateReleaseLintModel
> Task :searchmob:prepareLintJarForPublish
> Task :search:prepareLintJarForPublish
> Task :searchmob:generateReleaseLintModel
> Task :ai:lintVitalAnalyzeRelease FROM-CACHE
> Task :speech:createFullJarRelease
> Task :speech:extractProguardFiles
> Task :speech:prepareLintJarForPublish
> Task :terminal:createFullJarRelease
> Task :terminal:extractProguardFiles
> Task :terminal:generateReleaseLintModel
> Task :terminal:prepareLintJarForPublish
> Task :ui:createFullJarRelease
> Task :ui:extractProguardFiles
> Task :search:generateReleaseLintModel
> Task :ui:prepareLintJarForPublish
> Task :web:prepareLintJarForPublish
> Task :workspace:createFullJarRelease
> Task :workspace:extractProguardFiles
> Task :workspace:generateReleaseLintModel
> Task :workspace:prepareLintJarForPublish
> Task :speech:generateReleaseLintModel
> Task :search:extractDeepLinksForAarRelease FROM-CACHE
> Task :search:checkReleaseAarMetadata
> Task :search:mergeReleaseConsumerProguardFiles
> Task :search:extractReleaseAnnotations FROM-CACHE
> Task :search:mergeReleaseJavaResource
> Task :ai:checkReleaseAarMetadata
> Task :ai:extractDeepLinksForAarRelease FROM-CACHE
> Task :search:syncReleaseLibJars FROM-CACHE
> Task :ai:extractReleaseAnnotations FROM-CACHE
> Task :ai:mergeReleaseConsumerProguardFiles
> Task :search:bundleReleaseLocalLintAar
> Task :document:checkReleaseAarMetadata
> Task :document:extractDeepLinksForAarRelease FROM-CACHE
> Task :ai:mergeReleaseJavaResource
> Task :document:extractReleaseAnnotations FROM-CACHE
> Task :document:mergeReleaseConsumerProguardFiles
> Task :ai:syncReleaseLibJars FROM-CACHE
> Task :document:mergeReleaseJavaResource
> Task :ai:bundleReleaseLocalLintAar
> Task :document:syncReleaseLibJars FROM-CACHE
> Task :ui:generateReleaseLintModel
> Task :document:bundleReleaseLocalLintAar
> Task :speech:extractDeepLinksForAarRelease FROM-CACHE
> Task :speech:mergeReleaseConsumerProguardFiles
> Task :speech:checkReleaseAarMetadata
> Task :speech:mergeReleaseJavaResource
> Task :speech:extractReleaseAnnotations FROM-CACHE
> Task :mediagen:extractDeepLinksForAarRelease FROM-CACHE
> Task :mediagen:checkReleaseAarMetadata
> Task :mediagen:mergeReleaseConsumerProguardFiles
> Task :speech:syncReleaseLibJars FROM-CACHE
> Task :mediagen:extractReleaseAnnotations FROM-CACHE
> Task :mediagen:mergeReleaseJavaResource
> Task :speech:bundleReleaseLocalLintAar
> Task :material3:extractDeepLinksForAarRelease FROM-CACHE
> Task :material3:checkReleaseAarMetadata
> Task :material3:extractReleaseAnnotations FROM-CACHE
> Task :mediagen:syncReleaseLibJars FROM-CACHE
> Task :material3:mergeReleaseConsumerProguardFiles
> Task :material3:mergeReleaseJavaResource
> Task :material3:syncReleaseLibJars FROM-CACHE
> Task :material3:bundleReleaseLocalLintAar
> Task :mediagen:bundleReleaseLocalLintAar
> Task :ui:extractDeepLinksForAarRelease FROM-CACHE
> Task :ui:mergeReleaseConsumerProguardFiles
> Task :ui:extractReleaseAnnotations FROM-CACHE
> Task :ui:mergeReleaseJavaResource
> Task :ui:checkReleaseAarMetadata
> Task :workspace:checkReleaseAarMetadata
> Task :ui:syncReleaseLibJars FROM-CACHE
> Task :workspace:extractDeepLinksForAarRelease FROM-CACHE
> Task :workspace:mergeReleaseConsumerProguardFiles
> Task :workspace:extractReleaseAnnotations FROM-CACHE
> Task :terminal:checkReleaseAarMetadata
> Task :ui:bundleReleaseLocalLintAar
> Task :terminal:extractDeepLinksForAarRelease FROM-CACHE
> Task :workspace:mergeReleaseJavaResource
> Task :workspace:syncReleaseLibJars FROM-CACHE
> Task :terminal:extractReleaseAnnotations FROM-CACHE
> Task :terminal:mergeReleaseConsumerProguardFiles
> Task :workspace:bundleReleaseLocalLintAar
> Task :terminal:mergeReleaseJavaResource
> Task :oauth:checkReleaseAarMetadata
> Task :terminal:syncReleaseLibJars FROM-CACHE
> Task :oauth:extractDeepLinksForAarRelease FROM-CACHE
> Task :terminal:bundleReleaseLocalLintAar
> Task :oauth:mergeReleaseConsumerProguardFiles
> Task :oauth:extractReleaseAnnotations FROM-CACHE
> Task :searchmob:extractDeepLinksForAarRelease FROM-CACHE
> Task :searchmob:checkReleaseAarMetadata
> Task :searchmob:mergeReleaseConsumerProguardFiles
> Task :oauth:mergeReleaseJavaResource
> Task :searchmob:extractReleaseAnnotations FROM-CACHE
> Task :oauth:syncReleaseLibJars FROM-CACHE
> Task :ai:writeReleaseLintModelMetadata
> Task :searchmob:mergeReleaseJavaResource
> Task :oauth:bundleReleaseLocalLintAar
> Task :common:lintVitalAnalyzeRelease FROM-CACHE
> Task :searchmob:syncReleaseLibJars FROM-CACHE
> Task :searchmob:bundleReleaseLocalLintAar
> Task :document:lintVitalAnalyzeRelease FROM-CACHE
> Task :document:writeReleaseLintModelMetadata
> Task :material3:writeReleaseLintModelMetadata
> Task :mediagen:lintVitalAnalyzeRelease FROM-CACHE
> Task :mediagen:writeReleaseLintModelMetadata
> Task :oauth:writeReleaseLintModelMetadata
> Task :material3:lintVitalAnalyzeRelease FROM-CACHE
> Task :searchmob:writeReleaseLintModelMetadata
> Task :search:writeReleaseLintModelMetadata
> Task :oauth:lintVitalAnalyzeRelease FROM-CACHE
> Task :search:lintVitalAnalyzeRelease FROM-CACHE
> Task :speech:writeReleaseLintModelMetadata
> Task :searchmob:lintVitalAnalyzeRelease FROM-CACHE
> Task :terminal:lintVitalAnalyzeRelease FROM-CACHE
> Task :terminal:writeReleaseLintModelMetadata
> Task :ui:writeReleaseLintModelMetadata
> Task :speech:lintVitalAnalyzeRelease FROM-CACHE
> Task :workspace:writeReleaseLintModelMetadata
> Task :workspace:lintVitalAnalyzeRelease FROM-CACHE
> Task :ui:lintVitalAnalyzeRelease FROM-CACHE
> Task :common:generateReleaseLintVitalModel
> Task :material3:generateReleaseLintVitalModel
> Task :document:generateReleaseLintVitalModel
> Task :mediagen:generateReleaseLintVitalModel
> Task :oauth:generateReleaseLintVitalModel
> Task :searchmob:generateReleaseLintVitalModel
> Task :search:generateReleaseLintVitalModel
> Task :speech:generateReleaseLintVitalModel
> Task :terminal:generateReleaseLintVitalModel
> Task :workspace:generateReleaseLintVitalModel
> Task :ui:generateReleaseLintVitalModel
> Task :app:validateSigningGithubRelease
> Task :app:writeGithubReleaseAppMetadata
> Task :app:writeGithubReleaseSigningConfigVersions
> Task :app:collectGithubReleaseDependencies
> Task :app:sdkGithubReleaseDependencyData

> Task :web:buildWebUi
[32m✓[39m 2470 modules transformed.
rendering chunks...
computing gzip size...
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Size4-Regular-Dl5lxZxV.woff2        [39m[1m[2m    4.93 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Size2-Regular-Dy4dx90m.woff2        [39m[1m[2m    5.21 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Size1-Regular-mCD8mA8B.woff2        [39m[1m[2m    5.47 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Caligraphic-Regular-Di6jR-x-.woff2  [39m[1m[2m    6.91 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Caligraphic-Bold-Dq_IR9rO.woff2     [39m[1m[2m    6.91 kB[22m[1m[22m
[2mbuild/client/[22m[32m.vite/manifest.json                              [39m[1m[2m    8.95 kB[22m[1m[22m[2m │ gzip:   1.17 kB[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Script-Regular-D3wIWfF6.woff2       [39m[1m[2m    9.64 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_SansSerif-Regular-DDBCnlJ7.woff2    [39m[1m[2m   10.34 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Fraktur-Regular-CTYiF6lA.woff2      [39m[1m[2m   11.32 kB[22m[1m[22m
[33m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Fraktur-Bold-CL6g_b3V.woff2         [39m[1m[2m   11.35 kB[22m[1m[22m
(!) Some chunks are larger than 500 kB after minification. Consider:
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_SansSerif-Italic-C3H0VqGB.woff2     [39m[1m[2m   12.03 kB[22m[1m[22m
- Using dynamic import() to code-split the application
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_SansSerif-Bold-D1sUS0GD.woff2       [39m[1m[2m   12.22 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Typewriter-Regular-CO6r4hn1.woff2   [39m[1m[2m   13.57 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Math-BoldItalic-CZnvNsCZ.woff2      [39m[1m[2m   16.40 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Math-Italic-t53AETM-.woff2          [39m[1m[2m   16.44 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Main-BoldItalic-DxDJ3AOS.woff2      [39m[1m[2m   16.78 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Main-Italic-NWA7e6Wa.woff2          [39m[1m[2m   16.99 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Main-Bold-Cx986IdX.woff2            [39m[1m[2m   25.32 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Main-Regular-B22Nviop.woff2         [39m[1m[2m   26.27 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_AMS-Regular-BQhdFMY1.woff2          [39m[1m[2m   28.08 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[35mmermaid-GHXKKRXX-oxd61a_B.css             [39m[1m[2m   44.67 kB[22m[1m[22m[2m │ gzip:  10.51 kB[22m
[2mbuild/client/[22m[2massets/[22m[35mroot-DtAgdxqP.css                         [39m[1m[2m  116.73 kB[22m[1m[22m[2m │ gzip:  18.40 kB[22m
[2mbuild/client/[22m[2massets/[22m[36mhome-Cdji8Nke.js                          [39m[1m[2m    0.15 kB[22m[1m[22m[2m │ gzip:   0.14 kB[22m
[2mbuild/client/[22m[2massets/[22m[36mc._id-Cdji8Nke.js                         [39m[1m[2m    0.15 kB[22m[1m[22m[2m │ gzip:   0.14 kB[22m
[2mbuild/client/[22m[2massets/[22m[36mhighlighted-body-OFNGDK62-BLi9LA5H.js     [39m[1m[2m    0.51 kB[22m[1m[22m[2m │ gzip:   0.35 kB[22m
[2mbuild/client/[22m[2massets/[22m[36mroot-DNpLF8O1.js                          [39m[1m[2m   18.97 kB[22m[1m[22m[2m │ gzip:   6.39 kB[22m
[2mbuild/client/[22m[2massets/[22m[36mindex-DA3N0fFE.js                         [39m[1m[2m  127.36 kB[22m[1m[22m[2m │ gzip:  42.81 kB[22m
[2mbuild/client/[22m[2massets/[22m[36minput-91se3s8T.js                         [39m[1m[2m  174.80 kB[22m[1m[22m[2m │ gzip:  56.00 kB[22m
[2mbuild/client/[22m[2massets/[22m[36mentry.client-ykuVUMf8.js                  [39m[1m[2m  186.73 kB[22m[1m[22m[2m │ gzip:  59.03 kB[22m
[2mbuild/client/[22m[2massets/[22m[36mmermaid-GHXKKRXX-DQIe4T0l.js              [39m[1m[33m1,357.73 kB[39m[22m[2m │ gzip: 414.62 kB[22m
[32m✓ built in 8.72s[39m
- Use build.rollupOptions.output.manualChunks to improve chunking: https://rollupjs.org/configuration-options/#output-manualchunks
- Adjust chunk size limit for this warning via build.chunkSizeWarningLimit.[39m
[36mvite v7.3.3 [32mbuilding ssr environment for production...[36m[39m
transforming...
[33mapp/components/ui/sonner.tsx (1:0): Error when using sourcemap for reporting an error: Can't resolve original location of error.[39m
[32m✓[39m 32 modules transformed.
rendering chunks...
[2mbuild/server/[22m[32m.vite/manifest.json               [39m[1m[2m  0.23 kB[22m[1m[22m
[2mbuild/server/[22m[2massets/[22m[35mserver-build-DtAgdxqP.css  [39m[1m[2m116.73 kB[22m[1m[22m
[2mbuild/server/[22m[36mindex.js                          [39m[1m[2m 60.43 kB[22m[1m[22m

[32m✓[39m 1 asset cleaned from React Router server build.
[2mbuild/server/assets/server-build-DtAgdxqP.css[22m

SPA Mode: Generated [1mbuild/client/index.html[22m
Removing the server build in [32m/home/runner/work/ai-stack/ai-stack/rikkahub/web-ui/build/server[39m due to ssr:false
[32m✓ built in 422ms[39m
📦 Starting build output copy...
   Source: ./build/client
   Target: ../web/src/main/resources/static
🧹 Cleaned target directory
✅ Build output copied successfully!

> Task :web:preBuild
> Task :web:preReleaseBuild
> Task :web:javaPreCompileRelease FROM-CACHE
> Task :web:generateReleaseResources FROM-CACHE
> Task :web:processReleaseNavigationResources FROM-CACHE
> Task :web:mergeReleaseJniLibFolders
> Task :web:mergeReleaseNativeLibs NO-SOURCE
> Task :web:extractReleaseSupportedLocales FROM-CACHE
> Task :web:packageReleaseResources FROM-CACHE
> Task :web:parseReleaseLocalResources FROM-CACHE
> Task :web:copyReleaseJniLibsProjectOnly
> Task :app:generateGithubReleaseLocaleConfig FROM-CACHE
> Task :web:generateReleaseRFile FROM-CACHE
> Task :web:compileReleaseKotlin FROM-CACHE
> Task :web:compileReleaseJavaWithJavac NO-SOURCE
> Task :web:mergeReleaseGeneratedProguardFiles
> Task :web:exportReleaseConsumerProguardFiles
> Task :web:bundleLibCompileToJarRelease
> Task :web:prepareReleaseArtProfile
> Task :app:processGithubReleaseNavigationResources FROM-CACHE
> Task :web:writeReleaseAarMetadata
> Task :app:mergeGithubReleaseArtProfile
> Task :app:compileGithubReleaseNavigationResources FROM-CACHE
> Task :app:checkGithubReleaseAarMetadata
> Task :web:extractDeepLinksRelease FROM-CACHE
> Task :web:processReleaseManifest FROM-CACHE
> Task :app:mergeGithubReleaseNativeLibs
> Task :app:packageGithubReleaseResources
> Task :app:parseGithubReleaseLocalResources
> Task :app:generateGithubReleaseRFile FROM-CACHE
> Task :app:stripGithubReleaseDebugSymbols
> Task :app:extractGithubReleaseNativeSymbolTables FROM-CACHE
> Task :app:processGithubReleaseMainManifest
> Task :app:processGithubReleaseManifest
> Task :app:processGithubReleaseManifestForPackage
> Task :web:mapReleaseSourceSetPaths
> Task :web:compileReleaseLibraryResources FROM-CACHE
> Task :web:bundleLibRuntimeToJarRelease
> Task :web:processReleaseJavaRes
> Task :web:mergeReleaseAssets
> Task :app:mergeGithubReleaseAssets
> Task :app:compressGithubReleaseAssets FROM-CACHE
> Task :web:createFullJarRelease
> Task :web:extractProguardFiles
> Task :web:generateReleaseLintModel
> Task :web:checkReleaseAarMetadata
> Task :web:extractDeepLinksForAarRelease FROM-CACHE
> Task :web:extractReleaseAnnotations FROM-CACHE
> Task :web:mergeReleaseConsumerProguardFiles
> Task :web:mergeReleaseJavaResource
> Task :web:syncReleaseLibJars FROM-CACHE
> Task :web:bundleReleaseLocalLintAar
> Task :web:lintVitalAnalyzeRelease FROM-CACHE
> Task :web:writeReleaseLintModelMetadata
> Task :web:generateReleaseLintVitalModel
> Task :app:mergeGithubReleaseNativeDebugMetadata
> Task :app:mergeGithubReleaseResources
> Task :app:processGithubReleaseResources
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

BUILD SUCCESSFUL in 7m 25s
552 actionable tasks: 344 executed, 208 from cache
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
> Task :workspace:preBuild UP-TO-DATE
> Task :ai:preBuild UP-TO-DATE
> Task :common:preBuild UP-TO-DATE
> Task :common:preDebugBuild UP-TO-DATE
> Task :ai:preDebugBuild UP-TO-DATE
> Task :workspace:preDebugBuild UP-TO-DATE
> Task :workspace:preDebugUnitTestBuild UP-TO-DATE
> Task :ai:generateDebugResources FROM-CACHE
> Task :common:generateDebugResources FROM-CACHE
> Task :workspace:processDebugNavigationResources FROM-CACHE
> Task :workspace:generateDebugResources FROM-CACHE
> Task :workspace:javaPreCompileDebugUnitTest FROM-CACHE
> Task :workspace:javaPreCompileDebug FROM-CACHE
> Task :ai:processDebugNavigationResources FROM-CACHE
> Task :ai:generateDebugBuildConfig
> Task :workspace:packageDebugResources FROM-CACHE
> Task :common:processDebugNavigationResources FROM-CACHE
> Task :workspace:parseDebugLocalResources FROM-CACHE
> Task :common:javaPreCompileDebug FROM-CACHE
> Task :ai:javaPreCompileDebug FROM-CACHE
> Task :workspace:generateDebugRFile FROM-CACHE
> Task :ai:packageDebugResources
> Task :common:packageDebugResources
> Task :ai:parseDebugLocalResources FROM-CACHE
> Task :common:parseDebugLocalResources FROM-CACHE
> Task :ai:generateDebugRFile FROM-CACHE
> Task :ai:preDebugUnitTestBuild UP-TO-DATE
> Task :workspace:generateDebugUnitTestStubRFile FROM-CACHE
> Task :app:preBuild UP-TO-DATE
> Task :app:preGithubDebugBuild UP-TO-DATE
> Task :common:generateDebugRFile FROM-CACHE
> Task :ai:javaPreCompileDebugUnitTest FROM-CACHE
> Task :app:generateGithubDebugBuildConfig
> Task :workspace:compileDebugKotlin FROM-CACHE
> Task :ai:extractDebugSupportedLocales FROM-CACHE
> Task :workspace:compileDebugJavaWithJavac NO-SOURCE
> Task :workspace:processDebugJavaRes
> Task :workspace:bundleLibRuntimeToJarDebug
> Task :workspace:bundleLibCompileToJarDebug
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
> Task :workspace:compileDebugUnitTestKotlin FROM-CACHE
> Task :workspace:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :workspace:processDebugUnitTestJavaRes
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
> Task :workspace:testDebugUnitTest FROM-CACHE
> Task :web:processDebugNavigationResources FROM-CACHE
> Task :document:generateDebugResources FROM-CACHE
> Task :document:packageDebugResources
> Task :document:parseDebugLocalResources FROM-CACHE
> Task :document:generateDebugRFile FROM-CACHE
> Task :app:processGithubDebugNavigationResources
> Task :document:javaPreCompileDebug FROM-CACHE
> Task :material3:generateDebugResources FROM-CACHE
> Task :material3:packageDebugResources
> Task :material3:parseDebugLocalResources FROM-CACHE
> Task :material3:generateDebugRFile FROM-CACHE
> Task :app:packageGithubDebugResources
> Task :app:parseGithubDebugLocalResources
> Task :app:generateGithubDebugRFile FROM-CACHE
> Task :material3:javaPreCompileDebug FROM-CACHE
> Task :mediagen:generateDebugResources FROM-CACHE
> Task :mediagen:packageDebugResources
> Task :mediagen:parseDebugLocalResources FROM-CACHE
> Task :mediagen:generateDebugRFile FROM-CACHE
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
> Task :common:compileDebugKotlin
> Task :common:compileDebugJavaWithJavac NO-SOURCE
> Task :common:bundleLibCompileToJarDebug

> Task :material3:compileDebugKotlin
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/material3/material-color-utilities/kotlin/dynamiccolor/ColorSpec2025.kt:902:37 Unnecessary non-null assertion (!!) on a non-null receiver of type 'DynamicColor'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/material3/material-color-utilities/kotlin/dynamiccolor/ColorSpec2025.kt:1105:36 Unnecessary non-null assertion (!!) on a non-null receiver of type 'DynamicColor'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/material3/material-color-utilities/kotlin/dynamiccolor/ColorSpec2025.kt:1251:33 Unnecessary non-null assertion (!!) on a non-null receiver of type 'DynamicColor'.

> Task :common:bundleLibRuntimeToJarDebug
> Task :common:processDebugJavaRes
> Task :material3:compileDebugJavaWithJavac NO-SOURCE
> Task :material3:bundleLibCompileToJarDebug
> Task :document:compileDebugKotlin
> Task :document:compileDebugJavaWithJavac NO-SOURCE
> Task :document:bundleLibCompileToJarDebug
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
> Task :mediagen:compileDebugKotlin
> Task :mediagen:compileDebugJavaWithJavac NO-SOURCE
> Task :mediagen:bundleLibCompileToJarDebug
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
> Task :speech:compileDebugKotlin
> Task :speech:compileDebugJavaWithJavac NO-SOURCE
> Task :speech:bundleLibCompileToJarDebug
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
> Task :web:bundleLibRuntimeToJarDebug
> Task :web:processDebugJavaRes
> Task :app:mergeGithubDebugResources
> Task :app:processGithubDebugResources
> Task :ai:compileDebugKotlin
> Task :ai:processDebugJavaRes
> Task :ai:compileDebugJavaWithJavac
> Task :ai:bundleLibRuntimeToJarDebug
> Task :ai:bundleLibCompileToJarDebug
> Task :ui:compileDebugKotlin
> Task :ui:compileDebugJavaWithJavac NO-SOURCE
> Task :ui:processDebugJavaRes
> Task :ui:bundleLibCompileToJarDebug
> Task :ui:bundleLibRuntimeToJarDebug

> Task :ai:compileDebugUnitTestKotlin
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/test/java/me/rerere/ai/ui/MessageNoticeTest.kt:25:35 'fun List<UIMessagePart>.toSortedMessageParts(): List<UIMessagePart>' is deprecated. Only use for migration. May break semantic order for messages with multiple Reasoning/Text parts.

> Task :search:compileDebugKotlin
> Task :search:compileDebugJavaWithJavac NO-SOURCE
> Task :search:processDebugJavaRes
> Task :search:bundleLibRuntimeToJarDebug
> Task :search:bundleLibCompileToJarDebug
> Task :ai:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :ai:processDebugUnitTestJavaRes
> Task :ai:testDebugUnitTest
> Task :app:kspGithubDebugKotlin
> Task :app:compileGithubDebugKotlin
> Task :app:processGithubDebugJavaRes
> Task :app:compileGithubDebugJavaWithJavac
> Task :app:bundleGithubDebugClassesToCompileJar
> Task :app:kspGithubDebugUnitTestKotlin SKIPPED
> Task :app:bundleGithubDebugClassesToRuntimeJar

> Task :app:compileGithubDebugUnitTestKotlin
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/test/java/me/rerere/rikkahub/data/remote/RemoteFileStoreTest.kt:65:37 Unused return value of 'getOrThrow'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/test/java/me/rerere/rikkahub/data/remote/RemoteFileStoreTest.kt:77:37 Unused return value of 'getOrThrow'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/test/java/me/rerere/rikkahub/data/remote/RemoteFileStoreTest.kt:86:57 Unused return value of 'getOrThrow'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/test/java/me/rerere/rikkahub/data/remote/RemoteFileStoreTest.kt:95:28 Unused return value of 'getOrThrow'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/test/java/me/rerere/rikkahub/data/remote/RemoteFileStoreTest.kt:99:28 Unused return value of 'getOrThrow'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/test/java/me/rerere/rikkahub/data/remote/RemoteFileStoreTest.kt:103:28 Unused return value of 'getOrThrow'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/test/java/me/rerere/rikkahub/data/remote/RemoteFileStoreTest.kt:121:28 Unused return value of 'getOrThrow'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/test/java/me/rerere/rikkahub/data/remote/RemoteFileStoreTest.kt:125:28 Unused return value of 'getOrThrow'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/test/java/me/rerere/rikkahub/data/remote/RemoteFileStoreTest.kt:178:28 Unused return value of 'getOrThrow'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/test/java/me/rerere/rikkahub/data/remote/RemoteFileStoreTest.kt:183:28 Unused return value of 'getOrThrow'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/test/java/me/rerere/rikkahub/data/remote/RemoteFileStoreTest.kt:187:28 Unused return value of 'getOrThrow'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/test/java/me/rerere/rikkahub/utils/SurrogateUtilsTest.kt:37:25 Unused return value of 'decodeFromString'. It was coerced to 'Unit' due to a functional parameter type.

> Task :app:compileGithubDebugUnitTestJavaWithJavac NO-SOURCE
> Task :app:processGithubDebugUnitTestJavaRes
> Task :app:testGithubDebugUnitTest

[Incubating] Problems report is available at: file:///home/runner/work/ai-stack/ai-stack/rikkahub/build/reports/problems/problems-report.html

BUILD SUCCESSFUL in 1m 57s
256 actionable tasks: 124 executed, 127 from cache, 5 up-to-date
Configuration cache entry stored.
```

## warnings

```
Every 'w:' line of the build logs (assemble, tests), one per line; a line present in both logs (the same source compiled twice) is printed once.

w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/material3/material-color-utilities/kotlin/dynamiccolor/ColorSpec2025.kt:902:37 Unnecessary non-null assertion (!!) on a non-null receiver of type 'DynamicColor'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/material3/material-color-utilities/kotlin/dynamiccolor/ColorSpec2025.kt:1105:36 Unnecessary non-null assertion (!!) on a non-null receiver of type 'DynamicColor'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/material3/material-color-utilities/kotlin/dynamiccolor/ColorSpec2025.kt:1251:33 Unnecessary non-null assertion (!!) on a non-null receiver of type 'DynamicColor'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/test/java/me/rerere/ai/ui/MessageNoticeTest.kt:25:35 'fun List<UIMessagePart>.toSortedMessageParts(): List<UIMessagePart>' is deprecated. Only use for migration. May break semantic order for messages with multiple Reasoning/Text parts.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/test/java/me/rerere/rikkahub/data/remote/RemoteFileStoreTest.kt:65:37 Unused return value of 'getOrThrow'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/test/java/me/rerere/rikkahub/data/remote/RemoteFileStoreTest.kt:77:37 Unused return value of 'getOrThrow'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/test/java/me/rerere/rikkahub/data/remote/RemoteFileStoreTest.kt:86:57 Unused return value of 'getOrThrow'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/test/java/me/rerere/rikkahub/data/remote/RemoteFileStoreTest.kt:95:28 Unused return value of 'getOrThrow'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/test/java/me/rerere/rikkahub/data/remote/RemoteFileStoreTest.kt:99:28 Unused return value of 'getOrThrow'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/test/java/me/rerere/rikkahub/data/remote/RemoteFileStoreTest.kt:103:28 Unused return value of 'getOrThrow'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/test/java/me/rerere/rikkahub/data/remote/RemoteFileStoreTest.kt:121:28 Unused return value of 'getOrThrow'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/test/java/me/rerere/rikkahub/data/remote/RemoteFileStoreTest.kt:125:28 Unused return value of 'getOrThrow'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/test/java/me/rerere/rikkahub/data/remote/RemoteFileStoreTest.kt:178:28 Unused return value of 'getOrThrow'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/test/java/me/rerere/rikkahub/data/remote/RemoteFileStoreTest.kt:183:28 Unused return value of 'getOrThrow'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/test/java/me/rerere/rikkahub/data/remote/RemoteFileStoreTest.kt:187:28 Unused return value of 'getOrThrow'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/test/java/me/rerere/rikkahub/utils/SurrogateUtilsTest.kt:37:25 Unused return value of 'decodeFromString'. It was coerced to 'Unit' due to a functional parameter type.
```

## schemas

```
no new Room schemas; main already has every exported version
```

## publish

```
https://github.com/thekidwhodoshit/ai-stack/releases/tag/aistack/649
```

## dispatch

```
dispatch tag aistack-build-649 deleted
```

