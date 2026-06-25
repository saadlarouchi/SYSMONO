package com.example.sysmonitor.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sysmonitor.data.model.AlertModel
import com.example.sysmonitor.data.repository.MockDataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AlertsUiState(
    val alerts: List<AlertModel> = emptyList(),
    val loadingAlertIds: Set<String> = emptySet()
)

class AlertsViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AlertsUiState())
    val uiState: StateFlow<AlertsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            MockDataStore.alerts.collectLatest { list ->
                _uiState.update { it.copy(alerts = list) }
            }
        }
    }

    fun acknowledgeAlert(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(loadingAlertIds = it.loadingAlertIds + id) }
            MockDataStore.acknowledgeAlert(id)
            _uiState.update { it.copy(loadingAlertIds = it.loadingAlertIds - id) }
        }
    }

    fun resolveAlert(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(loadingAlertIds = it.loadingAlertIds + id) }
            MockDataStore.resolveAlert(id)
            _uiState.update { it.copy(loadingAlertIds = it.loadingAlertIds - id) }
        }
    }

    fun deleteAlert(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(loadingAlertIds = it.loadingAlertIds + id) }
            MockDataStore.deleteAlert(id)
            _uiState.update { it.copy(loadingAlertIds = it.loadingAlertIds - id) }
        }
    }
}
