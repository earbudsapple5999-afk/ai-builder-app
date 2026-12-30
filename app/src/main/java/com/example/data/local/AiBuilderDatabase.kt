package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProjectEntity::class,
        ProjectFileEntity::class,
        FileVersionEntity::class,
        ProjectMemoryEntity::class,
        ConversationEntity::class,
        ChatMessageEntity::class,
        NotificationEntity::class,
        ActivityEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AiBuilderDatabase : RoomDatabase() {
    abstract fun dao(): AiBuilderDao

    companion object {
        @Volatile
        private var INSTANCE: AiBuilderDatabase? = null

        fun getInstance(context: Context): AiBuilderDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AiBuilderDatabase::class.java,
                    "ai_builder_local.db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
