package me.rerere.ai.util

import me.rerere.common.android.Log
import me.rerere.ai.BuildConfig

/**
 * 打印请求体，只在调试构建里执行。
 *
 * 请求体带着历史消息里所有图片的 base64，可能有几十 MB；[body] 在发布版里不会被调用，
 * 免得为了一行日志把整个请求再序列化一遍。
 */
internal inline fun logRequestBody(tag: String, name: String, body: () -> String) {
    if (BuildConfig.DEBUG) Log.i(tag, "$name: ${body()}")
}

/**
 * 打印会带出对话内容的调试日志（流式事件、完整响应体等），只在调试构建里执行。
 *
 * 这些内容包含模型回复、推理过程和工具调用参数，发布版写进 logcat 既泄露隐私，
 * 又会按帧刷屏把环形缓冲区里别的日志挤掉 (#2415)。
 */
internal inline fun logResponseContent(tag: String, message: () -> String) {
    if (BuildConfig.DEBUG) Log.d(tag, message())
}

/**
 * Compat build debug aid (rikkahub/apply-compat.sh edit 4): failed provider requests
 * are dumped here - full request and response bodies, untruncated - because release
 * builds log neither (the functions above gate on BuildConfig.DEBUG, and logcat
 * truncates long lines anyway). Failure-triggered only: successful requests cost
 * nothing. The directory is armed once by the app layer; the provider layer writes.
 */
object CompatCapture {
    @Volatile
    var directory: String? = null

    fun dump(tag: String, label: String, content: () -> String) {
        val dirPath = directory ?: return
        // Best effort: a failure to write the dump must not break the caller, so the
        // result is dropped on purpose. The chain ends in `let` so the expression is
        // Unit - the inspection flags a Result-typed expression, and also the
        // unwrapped value when it is meaningful (renameTo returns a Boolean).
        runCatching {
            val dir = java.io.File(dirPath)
            if (!dir.exists()) dir.mkdirs()
            val file = java.io.File(dir, "compat-failures.log")
            file.appendText(
                "\n===== $tag / $label / ${System.currentTimeMillis()} =====\n" +
                    content() +
                    "\n"
            )
            if (file.length() > 20_000_000L) {
                val rolled = java.io.File(dir, "compat-failures.log.1")
                if (rolled.exists()) rolled.delete()
                file.renameTo(rolled)
            }
        }.let { }
    }
}
