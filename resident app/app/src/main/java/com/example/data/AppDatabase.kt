package com.example.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VisitorPassDao {
    @Query("SELECT * FROM visitor_passes ORDER BY createdAt DESC")
    fun getAllPasses(): Flow<List<VisitorPass>>

    @Query("SELECT * FROM visitor_passes WHERE status = :status ORDER BY createdAt DESC")
    fun getPassesByStatus(status: String): Flow<List<VisitorPass>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPass(pass: VisitorPass)

    @Update
    suspend fun updatePass(pass: VisitorPass)

    @Query("SELECT * FROM visitor_passes WHERE id = :id LIMIT 1")
    suspend fun getPassById(id: String): VisitorPass?

    @Query("DELETE FROM visitor_passes WHERE id = :id")
    suspend fun deletePassById(id: String)
}

@Dao
interface TrustedIndividualDao {
    @Query("SELECT * FROM trusted_individuals ORDER BY name ASC")
    fun getAllIndividuals(): Flow<List<TrustedIndividual>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIndividual(individual: TrustedIndividual)

    @Query("DELETE FROM trusted_individuals WHERE id = :id")
    suspend fun deleteIndividualById(id: Long)
}

@Dao
interface GateAlertDao {
    @Query("SELECT * FROM gate_alerts ORDER BY timestamp DESC")
    fun getAllAlerts(): Flow<List<GateAlert>>

    @Query("SELECT COUNT(*) FROM gate_alerts WHERE isRead = 0")
    fun getUnreadCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: GateAlert)

    @Query("UPDATE gate_alerts SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: Long)

    @Query("UPDATE gate_alerts SET isRead = 1")
    suspend fun markAllAsRead()
}

@Database(
    entities = [VisitorPass::class, TrustedIndividual::class, GateAlert::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun visitorPassDao(): VisitorPassDao
    abstract fun trustedIndividualDao(): TrustedIndividualDao
    abstract fun gateAlertDao(): GateAlertDao
}
