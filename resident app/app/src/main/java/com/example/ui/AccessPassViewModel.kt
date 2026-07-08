package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.AppDatabase
import com.example.data.AccessPassRepository
import com.example.data.GateAlert
import com.example.data.TrustedIndividual
import com.example.data.VisitorPass
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class AccessPassViewModel(application: Application) : AndroidViewModel(application) {

    private val database = Room.databaseBuilder(
        application,
        AppDatabase::class.java, "access_pass_db"
    ).fallbackToDestructiveMigration().build()

    private val repository = AccessPassRepository(database)

    // Flow states from DB
    val allPasses: StateFlow<List<VisitorPass>> = repository.allPasses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allIndividuals: StateFlow<List<TrustedIndividual>> = repository.allIndividuals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAlerts: StateFlow<List<GateAlert>> = repository.allAlerts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadAlertsCount: StateFlow<Int> = repository.unreadAlertsCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // Form states for creating a pass
    val visitorName = MutableStateFlow("")
    val vehicleRegistration = MutableStateFlow("")
    val selectedCategory = MutableStateFlow("Personal Visitor") // Default
    val validityHours = MutableStateFlow(24) // Default 24 hours

    // Form states for creating a trusted individual
    val individualName = MutableStateFlow("")
    val individualRole = MutableStateFlow("Domestic Worker") // Default
    val individualSchedule = MutableStateFlow("Daily") // Default

    // UI Toast or status banner state
    private val _uiNotification = MutableStateFlow<String?>(null)
    val uiNotification: StateFlow<String?> = _uiNotification.asStateFlow()

    // Navigation and tab state
    private val _currentTab = MutableStateFlow("dashboard") // dashboard, create, trusted, alerts
    val currentTab: StateFlow<String> = _currentTab.asStateFlow()

    // Currently viewed QR Code pass details
    private val _viewingPass = MutableStateFlow<VisitorPass?>(null)
    val viewingPass: StateFlow<VisitorPass?> = _viewingPass.asStateFlow()

    init {
        // Seed default trusted individuals and history if DB is empty
        viewModelScope.launch {
            repository.allIndividuals.collect { list ->
                if (list.isEmpty()) {
                    seedDefaultData()
                }
            }
        }
    }

    fun setTab(tab: String) {
        _currentTab.value = tab
    }

    fun viewPass(pass: VisitorPass?) {
        _viewingPass.value = pass
    }

    fun clearNotification() {
        _uiNotification.value = null
    }

    // Create a new Visitor Pass
    fun createVisitorPass(onSuccess: () -> Unit) {
        val name = visitorName.value.trim()
        if (name.isEmpty()) {
            _uiNotification.value = "Error: Visitor name cannot be empty."
            return
        }

        val category = selectedCategory.value
        val vehicle = vehicleRegistration.value.trim().ifEmpty { null }
        val hours = validityHours.value

        val id = UUID.randomUUID().toString()
        val validityStart = System.currentTimeMillis()
        val validityEnd = validityStart + (hours * 60 * 60 * 1000L)
        val passId = "ACSPSS-$category-$id".take(32).uppercase() // Clean QR token

        val newPass = VisitorPass(
            id = id,
            visitorName = name,
            category = category,
            vehicleRegistration = vehicle,
            validityStart = validityStart,
            validityEnd = validityEnd,
            passId = passId,
            status = "Pending",
            createdAt = System.currentTimeMillis()
        )

        viewModelScope.launch {
            repository.insertPass(newPass)
            _uiNotification.value = "Pass successfully generated for $name!"
            
            // Auto open the QR view
            _viewingPass.value = newPass
            
            // Reset fields
            visitorName.value = ""
            vehicleRegistration.value = ""
            selectedCategory.value = "Personal Visitor"
            validityHours.value = 24
            
            onSuccess()
        }
    }

    // Create a new Trusted Individual
    fun createTrustedIndividual() {
        val name = individualName.value.trim()
        if (name.isEmpty()) {
            _uiNotification.value = "Error: Name cannot be empty."
            return
        }

        val role = individualRole.value
        val schedule = individualSchedule.value
        // Generate a clean 6-digit access PIN
        val code = (100000..999999).random().toString()

        val trusted = TrustedIndividual(
            name = name,
            role = role,
            schedule = schedule,
            passCode = code
        )

        viewModelScope.launch {
            repository.insertIndividual(trusted)
            _uiNotification.value = "Registered $name as long-term $role!"
            
            // Reset fields
            individualName.value = ""
            individualRole.value = "Domestic Worker"
            individualSchedule.value = "Daily"
            
            // Switch to trusted list view tab
            _currentTab.value = "trusted"
        }
    }

    // Delete a trusted individual
    fun removeTrustedIndividual(id: Long, name: String) {
        viewModelScope.launch {
            repository.deleteIndividualById(id)
            _uiNotification.value = "Removed trusted access for $name."
        }
    }

    // Delete a visitor pass from history
    fun deleteVisitorPass(id: String, name: String) {
        viewModelScope.launch {
            repository.deletePassById(id)
            _uiNotification.value = "Deleted pass for $name."
        }
    }

    // Clear all alerts
    fun clearAllAlerts() {
        viewModelScope.launch {
            repository.markAllAlertsAsRead()
            _uiNotification.value = "All alerts marked as read."
        }
    }

    fun markAlertAsRead(id: Long) {
        viewModelScope.launch {
            repository.markAlertAsRead(id)
        }
    }

    // Simulate Gate Processing & Push Notification
    // This represents a gate security officer scanning the QR code and admitting/checking out the visitor
    fun simulateGateScan(pass: VisitorPass, action: String) { // action = "ENTRY" or "EXIT"
        viewModelScope.launch {
            val updatedStatus = if (action == "ENTRY") "Active on Site" else "Checked Out"
            val updatedPass = pass.copy(status = updatedStatus)
            repository.updatePass(updatedPass)

            // Create real-time notification alert
            val alert = GateAlert(
                visitorName = pass.visitorName,
                passId = pass.passId,
                category = pass.category,
                actionType = action,
                timestamp = System.currentTimeMillis(),
                isRead = false
            )
            repository.insertAlert(alert)

            // Trigger visual in-app push notification banner
            val actionText = if (action == "ENTRY") "entered the estate" else "exited the estate"
            _uiNotification.value = "Gate Alert: ${pass.visitorName} ($action) has $actionText."
            
            // If we are looking at this pass in QR view, update it
            if (_viewingPass.value?.id == pass.id) {
                _viewingPass.value = updatedPass
            }
        }
    }

    // Simulate general random gate activities for pending passes to demonstrate real-time alerts
    fun triggerRandomGateSimulation() {
        viewModelScope.launch {
            val passes = allPasses.value
            val pendingPasses = passes.filter { it.status == "Pending" }
            val activePasses = passes.filter { it.status == "Active on Site" }

            if (pendingPasses.isNotEmpty() && (activePasses.isEmpty() || (0..1).random() == 0)) {
                // Simulate checking in a pending visitor
                val randomPass = pendingPasses.random()
                simulateGateScan(randomPass, "ENTRY")
            } else if (activePasses.isNotEmpty()) {
                // Simulate checking out an active visitor
                val randomPass = activePasses.random()
                simulateGateScan(randomPass, "EXIT")
            } else {
                // Create a temporary mock pending pass, then check it in
                val names = listOf("John Kamau", "Amina Omondi", "David Kiprop", "Grace Mutua", "Sarah Mwangi")
                val categories = listOf("Personal Visitor", "Delivery Personnel", "Ride-Hailing Driver", "Group Pass")
                val name = names.random()
                val category = categories.random()
                val id = UUID.randomUUID().toString()
                
                val mockPass = VisitorPass(
                    id = id,
                    visitorName = name,
                    category = category,
                    vehicleRegistration = if ((0..1).random() == 0) "KCD ${ (100..999).random() }${ ('A'..'Z').random() }" else null,
                    validityStart = System.currentTimeMillis(),
                    validityEnd = System.currentTimeMillis() + (24 * 60 * 60 * 1000L),
                    passId = "ACSPSS-$category-$id".take(32).uppercase(),
                    status = "Pending",
                    createdAt = System.currentTimeMillis()
                )
                repository.insertPass(mockPass)
                simulateGateScan(mockPass, "ENTRY")
            }
        }
    }

    private suspend fun seedDefaultData() {
        // Initial setup data for demo
        val defaultTrusted = listOf(
            TrustedIndividual(name = "Florence Atieno", role = "Domestic Worker", schedule = "Mon, Wed, Fri", passCode = "482015"),
            TrustedIndividual(name = "Julius Njoroge", role = "Gardener", schedule = "Tue, Thu", passCode = "891240"),
            TrustedIndividual(name = "Esther Wambui", role = "Family Member", schedule = "Daily", passCode = "105672")
        )
        for (ind in defaultTrusted) {
            repository.insertIndividual(ind)
        }

        // Initial visitor history
        val id1 = UUID.randomUUID().toString()
        val pass1 = VisitorPass(
            id = id1,
            visitorName = "Abdi Ibrahim",
            category = "Personal Visitor",
            vehicleRegistration = "KBB 412F",
            validityStart = System.currentTimeMillis() - 48 * 60 * 60 * 1000L,
            validityEnd = System.currentTimeMillis() - 24 * 60 * 60 * 1000L,
            passId = "ACSPSS-PV-$id1".take(32).uppercase(),
            status = "Checked Out",
            createdAt = System.currentTimeMillis() - 48 * 60 * 60 * 1000L
        )

        val id2 = UUID.randomUUID().toString()
        val pass2 = VisitorPass(
            id = id2,
            visitorName = "Jumia Express (Peter)",
            category = "Delivery Personnel",
            vehicleRegistration = "KMFC 102Z",
            validityStart = System.currentTimeMillis() - 2 * 60 * 60 * 1000L,
            validityEnd = System.currentTimeMillis() + 4 * 60 * 60 * 1000L,
            passId = "ACSPSS-DP-$id2".take(32).uppercase(),
            status = "Active on Site",
            createdAt = System.currentTimeMillis() - 2 * 60 * 60 * 1000L
        )

        val id3 = UUID.randomUUID().toString()
        val pass3 = VisitorPass(
            id = id3,
            visitorName = "Uber Rider (Kelvin)",
            category = "Ride-Hailing Driver",
            vehicleRegistration = "KDL 904A",
            validityStart = System.currentTimeMillis() - 10 * 60 * 1000L,
            validityEnd = System.currentTimeMillis() + 50 * 60 * 1000L,
            passId = "ACSPSS-RH-$id3".take(32).uppercase(),
            status = "Pending",
            createdAt = System.currentTimeMillis() - 10 * 60 * 1000L
        )

        repository.insertPass(pass1)
        repository.insertPass(pass2)
        repository.insertPass(pass3)

        // Seed some history of alerts
        repository.insertAlert(GateAlert(visitorName = "Abdi Ibrahim", passId = pass1.passId, category = "Personal Visitor", actionType = "ENTRY", timestamp = System.currentTimeMillis() - 48 * 60 * 60 * 1000L, isRead = true))
        repository.insertAlert(GateAlert(visitorName = "Abdi Ibrahim", passId = pass1.passId, category = "Personal Visitor", actionType = "EXIT", timestamp = System.currentTimeMillis() - 40 * 60 * 60 * 1000L, isRead = true))
        repository.insertAlert(GateAlert(visitorName = "Jumia Express (Peter)", passId = pass2.passId, category = "Delivery Personnel", actionType = "ENTRY", timestamp = System.currentTimeMillis() - 2 * 60 * 60 * 1000L, isRead = true))
    }
}
