# aistack

- run: 49249875933, attempt 1
- at: 2026-12-14T09:05:27Z
- commit: d98843bafb042b87c31a5cdd1fd994a3d4e7a18d
- result: failure

## resolve

```
version code: 212
version name: 3.4.0-d98843ba
release tag:  aistack/d98843ba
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
> Task :app:processGithubReleaseResources

> Task :search:compileReleaseKotlin
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/search/src/main/java/me/rerere/search/GrokSearchService.kt:136:74 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/search/src/main/java/me/rerere/search/LinkUpService.kt:107:74 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/search/src/main/java/me/rerere/search/LinkUpService.kt:151:74 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/search/src/main/java/me/rerere/search/MetasoSearchService.kt:76:44 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/search/src/main/java/me/rerere/search/MetasoSearchService.kt:97:46 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/search/src/main/java/me/rerere/search/PerplexitySearchService.kt:117:74 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/search/src/main/java/me/rerere/search/RikkaHubSearchService.kt:85:74 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/search/src/main/java/me/rerere/search/SearXNGService.kt:114:46 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/search/src/main/java/me/rerere/search/ZhipuSearchService.kt:75:44 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/search/src/main/java/me/rerere/search/ZhipuSearchService.kt:95:38 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.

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
> Task :oauth:lintVitalAnalyzeRelease
> Task :search:writeReleaseLintModelMetadata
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
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:116:35 Unresolved reference 'SubAgentSupport'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:252:21 An explicit type is required on a value parameter.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:255:20 Unresolved reference 'dispatchFail'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:257:20 Unresolved reference 'dispatchFail'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:266:18 Unresolved reference 'dispatchFail'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:272:36 Unresolved reference 'buildSubOnlyTools'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:273:17 Unresolved reference 'SubAgentSupport'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:282:17 Unresolved reference 'dispatchFail'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:315:37 Unresolved reference 'buildWorkspaceTools'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:317:45 Cannot infer type for value parameter 'tool'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:318:17 Unresolved reference 'not' for operator '!'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:318:23 Unresolved reference 'name'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:318:55 Unresolved reference 'not' for operator '!'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:318:61 Unresolved reference 'name'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:321:50 Unresolved reference 'it'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:322:24 Unresolved reference 'it'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:322:27 Cannot infer type for type parameter 'K'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:322:27 Cannot infer type for type parameter 'V'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:322:27 This declaration needs opt-in. Its usage must be marked with '@kotlin.ExperimentalStdlibApi' or '@OptIn(kotlin.ExperimentalStdlibApi::class)'
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:324:17 Unresolved reference 'dispatchFail'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:335:55 Unresolved reference 'it'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:335:87 Unresolved reference 'it'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:336:72 Unresolved reference 'withOutputTruncation'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:340:26 Unresolved reference 'resolveWorkerModel'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:348:278 Unresolved reference 'it'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:351:28 Unresolved reference 'SubAgentSupport'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:353:20 Unresolved reference 'childSystemPrompt'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:385:26 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:386:17 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:386:18 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:387:13 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:387:14 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:387:15 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:387:23 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:387:23 Function declaration must have a name.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:387:25 Unresolved reference 'event'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:387:31 Syntax error: Unexpected tokens (use ';' to separate expressions on the same line).
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:388:21 Unresolved reference 'event'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:389:29 Unresolved reference 'event'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:390:30 Unresolved reference 'event'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:401:34 Unresolved reference 'parkTranscript'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:402:27 Unresolved reference 'SubAgentSupport'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:406:43 Unresolved reference 'it'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:410:13 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:410:16 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:410:17 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:410:18 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:410:19 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:410:22 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:410:24 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:410:25 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:410:47 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:410:48 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:410:54 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:410:61 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:410:62 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:410:67 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:410:75 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:410:77 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:410:87 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:410:88 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:410:94 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:410:95 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:410:101 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:410:102 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:412:13 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:412:19 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:413:17 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:413:30 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:413:31 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:413:35 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:414:21 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:414:33 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:414:33 Function declaration must have a name.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:415:25 Unresolved reference 'appendLine'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:416:25 Unresolved reference 'appendLine'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:417:25 Unresolved reference 'appendLine'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:418:25 Candidate 'fun <T : Appendable> T.append(vararg value: CharSequence?): T' is inapplicable because of a receiver type mismatch. Actual receiver type is '<anonymous>'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:420:17 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:421:13 Syntax error: Expecting member declaration.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:432:1 Unresolved reference 'private'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:432:9 Cannot infer type for type parameter 'R'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:432:9 Function invocation 'suspend(...)' expected.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:432:9 'suspend' function can only be called in the form of a modifier of a lambda: suspend { ... }.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:432:9 No value passed for parameter 'block'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:432:16 Syntax error: Expecting ','.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:432:17 Mixing named and positional arguments is not allowed unless the order of the arguments matches the order of the parameters.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:432:21 Anonymous functions with names are prohibited.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:461:1 Unresolved reference 'private' on receiver of type 'List<Tool>'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:461:9 Cannot infer type for type parameter 'R'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:461:9 Function invocation 'suspend(...)' expected.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:461:9 'suspend' function can only be called in the form of a modifier of a lambda: suspend { ... }.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:461:9 No value passed for parameter 'block'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:461:16 Syntax error: Expecting ','.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:461:17 Mixing named and positional arguments is not allowed unless the order of the arguments matches the order of the parameters.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:461:21 Anonymous functions with names are prohibited.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:466:22 Unresolved reference 'SubAgentSupport'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:471:20 Cannot infer type for value parameter 'c'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:481:9 Suspend function 'suspend fun createWorkspaceTools(workspaceId: String?, workspaceRepository: WorkspaceRepository, cwd: String? = ..., conversationId: Uuid? = ..., backgroundShellManager: BackgroundShellManager? = ...): List<Tool>' can only be called from a coroutine or another suspend function.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:486:38 Unresolved reference 'SubAgentSupport'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:493:1 Unresolved reference 'private'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:493:9 Only expressions are allowed here.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:510:13 Anonymous functions with names are prohibited.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:530:20 Unresolved reference 'dispatchFail'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:534:16 Unresolved reference 'dispatchFail'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:538:17 Unresolved reference 'dispatchFail'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:544:12 Unresolved reference 'dispatchFail'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:546:9 Unresolved reference 'dispatchFail'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:563:13 Anonymous functions with names are prohibited.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:591:1 Unresolved reference 'private' on receiver of type 'String'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:591:13 Anonymous functions with names are prohibited.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:644:13 Anonymous functions with names are prohibited.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:647:34 Unresolved reference 'truncateOutput'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:650:13 Anonymous functions with names are prohibited.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:657:26 Unresolved reference 'SubAgentSupport'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:657:89 Cannot infer type for type parameter 'T'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:657:89 Candidate 'fun <T> T.apply(block: T.() -> Unit): T' is inapplicable because of a receiver type mismatch. Actual receiver type is '??? (Ambiguity: File, [java/io/File.File, java/io/File.File])'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:657:95 Cannot infer type for type parameter 'T'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:657:97 Unresolved reference 'mkdirs'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:679:13 Anonymous functions with names are prohibited.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:679:60 Type mismatch: inferred type is '??? (Unresolved name: private)', but 'Throwable' was expected.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:681:1 Unresolved reference 'private' on receiver of type 'IllegalStateException'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:681:16 Syntax error: An object expression cannot bind a name.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt:698:2 Syntax error: Expecting ')'.

> Task :app:compileGithubReleaseKotlin FAILED

[Incubating] Problems report is available at: file:///home/runner/work/ai-stack/ai-stack/rikkahub/build/reports/problems/problems-report.html

FAILURE: Build failed with an exception.

* What went wrong:
Execution failed for task ':app:compileGithubReleaseKotlin' (registered by plugin 'com.android.internal.application').
> A failure occurred while executing org.jetbrains.kotlin.compilerRunner.btapi.BuildToolsApiCompilationWork
   > Kotlin compiler: UNRESOLVED_REFERENCE
       Kotlin compiler error
         Unresolved reference 'SubAgentSupport'.
         Location: /home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/tools/SubAgentTools.kt line 116

* Try:
> Run with --info or --debug option to get more log output.
> Run with --scan to get full insights from a Build Scan (powered by Develocity).
> Get more help at https://help.gradle.org.

* Exception is:
org.gradle.api.tasks.TaskExecutionException: Execution failed for task ':app:compileGithubReleaseKotlin' (registered by plugin 'com.android.internal.application').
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
	at org.gradle.internal.concurrent.ExecutorPolicy$CatchAndRecordFailures.onExecute(ExecutorPolicy.java:64)
	at org.gradle.internal.concurrent.AbstractManagedExecutor$1.run(AbstractManagedExecutor.java:47)
Caused by: org.gradle.workers.internal.DefaultWorkerExecutor$WorkExecutionException: A failure occurred while executing org.jetbrains.kotlin.compilerRunner.btapi.BuildToolsApiCompilationWork
	at org.gradle.workers.internal.DefaultWorkerExecutor$WorkItemExecution.waitForCompletion(DefaultWorkerExecutor.java:278)
	at org.gradle.internal.work.DefaultAsyncWorkTracker.lambda$waitForItemsAndGatherFailures$2(DefaultAsyncWorkTracker.java:132)
	at org.gradle.internal.Factories$1.create(Factories.java:30)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$withoutLocksBlocking$3(DefaultWorkerLeaseService.java:410)
	at org.gradle.internal.work.ResourceLockStatistics$1.measure(ResourceLockStatistics.java:43)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withoutLocksBlocking(DefaultWorkerLeaseService.java:405)
	at org.gradle.internal.work.DefaultWorkerLeaseService.blocking(DefaultWorkerLeaseService.java:255)
	at org.gradle.internal.work.DefaultWorkerLeaseService.blocking(DefaultWorkerLeaseService.java:237)
	at org.gradle.internal.work.DefaultAsyncWorkTracker.lambda$waitForItemsAndGatherFailures$3(DefaultAsyncWorkTracker.java:128)
	at org.gradle.internal.Factories$1.create(Factories.java:30)
	at org.gradle.internal.resources.AbstractResourceLockRegistry.whileDisallowingLockChanges(AbstractResourceLockRegistry.java:50)
	at org.gradle.internal.work.DefaultWorkerLeaseService.whileDisallowingProjectLockChanges(DefaultWorkerLeaseService.java:260)
	at org.gradle.internal.work.DefaultAsyncWorkTracker.waitForItemsAndGatherFailures(DefaultAsyncWorkTracker.java:127)
	at org.gradle.internal.work.DefaultAsyncWorkTracker.waitForItemsAndGatherFailures(DefaultAsyncWorkTracker.java:93)
	at org.gradle.internal.work.DefaultAsyncWorkTracker.waitForAll(DefaultAsyncWorkTracker.java:79)
	at org.gradle.internal.work.DefaultAsyncWorkTracker.waitForCompletion(DefaultAsyncWorkTracker.java:67)
	at org.gradle.api.internal.tasks.execution.TaskExecution$3.run(TaskExecution.java:267)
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
	at org.gradle.internal.execution.steps.BuildCacheStep.lambda$execute$1(BuildCacheStep.java:76)
	at org.gradle.internal.Either$Right.fold(Either.java:176)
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
	at org.gradle.internal.execution.steps.SkipEmptyMutableWorkStep.executeMutable(SkipEmptyMutableWorkStep.java:90)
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
	... 30 more
Caused by: org.jetbrains.kotlin.gradle.tasks.CompilationErrorException: Unresolved reference 'SubAgentSupport'.
	at org.jetbrains.kotlin.gradle.plugin.diagnostics.DefaultCompilerDiagnosticsProblemsReporter.reportCompilerMessage(CompilerDiagnosticsProblemsReporter.kt:63)
	at org.jetbrains.kotlin.compilerRunner.btapi.ProblemsApiCompilerMessageRenderer.replayTo(ProblemsApiCompilerMessageRenderer.kt:88)
	at org.jetbrains.kotlin.compilerRunner.btapi.BuildToolsApiCompilationWork.execute(BuildToolsApiCompilationWork.kt:251)
	at org.gradle.workers.internal.DefaultWorkerServer.execute(DefaultWorkerServer.java:68)
	at org.gradle.workers.internal.NoIsolationWorkerFactory$1$1.create(NoIsolationWorkerFactory.java:64)
	at org.gradle.workers.internal.NoIsolationWorkerFactory$1$1.create(NoIsolationWorkerFactory.java:61)
	at org.gradle.internal.classloader.ClassLoaderUtils.executeInClassloader(ClassLoaderUtils.java:102)
	at org.gradle.workers.internal.NoIsolationWorkerFactory$1.lambda$execute$0(NoIsolationWorkerFactory.java:61)
	at org.gradle.workers.internal.AbstractWorker$1.call(AbstractWorker.java:44)
	at org.gradle.workers.internal.AbstractWorker$1.call(AbstractWorker.java:41)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:210)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:205)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.call(DefaultBuildOperationRunner.java:54)
	at org.gradle.workers.internal.AbstractWorker.executeWrappedInBuildOperation(AbstractWorker.java:41)
	at org.gradle.workers.internal.NoIsolationWorkerFactory$1.execute(NoIsolationWorkerFactory.java:58)
	at org.gradle.workers.internal.DefaultWorkerExecutor.lambda$submitWork$0(DefaultWorkerExecutor.java:174)
	at org.gradle.internal.work.DefaultConditionalExecutionQueue$ExecutionRunner.runExecution(DefaultConditionalExecutionQueue.java:191)
	at org.gradle.internal.work.DefaultConditionalExecutionQueue$ExecutionRunner.access$500(DefaultConditionalExecutionQueue.java:112)
	at org.gradle.internal.work.DefaultConditionalExecutionQueue$ExecutionRunner$1.run(DefaultConditionalExecutionQueue.java:168)
	at org.gradle.internal.Factories$1.create(Factories.java:30)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$runAndReleaseLocks$0(DefaultWorkerLeaseService.java:300)
	at org.gradle.internal.work.ResourceLockStatistics$1.measure(ResourceLockStatistics.java:43)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAndReleaseLocks(DefaultWorkerLeaseService.java:298)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocksAcquired(DefaultWorkerLeaseService.java:294)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocks(DefaultWorkerLeaseService.java:286)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAsWorkerThread(DefaultWorkerLeaseService.java:130)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAsWorkerThread(DefaultWorkerLeaseService.java:135)
	at org.gradle.internal.work.DefaultConditionalExecutionQueue$ExecutionRunner.runBatch(DefaultConditionalExecutionQueue.java:163)
	at org.gradle.internal.work.DefaultConditionalExecutionQueue$ExecutionRunner.run(DefaultConditionalExecutionQueue.java:125)
	... 2 more


BUILD FAILED in 3m
497 actionable tasks: 497 executed
Configuration cache entry stored.
```

## publish

```
(no output: the step did not run)
```

