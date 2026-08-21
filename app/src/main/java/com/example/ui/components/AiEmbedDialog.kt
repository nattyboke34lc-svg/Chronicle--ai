package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.model.ChronicleEntity
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.IndigoAccent

enum class AiEmbedFormat(val title: String, val description: String) {
    SYSTEM_PROMPT("System Memory", "Formatted as structured <chronicle_memory> directives for ChatGPT, Claude Projects, or Gemini Custom Instructions."),
    MARKDOWN_CONTEXT("Markdown Notes", "Clean Markdown document optimized for standard chat prompt injection."),
    COMPACT_TOKEN("Token-Dense JSON", "Minified JSON schema ideal for strict token budgets and function payloads.")
}

@Composable
fun AiEmbedDialog(
    chronicles: List<ChronicleEntity>,
    onDismiss: () -> Unit,
    onCopiedFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedFormat by remember { mutableStateOf(AiEmbedFormat.SYSTEM_PROMPT) }
    var onlyStarred by remember { mutableStateOf(false) }

    val activeItems = remember(chronicles, onlyStarred) {
        if (onlyStarred) chronicles.filter { it.isFavorite } else chronicles
    }

    val generatedText = remember(activeItems, selectedFormat) {
        generateAiContext(activeItems, selectedFormat)
    }

    // Rough token estimate (approx 4 chars per token)
    val estimatedTokens = (generatedText.length / 4)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 720.dp)
                .testTag("ai_embed_dialog"),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(IndigoAccent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Embed in Any AI Chat",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Inject your Chronicle memory into ChatGPT, Claude, Gemini, etc.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("ai_embed_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                // Scrollable Controls and Preview
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Format Selection
                    Text(
                        text = "EMBEDDING FORMAT",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AiEmbedFormat.entries.forEach { format ->
                            val isSelected = selectedFormat == format
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedFormat = format },
                                label = { Text(format.title) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = when (format) {
                                            AiEmbedFormat.SYSTEM_PROMPT -> Icons.Default.AutoAwesome
                                            AiEmbedFormat.MARKDOWN_CONTEXT -> Icons.Default.Description
                                            AiEmbedFormat.COMPACT_TOKEN -> Icons.Default.DataObject
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier.testTag("format_chip_${format.name.lowercase()}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Scope Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Scope: ${activeItems.size} chronicles included",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        FilterChip(
                            selected = onlyStarred,
                            onClick = { onlyStarred = !onlyStarred },
                            label = { Text(if (onlyStarred) "Starred Only" else "All Chronicles") },
                            modifier = Modifier.testTag("scope_toggle_starred")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Description Banner
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = selectedFormat.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Preview with token counter
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PREVIEW / PAYLOAD",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "~$estimatedTokens tokens (${generatedText.length} chars)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = CyanAccent
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 140.dp, max = 240.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                            .padding(12.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = generatedText,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                lineHeight = 16.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // How to use in any AI Chat
                    Text(
                        text = "HOW TO USE IN ANY AI CHAT",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "1. Tap 'Copy to Clipboard' below\n2. Open ChatGPT, Claude, Gemini, or any AI app\n3. Paste into the prompt or 'Custom Instructions / System Prompt' to give the AI your complete knowledge context.",
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                // Bottom Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text("Close")
                    }

                    Button(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("Chronicle AI Context", generatedText)
                            clipboard.setPrimaryClip(clip)
                            onCopiedFeedback("Chronicle knowledge copied! Ready to paste into any AI chat.")
                            onDismiss()
                        },
                        modifier = Modifier.testTag("copy_ai_context_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy to Clipboard")
                    }
                }
            }
        }
    }
}

fun generateAiContext(chronicles: List<ChronicleEntity>, format: AiEmbedFormat): String {
    if (chronicles.isEmpty()) {
        return "No chronicles available to embed."
    }

    return when (format) {
        AiEmbedFormat.SYSTEM_PROMPT -> {
            buildString {
                appendLine("<chronicle_personal_knowledge_base>")
                appendLine("The following notes, research hypotheses, projects, and architectural decisions represent the user's active intellectual state. Reference these when answering questions, drafting strategies, or synthesising new ideas.")
                appendLine()
                chronicles.forEachIndexed { index, c ->
                    appendLine("  <chronicle id=\"${c.id}\" type=\"${c.type}\" status=\"${c.status}\">")
                    appendLine("    <title>${c.title}</title>")
                    if (c.summary.isNotBlank()) {
                        appendLine("    <summary>${c.summary}</summary>")
                    }
                    if (c.concepts.isNotBlank()) {
                        appendLine("    <concepts>${c.concepts}</concepts>")
                    }
                    if (c.tags.isNotBlank()) {
                        appendLine("    <tags>${c.tags}</tags>")
                    }
                    if (c.source.isNotBlank()) {
                        appendLine("    <source>${c.source}</source>")
                    }
                    appendLine("    <content>")
                    appendLine("      ${c.content.replace("\n", "\n      ")}")
                    appendLine("    </content>")
                    appendLine("  </chronicle>")
                }
                appendLine("</chronicle_personal_knowledge_base>")
            }
        }

        AiEmbedFormat.MARKDOWN_CONTEXT -> {
            buildString {
                appendLine("# User Knowledge Context (Chronicle AI)")
                appendLine("*Living intellectual repository for AI grounding*")
                appendLine()
                chronicles.forEach { c ->
                    appendLine("## [${c.chronicleType.displayName}] ${c.title}")
                    appendLine("- **Status**: ${c.chronicleStatus.displayName} | **Tags**: ${c.tags.ifBlank { "none" }}")
                    if (c.summary.isNotBlank()) {
                        appendLine("- **Summary**: ${c.summary}")
                    }
                    if (c.concepts.isNotBlank()) {
                        appendLine("- **Concepts**: ${c.concepts}")
                    }
                    if (c.source.isNotBlank()) {
                        appendLine("- **Source**: ${c.source}")
                    }
                    appendLine()
                    appendLine(c.content)
                    appendLine()
                    appendLine("---")
                    appendLine()
                }
            }
        }

        AiEmbedFormat.COMPACT_TOKEN -> {
            buildString {
                appendLine("{")
                appendLine("  \"chronicle_knowledge\": [")
                chronicles.forEachIndexed { index, c ->
                    appendLine("    {")
                    appendLine("      \"id\": ${c.id},")
                    appendLine("      \"title\": \"${escapeJson(c.title)}\",")
                    appendLine("      \"type\": \"${c.type}\",")
                    appendLine("      \"status\": \"${c.status}\",")
                    appendLine("      \"summary\": \"${escapeJson(c.summary)}\",")
                    appendLine("      \"concepts\": \"${escapeJson(c.concepts)}\",")
                    appendLine("      \"tags\": \"${escapeJson(c.tags)}\",")
                    appendLine("      \"content\": \"${escapeJson(c.content)}\"")
                    append("    }")
                    if (index < chronicles.size - 1) append(",")
                    appendLine()
                }
                appendLine("  ]")
                appendLine("}")
            }
        }
    }
}

fun formatSingleChronicleForAi(chronicle: ChronicleEntity): String {
    return buildString {
        appendLine("### [Chronicle: ${chronicle.chronicleType.displayName}] ${chronicle.title}")
        appendLine("Status: ${chronicle.chronicleStatus.displayName} | Tags: ${chronicle.tags.ifBlank { "none" }}")
        if (chronicle.summary.isNotBlank()) {
            appendLine("Summary: ${chronicle.summary}")
        }
        if (chronicle.concepts.isNotBlank()) {
            appendLine("Concepts: ${chronicle.concepts}")
        }
        if (chronicle.source.isNotBlank()) {
            appendLine("Source: ${chronicle.source}")
        }
        appendLine()
        appendLine(chronicle.content)
    }
}

private fun escapeJson(input: String): String {
    return input
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\n", "\\n")
        .replace("\r", "\\r")
        .replace("\t", "\\t")
}
