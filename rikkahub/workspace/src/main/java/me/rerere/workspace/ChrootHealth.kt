package me.rerere.workspace

/** 工作区 chroot 健康的结论档位 (给工作区页的 Check 行)。 */
enum class ChrootHealthState { UNKNOWN, OK, DEGRADED, UNAVAILABLE }

/**
 * 一个工作区的 chroot 健康结论: [reason] 是给用户看的一句话原因 (缺能力/自检失败/被包装脚本拒绝…),
 * [updatedAt] 是最近一次判定的时刻。由 ChrootShellRunner 在它本来就做判定的地方顺手写入。
 */
data class ChrootHealth(
    val state: ChrootHealthState,
    val reason: String? = null,
    val updatedAt: Long = System.currentTimeMillis(),
)

/** The app-wide ChrootShellRunner singleton, set by the DI graph once it exists (the workspace module has no DI). */
object ChrootHealthRegistry {
    @Volatile
    var runner: ChrootShellRunner? = null
}
