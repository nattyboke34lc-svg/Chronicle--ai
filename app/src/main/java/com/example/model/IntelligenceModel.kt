package com.example.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Update
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.room.Entity
import androidx.room.PrimaryKey
import org.json.JSONArray
import org.json.JSONObject

enum class IntelligenceType(
    val code: String,
    val displayName: String,
    val color: Color
) {
    FEATURE("FEAT", "Feature Idea", Color(0xFF00E5FF)),
    REQUIREMENT("REQ", "Product Requirement", Color(0xFF6366F1)),
    DESIGN_DECISION("DDEC", "Design Decision", Color(0xFFEC4899)),
    TECHNICAL_DECISION("TDEC", "Technical Decision", Color(0xFF8B5CF6)),
    PREFERENCE("PREF", "User Preference", Color(0xFFF472B6)),
    PROBLEM("PROB", "Problem / Pain Point", Color(0xFFEF4444)),
    SOLUTION("SOL", "Proposed Solution", Color(0xFF10B981)),
    QUESTION("QSTN", "Open Question", Color(0xFFF59E0B)),
    ASSUMPTION("ASSM", "Assumption", Color(0xFFFBBF24)),
    CONSTRAINT("CNST", "Constraint", Color(0xFFE11D48)),
    DEPENDENCY("DPND", "Dependency", Color(0xFF38BDF8)),
    RISK("RISK", "Risk", Color(0xFFDC2626)),
    RESEARCH_TOPIC("RSRCH", "Research Topic", Color(0xFF06B6D4)),
    OPEN_DECISION("ODEC", "Open Decision", Color(0xFFD97706)),
    CHANGE_PROPOSAL("CHG", "Change Proposal", Color(0xFFA855F7)),
    REJECTED_IDEA("RJCT", "Rejected Approach", Color(0xFF64748B)),
    FUTURE_IDEA("FUTR", "Future Possibility", Color(0xFF3B82F6)),
    TASK("TASK", "Implementation Task", Color(0xFF14B8A6));

    fun getIcon(): ImageVector = when (this) {
        FEATURE -> Icons.Default.RocketLaunch
        REQUIREMENT -> Icons.Default.FactCheck
        DESIGN_DECISION -> Icons.Default.AutoAwesome
        TECHNICAL_DECISION -> Icons.Default.Gavel
        PREFERENCE -> Icons.Default.Favorite
        PROBLEM -> Icons.Default.ReportProblem
        SOLUTION -> Icons.Default.CheckCircle
        QUESTION -> Icons.Default.HelpOutline
        ASSUMPTION -> Icons.Default.Psychology
        CONSTRAINT -> Icons.Default.Lock
        DEPENDENCY -> Icons.Default.CompareArrows
        RISK -> Icons.Default.BugReport
        RESEARCH_TOPIC -> Icons.Default.Science
        OPEN_DECISION -> Icons.Default.PendingActions
        CHANGE_PROPOSAL -> Icons.Default.Update
        REJECTED_IDEA -> Icons.Default.Block
        FUTURE_IDEA -> Icons.Default.Lightbulb
        TASK -> Icons.Default.Build
    }

    companion object {
        fun fromString(value: String): IntelligenceType {
            return entries.find { it.name.equals(value, ignoreCase = true) || it.code.equals(value, ignoreCase = true) } ?: FEATURE
        }
    }
}

enum class IntelligenceState(val displayName: String, val color: Color) {
    RAW("Raw", Color(0xFF94A3B8)),
    DETECTED("Detected", Color(0xFF38BDF8)),
    REVIEW("In Review", Color(0xFFF59E0B)),
    ACCEPTED("Accepted", Color(0xFF10B981)),
    CANONICAL("Canonical Spec", Color(0xFF8B5CF6)),
    IMPLEMENTED("Implemented", Color(0xFF059669)),
    REJECTED("Rejected", Color(0xFF64748B)),
    ARCHIVED("Archived", Color(0xFF475569));

    val isCanonical: Boolean
        get() = this == CANONICAL || this == IMPLEMENTED

    companion object {
        fun fromString(value: String): IntelligenceState {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: DETECTED
        }
    }
}

enum class IntelligencePriority(val displayName: String, val color: Color) {
    LOW("Low", Color(0xFF94A3B8)),
    MEDIUM("Medium", Color(0xFF38BDF8)),
    HIGH("High", Color(0xFFF59E0B)),
    CRITICAL("Critical", Color(0xFFEF4444));

    companion object {
        fun fromString(value: String): IntelligencePriority {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: MEDIUM
        }
    }
}

enum class RelationshipType(val verb: String, val symbol: String) {
    SUPPORTS("supports", "──►"),
    DEPENDS_ON("depends on", "──►"),
    CONFLICTS_WITH("conflicts with", "──⚡"),
    GENERATED_FROM("generated from", "◄──"),
    IMPLEMENTS("implements", "──►"),
    SUPERSEDES("supersedes", "──►"),
    RELATES_TO("relates to", "───");

    companion object {
        fun fromString(value: String): RelationshipType {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: RELATES_TO
        }
    }
}

data class RelationshipEdge(
    val targetCanonicalId: String,
    val targetTitle: String,
    val relationType: RelationshipType
)

data class VersionRecord(
    val version: Int,
    val timestamp: Long,
    val changeNote: String,
    val previousTitle: String,
    val previousDescription: String
)

@Entity(tableName = "structured_intelligence")
data class StructuredIntelligenceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val canonicalId: String, // e.g. "FEAT-104", "SPEC-038", "DEC-012"
    val type: String = IntelligenceType.FEATURE.name,
    val title: String,
    val goal: String = "",
    val description: String = "",
    val rationale: String = "",
    val requirementsJson: String = "[]",
    val constraintsJson: String = "[]",
    val dependenciesJson: String = "[]",
    val relatedItemsJson: String = "[]",
    val state: String = IntelligenceState.DETECTED.name,
    val priority: String = IntelligencePriority.MEDIUM.name,
    val confidence: Float = 0.85f,
    val confidenceReasoning: String = "",
    val sourceConversationSnippet: String = "",
    val sourceConversationId: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val version: Int = 1,
    val versionHistoryJson: String = "[]",
    val syncState: String = SyncState.SYNCED.name,
    val cloudId: String = "",
    val lastSyncedAt: Long = System.currentTimeMillis(),
    val userId: String = "usr_chronicle_9281a",
    val remoteVersion: Int = 1
) {
    val syncStatus: SyncState
        get() = SyncState.fromString(syncState)
    val intelligenceType: IntelligenceType
        get() = IntelligenceType.fromString(type)

    val intelligenceState: IntelligenceState
        get() = IntelligenceState.fromString(state)

    val intelligencePriority: IntelligencePriority
        get() = IntelligencePriority.fromString(priority)

    val requirementsList: List<String>
        get() = try {
            val arr = JSONArray(requirementsJson.ifBlank { "[]" })
            List(arr.length()) { arr.getString(it) }
        } catch (_: Exception) {
            emptyList()
        }

    val constraintsList: List<String>
        get() = try {
            val arr = JSONArray(constraintsJson.ifBlank { "[]" })
            List(arr.length()) { arr.getString(it) }
        } catch (_: Exception) {
            emptyList()
        }

    val dependenciesList: List<String>
        get() = try {
            val arr = JSONArray(dependenciesJson.ifBlank { "[]" })
            List(arr.length()) { arr.getString(it) }
        } catch (_: Exception) {
            emptyList()
        }

    val relationshipEdges: List<RelationshipEdge>
        get() = try {
            val arr = JSONArray(relatedItemsJson.ifBlank { "[]" })
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                RelationshipEdge(
                    targetCanonicalId = obj.optString("targetCanonicalId", ""),
                    targetTitle = obj.optString("targetTitle", ""),
                    relationType = RelationshipType.fromString(obj.optString("relationType", "RELATES_TO"))
                )
            }
        } catch (_: Exception) {
            emptyList()
        }

    val versionHistory: List<VersionRecord>
        get() = try {
            val arr = JSONArray(versionHistoryJson.ifBlank { "[]" })
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                VersionRecord(
                    version = obj.optInt("version", 1),
                    timestamp = obj.optLong("timestamp", 0L),
                    changeNote = obj.optString("changeNote", ""),
                    previousTitle = obj.optString("previousTitle", ""),
                    previousDescription = obj.optString("previousDescription", "")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
}

enum class ReasoningMode(
    val id: String,
    val displayName: String,
    val description: String,
    val tagLabel: String
) {
    DEEP_REASONING(
        "DEEP_REASONING",
        "Deep Reasoning",
        "Chain-of-thought deliberation, first-principles logic & trade-offs",
        "CoT Thinking"
    ),
    SYSTEM_ARCHITECTURE(
        "SYSTEM_ARCHITECTURE",
        "Architecture",
        "System contracts, database schemas, state machines & diagrams",
        "System Design"
    ),
    CODE_PRECISION(
        "CODE_PRECISION",
        "Precision Code",
        "Production-grade Kotlin/Compose, algorithms & test strategies",
        "Code Synthesis"
    ),
    SOCRATIC_TRADE_OFFS(
        "SOCRATIC_TRADE_OFFS",
        "Trade-offs & Review",
        "Critical review, edge cases, failure modes & anti-patterns",
        "Critical Review"
    );

    companion object {
        fun fromString(value: String): ReasoningMode {
            return entries.find { it.name.equals(value, ignoreCase = true) || it.id.equals(value, ignoreCase = true) } ?: DEEP_REASONING
        }
    }
}

data class CitationRef(
    val canonicalId: String,
    val title: String,
    val type: String
)

@Entity(tableName = "conversation_messages")
data class ConversationMessageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val conversationId: String,
    val sender: String, // "USER" or "CHRONICLE_AI"
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val extractedItemIdsJson: String = "[]",
    val syncState: String = SyncState.SYNCED.name,
    val cloudId: String = "",
    val lastSyncedAt: Long = System.currentTimeMillis(),
    val userId: String = "usr_chronicle_9281a",
    val thinkingProcess: String = "",
    val thinkingDurationMs: Long = 0L,
    val reasoningMode: String = "DEEP_REASONING",
    val suggestedFollowUpsJson: String = "[]",
    val citationsJson: String = "[]"
) {
    val syncStatus: SyncState
        get() = SyncState.fromString(syncState)

    val currentReasoningMode: ReasoningMode
        get() = ReasoningMode.fromString(reasoningMode)

    val extractedIds: List<String>
        get() = try {
            val arr = JSONArray(extractedItemIdsJson.ifBlank { "[]" })
            List(arr.length()) { arr.getString(it) }
        } catch (_: Exception) {
            emptyList()
        }

    val suggestedFollowUps: List<String>
        get() = try {
            val arr = JSONArray(suggestedFollowUpsJson.ifBlank { "[]" })
            List(arr.length()) { arr.getString(it) }
        } catch (_: Exception) {
            emptyList()
        }

    val citations: List<CitationRef>
        get() = try {
            val arr = JSONArray(citationsJson.ifBlank { "[]" })
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                CitationRef(
                    canonicalId = obj.optString("canonicalId", ""),
                    title = obj.optString("title", ""),
                    type = obj.optString("type", "")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
}

