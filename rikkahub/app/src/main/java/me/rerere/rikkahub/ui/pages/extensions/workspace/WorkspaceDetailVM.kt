package me.rerere.rikkahub.ui.pages.extensions.workspace

import android.app.Application
import android.content.ContentResolver
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.rerere.ai.provider.providers.litert.LitertModelStore
import me.rerere.rikkahub.R
import me.rerere.rikkahub.data.ai.tools.WorkspaceRetrievalDir
import me.rerere.rikkahub.data.db.entity.WorkspaceEntity
import me.rerere.rikkahub.data.model.WorkspaceStorageMount
import me.rerere.rikkahub.data.repository.SandboxApiKeyMissingException
import me.rerere.rikkahub.data.repository.SandboxLockedException
import me.rerere.rikkahub.data.repository.WorkspaceCredentialsException
import me.rerere.rikkahub.data.repository.WorkspaceNameTakenException
import me.rerere.rikkahub.data.repository.WorkspaceRepository
import me.rerere.rikkahub.service.BackgroundShellManager
import okhttp3.OkHttpClient
import me.rerere.workspace.ChrootHealthRegistry
import me.rerere.workspace.RootfsInstallProgress
import me.rerere.workspace.RootfsInstallStage
import me.rerere.workspace.WorkspaceFileEntry
import me.rerere.workspace.WorkspaceLayout
import me.rerere.workspace.WorkspacePathExistsException
import me.rerere.workspace.WorkspaceStorageArea
import me.rerere.workspace.sandbox.SandboxAddressException
import me.rerere.workspace.sandbox.SandboxAuthException
import me.rerere.workspace.sandbox.SandboxBusyException
import me.rerere.workspace.sandbox.SandboxLostException
import me.rerere.workspace.sandbox.SandboxRedirectException
import me.rerere.workspace.sandbox.SandboxRequestException
import me.rerere.workspace.sandbox.SandboxStatus
import java.io.File

class WorkspaceDetailVM(
    private val id: String,
    private val context: Application,
    private val httpClient: OkHttpClient,
    private val repository: WorkspaceRepository,
    private val workspaceManager: me.rerere.workspace.WorkspaceManager,
    private val terminalSessionManager: WorkspaceTerminalSessionManager,
    private val backgroundShellManager: BackgroundShellManager,
) : ViewModel() {
    private val _state = MutableStateFlow(WorkspaceDetailState())
    val state = _state.asStateFlow()

    private var pendingExport: Pair<WorkspaceStorageArea, List<WorkspaceFileEntry>>? = null

    fun prepareBatchExport(entries: List<WorkspaceFileEntry>): Boolean {
        val files = entries.filterNot { it.isDirectory }
        if (pendingExport != null || state.value.exporting || files.isEmpty()) return false
        pendingExport = state.value.area to files
        return true
    }

    fun dismissExportResult() {
        _state.update { it.copy(exportResult = null) }
    }

    fun exportFilesToDirectory(treeUri: Uri?, resolver: ContentResolver) {
        val (area, entries) = pendingExport.also { pendingExport = null } ?: return
        if (treeUri == null) return
        _state.update {
            it.copy(
                exporting = true,
                exportCompleted = 0,
                exportTotal = entries.size,
                exportResult = null
            )
        }
        viewModelScope.launch {
            var succeeded = 0
            val failures = mutableListOf<WorkspaceTransferFailure>()
            try {
                withContext(Dispatchers.IO) {
                    val parent = DocumentsContract.buildDocumentUriUsingTree(
                        treeUri,
                        DocumentsContract.getTreeDocumentId(treeUri)
                    )
                    entries.forEachIndexed { index, entry ->
                        ensureActive()
                        var destination: Uri? = null
                        try {
                            val mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(
                                entry.name.substringAfterLast('.', "").lowercase()
                            ) ?: "application/octet-stream"
                            val document = DocumentsContract.createDocument(resolver, parent, mime, entry.name)
                                ?: throw WorkspaceUiException(R.string.workspace_detail_create_target_failed)
                            destination = document
                            val output = resolver.openOutputStream(document)
                                ?: throw WorkspaceUiException(R.string.workspace_detail_open_target_failed)
                            output.use { repository.exportFile(id, area, entry.path, it) }
                            succeeded++
                            destination = null
                        } catch (error: CancellationException) {
                            throw error
                        } catch (error: Exception) {
                            failures += WorkspaceTransferFailure(
                                name = entry.name,
                                error = error.toWorkspaceError(R.string.workspace_detail_export_failed),
                            )
                        } finally {
                            // 只清理本次创建但未完整写入的文件。
                            destination?.let { document ->
                                // 清理失败不影响导出结果，失败被有意吞掉。
                                runCatching { DocumentsContract.deleteDocument(resolver, document) }.let { }
                            }
                        }
                        _state.update { it.copy(exportCompleted = index + 1) }
                    }
                }
                _state.update {
                    it.copy(exportResult = WorkspaceTransferResult(succeeded, entries.size, failures))
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _state.update { it.copy(error = error.toWorkspaceError(R.string.workspace_detail_export_failed)) }
            } finally {
                _state.update { it.copy(exporting = false) }
            }
        }
    }

    private val _installProgress = MutableStateFlow<RootfsInstallProgress?>(null)
    val installProgress = _installProgress.asStateFlow()

    private val _installError = MutableStateFlow<String?>(null)
    val installError = _installError.asStateFlow()

    private val _settingsError = MutableStateFlow<String?>(null)
    val settingsError = _settingsError.asStateFlow()

    fun dismissSettingsError() {
        _settingsError.value = null
    }

    init {
        _state.update { it.copy(localModelDownloaded = LitertModelStore.hasEmbeddingModel(context)) }
        // 终端页也用这个 VM 但不会调用 onResume, 工作区信息必须在这里加载
        loadWorkspace()
        viewModelScope.launch {
            val startsOnAccess = repository.getById(id)?.capabilities()?.startsOnAccess ?: return@launch
            if (!startsOnAccess) refresh()
        }
    }

    private val _sandboxState = MutableStateFlow(SandboxUiState())
    val sandboxState = _sandboxState.asStateFlow()

    /** 页面回到前台时调用: 可能刚在编辑页改过配置, sandbox 也可能已经自动暂停 */
    fun onResume() {
        loadWorkspace()
        refreshSandboxStatus()
    }

    fun refreshSandboxStatus() = updateSandbox {}

    fun pauseSandbox() = updateSandbox { repository.pauseSandbox(id) }

    fun resetSandbox() = updateSandbox {
        repository.resetSandbox(id)
        state.value.workspace?.let { terminalSessionManager.closeWorkspace(it.root) }
        _state.update { it.copy(path = "", entries = emptyList(), error = null) }
        filesRequested = false
    }

    private fun updateSandbox(action: suspend () -> Unit) {
        if (sandboxState.value.busy) return
        _sandboxState.update { it.copy(busy = true, error = null) }
        viewModelScope.launch {
            try {
                if (repository.getById(id)?.isSandbox() != true) return@launch
                action()
                val status = repository.sandboxStatus(id)
                _sandboxState.update { it.copy(status = status) }
                loadWorkspace()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _sandboxState.update { it.copy(error = error.toWorkspaceError(R.string.workspace_detail_load_failed)) }
            } finally {
                _sandboxState.update { it.copy(busy = false) }
            }
        }
    }

    private var filesRequested = false

    /** 列文件会启动沙箱并开始计费, 所以这类工作区等用户打开文件页才加载 */
    fun onFilesTabOpened() {
        if (!filesRequested) refresh()
    }

    /** 下载内置的本机嵌入模型 (EmbeddingGemma 2 270m, SM8550 NPU 包)；调用方先让用户确认。 */
    fun downloadLocalEmbeddingModel() {
        if (_state.value.localModelDownloading) return
        _state.update { it.copy(localModelDownloading = true, localModelProgress = 0f, localModelError = null) }
        viewModelScope.launch {
            try {
                LitertModelStore.downloadEmbeddingModel(context, httpClient) { progress ->
                    _state.update { it.copy(localModelProgress = progress) }
                }
                _state.update {
                    it.copy(
                        localModelDownloading = false,
                        localModelDownloaded = true,
                        localModelProgress = 1f,
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _state.update {
                    it.copy(
                        localModelDownloading = false,
                        localModelError = error.message ?: "download failed",
                    )
                }
            }
        }
    }

    fun dismissLocalModelError() {
        _state.update { it.copy(localModelError = null) }
    }

    fun selectArea(area: WorkspaceStorageArea) {
        _state.update {
            it.copy(
                area = area,
                path = "",
                entries = emptyList(),
                error = null,
            )
        }
        refresh()
    }

    fun open(entry: WorkspaceFileEntry) {
        if (!entry.isDirectory) return
        _state.update { it.copy(path = entry.path, entries = emptyList(), error = null) }
        refresh()
    }

    fun goUp() {
        val path = state.value.path
        if (path.isBlank()) return
        _state.update {
            it.copy(
                path = path.substringBeforeLast('/', missingDelimiterValue = ""),
                entries = emptyList(),
                error = null,
            )
        }
        refresh()
    }

    private var refreshJob: Job? = null

    fun refresh() {
        // 远程工作区列目录要走网络, 快速切换目录时旧请求可能晚到, 只保留最新一次
        filesRequested = true
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            try {
                val entries = repository.listFiles(
                    id = id,
                    area = state.value.area,
                    path = state.value.path,
                )
                _state.update { it.copy(entries = entries, loading = false) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _state.update {
                    it.copy(
                        entries = emptyList(),
                        loading = false,
                        error = error.toWorkspaceError(R.string.workspace_detail_load_failed),
                    )
                }
            }
        }
    }

    fun delete(entry: WorkspaceFileEntry) {
        viewModelScope.launch {
            runCatching {
                repository.deleteFile(
                    id = id,
                    area = state.value.area,
                    path = entry.path,
                    recursive = entry.isDirectory,
                )
            }.onSuccess {
                refresh()
            }.onFailure { error ->
                _state.update { it.copy(error = error.toWorkspaceError(R.string.workspace_detail_delete_failed)) }
            }
        }
    }

    fun createDirectory(name: String) {
        val area = state.value.area
        val parent = state.value.path
        viewModelScope.launch {
            try {
                repository.createDirectory(
                    id = id,
                    area = area,
                    path = if (parent.isBlank()) name else "$parent/$name",
                )
                refresh()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _state.update {
                    it.copy(
                        error = error.toWorkspaceError(R.string.workspace_detail_create_folder_failed)
                    )
                }
            }
        }
    }

    fun dismissImportResult() {
        _state.update { it.copy(importResult = null) }
    }

    /** 逐个导入到当前目录, 单个文件失败不影响其余文件; 有失败时才弹出结果 */
    fun importFiles(uris: List<Uri>, resolver: ContentResolver) {
        if (uris.isEmpty() || state.value.importing) return
        // 导入期间用户可能切到别的目录, 目标以选文件时所在的目录为准
        val area = state.value.area
        val destinationPath = state.value.path
        _state.update {
            it.copy(
                importing = true,
                importCompleted = 0,
                importTotal = uris.size,
                importResult = null,
            )
        }
        viewModelScope.launch {
            val failures = mutableListOf<WorkspaceTransferFailure>()
            try {
                uris.forEachIndexed { index, uri ->
                    var fileName = uri.lastPathSegment ?: "imported_file"
                    try {
                        withContext(Dispatchers.IO) {
                            resolver.queryDisplayName(uri)?.let { fileName = it }
                            val input = resolver.openInputStream(uri)
                                ?: throw WorkspaceUiException(R.string.workspace_detail_open_source_failed)
                            input.use { repository.importFile(id, area, destinationPath, fileName, it) }
                        }
                    } catch (error: CancellationException) {
                        throw error
                    } catch (error: Exception) {
                        failures += WorkspaceTransferFailure(
                            name = fileName,
                            error = error.toWorkspaceError(R.string.workspace_detail_import_failed),
                        )
                    }
                    _state.update { it.copy(importCompleted = index + 1) }
                }
                if (failures.isNotEmpty()) {
                    _state.update {
                        it.copy(
                            importResult = WorkspaceTransferResult(
                                succeeded = uris.size - failures.size,
                                total = uris.size,
                                failures = failures,
                            )
                        )
                    }
                }
                refresh()
            } finally {
                _state.update { it.copy(importing = false) }
            }
        }
    }

    private fun ContentResolver.queryDisplayName(uri: Uri): String? =
        query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIndex >= 0 && cursor.moveToFirst()) cursor.getString(nameIndex) else null
        }

    fun exportFile(entry: WorkspaceFileEntry, uri: Uri, resolver: ContentResolver) {
        viewModelScope.launch {
            runCatching {
                // 部分 ROM 的 SAF 返回的 Uri 并没有真正创建文件, 打开时会抛 FileNotFoundException
                val outputStream = withContext(Dispatchers.IO) { resolver.openOutputStream(uri) }
                    ?: throw WorkspaceUiException(R.string.workspace_detail_open_target_failed)
                repository.exportFile(
                    id = id,
                    area = state.value.area,
                    path = entry.path,
                    outputStream = outputStream,
                )
            }.onFailure { error ->
                _state.update { it.copy(error = error.toWorkspaceError(R.string.workspace_detail_export_failed)) }
            }
        }
    }

    suspend fun resolveImageFile(
        entry: WorkspaceFileEntry,
        area: WorkspaceStorageArea,
    ): File? = repository.resolveFile(id, area, entry.path)

    /**
     * 把当前区域下的文件导出到 cacheDir 的临时文件, 完成后回调 [onReady].
     * 供分享 / 图片预览 / 交给系统应用打开等复用 (它们都需要一个 FileProvider 可访问的真实 File).
     */
    fun exportToCacheFile(entry: WorkspaceFileEntry, cacheDir: File, onReady: (File) -> Unit) {
        viewModelScope.launch {
            runCatching {
                val dir = File(cacheDir, "workspace_share").apply { mkdirs() }
                val file = File(dir, entry.name)
                file.outputStream().use { output ->
                    repository.exportFile(
                        id = id,
                        area = state.value.area,
                        path = entry.path,
                        outputStream = output,
                    )
                }
                file
            }.onSuccess(onReady).onFailure { error ->
                _state.update { it.copy(error = error.toWorkspaceError(R.string.workspace_detail_export_failed)) }
            }
        }
    }

    fun setShellCompatibilityMode(enabled: Boolean) {
        viewModelScope.launch {
            try {
                repository.setShellCompatibilityMode(id, enabled)
                val workspace = repository.getById(id)
                _state.update { it.copy(workspace = workspace) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _settingsError.value = error.message.orEmpty()
            }
        }
    }

    /** 强制重跑一次 chroot 自检 (工作区页的 Check 行): 探测 su + 自检 + seed, 结果进 ChrootHealthStore。 */
    fun checkChroot() {
        viewModelScope.launch {
            val workspace = repository.getById(id) ?: return@launch
            val runner = ChrootHealthRegistry.runner ?: return@launch
            withContext(Dispatchers.IO) {
                runner.check(
                    root = workspace.root,
                    linuxDir = workspaceManager.linuxDir(workspace.root),
                    useChroot = workspace.chrootEnabled,
                )
            }
        }
    }

    /** 该工作区的 chroot 执行开关 (默认关闭); 只影响之后的命令、后台命令和新开的终端。 */
    fun setChrootEnabled(enabled: Boolean) {
        viewModelScope.launch {
            try {
                repository.setChrootEnabled(id, enabled)
                val workspace = repository.getById(id)
                _state.update { it.copy(workspace = workspace) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _settingsError.value = error.message.orEmpty()
            }
        }
    }

    /** chroot 失败时是否回落到 PRoot (默认开启); 关闭后 chroot 失败直接返回错误。 */
    fun setChrootFallbackEnabled(enabled: Boolean) {
        viewModelScope.launch {
            try {
                repository.setChrootFallbackEnabled(id, enabled)
                val workspace = repository.getById(id)
                _state.update { it.copy(workspace = workspace) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _settingsError.value = error.message.orEmpty()
            }
        }
    }

    /** 每个工作区的检索预步骤开关 (默认关闭); 只影响之后的工作区工具调用。 */
    fun setRetrievalEnabled(enabled: Boolean) {
        viewModelScope.launch {
            try {
                repository.setRetrievalEnabled(id, enabled)
                val workspace = repository.getById(id)
                _state.update { it.copy(workspace = workspace) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _settingsError.value = error.message.orEmpty()
            }
        }
    }

    /** 检索与向量索引的根目录 (相对 /workspace 的路径); 空串 = 整个 /workspace。校验后保存，换目录旧索引作废。 */
    fun setRetrievalDir(relative: String) {
        viewModelScope.launch {
            try {
                val normalized = WorkspaceRetrievalDir.normalize(relative) ?: error("Invalid directory: $relative")
                if (normalized.isNotEmpty() && !retrievalDirExists(normalized)) {
                    error("Folder does not exist: /workspace/$normalized")
                }
                repository.setRetrievalDir(id, normalized.ifEmpty { null })
                val workspace = repository.getById(id)
                _state.update { it.copy(workspace = workspace) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _settingsError.value = error.message.orEmpty()
            }
        }
    }

    /** 检索目录对话框用：这个相对目录是否存在，以及它下面的子目录名（只列 /workspace 里面）。 */
    suspend fun checkRetrievalDir(relative: String): RetrievalDirCheck {
        if (relative.isEmpty()) return RetrievalDirCheck(true, listRetrievalDirs(relative))
        val exists = retrievalDirExists(relative)
        return RetrievalDirCheck(exists, if (exists) listRetrievalDirs(relative) else emptyList())
    }

    private suspend fun retrievalDirExists(relative: String): Boolean = runCatching {
        repository.executeCommand(
            id = id,
            // dash/busybox test have no `--`; `./` keeps a leading dash from parsing as an option.
            command = "test -d './${relative.replace("'", "'\\''")}'",
            cwd = "",
            timeoutMillis = 10_000L,
        ).exitCode == 0
    }.getOrDefault(false)

    private suspend fun listRetrievalDirs(relative: String): List<String> = runCatching {
        repository.listFiles(id, WorkspaceStorageArea.FILES, relative)
            .filter { it.isDirectory }
            .map { it.name }
            .sorted()
    }.getOrDefault(emptyList())

    fun setStorageMounts(mounts: List<WorkspaceStorageMount>) {
        viewModelScope.launch {
            try {
                repository.setStorageMounts(id, mounts)
                val workspace = repository.getById(id)
                _state.update { it.copy(workspace = workspace) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _settingsError.value = error.message.orEmpty()
            }
        }
    }

    fun setToolApproval(toolName: String, needsApproval: Boolean) {
        viewModelScope.launch {
            val workspace = state.value.workspace ?: return@launch
            repository.setToolApproval(workspace.id, toolName, needsApproval)
            loadWorkspace()
        }
    }

    fun installRootfs(url: String) {
        viewModelScope.launch {
            _installError.value = null
            val workspace = state.value.workspace ?: return@launch
            _installProgress.value = RootfsInstallProgress(stage = RootfsInstallStage.DOWNLOADING)
            try {
                terminalSessionManager.closeWorkspace(workspace.root)
                backgroundShellManager.killWorkspace(workspace.id)
                repository.installRootfs(workspace.id, url) { progress ->
                    _installProgress.value = progress
                }
                loadWorkspace()
                refresh()
            } catch (e: CancellationException) {
                throw e
            } catch (error: Throwable) {
                _installError.value = error.message.orEmpty()
            } finally {
                _installProgress.value = null
            }
        }
    }

    fun dismissInstallError() {
        _installError.value = null
    }

    private fun loadWorkspace() {
        viewModelScope.launch {
            val workspace = repository.getById(id)
            val layout = repository.layout(id)
            _state.update { it.copy(workspace = workspace, layout = layout) }
        }
    }
}

data class WorkspaceDetailState(
    val workspace: WorkspaceEntity? = null,
    val layout: WorkspaceLayout? = null,
    val area: WorkspaceStorageArea = WorkspaceStorageArea.FILES,
    val path: String = "",
    val entries: List<WorkspaceFileEntry> = emptyList(),
    val loading: Boolean = false,
    val error: WorkspaceError? = null,
    val exporting: Boolean = false,
    val exportCompleted: Int = 0,
    val exportTotal: Int = 0,
    val exportResult: WorkspaceTransferResult? = null,
    val importing: Boolean = false,
    val importCompleted: Int = 0,
    val importTotal: Int = 0,
    val importResult: WorkspaceTransferResult? = null,
    /** 内置本机嵌入模型 (filesDir/litert-models 里的 EmbeddingGemma 2 270m) 的下载状态 */
    val localModelDownloaded: Boolean = false,
    val localModelDownloading: Boolean = false,
    val localModelProgress: Float = 0f,
    val localModelError: String? = null,
)

data class SandboxUiState(
    /** 查询到之前为 null */
    val status: SandboxStatus? = null,
    val busy: Boolean = false,
    val error: WorkspaceError? = null,
)

/** 界面展示的错误: 有 [detail] 时原样显示 (系统或远端给出的原因), 否则显示 [messageRes], [args] 是它的参数 */
data class WorkspaceError(
    @param:StringRes val messageRes: Int,
    val detail: String? = null,
    val args: List<Any> = emptyList(),
)

data class WorkspaceTransferFailure(
    val name: String,
    val error: WorkspaceError,
)

/** 批量导入或导出的结果 */
data class WorkspaceTransferResult(
    val succeeded: Int,
    val total: Int,
    val failures: List<WorkspaceTransferFailure>,
)

/** 原因由应用自己给出、需要本地化的失败 */
private class WorkspaceUiException(@param:StringRes val messageRes: Int) : Exception()

internal fun Throwable.toWorkspaceError(@StringRes fallback: Int): WorkspaceError = when (this) {
    is SandboxLostException -> WorkspaceError(R.string.workspace_sandbox_lost)
    is SandboxBusyException -> WorkspaceError(R.string.workspace_sandbox_error_busy)
    is SandboxAuthException -> WorkspaceError(R.string.workspace_sandbox_error_auth, args = listOf(detail))
    is SandboxRequestException -> WorkspaceError(R.string.workspace_sandbox_error_request, args = listOf(code, detail))
    is SandboxAddressException -> WorkspaceError(R.string.workspace_sandbox_error_address, args = listOf(address))
    is SandboxRedirectException ->
        WorkspaceError(R.string.workspace_sandbox_error_redirect, args = listOf(target ?: "HTTP $code"))

    is SandboxLockedException -> WorkspaceError(R.string.workspace_sandbox_locked)
    is SandboxApiKeyMissingException -> WorkspaceError(R.string.workspace_sandbox_error_key_missing)
    is WorkspaceCredentialsException -> WorkspaceError(R.string.workspace_error_credentials)
    is WorkspaceNameTakenException -> WorkspaceError(R.string.workspace_page_name_duplicate)
    is WorkspaceUiException -> WorkspaceError(messageRes)
    is WorkspacePathExistsException -> WorkspaceError(R.string.workspace_detail_name_exists)
    else -> WorkspaceError(fallback, message)
}

/** 检索目录选择对话框的一次检查结果：目录是否存在、它的子目录名（只列 /workspace 里面的）。 */
data class RetrievalDirCheck(
    val exists: Boolean,
    val subdirs: List<String>,
)
