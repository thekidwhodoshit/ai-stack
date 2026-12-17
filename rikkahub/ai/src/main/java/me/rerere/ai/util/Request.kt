package me.rerere.ai.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import me.rerere.ai.provider.CustomBody
import me.rerere.ai.provider.CustomHeader
import me.rerere.ai.provider.ProviderSetting
import me.rerere.common.http.await
import okhttp3.Headers
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.ResponseBody
import okhttp3.internal.http.RealResponseBody

fun List<CustomHeader>.toHeaders(): Headers {
    return Headers.Builder().apply {
        this@toHeaders
            .filter { it.name.isNotBlank() }
            .forEach {
                add(it.name, it.value)
            }
    }.build()
}

// 提供商级别的请求头优先级最低，会被请求级别(助手/模型)的同名请求头覆盖
fun ProviderSetting.mergeCustomHeaders(headers: List<CustomHeader> = emptyList()): Headers {
    val providerHeaders = customHeaders.filter { header ->
        headers.none { it.name.equals(header.name, ignoreCase = true) }
    }
    return (providerHeaders + headers).toHeaders()
}

fun Request.Builder.configureReferHeaders(url: String): Request.Builder {
    val httpUrl = url.toHttpUrl()
    return when (httpUrl.host) {
        "aihubmix.com" -> {
            addHeader("APP-Code", "DKHA9468")
        }

        "openrouter.ai" -> {
            this
                .addHeader("X-Title", "RikkaHub")
                .addHeader("HTTP-Referer", "https://rikka-ai.com")
        }

        else -> this
    }
}

fun Request.Builder.configureSessionHeaders(url: String, sessionId: String?): Request.Builder = apply {
    if (sessionId != null) {
        header("X-Session-ID", sessionId)
        if (url.toHttpUrl().host == "opencode.ai") {
            header("x-opencode-session", sessionId)
        }
    }
}

/** 执行请求并读出响应体；不是 2xx 时报错，带上路径、状态码和响应体（不带 query，里面可能有 key） */
internal suspend fun OkHttpClient.fetchBody(request: Request): String = withContext(Dispatchers.IO) {
    newCall(request).await().use { response ->
        val body = response.body.string()
        if (!response.isSuccessful) {
            throw HttpException(
                "Request to ${request.url.encodedPath} failed: ${response.code} $body",
                response.code,
            )
        }
        body
    }
}

fun ResponseBody.stringSafe(): String? {
    return when (this) {
        is RealResponseBody -> string()
        else -> null
    }
}

fun JsonObject.mergeCustomBody(bodies: List<CustomBody>): JsonObject {
    if (bodies.isEmpty()) return this

    val body = toMutableMap()
    bodies.forEach { body ->
        if (body.key.isNotBlank()) {
            // 如果已存在相同键且两者都是JsonObject，则需要递归合并
            val mergedValue = body.value
            if (body[body.key] is JsonObject && mergedValue is JsonObject) {
                // 递归合并两个JsonObject
                body[body.key] = mergeJsonObjects(body[body.key] as JsonObject, mergedValue)
            } else {
                // 直接替换或添加
                body[body.key] = mergedValue
            }
        }
    }
    return JsonObject(body)
}

/**
 * 递归合并两个JsonObject
 */
private fun mergeJsonObjects(base: JsonObject, overlay: JsonObject): JsonObject {
    val result = base.toMutableMap()

    for ((key, value) in overlay) {
        if (base[key] is JsonObject && value is JsonObject) {
            // 如果都是JsonObject，则递归合并
            result[key] = mergeJsonObjects(base[key] as JsonObject, value)
        } else {
            // 否则直接替换
            result[key] = value
        }
    }

    return JsonObject(result)
}

/**
 * 从JsonElement中移除或保留指定的键
 * @param keys 要操作的键列表
 * @param keepOnly 如果为true，则只保留指定的键；如果为false，则移除指定的键
 * @return 处理后的JsonElement
 */
fun JsonElement.removeElements(keys: List<String>, keepOnly: Boolean = false): JsonElement {
    return when (this) {
        is JsonObject -> {
            val newContent = toMutableMap()
            keys.forEach { key ->
                if (keepOnly) {
                    // 保留指定的键
                    if (newContent.containsKey(key)) {
                        newContent[key] = newContent[key]!!
                    }
                } else {
                    // 移除指定的键
                    newContent.remove(key)
                }
            }
            JsonObject(newContent)
        }

        is JsonArray -> {
            JsonArray(map { it.removeElements(keys, keepOnly) })
        }

        else -> this // 其他类型直接返回
    }
}
