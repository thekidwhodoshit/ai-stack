package me.rerere.rikkahub.data.codex

import kotlinx.serialization.Serializable

/**
 * 一个登录过的 ChatGPT 账号。凭据由 [CodexCredentialStore] 加密保存，不进设置 JSON。
 *
 * 端口自 rikkahub-agent-pure `data/codex/CodexAccount.kt`（3f34f07）。
 */
@Serializable
data class CodexAccount(
    val id: String,
    val userId: String = "",
    val name: String,
    val email: String = "",
    /** 计划类型（free/plus/pro...），只用于界面展示，来自 id_token 的 chatgpt_plan_type。 */
    val plan: String? = null,
    val chatgptAccountId: String,
    val accessToken: String,
    val refreshToken: String,
    val expiresAt: Long,
    val enabled: Boolean = true,
    val tokenStatus: CodexTokenStatus = CodexTokenStatus.UNKNOWN,
    val usage: CodexUsageSnapshot? = null,
    /** 429 / 5xx 之后隔离到的时间点（epoch ms）；null = 正常。语义同 KeyRoulette 的 KeyEntry.quarantinedUntil。 */
    val quarantinedUntil: Long? = null,
)

@Serializable
enum class CodexTokenStatus {
    UNKNOWN,
    AVAILABLE,
    EXPIRED,
    INVALID,
}

@Serializable
data class CodexUsageSnapshot(
    val primary: CodexUsageWindow? = null,
    val secondary: CodexUsageWindow? = null,
    val updatedAt: Long = System.currentTimeMillis(),
)

/** [resetsAt] 是 epoch 秒（接口和响应头给的都是秒），不是毫秒。 */
@Serializable
data class CodexUsageWindow(
    val usedPercent: Double,
    val windowMinutes: Long? = null,
    val resetsAt: Long? = null,
)

/** 账号本身能用：开着、token 没被判死、而且没有哪个窗口真的用满了。不看隔离。 */
internal fun CodexAccount.isEligible(nowMillis: Long = System.currentTimeMillis()): Boolean {
    if (!enabled || tokenStatus == CodexTokenStatus.INVALID) return false
    val exhausted = listOfNotNull(usage?.primary, usage?.secondary)
        .any { it.usedPercent >= 100.0 && (it.resetsAt == null || it.resetsAt * 1000 > nowMillis) }
    return !exhausted
}

/** 429 / 5xx 之后隔离到现在还没到期。 */
internal fun CodexAccount.isQuarantined(nowMillis: Long = System.currentTimeMillis()): Boolean {
    val until = quarantinedUntil ?: return false
    return until > nowMillis
}

/** 能不能拿去发请求：账号本身可用，并且不在隔离中。 */
internal fun CodexAccount.isAvailable(nowMillis: Long = System.currentTimeMillis()): Boolean =
    isEligible(nowMillis) && !isQuarantined(nowMillis)
