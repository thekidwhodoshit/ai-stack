# aistack

- run: 49115397259, attempt 1
- at: 2026-12-13T13:31:23Z
- upstream tag: 3.4.0
- result: failure

## resolve

```
upstream tag: 3.4.0
upstream commit: 077924ae2cb4057fb8821e741bf5beb6970af5de
patch id:    p067d0fce
release tag: aistack/3.4.0-p067d0fce
```

## patch

```
registered upstream/app/src/main/java/me/rerere/rikkahub/data/ai/tools/ChatToolFactory.kt
repackaged upstream/app/build.gradle.kts
captured upstream/ai/src/main/java/me/rerere/ai/provider/providers/openai/ChatCompletionsAPI.kt
labelled upstream/app/src/main/AndroidManifest.xml
settings upstream/app/src/main/java/me/rerere/rikkahub/data/model/Assistant.kt
subagent library upstream/app/src/main/java/me/rerere/rikkahub/data/datastore/Settings.kt
subagent fields upstream/app/src/main/java/me/rerere/rikkahub/data/datastore/SettingsFields.kt
subagent keys upstream/app/src/main/java/me/rerere/rikkahub/data/datastore/PreferencesStore.kt
detail entry upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/assistant/detail/AssistantDetailPage.kt
settings row upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/setting/SettingPage.kt
applock settings upstream/app/src/main/java/me/rerere/rikkahub/data/datastore/Settings.kt
applocked upstream/app/src/main/java/me/rerere/rikkahub/RouteActivity.kt
applock ui upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/setting/SettingPreferencesGeneralPage.kt
patches applied:
 .../providers/openai/ChatCompletionsAPI.kt         | 10 +++-
 ai/src/main/java/me/rerere/ai/util/RequestLog.kt   | 31 +++++++++++
 app/build.gradle.kts                               |  4 +-
 app/src/main/AndroidManifest.xml                   |  4 +-
 .../main/java/me/rerere/rikkahub/RouteActivity.kt  | 60 ++++++++++++++++++++++
 .../rikkahub/data/ai/tools/ChatToolFactory.kt      | 27 ++++++++++
 .../rikkahub/data/datastore/PreferencesStore.kt    | 10 ++++
 .../me/rerere/rikkahub/data/datastore/Settings.kt  |  7 +++
 .../rikkahub/data/datastore/SettingsFields.kt      | 10 ++++
 .../me/rerere/rikkahub/data/model/Assistant.kt     | 38 ++++++++++++++
 .../pages/assistant/detail/AssistantDetailPage.kt  |  7 +++
 .../rikkahub/ui/pages/setting/SettingPage.kt       |  7 +++
 .../pages/setting/SettingPreferencesGeneralPage.kt | 32 ++++++++++++
 13 files changed, 244 insertions(+), 3 deletions(-)
```

## signing

```
signing key restored
```

## gservices

```
placeholder written; package_name must match the patched applicationId (dev.aistack) or the google-services plugin fails
```

## assemble

```
> Task :web:generateReleaseLintModel
> Task :web:prepareLintJarForPublish
> Task :workspace:createFullJarRelease
> Task :workspace:extractProguardFiles
> Task :workspace:generateReleaseLintModel
> Task :workspace:prepareLintJarForPublish
> Task :ui:generateReleaseLintModel
> Task :search:extractDeepLinksForAarRelease
> Task :search:checkReleaseAarMetadata
> Task :ai:extractDeepLinksForAarRelease
> Task :ai:checkReleaseAarMetadata
> Task :web:checkReleaseAarMetadata
> Task :web:extractDeepLinksForAarRelease
> Task :web:extractReleaseAnnotations
> Task :ai:extractReleaseAnnotations
> Task :web:mergeReleaseConsumerProguardFiles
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
> Task :web:mergeReleaseJavaResource
> Task :web:syncReleaseLibJars
> Task :web:bundleReleaseLocalLintAar
> Task :ai:processReleaseJavaRes
> Task :ai:mergeReleaseJavaResource
> Task :speech:syncReleaseLibJars
> Task :mediagen:checkReleaseAarMetadata
> Task :mediagen:extractDeepLinksForAarRelease
> Task :speech:bundleReleaseLocalLintAar
> Task :mediagen:extractReleaseAnnotations
> Task :mediagen:mergeReleaseConsumerProguardFiles
> Task :mediagen:mergeReleaseJavaResource
> Task :material3:checkReleaseAarMetadata
> Task :material3:extractDeepLinksForAarRelease
> Task :material3:extractReleaseAnnotations
> Task :material3:mergeReleaseConsumerProguardFiles
> Task :material3:mergeReleaseJavaResource
> Task :mediagen:syncReleaseLibJars
> Task :mediagen:bundleReleaseLocalLintAar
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
> Task :workspace:syncReleaseLibJars
> Task :workspace:bundleReleaseLocalLintAar
> Task :terminal:checkReleaseAarMetadata
> Task :terminal:extractDeepLinksForAarRelease
> Task :terminal:extractReleaseAnnotations
> Task :ui:syncReleaseLibJars
> Task :terminal:mergeReleaseConsumerProguardFiles
> Task :ui:bundleReleaseLocalLintAar
> Task :terminal:mergeReleaseJavaResource
> Task :terminal:syncReleaseLibJars
> Task :terminal:bundleReleaseLocalLintAar
> Task :ai:compileReleaseJavaWithJavac
> Task :ai:mergeReleaseGeneratedProguardFiles
> Task :ai:exportReleaseConsumerProguardFiles
> Task :ai:bundleLibCompileToJarRelease
> Task :ai:bundleLibRuntimeToJarRelease
> Task :ai:generateReleaseLintVitalModel
> Task :ai:createFullJarRelease
> Task :ai:generateReleaseLintModel
> Task :search:extractReleaseAnnotations
> Task :ai:mergeReleaseConsumerProguardFiles
> Task :ai:syncReleaseLibJars
> Task :ai:bundleReleaseLocalLintAar
> Task :oauth:checkReleaseAarMetadata
> Task :oauth:extractDeepLinksForAarRelease
> Task :oauth:extractReleaseAnnotations
> Task :oauth:mergeReleaseConsumerProguardFiles
> Task :oauth:mergeReleaseJavaResource
> Task :oauth:syncReleaseLibJars
> Task :oauth:bundleReleaseLocalLintAar
> Task :ai:writeReleaseLintModelMetadata
> Task :app:mergeGithubReleaseResources
> Task :app:processGithubReleaseResources

> Task :search:compileReleaseKotlin
w: file:///home/runner/work/ai-stack/ai-stack/upstream/search/src/main/java/me/rerere/search/GrokSearchService.kt:136:74 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/search/src/main/java/me/rerere/search/LinkUpService.kt:107:74 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/search/src/main/java/me/rerere/search/LinkUpService.kt:151:74 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/search/src/main/java/me/rerere/search/MetasoSearchService.kt:76:44 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/search/src/main/java/me/rerere/search/MetasoSearchService.kt:97:46 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/search/src/main/java/me/rerere/search/PerplexitySearchService.kt:117:74 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/search/src/main/java/me/rerere/search/RikkaHubSearchService.kt:85:74 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/search/src/main/java/me/rerere/search/SearXNGService.kt:114:46 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/search/src/main/java/me/rerere/search/ZhipuSearchService.kt:75:44 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.
w: file:///home/runner/work/ai-stack/ai-stack/upstream/search/src/main/java/me/rerere/search/ZhipuSearchService.kt:95:38 Unnecessary safe call on a receiver of non-null type 'ResponseBody'.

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
> Task :ai:lintVitalAnalyzeRelease
> Task :material3:lintVitalAnalyzeRelease
> Task :mediagen:writeReleaseLintModelMetadata
> Task :mediagen:lintVitalAnalyzeRelease
> Task :oauth:writeReleaseLintModelMetadata
> Task :oauth:lintVitalAnalyzeRelease
> Task :search:writeReleaseLintModelMetadata
> Task :speech:writeReleaseLintModelMetadata
> Task :terminal:lintVitalAnalyzeRelease
> Task :terminal:writeReleaseLintModelMetadata
> Task :search:lintVitalAnalyzeRelease
> Task :ui:writeReleaseLintModelMetadata
> Task :web:lintVitalAnalyzeRelease
> Task :web:writeReleaseLintModelMetadata
> Task :app:kspGithubReleaseKotlin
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
e: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/data/datastore/SettingsFields.kt:141:44 Unresolved reference 'subAgentEnabled'.
e: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/data/datastore/SettingsFields.kt:141:68 No parameter with name 'subAgentEnabled' found.
e: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/data/datastore/SettingsFields.kt:142:39 Unresolved reference 'subAgentIds'.
e: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/data/datastore/SettingsFields.kt:142:59 No parameter with name 'subAgentIds' found.
e: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/data/datastore/SettingsFields.kt:143:45 Unresolved reference 'subAgentRestrictToProfiles'.
e: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/data/datastore/SettingsFields.kt:143:80 No parameter with name 'subAgentRestrictToProfiles' found.
e: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/subagents/SubAgentsPage.kt:103:21 Unresolved reference 'IconButton'.
e: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/subagents/SubAgentsPage.kt:106:25 Unresolved reference 'Icon'.
e: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/subagents/SubAgentsPage.kt:139:17 Unresolved reference 'CardGroup'.
e: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/subagents/SubAgentsPage.kt:140:21 Unresolved reference 'formItem'.
e: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/subagents/SubAgentsPage.kt:141:25 @Composable invocations can only happen from the context of a @Composable function
e: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/subagents/SubAgentsPage.kt:149:21 Unresolved reference 'formItem'.
e: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/subagents/SubAgentsPage.kt:150:25 @Composable invocations can only happen from the context of a @Composable function
e: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/subagents/SubAgentsPage.kt:155:21 Unresolved reference 'formItem'.
e: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/subagents/SubAgentsPage.kt:156:25 @Composable invocations can only happen from the context of a @Composable function
e: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/subagents/SubAgentsPage.kt:163:21 Unresolved reference 'formItem'.
e: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/subagents/SubAgentsPage.kt:164:43 @Composable invocations can only happen from the context of a @Composable function
e: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/subagents/SubAgentsPage.kt:167:25 @Composable invocations can only happen from the context of a @Composable function
e: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/subagents/SubAgentsPage.kt:176:47 Unresolved reference 'KeyboardOptions'.
e: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/subagents/SubAgentsPage.kt:181:21 Unresolved reference 'formItem'.
e: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/subagents/SubAgentsPage.kt:182:25 @Composable invocations can only happen from the context of a @Composable function
e: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/subagents/SubAgentsPage.kt:198:21 Unresolved reference 'formItem'.
e: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/subagents/SubAgentsPage.kt:202:43 @Composable invocations can only happen from the context of a @Composable function
e: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/subagents/SubAgentsPage.kt:205:25 @Composable invocations can only happen from the context of a @Composable function
e: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/subagents/SubAgentsPage.kt:210:25 @Composable invocations can only happen from the context of a @Composable function
e: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/subagents/SubAgentsPage.kt:217:21 Candidate 'fun CardGroupScope.switchItem(checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = ..., enabled: Boolean = ..., supportingContent: ComposableFunction0<Unit>? = ..., leadingContent: ComposableFunction0<Unit>? = ..., headlineContent: ComposableFunction0<Unit>): Unit' is inapplicable because of a receiver type mismatch. Actual receiver type is 'ColumnScope'.
e: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/subagents/SubAgentsPage.kt:227:17 Unresolved reference 'CardGroup'.
e: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/subagents/SubAgentsPage.kt:227:37 @Composable invocations can only happen from the context of a @Composable function
e: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/subagents/SubAgentsPage.kt:228:21 Unresolved reference 'formItem'.
e: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/subagents/SubAgentsPage.kt:229:25 @Composable invocations can only happen from the context of a @Composable function
e: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/subagents/SubAgentsPage.kt:263:21 Unresolved reference 'formItem'.
e: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/subagents/SubAgentsPage.kt:264:47 @Composable invocations can only happen from the context of a @Composable function
e: file:///home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/ui/pages/subagents/SubAgentsPage.kt:289:47 Unresolved reference 'plus' for operator '+' on receiver of type 'PaddingValues'.

> Task :app:compileGithubReleaseKotlin FAILED

[Incubating] Problems report is available at: file:///home/runner/work/ai-stack/ai-stack/upstream/build/reports/problems/problems-report.html

FAILURE: Build failed with an exception.

* What went wrong:
Execution failed for task ':app:compileGithubReleaseKotlin' (registered by plugin 'com.android.internal.application').
> A failure occurred while executing org.jetbrains.kotlin.compilerRunner.btapi.BuildToolsApiCompilationWork
   > Kotlin compiler: UNRESOLVED_REFERENCE
       Kotlin compiler error
         Unresolved reference 'subAgentEnabled'.
         Location: /home/runner/work/ai-stack/ai-stack/upstream/app/src/main/java/me/rerere/rikkahub/data/datastore/SettingsFields.kt line 141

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
Caused by: org.jetbrains.kotlin.gradle.tasks.CompilationErrorException: Unresolved reference 'subAgentEnabled'.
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


BUILD FAILED in 2m 55s
497 actionable tasks: 497 executed
Configuration cache entry stored.
```

## publish

```
(no output: the step did not run)
```

