package me.rerere.rikkahub.data.db.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import me.rerere.common.android.Log
import me.rerere.rikkahub.data.db.DatabaseMigrationTracker

private const val TAG = "Migration_38_39"

/**
 * 工作区表新增 chroot_enabled 列：该工作区是否走 chroot 执行（默认 0 = 关闭，全部走 PRoot）。
 *
 * 手写而不是 AutoMigration，和 36→37、37→38 一样只加一列、不动表里的数据。
 */
val Migration_38_39 = object : Migration(38, 39) {
    override fun migrate(db: SupportSQLiteDatabase) {
        Log.i(TAG, "migrate: start migrate from 38 to 39 (workspace chroot_enabled)")
        DatabaseMigrationTracker.onMigrationStart(38, 39)
        try {
            db.execSQL("ALTER TABLE `workspaces` ADD COLUMN `chroot_enabled` INTEGER NOT NULL DEFAULT 0")
            Log.i(TAG, "migrate: migrate from 38 to 39 success")
        } finally {
            DatabaseMigrationTracker.onMigrationEnd()
        }
    }
}
