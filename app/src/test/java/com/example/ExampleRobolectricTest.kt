package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.data.ChronicleRepository
import com.example.data.ChronicleToolEngine
import com.example.data.DeepReasoningEngine
import com.example.data.IntelligenceRepository
import com.example.model.ChronicleEntity
import com.example.model.ReasoningMode
import com.example.model.SyncAuditLogEntity
import com.example.model.SyncState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var database: AppDatabase
    private lateinit var chronicleRepo: ChronicleRepository
    private lateinit var intelligenceRepo: IntelligenceRepository
    private val testDispatcher = StandardTestDispatcher()
    private val testScope = TestScope(testDispatcher)

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        chronicleRepo = ChronicleRepository(database.chronicleDao())
        intelligenceRepo = IntelligenceRepository(database.intelligenceDao())
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Chronicle AI", appName)
    }

    @Test
    fun `test sync audit log dao persistence`() = runTest {
        val syncDao = database.syncDao()
        val log = SyncAuditLogEntity(
            action = "AUTO_PERSIST_CONFIRMED",
            entityType = "CHRONICLE",
            entityTitle = "Test Chronicle Sync",
            syncState = SyncState.SYNCED.name,
            details = "Cloud replica updated with checksum SHA-256",
            timestamp = System.currentTimeMillis()
        )
        syncDao.insertLog(log)

        val logs = syncDao.getRecentAuditLogs().first()
        assertEquals(1, logs.size)
        assertEquals("AUTO_PERSIST_CONFIRMED", logs[0].action)
        assertEquals("Test Chronicle Sync", logs[0].entityTitle)
    }

    @Test
    fun `test tool declarations contains all required tools`() {
        val tools = ChronicleToolEngine.getToolDeclarationsJson()
        assertTrue(tools.length() >= 13)

        val names = (0 until tools.length()).map { tools.getJSONObject(it).getString("name") }
        assertTrue(names.contains("answer_question"))
        assertTrue(names.contains("search_memory"))
        assertTrue(names.contains("save_memory"))
        assertTrue(names.contains("create_idea"))
        assertTrue(names.contains("update_idea"))
        assertTrue(names.contains("create_project"))
        assertTrue(names.contains("update_project"))
        assertTrue(names.contains("create_task"))
        assertTrue(names.contains("update_task"))
        assertTrue(names.contains("create_decision"))
        assertTrue(names.contains("link_related_items"))
        assertTrue(names.contains("get_project"))
        assertTrue(names.contains("list_projects"))
    }

    @Test
    fun `TEST 1 - answer question in depth about photosynthesis`() = runTest {
        val result = DeepReasoningEngine.answerQuestionInDepth(
            query = "What is photosynthesis?",
            mode = ReasoningMode.DEEP_REASONING,
            chronicleRepo = chronicleRepo,
            intelligenceRepo = intelligenceRepo
        )

        assertNotNull(result)
        assertTrue("Answer should contain Calvin or light reaction breakdown", result.mainAnswer.contains("Photosystem") || result.mainAnswer.contains("Calvin") || result.mainAnswer.contains("Chemical Equation"))
        assertTrue("Thinking process should be present", result.thinkingProcess.isNotBlank())
    }

    @Test
    fun `TEST 1B - answer question about agriculture in Kenya`() = runTest {
        val result = DeepReasoningEngine.answerQuestionInDepth(
            query = "How could AI improve agriculture in Kenya?",
            mode = ReasoningMode.DEEP_REASONING,
            chronicleRepo = chronicleRepo,
            intelligenceRepo = intelligenceRepo
        )

        assertNotNull(result)
        assertTrue("Answer should discuss Kenya agriculture and AI models", result.mainAnswer.contains("Kenya") && (result.mainAnswer.contains("Vision") || result.mainAnswer.contains("Satellite") || result.mainAnswer.contains("Microclimate")))
    }

    @Test
    fun `TEST 2 - remember that Chronicle is intended to act as an AI bridge`() = runTest {
        val result = DeepReasoningEngine.answerQuestionInDepth(
            query = "Remember that Chronicle is intended to act as an AI bridge.",
            mode = ReasoningMode.DEEP_REASONING,
            chronicleRepo = chronicleRepo,
            intelligenceRepo = intelligenceRepo
        )

        assertNotNull(result)
        assertTrue(result.mainAnswer.contains("Persistent Memory Stored") || result.mainAnswer.contains("recorded"))

        // Verify it was actually stored in Room Database
        val stored = chronicleRepo.allChronicles.first()
        assertTrue("Database must contain the saved Chronicle memory", stored.any { it.title.contains("Chronicle", ignoreCase = true) || it.content.contains("AI bridge", ignoreCase = true) })
    }

    @Test
    fun `TEST 3 - what do you remember about Chronicle`() = runTest {
        // First seed a memory
        chronicleRepo.insertChronicle(
            ChronicleEntity(
                title = "Chronicle AI Bridge Core",
                content = "Chronicle acts as an AI bridge linking persistent thoughts to active projects.",
                type = "IDEA",
                tags = "ai, bridge, architecture",
                concepts = "AI Bridge",
                summary = "AI bridge memory",
                status = "ACTIVE"
            )
        )

        val result = DeepReasoningEngine.answerQuestionInDepth(
            query = "What do you remember about Chronicle?",
            mode = ReasoningMode.DEEP_REASONING,
            chronicleRepo = chronicleRepo,
            intelligenceRepo = intelligenceRepo
        )

        assertNotNull(result)
        assertTrue(result.mainAnswer.contains("Chronicle") && (result.mainAnswer.contains("AI Bridge") || result.mainAnswer.contains("Persistent Memory")))
    }

    @Test
    fun `TEST 4 - turn the Chronicle AI bridge idea into a project`() = runTest {
        val result = DeepReasoningEngine.answerQuestionInDepth(
            query = "Turn the Chronicle AI bridge idea into a project.",
            mode = ReasoningMode.SYSTEM_ARCHITECTURE,
            chronicleRepo = chronicleRepo,
            intelligenceRepo = intelligenceRepo
        )

        assertNotNull(result)
        assertTrue(result.mainAnswer.contains("Project Created") || result.mainAnswer.contains("Chronicle AI Bridge"))

        val projects = chronicleRepo.allChronicles.first().filter { it.type == "PROJECT" }
        assertTrue("Project must be created in Room DB", projects.any { it.title.contains("Chronicle AI Bridge", ignoreCase = true) })
    }

    @Test
    fun `TEST 5 - what projects do I have`() = runTest {
        chronicleRepo.insertChronicle(
            ChronicleEntity(
                title = "Autonomous Research Engine",
                content = "Building research pipeline",
                type = "PROJECT",
                tags = "project",
                concepts = "Research",
                summary = "Autonomous pipeline",
                status = "ACTIVE"
            )
        )

        val result = DeepReasoningEngine.answerQuestionInDepth(
            query = "What projects do I have?",
            mode = ReasoningMode.DEEP_REASONING,
            chronicleRepo = chronicleRepo,
            intelligenceRepo = intelligenceRepo
        )

        assertNotNull(result)
        assertTrue(result.mainAnswer.contains("Autonomous Research Engine") || result.mainAnswer.contains("Active Projects"))
    }
}
