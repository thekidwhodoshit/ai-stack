package me.rerere.rikkahub.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import me.rerere.rikkahub.data.db.entity.WorkspaceEntity

@Dao
interface WorkspaceDAO {
    @Query("SELECT * FROM workspaces ORDER BY updated_at DESC")
    fun listFlow(): Flow<List<WorkspaceEntity>>

    @Query("SELECT * FROM workspaces WHERE id = :id")
    suspend fun getById(id: String): WorkspaceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(workspace: WorkspaceEntity)

    @Query("SELECT * FROM workspaces")
    suspend fun getAll(): List<WorkspaceEntity>

    @Query("UPDATE workspaces SET shell_status = :shellStatus, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateShellStatus(id: String, shellStatus: String, updatedAt: Long): Int

    @Query("UPDATE workspaces SET shell_compatibility_mode = :enabled, updated_at = :updatedAt WHERE id = :id")
    suspend fun setShellCompatibilityMode(id: String, enabled: Boolean, updatedAt: Long): Int

    @Query("UPDATE workspaces SET retrieval_enabled = :enabled, updated_at = :updatedAt WHERE id = :id")
    suspend fun setRetrievalEnabled(id: String, enabled: Boolean, updatedAt: Long): Int

    @Query("UPDATE workspaces SET retrieval_embedding_model = :modelId, updated_at = :updatedAt WHERE id = :id")
    suspend fun setRetrievalEmbeddingModel(id: String, modelId: String?, updatedAt: Long): Int

    @Query("UPDATE workspaces SET retrieval_dir = :dir, updated_at = :updatedAt WHERE id = :id")
    suspend fun setRetrievalDir(id: String, dir: String?, updatedAt: Long): Int

    @Query("UPDATE workspaces SET chroot_enabled = :enabled, updated_at = :updatedAt WHERE id = :id")
    suspend fun setChrootEnabled(id: String, enabled: Boolean, updatedAt: Long): Int

    @Query("UPDATE workspaces SET chroot_fallback_enabled = :enabled, updated_at = :updatedAt WHERE id = :id")
    suspend fun setChrootFallbackEnabled(id: String, enabled: Boolean, updatedAt: Long): Int

    @Query("DELETE FROM workspaces WHERE id = :id")
    suspend fun deleteById(id: String): Int
}
