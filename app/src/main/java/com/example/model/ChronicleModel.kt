package com.example.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Science
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.ui.theme.DecisionColor
import com.example.ui.theme.ExperimentColor
import com.example.ui.theme.GoalColor
import com.example.ui.theme.IdeaColor
import com.example.ui.theme.JournalColor
import com.example.ui.theme.LearningColor
import com.example.ui.theme.ProjectColor
import com.example.ui.theme.QuestionColor
import com.example.ui.theme.ResearchColor

enum class ChronicleType(
    val displayName: String,
    val color: Color
) {
    IDEA("Idea", IdeaColor),
    RESEARCH("Research", ResearchColor),
    PROJECT("Project", ProjectColor),
    LEARNING("Learning", LearningColor),
    DECISION("Decision", DecisionColor),
    JOURNAL("Journal", JournalColor),
    QUESTION("Question", QuestionColor),
    EXPERIMENT("Experiment", ExperimentColor),
    GOAL("Goal", GoalColor);

    fun getIcon(): ImageVector = when (this) {
        IDEA -> Icons.Default.Lightbulb
        RESEARCH -> Icons.Default.Science
        PROJECT -> Icons.Default.Assignment
        LEARNING -> Icons.Default.MenuBook
        DECISION -> Icons.Default.Gavel
        JOURNAL -> Icons.Default.AutoAwesome
        QUESTION -> Icons.Default.HelpOutline
        EXPERIMENT -> Icons.Default.Science
        GOAL -> Icons.Default.Flag
    }

    companion object {
        fun fromString(value: String): ChronicleType {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: IDEA
        }
    }
}

enum class ChronicleStatus(val displayName: String) {
    ACTIVE("Active"),
    DEVELOPING("Developing"),
    VALIDATED("Validated"),
    PAUSED("Paused"),
    COMPLETED("Completed"),
    ARCHIVED("Archived");

    companion object {
        fun fromString(value: String): ChronicleStatus {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: ACTIVE
        }
    }
}

@Entity(tableName = "chronicles")
data class ChronicleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val type: String = ChronicleType.IDEA.name,
    val content: String,
    val summary: String = "",
    val tags: String = "",       // Comma separated e.g. "ai, memory, research"
    val concepts: String = "",   // Extracted concepts e.g. "knowledge graph, reasoning"
    val status: String = ChronicleStatus.ACTIVE.name,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val source: String = "",
    val metadata: String = "",
    val syncState: String = SyncState.SYNCED.name,
    val cloudId: String = "",
    val lastSyncedAt: Long = System.currentTimeMillis(),
    val userId: String = "usr_chronicle_9281a",
    val remoteVersion: Int = 1
) {
    val syncStatus: SyncState
        get() = SyncState.fromString(syncState)
    val chronicleType: ChronicleType
        get() = ChronicleType.fromString(type)

    val chronicleStatus: ChronicleStatus
        get() = ChronicleStatus.fromString(status)

    val tagList: List<String>
        get() = if (tags.isBlank()) emptyList() else tags.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    val conceptList: List<String>
        get() = if (concepts.isBlank()) emptyList() else concepts.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}
