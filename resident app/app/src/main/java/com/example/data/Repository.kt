package com.example.data

import kotlinx.coroutines.flow.Flow

class AccessPassRepository(private val database: AppDatabase) {
    val visitorPassDao = database.visitorPassDao()
    val trustedIndividualDao = database.trustedIndividualDao()
    val gateAlertDao = database.gateAlertDao()

    // Visitor Pass Actions
    val allPasses: Flow<List<VisitorPass>> = visitorPassDao.getAllPasses()
    
    suspend fun insertPass(pass: VisitorPass) {
        visitorPassDao.insertPass(pass)
    }

    suspend fun updatePass(pass: VisitorPass) {
        visitorPassDao.updatePass(pass)
    }

    suspend fun getPassById(id: String): VisitorPass? {
        return visitorPassDao.getPassById(id)
    }

    suspend fun deletePassById(id: String) {
        visitorPassDao.deletePassById(id)
    }

    // Trusted Individuals Actions
    val allIndividuals: Flow<List<TrustedIndividual>> = trustedIndividualDao.getAllIndividuals()

    suspend fun insertIndividual(individual: TrustedIndividual) {
        trustedIndividualDao.insertIndividual(individual)
    }

    suspend fun deleteIndividualById(id: Long) {
        trustedIndividualDao.deleteIndividualById(id)
    }

    // Gate Alerts Actions
    val allAlerts: Flow<List<GateAlert>> = gateAlertDao.getAllAlerts()
    val unreadAlertsCount: Flow<Int> = gateAlertDao.getUnreadCount()

    suspend fun insertAlert(alert: GateAlert) {
        gateAlertDao.insertAlert(alert)
    }

    suspend fun markAlertAsRead(id: Long) {
        gateAlertDao.markAsRead(id)
    }

    suspend fun markAllAlertsAsRead() {
        gateAlertDao.markAllAsRead()
    }
}
