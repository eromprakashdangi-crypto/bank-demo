package com.dev.bankdemo

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.supervisorScope

data class DashboardResult(
    val profile: String?,
    val balance: Double?,
    val alerts: List<String>?
)

class DashboardRepository(private val api: BankApi) {
    suspend fun loadDashboardData(): DashboardResult = supervisorScope {
        val profile = async(Dispatchers.IO) { runCatching { api.getProfile() } }
        val balance = async(Dispatchers.IO) { runCatching { api.getBalance() } }
        val alerts = async(Dispatchers.IO) { runCatching { api.getAlerts() } }

        DashboardResult(
            profile = profile.await().getOrNull(),
            balance = balance.await().getOrNull(),
            alerts = alerts.await().getOrNull()
        )
    }
}

interface BankApi {
    suspend fun getProfile(): String
    suspend fun getBalance(): Double
    suspend fun getAlerts(): List<String>
}