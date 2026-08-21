package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.ChronicleEntity
import com.example.model.ChronicleStatus
import com.example.model.ChronicleType

@Composable
fun ChronicleEditDialog(
    initialChronicle: ChronicleEntity?,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        type: ChronicleType,
        content: String,
        summary: String,
        tags: String,
        concepts: String,
        status: ChronicleStatus,
        source: String
    ) -> Unit
) {
    var title by remember { mutableStateOf(initialChronicle?.title ?: "") }
    var selectedType by remember { mutableStateOf(initialChronicle?.chronicleType ?: ChronicleType.IDEA) }
    var content by remember { mutableStateOf(initialChronicle?.content ?: "") }
    var summary by remember { mutableStateOf(initialChronicle?.summary ?: "") }
    var tags by remember { mutableStateOf(initialChronicle?.tags ?: "") }
    var concepts by remember { mutableStateOf(initialChronicle?.concepts ?: "") }
    var selectedStatus by remember { mutableStateOf(initialChronicle?.chronicleStatus ?: ChronicleStatus.ACTIVE) }
    var source by remember { mutableStateOf(initialChronicle?.source ?: "") }

    var titleError by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 700.dp)
                .testTag("chronicle_edit_dialog"),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Dialog Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (initialChronicle == null) "Capture New Chronicle" else "Evolve Chronicle",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("edit_dismiss_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Dismiss",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                // Scrollable Form Fields
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Type Selection Chips
                    Text(
                        text = "CHRONICLE TYPE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ChronicleType.entries.forEach { type ->
                            val isSelected = selectedType == type
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedType = type },
                                label = { Text(type.displayName) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = type.getIcon(),
                                        contentDescription = null,
                                        tint = if (isSelected) MaterialTheme.colorScheme.primary else type.color,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier.testTag("select_type_${type.name.lowercase()}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Title
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            if (it.isNotBlank()) titleError = false
                        },
                        label = { Text("Title / Central Insight *") },
                        isError = titleError,
                        supportingText = if (titleError) {
                            { Text("Title is required") }
                        } else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_title"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Content
                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it },
                        label = { Text("Notes, Thought Process, or Research Findings") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 120.dp, max = 220.dp)
                            .testTag("input_content"),
                        maxLines = 10
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Helper extraction action
                    if (content.isNotBlank() && summary.isBlank()) {
                        TextButton(
                            onClick = {
                                // Simple extraction helper: extract first sentence/120 chars as summary
                                val cleanContent = content.trim()
                                val firstSentence = cleanContent.split(Regex("[.!?\n]")).firstOrNull { it.isNotBlank() } ?: cleanContent.take(120)
                                summary = firstSentence.take(150).trim()
                            },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Generate Summary Preview")
                        }
                    }

                    // Summary
                    OutlinedTextField(
                        value = summary,
                        onValueChange = { summary = it },
                        label = { Text("Synthesis / Summary (Optional)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_summary"),
                        maxLines = 3
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Concepts
                    OutlinedTextField(
                        value = concepts,
                        onValueChange = { concepts = it },
                        label = { Text("Key Concepts (comma-separated, e.g. Graph Memory, Vector Search)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_concepts"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Tags
                    OutlinedTextField(
                        value = tags,
                        onValueChange = { tags = it },
                        label = { Text("Tags (comma-separated, e.g. ai, memory, research)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_tags"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Status
                    Text(
                        text = "STATUS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ChronicleStatus.entries.forEach { status ->
                            val isSelected = selectedStatus == status
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedStatus = status },
                                label = { Text(status.displayName) },
                                modifier = Modifier.testTag("select_status_${status.name.lowercase()}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Source
                    OutlinedTextField(
                        value = source,
                        onValueChange = { source = it },
                        label = { Text("Source Attribution (e.g. arXiv, Book, Meeting, Internal)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_source"),
                        singleLine = true
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                // Bottom Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("edit_cancel_btn")
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = {
                            if (title.isBlank()) {
                                titleError = true
                            } else {
                                onSave(
                                    title,
                                    selectedType,
                                    content,
                                    summary,
                                    tags,
                                    concepts,
                                    selectedStatus,
                                    source
                                )
                            }
                        },
                        modifier = Modifier.testTag("edit_save_btn")
                    ) {
                        Text(if (initialChronicle == null) "Capture" else "Save Changes")
                    }
                }
            }
        }
    }
}
