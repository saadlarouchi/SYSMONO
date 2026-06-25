package com.example.sysmonitor.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sysmonitor.data.model.MetricsModel
import com.example.sysmonitor.data.repository.MockDashboardRepository
import com.example.sysmonitor.data.repository.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.combine
import com.example.sysmonitor.data.repository.MockDataStore
import com.example.sysmonitor.data.model.GlobalEvent

data class DashboardUiState(
    val isLoading: Boolean     = false,
    val isRefreshing: Boolean  = false,
    val metrics: MetricsModel? = null,
    val errorMessage: String?  = null,
    val systemStatus: String   = "Opérationnel",
    val recentEvents: List<GlobalEvent> = emptyList()
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private val tokenManager = TokenManager(application)

    private val _recentGlobalEvents = MutableStateFlow<List<GlobalEvent>>(emptyList())

    init { 
        startObserving()
        viewModelScope.launch {
            MockDataStore.globalEvents.collect { event ->
                _recentGlobalEvents.update { list ->
                    (listOf(event) + list).take(3)
                }
            }
        }
    }

    private fun startObserving() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        
        combine(
            MockDataStore.dashboardMetrics,
            MockDataStore.alerts,
            MockDataStore.servers,
            _recentGlobalEvents
        ) { metrics, alerts, servers, events ->
            if (_uiState.value.isLoading) delay(600)
            
            val criticalAlerts = alerts.count { it.typeRaw.lowercase() == "critical" }
            val warningAlerts = alerts.count { it.typeRaw.lowercase() == "warning" }
            val offlineServers = servers.count { it.statusRaw == "offline" || it.statusRaw == "error" }
            
            val status = when {
                criticalAlerts > 0 || offlineServers > 0 -> "Critique"
                warningAlerts > 0 -> "Dégradé"
                else -> "Opérationnel"
            }
            
            _uiState.update { 
                it.copy(
                    isLoading = false, 
                    isRefreshing = false, 
                    metrics = metrics,
                    systemStatus = status,
                    recentEvents = events
                ) 
            }
        }.launchIn(viewModelScope)
    }

    fun loadMetrics() {
        // Handled reactively
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            delay(500)
            _uiState.update { it.copy(isRefreshing = false) } // The flow is already giving us the latest data
        }
    }

    fun clearError() { _uiState.update { it.copy(errorMessage = null) } }
}