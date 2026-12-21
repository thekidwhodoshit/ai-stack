package me.rerere.rikkahub.utils

import android.app.Application
import android.content.Intent
import androidx.core.content.FileProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import me.rerere.common.android.Log
import me.rerere.common.http.await
import me.rerere.rikkahub.AppScope
import me.rerere.rikkahub.BuildConfig
import me.rerere.rikkahub.data.datastore.Settings
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.Locale

// AIStack: upstream's checker polled the author's server (updates.rikka-ai.com); this fork
// publishes nothing there and had removed the check. This is upstream's UpdateChecker /
// UpdateCard flow fed from this repo's GitHub Releases instead (V2-BACKLOG §9): one release
// per build, tag `aistack/<versionCode>`, title `AIStack 3.4.0-<versionCode>`, asset
// `aistack-3.4.0-<versionCode>.apk`, empty body.
//
// The download is app-private and in-app (operator, 2026-12-20): the APK lands in
// `cacheDir/updates/`, the card shows its progress, and the card's install row hands the file
// to the system installer through the FileProvider (REQUEST_INSTALL_PACKAGES is declared) —
// nothing is written to the public Downloads folder and no notification is relied on. The
// cached APK is deleted by the next successful check once the installed version has caught up.
private const val TAG = "UpdateChecker"
private const val API_URL = "https://api.github.com/repos/thekidwhodoshit/ai-stack/releases/latest"
private const val TAG_PREFIX = "aistack/"
private const val UPDATES_DIR = "updates"

class UpdateChecker(
    private val client: OkHttpClient,
    private val appScope: AppScope,
    private val context: Application,
) {
    // GitHub sends `"body": null` for a release published with an empty notes file, and may
    // null other strings too — coerce nulls to the defaults instead of failing the check.
    private val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }

    // 0 → the first check; bumping it re-runs the check (About page's "Check for updates").
    private val refreshTrigger = MutableStateFlow(0)

    val updateState: StateFlow<UiState<UpdateInfo>> = refreshTrigger
        .flatMapLatest { checkUpdate() }
        .stateIn(
            scope = appScope,
            started = SharingStarted.Lazily,
            initialValue = UiState.Loading,
        )

    /** Re-runs the release check (About page → "Check for updates"). */
    fun refresh() {
        refreshTrigger.value = refreshTrigger.value + 1
    }

    /** In-app download state for the update card: progress while fetching, then Ready → install. */
    sealed interface DownloadState {
        object Idle : DownloadState
        data class Running(val progress: Float) : DownloadState
        data class Ready(val file: File) : DownloadState
        data class Failed(val message: String) : DownloadState
    }

    private val _downloadState = MutableStateFlow<DownloadState>(DownloadState.Idle)
    val downloadState: StateFlow<DownloadState> = _downloadState.asStateFlow()

    private fun updatesDir(): File = File(context.cacheDir, UPDATES_DIR).apply { mkdirs() }

    /**
     * 要展示给用户的更新状态：Play 版、设置还没加载完、用户暂时关闭了更新提醒时都不检查，保持 Loading。
     */
    fun visibleUpdateState(settings: Flow<Settings>): Flow<UiState<UpdateInfo>> = settings
        .map { settings ->
            !BuildConfig.IS_PLAY_STORE &&
                !settings.init &&
                settings.displaySetting.updateCheckDisabledUntilEpochMillis <= System.currentTimeMillis()
        }
        .distinctUntilChanged()
        .flatMapLatest { enabled ->
            if (enabled) updateState else flowOf(UiState.Loading)
        }

    private fun checkUpdate(): Flow<UiState<UpdateInfo>> = flow {
        emit(UiState.Loading)
        emit(UiState.Success(data = fetchLatestRelease()))
    }.catch {
        emit(UiState.Error(it))
    }.flowOn(Dispatchers.IO)

    private suspend fun fetchLatestRelease(): UpdateInfo {
        val response = client.newCall(
            Request.Builder()
                .url(API_URL)
                .get()
                .addHeader("Accept", "application/vnd.github+json")
                .addHeader("User-Agent", "AIStack ${BuildConfig.VERSION_NAME} #${BuildConfig.VERSION_CODE}")
                .build()
        ).await()
        if (!response.isSuccessful) {
            throw Exception("Failed to fetch update info: HTTP ${response.code}")
        }
        val release = json.decodeFromString<GitHubRelease>(response.body.string())
        val versionCode = release.tagName.removePrefix(TAG_PREFIX).toIntOrNull()
            ?: throw Exception("Unexpected release tag: ${release.tagName}")
        val installedCode = BuildConfig.VERSION_CODE.toIntOrNull() ?: 0
        if (versionCode <= installedCode) {
            // Already on this version (or newer): the cached installer has done its job.
            runCatching { updatesDir().listFiles()?.forEach { it.delete() } }
                .onFailure { Log.w(TAG, "failed to delete cached update files", it) }
        }
        return UpdateInfo(
            version = release.name.removePrefix("AIStack ").trim().ifEmpty { "3.4.0-$versionCode" },
            versionCode = versionCode,
            publishedAt = release.publishedAt,
            changelog = release.body.orEmpty(),
            downloads = release.assets
                .filter { it.name.endsWith(".apk") }
                .map {
                    UpdateDownload(
                        name = it.name,
                        url = it.browserDownloadUrl,
                        size = formatSize(it.size),
                        bytes = it.size,
                    )
                },
        )
    }

    /** Downloads the APK into `cacheDir/updates/` (partial then rename), reporting progress. */
    fun downloadUpdate(download: UpdateDownload) {
        if (_downloadState.value is DownloadState.Running) return
        _downloadState.value = DownloadState.Running(0f)
        appScope.launch(Dispatchers.IO) {
            val dir = updatesDir()
            val target = File(dir, download.name)
            val partial = File(dir, "${download.name}.partial")
            try {
                partial.delete()
                // Keep only this download: stale APKs / half files from earlier attempts go.
                dir.listFiles()?.filter { it != target && it != partial }?.forEach { it.delete() }
                val request = Request.Builder().url(download.url).get().build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) error("Download failed: HTTP ${response.code}")
                    val body = response.body
                    val total = body.contentLength().takeIf { it > 0L } ?: download.bytes
                    var read = 0L
                    var lastPercent = -1
                    body.byteStream().use { source ->
                        partial.outputStream().use { sink ->
                            val buffer = ByteArray(64 * 1024)
                            while (true) {
                                val n = source.read(buffer)
                                if (n < 0) break
                                sink.write(buffer, 0, n)
                                read += n
                                if (total > 0L) {
                                    val percent = ((read * 100) / total).toInt()
                                    if (percent != lastPercent) {
                                        lastPercent = percent
                                        _downloadState.value =
                                            DownloadState.Running((read.toFloat() / total).coerceIn(0f, 1f))
                                    }
                                }
                            }
                        }
                    }
                    if (download.bytes > 0L && partial.length() != download.bytes) {
                        error("Download incomplete: ${partial.length()} of ${download.bytes} bytes")
                    }
                }
                target.delete()
                if (!partial.renameTo(target)) {
                    partial.copyTo(target, overwrite = true)
                    partial.delete()
                }
                _downloadState.value = DownloadState.Ready(target)
            } catch (error: CancellationException) {
                partial.delete()
                _downloadState.value = DownloadState.Idle
                throw error
            } catch (error: Exception) {
                partial.delete()
                _downloadState.value = DownloadState.Failed(error.message ?: "download failed")
            }
        }
    }

    /**
     * Hands the downloaded APK to the system installer (FileProvider URI; REQUEST_INSTALL_PACKAGES
     * is declared in the manifest, the system asks its own "install unknown apps" question the
     * first time). The file is deleted by the next check once the installed version caught up.
     */
    fun installUpdate() {
        val file = (_downloadState.value as? DownloadState.Ready)?.file ?: return
        runCatching {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }.onFailure { error ->
            _downloadState.value = DownloadState.Failed(error.message ?: "install failed")
        }
    }

    fun clearDownloadState() {
        if (_downloadState.value !is DownloadState.Running) _downloadState.value = DownloadState.Idle
    }
}

@Serializable
data class UpdateDownload(
    val name: String,
    val url: String,
    val size: String,
    /** Exact asset size in bytes, from the release JSON (0 when unknown). */
    val bytes: Long = 0,
)

@Serializable
data class UpdateInfo(
    val version: String,
    val versionCode: Int = 0,
    val publishedAt: String,
    val changelog: String,
    val downloads: List<UpdateDownload>
)

@Serializable
private data class GitHubRelease(
    @SerialName("tag_name") val tagName: String = "",
    val name: String = "",
    val body: String? = null,
    @SerialName("published_at") val publishedAt: String = "",
    val assets: List<GitHubAsset> = emptyList(),
)

@Serializable
private data class GitHubAsset(
    val name: String = "",
    @SerialName("browser_download_url") val browserDownloadUrl: String = "",
    val size: Long = 0,
)

private fun formatSize(bytes: Long): String = when {
    bytes <= 0 -> ""
    bytes >= 1024 * 1024 -> String.format(Locale.US, "%.1f MB", bytes / 1024.0 / 1024.0)
    else -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
}
