# aistack

- run: 52887992315, attempt 1
- at: 2026-12-31T02:43:52Z
- commit: 047f1a91f43cb27c50978772d893d4f60ecf85c7
- result: failure

## resolve

```
upstream base:   3.5.1
upstream newest: 3.5.1
version code: 737
version name: 3.5.1-737
release tag:  aistack/737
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
> Task :workspace:compileReleaseKotlin
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/workspace/src/main/java/me/rerere/workspace/sandbox/E2bEnvd.kt:200:52 Unused return value of 'runCatching'. It was coerced to 'Unit' due to a functional parameter type.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/workspace/src/main/java/me/rerere/workspace/sandbox/E2bEnvd.kt:204:13 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/workspace/src/main/java/me/rerere/workspace/sandbox/E2bEnvd.kt:314:95 Expression is unused.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/workspace/src/main/java/me/rerere/workspace/sandbox/SandboxShell.kt:143:13 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/workspace/src/main/java/me/rerere/workspace/sandbox/SandboxShell.kt:144:13 Unused return value of 'runCatching'.
w: file:///home/runner/work/ai-stack/ai-stack/rikkahub/workspace/src/main/java/me/rerere/workspace/sandbox/SandboxShell.kt:162:9 Unused return value of 'runCatching'.

> Task :workspace:compileReleaseJavaWithJavac NO-SOURCE
> Task :workspace:mergeReleaseGeneratedProguardFiles
> Task :workspace:exportReleaseConsumerProguardFiles
> Task :workspace:processReleaseJavaRes
> Task :workspace:bundleLibCompileToJarRelease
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
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/datastore/Settings.kt:95:31 Serializer was not found for type '??? (Unresolved qualified name: BackupReminderConfig)'. To use a context serializer as the fallback, explicitly annotate type or property with '@Contextual'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/datastore/Settings.kt:95:31 Unresolved reference 'BackupReminderConfig'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/datastore/Settings.kt:95:54 Unresolved reference 'BackupReminderConfig'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/datastore/Settings.kt:235:20 Unresolved reference 'WORKSPACES'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/datastore/Settings.kt:241:15 Syntax error: Expecting ';' after the last enum entry or '}' to close enum class body.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/datastore/Settings.kt:317:1 Syntax error: Unclosed comment.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/datastore/SettingsFields.kt:194:48 Inapplicable candidate(s): val backupReminderConfig: ??? (Unresolved qualified name: BackupReminderConfig)
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupNotifier.kt:7:42 Unresolved reference 'AutoBackupDestination'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupNotifier.kt:22:22 Unresolved reference 'AutoBackupDestination'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupNotifier.kt:26:13 'when' expression must be exhaustive. Add an 'else' branch.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupNotifier.kt:27:17 Unresolved reference 'AutoBackupDestination'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupNotifier.kt:28:17 Unresolved reference 'AutoBackupDestination'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupNotifier.kt:29:17 Unresolved reference 'AutoBackupDestination'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupScheduler.kt:18:42 Unresolved reference 'AutoBackupConfig'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupScheduler.kt:42:18 Cannot infer type for type parameter 'R'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupScheduler.kt:42:48 Unresolved reference 'autoBackup'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupScheduler.kt:43:18 Cannot infer type for type parameter 'T'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupScheduler.kt:44:26 Cannot infer type for type parameter 'T'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupScheduler.kt:48:29 Unresolved reference 'AutoBackupConfig'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupScheduler.kt:50:19 Unresolved reference 'enabled'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupScheduler.kt:58:26 Unresolved reference 'intervalHours'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupScheduler.kt:75:70 Unresolved reference 'destination'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupScheduler.kt:96:31 Unresolved reference 'AutoBackupConfig'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupScheduler.kt:97:31 Unresolved reference 'intervalHours'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupScheduler.kt:98:21 Unresolved reference 'lastBackupTime'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupScheduler.kt:98:56 Unresolved reference 'lastBackupTime'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupScheduler.kt:98:71 'operator' modifier is required on 'fun <T> Comparable<T>.compareTo(other: T): Int'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupWorker.kt:8:42 Unresolved reference 'AutoBackupDestination'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupWorker.kt:36:50 Unresolved reference 'autoBackup'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupWorker.kt:41:17 Unresolved reference 'AutoBackupDestination'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupWorker.kt:58:17 Unresolved reference 'AutoBackupDestination'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupWorker.kt:75:17 Unresolved reference 'AutoBackupDestination'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupWorker.kt:85:45 Argument type mismatch: actual type is 'Any', but 'String!' was expected.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupWorker.kt:94:45 Argument type mismatch: actual type is 'Any', but 'String!' was expected.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupWorker.kt:103:73 Cannot infer type for type parameter 'K'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupWorker.kt:103:73 Cannot infer type for type parameter 'V'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupWorker.kt:103:73 This declaration needs opt-in. Its usage must be marked with '@kotlin.ExperimentalStdlibApi' or '@OptIn(kotlin.ExperimentalStdlibApi::class)'
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupWorker.kt:104:25 No parameter with name 'autoBackup' found.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupWorker.kt:104:67 Unresolved reference 'autoBackup'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupWorker.kt:104:78 Cannot infer type for type parameter 'K'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupWorker.kt:104:78 Cannot infer type for type parameter 'V'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupWorker.kt:104:78 This declaration needs opt-in. Its usage must be marked with '@kotlin.ExperimentalStdlibApi' or '@OptIn(kotlin.ExperimentalStdlibApi::class)'
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupWorker.kt:127:52 Unresolved reference 'AutoBackupDestination'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupWorker.kt:130:53 Unresolved reference 'autoBackup'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupWorker.kt:133:69 Cannot infer type for type parameter 'K'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupWorker.kt:133:69 Cannot infer type for type parameter 'V'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupWorker.kt:133:69 This declaration needs opt-in. Its usage must be marked with '@kotlin.ExperimentalStdlibApi' or '@OptIn(kotlin.ExperimentalStdlibApi::class)'
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupWorker.kt:134:21 No parameter with name 'autoBackup' found.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupWorker.kt:134:63 Unresolved reference 'autoBackup'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupWorker.kt:134:74 Cannot infer type for type parameter 'K'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupWorker.kt:134:74 Cannot infer type for type parameter 'V'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/AutoBackupWorker.kt:134:74 This declaration needs opt-in. Its usage must be marked with '@kotlin.ExperimentalStdlibApi' or '@OptIn(kotlin.ExperimentalStdlibApi::class)'
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/S3Sync.kt:104:49 Unresolved reference 'WORKSPACES'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/S3Sync.kt:111:49 Unresolved reference 'WORKSPACES'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/s3/S3Config.kt:18:20 Unresolved reference 'WORKSPACES'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/s3/S3Config.kt:49:15 Syntax error: Expecting ';' after the last enum entry or '}' to close enum class body.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/s3/S3Config.kt:55:1 Syntax error: Unclosed comment.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/webdav/WebDavSync.kt:111:53 Unresolved reference 'WORKSPACES'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/sync/webdav/WebDavSync.kt:118:53 Unresolved reference 'WORKSPACES'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/components/ui/BackupReminderCard.kt:37:24 Unresolved reference 'enabled'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/components/ui/BackupReminderCard.kt:38:46 Unresolved reference 'lastBackupTime'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/components/ui/BackupReminderCard.kt:38:62 'operator' modifier is required on 'fun String.compareTo(other: String, ignoreCase: Boolean = ...): Int'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/components/ui/BackupReminderCard.kt:38:71 Unresolved reference 'intervalDays'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/components/ui/BackupReminderCard.kt:62:49 Unresolved reference 'lastBackupTime'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/components/ui/BackupReminderCard.kt:65:69 Unresolved reference 'lastBackupTime'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/assistant/detail/AssistantDetailVM.kt:19:42 Unresolved reference 'cleanupUnusedTags'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/assistant/detail/AssistantDetailVM.kt:141:39 Unresolved reference 'cleanupUnusedTags' on receiver of type 'Settings'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/BackupVM.kt:233:70 Cannot infer type for type parameter 'K'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/BackupVM.kt:233:70 Cannot infer type for type parameter 'V'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/BackupVM.kt:233:70 This declaration needs opt-in. Its usage must be marked with '@kotlin.ExperimentalStdlibApi' or '@OptIn(kotlin.ExperimentalStdlibApi::class)'
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/BackupVM.kt:234:21 No parameter with name 'lastBackupTime' found.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ImportExportTab.kt:63:61 Unresolved reference 'autoBackup'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ImportExportTab.kt:63:88 Cannot infer type for type parameter 'T'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ImportExportTab.kt:63:88 Cannot infer type for type parameter 'R'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ImportExportTab.kt:63:97 Inapplicable candidate(s): static fun parse(p0: String!): Uri!
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ImportExportTab.kt:64:28 Cannot infer type for type parameter 'T'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ImportExportTab.kt:67:24 Cannot infer type for type parameter 'T'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ImportExportTab.kt:67:24 Cannot infer type for type parameter 'R'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ImportExportTab.kt:67:24 Candidate 'fun <T, R> T.let(block: (T) -> R): R' is inapplicable because of a receiver type mismatch. Actual receiver type is 'uninferred ??? (Unknown type for type parameter R)'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ImportExportTab.kt:67:30 Cannot infer type for type parameter 'T'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ImportExportTab.kt:85:72 Cannot infer type for type parameter 'K'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ImportExportTab.kt:85:72 Cannot infer type for type parameter 'V'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ImportExportTab.kt:85:72 This declaration needs opt-in. Its usage must be marked with '@kotlin.ExperimentalStdlibApi' or '@OptIn(kotlin.ExperimentalStdlibApi::class)'
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ImportExportTab.kt:86:25 No parameter with name 'autoBackup' found.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ImportExportTab.kt:86:66 Unresolved reference 'autoBackup'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ImportExportTab.kt:86:77 Cannot infer type for type parameter 'K'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ImportExportTab.kt:86:77 Cannot infer type for type parameter 'V'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ImportExportTab.kt:86:77 This declaration needs opt-in. Its usage must be marked with '@kotlin.ExperimentalStdlibApi' or '@OptIn(kotlin.ExperimentalStdlibApi::class)'
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ImportExportTab.kt:240:45 Unresolved reference 'WORKSPACES'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ImportExportTab.kt:269:40 Cannot infer type for type parameter 'T'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ImportExportTab.kt:269:40 Cannot infer type for type parameter 'R'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ImportExportTab.kt:269:40 Candidate 'fun <T, R> T.let(block: (T) -> R): R' is inapplicable because of a receiver type mismatch. Actual receiver type is 'uninferred ??? (Unknown type for type parameter R)'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ImportExportTab.kt:269:46 Cannot infer type for type parameter 'T'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ImportExportTab.kt:283:43 Function invocation 'first()' expected.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ImportExportTab.kt:396:88 Unresolved reference 'second'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:19:42 Unresolved reference 'AutoBackupConfig'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:20:42 Unresolved reference 'AutoBackupDestination'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:21:42 Unresolved reference 'BackupReminderConfig'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:45:30 Unresolved reference 'BackupReminderConfig'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:49:34 Unresolved reference 'AutoBackupConfig'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:50:29 Cannot infer type for type parameter 'K'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:50:29 Cannot infer type for type parameter 'V'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:50:29 This declaration needs opt-in. Its usage must be marked with '@kotlin.ExperimentalStdlibApi' or '@OptIn(kotlin.ExperimentalStdlibApi::class)'
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:50:34 No parameter with name 'autoBackup' found.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:62:34 Unresolved reference 'enabled'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:63:57 Cannot infer type for type parameter 'K'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:63:57 Cannot infer type for type parameter 'V'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:63:57 This declaration needs opt-in. Its usage must be marked with '@kotlin.ExperimentalStdlibApi' or '@OptIn(kotlin.ExperimentalStdlibApi::class)'
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:63:62 No parameter with name 'enabled' found.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:67:24 Unresolved reference 'enabled'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:72:96 Unresolved reference 'intervalDays'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:79:43 Unresolved reference 'intervalDays'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:80:58 Cannot infer type for type parameter 'K'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:80:58 Cannot infer type for type parameter 'V'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:80:58 This declaration needs opt-in. Its usage must be marked with '@kotlin.ExperimentalStdlibApi' or '@OptIn(kotlin.ExperimentalStdlibApi::class)'
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:80:63 No parameter with name 'intervalDays' found.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:89:40 Unresolved reference 'lastBackupTime'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:94:65 Unresolved reference 'lastBackupTime'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:108:34 Unresolved reference 'autoBackup'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:109:61 Unresolved reference 'autoBackup'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:109:72 Cannot infer type for type parameter 'K'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:109:72 Cannot infer type for type parameter 'V'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:109:72 This declaration needs opt-in. Its usage must be marked with '@kotlin.ExperimentalStdlibApi' or '@OptIn(kotlin.ExperimentalStdlibApi::class)'
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:113:24 Unresolved reference 'autoBackup'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:118:78 Unresolved reference 'autoBackup'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:122:21 Cannot infer type for type parameter 'T'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:123:35 Unresolved reference 'AutoBackupDestination'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:124:43 Unresolved reference 'autoBackup'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:125:36 Cannot infer type for type parameter 'T'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:125:62 Unresolved reference 'autoBackup'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:125:73 Cannot infer type for type parameter 'K'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:125:73 Cannot infer type for type parameter 'V'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:125:73 This declaration needs opt-in. Its usage must be marked with '@kotlin.ExperimentalStdlibApi' or '@OptIn(kotlin.ExperimentalStdlibApi::class)'
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:126:25 Cannot infer type for type parameter 'T'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:136:63 Unresolved reference 'autoBackup'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:140:43 Unresolved reference 'autoBackup'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:141:62 Unresolved reference 'autoBackup'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:141:73 Cannot infer type for type parameter 'K'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:141:73 Cannot infer type for type parameter 'V'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:141:73 This declaration needs opt-in. Its usage must be marked with '@kotlin.ExperimentalStdlibApi' or '@OptIn(kotlin.ExperimentalStdlibApi::class)'
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:151:75 Unresolved reference 'autoBackup'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:157:43 Unresolved reference 'autoBackup'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:158:62 Unresolved reference 'autoBackup'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:158:73 Cannot infer type for type parameter 'K'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:158:73 Cannot infer type for type parameter 'V'. Specify it explicitly.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:158:73 This declaration needs opt-in. Its usage must be marked with '@kotlin.ExperimentalStdlibApi' or '@OptIn(kotlin.ExperimentalStdlibApi::class)'
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:170:40 Unresolved reference 'autoBackup'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:175:65 Unresolved reference 'autoBackup'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:187:53 Unresolved reference 'AutoBackupDestination'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:187:83 'when' expression must be exhaustive. Add an 'else' branch.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:188:5 Unresolved reference 'AutoBackupDestination'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:189:5 Unresolved reference 'AutoBackupDestination'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/ReminderTab.kt:190:5 Unresolved reference 'AutoBackupDestination'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/S3Tab.kt:93:60 Unresolved reference 'lastBackupTime'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/S3Tab.kt:125:41 Unresolved reference 'WORKSPACES'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/WebDavTab.kt:101:60 Unresolved reference 'lastBackupTime'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/backup/tabs/WebDavTab.kt:179:45 Unresolved reference 'WORKSPACES'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/subagents/SubAgentBasicPage.kt:34:42 Unresolved reference 'cleanupUnusedTags'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/subagents/SubAgentBasicPage.kt:180:38 Unresolved reference 'cleanupUnusedTags' on receiver of type 'Settings'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/subagents/SubAgentsPage.kt:48:42 Unresolved reference 'cleanupUnusedTags'.
e: file:///home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/ui/pages/subagents/SubAgentsPage.kt:222:74 Unresolved reference 'cleanupUnusedTags' on receiver of type 'Settings'.

> Task :app:compileGithubReleaseKotlin FAILED

[Incubating] Problems report is available at: file:///home/runner/work/ai-stack/ai-stack/rikkahub/build/reports/problems/problems-report.html

FAILURE: Build failed with an exception.

* What went wrong:
Execution failed for task ':app:compileGithubReleaseKotlin' (registered by plugin 'com.android.internal.application').
> A failure occurred while executing org.jetbrains.kotlin.compilerRunner.btapi.BuildToolsApiCompilationWork
   > Kotlin compiler: SERIALIZER_NOT_FOUND
       Kotlin compiler error
         Serializer was not found for type '??? (Unresolved qualified name: BackupReminderConfig)'. To use a context serializer as the fallback, explicitly annotate type or property with '@Contextual'.
         Location: /home/runner/work/ai-stack/ai-stack/rikkahub/app/src/main/java/me/rerere/rikkahub/data/datastore/Settings.kt line 95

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
Caused by: org.jetbrains.kotlin.gradle.tasks.CompilationErrorException: Serializer was not found for type '??? (Unresolved qualified name: BackupReminderConfig)'. To use a context serializer as the fallback, explicitly annotate type or property with '@Contextual'.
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


BUILD FAILED in 2m 33s
533 actionable tasks: 335 executed, 198 from cache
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
dispatch tag aistack-build-737 deleted
```

