package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.model.ConversationMessageEntity
import com.example.model.StructuredIntelligenceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface IntelligenceDao {

    // Structured Intelligence Queries
    @Query("SELECT * FROM structured_intelligence ORDER BY updatedAt DESC")
    fun getAllIntelligence(): Flow<List<StructuredIntelligenceEntity>>

    @Query("SELECT * FROM structured_intelligence WHERE state = :state ORDER BY updatedAt DESC")
    fun getByState(state: String): Flow<List<StructuredIntelligenceEntity>>

    @Query("SELECT * FROM structured_intelligence WHERE state IN ('CANONICAL', 'IMPLEMENTED') ORDER BY updatedAt DESC")
    fun getCanonicalSpecifications(): Flow<List<StructuredIntelligenceEntity>>

    @Query("SELECT * FROM structured_intelligence WHERE state IN ('DETECTED', 'REVIEW') ORDER BY createdAt DESC")
    fun getInboxItems(): Flow<List<StructuredIntelligenceEntity>>

    @Query("SELECT * FROM structured_intelligence WHERE canonicalId = :canonicalId LIMIT 1")
    fun getByCanonicalId(canonicalId: String): Flow<StructuredIntelligenceEntity?>

    @Query("SELECT * FROM structured_intelligence WHERE id = :id LIMIT 1")
    suspend fun getByIdDirect(id: Long): StructuredIntelligenceEntity?

    @Query("""
        SELECT * FROM structured_intelligence 
        WHERE title LIKE '%' || :query || '%' 
           OR description LIKE '%' || :query || '%' 
           OR goal LIKE '%' || :query || '%' 
           OR rationale LIKE '%' || :query || '%'
           OR canonicalId LIKE '%' || :query || '%'
        ORDER BY updatedAt DESC
    """)
    fun searchIntelligence(query: String): Flow<List<StructuredIntelligenceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: StructuredIntelligenceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<StructuredIntelligenceEntity>)

    @Update
    suspend fun update(entity: StructuredIntelligenceEntity)

    @Query("UPDATE structured_intelligence SET state = :newState, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateState(id: Long, newState: String, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM structured_intelligence WHERE id = :id")
    suspend fun deleteById(id: Long)

    // Conversation Queries
    @Query("SELECT * FROM conversation_messages WHERE conversationId = :convId ORDER BY timestamp ASC")
    fun getMessagesForConversation(convId: String): Flow<List<ConversationMessageEntity>>

    @Query("SELECT * FROM conversation_messages ORDER BY timestamp DESC LIMIT 100")
    fun getRecentMessages(): Flow<List<ConversationMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(msg: ConversationMessageEntity): Long

    @Query("DELETE FROM conversation_messages WHERE conversationId = :convId")
    suspend fun clearConversation(convId: String)
}
