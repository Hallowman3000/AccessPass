package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.AccessPass
import kotlinx.coroutines.flow.Flow

@Dao
interface AccessPassDao {
    @Query("SELECT * FROM access_passes WHERE passCode = :passCode LIMIT 1")
    suspend fun getPassByCode(passCode: String): AccessPass?

    @Query("SELECT * FROM access_passes WHERE vehicleRegistration = :regNo LIMIT 1")
    suspend fun getPassByVehicleRegistration(regNo: String): AccessPass?

    @Query("SELECT * FROM access_passes")
    fun getAllPassesFlow(): Flow<List<AccessPass>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPasses(passes: List<AccessPass>)

    @Query("DELETE FROM access_passes")
    suspend fun clearAllPasses()
}
