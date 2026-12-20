# aistack

- run: 50638201192, attempt 1
- at: 2026-12-20T14:44:26Z
- commit: 4e852a8254b2eedcd2940b178c222b83e8dfff28
- result: success

## resolve

```
upstream base:   3.4.0
upstream newest: 3.4.0
version code: 528
version name: 3.4.0-528
release tag:  aistack/528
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
> Task :search:mapReleaseSourceSetPaths
> Task :search:compileReleaseLibraryResources FROM-CACHE
> Task :oauth:compileReleaseLibraryResources FROM-CACHE
> Task :searchmob:mapReleaseSourceSetPaths
> Task :speech:mapReleaseSourceSetPaths
> Task :searchmob:compileReleaseLibraryResources FROM-CACHE
> Task :speech:compileReleaseLibraryResources FROM-CACHE
> Task :terminal:mapReleaseSourceSetPaths
> Task :ui:mapReleaseSourceSetPaths
> Task :terminal:compileReleaseLibraryResources FROM-CACHE
> Task :workspace:mapReleaseSourceSetPaths
> Task :ui:compileReleaseLibraryResources FROM-CACHE
> Task :workspace:compileReleaseLibraryResources FROM-CACHE
> Task :document:bundleLibRuntimeToJarRelease
> Task :common:bundleLibRuntimeToJarRelease
> Task :material3:bundleLibRuntimeToJarRelease
> Task :mediagen:bundleLibRuntimeToJarRelease
> Task :oauth:bundleLibRuntimeToJarRelease
> Task :searchmob:bundleLibRuntimeToJarRelease
> Task :terminal:bundleLibRuntimeToJarRelease
> Task :speech:bundleLibRuntimeToJarRelease
> Task :ui:bundleLibRuntimeToJarRelease
> Task :workspace:bundleLibRuntimeToJarRelease
> Task :app:extractProguardFiles
> Task :common:processReleaseJavaRes
> Task :material3:processReleaseJavaRes
> Task :document:processReleaseJavaRes
> Task :mediagen:processReleaseJavaRes
> Task :oauth:processReleaseJavaRes
> Task :searchmob:processReleaseJavaRes
> Task :terminal:processReleaseJavaRes NO-SOURCE
> Task :speech:processReleaseJavaRes
> Task :ui:processReleaseJavaRes
> Task :workspace:processReleaseJavaRes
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
> Task :app:mergeGithubReleaseStartupProfile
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
> Task :workspace:generateReleaseAssets UP-TO-DATE
> Task :searchmob:mergeReleaseAssets
> Task :workspace:mergeReleaseAssets
> Task :ai:extractProguardFiles
> Task :common:createFullJarRelease
> Task :common:extractProguardFiles
> Task :common:prepareLintJarForPublish
> Task :common:checkReleaseAarMetadata
> Task :common:extractDeepLinksForAarRelease FROM-CACHE
> Task :common:extractReleaseAnnotations FROM-CACHE
> Task :common:mergeReleaseConsumerProguardFiles
> Task :common:generateReleaseLintModel
> Task :common:mergeReleaseJavaResource
> Task :common:writeReleaseLintModelMetadata
> Task :ai:prepareLintJarForPublish
> Task :common:syncReleaseLibJars FROM-CACHE
> Task :document:createFullJarRelease
> Task :document:extractProguardFiles
> Task :common:bundleReleaseLocalLintAar
> Task :document:generateReleaseLintModel
> Task :document:prepareLintJarForPublish
> Task :material3:extractProguardFiles
> Task :material3:createFullJarRelease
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
> Task :material3:generateReleaseLintModel
> Task :searchmob:prepareLintJarForPublish
> Task :search:prepareLintJarForPublish
> Task :searchmob:generateReleaseLintModel
> Task :speech:createFullJarRelease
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
> Task :web:prepareLintJarForPublish
> Task :workspace:createFullJarRelease
> Task :workspace:extractProguardFiles
> Task :workspace:generateReleaseLintModel
> Task :workspace:prepareLintJarForPublish
> Task :search:checkReleaseAarMetadata
> Task :search:extractDeepLinksForAarRelease FROM-CACHE
> Task :ai:checkReleaseAarMetadata
> Task :ai:extractDeepLinksForAarRelease FROM-CACHE
> Task :ui:generateReleaseLintModel
> Task :document:checkReleaseAarMetadata
> Task :document:extractDeepLinksForAarRelease FROM-CACHE
> Task :document:extractReleaseAnnotations FROM-CACHE
> Task :ai:extractReleaseAnnotations
> Task :document:mergeReleaseConsumerProguardFiles
> Task :speech:checkReleaseAarMetadata
> Task :speech:extractDeepLinksForAarRelease FROM-CACHE
> Task :document:mergeReleaseJavaResource
> Task :speech:extractReleaseAnnotations FROM-CACHE
> Task :document:syncReleaseLibJars FROM-CACHE
> Task :speech:mergeReleaseConsumerProguardFiles
> Task :document:bundleReleaseLocalLintAar
> Task :speech:mergeReleaseJavaResource
> Task :speech:syncReleaseLibJars FROM-CACHE
> Task :mediagen:checkReleaseAarMetadata
> Task :speech:bundleReleaseLocalLintAar
> Task :mediagen:extractDeepLinksForAarRelease FROM-CACHE
> Task :mediagen:extractReleaseAnnotations FROM-CACHE
> Task :mediagen:mergeReleaseConsumerProguardFiles
> Task :material3:checkReleaseAarMetadata
> Task :material3:extractDeepLinksForAarRelease FROM-CACHE
> Task :mediagen:mergeReleaseJavaResource
> Task :mediagen:syncReleaseLibJars FROM-CACHE
> Task :material3:extractReleaseAnnotations FROM-CACHE
> Task :material3:mergeReleaseConsumerProguardFiles
> Task :mediagen:bundleReleaseLocalLintAar
> Task :material3:mergeReleaseJavaResource
> Task :material3:syncReleaseLibJars FROM-CACHE
> Task :material3:bundleReleaseLocalLintAar
> Task :ui:extractDeepLinksForAarRelease FROM-CACHE
> Task :ui:extractReleaseAnnotations FROM-CACHE
> Task :ui:mergeReleaseConsumerProguardFiles
> Task :ui:checkReleaseAarMetadata
> Task :ui:mergeReleaseJavaResource
> Task :workspace:checkReleaseAarMetadata
> Task :ui:syncReleaseLibJars FROM-CACHE
> Task :workspace:extractDeepLinksForAarRelease FROM-CACHE
> Task :ui:bundleReleaseLocalLintAar
> Task :workspace:extractReleaseAnnotations FROM-CACHE
> Task :workspace:mergeReleaseConsumerProguardFiles
> Task :workspace:mergeReleaseJavaResource
> Task :terminal:checkReleaseAarMetadata
> Task :terminal:extractDeepLinksForAarRelease FROM-CACHE
> Task :workspace:syncReleaseLibJars FROM-CACHE
> Task :terminal:extractReleaseAnnotations FROM-CACHE
> Task :terminal:mergeReleaseConsumerProguardFiles
> Task :workspace:bundleReleaseLocalLintAar
> Task :terminal:mergeReleaseJavaResource
> Task :terminal:syncReleaseLibJars FROM-CACHE
> Task :oauth:checkReleaseAarMetadata
> Task :oauth:extractDeepLinksForAarRelease FROM-CACHE
> Task :terminal:bundleReleaseLocalLintAar
> Task :oauth:mergeReleaseConsumerProguardFiles
> Task :oauth:extractReleaseAnnotations FROM-CACHE
> Task :searchmob:checkReleaseAarMetadata
> Task :searchmob:extractDeepLinksForAarRelease FROM-CACHE
> Task :oauth:mergeReleaseJavaResource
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
> Task :document:writeReleaseLintModelMetadata
> Task :material3:writeReleaseLintModelMetadata
> Task :material3:lintVitalAnalyzeRelease FROM-CACHE
> Task :mediagen:writeReleaseLintModelMetadata
> Task :mediagen:lintVitalAnalyzeRelease FROM-CACHE
> Task :oauth:writeReleaseLintModelMetadata
> Task :searchmob:writeReleaseLintModelMetadata
> Task :oauth:lintVitalAnalyzeRelease FROM-CACHE
> Task :search:writeReleaseLintModelMetadata
> Task :searchmob:lintVitalAnalyzeRelease FROM-CACHE
> Task :speech:writeReleaseLintModelMetadata
> Task :speech:lintVitalAnalyzeRelease FROM-CACHE
> Task :terminal:writeReleaseLintModelMetadata
> Task :terminal:lintVitalAnalyzeRelease FROM-CACHE
> Task :ui:writeReleaseLintModelMetadata
> Task :ui:lintVitalAnalyzeRelease FROM-CACHE
> Task :workspace:writeReleaseLintModelMetadata
> Task :workspace:lintVitalAnalyzeRelease FROM-CACHE
> Task :common:generateReleaseLintVitalModel
> Task :document:generateReleaseLintVitalModel
> Task :material3:generateReleaseLintVitalModel
> Task :mediagen:generateReleaseLintVitalModel
> Task :searchmob:generateReleaseLintVitalModel
> Task :oauth:generateReleaseLintVitalModel
> Task :terminal:generateReleaseLintVitalModel
> Task :speech:generateReleaseLintVitalModel
> Task :ui:generateReleaseLintVitalModel
> Task :workspace:generateReleaseLintVitalModel
> Task :app:validateSigningGithubRelease
> Task :app:writeGithubReleaseAppMetadata
> Task :app:writeGithubReleaseSigningConfigVersions
> Task :app:collectGithubReleaseDependencies
> Task :app:sdkGithubReleaseDependencyData

> Task :web:buildWebUi
[32m✓[39m 2468 modules transformed.
rendering chunks...
computing gzip size...
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Size4-Regular-Dl5lxZxV.woff2        [39m[1m[2m    4.93 kB[22m[1m[22m
[33m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Size2-Regular-Dy4dx90m.woff2        [39m[1m[2m    5.21 kB[22m[1m[22m
(!) Some chunks are larger than 500 kB after minification. Consider:
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Size1-Regular-mCD8mA8B.woff2        [39m[1m[2m    5.47 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Caligraphic-Regular-Di6jR-x-.woff2  [39m[1m[2m    6.91 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Caligraphic-Bold-Dq_IR9rO.woff2     [39m[1m[2m    6.91 kB[22m[1m[22m
- Using dynamic import() to code-split the application
- Use build.rollupOptions.output.manualChunks to improve chunking: https://rollupjs.org/configuration-options/#output-manualchunks
- Adjust chunk size limit for this warning via build.chunkSizeWarningLimit.[39m
[2mbuild/client/[22m[32m.vite/manifest.json                              [39m[1m[2m    8.95 kB[22m[1m[22m[2m │ gzip:   1.17 kB[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Script-Regular-D3wIWfF6.woff2       [39m[1m[2m    9.64 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_SansSerif-Regular-DDBCnlJ7.woff2    [39m[1m[2m   10.34 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Fraktur-Regular-CTYiF6lA.woff2      [39m[1m[2m   11.32 kB[22m[1m[22m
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
[2mbuild/client/[22m[2massets/[22m[35mroot-C6ST7jYf.css                         [39m[1m[2m  116.59 kB[22m[1m[22m[2m │ gzip:  18.38 kB[22m
[2mbuild/client/[22m[2massets/[22m[36mhome-DqnL44kG.js                          [39m[1m[2m    0.15 kB[22m[1m[22m[2m │ gzip:   0.14 kB[22m
[2mbuild/client/[22m[2massets/[22m[36mc._id-DqnL44kG.js                         [39m[1m[2m    0.15 kB[22m[1m[22m[2m │ gzip:   0.14 kB[22m
[2mbuild/client/[22m[2massets/[22m[36mhighlighted-body-OFNGDK62-CazFneXM.js     [39m[1m[2m    0.51 kB[22m[1m[22m[2m │ gzip:   0.35 kB[22m
[2mbuild/client/[22m[2massets/[22m[36mroot-DA0kPhXp.js                          [39m[1m[2m   18.97 kB[22m[1m[22m[2m │ gzip:   6.39 kB[22m
[2mbuild/client/[22m[2massets/[22m[36mindex-DA3N0fFE.js                         [39m[1m[2m  127.36 kB[22m[1m[22m[2m │ gzip:  42.81 kB[22m
[2mbuild/client/[22m[2massets/[22m[36minput-91se3s8T.js                         [39m[1m[2m  174.80 kB[22m[1m[22m[2m │ gzip:  56.00 kB[22m
[2mbuild/client/[22m[2massets/[22m[36mentry.client-ykuVUMf8.js                  [39m[1m[2m  186.73 kB[22m[1m[22m[2m │ gzip:  59.03 kB[22m
[2mbuild/client/[22m[2massets/[22m[36mmermaid-GHXKKRXX-euOzniLJ.js              [39m[1m[33m1,354.06 kB[39m[22m[2m │ gzip: 413.62 kB[22m
[32m✓ built in 14.09s[39m
[36mvite v7.3.3 [32mbuilding ssr environment for production...[36m[39m
transforming...
[33mapp/components/ui/sonner.tsx (1:0): Error when using sourcemap for reporting an error: Can't resolve original location of error.[39m
[32m✓[39m 32 modules transformed.
rendering chunks...
[2mbuild/server/[22m[32m.vite/manifest.json               [39m[1m[2m  0.23 kB[22m[1m[22m
[2mbuild/server/[22m[2massets/[22m[35mserver-build-C6ST7jYf.css  [39m[1m[2m116.59 kB[22m[1m[22m
[2mbuild/server/[22m[36mindex.js                          [39m[1m[2m 60.43 kB[22m[1m[22m

[32m✓[39m 1 asset cleaned from React Router server build.
[2mbuild/server/assets/server-build-C6ST7jYf.css[22m

SPA Mode: Generated [1mbuild/client/index.html[22m
Removing the server build in [32m/home/runner/work/ai-stack/ai-stack/rikkahub/web-ui/build/server[39m due to ssr:false
[32m✓ built in 824ms[39m
📦 Starting build output copy...
   Source: ./build/client
   Target: ../web/src/main/resources/static
🧹 Cleaned target directory
✅ Build output copied successfully!

> Task :web:preBuild
> Task :web:preReleaseBuild
> Task :web:generateReleaseResources FROM-CACHE
> Task :web:mergeReleaseJniLibFolders
> Task :web:processReleaseNavigationResources FROM-CACHE
> Task :web:mergeReleaseNativeLibs NO-SOURCE
> Task :web:packageReleaseResources FROM-CACHE
> Task :web:copyReleaseJniLibsProjectOnly
> Task :web:javaPreCompileRelease FROM-CACHE
> Task :web:parseReleaseLocalResources FROM-CACHE
> Task :web:extractReleaseSupportedLocales FROM-CACHE
> Task :web:generateReleaseRFile FROM-CACHE
> Task :app:generateGithubReleaseLocaleConfig FROM-CACHE
> Task :web:compileReleaseKotlin FROM-CACHE
> Task :web:compileReleaseJavaWithJavac NO-SOURCE
> Task :web:mergeReleaseGeneratedProguardFiles
> Task :web:exportReleaseConsumerProguardFiles
> Task :app:processGithubReleaseNavigationResources
> Task :web:bundleLibCompileToJarRelease
> Task :web:prepareReleaseArtProfile
> Task :app:mergeGithubReleaseArtProfile
> Task :web:writeReleaseAarMetadata
> Task :app:checkGithubReleaseAarMetadata
> Task :app:compileGithubReleaseNavigationResources FROM-CACHE
> Task :app:packageGithubReleaseResources
> Task :app:parseGithubReleaseLocalResources
> Task :app:mergeGithubReleaseNativeLibs
> Task :app:generateGithubReleaseRFile
> Task :web:extractDeepLinksRelease FROM-CACHE
> Task :web:processReleaseManifest FROM-CACHE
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
> Task :ai:compileReleaseKotlin
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/provider/providers/litert/LitertLocalProvider.kt:134:66 Unused return value of 'runCatching'. It was coerced to 'Unit' due to a functional parameter type.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/provider/providers/litert/LitertModelStore.kt:71:29 Unused return value of 'runCatching'.

> Task :ai:processReleaseJavaRes
> Task :ai:mergeReleaseJavaResource
> Task :ai:compileReleaseJavaWithJavac
> Task :ai:mergeReleaseGeneratedProguardFiles
> Task :ai:exportReleaseConsumerProguardFiles
> Task :ai:bundleLibCompileToJarRelease
> Task :ai:bundleLibRuntimeToJarRelease
> Task :ai:generateReleaseLintVitalModel
> Task :ai:generateReleaseLintModel
> Task :ai:createFullJarRelease
> Task :ai:mergeReleaseConsumerProguardFiles
> Task :search:extractReleaseAnnotations
> Task :ai:syncReleaseLibJars
> Task :ai:bundleReleaseLocalLintAar
> Task :search:compileReleaseKotlin
> Task :search:compileReleaseJavaWithJavac NO-SOURCE
> Task :search:mergeReleaseGeneratedProguardFiles
> Task :search:exportReleaseConsumerProguardFiles
> Task :search:processReleaseJavaRes
> Task :search:bundleLibRuntimeToJarRelease
> Task :search:bundleLibCompileToJarRelease
> Task :search:createFullJarRelease
> Task :search:mergeReleaseConsumerProguardFiles
> Task :search:mergeReleaseJavaResource
> Task :search:generateReleaseLintModel
> Task :search:syncReleaseLibJars FROM-CACHE
> Task :search:bundleReleaseLocalLintAar
> Task :search:generateReleaseLintVitalModel
> Task :search:lintVitalAnalyzeRelease
> Task :ai:lintVitalAnalyzeRelease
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
> Task :app:convertShrunkResourcesToBinaryGithubRelease
> Task :app:optimizeGithubReleaseResources
> Task :app:mergeGithubReleaseComposeMapping
> Task :app:compileGithubReleaseArtProfile
> Task :app:uploadCrashlyticsMappingFileGithubRelease
> Task :app:packageGithubRelease
> Task :app:assembleGithubRelease
> Task :app:createGithubReleaseApkListingFileRedirect

[Incubating] Problems report is available at: file:///home/runner/work/ai-stack/ai-stack/rikkahub/build/reports/problems/problems-report.html

BUILD SUCCESSFUL in 7m 42s
552 actionable tasks: 354 executed, 198 from cache
Configuration cache entry stored.
```

## warnings

```
Every 'w:' line of the assemble log, one per line.

w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/provider/providers/litert/LitertLocalProvider.kt:134:66 Unused return value of 'runCatching'. It was coerced to 'Unit' due to a functional parameter type.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/ai/src/main/java/me/rerere/ai/provider/providers/litert/LitertModelStore.kt:71:29 Unused return value of 'runCatching'.
```

## schemas

```
no new Room schemas; main already has every exported version
```

## publish

```
https://github.com/thekidwhodoshit/ai-stack/releases/tag/aistack/528
```

