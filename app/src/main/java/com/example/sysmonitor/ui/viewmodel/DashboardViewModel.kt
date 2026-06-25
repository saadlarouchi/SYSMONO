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

data class DashboardUiState(
    val isLoading: Boolean     = false,
    val isRefreshing: Boolean  = false,
    val metrics: MetricsModel? = null,
    val errorMessage: String?  = null
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private val tokenManager = TokenManager(application)

    init { startObserving() }

    private fun startObserving() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        
        MockDashboardRepository.metricsFlow
            .onEach { metrics ->
                // Small delay to let the shimmer show on first load
                if (_uiState.value.isLoading) delay(600)
                _uiState.update { it.copy(isLoading = false, isRefreshing = false, metrics = metrics) }
            }
            .launchIn(viewModelScope)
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