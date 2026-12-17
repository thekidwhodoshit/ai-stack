package me.rerere.ai.util

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonPrimitive

/**
 * HTTP 请求失败。
 *
 * [statusCode] 是服务端返回的状态码；没有拿到响应（连接失败等）时为 null。要按状态码分类
 * （429 限流、401 要重新登录、403 拒绝）的调用方读它——只有消息时拿不到任何机器可读的信息。
 *
 * 父类是 IllegalStateException 而不是 RuntimeException：之前这些失败点用的是 `error(...)`，
 * 也就是 IllegalStateException，保持父类不变，捕获点不用跟着改。
 */
class HttpException(
    message: String,
    val statusCode: Int? = null,
) : IllegalStateException(message)

/**
 * 从错误响应体里取出人能读懂的那一段，状态码跟着一起带上。
 *
 * [statusCode] 是这次响应的状态码，解析过程中一路传下去——消息可能不好读，状态码不会丢。
 */
fun JsonElement.parseErrorDetail(statusCode: Int? = null): HttpException {
    return when (this) {
        is JsonObject -> {
            // 尝试获取常见的错误字段
            val errorFields = listOf("error", "detail", "message", "description")

            // 查找第一个存在的错误字段
            val foundField = errorFields.firstOrNull { this[it] != null }

            if (foundField != null) {
                // 递归解析找到的字段值
                this[foundField]!!.parseErrorDetail(statusCode)
            } else {
                // 如果没有找到任何错误字段，序列化整个对象
                HttpException(
                    Json.encodeToString(JsonElement.serializer(), this),
                    statusCode,
                )
            }
        }

        is JsonArray -> {
            if (this.isEmpty()) {
                HttpException("Unknown error: Empty JSON array", statusCode)
            } else {
                // 递归解析数组的第一个元素
                this.first().parseErrorDetail(statusCode)
            }
        }

        is JsonPrimitive -> {
            // 对于基本类型，直接使用其内容
            HttpException(this.jsonPrimitive.content, statusCode)
        }
    }
}
