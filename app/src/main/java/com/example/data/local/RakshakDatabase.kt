package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        EmergencyContactEntity::class,
        SurvivalGuideEntity::class,
        OfflineWaypointEntity::class,
        OfflinePackEntity::class,
        AiChatMessageEntity::class,
        ChecklistStepEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class RakshakDatabase : RoomDatabase() {
    abstract fun rakshakDao(): RakshakDao

    companion object {
        @Volatile
        private var INSTANCE: RakshakDatabase? = null

        fun getInstance(context: Context): RakshakDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RakshakDatabase::class.java,
                    "rakshak_offline_vault.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
