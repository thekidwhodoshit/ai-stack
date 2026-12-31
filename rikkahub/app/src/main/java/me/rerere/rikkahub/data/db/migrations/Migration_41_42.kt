package me.rerere.rikkahub.data.db.migrations

import androidx.room.DeleteColumn
import androidx.room.migration.AutoMigrationSpec

/** chroot 移除 (2026-12-31): 工作区表丢掉 chroot_enabled / chroot_fallback_enabled 两列 */
@DeleteColumn.Entries(
    DeleteColumn(tableName = "workspaces", columnName = "chroot_enabled"),
    DeleteColumn(tableName = "workspaces", columnName = "chroot_fallback_enabled"),
)
class Migration_41_42 : AutoMigrationSpec
