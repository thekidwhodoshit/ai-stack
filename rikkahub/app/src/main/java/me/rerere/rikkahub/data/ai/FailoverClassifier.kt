package me.rerere.rikkahub.data.ai

import me.rerere.ai.util.HttpException

/** 默认隔离窗口：1 小时。以后可以做成设置项。 */
const val DEFAULT_QUARANTINE_MILLIS = 60 * 60 * 1000L

/** 同一个 provider 条目里一轮最多换几次 key；换到下一个条目时清零。 */
const val MAX_KEY_FAILOVERS = 2

/** 一次失败之后该做什么。 */
enum class FailoverStep {
    /** 不换：把错误抛出去。 */
    NONE,

    /** 换一个凭据（key）再试同一份请求；provider 没有 key 可换时由调用方降级成 [NEXT_PROVIDER]。 */
    NEXT_KEY,

    /** 换下一个同时提供同一模型的 provider 条目。 */
    NEXT_PROVIDER,
}

data class FailoverDecision(
    val step: FailoverStep,
    /** 非空时，这个时间点之前不要再用刚失败的那个凭据。 */
    val quarantineUntil: Long? = null,
)

/**
 * 把一次失败分类成 failover 的动作。纯函数：不读设置、不碰文件，方便测。
 *
 * 规则见 FAILOVER.md：
 * - 429 / limitReached → 隔离凭据（有 reset 时间就用它，否则默认 1 小时），换下一个 key
 * - 401 → HTTP 层的 Authenticator 已经刷新重放过一次，还失败就是凭据死了，换下一个 key
 * - 403 → 不隔离凭据，只换 provider（凭据可能是好的，是模型/provider 不行）
 * - 5xx / 400 / 没有状态码 → 不换（网络错误由 RetryPolicy 处理，5xx 不是凭据问题）
 */
fun classifyFailover(
    error: Throwable,
    limitReached: Boolean = false,
    resetsAtMillis: Long? = null,
    nowMillis: Long,
    quarantineMillis: Long = DEFAULT_QUARANTINE_MILLIS,
): FailoverDecision {
    if (limitReached) {
        return nextKey(nowMillis, resetsAtMillis, quarantineMillis)
    }
    val status = (error as? HttpException)?.statusCode
        ?: return FailoverDecision(FailoverStep.NONE)
    return when (status) {
        429 -> nextKey(nowMillis, resetsAtMillis, quarantineMillis)
        401 -> nextKey(nowMillis, resetsAtMillis, quarantineMillis)
        403 -> FailoverDecision(FailoverStep.NEXT_PROVIDER)
        else -> FailoverDecision(FailoverStep.NONE)
    }
}

private fun nextKey(
    nowMillis: Long,
    resetsAtMillis: Long?,
    quarantineMillis: Long,
): FailoverDecision {
    val until = resetsAtMillis?.takeIf { it > nowMillis } ?: (nowMillis + quarantineMillis)
    return FailoverDecision(FailoverStep.NEXT_KEY, quarantineUntil = until)
}
