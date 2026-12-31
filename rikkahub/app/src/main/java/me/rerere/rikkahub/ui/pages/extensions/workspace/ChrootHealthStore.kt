package me.rerere.rikkahub.ui.pages.extensions.workspace

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import me.rerere.workspace.ChrootHealth

/** 工作区页 chroot 健康行的进程内状态: 每次判定 (调用路径 / Check 按钮) 都写进来。 */
object ChrootHealthStore {
    private val _health = MutableStateFlow<Map<String, ChrootHealth>>(emptyMap())
    val health = _health

    fun onHealth(root: String, health: ChrootHealth) {
        _health.update { it + (root to health) }
    }
}
