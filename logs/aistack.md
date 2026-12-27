# aistack

- run: 52061037463, attempt 1
- at: 2026-12-27T05:22:01Z
- commit: 5558721f65383a516decd51672420fdc17349c2e
- result: failure

## resolve

```
upstream base:   3.4.1
upstream newest: 3.4.1
version code: 645
version name: 3.4.1-645
release tag:  aistack/645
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
> Task :workspace:extractDeepLinksRelease FROM-CACHE
> Task :ui:processReleaseManifest FROM-CACHE
> Task :common:mapReleaseSourceSetPaths
> Task :document:mapReleaseSourceSetPaths
> Task :workspace:processReleaseManifest FROM-CACHE
> Task :common:compileReleaseLibraryResources FROM-CACHE
> Task :material3:mapReleaseSourceSetPaths
> Task :document:compileReleaseLibraryResources FROM-CACHE
> Task :material3:compileReleaseLibraryResources FROM-CACHE
> Task :oauth:mapReleaseSourceSetPaths
> Task :mediagen:mapReleaseSourceSetPaths
> Task :search:mapReleaseSourceSetPaths
> Task :search:compileReleaseLibraryResources FROM-CACHE
> Task :oauth:compileReleaseLibraryResources FROM-CACHE
> Task :mediagen:compileReleaseLibraryResources FROM-CACHE
> Task :speech:mapReleaseSourceSetPaths
> Task :searchmob:mapReleaseSourceSetPaths
> Task :searchmob:compileReleaseLibraryResources FROM-CACHE
> Task :speech:compileReleaseLibraryResources FROM-CACHE
> Task :terminal:mapReleaseSourceSetPaths
> Task :workspace:mapReleaseSourceSetPaths
> Task :terminal:compileReleaseLibraryResources FROM-CACHE
> Task :ui:mapReleaseSourceSetPaths
> Task :ui:compileReleaseLibraryResources FROM-CACHE
> Task :workspace:compileReleaseLibraryResources FROM-CACHE
> Task :document:bundleLibRuntimeToJarRelease
> Task :common:bundleLibRuntimeToJarRelease
> Task :material3:bundleLibRuntimeToJarRelease
> Task :oauth:bundleLibRuntimeToJarRelease
> Task :mediagen:bundleLibRuntimeToJarRelease
> Task :searchmob:bundleLibRuntimeToJarRelease
> Task :terminal:bundleLibRuntimeToJarRelease
> Task :search:bundleLibRuntimeToJarRelease
> Task :speech:bundleLibRuntimeToJarRelease
> Task :ui:bundleLibRuntimeToJarRelease
> Task :workspace:bundleLibRuntimeToJarRelease
> Task :app:extractProguardFiles
> Task :common:processReleaseJavaRes
> Task :ai:processReleaseJavaRes
> Task :document:processReleaseJavaRes
> Task :mediagen:processReleaseJavaRes
> Task :material3:processReleaseJavaRes
> Task :oauth:processReleaseJavaRes
> Task :search:processReleaseJavaRes
> Task :searchmob:processReleaseJavaRes
> Task :speech:processReleaseJavaRes
> Task :terminal:processReleaseJavaRes NO-SOURCE
> Task :workspace:processReleaseJavaRes
> Task :ai:generateReleaseAssets UP-TO-DATE
> Task :ui:processReleaseJavaRes
> Task :app:generateGithubReleaseAssets UP-TO-DATE
> Task :common:generateReleaseAssets UP-TO-DATE
> Task :ai:mergeReleaseAssets
> Task :document:generateReleaseAssets UP-TO-DATE
> Task :document:mergeReleaseAssets
> Task :material3:generateReleaseAssets UP-TO-DATE
> Task :common:mergeReleaseAssets
> Task :mediagen:generateReleaseAssets UP-TO-DATE
> Task :material3:mergeReleaseAssets
> Task :oauth:generateReleaseAssets UP-TO-DATE
> Task :mediagen:mergeReleaseAssets
> Task :search:generateReleaseAssets UP-TO-DATE
> Task :oauth:mergeReleaseAssets
> Task :searchmob:generateReleaseAssets UP-TO-DATE
> Task :search:mergeReleaseAssets
> Task :speech:generateReleaseAssets UP-TO-DATE
> Task :speech:mergeReleaseAssets
> Task :terminal:generateReleaseAssets UP-TO-DATE
> Task :terminal:mergeReleaseAssets
> Task :ui:generateReleaseAssets UP-TO-DATE
> Task :app:mergeGithubReleaseStartupProfile
> Task :web:generateReleaseAssets UP-TO-DATE
> Task :workspace:generateReleaseAssets UP-TO-DATE
> Task :searchmob:mergeReleaseAssets
> Task :workspace:mergeReleaseAssets
> Task :ui:mergeReleaseAssets
> Task :ai:extractProguardFiles
> Task :common:extractProguardFiles
> Task :common:prepareLintJarForPublish
> Task :common:createFullJarRelease
> Task :common:extractDeepLinksForAarRelease FROM-CACHE
> Task :common:extractReleaseAnnotations FROM-CACHE
> Task :common:mergeReleaseConsumerProguardFiles
> Task :common:checkReleaseAarMetadata
> Task :common:writeReleaseLintModelMetadata
> Task :ai:prepareLintJarForPublish
> Task :ai:createFullJarRelease
> Task :document:createFullJarRelease
> Task :document:extractProguardFiles
> Task :common:mergeReleaseJavaResource
> Task :common:syncReleaseLibJars FROM-CACHE
> Task :common:bundleReleaseLocalLintAar
> Task :common:generateReleaseLintModel
> Task :ai:generateReleaseLintVitalModel
> Task :ai:generateReleaseLintModel
> Task :document:prepareLintJarForPublish
> Task :material3:createFullJarRelease
> Task :material3:extractProguardFiles
> Task :document:generateReleaseLintModel
> Task :material3:prepareLintJarForPublish
> Task :mediagen:createFullJarRelease
> Task :mediagen:extractProguardFiles
> Task :mediagen:generateReleaseLintModel
> Task :mediagen:prepareLintJarForPublish
> Task :material3:generateReleaseLintModel
> Task :oauth:createFullJarRelease
> Task :oauth:extractProguardFiles
> Task :oauth:prepareLintJarForPublish
> Task :ai:lintVitalAnalyzeRelease FROM-CACHE
> Task :search:extractProguardFiles
> Task :search:createFullJarRelease
> Task :searchmob:extractProguardFiles
> Task :searchmob:createFullJarRelease
> Task :searchmob:prepareLintJarForPublish
> Task :search:prepareLintJarForPublish
> Task :searchmob:generateReleaseLintModel
> Task :oauth:generateReleaseLintModel
> Task :speech:extractProguardFiles
> Task :speech:createFullJarRelease
> Task :speech:prepareLintJarForPublish
> Task :terminal:createFullJarRelease
> Task :terminal:extractProguardFiles
> Task :search:generateReleaseLintModel
> Task :terminal:prepareLintJarForPublish
> Task :terminal:generateReleaseLintModel
> Task :ui:extractProguardFiles
> Task :ui:createFullJarRelease
> Task :ui:prepareLintJarForPublish
> Task :web:prepareLintJarForPublish
> Task :workspace:createFullJarRelease
> Task :workspace:extractProguardFiles
> Task :speech:generateReleaseLintModel
> Task :workspace:prepareLintJarForPublish
> Task :workspace:generateReleaseLintModel
> Task :search:extractDeepLinksForAarRelease FROM-CACHE
> Task :search:checkReleaseAarMetadata
> Task :search:mergeReleaseConsumerProguardFiles
> Task :search:mergeReleaseJavaResource
> Task :ai:checkReleaseAarMetadata
> Task :ai:extractDeepLinksForAarRelease FROM-CACHE
> Task :ai:extractReleaseAnnotations FROM-CACHE
> Task :ai:mergeReleaseConsumerProguardFiles
> Task :search:extractReleaseAnnotations FROM-CACHE
> Task :ai:mergeReleaseJavaResource
> Task :search:syncReleaseLibJars FROM-CACHE
> Task :ai:syncReleaseLibJars FROM-CACHE
> Task :search:bundleReleaseLocalLintAar
> Task :ai:bundleReleaseLocalLintAar
> Task :ui:generateReleaseLintModel
> Task :document:checkReleaseAarMetadata
> Task :document:mergeReleaseConsumerProguardFiles
> Task :document:extractDeepLinksForAarRelease FROM-CACHE
> Task :document:extractReleaseAnnotations FROM-CACHE
> Task :speech:extractDeepLinksForAarRelease FROM-CACHE
> Task :speech:extractReleaseAnnotations FROM-CACHE
> Task :speech:mergeReleaseConsumerProguardFiles
> Task :speech:checkReleaseAarMetadata
> Task :mediagen:checkReleaseAarMetadata
> Task :mediagen:extractDeepLinksForAarRelease FROM-CACHE
> Task :speech:mergeReleaseJavaResource
> Task :mediagen:extractReleaseAnnotations FROM-CACHE
> Task :document:mergeReleaseJavaResource
> Task :mediagen:mergeReleaseConsumerProguardFiles
> Task :speech:syncReleaseLibJars FROM-CACHE
> Task :document:syncReleaseLibJars FROM-CACHE
> Task :document:bundleReleaseLocalLintAar
> Task :speech:bundleReleaseLocalLintAar
> Task :mediagen:mergeReleaseJavaResource

> Task :web:buildWebUi
[33mapp/components/ui/select.tsx (1:0): Error when using sourcemap for reporting an error: Can't resolve original location of error.[39m

> Task :mediagen:syncReleaseLibJars FROM-CACHE
> Task :mediagen:bundleReleaseLocalLintAar
> Task :material3:checkReleaseAarMetadata
> Task :material3:extractDeepLinksForAarRelease FROM-CACHE
> Task :material3:mergeReleaseConsumerProguardFiles
> Task :material3:extractReleaseAnnotations FROM-CACHE
> Task :ui:extractDeepLinksForAarRelease FROM-CACHE
> Task :material3:mergeReleaseJavaResource
> Task :ui:extractReleaseAnnotations FROM-CACHE
> Task :material3:syncReleaseLibJars FROM-CACHE
> Task :ui:mergeReleaseConsumerProguardFiles
> Task :material3:bundleReleaseLocalLintAar
> Task :ui:mergeReleaseJavaResource
> Task :ui:checkReleaseAarMetadata
> Task :workspace:checkReleaseAarMetadata
> Task :workspace:extractDeepLinksForAarRelease FROM-CACHE
> Task :ui:syncReleaseLibJars FROM-CACHE
> Task :workspace:mergeReleaseConsumerProguardFiles
> Task :workspace:extractReleaseAnnotations FROM-CACHE
> Task :ui:bundleReleaseLocalLintAar
> Task :terminal:checkReleaseAarMetadata
> Task :workspace:mergeReleaseJavaResource
> Task :terminal:extractDeepLinksForAarRelease FROM-CACHE
> Task :terminal:mergeReleaseConsumerProguardFiles
> Task :workspace:syncReleaseLibJars FROM-CACHE
> Task :terminal:extractReleaseAnnotations FROM-CACHE
> Task :terminal:mergeReleaseJavaResource
> Task :workspace:bundleReleaseLocalLintAar
> Task :oauth:checkReleaseAarMetadata
> Task :terminal:syncReleaseLibJars FROM-CACHE
> Task :oauth:extractDeepLinksForAarRelease FROM-CACHE
> Task :oauth:mergeReleaseConsumerProguardFiles
> Task :oauth:extractReleaseAnnotations FROM-CACHE
> Task :terminal:bundleReleaseLocalLintAar
> Task :searchmob:checkReleaseAarMetadata
> Task :oauth:mergeReleaseJavaResource
> Task :searchmob:extractDeepLinksForAarRelease FROM-CACHE
> Task :oauth:syncReleaseLibJars FROM-CACHE
> Task :searchmob:extractReleaseAnnotations FROM-CACHE
> Task :searchmob:mergeReleaseConsumerProguardFiles
> Task :oauth:bundleReleaseLocalLintAar
> Task :ai:writeReleaseLintModelMetadata
> Task :searchmob:mergeReleaseJavaResource
> Task :common:lintVitalAnalyzeRelease FROM-CACHE
> Task :document:lintVitalAnalyzeRelease FROM-CACHE
> Task :searchmob:syncReleaseLibJars FROM-CACHE
> Task :document:writeReleaseLintModelMetadata
> Task :material3:lintVitalAnalyzeRelease FROM-CACHE
> Task :material3:writeReleaseLintModelMetadata
> Task :mediagen:lintVitalAnalyzeRelease FROM-CACHE
> Task :searchmob:bundleReleaseLocalLintAar
> Task :mediagen:writeReleaseLintModelMetadata
> Task :oauth:lintVitalAnalyzeRelease FROM-CACHE
> Task :oauth:writeReleaseLintModelMetadata
> Task :search:writeReleaseLintModelMetadata
> Task :searchmob:writeReleaseLintModelMetadata
> Task :searchmob:lintVitalAnalyzeRelease FROM-CACHE
> Task :search:lintVitalAnalyzeRelease FROM-CACHE
> Task :speech:writeReleaseLintModelMetadata
> Task :speech:lintVitalAnalyzeRelease FROM-CACHE
> Task :terminal:lintVitalAnalyzeRelease FROM-CACHE
> Task :terminal:writeReleaseLintModelMetadata
> Task :ui:writeReleaseLintModelMetadata
> Task :workspace:lintVitalAnalyzeRelease FROM-CACHE
> Task :workspace:writeReleaseLintModelMetadata
> Task :ui:lintVitalAnalyzeRelease FROM-CACHE
> Task :common:generateReleaseLintVitalModel
> Task :document:generateReleaseLintVitalModel
> Task :mediagen:generateReleaseLintVitalModel
> Task :material3:generateReleaseLintVitalModel
> Task :searchmob:generateReleaseLintVitalModel
> Task :oauth:generateReleaseLintVitalModel
> Task :terminal:generateReleaseLintVitalModel
> Task :search:generateReleaseLintVitalModel
> Task :speech:generateReleaseLintVitalModel
> Task :workspace:generateReleaseLintVitalModel
> Task :app:validateSigningGithubRelease
> Task :ui:generateReleaseLintVitalModel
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
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_SansSerif-Italic-C3H0VqGB.woff2     [39m[1m[2m   12.03 kB[22m[1m[22m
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
(!) Some chunks are larger than 500 kB after minification. Consider:
- Using dynamic import() to code-split the application
- Use build.rollupOptions.output.manualChunks to improve chunking: https://rollupjs.org/configuration-options/#output-manualchunks
- Adjust chunk size limit for this warning via build.chunkSizeWarningLimit.[39m
[2mbuild/client/[22m[2massets/[22m[36mentry.client-ykuVUMf8.js                  [39m[1m[2m  186.73 kB[22m[1m[22m[2m │ gzip:  59.03 kB[22m
[2mbuild/client/[22m[2massets/[22m[36mmermaid-GHXKKRXX-DQIe4T0l.js              [39m[1m[33m1,357.73 kB[39m[22m[2m │ gzip: 414.62 kB[22m
[32m✓ built in 12.43s[39m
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
[32m✓ built in 682ms[39m
📦 Starting build output copy...
   Source: ./build/client
   Target: ../web/src/main/resources/static
🧹 Cleaned target directory
✅ Build output copied successfully!

> Task :web:preBuild
> Task :web:preReleaseBuild
> Task :web:javaPreCompileRelease FROM-CACHE
> Task :web:generateReleaseResources FROM-CACHE
> Task :web:mergeReleaseJniLibFolders
> Task :web:processReleaseNavigationResources FROM-CACHE
> Task :web:mergeReleaseNativeLibs NO-SOURCE
> Task :web:extractReleaseSupportedLocales FROM-CACHE
> Task :web:copyReleaseJniLibsProjectOnly
> Task :web:packageReleaseResources FROM-CACHE
> Task :app:generateGithubReleaseLocaleConfig FROM-CACHE
> Task :web:parseReleaseLocalResources FROM-CACHE
> Task :web:generateReleaseRFile FROM-CACHE
> Task :web:compileReleaseKotlin FROM-CACHE
> Task :web:compileReleaseJavaWithJavac NO-SOURCE
> Task :web:mergeReleaseGeneratedProguardFiles
> Task :web:exportReleaseConsumerProguardFiles
> Task :web:bundleLibCompileToJarRelease
> Task :web:prepareReleaseArtProfile
> Task :app:processGithubReleaseNavigationResources FROM-CACHE
> Task :web:writeReleaseAarMetadata
> Task :app:checkGithubReleaseAarMetadata
> Task :app:compileGithubReleaseNavigationResources FROM-CACHE
> Task :app:mergeGithubReleaseArtProfile
> Task :web:extractDeepLinksRelease FROM-CACHE
> Task :web:processReleaseManifest FROM-CACHE
> Task :app:mergeGithubReleaseNativeLibs
> Task :app:packageGithubReleaseResources
> Task :app:processGithubReleaseMainManifest
> Task :app:processGithubReleaseManifest
> Task :app:processGithubReleaseManifestForPackage
> Task :web:mapReleaseSourceSetPaths
> Task :web:compileReleaseLibraryResources FROM-CACHE
> Task :web:bundleLibRuntimeToJarRelease
> Task :web:processReleaseJavaRes
> Task :web:mergeReleaseAssets
> Task :app:parseGithubReleaseLocalResources
> Task :app:generateGithubReleaseRFile FROM-CACHE
> Task :app:stripGithubReleaseDebugSymbols
> Task :app:mergeGithubReleaseAssets
> Task :app:compressGithubReleaseAssets FROM-CACHE
> Task :web:createFullJarRelease
> Task :web:extractProguardFiles
> Task :web:generateReleaseLintModel
> Task :app:extractGithubReleaseNativeSymbolTables FROM-CACHE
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
> Task :app:mergeGithubReleaseComposeMapping FROM-CACHE
> Task :app:convertShrunkResourcesToBinaryGithubRelease
> Task :app:optimizeGithubReleaseResources
> Task :app:compileGithubReleaseArtProfile
> Task :app:uploadCrashlyticsMappingFileGithubRelease
> Task :app:packageGithubRelease
> Task :app:assembleGithubRelease
> Task :app:createGithubReleaseApkListingFileRedirect

BUILD SUCCESSFUL in 10m 10s
552 actionable tasks: 342 executed, 210 from cache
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
> Task :workspace:preBuild UP-TO-DATE
> Task :workspace:preDebugBuild UP-TO-DATE
> Task :ai:preBuild UP-TO-DATE
> Task :common:preBuild UP-TO-DATE
> Task :workspace:preDebugUnitTestBuild UP-TO-DATE
> Task :workspace:processDebugNavigationResources FROM-CACHE
> Task :ai:preDebugBuild UP-TO-DATE
> Task :workspace:generateDebugResources FROM-CACHE
> Task :workspace:javaPreCompileDebug FROM-CACHE
> Task :workspace:javaPreCompileDebugUnitTest FROM-CACHE
> Task :ai:processDebugNavigationResources FROM-CACHE
> Task :common:preDebugBuild UP-TO-DATE
> Task :ai:generateDebugResources FROM-CACHE
> Task :ai:generateDebugBuildConfig
> Task :common:processDebugNavigationResources FROM-CACHE
> Task :common:generateDebugResources FROM-CACHE
> Task :common:javaPreCompileDebug FROM-CACHE
> Task :workspace:packageDebugResources FROM-CACHE
> Task :ai:javaPreCompileDebug FROM-CACHE
> Task :ai:preDebugUnitTestBuild UP-TO-DATE
> Task :workspace:parseDebugLocalResources FROM-CACHE
> Task :ai:packageDebugResources
> Task :ai:javaPreCompileDebugUnitTest FROM-CACHE
> Task :app:preGithubDebugBuild UP-TO-DATE
> Task :workspace:generateDebugRFile FROM-CACHE
> Task :ai:parseDebugLocalResources FROM-CACHE
> Task :common:packageDebugResources
> Task :app:generateGithubDebugBuildConfig
> Task :ai:generateDebugRFile FROM-CACHE
> Task :common:parseDebugLocalResources FROM-CACHE
> Task :ai:extractDebugSupportedLocales FROM-CACHE
> Task :workspace:generateDebugUnitTestStubRFile FROM-CACHE
> Task :common:generateDebugRFile FROM-CACHE
> Task :app:injectCrashlyticsMappingFileIdGithubDebug
> Task :workspace:compileDebugKotlin FROM-CACHE
> Task :workspace:compileDebugJavaWithJavac NO-SOURCE
> Task :app:injectCrashlyticsVersionControlInfoGithubDebug
> Task :workspace:processDebugJavaRes
> Task :workspace:bundleLibCompileToJarDebug
> Task :workspace:bundleLibRuntimeToJarDebug
> Task :app:processGithubDebugGoogleServices FAILED
> Task :workspace:compileDebugUnitTestKotlin FROM-CACHE
> Task :ai:generateDebugUnitTestStubRFile
> Task :common:compileDebugKotlin

FAILURE: Build failed with an exception.

* What went wrong:
Execution failed for task ':app:processGithubDebugGoogleServices' (registered by plugin 'com.android.internal.application').
> No matching client found for package name 'dev.aistack.debug' in /home/runner/work/ai-stack/ai-stack/rikkahub/app/google-services.json

* Try:
> Run with --info or --debug option to get more log output.
> Run with --scan to get full insights from a Build Scan (powered by Develocity).
> Get more help at https://help.gradle.org.

* Exception is:
org.gradle.api.tasks.TaskExecutionException: Execution failed for task ':app:processGithubDebugGoogleServices' (registered by plugin 'com.android.internal.application').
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
	at org.gradle.execution.plan.DefaultPlanExecutor.process(DefaultPlanExecutor.java:111)
	at org.gradle.execution.taskgraph.DefaultTaskExecutionGraph.executeWithServices(DefaultTaskExecutionGraph.java:146)
	at org.gradle.execution.taskgraph.DefaultTaskExecutionGraph.execute(DefaultTaskExecutionGraph.java:131)
	at org.gradle.execution.SelectedTaskExecutionAction.execute(SelectedTaskExecutionAction.java:35)
	at org.gradle.execution.BuildOperationFiringBuildWorkerExecutor$ExecuteTasks.call(BuildOperationFiringBuildWorkerExecutor.java:54)
	at org.gradle.execution.BuildOperationFiringBuildWorkerExecutor$ExecuteTasks.call(BuildOperationFiringBuildWorkerExecutor.java:43)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:210)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:205)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.call(DefaultBuildOperationRunner.java:54)
	at org.gradle.execution.BuildOperationFiringBuildWorkerExecutor.execute(BuildOperationFiringBuildWorkerExecutor.java:40)
	at org.gradle.internal.build.DefaultBuildLifecycleController.lambda$executeTasks$11(DefaultBuildLifecycleController.java:323)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:304)
	at org.gradle.internal.model.StateTransitionController.lambda$tryTransition$9(StateTransitionController.java:215)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:45)
	at org.gradle.internal.model.StateTransitionController.tryTransition(StateTransitionController.java:215)
	at org.gradle.internal.build.DefaultBuildLifecycleController.executeTasks(DefaultBuildLifecycleController.java:314)
	at org.gradle.internal.build.DefaultBuildWorkGraphController$DefaultBuildWorkGraph.runWork(DefaultBuildWorkGraphController.java:220)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$runAndReleaseLocks$0(DefaultWorkerLeaseService.java:300)
	at org.gradle.internal.work.ResourceLockStatistics$1.measure(ResourceLockStatistics.java:43)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAndReleaseLocks(DefaultWorkerLeaseService.java:298)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocksAcquired(DefaultWorkerLeaseService.java:294)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocks(DefaultWorkerLeaseService.java:286)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAsWorkerThread(DefaultWorkerLeaseService.java:130)
	at org.gradle.composite.internal.DefaultBuildController.doRun(DefaultBuildController.java:182)
	at org.gradle.composite.internal.DefaultBuildController$BuildOpRunnable.lambda$run$0(DefaultBuildController.java:199)
	at org.gradle.internal.operations.CurrentBuildOperationRef.with(CurrentBuildOperationRef.java:84)
	at org.gradle.composite.internal.DefaultBuildController$BuildOpRunnable.run(DefaultBuildController.java:199)
	at org.gradle.internal.concurrent.ExecutorPolicy$CatchAndRecordFailures.onExecute(ExecutorPolicy.java:64)
	at org.gradle.internal.concurrent.AbstractManagedExecutor$1.run(AbstractManagedExecutor.java:47)
Caused by: org.gradle.api.GradleException: No matching client found for package name 'dev.aistack.debug' in /home/runner/work/ai-stack/ai-stack/rikkahub/app/google-services.json
	at com.google.gms.googleservices.GoogleServicesTask.action(GoogleServicesTask.kt:121)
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
	at org.gradle.internal.execution.steps.SkipEmptyMutableWorkStep.executeMutable(SkipEmptyMutableWorkStep.java:85)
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
	... 61 more


BUILD FAILED in 11s
38 actionable tasks: 12 executed, 22 from cache, 4 up-to-date
Configuration cache entry stored.
```

## warnings

```
Every 'w:' line of the build logs (assemble, tests), one per line; a line present in both logs (the same source compiled twice) is printed once.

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
dispatch tag aistack-build-645 deleted
```

