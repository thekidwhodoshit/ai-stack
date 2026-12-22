package me.rerere.rikkahub.data.db.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import me.rerere.common.android.Log
import me.rerere.rikkahub.data.db.DatabaseMigrationTracker

private const val TAG = "Migration_39_40"

/**
 * 工作区表新增 chroot_fallback_enabled 列：chroot 失败时是否回落到 PRoot（默认 1 = 回落，
 * 保持现有行为；0 = 直接报错）。
 *
 * 手写而不是 AutoMigration，和 38→39 一样只加一列、不动表里的数据。
 */
val Migration_39_40 = object : Migration(39, 40) {
    override fun migrate(db: SupportSQLiteDatabase) {
        Log.i(TAG, "migrate: start migrate from 39 to 40 (workspace chroot_fallback_enabled)")
        DatabaseMigrationTracker.onMigrationStart(39, 40)
        try {
            db.execSQL("ALTER TABLE `workspaces` ADD COLUMN `chroot_fallback_enabled` INTEGER NOT NULL DEFAULT 1")
            Log.i(TAG, "migrate: migrate from 39 to 40 success")
        } finally {
            DatabaseMigrationTracker.onMigrationEnd()
        }
    }
}
