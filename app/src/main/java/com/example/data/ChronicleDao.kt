package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.model.ChronicleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChronicleDao {

    @Query("SELECT * FROM chronicles ORDER BY updatedAt DESC")
    fun getAllChronicles(): Flow<List<ChronicleEntity>>

    @Query("SELECT * FROM chronicles WHERE id = :id LIMIT 1")
    fun getChronicleById(id: Long): Flow<ChronicleEntity?>

    @Query("SELECT * FROM chronicles WHERE isFavorite = 1 ORDER BY updatedAt DESC")
    fun getFavoriteChronicles(): Flow<List<ChronicleEntity>>

    @Query("SELECT * FROM chronicles WHERE type = :type ORDER BY updatedAt DESC")
    fun getChroniclesByType(type: String): Flow<List<ChronicleEntity>>

    @Query("SELECT * FROM chronicles WHERE status = :status ORDER BY updatedAt DESC")
    fun getChroniclesByStatus(status: String): Flow<List<ChronicleEntity>>

    @Query("""
        SELECT * FROM chronicles 
        WHERE title LIKE '%' || :query || '%' 
           OR content LIKE '%' || :query || '%' 
           OR tags LIKE '%' || :query || '%' 
           OR concepts LIKE '%' || :query || '%'
           OR summary LIKE '%' || :query || '%'
        ORDER BY updatedAt DESC
    """)
    fun searchChronicles(query: String): Flow<List<ChronicleEntity>>

    @Query("SELECT COUNT(*) FROM chronicles")
    fun getCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChronicle(chronicle: ChronicleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(chronicles: List<ChronicleEntity>)

    @Update
    suspend fun updateChronicle(chronicle: ChronicleEntity)

    @Query("DELETE FROM chronicles WHERE id = :id")
    suspend fun deleteChronicleById(id: Long)

    @Query("UPDATE chronicles SET isFavorite = :isFavorite, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateFavorite(id: Long, isFavorite: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE chronicles SET status = :status, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String, updatedAt: Long = System.currentTimeMillis())
}
