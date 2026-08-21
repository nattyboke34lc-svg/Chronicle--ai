package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.BriefFormat
import com.example.data.ChronicleRepository
import com.example.data.CloudSyncEngine
import com.example.data.ConversationalIntelligenceExtractor
import com.example.data.DeepReasoningEngine
import com.example.data.ImplementationBriefGenerator
import com.example.data.IntelligenceRepository
import com.example.model.CitationRef
import com.example.model.ChronicleEntity
import com.example.model.ChronicleStatus
import com.example.model.ChronicleType
import com.example.model.CloudUserProfile
import com.example.model.ConflictRecord
import com.example.model.ConversationMessageEntity
import com.example.model.IntelligencePriority
import com.example.model.IntelligenceState
import com.example.model.IntelligenceType
import com.example.model.ReasoningMode
import com.example.model.StructuredIntelligenceEntity
import com.example.model.SyncAuditLogEntity
import com.example.model.SyncState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ChronicleWorkspace(val title: String, val badgeCountKey: String = "") {
    CONVERSATION("Conversation Bridge"),
    INBOX("Intelligence Inbox", "inbox"),
    CANONICAL_SPEC("Canonical Spec", "spec"),
    IMPLEMENTATION_BRIEFS("AI Studio Briefs"),
    KNOWLEDGE_MEMORY("Knowledge Memory")
}

data class ChronicleStats(
    val totalCount: Int = 0,
    val activeCount: Int = 0,
    val researchCount: Int = 0,
    val projectCount: Int = 0,
    val ideasCount: Int = 0
)

data class ChronicleUiState(
    val currentWorkspace: ChronicleWorkspace = ChronicleWorkspace.CONVERSATION,
    val chronicles: List<ChronicleEntity> = emptyList(),
    val filteredChronicles: List<ChronicleEntity> = emptyList(),
    val totalChroniclesCount: Int = 0,
    val searchQuery: String = "",
    val selectedType: ChronicleType? = null,
    val selectedStatus: ChronicleStatus? = null,
    val selectedTag: String? = null,
    val onlyFavorites: Boolean = false,
    val selectedChronicle: ChronicleEntity? = null,
    val isCreating: Boolean = false,
    val editingChronicle: ChronicleEntity? = null,
    val isAiEmbedOpen: Boolean = false,
    val allTags: List<String> = emptyList(),
    val stats: ChronicleStats = ChronicleStats(),
    // Conversational Intelligence Bridge state
    val conversationMessages: List<ConversationMessageEntity> = emptyList(),
    val inboxItems: List<StructuredIntelligenceEntity> = emptyList(),
    val canonicalSpecs: List<StructuredIntelligenceEntity> = emptyList(),
    val allIntelligence: List<StructuredIntelligenceEntity> = emptyList(),
    val selectedInboxTypeFilter: IntelligenceType? = null,
    val selectedSpecTypeFilter: IntelligenceType? = null,
    val currentReasoningMode: ReasoningMode = ReasoningMode.DEEP_REASONING,
    val editingIntelligenceItem: StructuredIntelligenceEntity? = null,
    val inspectingVersionItem: StructuredIntelligenceEntity? = null,
    val selectedBriefSpec: StructuredIntelligenceEntity? = null,
    val selectedBriefFormat: BriefFormat = BriefFormat.GOOGLE_AI_STUDIO,
    val generatedBriefText: String = "",
    val isProcessingTurn: Boolean = false,
    val isLoading: Boolean = false,
    val userMessage: String? = null,
    // Cloud Persistence & Sync Engine state
    val globalSyncState: SyncState = SyncState.SYNCED,
    val isOnline: Boolean = true,
    val userProfile: CloudUserProfile = CloudUserProfile(),
    val activeConflicts: List<ConflictRecord> = emptyList(),
    val lastSyncTimestamp: Long = System.currentTimeMillis(),
    val syncAuditLogs: List<SyncAuditLogEntity> = emptyList(),
    val isCloudConsoleOpen: Boolean = false,
    val isConflictDialogOpen: Boolean = false,
    val inspectingConflict: ConflictRecord? = null
) {
    val isEmpty: Boolean
        get() = chronicles.isEmpty() && !isLoading

    val isFilterActive: Boolean
        get() = searchQuery.isNotBlank() || selectedType != null || selectedStatus != null || selectedTag != null || onlyFavorites

    val isFilterEmpty: Boolean
        get() = filteredChronicles.isEmpty() && isFilterActive

    val pendingInboxCount: Int
        get() = inboxItems.size

    val canonicalSpecsCount: Int
        get() = canonicalSpecs.size

    val hasConflict: Boolean
        get() = activeConflicts.isNotEmpty() || globalSyncState == SyncState.CONFLICT
}

class ChronicleViewModel(application: Application) : AndroidViewModel(application) {

    val cloudSyncEngine: CloudSyncEngine
    private val repository: ChronicleRepository
    private val intelligenceRepository: IntelligenceRepository

    private val _currentWorkspace = MutableStateFlow(ChronicleWorkspace.CONVERSATION)
    private val _searchQuery = MutableStateFlow("")
    private val _selectedType = MutableStateFlow<ChronicleType?>(null)
    private val _selectedStatus = MutableStateFlow<ChronicleStatus?>(null)
    private val _selectedTag = MutableStateFlow<String?>(null)
    private val _onlyFavorites = MutableStateFlow(false)

    private val _selectedChronicle = MutableStateFlow<ChronicleEntity?>(null)
    private val _isCreating = MutableStateFlow(false)
    private val _editingChronicle = MutableStateFlow<ChronicleEntity?>(null)
    private val _isAiEmbedOpen = MutableStateFlow(false)
    private val _userMessage = MutableStateFlow<String?>(null)

    // Intelligence Bridge Subsystem flows
    private val _selectedInboxTypeFilter = MutableStateFlow<IntelligenceType?>(null)
    private val _selectedSpecTypeFilter = MutableStateFlow<IntelligenceType?>(null)
    private val _currentReasoningMode = MutableStateFlow(ReasoningMode.DEEP_REASONING)
    private val _editingIntelligenceItem = MutableStateFlow<StructuredIntelligenceEntity?>(null)
    private val _inspectingVersionItem = MutableStateFlow<StructuredIntelligenceEntity?>(null)
    private val _selectedBriefSpec = MutableStateFlow<StructuredIntelligenceEntity?>(null)
    private val _selectedBriefFormat = MutableStateFlow(BriefFormat.GOOGLE_AI_STUDIO)
    private val _isProcessingTurn = MutableStateFlow(false)

    // Cloud Persistence & Console UI controls
    private val _isCloudConsoleOpen = MutableStateFlow(false)
    private val _isConflictDialogOpen = MutableStateFlow(false)
    private val _inspectingConflict = MutableStateFlow<ConflictRecord?>(null)

    init {
        val db = AppDatabase.getDatabase(application)
        cloudSyncEngine = CloudSyncEngine(
            chronicleDao = db.chronicleDao(),
            intelligenceDao = db.intelligenceDao(),
            syncDao = db.syncDao(),
            externalScope = viewModelScope
        )
        repository = ChronicleRepository(db.chronicleDao(), cloudSyncEngine)
        intelligenceRepository = IntelligenceRepository(db.intelligenceDao(), cloudSyncEngine)

        viewModelScope.launch {
            repository.checkAndSeedInitialData()
            intelligenceRepository.checkAndSeedInitialSpecs()
        }
    }

    private data class MemoryFilterState(
        val query: String,
        val type: ChronicleType?,
        val status: ChronicleStatus?,
        val tag: String?,
        val onlyFavorites: Boolean
    )

    private val memoryFilterState = combine(
        _searchQuery,
        _selectedType,
        _selectedStatus,
        _selectedTag,
        _onlyFavorites
    ) { q, t, s, tag, fav ->
        MemoryFilterState(q, t, s, tag, fav)
    }

    private data class BridgeFilterState(
        val workspace: ChronicleWorkspace,
        val inboxFilter: IntelligenceType?,
        val specFilter: IntelligenceType?,
        val briefSpec: StructuredIntelligenceEntity?,
        val briefFormat: BriefFormat,
        val reasoningMode: ReasoningMode
    )

    private val bridgeFilterState = combine(
        combine(_currentWorkspace, _selectedInboxTypeFilter, _selectedSpecTypeFilter) { ws, inF, spF ->
            Triple(ws, inF, spF)
        },
        combine(_selectedBriefSpec, _selectedBriefFormat, _currentReasoningMode) { bSpec, bFmt, mode ->
            Triple(bSpec, bFmt, mode)
        }
    ) { part1, part2 ->
        BridgeFilterState(
            workspace = part1.first,
            inboxFilter = part1.second,
            specFilter = part1.third,
            briefSpec = part2.first,
            briefFormat = part2.second,
            reasoningMode = part2.third
        )
    }

    private data class DialogsAndFlagsState(
        val editingIntel: StructuredIntelligenceEntity?,
        val inspectingVersion: StructuredIntelligenceEntity?,
        val isProcessingTurn: Boolean,
        val userMessage: String?,
        val selectedChronicle: ChronicleEntity?,
        val isCreating: Boolean,
        val editingChronicle: ChronicleEntity?,
        val isAiEmbedOpen: Boolean,
        val isCloudConsoleOpen: Boolean,
        val isConflictDialogOpen: Boolean,
        val inspectingConflict: ConflictRecord?
    )

    private val dialogsAndFlagsState = combine(
        combine(_editingIntelligenceItem, _inspectingVersionItem, _isProcessingTurn, _userMessage) { edit, insp, proc, msg ->
            listOf(edit, insp, proc, msg)
        },
        combine(_selectedChronicle, _isCreating, _editingChronicle, _isAiEmbedOpen) { sel, cre, edChr, embed ->
            listOf(sel, cre, edChr, embed)
        },
        combine(_isCloudConsoleOpen, _isConflictDialogOpen, _inspectingConflict) { console, conflictDlg, inspConflict ->
            listOf(console, conflictDlg, inspConflict)
        }
    ) { list1, list2, list3 ->
        DialogsAndFlagsState(
            editingIntel = list1[0] as? StructuredIntelligenceEntity,
            inspectingVersion = list1[1] as? StructuredIntelligenceEntity,
            isProcessingTurn = (list1[2] as? Boolean) ?: false,
            userMessage = list1[3] as? String,
            selectedChronicle = list2[0] as? ChronicleEntity,
            isCreating = (list2[1] as? Boolean) ?: false,
            editingChronicle = list2[2] as? ChronicleEntity,
            isAiEmbedOpen = (list2[3] as? Boolean) ?: false,
            isCloudConsoleOpen = (list3[0] as? Boolean) ?: false,
            isConflictDialogOpen = (list3[1] as? Boolean) ?: false,
            inspectingConflict = list3[2] as? ConflictRecord
        )
    }

    private data class IntelligenceDataBundle(
        val messages: List<ConversationMessageEntity>,
        val inbox: List<StructuredIntelligenceEntity>,
        val canonical: List<StructuredIntelligenceEntity>,
        val all: List<StructuredIntelligenceEntity>
    )

    private val intelligenceDataBundle = combine(
        intelligenceRepository.conversationMessages,
        intelligenceRepository.inboxItems,
        intelligenceRepository.canonicalSpecs,
        intelligenceRepository.allIntelligence
    ) { msgs, inbox, specs, all ->
        IntelligenceDataBundle(msgs, inbox, specs, all)
    }

    private data class CloudEngineData(
        val globalSyncState: SyncState,
        val isOnline: Boolean,
        val userProfile: CloudUserProfile,
        val activeConflicts: List<ConflictRecord>,
        val lastSyncTimestamp: Long,
        val auditLogs: List<SyncAuditLogEntity>
    )

    private val cloudEngineData = combine(
        cloudSyncEngine.globalSyncState,
        cloudSyncEngine.isOnline,
        cloudSyncEngine.userProfile,
        cloudSyncEngine.activeConflicts,
        cloudSyncEngine.lastSyncTimestamp
    ) { syncState, online, profile, conflicts, lastSync ->
        listOf(syncState, online, profile, conflicts, lastSync)
    }.let { baseFlow ->
        combine(baseFlow, cloudSyncEngine.auditLogs) { baseList, logs ->
            CloudEngineData(
                globalSyncState = baseList[0] as SyncState,
                isOnline = baseList[1] as Boolean,
                userProfile = baseList[2] as CloudUserProfile,
                activeConflicts = (baseList[3] as? List<ConflictRecord>) ?: emptyList(),
                lastSyncTimestamp = baseList[4] as Long,
                auditLogs = logs
            )
        }
    }

    private data class CoreChronicleData(
        val rawChronicles: List<ChronicleEntity>,
        val memFilter: MemoryFilterState,
        val bridgeFilter: BridgeFilterState
    )

    private val coreChronicleData = combine(
        repository.allChronicles,
        memoryFilterState,
        bridgeFilterState
    ) { chronicles, memFilter, bridgeFilter ->
        CoreChronicleData(chronicles, memFilter, bridgeFilter)
    }

    val uiState: StateFlow<ChronicleUiState> = combine(
        coreChronicleData,
        intelligenceDataBundle,
        cloudEngineData,
        dialogsAndFlagsState
    ) { (rawChronicles, memFilter, bridgeFilter), intelData, cloudData, dialogs ->
        // Filter chronicles
        val filteredChronicles = rawChronicles.filter { item ->
            val matchesQuery = memFilter.query.isBlank() ||
                item.title.contains(memFilter.query, ignoreCase = true) ||
                item.content.contains(memFilter.query, ignoreCase = true) ||
                item.tags.contains(memFilter.query, ignoreCase = true) ||
                item.concepts.contains(memFilter.query, ignoreCase = true) ||
                item.summary.contains(memFilter.query, ignoreCase = true)

            val matchesType = memFilter.type == null || item.chronicleType == memFilter.type
            val matchesStatus = memFilter.status == null || item.chronicleStatus == memFilter.status
            val matchesTag = memFilter.tag == null || item.tagList.contains(memFilter.tag)
            val matchesFav = !memFilter.onlyFavorites || item.isFavorite

            matchesQuery && matchesType && matchesStatus && matchesTag && matchesFav
        }

        // Filter inbox
        val filteredInbox = intelData.inbox.filter { item ->
            val matchesType = bridgeFilter.inboxFilter == null || item.intelligenceType == bridgeFilter.inboxFilter
            val matchesQuery = memFilter.query.isBlank() ||
                item.title.contains(memFilter.query, ignoreCase = true) ||
                item.description.contains(memFilter.query, ignoreCase = true) ||
                item.canonicalId.contains(memFilter.query, ignoreCase = true)
            matchesType && matchesQuery
        }

        // Filter canonical specs
        val filteredSpecs = intelData.canonical.filter { item ->
            val matchesType = bridgeFilter.specFilter == null || item.intelligenceType == bridgeFilter.specFilter
            val matchesQuery = memFilter.query.isBlank() ||
                item.title.contains(memFilter.query, ignoreCase = true) ||
                item.description.contains(memFilter.query, ignoreCase = true) ||
                item.canonicalId.contains(memFilter.query, ignoreCase = true)
            matchesType && matchesQuery
        }

        // Generate Brief if a spec is selected
        val activeBriefSpec = bridgeFilter.briefSpec ?: intelData.canonical.firstOrNull { it.intelligenceType == IntelligenceType.FEATURE } ?: intelData.canonical.firstOrNull()
        val generatedBrief = if (activeBriefSpec != null) {
            ImplementationBriefGenerator.generateBrief(
                spec = activeBriefSpec,
                format = bridgeFilter.briefFormat,
                relatedSpecs = intelData.canonical.filter { it.id != activeBriefSpec.id }
            )
        } else {
            "No Canonical Specifications available to generate an Implementation Brief. Brainstorm ideas in the Conversation Bridge and accept them into the Canonical Spec."
        }

        // Calculate tags and stats
        val allTags = rawChronicles.flatMap { it.tagList }.distinct().sorted()
        val stats = ChronicleStats(
            totalCount = rawChronicles.size,
            activeCount = rawChronicles.count { it.chronicleStatus == ChronicleStatus.ACTIVE },
            researchCount = rawChronicles.count { it.chronicleType == ChronicleType.RESEARCH },
            projectCount = rawChronicles.count { it.chronicleType == ChronicleType.PROJECT },
            ideasCount = rawChronicles.count { it.chronicleType == ChronicleType.IDEA }
        )

        ChronicleUiState(
            currentWorkspace = bridgeFilter.workspace,
            chronicles = rawChronicles,
            filteredChronicles = filteredChronicles,
            totalChroniclesCount = rawChronicles.size,
            searchQuery = memFilter.query,
            selectedType = memFilter.type,
            selectedStatus = memFilter.status,
            selectedTag = memFilter.tag,
            onlyFavorites = memFilter.onlyFavorites,
            selectedChronicle = dialogs.selectedChronicle,
            isCreating = dialogs.isCreating,
            editingChronicle = dialogs.editingChronicle,
            isAiEmbedOpen = dialogs.isAiEmbedOpen,
            allTags = allTags,
            stats = stats,
            conversationMessages = intelData.messages,
            inboxItems = filteredInbox,
            canonicalSpecs = filteredSpecs,
            allIntelligence = intelData.all,
            selectedInboxTypeFilter = bridgeFilter.inboxFilter,
            selectedSpecTypeFilter = bridgeFilter.specFilter,
            currentReasoningMode = bridgeFilter.reasoningMode,
            editingIntelligenceItem = dialogs.editingIntel,
            inspectingVersionItem = dialogs.inspectingVersion,
            selectedBriefSpec = activeBriefSpec,
            selectedBriefFormat = bridgeFilter.briefFormat,
            generatedBriefText = generatedBrief,
            isProcessingTurn = dialogs.isProcessingTurn,
            isLoading = false,
            userMessage = dialogs.userMessage,
            globalSyncState = cloudData.globalSyncState,
            isOnline = cloudData.isOnline,
            userProfile = cloudData.userProfile,
            activeConflicts = cloudData.activeConflicts,
            lastSyncTimestamp = cloudData.lastSyncTimestamp,
            syncAuditLogs = cloudData.auditLogs,
            isCloudConsoleOpen = dialogs.isCloudConsoleOpen,
            isConflictDialogOpen = dialogs.isConflictDialogOpen,
            inspectingConflict = dialogs.inspectingConflict
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ChronicleUiState(isLoading = true)
    )

    // Workspace navigation
    fun switchWorkspace(workspace: ChronicleWorkspace) {
        _currentWorkspace.value = workspace
    }

    fun setReasoningMode(mode: ReasoningMode) {
        _currentReasoningMode.value = mode
    }

    // Conversational Intelligence Bridge Actions
    fun sendConversationMessage(userText: String, requestedMode: ReasoningMode? = null) {
        if (userText.isBlank()) return

        val targetMode = requestedMode ?: _currentReasoningMode.value

        viewModelScope.launch {
            _isProcessingTurn.value = true
            val now = System.currentTimeMillis()

            // 1. Insert user message
            intelligenceRepository.insertMessage(
                ConversationMessageEntity(
                    conversationId = "primary_session",
                    sender = "USER",
                    text = userText.trim(),
                    timestamp = now,
                    reasoningMode = targetMode.name
                )
            )

            // 2. Fetch context snapshots for Grounded Reasoning
            val rawChronicles = repository.allChronicles.first()
            val canonicalSpecs = intelligenceRepository.canonicalSpecs.first()
            val recentMessages = intelligenceRepository.conversationMessages.first()
                .takeLast(6)
                .map { Pair(it.sender, it.text) }

            // 3. Execute Deep Question Answering / Gemini Tool Engine
            val deepResult = DeepReasoningEngine.answerQuestionInDepth(
                query = userText,
                mode = targetMode,
                chronicleRepo = repository,
                intelligenceRepo = intelligenceRepository,
                conversationHistory = recentMessages
            )

            // 4. Save any extracted items to Intelligence Inbox
            if (deepResult.extractedIntelligence.isNotEmpty()) {
                intelligenceRepository.insertAllIntelligence(deepResult.extractedIntelligence)
            }

            // 5. Serialize citations and follow-ups
            val citationsJson = org.json.JSONArray().apply {
                deepResult.citations.forEach { c ->
                    put(org.json.JSONObject().apply {
                        put("canonicalId", c.canonicalId)
                        put("title", c.title)
                        put("type", c.type)
                    })
                }
            }.toString()

            val followUpsJson = org.json.JSONArray(deepResult.suggestedFollowUps).toString()

            // 6. Save AI In-Depth Response with Deliberation Trace
            intelligenceRepository.insertMessage(
                ConversationMessageEntity(
                    conversationId = "primary_session",
                    sender = "CHRONICLE_AI",
                    text = deepResult.mainAnswer,
                    timestamp = now + deepResult.thinkingDurationMs.coerceAtLeast(400L),
                    thinkingProcess = deepResult.thinkingProcess,
                    thinkingDurationMs = deepResult.thinkingDurationMs,
                    reasoningMode = targetMode.name,
                    suggestedFollowUpsJson = followUpsJson,
                    citationsJson = citationsJson
                )
            )

            _isProcessingTurn.value = false
            if (deepResult.extractedIntelligence.isNotEmpty()) {
                _userMessage.value = "Extracted ${deepResult.extractedIntelligence.size} insight(s) to Intelligence Inbox"
            }
        }
    }

    fun askSmartQuery(queryText: String, mode: ReasoningMode? = null) {
        sendConversationMessage(queryText, mode)
    }

    fun clearConversationHistory() {
        viewModelScope.launch {
            intelligenceRepository.clearConversation()
            _userMessage.value = "Conversation session cleared"
        }
    }

    // Human Confirmation & Review Workflow
    fun acceptAndPromoteToCanonical(item: StructuredIntelligenceEntity) {
        viewModelScope.launch {
            intelligenceRepository.promoteToCanonical(item.id, "Accepted by architect and promoted to Canonical Specification")
            _userMessage.value = "Promoted [${item.canonicalId}] to Canonical Specification"
        }
    }

    fun rejectIntelligenceItem(item: StructuredIntelligenceEntity) {
        viewModelScope.launch {
            intelligenceRepository.updateState(item.id, IntelligenceState.REJECTED)
            _userMessage.value = "Marked [${item.canonicalId}] as Rejected approach"
        }
    }

    fun markAsFuture(item: StructuredIntelligenceEntity) {
        viewModelScope.launch {
            intelligenceRepository.updateState(item.id, IntelligenceState.ARCHIVED)
            _userMessage.value = "Moved [${item.canonicalId}] to Future / Archive backlog"
        }
    }

    fun startEditingIntelligence(item: StructuredIntelligenceEntity) {
        _editingIntelligenceItem.value = item
    }

    fun cancelEditingIntelligence() {
        _editingIntelligenceItem.value = null
    }

    fun saveEditedIntelligence(
        item: StructuredIntelligenceEntity,
        newTitle: String,
        newDescription: String,
        newGoal: String,
        newRationale: String,
        changeNote: String,
        promoteToCanonical: Boolean = false
    ) {
        viewModelScope.launch {
            if (item.state == IntelligenceState.CANONICAL.name || promoteToCanonical) {
                intelligenceRepository.createNewVersion(
                    id = item.id,
                    newTitle = newTitle,
                    newDescription = newDescription,
                    changeNote = changeNote.ifBlank { if (promoteToCanonical) "Promoted to Canonical Specification" else "Updated specification" },
                    newGoal = newGoal,
                    newRationale = newRationale
                )
                if (promoteToCanonical) {
                    intelligenceRepository.updateState(item.id, IntelligenceState.CANONICAL)
                }
            } else {
                val updated = item.copy(
                    title = newTitle,
                    description = newDescription,
                    goal = newGoal,
                    rationale = newRationale,
                    updatedAt = System.currentTimeMillis()
                )
                intelligenceRepository.updateIntelligence(updated)
            }
            _editingIntelligenceItem.value = null
            _userMessage.value = "Saved changes for [${item.canonicalId}]"
        }
    }

    fun deleteIntelligenceItem(item: StructuredIntelligenceEntity) {
        viewModelScope.launch {
            intelligenceRepository.deleteIntelligence(item.id)
            _userMessage.value = "Deleted item [${item.canonicalId}]"
        }
    }

    // Version history inspection
    fun inspectVersionHistory(item: StructuredIntelligenceEntity?) {
        _inspectingVersionItem.value = item
    }

    // Implementation Brief controls
    fun selectSpecForBrief(spec: StructuredIntelligenceEntity) {
        _selectedBriefSpec.value = spec
    }

    fun setBriefFormat(format: BriefFormat) {
        _selectedBriefFormat.value = format
    }

    // Inbox & Spec filtering
    fun setInboxTypeFilter(type: IntelligenceType?) {
        _selectedInboxTypeFilter.value = if (_selectedInboxTypeFilter.value == type) null else type
    }

    fun setSpecTypeFilter(type: IntelligenceType?) {
        _selectedSpecTypeFilter.value = if (_selectedSpecTypeFilter.value == type) null else type
    }

    // Knowledge Memory Chronicle operations (Preserved from baseline)
    fun loadAllEntries() {
        viewModelScope.launch {
            repository.checkAndSeedInitialData()
        }
    }

    fun search(query: String) {
        _searchQuery.value = query
    }

    fun onSearchQueryChanged(query: String) = search(query)

    fun filterByType(type: ChronicleType?) {
        _selectedType.value = type
    }

    fun onTypeFilterSelected(type: ChronicleType?) {
        _selectedType.value = if (_selectedType.value == type) null else type
    }

    fun filterByStatus(status: ChronicleStatus?) {
        _selectedStatus.value = status
    }

    fun onStatusFilterSelected(status: ChronicleStatus?) {
        _selectedStatus.value = if (_selectedStatus.value == status) null else status
    }

    fun filterByTag(tag: String?) {
        _selectedTag.value = tag
    }

    fun onTagFilterSelected(tag: String?) {
        _selectedTag.value = if (_selectedTag.value == tag) null else tag
    }

    fun filterByFavorites(onlyFavorites: Boolean) {
        _onlyFavorites.value = onlyFavorites
    }

    fun toggleFavoritesOnly() {
        _onlyFavorites.value = !_onlyFavorites.value
    }

    fun clearFilters() {
        _searchQuery.value = ""
        _selectedType.value = null
        _selectedStatus.value = null
        _selectedTag.value = null
        _onlyFavorites.value = false
        _selectedInboxTypeFilter.value = null
        _selectedSpecTypeFilter.value = null
    }

    fun clearAllFilters() = clearFilters()

    fun selectChronicle(chronicle: ChronicleEntity?) {
        _selectedChronicle.value = chronicle
    }

    fun startCreating() {
        _isCreating.value = true
        _editingChronicle.value = null
    }

    fun startEditing(chronicle: ChronicleEntity) {
        _editingChronicle.value = chronicle
        _isCreating.value = false
    }

    fun cancelEditing() {
        _isCreating.value = false
        _editingChronicle.value = null
    }

    fun dismissEditor() = cancelEditing()

    fun saveChronicle(
        title: String,
        content: String,
        type: ChronicleType,
        tags: String,
        concepts: String,
        summary: String,
        status: ChronicleStatus,
        source: String
    ) {
        viewModelScope.launch {
            val editing = _editingChronicle.value
            val now = System.currentTimeMillis()

            if (editing != null) {
                val updated = editing.copy(
                    title = title,
                    content = content,
                    type = type.name,
                    tags = tags,
                    concepts = concepts,
                    summary = summary,
                    status = status.name,
                    source = source,
                    updatedAt = now
                )
                repository.updateChronicle(updated)
                _userMessage.value = "Updated \"$title\""
            } else {
                val newEntity = ChronicleEntity(
                    title = title,
                    content = content,
                    type = type.name,
                    tags = tags,
                    concepts = concepts,
                    summary = summary,
                    status = status.name,
                    source = source,
                    isFavorite = false,
                    createdAt = now,
                    updatedAt = now
                )
                repository.insertChronicle(newEntity)
                _userMessage.value = "Created \"$title\""
            }
            _isCreating.value = false
            _editingChronicle.value = null
        }
    }

    fun deleteChronicle(chronicle: ChronicleEntity) {
        viewModelScope.launch {
            repository.deleteChronicleById(chronicle.id)
            if (_selectedChronicle.value?.id == chronicle.id) {
                _selectedChronicle.value = null
            }
            _userMessage.value = "Deleted \"${chronicle.title}\""
        }
    }

    fun toggleFavorite(chronicle: ChronicleEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(chronicle.id, chronicle.isFavorite)
            val updated = chronicle.copy(isFavorite = !chronicle.isFavorite)
            if (_selectedChronicle.value?.id == chronicle.id) {
                _selectedChronicle.value = updated
            }
        }
    }

    fun updateStatus(chronicle: ChronicleEntity, newStatus: ChronicleStatus) {
        viewModelScope.launch {
            repository.updateStatus(chronicle.id, newStatus)
            val updated = chronicle.copy(status = newStatus.name)
            if (_selectedChronicle.value?.id == chronicle.id) {
                _selectedChronicle.value = updated
            }
            _userMessage.value = "Status updated to ${newStatus.displayName}"
        }
    }

    fun openAiEmbedDialog() {
        _isAiEmbedOpen.value = true
    }

    fun closeAiEmbedDialog() {
        _isAiEmbedOpen.value = false
    }

    fun notifyUser(message: String) {
        _userMessage.value = message
    }

    fun handleSharedText(sharedText: String, sourceAppName: String = "AI Chat") {
        if (sharedText.isBlank()) return

        // Also check if user is in conversational workspace or want it parsed directly
        viewModelScope.launch {
            // Check if it fits into conversation bridge or note
            sendConversationMessage(sharedText)
            _userMessage.value = "Imported from $sourceAppName into Conversation Bridge"
        }
    }

    fun clearUserMessage() {
        _userMessage.value = null
    }

    // Cloud Persistence & Console Actions
    fun openCloudConsole() {
        _isCloudConsoleOpen.value = true
    }

    fun closeCloudConsole() {
        _isCloudConsoleOpen.value = false
    }

    fun openConflictDialog(conflict: ConflictRecord? = null) {
        _inspectingConflict.value = conflict ?: uiState.value.activeConflicts.firstOrNull()
        _isConflictDialogOpen.value = true
    }

    fun closeConflictDialog() {
        _isConflictDialogOpen.value = false
        _inspectingConflict.value = null
    }

    fun triggerManualSync() {
        viewModelScope.launch {
            _userMessage.value = "Initiating cloud synchronization..."
            cloudSyncEngine.triggerFullSync()
            _userMessage.value = "Cloud synchronization complete. All data up to date."
        }
    }

    fun toggleOnlineOffline() {
        val current = cloudSyncEngine.isOnline.value
        cloudSyncEngine.setOnline(!current)
        if (!current) {
            _userMessage.value = "Cloud connection restored. Syncing pending data..."
        } else {
            _userMessage.value = "Offline mode engaged. Changes will be safely preserved locally."
        }
    }

    fun updateUserProfile(name: String, email: String, workspaceName: String) {
        cloudSyncEngine.updateUserProfile(name, email, workspaceName)
        _userMessage.value = "Account & Workspace profile updated."
    }

    fun resolveConflict(conflictId: String, resolution: String, resolvedText: String = "") {
        cloudSyncEngine.resolveConflict(conflictId, resolution, resolvedText)
        closeConflictDialog()
        _userMessage.value = "Conflict resolved using strategy: $resolution"
    }

    fun simulateConflict() {
        cloudSyncEngine.injectSimulatedConflict(
            specId = "SPEC-038",
            title = "Hierarchical Knowledge Graphs Lineage",
            localDesc = "Decided to enforce bidirectional edge navigation across memory nodes with local-first SQLite indexing.",
            remoteDesc = "Updated on Workstation: Switched graph topology to asynchronous hybrid tree with distributed vector caching."
        )
        _userMessage.value = "Simulated multi-device conflict injected. Open Conflict Center to review."
    }

    suspend fun exportCloudBackup(): String {
        return cloudSyncEngine.exportCloudBackupJson()
    }

    fun clearAuditLogs() {
        viewModelScope.launch {
            cloudSyncEngine.clearAuditLogs()
            _userMessage.value = "Sync activity audit log cleared."
        }
    }
}
