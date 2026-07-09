package com.example.data.repository

import com.example.data.local.AccessPassDao
import com.example.data.local.EntryLogDao
import com.example.data.model.AccessPass
import com.example.data.model.EntryLog
import com.example.data.model.PassCategory
import com.example.data.model.ValidationStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.util.UUID

class AccessPassRepository(
    private val accessPassDao: AccessPassDao,
    private val entryLogDao: EntryLogDao
) {
    // Simulated network status: true = Online, false = Offline Mode
    private val _isOnline = MutableStateFlow(true)
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    val allEntryLogs: Flow<List<EntryLog>> = entryLogDao.getAllEntryLogsFlow()
    val unsyncedCount: Flow<Int> = entryLogDao.getUnsyncedCountFlow()

    fun setOnlineStatus(online: Boolean) {
        _isOnline.value = online
    }

    suspend fun getPassByCode(code: String, currentTime: Long = System.currentTimeMillis()): AccessPass? = withContext(Dispatchers.IO) {
        // Simulate minor network delay if online
        if (_isOnline.value) {
            delay(400)
        }
        
        // Search local cache
        val localPass = accessPassDao.getPassByCode(code.trim())
        if (localPass != null) {
            return@withContext localPass
        }

        // If online and not found in local cache, simulate looking up "cloud Firestore"
        if (_isOnline.value) {
            // Generate dynamic pass if code matches a standard test pattern to make custom inputs work
            if (code.startsWith("PIN-") || code.startsWith("QR-") || code.length >= 4) {
                val pass = createDynamicPassForCode(code, currentTime)
                // Cache it
                accessPassDao.insertPasses(listOf(pass))
                return@withContext pass
            }
        }
        
        return@withContext null
    }

    suspend fun getPassByVehicleRegistration(regNo: String, currentTime: Long = System.currentTimeMillis()): AccessPass? = withContext(Dispatchers.IO) {
        if (_isOnline.value) {
            delay(400)
        }

        val cleanReg = regNo.uppercase().trim()
        val localPass = accessPassDao.getPassByVehicleRegistration(cleanReg)
        if (localPass != null) {
            return@withContext localPass
        }

        if (_isOnline.value && cleanReg.isNotEmpty()) {
            // Create a dynamic pass for this vehicle to demonstrate high reliability
            val pass = AccessPass(
                id = UUID.randomUUID().toString(),
                passCode = "QR-${UUID.randomUUID().toString().take(6).uppercase()}",
                visitorName = "Juma Mwangi",
                vehicleRegistration = cleanReg,
                passengerCount = 2,
                category = PassCategory.VEHICLE,
                status = ValidationStatus.SUCCESS,
                residentName = "Grace Omondi",
                estateUnit = "Villa 14B",
                validFrom = currentTime - 3600000, // Valid since 1 hour ago
                validUntil = currentTime + 7200000 // Valid for 2 hours
            )
            accessPassDao.insertPasses(listOf(pass))
            return@withContext pass
        }
        return@withContext null
    }

    suspend fun logEntry(
        passCode: String,
        visitorName: String,
        vehicleRegistration: String?,
        passengerCount: Int,
        status: ValidationStatus,
        entryMode: String,
        guardNotes: String? = null,
        passId: String? = null
    ): EntryLog = withContext(Dispatchers.IO) {
        val isNetworkAvailable = _isOnline.value
        val log = EntryLog(
            id = UUID.randomUUID().toString(),
            passId = passId,
            passCode = passCode,
            visitorName = visitorName,
            vehicleRegistration = vehicleRegistration,
            passengerCount = passengerCount,
            timestamp = System.currentTimeMillis(),
            status = status,
            entryMode = entryMode,
            guardNotes = guardNotes,
            synced = isNetworkAvailable
        )
        
        // Log locally
        entryLogDao.insertEntryLog(log)
        
        // If online, simulate uploading
        if (isNetworkAvailable) {
            delay(200) // Simulate cloud latency
        }
        
        return@withContext log
    }

    suspend fun syncPendingLogs(): Int = withContext(Dispatchers.IO) {
        if (!_isOnline.value) return@withContext 0
        
        val unsynced = entryLogDao.getUnsyncedLogs()
        if (unsynced.isEmpty()) return@withContext 0
        
        // Simulate network upload
        delay(800)
        
        val ids = unsynced.map { it.id }
        entryLogDao.markLogsAsSynced(ids)
        return@withContext unsynced.size
    }

    // Helper to generate custom passes for demonstration
    private fun createDynamicPassForCode(code: String, currentTime: Long): AccessPass {
        val uppercaseCode = code.uppercase()
        return when {
            uppercaseCode.contains("BLACK") -> {
                AccessPass(
                    id = "dyn-black-1",
                    passCode = code,
                    visitorName = "Banned Transporter (Arap)",
                    vehicleRegistration = "KCE 999X",
                    passengerCount = 1,
                    category = PassCategory.VEHICLE,
                    status = ValidationStatus.BLACKLISTED,
                    blacklistReason = "Banned by Estate Management: Repeated unauthorized commercial solicitation and illegal waste dumping.",
                    residentName = "Management",
                    estateUnit = "Gatehouse Security Office",
                    validFrom = currentTime - 86400000,
                    validUntil = currentTime + 86400000
                )
            }
            uppercaseCode.contains("EXP") || uppercaseCode.contains("EXPIRED") -> {
                AccessPass(
                    id = "dyn-expired-1",
                    passCode = code,
                    visitorName = "Amani Gicheru (Delivery)",
                    vehicleRegistration = "KDA 412A",
                    passengerCount = 1,
                    category = PassCategory.DELIVERY,
                    status = ValidationStatus.EXPIRED,
                    residentName = "Sarah Wanjiku",
                    estateUnit = "Apartment 5C",
                    validFrom = currentTime - 86400000, // Valid yesterday
                    validUntil = currentTime - 3600000 // Expired 1 hour ago
                )
            }
            uppercaseCode.contains("GROUP") -> {
                AccessPass(
                    id = "dyn-group-1",
                    passCode = code,
                    visitorName = "The Karanja Family",
                    vehicleRegistration = "KDD 555Y",
                    passengerCount = 6,
                    category = PassCategory.GROUP,
                    status = ValidationStatus.SUCCESS,
                    residentName = "Patrick Karanja",
                    estateUnit = "House 8A",
                    validFrom = currentTime - 3600000,
                    validUntil = currentTime + 28800000
                )
            }
            else -> {
                AccessPass(
                    id = UUID.randomUUID().toString(),
                    passCode = code,
                    visitorName = "David Kiprop",
                    vehicleRegistration = "KDC 712L",
                    passengerCount = 1,
                    category = PassCategory.PERSONAL,
                    status = ValidationStatus.SUCCESS,
                    residentName = "Fatma Ali",
                    estateUnit = "Penthouse 3",
                    validFrom = currentTime - 3600000,
                    validUntil = currentTime + 7200000
                )
            }
        }
    }

    // Pre-populate core sample passes so there is rich material to play with
    suspend fun prepopulateSamplePasses(currentTime: Long = System.currentTimeMillis()) = withContext(Dispatchers.IO) {
        val samples = listOf(
            AccessPass(
                id = "pass-valid-1",
                passCode = "1234",
                visitorName = "Nuru Kibet (Gas Delivery)",
                vehicleRegistration = "KCA 123B",
                passengerCount = 1,
                category = PassCategory.DELIVERY,
                status = ValidationStatus.SUCCESS,
                residentName = "Peter Kamau",
                estateUnit = "House 42",
                validFrom = currentTime - 3600000,
                validUntil = currentTime + 14400000
            ),
            AccessPass(
                id = "pass-valid-2",
                passCode = "5678",
                visitorName = "Dr. Amina Yusuf",
                vehicleRegistration = "KBZ 777M",
                passengerCount = 2,
                category = PassCategory.PERSONAL,
                status = ValidationStatus.SUCCESS,
                residentName = "Zahra Yusuf",
                estateUnit = "Unit 9",
                validFrom = currentTime - 1800000,
                validUntil = currentTime + 7200000
            ),
            AccessPass(
                id = "pass-group",
                passCode = "8888",
                visitorName = "Catering Crew (6 Pax)",
                vehicleRegistration = "KCD 890H",
                passengerCount = 6,
                category = PassCategory.GROUP,
                status = ValidationStatus.SUCCESS,
                residentName = "Kariuki Waithaka",
                estateUnit = "Villa 3",
                validFrom = currentTime - 7200000,
                validUntil = currentTime + 28800000
            ),
            AccessPass(
                id = "pass-expired",
                passCode = "9090",
                visitorName = "Mwangi Ndegwa (Plumbing)",
                vehicleRegistration = "KBC 456D",
                passengerCount = 1,
                category = PassCategory.UTILITY,
                status = ValidationStatus.EXPIRED,
                residentName = "Jane Koech",
                estateUnit = "Cottage A",
                validFrom = currentTime - 86400000,
                validUntil = currentTime - 7200000
            ),
            AccessPass(
                id = "pass-blacklisted",
                passCode = "6666",
                visitorName = "Babu Omanga",
                vehicleRegistration = "KBB 666B",
                passengerCount = 1,
                category = PassCategory.PERSONAL,
                status = ValidationStatus.BLACKLISTED,
                blacklistReason = "ALARM: Resident reported stalking behavior. Prohibited from entry.",
                residentName = "Mary Mwangi",
                estateUnit = "Apartment 12D",
                validFrom = currentTime - 86400000,
                validUntil = currentTime + 86400000 * 30
            )
        )
        accessPassDao.insertPasses(samples)
    }
}
