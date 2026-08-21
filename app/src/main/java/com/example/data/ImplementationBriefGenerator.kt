package com.example.data

import com.example.model.IntelligenceType
import com.example.model.StructuredIntelligenceEntity

enum class BriefFormat(val displayName: String, val description: String) {
    GOOGLE_AI_STUDIO("Google AI Studio Prompt", "Optimized developer prompt with explicit boundaries, acceptance tests, and component rules."),
    ARCHITECTURE_RFC("Architecture RFC / ADR", "Formal Architecture Decision Record and technical specification document."),
    GITHUB_SPEC("GitHub Issue / Sprint Spec", "Actionable task breakdown with user stories and QA criteria.")
}

object ImplementationBriefGenerator {

    fun generateBrief(
        spec: StructuredIntelligenceEntity,
        format: BriefFormat = BriefFormat.GOOGLE_AI_STUDIO,
        relatedSpecs: List<StructuredIntelligenceEntity> = emptyList()
    ): String {
        return when (format) {
            BriefFormat.GOOGLE_AI_STUDIO -> generateAiStudioPrompt(spec, relatedSpecs)
            BriefFormat.ARCHITECTURE_RFC -> generateRfcDocument(spec, relatedSpecs)
            BriefFormat.GITHUB_SPEC -> generateGitHubSpec(spec, relatedSpecs)
        }
    }

    private fun generateAiStudioPrompt(
        spec: StructuredIntelligenceEntity,
        relatedSpecs: List<StructuredIntelligenceEntity>
    ): String {
        val reqs = if (spec.requirementsList.isNotEmpty()) {
            spec.requirementsList.joinToString("\n") { "- [ ] $it" }
        } else {
            "- [ ] Implement core logic for ${spec.title}\n- [ ] Expose reactive UI in Jetpack Compose\n- [ ] Persist state in Room Database"
        }

        val constraints = if (spec.constraintsList.isNotEmpty()) {
            spec.constraintsList.joinToString("\n") { "- $it" }
        } else {
            "- Must be local-first, offline capable with Room and Flow\n- Must adhere to Material Design 3 and strict 48dp touch targets\n- Do not break existing Chronicle entities or navigation"
        }

        val previousDecisions = if (relatedSpecs.isNotEmpty()) {
            relatedSpecs.joinToString("\n") { "- **${it.canonicalId}** (${it.intelligenceType.displayName}): ${it.title} - *${it.goal}*" }
        } else {
            "- **TDEC-001**: Local-first Room SQLite persistence with reactive Kotlin Flows\n- **DDEC-002**: Progressive disclosure UI with Material 3 dark/light surfaces"
        }

        return buildString {
            appendLine("# ========================================================")
            appendLine("# IMPLEMENTATION BRIEF: [${spec.canonicalId}] ${spec.title}")
            appendLine("# Target Environment: Google AI Studio / Android Kotlin Compose")
            appendLine("# Canonical Status: ${spec.state} | Priority: ${spec.priority} | Version: v${spec.version}")
            appendLine("# ========================================================")
            appendLine()
            appendLine("## 1. WHAT IS BEING BUILT")
            appendLine("Implement the **${spec.title}** capability in Chronicle AI.")
            if (spec.goal.isNotBlank()) {
                appendLine("Primary Goal: ${spec.goal}")
            }
            appendLine()
            appendLine("## 2. WHY IT EXISTS (RATIONALE & VALUE)")
            appendLine(spec.rationale.ifBlank { "Formalized requirement from the Canonical Chronicle Specification." })
            if (spec.sourceConversationSnippet.isNotBlank()) {
                appendLine()
                appendLine("> Origin Quote: \"${spec.sourceConversationSnippet}\"")
            }
            appendLine()
            appendLine("## 3. CURRENT ARCHITECTURAL CONTEXT")
            appendLine("- **Runtime**: Android / Kotlin / Jetpack Compose / Material Design 3")
            appendLine("- **Database**: Local Room SQLite (`AppDatabase.kt`) with Kotlin `Flow` data streams")
            appendLine("- **Architecture**: Unidirectional Data Flow (UDF) via `ViewModel` and `StateFlow`")
            appendLine("- **Theme**: Modern high-contrast cybernetic palette (Cyan/Indigo/Obsidian)")
            appendLine()
            appendLine("## 4. FUNCTIONAL REQUIREMENTS")
            appendLine(reqs)
            appendLine()
            appendLine("## 5. UI / UX SPECIFICATIONS")
            appendLine("- Implement clean Compose views with `Modifier.testTag(\"...\")` on interactive elements.")
            appendLine("- Maintain smooth layout transitions, responsive dialogs, and clear visual state feedback.")
            appendLine("- Touch targets must be minimum 48dp x 48dp.")
            appendLine()
            appendLine("## 6. DATA & STORAGE REQUIREMENTS")
            appendLine("- Maintain database schema integrity; use `fallbackToDestructiveMigration()` or versioned migrations.")
            appendLine("- Ensure Room DAO functions return reactive `Flow<T>` for real-time UI synchronization.")
            appendLine()
            appendLine("## 7. CONSTRAINTS & NON-FUNCTIONAL REQUIREMENTS")
            appendLine(constraints)
            appendLine()
            appendLine("## 8. EXISTING COMPONENTS THAT MUST NOT BE BROKEN")
            appendLine("- `ChronicleEntity` & existing knowledge memory browsing/filtering")
            appendLine("- Conversational Intelligence Extraction pipeline")
            appendLine("- Intelligence Inbox & Canonical Specification verification workflows")
            appendLine()
            appendLine("## 9. RELEVANT PREVIOUS DECISIONS & CONTEXT")
            appendLine(previousDecisions)
            appendLine()
            appendLine("## 10. ACCEPTANCE CRITERIA & VERIFICATION")
            appendLine("1. GIVEN the user interacts with ${spec.title}, WHEN changes occur, THEN UI updates reactively with zero lag.")
            appendLine("2. GIVEN app restart or process death, THEN all state is reliably restored from Room database.")
            appendLine("3. GIVEN `compile_applet`, THEN build compiles cleanly without syntax or unresolved reference errors.")
        }
    }

    private fun generateRfcDocument(
        spec: StructuredIntelligenceEntity,
        relatedSpecs: List<StructuredIntelligenceEntity>
    ): String {
        return buildString {
            appendLine("# RFC-${spec.canonicalId}: ${spec.title}")
            appendLine("**Status**: ${spec.state} | **Author**: Chronicle AI Architect | **Version**: v${spec.version}")
            appendLine()
            appendLine("## Summary")
            appendLine(spec.description.ifBlank { spec.goal })
            appendLine()
            appendLine("## Motivation & Rationale")
            appendLine(spec.rationale)
            appendLine()
            appendLine("## Detailed Design")
            appendLine("### Core Requirements")
            spec.requirementsList.forEach { appendLine("- $it") }
            appendLine()
            appendLine("### Architectural Constraints")
            spec.constraintsList.forEach { appendLine("- $it") }
            appendLine()
            appendLine("## Prior Art & Related Specifications")
            if (relatedSpecs.isNotEmpty()) {
                relatedSpecs.forEach { appendLine("- [${it.canonicalId}] ${it.title} (${it.intelligenceType.displayName})") }
            } else {
                appendLine("- Baseline Chronicle AI Architecture v1.0")
            }
            appendLine()
            appendLine("## Rollout Plan & Tasks")
            appendLine("1. Define schema contracts\n2. Implement DAO & Repository operations\n3. Build Compose presentation layer\n4. Perform end-to-end verification")
        }
    }

    private fun generateGitHubSpec(
        spec: StructuredIntelligenceEntity,
        relatedSpecs: List<StructuredIntelligenceEntity>
    ): String {
        return buildString {
            appendLine("### [Feature Spec] ${spec.title} (`${spec.canonicalId}`)")
            appendLine()
            appendLine("#### Problem Statement")
            appendLine(spec.description)
            appendLine()
            appendLine("#### Acceptance Criteria")
            if (spec.requirementsList.isNotEmpty()) {
                spec.requirementsList.forEach { appendLine("- [ ] $it") }
            } else {
                appendLine("- [ ] Complete feature implementation according to specification")
            }
            appendLine()
            appendLine("#### Priority & Scope")
            appendLine("- **Priority**: ${spec.priority}")
            appendLine("- **Confidence**: ${(spec.confidence * 100).toInt()}%")
            appendLine("- **State**: ${spec.state}")
            appendLine()
            appendLine("#### Technical Notes")
            appendLine(spec.rationale)
        }
    }
}
