# aistack

- run: 50596735212, attempt 1
- at: 2026-12-20T07:38:39Z
- commit: 149e9dfd09c7cddab0becf4cf011fb1141830974
- result: success

## resolve

```
upstream base:   3.4.0
upstream newest: 3.4.0
version code: 505
version name: 3.4.0-505
release tag:  aistack/505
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
> Task :oauth:compileReleaseLibraryResources FROM-CACHE
> Task :mediagen:compileReleaseLibraryResources FROM-CACHE
> Task :search:compileReleaseLibraryResources FROM-CACHE
> Task :terminal:mapReleaseSourceSetPaths
> Task :searchmob:mapReleaseSourceSetPaths
> Task :speech:mapReleaseSourceSetPaths
> Task :searchmob:compileReleaseLibraryResources FROM-CACHE
> Task :terminal:compileReleaseLibraryResources FROM-CACHE
> Task :speech:compileReleaseLibraryResources FROM-CACHE
> Task :ui:mapReleaseSourceSetPaths
> Task :workspace:mapReleaseSourceSetPaths
> Task :ui:compileReleaseLibraryResources FROM-CACHE
> Task :workspace:compileReleaseLibraryResources FROM-CACHE
> Task :document:bundleLibRuntimeToJarRelease
> Task :common:bundleLibRuntimeToJarRelease
> Task :material3:bundleLibRuntimeToJarRelease
> Task :oauth:bundleLibRuntimeToJarRelease
> Task :mediagen:bundleLibRuntimeToJarRelease
> Task :search:bundleLibRuntimeToJarRelease
> Task :searchmob:bundleLibRuntimeToJarRelease
> Task :terminal:bundleLibRuntimeToJarRelease
> Task :speech:bundleLibRuntimeToJarRelease
> Task :workspace:bundleLibRuntimeToJarRelease
> Task :ui:bundleLibRuntimeToJarRelease
> Task :app:extractProguardFiles
> Task :common:processReleaseJavaRes
> Task :ai:processReleaseJavaRes
> Task :material3:processReleaseJavaRes
> Task :document:processReleaseJavaRes
> Task :mediagen:processReleaseJavaRes
> Task :oauth:processReleaseJavaRes
> Task :search:processReleaseJavaRes
> Task :terminal:processReleaseJavaRes NO-SOURCE
> Task :searchmob:processReleaseJavaRes
> Task :speech:processReleaseJavaRes
> Task :ui:processReleaseJavaRes
> Task :ai:generateReleaseAssets UP-TO-DATE
> Task :workspace:processReleaseJavaRes
> Task :app:generateGithubReleaseAssets UP-TO-DATE
> Task :common:generateReleaseAssets UP-TO-DATE
> Task :ai:mergeReleaseAssets
> Task :document:generateReleaseAssets UP-TO-DATE
> Task :common:mergeReleaseAssets
> Task :material3:generateReleaseAssets UP-TO-DATE
> Task :document:mergeReleaseAssets
> Task :mediagen:generateReleaseAssets UP-TO-DATE
> Task :material3:mergeReleaseAssets
> Task :oauth:generateReleaseAssets UP-TO-DATE
> Task :oauth:mergeReleaseAssets
> Task :search:generateReleaseAssets UP-TO-DATE
> Task :mediagen:mergeReleaseAssets
> Task :searchmob:generateReleaseAssets UP-TO-DATE
> Task :app:mergeGithubReleaseStartupProfile
> Task :speech:generateReleaseAssets UP-TO-DATE
> Task :search:mergeReleaseAssets
> Task :terminal:generateReleaseAssets UP-TO-DATE
> Task :speech:mergeReleaseAssets
> Task :ui:generateReleaseAssets UP-TO-DATE
> Task :terminal:mergeReleaseAssets
> Task :web:generateReleaseAssets UP-TO-DATE
> Task :workspace:generateReleaseAssets UP-TO-DATE
> Task :ui:mergeReleaseAssets
> Task :workspace:mergeReleaseAssets
> Task :searchmob:mergeReleaseAssets
> Task :ai:extractProguardFiles
> Task :common:createFullJarRelease
> Task :common:extractProguardFiles
> Task :common:prepareLintJarForPublish
> Task :common:extractDeepLinksForAarRelease FROM-CACHE

> Task :web:buildWebUi
[36mvite v7.3.3 [32mbuilding client environment for production...[36m[39m
transforming...
[33mapp/components/ui/sonner.tsx (1:0): Error when using sourcemap for reporting an error: Can't resolve original location of error.[39m
[33mapp/components/ui/drawer.tsx (1:0): Error when using sourcemap for reporting an error: Can't resolve original location of error.[39m
[33mapp/components/extended/conversation.tsx (1:0): Error when using sourcemap for reporting an error: Can't resolve original location of error.[39m
[33mapp/components/ui/sidebar.tsx (1:0): Error when using sourcemap for reporting an error: Can't resolve original location of error.[39m
[33mapp/components/ui/tooltip.tsx (1:0): Error when using sourcemap for reporting an error: Can't resolve original location of error.[39m
[33mapp/components/ui/sheet.tsx (1:0): Error when using sourcemap for reporting an error: Can't resolve original location of error.[39m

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
> Task :ai:lintVitalAnalyzeRelease FROM-CACHE
> Task :document:prepareLintJarForPublish
> Task :material3:createFullJarRelease
> Task :material3:extractProguardFiles
> Task :common:generateReleaseLintModel
> Task :ai:generateReleaseLintVitalModel
> Task :material3:generateReleaseLintModel
> Task :material3:prepareLintJarForPublish
> Task :mediagen:createFullJarRelease
> Task :mediagen:extractProguardFiles
> Task :ai:generateReleaseLintModel
> Task :mediagen:prepareLintJarForPublish
> Task :document:generateReleaseLintModel
> Task :oauth:extractProguardFiles
> Task :oauth:createFullJarRelease
> Task :mediagen:generateReleaseLintModel
> Task :oauth:prepareLintJarForPublish
> Task :search:createFullJarRelease
> Task :search:extractProguardFiles
> Task :searchmob:extractProguardFiles
> Task :searchmob:createFullJarRelease
> Task :searchmob:prepareLintJarForPublish
> Task :search:prepareLintJarForPublish
> Task :oauth:generateReleaseLintModel
> Task :speech:extractProguardFiles
> Task :searchmob:generateReleaseLintModel
> Task :speech:createFullJarRelease
> Task :speech:prepareLintJarForPublish
> Task :terminal:createFullJarRelease
> Task :terminal:extractProguardFiles
> Task :terminal:generateReleaseLintModel
> Task :terminal:prepareLintJarForPublish
> Task :search:generateReleaseLintModel
> Task :ui:createFullJarRelease
> Task :ui:prepareLintJarForPublish
> Task :ui:extractProguardFiles
> Task :web:prepareLintJarForPublish
> Task :workspace:createFullJarRelease
> Task :workspace:extractProguardFiles
> Task :speech:generateReleaseLintModel
> Task :workspace:generateReleaseLintModel
> Task :workspace:prepareLintJarForPublish
> Task :search:extractDeepLinksForAarRelease FROM-CACHE
> Task :search:checkReleaseAarMetadata
> Task :search:mergeReleaseConsumerProguardFiles
> Task :search:mergeReleaseJavaResource
> Task :ai:checkReleaseAarMetadata
> Task :search:extractReleaseAnnotations FROM-CACHE
> Task :ai:extractDeepLinksForAarRelease FROM-CACHE
> Task :ai:extractReleaseAnnotations FROM-CACHE
> Task :ai:mergeReleaseConsumerProguardFiles
> Task :search:syncReleaseLibJars FROM-CACHE
> Task :ai:mergeReleaseJavaResource
> Task :search:bundleReleaseLocalLintAar
> Task :ai:syncReleaseLibJars FROM-CACHE
> Task :document:checkReleaseAarMetadata
> Task :ai:bundleReleaseLocalLintAar
> Task :document:extractDeepLinksForAarRelease FROM-CACHE
> Task :document:extractReleaseAnnotations FROM-CACHE
> Task :document:mergeReleaseConsumerProguardFiles
> Task :document:mergeReleaseJavaResource
> Task :ui:generateReleaseLintModel
> Task :document:syncReleaseLibJars FROM-CACHE
> Task :speech:extractDeepLinksForAarRelease FROM-CACHE
> Task :document:bundleReleaseLocalLintAar
> Task :speech:checkReleaseAarMetadata
> Task :speech:mergeReleaseConsumerProguardFiles
> Task :speech:extractReleaseAnnotations FROM-CACHE
> Task :mediagen:extractDeepLinksForAarRelease FROM-CACHE
> Task :speech:mergeReleaseJavaResource
> Task :mediagen:checkReleaseAarMetadata
> Task :mediagen:extractReleaseAnnotations FROM-CACHE
> Task :mediagen:mergeReleaseConsumerProguardFiles
> Task :speech:syncReleaseLibJars FROM-CACHE
> Task :mediagen:mergeReleaseJavaResource
> Task :material3:checkReleaseAarMetadata
> Task :material3:extractDeepLinksForAarRelease FROM-CACHE
> Task :speech:bundleReleaseLocalLintAar
> Task :mediagen:syncReleaseLibJars FROM-CACHE
> Task :material3:extractReleaseAnnotations FROM-CACHE
> Task :mediagen:bundleReleaseLocalLintAar
> Task :material3:mergeReleaseConsumerProguardFiles
> Task :material3:mergeReleaseJavaResource
> Task :material3:syncReleaseLibJars FROM-CACHE
> Task :ui:extractDeepLinksForAarRelease FROM-CACHE
> Task :material3:bundleReleaseLocalLintAar
> Task :ui:extractReleaseAnnotations FROM-CACHE
> Task :ui:mergeReleaseConsumerProguardFiles
> Task :workspace:checkReleaseAarMetadata
> Task :ui:mergeReleaseJavaResource
> Task :workspace:extractDeepLinksForAarRelease FROM-CACHE
> Task :workspace:extractReleaseAnnotations FROM-CACHE
> Task :workspace:mergeReleaseConsumerProguardFiles
> Task :ui:checkReleaseAarMetadata
> Task :ui:syncReleaseLibJars FROM-CACHE
> Task :terminal:checkReleaseAarMetadata
> Task :ui:bundleReleaseLocalLintAar
> Task :workspace:mergeReleaseJavaResource
> Task :terminal:extractDeepLinksForAarRelease FROM-CACHE
> Task :workspace:syncReleaseLibJars FROM-CACHE
> Task :terminal:extractReleaseAnnotations FROM-CACHE
> Task :workspace:bundleReleaseLocalLintAar
> Task :terminal:mergeReleaseConsumerProguardFiles
> Task :oauth:checkReleaseAarMetadata
> Task :terminal:mergeReleaseJavaResource
> Task :oauth:extractDeepLinksForAarRelease FROM-CACHE
> Task :oauth:mergeReleaseConsumerProguardFiles
> Task :terminal:syncReleaseLibJars FROM-CACHE
> Task :oauth:extractReleaseAnnotations FROM-CACHE
> Task :searchmob:checkReleaseAarMetadata
> Task :oauth:mergeReleaseJavaResource
> Task :terminal:bundleReleaseLocalLintAar
> Task :searchmob:extractDeepLinksForAarRelease FROM-CACHE
> Task :searchmob:mergeReleaseConsumerProguardFiles
> Task :searchmob:extractReleaseAnnotations FROM-CACHE
> Task :oauth:syncReleaseLibJars FROM-CACHE
> Task :ai:writeReleaseLintModelMetadata
> Task :searchmob:mergeReleaseJavaResource
> Task :oauth:bundleReleaseLocalLintAar
> Task :common:lintVitalAnalyzeRelease FROM-CACHE
> Task :searchmob:syncReleaseLibJars FROM-CACHE
> Task :document:writeReleaseLintModelMetadata
> Task :document:lintVitalAnalyzeRelease FROM-CACHE
> Task :searchmob:bundleReleaseLocalLintAar
> Task :material3:lintVitalAnalyzeRelease FROM-CACHE
> Task :material3:writeReleaseLintModelMetadata
> Task :mediagen:writeReleaseLintModelMetadata
> Task :oauth:writeReleaseLintModelMetadata
> Task :mediagen:lintVitalAnalyzeRelease FROM-CACHE
> Task :oauth:lintVitalAnalyzeRelease FROM-CACHE
> Task :search:writeReleaseLintModelMetadata
> Task :searchmob:lintVitalAnalyzeRelease FROM-CACHE
> Task :searchmob:writeReleaseLintModelMetadata
> Task :speech:writeReleaseLintModelMetadata
> Task :speech:lintVitalAnalyzeRelease FROM-CACHE
> Task :terminal:writeReleaseLintModelMetadata
> Task :terminal:lintVitalAnalyzeRelease FROM-CACHE
> Task :search:lintVitalAnalyzeRelease FROM-CACHE
> Task :ui:writeReleaseLintModelMetadata
> Task :workspace:writeReleaseLintModelMetadata
> Task :workspace:lintVitalAnalyzeRelease FROM-CACHE
> Task :ui:lintVitalAnalyzeRelease FROM-CACHE
> Task :document:generateReleaseLintVitalModel
> Task :common:generateReleaseLintVitalModel
> Task :material3:generateReleaseLintVitalModel
> Task :oauth:generateReleaseLintVitalModel
> Task :search:generateReleaseLintVitalModel
> Task :mediagen:generateReleaseLintVitalModel
> Task :searchmob:generateReleaseLintVitalModel
> Task :terminal:generateReleaseLintVitalModel
> Task :speech:generateReleaseLintVitalModel
> Task :ui:generateReleaseLintVitalModel
> Task :app:validateSigningGithubRelease
> Task :app:writeGithubReleaseAppMetadata
> Task :workspace:generateReleaseLintVitalModel
> Task :app:writeGithubReleaseSigningConfigVersions

> Task :web:buildWebUi
[33mapp/components/ui/checkbox.tsx (1:0): Error when using sourcemap for reporting an error: Can't resolve original location of error.[39m

> Task :app:collectGithubReleaseDependencies
> Task :app:sdkGithubReleaseDependencyData

> Task :web:buildWebUi
[33mapp/components/ui/select.tsx (1:0): Error when using sourcemap for reporting an error: Can't resolve original location of error.[39m
[32m✓[39m 2468 modules transformed.
rendering chunks...
computing gzip size...
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Size4-Regular-Dl5lxZxV.woff2        [39m[1m[2m    4.93 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Size2-Regular-Dy4dx90m.woff2        [39m[1m[2m    5.21 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Size1-Regular-mCD8mA8B.woff2        [39m[1m[2m    5.47 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Caligraphic-Regular-Di6jR-x-.woff2  [39m[1m[2m    6.91 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Caligraphic-Bold-Dq_IR9rO.woff2     [39m[1m[2m    6.91 kB[22m[1m[22m
[2mbuild/client/[22m[32m.vite/manifest.json                              [39m[1m[2m    8.95 kB[22m[1m[22m[2m │ gzip:   1.17 kB[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Script-Regular-D3wIWfF6.woff2       [39m[1m[2m    9.64 kB[22m[1m[22m
[33m
(!) Some chunks are larger than 500 kB after minification. Consider:
- Using dynamic import() to code-split the application
- Use build.rollupOptions.output.manualChunks to improve chunking: https://rollupjs.org/configuration-options/#output-manualchunks
- Adjust chunk size limit for this warning via build.chunkSizeWarningLimit.[39m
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
[32m✓ built in 7.69s[39m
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
[32m✓ built in 394ms[39m
📦 Starting build output copy...
   Source: ./build/client
   Target: ../web/src/main/resources/static
🧹 Cleaned target directory
✅ Build output copied successfully!

> Task :web:preBuild
> Task :web:preReleaseBuild
> Task :web:generateReleaseResources FROM-CACHE
> Task :web:processReleaseNavigationResources FROM-CACHE
> Task :web:javaPreCompileRelease FROM-CACHE
> Task :web:mergeReleaseJniLibFolders
> Task :web:extractReleaseSupportedLocales FROM-CACHE
> Task :web:mergeReleaseNativeLibs NO-SOURCE
> Task :web:copyReleaseJniLibsProjectOnly
> Task :app:generateGithubReleaseLocaleConfig FROM-CACHE
> Task :web:packageReleaseResources FROM-CACHE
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
> Task :app:mergeGithubReleaseArtProfile
> Task :app:compileGithubReleaseNavigationResources FROM-CACHE
> Task :app:checkGithubReleaseAarMetadata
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
> Task :app:stripGithubReleaseDebugSymbols
> Task :app:parseGithubReleaseLocalResources
> Task :app:extractGithubReleaseNativeSymbolTables FROM-CACHE
> Task :app:generateGithubReleaseRFile FROM-CACHE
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
> Task :app:mergeGithubReleaseNativeDebugMetadata
> Task :web:lintVitalAnalyzeRelease FROM-CACHE
> Task :web:writeReleaseLintModelMetadata
> Task :web:generateReleaseLintVitalModel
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
> Task :app:packageGithubRelease
> Task :app:assembleGithubRelease
> Task :app:createGithubReleaseApkListingFileRedirect
> Task :app:uploadCrashlyticsMappingFileGithubRelease

BUILD SUCCESSFUL in 6m 41s
552 actionable tasks: 343 executed, 209 from cache
Configuration cache entry stored.
```

## warnings

```
Every 'w:' line of the assemble log, one per line.

(none)
```

## schemas

```
no new Room schemas; main already has every exported version
```

## publish

```
https://github.com/thekidwhodoshit/ai-stack/releases/tag/aistack/505
```

