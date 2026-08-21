package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.model.ChronicleEntity
import com.example.model.ConversationMessageEntity
import com.example.model.StructuredIntelligenceEntity
import com.example.model.SyncAuditLogEntity

@Database(
    entities = [
        ChronicleEntity::class,
        StructuredIntelligenceEntity::class,
        ConversationMessageEntity::class,
        SyncAuditLogEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun chronicleDao(): ChronicleDao
    abstract fun intelligenceDao(): IntelligenceDao
    abstract fun syncDao(): SyncDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "chronicle_ai_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
