package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [WorkspaceTaskEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class NoorDatabase : RoomDatabase() {
    abstract fun workspaceTaskDao(): WorkspaceTaskDao

    companion object {
        @Volatile
        private var instance: NoorDatabase? = null

        fun getInstance(context: Context): NoorDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    NoorDatabase::class.java,
                    "noor_launcher.db",
                ).build().also { instance = it }
            }
        }
    }
}
