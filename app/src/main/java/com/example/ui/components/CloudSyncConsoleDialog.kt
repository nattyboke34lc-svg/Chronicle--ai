package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SyncProblem
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.CloudUserProfile
import com.example.model.ConflictRecord
import com.example.model.SyncAuditLogEntity
import com.example.model.SyncState
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CloudSyncConsoleDialog(
    syncState: SyncState,
    isOnline: Boolean,
    userProfile: CloudUserProfile,
    activeConflicts: List<ConflictRecord>,
    lastSyncTimestamp: Long,
    auditLogs: List<SyncAuditLogEntity>,
    onTriggerSync: () -> Unit,
    onToggleOnline: () -> Unit,
    onOpenConflictCenter: () -> Unit,
    onSimulateConflict: () -> Unit,
    onExportBackup: suspend () -> String,
    onClearLogs: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val timeFormat = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
    val fullTimeFormat = remember { SimpleDateFormat("MMM d, yyyy • HH:mm:ss", Locale.getDefault()) }
    var selectedTab by remember { mutableIntStateOf(0) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, Color(0xFF334155), RoundedCornerShape(24.dp))
                .testTag("cloud_sync_console_dialog"),
            color = Color(0xFF0F172A),
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                // Console Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF1E293B)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudSync,
                                contentDescription = null,
                                tint = Color(0xFF00E5FF),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Cloud Persistence Console",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Automated Synchronization & Account State",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_cloud_console")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF94A3B8))
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Account & Workspace Status Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.AccountCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF6366F1),
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = userProfile.email,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = "${userProfile.displayName} • ${userProfile.workspaceName}",
                                        color = Color(0xFF94A3B8),
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            // Online / Offline Toggle
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (isOnline) "Online" else "Offline",
                                    color = if (isOnline) Color(0xFF10B981) else Color(0xFF94A3B8),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Switch(
                                    checked = isOnline,
                                    onCheckedChange = { onToggleOnline() },
                                    modifier = Modifier.testTag("toggle_online_offline"),
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color(0xFF10B981),
                                        checkedTrackColor = Color(0xFF064E3B),
                                        uncheckedThumbColor = Color(0xFF64748B),
                                        uncheckedTrackColor = Color(0xFF1E293B)
                                    )
                                )
                            }
                        }

                        Divider(color = Color(0xFF334155), modifier = Modifier.padding(vertical = 8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    syncState.getIcon(),
                                    contentDescription = null,
                                    tint = syncState.color,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "State: ${syncState.displayName}",
                                    color = syncState.color,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                text = "Last synced: ${fullTimeFormat.format(Date(lastSyncTimestamp))}",
                                color = Color(0xFF64748B),
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Conflict Banner (if conflicts exist)
                if (activeConflicts.isNotEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF3B1527)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFEC4899), RoundedCornerShape(12.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.SyncProblem, contentDescription = null, tint = Color(0xFFF472B6))
                                Column {
                                    Text(
                                        text = "${activeConflicts.size} Version Conflict Detected",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        text = "Remote device made diverging changes",
                                        color = Color(0xFFF472B6),
                                        fontSize = 10.sp
                                    )
                                }
                            }
                            Button(
                                onClick = onOpenConflictCenter,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("open_conflict_center_button")
                            ) {
                                Text("Resolve", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                // Tab Switcher
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color(0xFF1E293B),
                    contentColor = Color(0xFF00E5FF),
                    indicator = { tabPositions ->
                        TabRowDefaults.Indicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = Color(0xFF00E5FF),
                            height = 2.dp
                        )
                    },
                    modifier = Modifier.clip(RoundedCornerShape(8.dp))
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.Lan, contentDescription = null, modifier = Modifier.size(14.dp))
                                Text("Pipeline & Actions", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(14.dp))
                                Text("Audit Ledger (${auditLogs.size})", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Tab Content
                when (selectedTab) {
                    0 -> {
                        // Pipeline Visualizer & Actions
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Text(
                                    text = "AUTOMATIC PERSISTENCE PIPELINE",
                                    color = Color(0xFF64748B),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))

                                // Pipeline Steps
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF161F30)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        PipelineStepRow(
                                            number = "1",
                                            title = "User Action / Conversational Capture",
                                            detail = "User types or external AI chat shares an idea / prompt",
                                            isActive = true,
                                            color = Color(0xFF00E5FF)
                                        )
                                        PipelineStepRow(
                                            number = "2",
                                            title = "Local State & Room SQLite",
                                            detail = "Instant zero-latency storage on device with reactive Flow",
                                            isActive = true,
                                            color = Color(0xFF6366F1)
                                        )
                                        PipelineStepRow(
                                            number = "3",
                                            title = "Intelligence Validation & Debouncing",
                                            detail = "Batches rapid keystrokes, structures entities into canonical schema",
                                            isActive = true,
                                            color = Color(0xFF8B5CF6)
                                        )
                                        PipelineStepRow(
                                            number = "4",
                                            title = "Cloud Persistence Storage",
                                            detail = if (isOnline) "Encrypted cloud database write with isolation" else "Paused: Local buffer queued until network returns",
                                            isActive = isOnline,
                                            color = if (isOnline) Color(0xFF10B981) else Color(0xFFF59E0B)
                                        )
                                        PipelineStepRow(
                                            number = "5",
                                            title = "Cloud Checksum & Lineage Confirmation",
                                            detail = "Remote version acknowledged, sync state verified",
                                            isActive = isOnline && syncState == SyncState.SYNCED,
                                            color = Color(0xFF10B981)
                                        )
                                    }
                                }
                            }

                            item {
                                Text(
                                    text = "SYNC & BACKUP OPERATIONS",
                                    color = Color(0xFF64748B),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    // Manual Sync
                                    Button(
                                        onClick = onTriggerSync,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("force_cloud_sync_button"),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF)),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(Icons.Default.Refresh, contentDescription = null, tint = Color(0xFF0F172A), modifier = Modifier.size(16.dp))
                                            Text("Force Full Cloud Sync & Verify", color = Color(0xFF0F172A), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                    }

                                    // Simulate Conflict (Test button)
                                    OutlinedButton(
                                        onClick = onSimulateConflict,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("simulate_conflict_button"),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(Icons.Default.Science, contentDescription = null, tint = Color(0xFFF472B6), modifier = Modifier.size(16.dp))
                                            Text("Simulate Multi-Device Conflict", color = Color(0xFFF472B6), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                        }
                                    }

                                    // Export Cloud Backup JSON
                                    OutlinedButton(
                                        onClick = {
                                            coroutineScope.launch {
                                                val json = onExportBackup()
                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                clipboard.setPrimaryClip(ClipData.newPlainText("Chronicle Cloud Backup", json))

                                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "application/json"
                                                    putExtra(Intent.EXTRA_SUBJECT, "Chronicle AI Cloud Backup")
                                                    putExtra(Intent.EXTRA_TEXT, json)
                                                }
                                                context.startActivity(Intent.createChooser(shareIntent, "Share Cloud Backup"))
                                                Toast.makeText(context, "Cloud backup copied to clipboard & share sheet opened", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("export_cloud_backup_button"),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(Icons.Default.Download, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(16.dp))
                                            Text("Export Cloud Archive (JSON)", color = Color(0xFF10B981), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    1 -> {
                        // Audit Ledger list
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "RECENT SYNC ACTIVITY",
                                    color = Color(0xFF64748B),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                IconButton(
                                    onClick = onClearLogs,
                                    modifier = Modifier.size(28.dp).testTag("clear_audit_logs")
                                ) {
                                    Icon(Icons.Default.DeleteSweep, contentDescription = "Clear logs", tint = Color(0xFF64748B), modifier = Modifier.size(16.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))

                            if (auditLogs.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("No sync events recorded yet.", color = Color(0xFF64748B), fontSize = 12.sp)
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(auditLogs, key = { it.id }) { log ->
                                        AuditLogRow(log = log, timeFormat = timeFormat)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PipelineStepRow(
    number: String,
    title: String,
    detail: String,
    isActive: Boolean,
    color: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(if (isActive) color else Color(0xFF334155)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number,
                color = if (isActive) Color(0xFF0F172A) else Color(0xFF94A3B8),
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = if (isActive) Color.White else Color(0xFF94A3B8),
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp
            )
            Text(
                text = detail,
                color = Color(0xFF64748B),
                fontSize = 10.sp,
                lineHeight = 13.sp
            )
        }
    }
}

@Composable
private fun AuditLogRow(
    log: SyncAuditLogEntity,
    timeFormat: SimpleDateFormat
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF161F30)),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val (badgeBg, badgeText) = when (log.action) {
                "AUTO_PERSIST_CONFIRMED" -> Pair(Color(0xFF064E3B), Color(0xFF10B981))
                "PROMOTE_CANONICAL" -> Pair(Color(0xFF3B1D54), Color(0xFFA78BFA))
                "QUEUED_OFFLINE" -> Pair(Color(0xFF3D2E0B), Color(0xFFFBBF24))
                "CONFLICT_DETECTED" -> Pair(Color(0xFF3B1527), Color(0xFFF472B6))
                "CONFLICT_RESOLVED" -> Pair(Color(0xFF064E3B), Color(0xFF34D399))
                "SYNC_FAILED" -> Pair(Color(0xFF3B1212), Color(0xFFF87171))
                else -> Pair(Color(0xFF1E293B), Color(0xFF38BDF8))
            }

            Surface(
                color = badgeBg,
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = log.action.take(14),
                    color = badgeText,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = log.entityTitle,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                    Text(
                        text = timeFormat.format(Date(log.timestamp)),
                        color = Color(0xFF64748B),
                        fontSize = 9.sp
                    )
                }
                if (log.details.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = log.details,
                        color = Color(0xFF94A3B8),
                        fontSize = 10.sp,
                        lineHeight = 13.sp
                    )
                }
            }
        }
    }
}
