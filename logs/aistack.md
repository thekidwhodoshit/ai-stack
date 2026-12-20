# aistack

- run: 50607289475, attempt 1
- at: 2026-12-20T09:28:36Z
- commit: e77823b152a672623754afdcd76d769d8cd01c3c
- result: failure

## resolve

```
upstream base:   3.4.0
upstream newest: 3.4.0
version code: 507
version name: 3.4.0-507
release tag:  aistack/507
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
/home/runner/work/_temp/qairt-2.53.0.261127.zip: OK
Archive:  /home/runner/work/_temp/qairt-2.53.0.261127.zip
  inflating: /home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/jniLibs-qairt/arm64-v8a/libQnnHtp.so  
  inflating: /home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/jniLibs-qairt/arm64-v8a/libQnnHtpPrepare.so  
  inflating: /home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/jniLibs-qairt/arm64-v8a/libQnnHtpV73Stub.so  
  inflating: /home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/jniLibs-qairt/arm64-v8a/libQnnIr.so  
  inflating: /home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/jniLibs-qairt/arm64-v8a/libQnnSaver.so  
  inflating: /home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/jniLibs-qairt/arm64-v8a/libQnnSystem.so  
  inflating: /home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/jniLibs-qairt/arm64-v8a/libQnnHtpV73Skel.so  
qairt 2.53.0.261127 / HTP v73 jniLibs:
total 115732
-rwxrwxrwx 1 runner runner  5124200 Nov 30 06:46 libQnnHtp.so
-rwxrwxrwx 1 runner runner 91626176 Nov 30 06:46 libQnnHtpPrepare.so
-rwxrwxrwx 1 runner runner 13813000 Nov 30 06:46 libQnnHtpV73Skel.so
-rwxrwxrwx 1 runner runner   815952 Nov 30 06:46 libQnnHtpV73Stub.so
-rwxrwxrwx 1 runner runner  1996232 Nov 30 06:46 libQnnIr.so
-rwxrwxrwx 1 runner runner   796248 Nov 30 06:46 libQnnSaver.so
-rwxrwxrwx 1 runner runner  4319192 Nov 30 06:46 libQnnSystem.so
```

## assemble

```
> Task :common:mergeReleaseNativeLibs NO-SOURCE
> Task :document:copyReleaseJniLibsProjectOnly
> Task :common:copyReleaseJniLibsProjectOnly
> Task :material3:preBuild UP-TO-DATE
> Task :material3:preReleaseBuild UP-TO-DATE
> Task :mediagen:preBuild UP-TO-DATE
> Task :mediagen:preReleaseBuild UP-TO-DATE
> Task :material3:mergeReleaseJniLibFolders
> Task :mediagen:mergeReleaseJniLibFolders
> Task :material3:mergeReleaseNativeLibs NO-SOURCE
> Task :mediagen:mergeReleaseNativeLibs NO-SOURCE
> Task :material3:copyReleaseJniLibsProjectOnly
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
> Task :ai:copyReleaseJniLibsProjectOnly
> Task :speech:preBuild UP-TO-DATE
> Task :speech:preReleaseBuild UP-TO-DATE
> Task :mediagen:copyReleaseJniLibsProjectOnly
> Task :terminal:preBuild UP-TO-DATE
> Task :terminal:preReleaseBuild UP-TO-DATE
> Task :searchmob:mergeReleaseJniLibFolders
> Task :searchmob:mergeReleaseNativeLibs NO-SOURCE
> Task :searchmob:copyReleaseJniLibsProjectOnly
> Task :speech:mergeReleaseJniLibFolders
> Task :speech:mergeReleaseNativeLibs NO-SOURCE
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
> Task :terminal:configureCMakeRelWithDebInfo[armeabi-v7a]
> Task :terminal:configureCMakeRelWithDebInfo[x86_64]
> Task :terminal:buildCMakeRelWithDebInfo[armeabi-v7a]
> Task :terminal:buildCMakeRelWithDebInfo[x86]
> Task :terminal:buildCMakeRelWithDebInfo[x86_64]
> Task :ui:preBuild UP-TO-DATE
> Task :terminal:buildCMakeRelWithDebInfo[arm64-v8a]
> Task :ui:preReleaseBuild UP-TO-DATE
> Task :workspace:preBuild UP-TO-DATE
> Task :workspace:preReleaseBuild UP-TO-DATE
> Task :ui:mergeReleaseJniLibFolders
> Task :terminal:mergeReleaseJniLibFolders
> Task :ui:mergeReleaseNativeLibs NO-SOURCE
> Task :ui:copyReleaseJniLibsProjectOnly
> Task :terminal:mergeReleaseNativeLibs
> Task :terminal:copyReleaseJniLibsProjectOnly
> Task :workspace:configureCMakeRelWithDebInfo[arm64-v8a]
> Task :workspace:configureCMakeRelWithDebInfo[armeabi-v7a]
> Task :workspace:buildCMakeRelWithDebInfo[arm64-v8a]
> Task :workspace:buildCMakeRelWithDebInfo[armeabi-v7a]
> Task :workspace:mergeReleaseJniLibFolders
> Task :workspace:configureCMakeRelWithDebInfo[x86]
> Task :ai:generateReleaseBuildConfig
> Task :ai:generateReleaseResources
> Task :workspace:buildCMakeRelWithDebInfo[x86]
> Task :ai:packageReleaseResources
> Task :ai:processReleaseNavigationResources
> Task :common:generateReleaseResources FROM-CACHE
> Task :common:packageReleaseResources
> Task :common:processReleaseNavigationResources FROM-CACHE
> Task :workspace:configureCMakeRelWithDebInfo[x86_64]
> Task :workspace:buildCMakeRelWithDebInfo[x86_64]
> Task :workspace:mergeReleaseNativeLibs
> Task :workspace:copyReleaseJniLibsProjectOnly
> Task :common:javaPreCompileRelease
> Task :ai:javaPreCompileRelease FROM-CACHE
> Task :search:generateReleaseResources
> Task :search:packageReleaseResources
> Task :search:processReleaseNavigationResources

> Task :web:buildWebUi
$ react-router build && tsx copy.ts
[36mvite v7.3.3 [32mbuilding client environment for production...[36m[39m
transforming...
[33mapp/components/ui/sonner.tsx (1:0): Error when using sourcemap for reporting an error: Can't resolve original location of error.[39m
[33mapp/components/ui/drawer.tsx (1:0): Error when using sourcemap for reporting an error: Can't resolve original location of error.[39m
[33mapp/components/ui/sidebar.tsx (1:0): Error when using sourcemap for reporting an error: Can't resolve original location of error.[39m
[33mapp/components/extended/conversation.tsx (1:0): Error when using sourcemap for reporting an error: Can't resolve original location of error.[39m
[33mapp/components/ui/tooltip.tsx (1:0): Error when using sourcemap for reporting an error: Can't resolve original location of error.[39m
[33mapp/components/ui/sheet.tsx (1:0): Error when using sourcemap for reporting an error: Can't resolve original location of error.[39m
[33mapp/components/ui/checkbox.tsx (1:0): Error when using sourcemap for reporting an error: Can't resolve original location of error.[39m
[33mapp/components/ui/select.tsx (1:0): Error when using sourcemap for reporting an error: Can't resolve original location of error.[39m

> Task :common:parseReleaseLocalResources
> Task :ai:parseReleaseLocalResources
> Task :search:parseReleaseLocalResources
> Task :search:generateReleaseRFile
> Task :common:generateReleaseRFile
> Task :ai:generateReleaseRFile
> Task :searchmob:processReleaseNavigationResources FROM-CACHE
> Task :searchmob:generateReleaseResources FROM-CACHE
> Task :searchmob:javaPreCompileRelease FROM-CACHE
> Task :search:javaPreCompileRelease FROM-CACHE
> Task :searchmob:packageReleaseResources
> Task :document:generateReleaseResources FROM-CACHE
> Task :searchmob:parseReleaseLocalResources FROM-CACHE
> Task :document:packageReleaseResources
> Task :searchmob:generateReleaseRFile
> Task :document:processReleaseNavigationResources FROM-CACHE
> Task :document:parseReleaseLocalResources FROM-CACHE
> Task :document:generateReleaseRFile

> Task :web:buildWebUi
[32m✓[39m 2468 modules transformed.
rendering chunks...
computing gzip size...
[33m
(!) Some chunks are larger than 500 kB after minification. Consider:
- Using dynamic import() to code-split the application
- Use build.rollupOptions.output.manualChunks to improve chunking: https://rollupjs.org/configuration-options/#output-manualchunks
- Adjust chunk size limit for this warning via build.chunkSizeWarningLimit.[39m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Size4-Regular-Dl5lxZxV.woff2        [39m[1m[2m    4.93 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Size2-Regular-Dy4dx90m.woff2        [39m[1m[2m    5.21 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Size1-Regular-mCD8mA8B.woff2        [39m[1m[2m    5.47 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Caligraphic-Regular-Di6jR-x-.woff2  [39m[1m[2m    6.91 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Caligraphic-Bold-Dq_IR9rO.woff2     [39m[1m[2m    6.91 kB[22m[1m[22m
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
[32m✓ built in 8.89s[39m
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
[32m✓ built in 979ms[39m
📦 Starting build output copy...
   Source: ./build/client
   Target: ../web/src/main/resources/static
🧹 Cleaned target directory
✅ Build output copied successfully!

> Task :web:preBuild
> Task :web:preReleaseBuild
> Task :web:mergeReleaseJniLibFolders
> Task :web:mergeReleaseNativeLibs NO-SOURCE
> Task :web:copyReleaseJniLibsProjectOnly
> Task :app:mergeGithubReleaseNativeLibs FAILED
> Task :common:compileReleaseKotlin
> Task :document:compileReleaseKotlin
> Task :searchmob:compileReleaseKotlin

FAILURE: Build failed with an exception.

* What went wrong:
Execution failed for task ':app:mergeGithubReleaseNativeLibs' (registered by plugin 'com.android.internal.application').
> A failure occurred while executing com.android.build.gradle.internal.tasks.MergeNativeLibsTask$MergeNativeLibsTaskWorkAction
   > 2 files found with path 'lib/arm64-v8a/libLiteRt.so' from inputs:
      - /home/runner/.gradle/caches/9.6.0/transforms/78f6a3200a22703cdb1e07a3b255fc1e/transformed/litert-2.5.0/jni/arm64-v8a/libLiteRt.so
      - /home/runner/.gradle/caches/9.6.0/transforms/1bdd524565714040b7ac51a583c40f2f/transformed/litert-ynnpack-2.5.0/jni/arm64-v8a/libLiteRt.so
     If you are using jniLibs and CMake IMPORTED targets, see
     https://developer.android.com/r/tools/jniLibs-vs-imported-targets

* Try:
> Run with --info or --debug option to get more log output.
> Run with --scan to get full insights from a Build Scan (powered by Develocity).
> Get more help at https://help.gradle.org.

* Exception is:
org.gradle.api.tasks.TaskExecutionException: Execution failed for task ':app:mergeGithubReleaseNativeLibs' (registered by plugin 'com.android.internal.application').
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
Caused by: org.gradle.workers.internal.DefaultWorkerExecutor$WorkExecutionException: A failure occurred while executing com.android.build.gradle.internal.tasks.MergeNativeLibsTask$MergeNativeLibsTaskWorkAction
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
Caused by: com.android.builder.merge.DuplicateRelativeFileException: 2 files found with path 'lib/arm64-v8a/libLiteRt.so' from inputs:
 - /home/runner/.gradle/caches/9.6.0/transforms/78f6a3200a22703cdb1e07a3b255fc1e/transformed/litert-2.5.0/jni/arm64-v8a/libLiteRt.so
 - /home/runner/.gradle/caches/9.6.0/transforms/1bdd524565714040b7ac51a583c40f2f/transformed/litert-ynnpack-2.5.0/jni/arm64-v8a/libLiteRt.so
If you are using jniLibs and CMake IMPORTED targets, see
https://developer.android.com/r/tools/jniLibs-vs-imported-targets
	at com.android.build.gradle.internal.tasks.MergeNativeLibsTaskKt.mergeJavaNativeLibs(MergeNativeLibsTask.kt:441)
	at com.android.build.gradle.internal.tasks.MergeNativeLibsTask$MergeNativeLibsTaskWorkAction.run(MergeNativeLibsTask.kt:192)
	at com.android.build.gradle.internal.profile.ProfileAwareWorkAction.execute(ProfileAwareWorkAction.kt:66)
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


BUILD FAILED in 1m 32s
84 actionable tasks: 73 executed, 11 from cache
Configuration cache entry stored.
```

## warnings

```
Every 'w:' line of the assemble log, one per line.

w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/material3/build.gradle.kts:9:20: 'fun srcDir(srcDir: Any): Any' is deprecated. Use `directories` mutable set instead.
```

## schemas

```
(no output: the step did not run)
```

## publish

```
(no output: the step did not run)
```

