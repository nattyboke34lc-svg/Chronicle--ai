package com.example.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.SyncProblem
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.room.Entity
import androidx.room.PrimaryKey

enum class SyncState(
    val displayName: String,
    val color: Color
) {
    SYNCED("Synced", Color(0xFF10B981)),
    SAVING("Saving...", Color(0xFF00E5FF)),
    SYNC_PENDING("Sync Pending", Color(0xFFF59E0B)),
    SYNC_FAILED("Sync Failed", Color(0xFFEF4444)),
    LOCAL_ONLY("Local Only", Color(0xFF94A3B8)),
    CONFLICT("Conflict Detected", Color(0xFFEC4899));

    fun getIcon(): ImageVector = when (this) {
        SYNCED -> Icons.Default.CloudDone
        SAVING -> Icons.Default.CloudUpload
        SYNC_PENDING -> Icons.Default.CloudQueue
        SYNC_FAILED -> Icons.Default.ErrorOutline
        LOCAL_ONLY -> Icons.Default.CloudOff
        CONFLICT -> Icons.Default.SyncProblem
    }

    companion object {
        fun fromString(value: String): SyncState {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: SYNCED
        }
    }
}

data class CloudUserProfile(
    val email: String = "frayncaiz200@gmail.com",
    val userId: String = "usr_chronicle_9281a",
    val displayName: String = "Lead Architect",
    val workspaceId: String = "ws_chronicle_core",
    val workspaceName: String = "Chronicle Intelligence Workspace",
    val lastSyncTimestamp: Long = System.currentTimeMillis(),
    val totalCloudRecords: Int = 0
)

@Entity(tableName = "sync_audit_logs")
data class SyncAuditLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val action: String, // e.g. "AUTO_SAVE", "PROMOTE_CANONICAL", "CLOUD_PULL", "CONFLICT_RESOLVED"
    val entityType: String, // "SPECIFICATION", "CONVERSATION", "CHRONICLE", "BRIEF"
    val entityTitle: String,
    val syncState: String = SyncState.SYNCED.name,
    val details: String = "",
    val userId: String = "usr_chronicle_9281a"
)

data class ConflictRecord(
    val id: String,
    val entityType: String,
    val title: String,
    val localContent: String,
    val remoteContent: String,
    val localTimestamp: Long,
    val remoteTimestamp: Long,
    val localVersion: Int,
    val remoteVersion: Int,
    val conflictReason: String
)
