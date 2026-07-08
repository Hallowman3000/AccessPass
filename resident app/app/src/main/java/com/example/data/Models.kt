package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "visitor_passes")
data class VisitorPass(
    @PrimaryKey val id: String,
    val visitorName: String,
    val category: String, // "Personal Visitor", "Delivery Personnel", "Ride-Hailing Driver", "Group Pass"
    val vehicleRegistration: String?,
    val validityStart: Long,
    val validityEnd: Long,
    val passId: String, // secure QR identifier
    val status: String, // "Pending", "Active on Site", "Checked Out", "Expired"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "trusted_individuals")
data class TrustedIndividual(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val role: String, // "Domestic Worker", "Gardener", "Family Member", "Other"
    val schedule: String, // "Daily", "Mon-Fri", "Weekends", "Mon, Wed, Fri"
    val passCode: String,
    val status: String = "Active" // "Active", "Suspended"
)

@Entity(tableName = "gate_alerts")
data class GateAlert(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val visitorName: String,
    val passId: String,
    val category: String,
    val actionType: String, // "ENTRY", "EXIT"
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)
