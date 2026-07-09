package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.AccessPass
import com.example.data.model.EntryLog
import com.example.data.model.PassCategory
import com.example.data.model.ValidationStatus
import com.example.data.repository.AccessPassRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ValidationUiState {
    object Idle : ValidationUiState
    object Loading : ValidationUiState
    data class Validated(val pass: AccessPass, val actualStatus: ValidationStatus) : ValidationUiState
    data class NotFound(val code: String) : ValidationUiState
}

enum class GateProcessingMode {
    VEHICLE,
    PEDESTRIAN,
    GROUP;

    val displayName: String
        get() = when (this) {
            VEHICLE -> "Vehicle"
            PEDESTRIAN -> "Pedestrian"
            GROUP -> "Group Pass"
        }
}

class GateViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = AccessPassRepository(
        database.accessPassDao(),
        database.entryLogDao()
    )

    val isOnline: StateFlow<Boolean> = repository.isOnline
    val allEntryLogs: StateFlow<List<EntryLog>> = repository.allEntryLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unsyncedCount: StateFlow<Int> = repository.unsyncedCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // Current Active Tab/Processing Mode
    private val _currentMode = MutableStateFlow(GateProcessingMode.VEHICLE)
    val currentMode: StateFlow<GateProcessingMode> = _currentMode.asStateFlow()

    // Current input values for manual PIN or Vehicle Search
    private val _manualPinInput = MutableStateFlow("")
    val manualPinInput: StateFlow<String> = _manualPinInput.asStateFlow()

    private val _vehicleRegInput = MutableStateFlow("")
    val vehicleRegInput: StateFlow<String> = _vehicleRegInput.asStateFlow()

    // Active pass validation overlay state
    private val _validationState = MutableStateFlow<ValidationUiState>(ValidationUiState.Idle)
    val validationState: StateFlow<ValidationUiState> = _validationState.asStateFlow()

    // Status notifications (toast-like)
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        viewModelScope.launch {
            // Prepopulate database with initial sample records
            repository.prepopulateSamplePasses()
        }
    }

    fun setProcessingMode(mode: GateProcessingMode) {
        _currentMode.value = mode
    }

    fun updateManualPinInput(input: String) {
        _manualPinInput.value = input
    }

    fun updateVehicleRegInput(input: String) {
        _vehicleRegInput.value = input
    }

    fun toggleOnlineStatus() {
        repository.setOnlineStatus(!isOnline.value)
        val stateText = if (isOnline.value) "ONLINE (Cloud Connected)" else "OFFLINE (Local Resilient Mode)"
        _toastMessage.value = "Switching to $stateText"
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    // Trigger QR code or PIN check
    fun validatePassCode(code: String) {
        if (code.trim().isEmpty()) return
        
        viewModelScope.launch {
            _validationState.value = ValidationUiState.Loading
            val pass = repository.getPassByCode(code.trim())
            
            if (pass == null) {
                _validationState.value = ValidationUiState.NotFound(code)
            } else {
                // Check if expired based on current time
                val currentTime = System.currentTimeMillis()
                val status = if (pass.status == ValidationStatus.BLACKLISTED) {
                    ValidationStatus.BLACKLISTED
                } else if (!pass.isValid(currentTime)) {
                    ValidationStatus.EXPIRED
                } else {
                    ValidationStatus.SUCCESS
                }
                _validationState.value = ValidationUiState.Validated(pass, status)
            }
        }
    }

    // Trigger Vehicle Plate Look Up
    fun lookupVehicleRegistration() {
        val reg = _vehicleRegInput.value.trim()
        if (reg.isEmpty()) return

        viewModelScope.launch {
            _validationState.value = ValidationUiState.Loading
            val pass = repository.getPassByVehicleRegistration(reg)

            if (pass == null) {
                _validationState.value = ValidationUiState.NotFound(reg)
            } else {
                val currentTime = System.currentTimeMillis()
                val status = if (pass.status == ValidationStatus.BLACKLISTED) {
                    ValidationStatus.BLACKLISTED
                } else if (!pass.isValid(currentTime)) {
                    ValidationStatus.EXPIRED
                } else {
                    ValidationStatus.SUCCESS
                }
                _validationState.value = ValidationUiState.Validated(pass, status)
            }
        }
    }

    // Confirm pass entry (Grant Entry)
    fun confirmEntry(pass: AccessPass, finalStatus: ValidationStatus, actualCount: Int, notes: String) {
        viewModelScope.launch {
            repository.logEntry(
                passCode = pass.passCode,
                visitorName = pass.visitorName,
                vehicleRegistration = pass.vehicleRegistration,
                passengerCount = actualCount,
                status = finalStatus,
                entryMode = _currentMode.value.name,
                guardNotes = notes,
                passId = pass.id
            )
            _validationState.value = ValidationUiState.Idle
            _manualPinInput.value = ""
            _vehicleRegInput.value = ""
            _toastMessage.value = "Access Logged Successfully!"
        }
    }

    // Log manual search entries or override entries
    fun logManualEntry(visitorName: String, regNo: String?, passengerCount: Int, status: ValidationStatus, notes: String) {
        viewModelScope.launch {
            repository.logEntry(
                passCode = "MANUAL-OVERRIDE",
                visitorName = visitorName,
                vehicleRegistration = regNo,
                passengerCount = passengerCount,
                status = status,
                entryMode = _currentMode.value.name,
                guardNotes = notes
            )
            _validationState.value = ValidationUiState.Idle
            _manualPinInput.value = ""
            _vehicleRegInput.value = ""
            _toastMessage.value = "Manual Entry Override Logged!"
        }
    }

    // Dismiss active validation card/overlay
    fun dismissValidation() {
        _validationState.value = ValidationUiState.Idle
    }

    // Trigger manual force sync of offline logs
    fun triggerSync() {
        viewModelScope.launch {
            if (!isOnline.value) {
                _toastMessage.value = "Cannot sync. Connect to network first!"
                return@launch
            }
            
            _toastMessage.value = "Starting database cache sync..."
            val count = repository.syncPendingLogs()
            _toastMessage.value = if (count > 0) {
                "Synchronized $count offline logs to AccessPass Cloud."
            } else {
                "All local logs are in-sync with cloud."
            }
        }
    }
}
