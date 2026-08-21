package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AiEmbedDialog
import com.example.ui.components.CanonicalSpecScreen
import com.example.ui.components.ChronicleCard
import com.example.ui.components.ChronicleDetailDialog
import com.example.ui.components.ChronicleEditDialog
import com.example.ui.components.CloudSyncConsoleDialog
import com.example.ui.components.CloudSyncStatusBar
import com.example.ui.components.ConflictResolutionDialog
import com.example.ui.components.ConversationBridgeScreen
import com.example.ui.components.DashboardSummary
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FilterBar
import com.example.ui.components.ImplementationBriefsScreen
import com.example.ui.components.IntelligenceEditDialog
import com.example.ui.components.IntelligenceInboxScreen
import com.example.ui.components.VersionHistoryDialog
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.IndigoAccent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChronicleApp(
    viewModel: ChronicleViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearUserMessage()
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                modifier = Modifier.testTag("main_navigation_bar")
            ) {
                // 1. Conversation Bridge
                NavigationBarItem(
                    selected = uiState.currentWorkspace == ChronicleWorkspace.CONVERSATION,
                    onClick = { viewModel.switchWorkspace(ChronicleWorkspace.CONVERSATION) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Forum,
                            contentDescription = "Conversation Bridge"
                        )
                    },
                    label = {
                        Text(
                            text = "Dialogue",
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CyanAccent,
                        indicatorColor = CyanAccent.copy(alpha = 0.15f)
                    ),
                    modifier = Modifier.testTag("nav_conversation")
                )

                // 2. Intelligence Inbox (with badge)
                NavigationBarItem(
                    selected = uiState.currentWorkspace == ChronicleWorkspace.INBOX,
                    onClick = { viewModel.switchWorkspace(ChronicleWorkspace.INBOX) },
                    icon = {
                        if (uiState.pendingInboxCount > 0) {
                            BadgedBox(
                                badge = {
                                    Badge(
                                        containerColor = CyanAccent,
                                        contentColor = Color.White
                                    ) {
                                        Text("${uiState.pendingInboxCount}")
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Inbox,
                                    contentDescription = "Inbox"
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Default.Inbox,
                                contentDescription = "Inbox"
                            )
                        }
                    },
                    label = {
                        Text(
                            text = "Inbox",
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CyanAccent,
                        indicatorColor = CyanAccent.copy(alpha = 0.15f)
                    ),
                    modifier = Modifier.testTag("nav_inbox")
                )

                // 3. Canonical Spec
                NavigationBarItem(
                    selected = uiState.currentWorkspace == ChronicleWorkspace.CANONICAL_SPEC,
                    onClick = { viewModel.switchWorkspace(ChronicleWorkspace.CANONICAL_SPEC) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "Canonical Spec"
                        )
                    },
                    label = {
                        Text(
                            text = "Spec (${uiState.canonicalSpecsCount})",
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CyanAccent,
                        indicatorColor = CyanAccent.copy(alpha = 0.15f)
                    ),
                    modifier = Modifier.testTag("nav_spec")
                )

                // 4. AI Studio Briefs
                NavigationBarItem(
                    selected = uiState.currentWorkspace == ChronicleWorkspace.IMPLEMENTATION_BRIEFS,
                    onClick = { viewModel.switchWorkspace(ChronicleWorkspace.IMPLEMENTATION_BRIEFS) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.RocketLaunch,
                            contentDescription = "AI Studio Briefs"
                        )
                    },
                    label = {
                        Text(
                            text = "AI Briefs",
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CyanAccent,
                        indicatorColor = CyanAccent.copy(alpha = 0.15f)
                    ),
                    modifier = Modifier.testTag("nav_briefs")
                )

                // 5. Knowledge Memory
                NavigationBarItem(
                    selected = uiState.currentWorkspace == ChronicleWorkspace.KNOWLEDGE_MEMORY,
                    onClick = { viewModel.switchWorkspace(ChronicleWorkspace.KNOWLEDGE_MEMORY) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Memory,
                            contentDescription = "Memory"
                        )
                    },
                    label = {
                        Text(
                            text = "Memory",
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CyanAccent,
                        indicatorColor = CyanAccent.copy(alpha = 0.15f)
                    ),
                    modifier = Modifier.testTag("nav_memory")
                )
            }
        },
        floatingActionButton = {
            if (uiState.currentWorkspace == ChronicleWorkspace.KNOWLEDGE_MEMORY) {
                FloatingActionButton(
                    onClick = { viewModel.startCreating() },
                    containerColor = CyanAccent,
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier.testTag("fab_capture_chronicle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Capture Chronicle",
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Capture",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // App Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(IndigoAccent, CyanAccent)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Memory,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "CHRONICLE",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(CyanGlow.copy(alpha = 0.2f))
                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "AI",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = CyanAccent
                                )
                            }
                        }
                        Text(
                            text = "Conversational Intelligence Bridge",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Cloud Persistence Status Chip
                    CloudSyncStatusBar(
                        syncState = uiState.globalSyncState,
                        isOnline = uiState.isOnline,
                        conflictCount = uiState.activeConflicts.size,
                        onClick = { viewModel.openCloudConsole() }
                    )

                    // AI Embed Action Button
                    OutlinedButton(
                        onClick = { viewModel.openAiEmbedDialog() },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = CyanGlow.copy(alpha = 0.12f),
                            contentColor = CyanAccent
                        ),
                        modifier = Modifier.testTag("btn_embed_in_ai")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Psychology,
                            contentDescription = "Embed in AI Chat",
                            tint = CyanAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Embed",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }

            // Main Content Router based on selected Workspace
            when (uiState.currentWorkspace) {
                ChronicleWorkspace.CONVERSATION -> {
                    ConversationBridgeScreen(
                        messages = uiState.conversationMessages,
                        pendingInboxCount = uiState.pendingInboxCount,
                        isProcessing = uiState.isProcessingTurn,
                        currentMode = uiState.currentReasoningMode,
                        onSelectMode = { viewModel.setReasoningMode(it) },
                        onSendMessage = { text, mode -> viewModel.sendConversationMessage(text, mode) },
                        onNavigateToInbox = { viewModel.switchWorkspace(ChronicleWorkspace.INBOX) },
                        onClearSession = { viewModel.clearConversationHistory() }
                    )
                }

                ChronicleWorkspace.INBOX -> {
                    IntelligenceInboxScreen(
                        items = uiState.inboxItems,
                        selectedTypeFilter = uiState.selectedInboxTypeFilter,
                        onTypeFilterSelected = { viewModel.setInboxTypeFilter(it) },
                        onAcceptToCanonical = { viewModel.acceptAndPromoteToCanonical(it) },
                        onEdit = { viewModel.startEditingIntelligence(it) },
                        onReject = { viewModel.rejectIntelligenceItem(it) },
                        onMarkAsFuture = { viewModel.markAsFuture(it) },
                        onNavigateToChat = { viewModel.switchWorkspace(ChronicleWorkspace.CONVERSATION) }
                    )
                }

                ChronicleWorkspace.CANONICAL_SPEC -> {
                    CanonicalSpecScreen(
                        specs = uiState.canonicalSpecs,
                        selectedTypeFilter = uiState.selectedSpecTypeFilter,
                        onTypeFilterSelected = { viewModel.setSpecTypeFilter(it) },
                        onGenerateBrief = { spec ->
                            viewModel.selectSpecForBrief(spec)
                            viewModel.switchWorkspace(ChronicleWorkspace.IMPLEMENTATION_BRIEFS)
                        },
                        onEditSpec = { viewModel.startEditingIntelligence(it) },
                        onViewVersionHistory = { viewModel.inspectVersionHistory(it) }
                    )
                }

                ChronicleWorkspace.IMPLEMENTATION_BRIEFS -> {
                    ImplementationBriefsScreen(
                        canonicalSpecs = uiState.canonicalSpecs,
                        selectedSpec = uiState.selectedBriefSpec,
                        selectedFormat = uiState.selectedBriefFormat,
                        generatedBriefText = uiState.generatedBriefText,
                        onSelectSpec = { viewModel.selectSpecForBrief(it) },
                        onSelectFormat = { viewModel.setBriefFormat(it) },
                        onNotifyUser = { viewModel.notifyUser(it) }
                    )
                }

                ChronicleWorkspace.KNOWLEDGE_MEMORY -> {
                    // Search Bar
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = { viewModel.onSearchQueryChanged(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .testTag("search_input"),
                        placeholder = {
                            Text(
                                "Search knowledge, tags, or concepts...",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { viewModel.onSearchQueryChanged("") },
                                    modifier = Modifier.testTag("search_clear_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear search",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        singleLine = true
                    )

                    // Horizontal Filter Chips
                    FilterBar(
                        selectedType = uiState.selectedType,
                        selectedStatus = uiState.selectedStatus,
                        selectedTag = uiState.selectedTag,
                        onlyFavorites = uiState.onlyFavorites,
                        allTags = uiState.allTags,
                        onTypeSelected = { viewModel.onTypeFilterSelected(it) },
                        onStatusSelected = { viewModel.onStatusFilterSelected(it) },
                        onTagSelected = { viewModel.onTagFilterSelected(it) },
                        onToggleFavorites = { viewModel.toggleFavoritesOnly() },
                        onClearFilters = { viewModel.clearAllFilters() }
                    )

                    // Main Content: List or Loading or Empty
                    if (uiState.isLoading) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = CyanAccent)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("chronicle_list"),
                            contentPadding = PaddingValues(bottom = 96.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Dashboard Stats Header (only if not actively searching with a query)
                            if (uiState.searchQuery.isBlank() && uiState.selectedType == null && uiState.selectedStatus == null && uiState.selectedTag == null && !uiState.onlyFavorites) {
                                item {
                                    DashboardSummary(stats = uiState.stats)
                                }
                            }

                            // Feed Header
                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val count = uiState.filteredChronicles.size
                                    Text(
                                        text = if (uiState.searchQuery.isNotBlank() || uiState.selectedType != null || uiState.selectedStatus != null || uiState.selectedTag != null || uiState.onlyFavorites)
                                            "FILTERED MEMORY ($count)"
                                        else
                                            "CHRONICLE REPOSITORY ($count)",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (uiState.filteredChronicles.isEmpty()) {
                                item {
                                    EmptyStateView(
                                        isSearchActive = uiState.searchQuery.isNotBlank() || uiState.selectedType != null || uiState.selectedStatus != null || uiState.selectedTag != null || uiState.onlyFavorites,
                                        onResetFilters = { viewModel.clearAllFilters() },
                                        onQuickCapture = { viewModel.startCreating() }
                                    )
                                }
                            } else {
                                items(
                                    items = uiState.filteredChronicles,
                                    key = { it.id }
                                ) { chronicle ->
                                    ChronicleCard(
                                        chronicle = chronicle,
                                        onClick = { viewModel.selectChronicle(chronicle) },
                                        onToggleFavorite = { viewModel.toggleFavorite(chronicle) },
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Dialogs

        // 1. Intelligence Edit Dialog
        uiState.editingIntelligenceItem?.let { item ->
            IntelligenceEditDialog(
                item = item,
                onDismiss = { viewModel.cancelEditingIntelligence() },
                onSave = { title, desc, goal, rationale, changeNote, promote ->
                    viewModel.saveEditedIntelligence(
                        item = item,
                        newTitle = title,
                        newDescription = desc,
                        newGoal = goal,
                        newRationale = rationale,
                        changeNote = changeNote,
                        promoteToCanonical = promote
                    )
                }
            )
        }

        // 2. Version Lineage Dialog
        uiState.inspectingVersionItem?.let { item ->
            VersionHistoryDialog(
                item = item,
                onDismiss = { viewModel.inspectVersionHistory(null) }
            )
        }

        // 3. Chronicle View Detail Dialog
        uiState.selectedChronicle?.let { chronicle ->
            ChronicleDetailDialog(
                chronicle = chronicle,
                onDismiss = { viewModel.selectChronicle(null) },
                onEdit = { viewModel.startEditing(chronicle) },
                onDelete = { viewModel.deleteChronicle(chronicle) },
                onToggleFavorite = { viewModel.toggleFavorite(chronicle) },
                onStatusChange = { newStatus -> viewModel.updateStatus(chronicle, newStatus) },
                onCopyForAiPrompt = { viewModel.notifyUser(it) }
            )
        }

        // 4. AI Embed Dialog
        if (uiState.isAiEmbedOpen) {
            AiEmbedDialog(
                chronicles = uiState.chronicles,
                onDismiss = { viewModel.closeAiEmbedDialog() },
                onCopiedFeedback = { viewModel.notifyUser(it) }
            )
        }

        // 5. Chronicle Create / Edit modal dialog
        if (uiState.isCreating || uiState.editingChronicle != null) {
            ChronicleEditDialog(
                initialChronicle = uiState.editingChronicle,
                onDismiss = { viewModel.dismissEditor() },
                onSave = { title, type, content, summary, tags, concepts, status, source ->
                    viewModel.saveChronicle(
                        title = title,
                        type = type,
                        content = content,
                        summary = summary,
                        tags = tags,
                        concepts = concepts,
                        status = status,
                        source = source
                    )
                }
            )
        }

        // 6. Cloud Persistence & Synchronization Console
        if (uiState.isCloudConsoleOpen) {
            CloudSyncConsoleDialog(
                syncState = uiState.globalSyncState,
                isOnline = uiState.isOnline,
                userProfile = uiState.userProfile,
                activeConflicts = uiState.activeConflicts,
                lastSyncTimestamp = uiState.lastSyncTimestamp,
                auditLogs = uiState.syncAuditLogs,
                onTriggerSync = { viewModel.triggerManualSync() },
                onToggleOnline = { viewModel.toggleOnlineOffline() },
                onOpenConflictCenter = { viewModel.openConflictDialog() },
                onSimulateConflict = { viewModel.simulateConflict() },
                onExportBackup = { viewModel.exportCloudBackup() },
                onClearLogs = { viewModel.clearAuditLogs() },
                onDismiss = { viewModel.closeCloudConsole() }
            )
        }

        // 7. Multi-Device Conflict Resolution Dialog
        if (uiState.isConflictDialogOpen || uiState.inspectingConflict != null) {
            ConflictResolutionDialog(
                conflict = uiState.inspectingConflict ?: uiState.activeConflicts.firstOrNull(),
                onResolve = { conflictId, resolution, resolvedText ->
                    viewModel.resolveConflict(conflictId, resolution, resolvedText)
                },
                onDismiss = { viewModel.closeConflictDialog() }
            )
        }
    }
}
