package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.ChronicleStatus
import com.example.model.ChronicleType
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CyanGlow

@Composable
fun FilterBar(
    selectedType: ChronicleType?,
    selectedStatus: ChronicleStatus?,
    selectedTag: String?,
    onlyFavorites: Boolean,
    allTags: List<String>,
    onTypeSelected: (ChronicleType?) -> Unit,
    onStatusSelected: (ChronicleStatus?) -> Unit,
    onTagSelected: (String?) -> Unit,
    onToggleFavorites: () -> Unit,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val hasActiveFilter = selectedType != null || selectedStatus != null || selectedTag != null || onlyFavorites

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Clear filter chip if any active
        if (hasActiveFilter) {
            FilterChip(
                selected = true,
                onClick = onClearFilters,
                label = { Text("Reset Filters") },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear all filters",
                        modifier = Modifier.size(16.dp)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.errorContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onErrorContainer
                ),
                modifier = Modifier.testTag("filter_clear")
            )
        }

        // Favorites chip
        FilterChip(
            selected = onlyFavorites,
            onClick = onToggleFavorites,
            label = { Text("Starred") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = if (onlyFavorites) AmberAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            },
            modifier = Modifier.testTag("filter_favorites")
        )

        // Type filter chips
        ChronicleType.entries.forEach { type ->
            val isSelected = selectedType == type
            FilterChip(
                selected = isSelected,
                onClick = { onTypeSelected(type) },
                label = { Text(type.displayName) },
                leadingIcon = {
                    Icon(
                        imageVector = type.getIcon(),
                        contentDescription = null,
                        tint = if (isSelected) MaterialTheme.colorScheme.primary else type.color,
                        modifier = Modifier.size(16.dp)
                    )
                },
                modifier = Modifier.testTag("filter_type_${type.name.lowercase()}")
            )
        }

        // Status filter chips
        ChronicleStatus.entries.forEach { status ->
            val isSelected = selectedStatus == status
            FilterChip(
                selected = isSelected,
                onClick = { onStatusSelected(status) },
                label = { Text(status.displayName) },
                modifier = Modifier.testTag("filter_status_${status.name.lowercase()}")
            )
        }

        // Tags filter chips
        allTags.forEach { tag ->
            val isSelected = selectedTag.equals(tag, ignoreCase = true)
            FilterChip(
                selected = isSelected,
                onClick = { onTagSelected(if (isSelected) null else tag) },
                label = { Text("#$tag") },
                modifier = Modifier.testTag("filter_tag_$tag")
            )
        }
    }
}
