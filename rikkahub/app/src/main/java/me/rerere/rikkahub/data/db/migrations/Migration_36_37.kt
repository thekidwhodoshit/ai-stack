package me.rerere.rikkahub.data.db.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import me.rerere.common.android.Log
import me.rerere.rikkahub.data.db.DatabaseMigrationTracker

private const val TAG = "Migration_36_37"

/**
 * 工作区表新增 retrieval_embedding_model 列：每个工作区向量检索用的嵌入模型（Model.id 的字符串，
 * null = 只有关键词预步骤）。
 *
 * 手写而不是 AutoMigration：36 版的 schema JSON 只在 CI 上导出过，仓库里没有 36.json，
 * AutoMigration(36, 37) 在编译期需要它。只加一列，不改动表里的数据。
 */
val Migration_36_37 = object : Migration(36, 37) {
    override fun migrate(db: SupportSQLiteDatabase) {
        Log.i(TAG, "migrate: start migrate from 36 to 37 (workspace retrieval_embedding_model)")
        DatabaseMigrationTracker.onMigrationStart(36, 37)
        try {
            db.execSQL("ALTER TABLE `workspaces` ADD COLUMN `retrieval_embedding_model` TEXT")
            Log.i(TAG, "migrate: migrate from 36 to 37 success")
        } finally {
            DatabaseMigrationTracker.onMigrationEnd()
        }
    }
}
