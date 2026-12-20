package me.rerere.rikkahub.utils

import android.app.DownloadManager
import android.content.Context
import android.os.Environment
import android.widget.Toast
import androidx.core.net.toUri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import me.rerere.common.http.await
import me.rerere.rikkahub.AppScope
import me.rerere.rikkahub.BuildConfig
import me.rerere.rikkahub.R
import me.rerere.rikkahub.data.datastore.Settings
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.Locale

// AIStack: upstream's checker polled the author's server (updates.rikka-ai.com); this fork
// publishes nothing there and had removed the check. This is upstream's UpdateChecker /
// UpdateCard flow fed from this repo's GitHub Releases instead (V2-BACKLOG §9): one release
// per build, tag `aistack/<versionCode>`, title `AIStack 3.4.0-<versionCode>`, asset
// `aistack-3.4.0-<versionCode>.apk`, empty body.
private const val API_URL = "https://api.github.com/repos/thekidwhodoshit/ai-stack/releases/latest"
private const val TAG_PREFIX = "aistack/"

class UpdateChecker(
    private val client: OkHttpClient,
    appScope: AppScope,
) {
    // GitHub sends `"body": null` for a release published with an empty notes file, and may
    // null other strings too — coerce nulls to the defaults instead of failing the check.
    private val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }

    val updateState: StateFlow<UiState<UpdateInfo>> = checkUpdate().stateIn(
        scope = appScope,
        started = SharingStarted.Lazily,
        initialValue = UiState.Loading,
    )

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
        return UpdateInfo(
            version = release.name.removePrefix("AIStack ").trim().ifEmpty { "3.4.0-$versionCode" },
            versionCode = versionCode,
            publishedAt = release.publishedAt,
            changelog = release.body.orEmpty(),
            downloads = release.assets
                .filter { it.name.endsWith(".apk") }
                .map { UpdateDownload(name = it.name, url = it.browserDownloadUrl, size = formatSize(it.size)) },
        )
    }

    fun downloadUpdate(context: Context, download: UpdateDownload) {
        runCatching {
            val request = DownloadManager.Request(download.url.toUri()).apply {
                // 设置下载时通知栏的标题和描述
                setTitle(download.name)
                setDescription(context.getString(R.string.update_card_downloading))
                // 下载完成后通知栏可见
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                // 设置文件保存路径
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, download.name)
                // 允许下载的文件类型
                setMimeType("application/vnd.android.package-archive")
            }
            // 获取系统的DownloadManager
            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            dm.enqueue(request)
        }.onFailure {
            Toast.makeText(context, context.getString(R.string.update_download_failed), Toast.LENGTH_SHORT).show()
            context.openUrl(download.url) // 跳转到下载页面
        }
    }
}

@Serializable
data class UpdateDownload(
    val name: String,
    val url: String,
    val size: String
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
