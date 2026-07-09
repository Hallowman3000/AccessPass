package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter

enum class PassCategory {
    PERSONAL,
    DELIVERY,
    UTILITY,
    GROUP,
    PEDESTRIAN,
    VEHICLE;

    val displayName: String
        get() = when (this) {
            PERSONAL -> "Personal Visitor"
            DELIVERY -> "Delivery Services"
            UTILITY -> "Utility & Maintenance"
            GROUP -> "Group Pass"
            PEDESTRIAN -> "Pedestrian Access"
            VEHICLE -> "Vehicle Access"
        }
}

enum class ValidationStatus {
    SUCCESS,
    EXPIRED,
    BLACKLISTED,
    NOT_FOUND;

    val displayName: String
        get() = when (this) {
            SUCCESS -> "Access Granted"
            EXPIRED -> "Pass Expired / Invalid"
            BLACKLISTED -> "SECURITY ALERT: Blacklisted!"
            NOT_FOUND -> "Invalid PIN or QR Code"
        }
}

@Entity(tableName = "access_passes")
data class AccessPass(
    @PrimaryKey val id: String,
    val passCode: String,
    val visitorName: String,
    val vehicleRegistration: String?,
    val passengerCount: Int = 1,
    val category: PassCategory,
    val status: ValidationStatus,
    val blacklistReason: String? = null,
    val residentName: String,
    val estateUnit: String,
    val validFrom: Long,
    val validUntil: Long,
    val isLocalOnly: Boolean = false
) {
    fun isValid(currentTime: Long): Boolean {
        if (status == ValidationStatus.BLACKLISTED) return false
        if (status == ValidationStatus.EXPIRED) return false
        return currentTime in validFrom..validUntil
    }
}

@Entity(tableName = "entry_logs")
data class EntryLog(
    @PrimaryKey val id: String,
    val passId: String?,
    val passCode: String,
    val visitorName: String,
    val vehicleRegistration: String?,
    val passengerCount: Int,
    val timestamp: Long,
    val status: ValidationStatus,
    val entryMode: String, // VEHICLE, PEDESTRIAN, GROUP
    val guardNotes: String?,
    val synced: Boolean = false
)

class DatabaseConverters {
    @TypeConverter
    fun fromPassCategory(category: PassCategory): String = category.name

    @TypeConverter
    fun toPassCategory(value: String): PassCategory = PassCategory.valueOf(value)

    @TypeConverter
    fun fromValidationStatus(status: ValidationStatus): String = status.name

    @TypeConverter
    fun toValidationStatus(value: String): ValidationStatus = ValidationStatus.valueOf(value)
}
