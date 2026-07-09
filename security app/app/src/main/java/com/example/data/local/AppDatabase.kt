package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.data.model.AccessPass
import com.example.data.model.DatabaseConverters
import com.example.data.model.EntryLog

@Database(
    entities = [AccessPass::class, EntryLog::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(DatabaseConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun accessPassDao(): AccessPassDao
    abstract fun entryLogDao(): EntryLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "accesspass_security_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
