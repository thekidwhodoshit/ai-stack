# aistack

- run: 52987396926, attempt 1
- at: 2026-12-31T15:14:20Z
- commit: 366743009fe60ae0fe4421cb116bd62bc786c773
- result: failure

## resolve

```
upstream base:   3.5.1
upstream newest: 3.5.1
version code: 745
version name: 3.5.1-745
release tag:  aistack/745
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
> Task :workspace:bundleLibRuntimeToJarRelease
> Task :workspace:createFullJarRelease
> Task :workspace:mergeReleaseConsumerProguardFiles
> Task :workspace:mergeReleaseJavaResource
> Task :workspace:generateReleaseLintModel
> Task :workspace:syncReleaseLibJars
> Task :workspace:bundleReleaseLocalLintAar
> Task :workspace:generateReleaseLintVitalModel
> Task :oauth:lintVitalAnalyzeRelease
> Task :workspace:lintVitalAnalyzeRelease
> Task :app:kspGithubReleaseKotlin
> Task :app:compileGithubReleaseKotlin
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/MemoryConsolidator.kt:371:35 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/MemoryConsolidator.kt:375:40 'fun LocalDateTime.toInstant(timeZone: TimeZone, youShallNotPass: OverloadMarker = ...): Instant' is deprecated. Explicitly pass a TransitionHandler to `toInstant` calls.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/MemoryConsolidator.kt:388:35 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/MemoryConsolidator.kt:390:38 'fun LocalDateTime.toInstant(timeZone: TimeZone, youShallNotPass: OverloadMarker = ...): Instant' is deprecated. Explicitly pass a TransitionHandler to `toInstant` calls.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/TemplateTransformer.kt:26:33 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/TemplateTransformer.kt:31:47 'fun LocalDateTime.toInstant(timeZone: TimeZone, youShallNotPass: OverloadMarker = ...): Instant' is deprecated. Explicitly pass a TransitionHandler to `toInstant` calls.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/ThinkTagTransformer.kt:68:39 'fun LocalDateTime.toInstant(timeZone: TimeZone, youShallNotPass: OverloadMarker = ...): Instant' is deprecated. Explicitly pass a TransitionHandler to `toInstant` calls.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/ThinkTagTransformer.kt:68:69 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/TimeReminderTransformer.kt:35:23 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/TimeReminderTransformer.kt:41:49 'fun LocalDateTime.toInstant(timeZone: TimeZone, youShallNotPass: OverloadMarker = ...): Instant' is deprecated. Explicitly pass a TransitionHandler to `toInstant` calls.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/TimeReminderTransformer.kt:47:54 'fun LocalDateTime.toInstant(timeZone: TimeZone, youShallNotPass: OverloadMarker = ...): Instant' is deprecated. Explicitly pass a TransitionHandler to `toInstant` calls.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/files/DocumentReader.kt:83:9 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/files/DocumentReader.kt:91:49 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/importer/ChatboxImporter.kt:697:81 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/importer/DeepSeekImporter.kt:169:59 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/components/ai/WorkspaceSelectSheet.kt:174:5 'fun ListItem(headlineContent: ComposableFunction0<Unit>, modifier: Modifier = ..., overlineContent: ComposableFunction0<Unit>? = ..., supportingContent: ComposableFunction0<Unit>? = ..., leadingContent: ComposableFunction0<Unit>? = ..., trailingContent: ComposableFunction0<Unit>? = ..., colors: ListItemColors = ..., tonalElevation: Dp = ..., shadowElevation: Dp = ...): Unit' is deprecated. Use the overload where `headlineContent` is now a trailing `content` lambda.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/components/richtext/HighlightCodeBlock.kt:409:77 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/components/richtext/Markdown.kt:414:81 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/debug/DebugVM.kt:122:77 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/debug/DebugVM.kt:128:77 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/debug/DebugVM.kt:152:37 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/debug/DebugVM.kt:185:37 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/extensions/workspace/WorkspaceDetailPage.kt:333:41 Unused return value of 'runCatching'. It was coerced to 'Unit' due to a functional parameter type.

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
Lint found 32 errors. First failure:
/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-ar/strings.xml:2147: Error: "workspace_detail_chroot" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot">تشغيل Chroot (تجريبي)</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~


> Task :app:lintVitalGithubRelease FAILED
/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-ar/strings.xml:2147: Error: "workspace_detail_chroot" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot">تشغيل Chroot (تجريبي)</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-de/strings.xml:2147: Error: "workspace_detail_chroot" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot">Chroot-Runner (experimentell)</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-th/strings.xml:2147: Error: "workspace_detail_chroot" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot">การรันแบบ Chroot (ทดลอง)</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-zh-rTW/strings.xml:2147: Error: "workspace_detail_chroot" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot">Chroot 執行（實驗性）</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-ar/strings.xml:2148: Error: "workspace_detail_chroot_desc" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot_desc">شغّل الصدفة والطرفية داخل سجن chroot بدل PRoot. يتطلب root وRootfs.</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-de/strings.xml:2148: Error: "workspace_detail_chroot_desc" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot_desc">Shell und Terminal in einem Chroot-Gefängnis statt PRoot ausführen. Benötigt Root und Rootfs.</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-th/strings.xml:2148: Error: "workspace_detail_chroot_desc" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot_desc">รันเชลล์และเทอร์มินัลในคุก chroot แทน PRoot ต้องมี root และ Rootfs</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-zh-rTW/strings.xml:2148: Error: "workspace_detail_chroot_desc" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot_desc">改在 chroot 沙箱中執行 shell 與終端機，不再走 PRoot。需要 root 與 Rootfs。</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-ja/strings.xml:2149: Error: "workspace_detail_chroot" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot">Chroot 実行（実験的）</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-ko-rKR/strings.xml:2149: Error: "workspace_detail_chroot" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot">Chroot 실행 (실험적)</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-ru/strings.xml:2149: Error: "workspace_detail_chroot" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot">Chroot-запуск (экспериментально)</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-zh/strings.xml:2149: Error: "workspace_detail_chroot" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot">Chroot 执行（实验性）</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-ar/strings.xml:2149: Error: "workspace_detail_chroot_fallback" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot_fallback">العودة إلى PRoot</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-de/strings.xml:2149: Error: "workspace_detail_chroot_fallback" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot_fallback">Auf PRoot zurückfallen</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-th/strings.xml:2149: Error: "workspace_detail_chroot_fallback" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot_fallback">ถอยกลับไปใช้ PRoot</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-zh-rTW/strings.xml:2149: Error: "workspace_detail_chroot_fallback" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot_fallback">回落到 PRoot</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-ja/strings.xml:2150: Error: "workspace_detail_chroot_desc" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot_desc">シェルとターミナルを PRoot ではなく chroot ジェイルで実行します。root と Rootfs が必要です。</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-ko-rKR/strings.xml:2150: Error: "workspace_detail_chroot_desc" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot_desc">셸과 터미널을 PRoot 대신 chroot 감옥에서 실행합니다. root와 Rootfs가 필요합니다.</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-ru/strings.xml:2150: Error: "workspace_detail_chroot_desc" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot_desc">Запускать оболочку и терминал в chroot-тюрьме вместо PRoot. Нужны root и Rootfs.</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-zh/strings.xml:2150: Error: "workspace_detail_chroot_desc" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot_desc">改在 chroot 沙箱中运行 shell 与终端，不再走 PRoot。需要 root 与 Rootfs。</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-ar/strings.xml:2150: Error: "workspace_detail_chroot_fallback_desc" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot_fallback_desc">العودة إلى PRoot إذا تعذّر بدء chroot.</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-de/strings.xml:2150: Error: "workspace_detail_chroot_fallback_desc" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot_fallback_desc">Bei Chroot-Fehlern auf PRoot zurückfallen.</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-th/strings.xml:2150: Error: "workspace_detail_chroot_fallback_desc" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot_fallback_desc">ใช้ PRoot แทนเมื่อ chroot เริ่มไม่ได้</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-zh-rTW/strings.xml:2150: Error: "workspace_detail_chroot_fallback_desc" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot_fallback_desc">chroot 無法啟動時改用 PRoot。</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-ja/strings.xml:2151: Error: "workspace_detail_chroot_fallback" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot_fallback">PRoot にフォールバック</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-ko-rKR/strings.xml:2151: Error: "workspace_detail_chroot_fallback" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot_fallback">PRoot로 폴백</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-ru/strings.xml:2151: Error: "workspace_detail_chroot_fallback" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot_fallback">Откат к PRoot</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-zh/strings.xml:2151: Error: "workspace_detail_chroot_fallback" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot_fallback">回落到 PRoot</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-ja/strings.xml:2152: Error: "workspace_detail_chroot_fallback_desc" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot_fallback_desc">chroot を起動できない場合は PRoot にフォールバックします。</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-ko-rKR/strings.xml:2152: Error: "workspace_detail_chroot_fallback_desc" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot_fallback_desc">chroot를 시작할 수 없으면 PRoot로 대체합니다.</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-ru/strings.xml:2152: Error: "workspace_detail_chroot_fallback_desc" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot_fallback_desc">Переходить на PRoot, если chroot не запускается.</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-zh/strings.xml:2152: Error: "workspace_detail_chroot_fallback_desc" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot_fallback_desc">chroot 无法启动时改用 PRoot。</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

   Explanation for issues of type "ExtraTranslation":
   If a string appears in a specific language translation file, but there is
   no corresponding string in the default locale, then this string is probably
   unused. (It's technically possible that your application is only intended
   to run in a specific locale, but it's still a good idea to provide a
   fallback.)

   Note that these strings can lead to crashes if the string is looked up on
   any locale not providing a translation, so it's important to clean them
   up.

32 errors


> Task :app:mergeGithubReleaseComposeMapping
> Task :app:uploadCrashlyticsMappingFileGithubRelease

[Incubating] Problems report is available at: file:///home/runner/work/ai-stack/ai-stack/rikkahub/build/reports/problems/problems-report.html

FAILURE: Build failed with an exception.

* What went wrong:
Execution failed for task ':app:lintVitalGithubRelease' (registered by plugin 'com.android.internal.application').
> Lint found fatal errors while assembling a release target.
  
  Fix the issues identified by lint, or create a baseline to see only new errors.
  To create a baseline, run `gradlew updateLintBaseline` after adding the following to the module's build.gradle file:
  ```
  android {
      lint {
          baseline = file("lint-baseline.xml")
      }
  }
  ```
  For more details, see https://developer.android.com/studio/write/lint#snapshot
  
  Lint found 32 errors. First failure:
  
  /home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-ar/strings.xml:2147: Error: "workspace_detail_chroot" is translated here but not found in default locale [ExtraTranslation]
    <string name="workspace_detail_chroot">تشغيل Chroot (تجريبي)</string>
            ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  
  The full lint text report is located at:
    /home/runner/work/ai-stack/ai-stack/rikkahub/app/build/intermediates/lint_vital_intermediate_text_report/githubRelease/lintVitalReportGithubRelease/lint-results-githubRelease.txt

* Try:
> Run with --info or --debug option to get more log output.
> Run with --scan to get full insights from a Build Scan (powered by Develocity).
> Get more help at https://help.gradle.org.

* Exception is:
org.gradle.api.tasks.TaskExecutionException: Execution failed for task ':app:lintVitalGithubRelease' (registered by plugin 'com.android.internal.application').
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
Caused by: java.lang.RuntimeException: Lint found fatal errors while assembling a release target.

Fix the issues identified by lint, or create a baseline to see only new errors.
To create a baseline, run `gradlew updateLintBaseline` after adding the following to the module's build.gradle file:
```
android {
    lint {
        baseline = file("lint-baseline.xml")
    }
}
```
For more details, see https://developer.android.com/studio/write/lint#snapshot

Lint found 32 errors. First failure:

/home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/res/values-ar/strings.xml:2147: Error: "workspace_detail_chroot" is translated here but not found in default locale [ExtraTranslation]
  <string name="workspace_detail_chroot">تشغيل Chroot (تجريبي)</string>
          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

The full lint text report is located at:
  /home/runner/work/ai-stack/ai-stack/rikkahub/app/build/intermediates/lint_vital_intermediate_text_report/githubRelease/lintVitalReportGithubRelease/lint-results-githubRelease.txt
	at com.android.build.gradle.internal.lint.AndroidLintWorkAction$Companion.maybeThrowException(AndroidLintWorkAction.kt:232)
	at com.android.build.gradle.internal.lint.AndroidLintTextOutputTask.doTaskAction(AndroidLintTextOutputTask.kt:113)
	at com.android.build.gradle.internal.tasks.NonIncrementalTask$taskAction$$inlined$recordTaskAction$1.invoke(BaseTask.kt:72)
	at com.android.build.gradle.internal.tasks.Blocks.recordSpan(Blocks.java:51)
	at com.android.build.gradle.internal.tasks.NonIncrementalTask.taskAction(NonIncrementalTask.kt:71)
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


BUILD FAILED in 6m 45s
547 actionable tasks: 350 executed, 197 from cache
Configuration cache entry stored.
```

## tests

```
(no output: the step did not run)
```

## warnings

```
Every 'w:' line of the build logs (assemble, tests), one per line; a line present in both logs (the same source compiled twice) is printed once.

(tests.log missing: the step did not run)
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/workspace/src/main/java/me/rerere/workspace/sandbox/E2bEnvd.kt:200:52 Unused return value of 'runCatching'. It was coerced to 'Unit' due to a functional parameter type.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/workspace/src/main/java/me/rerere/workspace/sandbox/E2bEnvd.kt:204:13 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/workspace/src/main/java/me/rerere/workspace/sandbox/E2bEnvd.kt:314:95 Expression is unused.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/workspace/src/main/java/me/rerere/workspace/sandbox/SandboxShell.kt:143:13 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/workspace/src/main/java/me/rerere/workspace/sandbox/SandboxShell.kt:144:13 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/workspace/src/main/java/me/rerere/workspace/sandbox/SandboxShell.kt:162:9 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/MemoryConsolidator.kt:371:35 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/MemoryConsolidator.kt:375:40 'fun LocalDateTime.toInstant(timeZone: TimeZone, youShallNotPass: OverloadMarker = ...): Instant' is deprecated. Explicitly pass a TransitionHandler to `toInstant` calls.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/MemoryConsolidator.kt:388:35 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/MemoryConsolidator.kt:390:38 'fun LocalDateTime.toInstant(timeZone: TimeZone, youShallNotPass: OverloadMarker = ...): Instant' is deprecated. Explicitly pass a TransitionHandler to `toInstant` calls.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/TemplateTransformer.kt:26:33 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/TemplateTransformer.kt:31:47 'fun LocalDateTime.toInstant(timeZone: TimeZone, youShallNotPass: OverloadMarker = ...): Instant' is deprecated. Explicitly pass a TransitionHandler to `toInstant` calls.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/ThinkTagTransformer.kt:68:39 'fun LocalDateTime.toInstant(timeZone: TimeZone, youShallNotPass: OverloadMarker = ...): Instant' is deprecated. Explicitly pass a TransitionHandler to `toInstant` calls.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/ThinkTagTransformer.kt:68:69 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/TimeReminderTransformer.kt:35:23 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/TimeReminderTransformer.kt:41:49 'fun LocalDateTime.toInstant(timeZone: TimeZone, youShallNotPass: OverloadMarker = ...): Instant' is deprecated. Explicitly pass a TransitionHandler to `toInstant` calls.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/ai/transformers/TimeReminderTransformer.kt:47:54 'fun LocalDateTime.toInstant(timeZone: TimeZone, youShallNotPass: OverloadMarker = ...): Instant' is deprecated. Explicitly pass a TransitionHandler to `toInstant` calls.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/files/DocumentReader.kt:83:9 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/files/DocumentReader.kt:91:49 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/importer/ChatboxImporter.kt:697:81 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/importer/DeepSeekImporter.kt:169:59 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/components/ai/WorkspaceSelectSheet.kt:174:5 'fun ListItem(headlineContent: ComposableFunction0<Unit>, modifier: Modifier = ..., overlineContent: ComposableFunction0<Unit>? = ..., supportingContent: ComposableFunction0<Unit>? = ..., leadingContent: ComposableFunction0<Unit>? = ..., trailingContent: ComposableFunction0<Unit>? = ..., colors: ListItemColors = ..., tonalElevation: Dp = ..., shadowElevation: Dp = ...): Unit' is deprecated. Use the overload where `headlineContent` is now a trailing `content` lambda.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/components/richtext/HighlightCodeBlock.kt:409:77 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/components/richtext/Markdown.kt:414:81 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/debug/DebugVM.kt:122:77 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/debug/DebugVM.kt:128:77 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/debug/DebugVM.kt:152:37 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/debug/DebugVM.kt:185:37 'fun currentSystemDefault(): TimeZone' is deprecated. Use TimeZoneContext.System.currentTimeZone instead.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/extensions/workspace/WorkspaceDetailPage.kt:333:41 Unused return value of 'runCatching'. It was coerced to 'Unit' due to a functional parameter type.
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
dispatch tag aistack-build-745 deleted
```

