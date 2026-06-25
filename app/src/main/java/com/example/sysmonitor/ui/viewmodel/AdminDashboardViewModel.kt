package com.example.sysmonitor.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sysmonitor.data.model.GlobalEvent
import com.example.sysmonitor.data.model.NotificationModel
import com.example.sysmonitor.data.repository.MockDataStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminDashboardUiState(
    val totalUsers: Int = 0,
    val activeUsers: Int = 0,
    val totalServers: Int = 0,
    val onlineServers: Int = 0,
    val offlineServers: Int = 0,
    val totalProjects: Int = 0,
    val healthyProjects: Int = 0,
    val degradedProjects: Int = 0,
    val totalAlerts: Int = 0,
    val criticalAlerts: Int = 0,
    val totalLogsToday: Int = 0,
    val activeNotifications: Int = 0,
    
    val healthScore: String = "Excellent", // Excellent, Good, Warning, Critical
    
    val recentGlobalEvents: List<GlobalEvent> = emptyList(),
    val recentNotifications: List<NotificationModel> = emptyList(),
    
    val isSimulating: Boolean = false
)

class AdminDashboardViewModel : ViewModel() {

    private val _recentGlobalEvents = MutableStateFlow<List<GlobalEvent>>(emptyList())
    private val _isSimulating = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            MockDataStore.globalEvents.collect { event ->
                _recentGlobalEvents.update { list ->
                    (listOf(event) + list).take(10)
                }
            }
        }
    }

    val uiState: StateFlow<AdminDashboardUiState> = combine(
        MockDataStore.servers,
        MockDataStore.projects,
        MockDataStore.alerts,
        MockDataStore.logs,
        combine(MockDataStore.notifications, _recentGlobalEvents, _isSimulating) { n, e, isSim ->
            Triple(n, e, isSim)
        }
    ) { servers, projects, alerts, logs, (notifs, events, isSimulating) ->
        val onlineSrv = servers.count { it.statusRaw == "online" }
        val offlineSrv = servers.count { it.statusRaw == "offline" || it.statusRaw == "error" }
        
        val healthyProj = projects.count { it.health == "Healthy" }
        val degradedProj = projects.count { it.health == "Degraded" || it.health == "Offline" }
        
        val activeAlerts = alerts.filter { it.status == "Active" }
        val criticalAlertsCount = activeAlerts.count { it.typeRaw == "critical" }
        
        // Calculate health score
        val healthScore = when {
            criticalAlertsCount > 0 || offlineSrv > 0 -> "Critical"
            degradedProj > 0 || activeAlerts.size > 3 -> "Warning"
            activeAlerts.isNotEmpty() -> "Good"
            else -> "Excellent"
        }

        AdminDashboardUiState(
            totalUsers = MockDataStore.users.size,
            activeUsers = MockDataStore.users.size, // Mocked as all active for now
            totalServers = servers.size,
            onlineServers = onlineSrv,
            offlineServers = offlineSrv,
            totalProjects = projects.size,
            healthyProjects = healthyProj,
            degradedProjects = degradedProj,
            totalAlerts = activeAlerts.size,
            criticalAlerts = criticalAlertsCount,
            totalLogsToday = logs.size,
            activeNotifications = notifs.size,
            healthScore = healthScore,
            recentGlobalEvents = events,
            recentNotifications = notifs.take(5),
            isSimulating = isSimulating
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AdminDashboardUiState()
    )

    fun simulateCpuSpike() {
        viewModelScope.launch {
            _isSimulating.value = true
            delay(1500)
            MockDataStore.simulateCpuSpike()
            _isSimulating.value = false
        }
    }

    fun simulateServerFailure() {
        viewModelScope.launch {
            _isSimulating.value = true
            delay(1500)
            MockDataStore.simulateServerFailure()
            _isSimulating.value = false
        }
    }

    fun simulateDeploymentFailure() {
        viewModelScope.launch {
            _isSimulating.value = true
            MockDataStore.simulateDeploymentFailure()
            _isSimulating.value = false
        }
    }

    fun clearNotifications() {
        viewModelScope.launch {
            _isSimulating.value = true
            delay(1000)
            MockDataStore.clearNotifications()
            _isSimulating.value = false
        }
    }
}
