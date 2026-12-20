package me.rerere.rikkahub.data.ai

import me.rerere.ai.util.HttpException

/** 同一个 provider 条目里一轮最多换几次 key。轮转池比这小时一定会停下来。 */
const val MAX_KEY_FAILOVERS = 2

/** 一次失败之后该做什么。 */
enum class FailoverStep {
    /** 不换：把错误抛出去。 */
    NONE,

    /** 换下一个 key 再试同一份请求；轮转本身会自动换下一个。 */
    NEXT_KEY,
}

data class FailoverDecision(
    val step: FailoverStep,
)

/**
 * 把一次失败分类成 failover 的动作。纯函数，方便测。
 *
 * - 429 / limitReached → 换下一个 key。轮转本身就是状态：没有隔离窗口，也没有计时器。
 * - 5xx（500–599：服务器过载 503、网关 502/504、内部错误 500、Anthropic 529）→ 和 429 一样
 *   换下一个 key；轮转用完后聊天和子代理会换到 fallback 模型再试。operator, 2026-12-20：
 *   多余的请求和重复计费可以接受，503 server overloaded 也要走 failover。
 * - 401 / 403 → 不换：key 不对就让它失败，静默换别的 key 只会把配置错误藏起来。
 * - 400 / 没有状态码 → 不换（网络错误由 RetryPolicy 处理）。
 * - 402 不是常规的限流状态码，非标准网关用它表示额度用尽，不作为触发条件。
 */
fun classifyFailover(
    error: Throwable,
    limitReached: Boolean = false,
): FailoverDecision {
    if (limitReached) return FailoverDecision(FailoverStep.NEXT_KEY)
    val status = (error as? HttpException)?.statusCode
        ?: return FailoverDecision(FailoverStep.NONE)
    return when (status) {
        429, in 500..599 -> FailoverDecision(FailoverStep.NEXT_KEY)
        else -> FailoverDecision(FailoverStep.NONE)
    }
}
