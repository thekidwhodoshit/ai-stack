package me.rerere.rikkahub.data.db.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import me.rerere.common.android.Log
import me.rerere.rikkahub.data.db.DatabaseMigrationTracker

private const val TAG = "Migration_37_38"

/**
 * 工作区表新增 retrieval_dir 列：检索预步骤与向量索引的根目录（相对 /workspace 的路径，null = 整个
 * /workspace）。
 *
 * 手写而不是 AutoMigration，和 36→37 一样只加一列、不动表里的数据。
 */
val Migration_37_38 = object : Migration(37, 38) {
    override fun migrate(db: SupportSQLiteDatabase) {
        Log.i(TAG, "migrate: start migrate from 37 to 38 (workspace retrieval_dir)")
        DatabaseMigrationTracker.onMigrationStart(37, 38)
        try {
            db.execSQL("ALTER TABLE `workspaces` ADD COLUMN `retrieval_dir` TEXT")
            Log.i(TAG, "migrate: migrate from 37 to 38 success")
        } finally {
            DatabaseMigrationTracker.onMigrationEnd()
        }
    }
}
