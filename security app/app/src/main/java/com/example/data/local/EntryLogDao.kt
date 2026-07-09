package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.EntryLog
import kotlinx.coroutines.flow.Flow

@Dao
interface EntryLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntryLog(log: EntryLog)

    @Query("SELECT * FROM entry_logs ORDER BY timestamp DESC")
    fun getAllEntryLogsFlow(): Flow<List<EntryLog>>

    @Query("SELECT * FROM entry_logs WHERE synced = 0")
    suspend fun getUnsyncedLogs(): List<EntryLog>

    @Query("UPDATE entry_logs SET synced = 1 WHERE id IN (:logIds)")
    suspend fun markLogsAsSynced(logIds: List<String>)

    @Query("SELECT COUNT(*) FROM entry_logs WHERE synced = 0")
    fun getUnsyncedCountFlow(): Flow<Int>
}
