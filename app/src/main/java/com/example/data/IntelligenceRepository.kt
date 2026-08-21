package com.example.data

import com.example.model.ConversationMessageEntity
import com.example.model.IntelligencePriority
import com.example.model.IntelligenceState
import com.example.model.IntelligenceType
import com.example.model.RelationshipEdge
import com.example.model.RelationshipType
import com.example.model.StructuredIntelligenceEntity
import com.example.model.VersionRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

class IntelligenceRepository(
    private val intelligenceDao: IntelligenceDao,
    private val cloudSyncEngine: CloudSyncEngine? = null
) {

    val allIntelligence: Flow<List<StructuredIntelligenceEntity>> = intelligenceDao.getAllIntelligence()
    val inboxItems: Flow<List<StructuredIntelligenceEntity>> = intelligenceDao.getInboxItems()
    val canonicalSpecs: Flow<List<StructuredIntelligenceEntity>> = intelligenceDao.getCanonicalSpecifications()
    val conversationMessages: Flow<List<ConversationMessageEntity>> = intelligenceDao.getMessagesForConversation("primary_session")

    fun searchIntelligence(query: String): Flow<List<StructuredIntelligenceEntity>> {
        return if (query.isBlank()) {
            intelligenceDao.getAllIntelligence()
        } else {
            intelligenceDao.searchIntelligence(query.trim())
        }
    }

    suspend fun insertIntelligence(item: StructuredIntelligenceEntity): Long {
        val id = intelligenceDao.insert(item)
        cloudSyncEngine?.notifyChange("INTELLIGENCE", id, "[${item.canonicalId}] ${item.title}")
        return id
    }

    suspend fun insertAllIntelligence(items: List<StructuredIntelligenceEntity>) {
        intelligenceDao.insertAll(items)
        items.forEach { item ->
            cloudSyncEngine?.notifyChange("INTELLIGENCE", item.id, "[${item.canonicalId}] ${item.title}")
        }
    }

    suspend fun updateIntelligence(item: StructuredIntelligenceEntity) {
        intelligenceDao.update(item.copy(updatedAt = System.currentTimeMillis()))
        cloudSyncEngine?.notifyChange("INTELLIGENCE", item.id, "[${item.canonicalId}] ${item.title}")
    }

    suspend fun updateState(id: Long, newState: IntelligenceState) {
        intelligenceDao.updateState(id, newState.name)
        cloudSyncEngine?.notifyChange("INTELLIGENCE", id, "State changed to ${newState.displayName} #$id")
    }

    suspend fun promoteToCanonical(id: Long, changeNote: String = "Promoted to Canonical Specification") {
        val existing = intelligenceDao.getByIdDirect(id) ?: return
        val historyList = existing.versionHistory.toMutableList()
        historyList.add(
            VersionRecord(
                version = existing.version,
                timestamp = System.currentTimeMillis(),
                changeNote = changeNote,
                previousTitle = existing.title,
                previousDescription = existing.description
            )
        )

        val historyJson = serializeVersionHistory(historyList)
        val updated = existing.copy(
            state = IntelligenceState.CANONICAL.name,
            updatedAt = System.currentTimeMillis(),
            versionHistoryJson = historyJson
        )
        intelligenceDao.update(updated)
        cloudSyncEngine?.notifyChange("INTELLIGENCE", id, "★ Canonical Promoted: [${existing.canonicalId}] ${existing.title}")
    }

    suspend fun createNewVersion(
        id: Long,
        newTitle: String,
        newDescription: String,
        changeNote: String,
        newGoal: String = "",
        newRationale: String = ""
    ) {
        val existing = intelligenceDao.getByIdDirect(id) ?: return
        val historyList = existing.versionHistory.toMutableList()
        historyList.add(
            VersionRecord(
                version = existing.version,
                timestamp = System.currentTimeMillis(),
                changeNote = changeNote.ifBlank { "Updated specification to version v${existing.version + 1}" },
                previousTitle = existing.title,
                previousDescription = existing.description
            )
        )

        val updated = existing.copy(
            title = newTitle,
            description = newDescription,
            goal = if (newGoal.isNotBlank()) newGoal else existing.goal,
            rationale = if (newRationale.isNotBlank()) newRationale else existing.rationale,
            version = existing.version + 1,
            updatedAt = System.currentTimeMillis(),
            versionHistoryJson = serializeVersionHistory(historyList)
        )
        intelligenceDao.update(updated)
        cloudSyncEngine?.notifyChange("INTELLIGENCE", id, "Version v${updated.version} of [${existing.canonicalId}] $newTitle")
    }

    suspend fun deleteIntelligence(id: Long) {
        intelligenceDao.deleteById(id)
        cloudSyncEngine?.notifyChange("INTELLIGENCE", id, "Deleted Intelligence item #$id")
    }

    suspend fun insertMessage(message: ConversationMessageEntity): Long {
        val id = intelligenceDao.insertMessage(message)
        cloudSyncEngine?.notifyChange("CONVERSATION", id, "Conversation Dialogue message from ${message.sender}")
        return id
    }

    suspend fun clearConversation(convId: String = "primary_session") {
        intelligenceDao.clearConversation(convId)
        cloudSyncEngine?.notifyChange("CONVERSATION", 0L, "Cleared Conversation Dialogue History")
    }

    private fun serializeVersionHistory(history: List<VersionRecord>): String {
        val arr = JSONArray()
        history.forEach {
            val obj = JSONObject()
            obj.put("version", it.version)
            obj.put("timestamp", it.timestamp)
            obj.put("changeNote", it.changeNote)
            obj.put("previousTitle", it.previousTitle)
            obj.put("previousDescription", it.previousDescription)
            arr.put(obj)
        }
        return arr.toString()
    }

    suspend fun checkAndSeedInitialSpecs() {
        val existing = intelligenceDao.getAllIntelligence().first()
        if (existing.isEmpty()) {
            val now = System.currentTimeMillis()
            val seedSpecs = listOf(
                StructuredIntelligenceEntity(
                    canonicalId = "FEAT-101",
                    type = IntelligenceType.FEATURE.name,
                    title = "Decision Memory & Historical Lineage",
                    goal = "Preserve the rationale and trade-offs behind critical architecture decisions over months.",
                    description = "A core intelligence subsystem that captures why technical and product choices were made, linking past rationale directly to evolving specifications.",
                    rationale = "Prevents architectural amnesia, redundant debates, and accidental regressions during rapid prototyping.",
                    requirementsJson = JSONArray(listOf(
                        "Track decision rationale, author, and timestamp",
                        "Link decisions to affected features via relationship graph",
                        "Include decision history in Implementation Briefs"
                    )).toString(),
                    constraintsJson = JSONArray(listOf("Must be stored offline in local SQLite")).toString(),
                    dependenciesJson = JSONArray(listOf("Canonical Specification Engine")).toString(),
                    relatedItemsJson = JSONArray(listOf(
                        JSONObject().apply {
                            put("targetCanonicalId", "TDEC-002")
                            put("targetTitle", "Local-First Reactive State")
                            put("relationType", "DEPENDS_ON")
                        }
                    )).toString(),
                    state = IntelligenceState.CANONICAL.name,
                    priority = IntelligencePriority.HIGH.name,
                    confidence = 0.96f,
                    confidenceReasoning = "Confirmed architectural cornerstone of Chronicle AI.",
                    sourceConversationSnippet = "What if Chronicle remembered why I made a decision six months ago?",
                    sourceConversationId = "primary_session",
                    createdAt = now - 86400000L * 2,
                    updatedAt = now - 86400000L * 1,
                    version = 2,
                    versionHistoryJson = JSONArray(listOf(
                        JSONObject().apply {
                            put("version", 1)
                            put("timestamp", now - 86400000L * 2)
                            put("changeNote", "Initial proposal from brainstorming session")
                            put("previousTitle", "Remember Past Decisions")
                            put("previousDescription", "Keep track of past decisions in notes.")
                        }
                    )).toString()
                ),
                StructuredIntelligenceEntity(
                    canonicalId = "TDEC-002",
                    type = IntelligenceType.TECHNICAL_DECISION.name,
                    title = "Unidirectional Data Flow with Kotlin Flows & Room",
                    goal = "Ensure zero-latency UI reactivity and ironclad state consistency across the entire app.",
                    description = "Utilize Room DAO reactive Flows piped through ViewModel StateFlows, rendering Jetpack Compose pure views.",
                    rationale = "Eliminates synchronization bugs, simplifies local caching, and enables deterministic offline performance.",
                    requirementsJson = JSONArray(listOf(
                        "All queries return Flow<T>",
                        "Single source of truth in Room SQLite"
                    )).toString(),
                    constraintsJson = JSONArray(listOf("Never block main UI thread")).toString(),
                    dependenciesJson = "[]",
                    relatedItemsJson = "[]",
                    state = IntelligenceState.CANONICAL.name,
                    priority = IntelligencePriority.CRITICAL.name,
                    confidence = 0.99f,
                    confidenceReasoning = "Core system architecture standard.",
                    sourceConversationSnippet = "Let's stick to Room with Flow and ViewModel so everything is local and reactive.",
                    sourceConversationId = "primary_session",
                    createdAt = now - 86400000L * 3,
                    updatedAt = now - 86400000L * 2,
                    version = 1
                ),
                StructuredIntelligenceEntity(
                    canonicalId = "REQ-044",
                    type = IntelligenceType.REQUIREMENT.name,
                    title = "Human Confirmation Gate for Canonical Specifications",
                    goal = "Prevent casual conversation or unverified brainstorming from polluting the living specification.",
                    description = "All detected features and ideas must pass through the Intelligence Inbox where a human architect must explicitly Accept, Edit, or Reject them before becoming canonical.",
                    rationale = "Protects the integrity of the specification and avoids hallucinated or accidental scope expansion.",
                    requirementsJson = JSONArray(listOf(
                        "Provide 1-tap Accept/Promote and Reject actions in UI",
                        "Show confidence score and reasoning on every detected item",
                        "Support inline editing before canonical promotion"
                    )).toString(),
                    constraintsJson = JSONArray(listOf("Zero forced forms during conversational capture")).toString(),
                    dependenciesJson = "[]",
                    relatedItemsJson = "[]",
                    state = IntelligenceState.CANONICAL.name,
                    priority = IntelligencePriority.HIGH.name,
                    confidence = 0.95f,
                    confidenceReasoning = "Essential safety mechanism for automated intelligence pipelines.",
                    sourceConversationSnippet = "Do NOT replace the conversational experience with forms, but let the user confirm what becomes canonical.",
                    sourceConversationId = "primary_session",
                    createdAt = now - 86400000L * 1,
                    updatedAt = now - 86400000L * 1,
                    version = 1
                ),
                StructuredIntelligenceEntity(
                    canonicalId = "FEAT-105",
                    type = IntelligenceType.FEATURE.name,
                    title = "Implementation Brief Generator for AI Coding Agents",
                    goal = "Transform approved canonical specifications directly into optimized prompts for Google AI Studio and IDE agents.",
                    description = "Generates comprehensive, testable implementation briefs containing architecture context, acceptance criteria, non-breaking constraints, and task lists.",
                    rationale = "Bridges the gap between high-level architectural brainstorming and concrete, production-ready code generation.",
                    requirementsJson = JSONArray(listOf(
                        "Generate Google AI Studio formatted prompt",
                        "Include acceptance criteria and regression guards",
                        "Support 1-tap copy and Android share intent"
                    )).toString(),
                    constraintsJson = "[]",
                    dependenciesJson = JSONArray(listOf("Canonical Specification Engine")).toString(),
                    relatedItemsJson = "[]",
                    state = IntelligenceState.DETECTED.name,
                    priority = IntelligencePriority.HIGH.name,
                    confidence = 0.91f,
                    confidenceReasoning = "Newly extracted feature candidate from conversation awaiting review.",
                    sourceConversationSnippet = "When the user chooses an approved feature, Chronicle should generate a clean implementation brief suitable for Google AI Studio.",
                    sourceConversationId = "primary_session",
                    createdAt = now - 3600000L * 2,
                    updatedAt = now - 3600000L * 2,
                    version = 1
                ),
                StructuredIntelligenceEntity(
                    canonicalId = "RJCT-003",
                    type = IntelligenceType.REJECTED_IDEA.name,
                    title = "Forced Multi-Step Form Inputs for Idea Capture",
                    goal = "Exclude tedious multi-field form dialogs for initial brainstorm captures.",
                    description = "We evaluated forcing users to fill in 10 technical fields (Goal, Rationale, Constraints) before recording an idea.",
                    rationale = "Rejected because it creates high friction, breaks creative cognitive flow, and discourages spontaneous ideation.",
                    requirementsJson = "[]",
                    constraintsJson = "[]",
                    dependenciesJson = "[]",
                    relatedItemsJson = "[]",
                    state = IntelligenceState.CANONICAL.name,
                    priority = IntelligencePriority.LOW.name,
                    confidence = 0.94f,
                    confidenceReasoning = "Formal negative decision.",
                    sourceConversationSnippet = "Do NOT replace the conversational experience with forms. Structuring happens in the background.",
                    sourceConversationId = "primary_session",
                    createdAt = now - 86400000L * 2,
                    updatedAt = now - 86400000L * 2,
                    version = 1
                )
            )
            intelligenceDao.insertAll(seedSpecs)

            // Seed initial conversation
            val seedMessages = listOf(
                ConversationMessageEntity(
                    conversationId = "primary_session",
                    sender = "USER",
                    text = "What if Chronicle remembered why I made a decision six months ago?",
                    timestamp = now - 3600000L * 4
                ),
                ConversationMessageEntity(
                    conversationId = "primary_session",
                    sender = "CHRONICLE_AI",
                    text = "I've captured and structured this as **FEAT-101 (Feature Idea)**: \"Decision Memory & Historical Lineage\".\n\nIt's queued in your **Intelligence Inbox** for review. What are the primary acceptance criteria or UI components you envision for this?",
                    timestamp = now - 3600000L * 4 + 1000
                ),
                ConversationMessageEntity(
                    conversationId = "primary_session",
                    sender = "USER",
                    text = "When the user chooses an approved feature, Chronicle should generate a clean implementation brief suitable for Google AI Studio.",
                    timestamp = now - 3600000L * 2
                ),
                ConversationMessageEntity(
                    conversationId = "primary_session",
                    sender = "CHRONICLE_AI",
                    text = "I've captured this as **FEAT-105 (Feature Idea)**: \"Implementation Brief Generator for AI Coding Agents\".\n\nIt's now available in your **Intelligence Inbox** awaiting your confirmation before joining the Canonical Specification.",
                    timestamp = now - 3600000L * 2 + 1000
                )
            )
            seedMessages.forEach { intelligenceDao.insertMessage(it) }
        }
    }
}
