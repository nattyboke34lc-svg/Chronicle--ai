package com.example.data

import com.example.model.ChronicleEntity
import com.example.model.ChronicleStatus
import com.example.model.ChronicleType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class ChronicleRepository(
    private val chronicleDao: ChronicleDao,
    private val cloudSyncEngine: CloudSyncEngine? = null
) {

    val allChronicles: Flow<List<ChronicleEntity>> = chronicleDao.getAllChronicles()
    val favoriteChronicles: Flow<List<ChronicleEntity>> = chronicleDao.getFavoriteChronicles()
    val totalCount: Flow<Int> = chronicleDao.getCount()

    fun searchChronicles(query: String): Flow<List<ChronicleEntity>> {
        return if (query.isBlank()) {
            chronicleDao.getAllChronicles()
        } else {
            chronicleDao.searchChronicles(query.trim())
        }
    }

    fun getChroniclesByType(type: ChronicleType): Flow<List<ChronicleEntity>> {
        return chronicleDao.getChroniclesByType(type.name)
    }

    fun getChroniclesByStatus(status: ChronicleStatus): Flow<List<ChronicleEntity>> {
        return chronicleDao.getChroniclesByStatus(status.name)
    }

    fun getChronicleById(id: Long): Flow<ChronicleEntity?> {
        return chronicleDao.getChronicleById(id)
    }

    suspend fun insertChronicle(chronicle: ChronicleEntity): Long {
        val id = chronicleDao.insertChronicle(chronicle)
        cloudSyncEngine?.notifyChange("CHRONICLE", id, chronicle.title)
        return id
    }

    suspend fun updateChronicle(chronicle: ChronicleEntity) {
        chronicleDao.updateChronicle(chronicle.copy(updatedAt = System.currentTimeMillis()))
        cloudSyncEngine?.notifyChange("CHRONICLE", chronicle.id, chronicle.title)
    }

    suspend fun deleteChronicleById(id: Long) {
        chronicleDao.deleteChronicleById(id)
        cloudSyncEngine?.notifyChange("CHRONICLE", id, "Deleted Chronicle #$id")
    }

    suspend fun toggleFavorite(id: Long, currentFavoriteState: Boolean) {
        chronicleDao.updateFavorite(id, !currentFavoriteState)
        cloudSyncEngine?.notifyChange("CHRONICLE", id, "Toggled Favorite #$id")
    }

    suspend fun updateStatus(id: Long, status: ChronicleStatus) {
        chronicleDao.updateStatus(id, status.name)
        cloudSyncEngine?.notifyChange("CHRONICLE", id, "Updated Status to ${status.displayName} #$id")
    }

    suspend fun checkAndSeedInitialData() {
        val existing = chronicleDao.getAllChronicles().first()
        if (existing.isEmpty()) {
            val now = System.currentTimeMillis()
            val seedList = listOf(
                ChronicleEntity(
                    title = "Hierarchical Knowledge Graphs for Long-Term AI Memory",
                    type = ChronicleType.RESEARCH.name,
                    content = "Investigating the synthesis between episodic memory buffers and structured entity-relationship graphs. Traditional vector stores retrieve isolated chunks without semantic hierarchy. By constructing dynamic entity nodes linked with typed edges (e.g., INSPIRED_BY, SUPERSEDES), the system retains contextual lineage across months.",
                    summary = "Explores blending graph topologies with vector embeddings for continuous associative recall.",
                    tags = "research, ai-memory, knowledge-graph, vectors",
                    concepts = "Episodic Buffer, Entity Linking, Semantic Lineage",
                    status = ChronicleStatus.DEVELOPING.name,
                    isFavorite = true,
                    createdAt = now - 86400000L * 3,
                    updatedAt = now - 86400000L * 2,
                    source = "DeepMind & Stanford CoT Papers"
                ),
                ChronicleEntity(
                    title = "Autonomous Research Laboratory Engine",
                    type = ChronicleType.PROJECT.name,
                    content = "Developing an end-to-end framework where raw insights trigger automated hypothesis formulation, literature decomposition, and progressive refinement. Milestones:\n1. Structured capture interface\n2. Contextual relationship discovery\n3. Iterative validation workflows.",
                    summary = "System for turning spontaneous questions into rigorous, multi-step investigation pipelines.",
                    tags = "project, architecture, agents, workflows",
                    concepts = "Hypothesis Engine, Automated Synthesis, Pipeline Orchestration",
                    status = ChronicleStatus.ACTIVE.name,
                    isFavorite = true,
                    createdAt = now - 86400000L * 2,
                    updatedAt = now - 86400000L * 1,
                    source = "Internal Strategy"
                ),
                ChronicleEntity(
                    title = "Architectural Choice: Local-First Embedded Engine vs Server-Only Graph",
                    type = ChronicleType.DECISION.name,
                    content = "Choice: Built-in Room SQLite database with full reactive Flow bindings for lightning-fast client execution, offline privacy, and zero latency.\n\nReasoning: User ideas and sensitive thoughts must never be blocked by network lag. Cloud synchronization can layer on top without compromising the instantaneous feel.",
                    summary = "Decided on reactive local-first storage architecture for privacy and zero-latency capture.",
                    tags = "decision, architecture, local-first, performance",
                    concepts = "Local First, Offline Privacy, Reactive Streaming",
                    status = ChronicleStatus.VALIDATED.name,
                    isFavorite = false,
                    createdAt = now - 86400000L,
                    updatedAt = now - 86400000L,
                    source = "Engineering Review"
                ),
                ChronicleEntity(
                    title = "Cognitive Load and Asymmetric Interface Design",
                    type = ChronicleType.LEARNING.name,
                    content = "When organizing complex information networks, presenting all metadata simultaneously overwhelms the user. Progressive disclosure (compact cards with instant expandable focus drawers) preserves deep focus while retaining high information density on demand.",
                    summary = "Key insights on progressive disclosure and calm typography for high-density knowledge tools.",
                    tags = "ux, design, cognitive-load, typography",
                    concepts = "Progressive Disclosure, Calm Computing, Visual Rhythm",
                    status = ChronicleStatus.ACTIVE.name,
                    isFavorite = false,
                    createdAt = now - 3600000L * 5,
                    updatedAt = now - 3600000L * 2,
                    source = "Product Ergonomics Study"
                ),
                ChronicleEntity(
                    title = "How can spontaneous voice memos be auto-classified into project tracks?",
                    type = ChronicleType.QUESTION.name,
                    content = "Exploring how short ambient voice captures can be transcribed, parsed for named entities, and matched against existing active projects with probabilistic confidence scores.",
                    summary = "Investigating semantic routing algorithms for unstructured multimodal inputs.",
                    tags = "multimodal, voice, parsing, semantic-routing",
                    concepts = "Named Entity Recognition, Confidence Routing",
                    status = ChronicleStatus.ACTIVE.name,
                    isFavorite = false,
                    createdAt = now - 3600000L * 1,
                    updatedAt = now - 3600000L * 1,
                    source = "Ideation Session"
                )
            )
            chronicleDao.insertAll(seedList)
        }
    }
}
