package com.example.data

import com.example.model.IntelligencePriority
import com.example.model.IntelligenceState
import com.example.model.IntelligenceType
import com.example.model.RelationshipEdge
import com.example.model.RelationshipType
import com.example.model.StructuredIntelligenceEntity
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class ExtractionResult(
    val conversationalReply: String,
    val extractedItems: List<StructuredIntelligenceEntity>,
    val isCasualConversation: Boolean
)

object ConversationalIntelligenceExtractor {

    private var idCounter = 100

    private fun generateCanonicalId(type: IntelligenceType): String {
        idCounter++
        val num = idCounter % 900 + 100
        return "${type.code}-$num"
    }

    fun extractIntelligence(
        userMessage: String,
        conversationId: String,
        existingSpecs: List<StructuredIntelligenceEntity> = emptyList()
    ): ExtractionResult {
        val trimmed = userMessage.trim()
        val lower = trimmed.lowercase()

        // Detect casual/conversational greetings that shouldn't pollute specifications
        val casualGreetings = listOf(
            "hi", "hello", "hey", "good morning", "good evening", "how are you",
            "thanks", "thank you", "cool", "ok", "okay", "got it", "sounds good", "nice"
        )
        if (casualGreetings.any { lower == it || lower.startsWith("$it ") && lower.length < 20 }) {
            return ExtractionResult(
                conversationalReply = "I'm listening! Feel free to brainstorm ideas, architectural choices, requirements, or design decisions naturally. I'll automatically capture and structure the key insights in your Intelligence Inbox for review.",
                extractedItems = emptyList(),
                isCasualConversation = true
            )
        }

        val extracted = mutableListOf<StructuredIntelligenceEntity>()
        val now = System.currentTimeMillis()

        // 1. Check for Feature Proposals
        val featureTriggers = listOf("what if", "we should build", "feature to", "could chronicle", "idea for", "create a feature", "add support for", "allow users to", "let's build", "propose a")
        if (featureTriggers.any { lower.contains(it) }) {
            val title = extractTitleFromText(trimmed, listOf("what if", "we should build", "feature to", "could chronicle", "idea for", "add support for"))
            val goal = extractGoalFromText(trimmed)
            val canonicalId = generateCanonicalId(IntelligenceType.FEATURE)

            val related = findRelatedEntities(title, existingSpecs)

            extracted.add(
                StructuredIntelligenceEntity(
                    canonicalId = canonicalId,
                    type = IntelligenceType.FEATURE.name,
                    title = title,
                    goal = goal,
                    description = trimmed,
                    rationale = "Spontaneous proposal from conversation aimed at extending system capabilities.",
                    requirementsJson = JSONArray(listOf("Provide user interface for $title", "Persist state locally in Room database", "Integrate with Chronicle navigation")).toString(),
                    constraintsJson = JSONArray(listOf("Must operate offline-first with zero network latency")).toString(),
                    dependenciesJson = JSONArray(listOf("Canonical Specification Engine")).toString(),
                    relatedItemsJson = serializeRelatedItems(related),
                    state = IntelligenceState.DETECTED.name,
                    priority = if (lower.contains("urgent") || lower.contains("important") || lower.contains("high priority")) IntelligencePriority.HIGH.name else IntelligencePriority.MEDIUM.name,
                    confidence = 0.92f,
                    confidenceReasoning = "Detected conversational feature hypothesis matching conversational trigger patterns.",
                    sourceConversationSnippet = trimmed,
                    sourceConversationId = conversationId,
                    createdAt = now,
                    updatedAt = now,
                    version = 1
                )
            )
        }

        // 2. Check for Decisions (Technical or Design)
        val decisionTriggers = listOf("we decided", "decided to", "choice is", "choose to", "decision:", "architecture choice", "we choose", "let's go with", "settled on")
        if (decisionTriggers.any { lower.contains(it) }) {
            val isTechnical = lower.contains("architecture") || lower.contains("database") || lower.contains("room") || lower.contains("api") || lower.contains("kotlin") || lower.contains("backend") || lower.contains("sqlite")
            val type = if (isTechnical) IntelligenceType.TECHNICAL_DECISION else IntelligenceType.DESIGN_DECISION
            val title = extractTitleFromText(trimmed, listOf("we decided to", "decided to", "choice is", "we decided", "let's go with"))
            val canonicalId = generateCanonicalId(type)

            val related = findRelatedEntities(title, existingSpecs)

            extracted.add(
                StructuredIntelligenceEntity(
                    canonicalId = canonicalId,
                    type = type.name,
                    title = title,
                    goal = "Formalize decision and retain historical justification.",
                    description = trimmed,
                    rationale = extractRationaleFromText(trimmed),
                    requirementsJson = JSONArray(listOf("Enforce consistent architectural pattern across modules")).toString(),
                    constraintsJson = JSONArray(listOf("Preserve backward compatibility with existing entities")).toString(),
                    dependenciesJson = JSONArray(listOf("Local Core Schema")).toString(),
                    relatedItemsJson = serializeRelatedItems(related),
                    state = IntelligenceState.DETECTED.name,
                    priority = IntelligencePriority.HIGH.name,
                    confidence = 0.88f,
                    confidenceReasoning = "Detected formal commitment to architectural or design direction.",
                    sourceConversationSnippet = trimmed,
                    sourceConversationId = conversationId,
                    createdAt = now,
                    updatedAt = now,
                    version = 1
                )
            )
        }

        // 3. Check for Product Requirements & Constraints
        val reqTriggers = listOf("must have", "it must", "the app needs to", "we require", "every entry should", "shall contain", "users must be able to")
        if (reqTriggers.any { lower.contains(it) }) {
            val title = extractTitleFromText(trimmed, listOf("it must", "the app needs to", "we require", "every entry should", "must have"))
            val canonicalId = generateCanonicalId(IntelligenceType.REQUIREMENT)

            extracted.add(
                StructuredIntelligenceEntity(
                    canonicalId = canonicalId,
                    type = IntelligenceType.REQUIREMENT.name,
                    title = title,
                    goal = "Define canonical system requirement for validation.",
                    description = trimmed,
                    rationale = "Explicit specification constraint stated in conversation.",
                    requirementsJson = JSONArray(listOf(title, "Implement automated test verification in test suite")).toString(),
                    constraintsJson = JSONArray(listOf("Material Design 3 spacing and accessibility")).toString(),
                    dependenciesJson = "[]",
                    relatedItemsJson = "[]",
                    state = IntelligenceState.DETECTED.name,
                    priority = IntelligencePriority.HIGH.name,
                    confidence = 0.90f,
                    confidenceReasoning = "Extracted normative requirement directive ('must/needs to/require').",
                    sourceConversationSnippet = trimmed,
                    sourceConversationId = conversationId,
                    createdAt = now,
                    updatedAt = now,
                    version = 1
                )
            )
        }

        // 4. Check for Problems & Pain Points
        val problemTriggers = listOf("problem is", "the issue is", "users struggle with", "pain point", "bottleneck", "broken", "frustrating")
        if (problemTriggers.any { lower.contains(it) }) {
            val title = extractTitleFromText(trimmed, listOf("problem is", "the issue is", "users struggle with", "pain point"))
            val canonicalId = generateCanonicalId(IntelligenceType.PROBLEM)

            extracted.add(
                StructuredIntelligenceEntity(
                    canonicalId = canonicalId,
                    type = IntelligenceType.PROBLEM.name,
                    title = title,
                    goal = "Mitigate pain point and design targeted resolution.",
                    description = trimmed,
                    rationale = "User-identified friction or operational bottleneck.",
                    requirementsJson = JSONArray(listOf("Investigate root cause", "Draft architectural countermeasure")).toString(),
                    constraintsJson = "[]",
                    dependenciesJson = "[]",
                    relatedItemsJson = "[]",
                    state = IntelligenceState.DETECTED.name,
                    priority = IntelligencePriority.HIGH.name,
                    confidence = 0.85f,
                    confidenceReasoning = "Detected problem/pain-point statement requiring engineering attention.",
                    sourceConversationSnippet = trimmed,
                    sourceConversationId = conversationId,
                    createdAt = now,
                    updatedAt = now,
                    version = 1
                )
            )
        }

        // 5. Check for Open Questions & Research Topics
        val questionTriggers = listOf("how will we", "how can we", "what happens if", "is it possible to", "should we investigate", "research whether")
        if (questionTriggers.any { lower.contains(it) } || (trimmed.endsWith("?") && extracted.isEmpty())) {
            val type = if (lower.contains("research") || lower.contains("investigate")) IntelligenceType.RESEARCH_TOPIC else IntelligenceType.QUESTION
            val title = extractTitleFromText(trimmed, listOf("how will we", "how can we", "what happens if", "is it possible to", "should we"))
            val canonicalId = generateCanonicalId(type)

            extracted.add(
                StructuredIntelligenceEntity(
                    canonicalId = canonicalId,
                    type = type.name,
                    title = title,
                    goal = "Resolve open inquiry and document findings in canonical record.",
                    description = trimmed,
                    rationale = "Exploratory question requiring clarification before final specification.",
                    requirementsJson = JSONArray(listOf("Explore trade-offs", "Benchmark alternatives")).toString(),
                    constraintsJson = "[]",
                    dependenciesJson = "[]",
                    relatedItemsJson = "[]",
                    state = IntelligenceState.DETECTED.name,
                    priority = IntelligencePriority.MEDIUM.name,
                    confidence = 0.82f,
                    confidenceReasoning = "Extracted open inquiry for architectural discovery.",
                    sourceConversationSnippet = trimmed,
                    sourceConversationId = conversationId,
                    createdAt = now,
                    updatedAt = now,
                    version = 1
                )
            )
        }

        // 6. Check for Rejected Approaches
        val rejectTriggers = listOf("reject", "rejected idea", "don't do", "do not build", "avoid using", "decided against")
        if (rejectTriggers.any { lower.contains(it) }) {
            val title = extractTitleFromText(trimmed, listOf("reject", "rejected idea", "avoid using", "decided against", "don't do"))
            val canonicalId = generateCanonicalId(IntelligenceType.REJECTED_IDEA)

            extracted.add(
                StructuredIntelligenceEntity(
                    canonicalId = canonicalId,
                    type = IntelligenceType.REJECTED_IDEA.name,
                    title = title,
                    goal = "Record rejected alternative to prevent future regression or redundant discussion.",
                    description = trimmed,
                    rationale = "Explicit negative decision to exclude this approach.",
                    requirementsJson = "[]",
                    constraintsJson = "[]",
                    dependenciesJson = "[]",
                    relatedItemsJson = "[]",
                    state = IntelligenceState.DETECTED.name,
                    priority = IntelligencePriority.LOW.name,
                    confidence = 0.89f,
                    confidenceReasoning = "Captured negative architectural decision / rejected path.",
                    sourceConversationSnippet = trimmed,
                    sourceConversationId = conversationId,
                    createdAt = now,
                    updatedAt = now,
                    version = 1
                )
            )
        }

        // Fallback: If substantial content but didn't hit specific keywords, capture as general Idea
        if (extracted.isEmpty() && trimmed.length > 25) {
            val canonicalId = generateCanonicalId(IntelligenceType.FEATURE)
            val title = if (trimmed.length <= 60) trimmed else trimmed.take(55) + "..."
            extracted.add(
                StructuredIntelligenceEntity(
                    canonicalId = canonicalId,
                    type = IntelligenceType.FEATURE.name,
                    title = title,
                    goal = "Explore brainstormed concept.",
                    description = trimmed,
                    rationale = "Extracted from spontaneous brainstorming dialogue.",
                    requirementsJson = JSONArray(listOf("Evaluate feasibility")).toString(),
                    constraintsJson = "[]",
                    dependenciesJson = "[]",
                    relatedItemsJson = "[]",
                    state = IntelligenceState.DETECTED.name,
                    priority = IntelligencePriority.MEDIUM.name,
                    confidence = 0.75f,
                    confidenceReasoning = "Captured conversational insight as candidate feature idea.",
                    sourceConversationSnippet = trimmed,
                    sourceConversationId = conversationId,
                    createdAt = now,
                    updatedAt = now,
                    version = 1
                )
            )
        }

        // Generate rich contextual reply
        val reply = buildConversationalReply(trimmed, extracted)

        return ExtractionResult(
            conversationalReply = reply,
            extractedItems = extracted,
            isCasualConversation = extracted.isEmpty()
        )
    }

    private fun extractTitleFromText(text: String, prefixes: List<String>): String {
        var clean = text
        for (p in prefixes) {
            val idx = clean.indexOf(p, ignoreCase = true)
            if (idx >= 0) {
                clean = clean.substring(idx + p.length).trim()
                break
            }
        }
        clean = clean.trimStart(':', '-', ' ', '?', ',')
        val firstSentence = clean.split(".", "?", "\n").firstOrNull()?.trim() ?: clean
        return if (firstSentence.length <= 70) {
            firstSentence.replaceFirstChar { it.uppercase() }
        } else {
            firstSentence.take(65).replaceFirstChar { it.uppercase() } + "..."
        }
    }

    private fun extractGoalFromText(text: String): String {
        val lower = text.lowercase()
        return when {
            lower.contains("so that") -> "Enable " + text.substring(lower.indexOf("so that") + 7).trim().take(80)
            lower.contains("to allow") -> "Allow " + text.substring(lower.indexOf("to allow") + 8).trim().take(80)
            lower.contains("in order to") -> "Achieve " + text.substring(lower.indexOf("in order to") + 11).trim().take(80)
            else -> "Enhance capability and streamline user experience."
        }
    }

    private fun extractRationaleFromText(text: String): String {
        val lower = text.lowercase()
        return when {
            lower.contains("because") -> "Selected because " + text.substring(lower.indexOf("because") + 7).trim()
            lower.contains("reason:") -> text.substring(lower.indexOf("reason:") + 7).trim()
            lower.contains("why:") -> text.substring(lower.indexOf("why:") + 4).trim()
            else -> "Established as canonical baseline during architectural review."
        }
    }

    private fun findRelatedEntities(title: String, existingSpecs: List<StructuredIntelligenceEntity>): List<RelationshipEdge> {
        val titleTokens = title.lowercase().split(" ", ",", "-", "_").filter { it.length > 3 }
        return existingSpecs.filter { spec ->
            val specTokens = spec.title.lowercase().split(" ", ",", "-", "_")
            titleTokens.any { specTokens.contains(it) }
        }.take(2).map {
            RelationshipEdge(
                targetCanonicalId = it.canonicalId,
                targetTitle = it.title,
                relationType = RelationshipType.SUPPORTS
            )
        }
    }

    private fun serializeRelatedItems(edges: List<RelationshipEdge>): String {
        val arr = JSONArray()
        edges.forEach { edge ->
            val obj = JSONObject()
            obj.put("targetCanonicalId", edge.targetCanonicalId)
            obj.put("targetTitle", edge.targetTitle)
            obj.put("relationType", edge.relationType.name)
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun buildConversationalReply(userText: String, extracted: List<StructuredIntelligenceEntity>): String {
        if (extracted.isEmpty()) {
            return "Understood. Tell me more about your vision or how you'd like to structure the next milestone."
        }

        val itemsSummary = extracted.joinToString(", ") { "${it.canonicalId} (${it.intelligenceType.displayName})" }
        val primary = extracted.first()

        val nextQuestion = when (primary.intelligenceType) {
            IntelligenceType.FEATURE -> "What are the primary acceptance criteria or UI components you envision for this?"
            IntelligenceType.TECHNICAL_DECISION -> "Should we establish this as an immutable architectural constraint for future implementation briefs?"
            IntelligenceType.REQUIREMENT -> "Are there specific edge cases or failure modes we should account for?"
            IntelligenceType.PROBLEM -> "What would be the simplest countermeasure we can validate first?"
            IntelligenceType.QUESTION -> "Would you like to draft a quick spike or research plan around this?"
            IntelligenceType.REJECTED_IDEA -> "Noted. I'll preserve this rationale so we don't accidentally revisit this dead end later."
            else -> "I've queued this in your Intelligence Inbox for your review and confirmation."
        }

        return buildString {
            append("I've captured and structured this as **$itemsSummary**: \"${primary.title}\".\n\n")
            append("It's now waiting in your **Intelligence Inbox** where you can review, edit, or promote it to the **Canonical Specification**.\n\n")
            append(nextQuestion)
        }
    }
}
