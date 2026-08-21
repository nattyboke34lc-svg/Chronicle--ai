package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.model.SyncAuditLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SyncDao {

    @Query("SELECT * FROM sync_audit_logs ORDER BY timestamp DESC LIMIT 100")
    fun getRecentAuditLogs(): Flow<List<SyncAuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: SyncAuditLogEntity): Long

    @Query("DELETE FROM sync_audit_logs")
    suspend fun clearLogs()

    @Query("SELECT COUNT(*) FROM chronicles WHERE syncState = 'SYNC_PENDING' OR syncState = 'SAVING'")
    fun getPendingChroniclesCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM structured_intelligence WHERE syncState = 'SYNC_PENDING' OR syncState = 'SAVING'")
    fun getPendingIntelligenceCount(): Flow<Int>

    @Query("UPDATE chronicles SET syncState = :syncState, lastSyncedAt = :lastSyncedAt WHERE id = :id")
    suspend fun updateChronicleSyncState(id: Long, syncState: String, lastSyncedAt: Long)

    @Query("UPDATE structured_intelligence SET syncState = :syncState, lastSyncedAt = :lastSyncedAt WHERE id = :id")
    suspend fun updateIntelligenceSyncState(id: Long, syncState: String, lastSyncedAt: Long)

    @Query("UPDATE conversation_messages SET syncState = :syncState, lastSyncedAt = :lastSyncedAt WHERE id = :id")
    suspend fun updateMessageSyncState(id: Long, syncState: String, lastSyncedAt: Long)
}
