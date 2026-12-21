package me.rerere.rikkahub.data.ai.tools

/**
 * 检索目录的工作区相对路径：用户在 Retrieval 卡片里填/选的目录，相对工作区文件区 /workspace。
 *
 * 只允许 /workspace 里面的目录：`/` 和 /workspace 之外的绝对路径、`..` 一律判为无效（null）；
 * 空串或 `/workspace` 就是整个 /workspace（默认）。
 */
object WorkspaceRetrievalDir {
    /** 规范化用户输入；null = 无效（不在 /workspace 里或含 `..`），"" = 整个 /workspace。 */
    fun normalize(raw: String?): String? {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty()) return ""
        var path = trimmed.replace('\\', '/')
        // 根 fs 的 / 不是 /workspace 的子目录：不允许把检索范围放到整个 rootfs。
        if (path == "/") return null
        path = when {
            path == "/workspace" || path == "workspace" -> return ""
            path.startsWith("/workspace/") -> path.removePrefix("/workspace/")
            path.startsWith("workspace/") -> path.removePrefix("workspace/")
            // 其它绝对路径不在 /workspace 里
            path.startsWith("/") -> return null
            else -> path
        }
        val parts = path.split('/').filter { it.isNotEmpty() && it != "." }
        if (parts.any { it == ".." }) return null
        if (parts.isEmpty()) return ""
        return parts.joinToString("/")
    }

    /** 界面展示：/workspace 或 /workspace/<dir>。 */
    fun display(dir: String?): String {
        val normalized = normalize(dir).orEmpty()
        return if (normalized.isEmpty()) "/workspace" else "/workspace/$normalized"
    }
}
