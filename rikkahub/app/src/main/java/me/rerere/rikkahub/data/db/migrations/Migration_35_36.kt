package me.rerere.rikkahub.data.db.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import me.rerere.common.android.Log
import me.rerere.rikkahub.data.db.DatabaseMigrationTracker

private const val TAG = "Migration_35_36"

/**
 * 工作区表新增 retrieval_enabled 列（检索预步骤的每个工作区开关，默认 0 = 关闭）。
 *
 * 原本写的是 AutoMigration(35, 36)，数据库升到 37 版后 Room 编译期需要 36.json 来生成这条自动
 * 迁移，而 36 版的 schema JSON 只在 CI 上导出过、仓库里没有（473 构建就是死在 KSP 这一步）。
 * 改成手写迁移，和 36→37 一样。
 */
val Migration_35_36 = object : Migration(35, 36) {
    override fun migrate(db: SupportSQLiteDatabase) {
        Log.i(TAG, "migrate: start migrate from 35 to 36 (workspace retrieval_enabled)")
        DatabaseMigrationTracker.onMigrationStart(35, 36)
        try {
            db.execSQL("ALTER TABLE `workspaces` ADD COLUMN `retrieval_enabled` INTEGER NOT NULL DEFAULT 0")
            Log.i(TAG, "migrate: migrate from 35 to 36 success")
        } finally {
            DatabaseMigrationTracker.onMigrationEnd()
        }
    }
}
