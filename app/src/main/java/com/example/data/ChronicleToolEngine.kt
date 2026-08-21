package com.example.data

import android.util.Log
import com.example.model.ChronicleEntity
import com.example.model.ChronicleStatus
import com.example.model.ChronicleType
import com.example.model.IntelligencePriority
import com.example.model.IntelligenceState
import com.example.model.IntelligenceType
import com.example.model.RelationshipEdge
import com.example.model.RelationshipType
import com.example.model.StructuredIntelligenceEntity
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

data class ToolExecutionResult(
    val toolName: String,
    val args: JSONObject,
    val output: JSONObject,
    val summary: String
)

object ChronicleToolEngine {

    private const val TAG = "ChronicleToolEngine"

    fun getToolDeclarationsJson(): JSONArray {
        val array = JSONArray()

        // 1. answer_question
        array.put(JSONObject().apply {
            put("name", "answer_question")
            put("description", "Directly answer general knowledge, scientific, agricultural, technical, or philosophical questions that do not require modifying database state.")
            put("parameters", JSONObject().apply {
                put("type", "OBJECT")
                put("properties", JSONObject().apply {
                    put("query", JSONObject().apply {
                        put("type", "STRING")
                        put("description", "The core question or subject being answered.")
                    })
                    put("topic", JSONObject().apply {
                        put("type", "STRING")
                        put("description", "The domain topic (e.g., Biology, Agriculture, AI, Engineering).")
                    })
                })
                put("required", JSONArray().put("query"))
            })
        })

        // 2. search_memory
        array.put(JSONObject().apply {
            put("name", "search_memory")
            put("description", "Search persistent memory in the Chronicle database for previously stored ideas, projects, tasks, decisions, research, notes, and specifications.")
            put("parameters", JSONObject().apply {
                put("type", "OBJECT")
                put("properties", JSONObject().apply {
                    put("query", JSONObject().apply {
                        put("type", "STRING")
                        put("description", "Search query or keyword (e.g., 'Chronicle', 'AI bridge', 'architecture').")
                    })
                    put("filter_type", JSONObject().apply {
                        put("type", "STRING")
                        put("description", "Optional filter: IDEA, PROJECT, TASK, DECISION, RESEARCH, ALL.")
                    })
                })
                put("required", JSONArray().put("query"))
            })
        })

        // 3. save_memory
        array.put(JSONObject().apply {
            put("name", "save_memory")
            put("description", "Save a note, insight, learning, fact, or general information snippet into persistent memory in the database.")
            put("parameters", JSONObject().apply {
                put("type", "OBJECT")
                put("properties", JSONObject().apply {
                    put("title", JSONObject().apply {
                        put("type", "STRING")
                        put("description", "Title or summary headline of the memory.")
                    })
                    put("content", JSONObject().apply {
                        put("type", "STRING")
                        put("description", "Full content or detailed explanation of the memory.")
                    })
                    put("type", JSONObject().apply {
                        put("type", "STRING")
                        put("description", "Category: IDEA, RESEARCH, LEARNING, DECISION, JOURNAL, QUESTION, GOAL.")
                    })
                    put("tags", JSONObject().apply {
                        put("type", "STRING")
                        put("description", "Comma-separated tags (e.g., 'ai, bridge, architecture').")
                    })
                })
                put("required", JSONArray().put("title").put("content"))
            })
        })

        // 4. create_idea
        array.put(JSONObject().apply {
            put("name", "create_idea")
            put("description", "Capture, develop, and persist a new idea into the Chronicle database.")
            put("parameters", JSONObject().apply {
                put("type", "OBJECT")
                put("properties", JSONObject().apply {
                    put("title", JSONObject().apply {
                        put("type", "STRING")
                        put("description", "Clear, concise title for the idea.")
                    })
                    put("description", JSONObject().apply {
                        put("type", "STRING")
                        put("description", "Comprehensive description explaining the idea, its purpose, and value.")
                    })
                    put("tags", JSONObject().apply {
                        put("type", "STRING")
                        put("description", "Comma-separated tags.")
                    })
                    put("implications", JSONObject().apply {
                        put("type", "STRING")
                        put("description", "Potential implications, architectural impacts, and opportunities.")
                    })
                })
                put("required", JSONArray().put("title").put("description"))
            })
        })

        // 5. update_idea
        array.put(JSONObject().apply {
            put("name", "update_idea")
            put("description", "Update an existing idea's title, description, or status in the database.")
            put("parameters", JSONObject().apply {
                put("type", "OBJECT")
                put("properties", JSONObject().apply {
                    put("id", JSONObject().apply {
                        put("type", "INTEGER")
                        put("description", "The database ID of the idea to update.")
                    })
                    put("title", JSONObject().apply {
                        put("type", "STRING")
                        put("description", "New title (if changed).")
                    })
                    put("description", JSONObject().apply {
                        put("type", "STRING")
                        put("description", "Updated description.")
                    })
                    put("status", JSONObject().apply {
                        put("type", "STRING")
                        put("description", "ACTIVE, DEVELOPING, VALIDATED, PAUSED, COMPLETED, ARCHIVED.")
                    })
                })
                put("required", JSONArray().put("id"))
            })
        })

        // 6. create_project
        array.put(JSONObject().apply {
            put("name", "create_project")
            put("description", "Create and persist a new Project into the database with milestones, goals, and description.")
            put("parameters", JSONObject().apply {
                put("type", "OBJECT")
                put("properties", JSONObject().apply {
                    put("title", JSONObject().apply {
                        put("type", "STRING")
                        put("description", "Name of the project.")
                    })
                    put("description", JSONObject().apply {
                        put("type", "STRING")
                        put("description", "Project overview, scope, and implementation plan.")
                    })
                    put("goal", JSONObject().apply {
                        put("type", "STRING")
                        put("description", "Primary objective or success metric.")
                    })
                    put("tags", JSONObject().apply {
                        put("type", "STRING")
                        put("description", "Comma-separated tags.")
                    })
                })
                put("required", JSONArray().put("title").put("description"))
            })
        })

        // 7. update_project
        array.put(JSONObject().apply {
            put("name", "update_project")
            put("description", "Update an existing project in the database.")
            put("parameters", JSONObject().apply {
                put("type", "OBJECT")
                put("properties", JSONObject().apply {
                    put("id", JSONObject().apply {
                        put("type", "INTEGER")
                        put("description", "The project database ID.")
                    })
                    put("title", JSONObject().apply {
                        put("type", "STRING")
                        put("description", "Updated project title.")
                    })
                    put("description", JSONObject().apply {
                        put("type", "STRING")
                        put("description", "Updated project description.")
                    })
                    put("status", JSONObject().apply {
                        put("type", "STRING")
                        put("description", "ACTIVE, DEVELOPING, COMPLETED, PAUSED, ARCHIVED.")
                    })
                })
                put("required", JSONArray().put("id"))
            })
        })

        // 8. create_task
        array.put(JSONObject().apply {
            put("name", "create_task")
            put("description", "Create a new actionable task associated with a project or standalone.")
            put("parameters", JSONObject().apply {
                put("type", "OBJECT")
                put("properties", JSONObject().apply {
                    put("title", JSONObject().apply {
                        put("type", "STRING")
                        put("description", "Task title or action item.")
                    })
                    put("description", JSONObject().apply {
                        put("type", "STRING")
                        put("description", "Detailed instructions or acceptance criteria.")
                    })
                    put("related_project_id", JSONObject().apply {
                        put("type", "INTEGER")
                        put("description", "Optional ID of the project this task belongs to.")
                    })
                    put("priority", JSONObject().apply {
                        put("type", "STRING")
                        put("description", "LOW, MEDIUM, HIGH, CRITICAL.")
                    })
                })
                put("required", JSONArray().put("title"))
            })
        })

        // 9. update_task
        array.put(JSONObject().apply {
            put("name", "update_task")
            put("description", "Update the status or completion of an existing task.")
            put("parameters", JSONObject().apply {
                put("type", "OBJECT")
                put("properties", JSONObject().apply {
                    put("id", JSONObject().apply {
                        put("type", "INTEGER")
                        put("description", "The task ID.")
                    })
                    put("status", JSONObject().apply {
                        put("type", "STRING")
                        put("description", "ACTIVE, COMPLETED, PAUSED, ARCHIVED.")
                    })
                })
                put("required", JSONArray().put("id"))
            })
        })

        // 10. create_decision
        array.put(JSONObject().apply {
            put("name", "create_decision")
            put("description", "Record a formal technical or design decision with rationale and trade-offs into the database.")
            put("parameters", JSONObject().apply {
                put("type", "OBJECT")
                put("properties", JSONObject().apply {
                    put("title", JSONObject().apply {
                        put("type", "STRING")
                        put("description", "Title of the decision made.")
                    })
                    put("decision_rationale", JSONObject().apply {
                        put("type", "STRING")
                        put("description", "Why this decision was chosen and its technical justification.")
                    })
                    put("alternatives_considered", JSONObject().apply {
                        put("type", "STRING")
                        put("description", "Alternative options and why they were rejected.")
                    })
                    put("related_project_id", JSONObject().apply {
                        put("type", "INTEGER")
                        put("description", "Optional project ID.")
                    })
                })
                put("required", JSONArray().put("title").put("decision_rationale"))
            })
        })

        // 11. link_related_items
        array.put(JSONObject().apply {
            put("name", "link_related_items")
            put("description", "Create a relationship or semantic link between two items in the database (e.g. linking an Idea to a Project).")
            put("parameters", JSONObject().apply {
                put("type", "OBJECT")
                put("properties", JSONObject().apply {
                    put("source_id", JSONObject().apply {
                        put("type", "INTEGER")
                        put("description", "ID of the source item.")
                    })
                    put("target_id", JSONObject().apply {
                        put("type", "INTEGER")
                        put("description", "ID of the target item.")
                    })
                    put("relation_type", JSONObject().apply {
                        put("type", "STRING")
                        put("description", "SUPPORTS, DEPENDS_ON, CONFLICTS_WITH, GENERATED_FROM, IMPLEMENTS, SUPERSEDES, RELATES_TO.")
                    })
                    put("explanation", JSONObject().apply {
                        put("type", "STRING")
                        put("description", "Brief explanation of how the two items are connected.")
                    })
                })
                put("required", JSONArray().put("source_id").put("target_id"))
            })
        })

        // 12. get_project
        array.put(JSONObject().apply {
            put("name", "get_project")
            put("description", "Retrieve complete details for a specific project by ID or by name.")
            put("parameters", JSONObject().apply {
                put("type", "OBJECT")
                put("properties", JSONObject().apply {
                    put("project_id", JSONObject().apply {
                        put("type", "INTEGER")
                        put("description", "Optional ID of the project.")
                    })
                    put("project_name", JSONObject().apply {
                        put("type", "STRING")
                        put("description", "Optional project name to find.")
                    })
                })
            })
        })

        // 13. list_projects
        array.put(JSONObject().apply {
            put("name", "list_projects")
            put("description", "List all existing projects in the Chronicle database.")
            put("parameters", JSONObject().apply {
                put("type", "OBJECT")
                put("properties", JSONObject().apply {
                    put("status_filter", JSONObject().apply {
                        put("type", "STRING")
                        put("description", "Filter projects by status: ACTIVE, DEVELOPING, COMPLETED, ALL.")
                    })
                })
            })
        })

        return array
    }

    suspend fun executeTool(
        name: String,
        args: JSONObject,
        chronicleRepo: ChronicleRepository,
        intelligenceRepo: IntelligenceRepository
    ): ToolExecutionResult {
        val now = System.currentTimeMillis()
        val resultJson = JSONObject()
        var summary = ""

        try {
            when (name) {
                "answer_question" -> {
                    val query = args.optString("query", "")
                    val topic = args.optString("topic", "General")
                    resultJson.put("status", "success")
                    resultJson.put("query", query)
                    resultJson.put("topic", topic)
                    resultJson.put("message", "Direct answer generated.")
                    summary = "Answered inquiry: $query"
                }

                "search_memory" -> {
                    val query = args.optString("query", "").trim()
                    val filterType = args.optString("filter_type", "ALL").uppercase()

                    val chronicles = chronicleRepo.allChronicles.first()
                    val specs = intelligenceRepo.allIntelligence.first()

                    val matchedChronicles = chronicles.filter { c ->
                        val matchesQuery = query.isBlank() || 
                            c.title.contains(query, ignoreCase = true) || 
                            c.content.contains(query, ignoreCase = true) ||
                            c.tags.contains(query, ignoreCase = true) ||
                            c.concepts.contains(query, ignoreCase = true)

                        val matchesType = filterType == "ALL" || c.type.equals(filterType, ignoreCase = true)
                        matchesQuery && matchesType
                    }

                    val matchedSpecs = specs.filter { s ->
                        val matchesQuery = query.isBlank() ||
                            s.title.contains(query, ignoreCase = true) ||
                            s.description.contains(query, ignoreCase = true) ||
                            s.goal.contains(query, ignoreCase = true) ||
                            s.canonicalId.contains(query, ignoreCase = true)
                        val matchesType = filterType == "ALL" || s.type.equals(filterType, ignoreCase = true)
                        matchesQuery && matchesType
                    }

                    val itemsArray = JSONArray()
                    matchedChronicles.forEach { c ->
                        itemsArray.put(JSONObject().apply {
                            put("id", c.id)
                            put("title", c.title)
                            put("type", c.type)
                            put("status", c.status)
                            put("summary", c.summary.ifBlank { c.content.take(150) })
                            put("content", c.content)
                            put("tags", c.tags)
                            put("concepts", c.concepts)
                            put("source", "chronicles")
                        })
                    }
                    matchedSpecs.forEach { s ->
                        itemsArray.put(JSONObject().apply {
                            put("id", s.id)
                            put("canonicalId", s.canonicalId)
                            put("title", s.title)
                            put("type", s.type)
                            put("state", s.state)
                            put("goal", s.goal)
                            put("description", s.description)
                            put("rationale", s.rationale)
                            put("source", "specifications")
                        })
                    }

                    resultJson.put("status", "success")
                    resultJson.put("query", query)
                    resultJson.put("total_found", itemsArray.length())
                    resultJson.put("results", itemsArray)
                    summary = "Retrieved ${itemsArray.length()} item(s) from persistent memory for '$query'"
                }

                "save_memory" -> {
                    val title = args.optString("title", "Untitled Memory").trim()
                    val content = args.optString("content", "").trim()
                    val typeStr = args.optString("type", "IDEA").uppercase()
                    val tags = args.optString("tags", "memory, notes")

                    val type = ChronicleType.entries.find { it.name.equals(typeStr, ignoreCase = true) } ?: ChronicleType.IDEA

                    val entity = ChronicleEntity(
                        title = title,
                        type = type.name,
                        content = content,
                        summary = content.take(160),
                        tags = tags,
                        concepts = tags,
                        status = ChronicleStatus.ACTIVE.name,
                        createdAt = now,
                        updatedAt = now,
                        source = "Chronicle AI Tool"
                    )

                    val savedId = chronicleRepo.insertChronicle(entity)
                    resultJson.put("status", "persisted")
                    resultJson.put("id", savedId)
                    resultJson.put("title", title)
                    resultJson.put("type", type.name)
                    resultJson.put("content_preview", content.take(100))
                    summary = "Persisted memory '$title' (ID #$savedId, Type: ${type.name}) to database"
                }

                "create_idea" -> {
                    val title = args.optString("title", "New Idea").trim()
                    val description = args.optString("description", "").trim()
                    val tags = args.optString("tags", "idea, brainstorm")
                    val implications = args.optString("implications", "")

                    val fullContent = if (implications.isNotBlank()) {
                        "$description\n\nImplications & Opportunities:\n$implications"
                    } else description

                    val entity = ChronicleEntity(
                        title = title,
                        type = ChronicleType.IDEA.name,
                        content = fullContent,
                        summary = description.take(160),
                        tags = tags,
                        concepts = "Idea, $tags",
                        status = ChronicleStatus.ACTIVE.name,
                        createdAt = now,
                        updatedAt = now,
                        source = "Chronicle AI Idea Tool"
                    )

                    val id = chronicleRepo.insertChronicle(entity)

                    // Also store structured specification in inbox
                    intelligenceRepo.insertIntelligence(
                        StructuredIntelligenceEntity(
                            canonicalId = "FEAT-${(id % 899 + 100)}",
                            type = IntelligenceType.FEATURE.name,
                            title = title,
                            goal = "Develop idea into functional capability",
                            description = fullContent,
                            rationale = implications.ifBlank { "Brainstormed through Chronicle AI" },
                            state = IntelligenceState.ACCEPTED.name,
                            createdAt = now,
                            updatedAt = now
                        )
                    )

                    resultJson.put("status", "created")
                    resultJson.put("id", id)
                    resultJson.put("title", title)
                    resultJson.put("type", "IDEA")
                    resultJson.put("description", description)
                    summary = "Created and persisted Idea '$title' (ID #$id) in database"
                }

                "update_idea" -> {
                    val id = args.optLong("id", 0L)
                    val newTitle = args.optString("title", "")
                    val newDesc = args.optString("description", "")
                    val newStatus = args.optString("status", "")

                    val all = chronicleRepo.allChronicles.first()
                    val existing = all.find { it.id == id }

                    if (existing != null) {
                        val updated = existing.copy(
                            title = if (newTitle.isNotBlank()) newTitle else existing.title,
                            content = if (newDesc.isNotBlank()) newDesc else existing.content,
                            summary = if (newDesc.isNotBlank()) newDesc.take(160) else existing.summary,
                            status = if (newStatus.isNotBlank()) ChronicleStatus.fromString(newStatus).name else existing.status,
                            updatedAt = now
                        )
                        chronicleRepo.updateChronicle(updated)
                        resultJson.put("status", "updated")
                        resultJson.put("id", id)
                        resultJson.put("title", updated.title)
                        summary = "Updated Idea #$id: ${updated.title}"
                    } else {
                        resultJson.put("status", "not_found")
                        resultJson.put("id", id)
                        summary = "Idea #$id not found in database"
                    }
                }

                "create_project" -> {
                    val title = args.optString("title", "New Project").trim()
                    val description = args.optString("description", "").trim()
                    val goal = args.optString("goal", "").trim()
                    val tags = args.optString("tags", "project, active")

                    val fullContent = if (goal.isNotBlank()) {
                        "Goal:\n$goal\n\nScope & Overview:\n$description"
                    } else description

                    val entity = ChronicleEntity(
                        title = title,
                        type = ChronicleType.PROJECT.name,
                        content = fullContent,
                        summary = description.take(160),
                        tags = tags,
                        concepts = "Project, $tags",
                        status = ChronicleStatus.ACTIVE.name,
                        createdAt = now,
                        updatedAt = now,
                        source = "Chronicle AI Project Tool"
                    )

                    val id = chronicleRepo.insertChronicle(entity)

                    // Also store structured specification in inbox
                    intelligenceRepo.insertIntelligence(
                        StructuredIntelligenceEntity(
                            canonicalId = "PROJ-${(id % 899 + 100)}",
                            type = IntelligenceType.REQUIREMENT.name,
                            title = title,
                            goal = goal.ifBlank { "Execute project successfully" },
                            description = fullContent,
                            rationale = "Project created from conversation",
                            state = IntelligenceState.CANONICAL.name,
                            createdAt = now,
                            updatedAt = now
                        )
                    )

                    resultJson.put("status", "created")
                    resultJson.put("id", id)
                    resultJson.put("title", title)
                    resultJson.put("type", "PROJECT")
                    resultJson.put("goal", goal)
                    summary = "Created new Project '$title' (ID #$id) in database"
                }

                "update_project" -> {
                    val id = args.optLong("id", 0L)
                    val newTitle = args.optString("title", "")
                    val newDesc = args.optString("description", "")
                    val newStatus = args.optString("status", "")

                    val all = chronicleRepo.allChronicles.first()
                    val existing = all.find { it.id == id && it.type == ChronicleType.PROJECT.name }

                    if (existing != null) {
                        val updated = existing.copy(
                            title = if (newTitle.isNotBlank()) newTitle else existing.title,
                            content = if (newDesc.isNotBlank()) newDesc else existing.content,
                            summary = if (newDesc.isNotBlank()) newDesc.take(160) else existing.summary,
                            status = if (newStatus.isNotBlank()) ChronicleStatus.fromString(newStatus).name else existing.status,
                            updatedAt = now
                        )
                        chronicleRepo.updateChronicle(updated)
                        resultJson.put("status", "updated")
                        resultJson.put("id", id)
                        resultJson.put("title", updated.title)
                        summary = "Updated Project #$id: ${updated.title}"
                    } else {
                        resultJson.put("status", "not_found")
                        resultJson.put("id", id)
                        summary = "Project #$id not found in database"
                    }
                }

                "create_task" -> {
                    val title = args.optString("title", "New Task").trim()
                    val description = args.optString("description", "").trim()
                    val projectId = args.optLong("related_project_id", 0L)
                    val priority = args.optString("priority", "MEDIUM")

                    val entity = ChronicleEntity(
                        title = title,
                        type = ChronicleType.GOAL.name, // or TASK
                        content = "Task Description: $description\nRelated Project ID: ${if (projectId > 0) projectId else "None"}",
                        summary = description.take(160),
                        tags = "task, $priority",
                        concepts = "Task",
                        status = ChronicleStatus.ACTIVE.name,
                        createdAt = now,
                        updatedAt = now,
                        source = "Chronicle AI Task Tool"
                    )

                    val id = chronicleRepo.insertChronicle(entity)

                    // Also store structured specification
                    intelligenceRepo.insertIntelligence(
                        StructuredIntelligenceEntity(
                            canonicalId = "TASK-${(id % 899 + 100)}",
                            type = IntelligenceType.TASK.name,
                            title = title,
                            goal = description,
                            description = description,
                            priority = priority,
                            state = IntelligenceState.ACCEPTED.name,
                            createdAt = now,
                            updatedAt = now
                        )
                    )

                    resultJson.put("status", "created")
                    resultJson.put("id", id)
                    resultJson.put("title", title)
                    resultJson.put("type", "TASK")
                    summary = "Created Task '$title' (ID #$id) in database"
                }

                "update_task" -> {
                    val id = args.optLong("id", 0L)
                    val status = args.optString("status", ChronicleStatus.COMPLETED.name)

                    val all = chronicleRepo.allChronicles.first()
                    val existing = all.find { it.id == id }
                    if (existing != null) {
                        val updated = existing.copy(
                            status = ChronicleStatus.fromString(status).name,
                            updatedAt = now
                        )
                        chronicleRepo.updateChronicle(updated)
                        resultJson.put("status", "updated")
                        resultJson.put("id", id)
                        resultJson.put("new_status", updated.status)
                        summary = "Updated Task #$id status to ${updated.status}"
                    } else {
                        resultJson.put("status", "not_found")
                        resultJson.put("id", id)
                        summary = "Task #$id not found"
                    }
                }

                "create_decision" -> {
                    val title = args.optString("title", "New Decision").trim()
                    val rationale = args.optString("decision_rationale", "").trim()
                    val alternatives = args.optString("alternatives_considered", "").trim()
                    val projectId = args.optLong("related_project_id", 0L)

                    val fullContent = buildString {
                        append("Decision:\n$title\n\n")
                        append("Rationale:\n$rationale\n\n")
                        if (alternatives.isNotBlank()) {
                            append("Alternatives Considered:\n$alternatives\n\n")
                        }
                        if (projectId > 0) {
                            append("Associated Project: #$projectId\n")
                        }
                    }

                    val entity = ChronicleEntity(
                        title = title,
                        type = ChronicleType.DECISION.name,
                        content = fullContent,
                        summary = rationale.take(160),
                        tags = "decision, architecture",
                        concepts = "Decision, Rationale",
                        status = ChronicleStatus.VALIDATED.name,
                        createdAt = now,
                        updatedAt = now,
                        source = "Chronicle AI Decision Tool"
                    )

                    val id = chronicleRepo.insertChronicle(entity)

                    // Also store in structured specs
                    intelligenceRepo.insertIntelligence(
                        StructuredIntelligenceEntity(
                            canonicalId = "TDEC-${(id % 899 + 100)}",
                            type = IntelligenceType.TECHNICAL_DECISION.name,
                            title = title,
                            goal = "Establish technical consensus",
                            description = fullContent,
                            rationale = rationale,
                            state = IntelligenceState.CANONICAL.name,
                            createdAt = now,
                            updatedAt = now
                        )
                    )

                    resultJson.put("status", "created")
                    resultJson.put("id", id)
                    resultJson.put("title", title)
                    resultJson.put("type", "DECISION")
                    summary = "Recorded Decision '$title' (ID #$id) in database"
                }

                "link_related_items" -> {
                    val sourceId = args.optLong("source_id", 0L)
                    val targetId = args.optLong("target_id", 0L)
                    val relationTypeStr = args.optString("relation_type", "RELATES_TO")
                    val explanation = args.optString("explanation", "Linked via AI").trim()

                    val all = chronicleRepo.allChronicles.first()
                    val sourceItem = all.find { it.id == sourceId }
                    val targetItem = all.find { it.id == targetId }

                    if (sourceItem != null && targetItem != null) {
                        // Append relationship to metadata/concepts
                        val linkNote = "[Linked: ${targetItem.title} ($relationTypeStr)] $explanation"
                        val updatedSource = sourceItem.copy(
                            concepts = "${sourceItem.concepts}, $linkNote".trimStart(',', ' '),
                            updatedAt = now
                        )
                        chronicleRepo.updateChronicle(updatedSource)

                        resultJson.put("status", "linked")
                        resultJson.put("source_id", sourceId)
                        resultJson.put("source_title", sourceItem.title)
                        resultJson.put("target_id", targetId)
                        resultJson.put("target_title", targetItem.title)
                        resultJson.put("relation_type", relationTypeStr)
                        summary = "Linked '${sourceItem.title}' (ID #$sourceId) ──$relationTypeStr──► '${targetItem.title}' (ID #$targetId)"
                    } else {
                        resultJson.put("status", "partial_found")
                        resultJson.put("source_found", sourceItem != null)
                        resultJson.put("target_found", targetItem != null)
                        summary = "Could not link items: Source or Target ID missing in database"
                    }
                }

                "get_project" -> {
                    val projectId = args.optLong("project_id", 0L)
                    val projectName = args.optString("project_name", "").trim()

                    val all = chronicleRepo.allChronicles.first()
                    val project = if (projectId > 0) {
                        all.find { it.id == projectId }
                    } else if (projectName.isNotBlank()) {
                        all.find { it.type == ChronicleType.PROJECT.name && it.title.contains(projectName, ignoreCase = true) }
                            ?: all.find { it.title.contains(projectName, ignoreCase = true) }
                    } else null

                    if (project != null) {
                        resultJson.put("status", "found")
                        resultJson.put("id", project.id)
                        resultJson.put("title", project.title)
                        resultJson.put("type", project.type)
                        resultJson.put("status", project.status)
                        resultJson.put("content", project.content)
                        resultJson.put("summary", project.summary)
                        resultJson.put("tags", project.tags)
                        summary = "Found Project '${project.title}' (ID #${project.id})"
                    } else {
                        resultJson.put("status", "not_found")
                        summary = "Project not found in database"
                    }
                }

                "list_projects" -> {
                    val statusFilter = args.optString("status_filter", "ALL").uppercase()
                    val all = chronicleRepo.allChronicles.first()
                    val projects = all.filter { c ->
                        val isProject = c.type == ChronicleType.PROJECT.name
                        val matchesStatus = statusFilter == "ALL" || c.status.equals(statusFilter, ignoreCase = true)
                        isProject && matchesStatus
                    }

                    val projectsArray = JSONArray()
                    projects.forEach { p ->
                        projectsArray.put(JSONObject().apply {
                            put("id", p.id)
                            put("title", p.title)
                            put("status", p.status)
                            put("summary", p.summary.ifBlank { p.content.take(120) })
                            put("tags", p.tags)
                            put("created_at", p.createdAt)
                        })
                    }

                    resultJson.put("status", "success")
                    resultJson.put("total_projects", projectsArray.length())
                    resultJson.put("projects", projectsArray)
                    summary = "Retrieved ${projectsArray.length()} project(s) from database"
                }

                else -> {
                    resultJson.put("status", "unknown_tool")
                    resultJson.put("name", name)
                    summary = "Tool '$name' not recognized"
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error executing tool '$name': ${e.message}", e)
            resultJson.put("status", "error")
            resultJson.put("error", e.message ?: "Unknown database execution failure")
            summary = "Failed to execute tool '$name': ${e.message}"
        }

        return ToolExecutionResult(
            toolName = name,
            args = args,
            output = resultJson,
            summary = summary
        )
    }
}
