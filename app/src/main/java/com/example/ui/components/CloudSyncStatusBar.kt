package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.SyncProblem
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SyncState

@Composable
fun CloudSyncStatusBar(
    syncState: SyncState,
    isOnline: Boolean,
    conflictCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    val (bgColor, contentColor, statusLabel) = when {
        conflictCount > 0 || syncState == SyncState.CONFLICT -> Triple(
            Color(0xFF3B1527),
            Color(0xFFF472B6),
            "Conflict ($conflictCount)"
        )
        !isOnline -> Triple(
            Color(0xFF23272F),
            Color(0xFF94A3B8),
            "Offline (Queued)"
        )
        syncState == SyncState.SAVING -> Triple(
            Color(0xFF0C2B38),
            Color(0xFF00E5FF),
            "Saving to Cloud..."
        )
        syncState == SyncState.SYNC_PENDING -> Triple(
            Color(0xFF2C2411),
            Color(0xFFF59E0B),
            "Sync Pending"
        )
        syncState == SyncState.SYNC_FAILED -> Triple(
            Color(0xFF331414),
            Color(0xFFEF4444),
            "Sync Failed"
        )
        else -> Triple(
            Color(0xFF0F2D20),
            Color(0xFF10B981),
            "Cloud Synced"
        )
    }

    val animatedBg by animateColorAsState(targetValue = bgColor, label = "bg")
    val animatedContent by animateColorAsState(targetValue = contentColor, label = "content")

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("cloud_sync_status_bar"),
        color = animatedBg,
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Pulse or status dot
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(animatedContent)
                    .alpha(if (syncState == SyncState.SAVING) pulseAlpha else 1f)
            )

            // Icon
            val icon = when {
                conflictCount > 0 || syncState == SyncState.CONFLICT -> Icons.Default.SyncProblem
                !isOnline -> Icons.Default.CloudOff
                syncState == SyncState.SAVING -> Icons.Default.CloudUpload
                syncState == SyncState.SYNC_PENDING -> Icons.Default.CloudQueue
                syncState == SyncState.SYNC_FAILED -> Icons.Default.ErrorOutline
                else -> Icons.Default.CloudDone
            }

            Icon(
                imageVector = icon,
                contentDescription = statusLabel,
                tint = animatedContent,
                modifier = Modifier.size(14.dp)
            )

            Text(
                text = statusLabel,
                color = animatedContent,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.2.sp
            )
        }
    }
}
