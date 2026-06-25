package com.example.sysmonitor.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sysmonitor.data.model.LogLevel
import com.example.sysmonitor.data.model.LogSource
import com.example.sysmonitor.data.model.LogModel
import com.example.sysmonitor.data.repository.MockDataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LogsUiState(
    val isLoading: Boolean = false,
    val logs: List<LogModel> = emptyList(),
    val filteredLogs: List<LogModel> = emptyList(),
    val searchQuery: String = "",
    val selectedLevel: LogLevel? = null,
    val selectedSource: LogSource? = null,
    val errorMessage: String? = null,
    val showClearConfirmDialog: Boolean = false,
    val showExportSuccess: Boolean = false,
    
    val totalLogs: Int = 0,
    val totalAuth: Int = 0,
    val totalSuccess: Int = 0,
    val totalErrors: Int = 0
)

class LogsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LogsUiState())
    val uiState: StateFlow<LogsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            MockDataStore.logs.collectLatest { rawLogs ->
                _uiState.update { state ->
                    val sortedLogs = rawLogs.sortedByDescending { it.id } // mock sort newest first
                    state.copy(
                        isLoading = false,
                        logs = sortedLogs,
                        filteredLogs = applyFilters(sortedLogs, state.searchQuery, state.selectedLevel, state.selectedSource),
                        totalLogs = sortedLogs.size,
                        totalAuth = sortedLogs.count { it.source == LogSource.AUTH },
                        totalSuccess = sortedLogs.count { it.level == LogLevel.SUCCESS },
                        totalErrors = sortedLogs.count { it.level == LogLevel.ERROR }
                    )
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                filteredLogs = applyFilters(state.logs, query, state.selectedLevel, state.selectedSource)
            )
        }
    }

    fun onLevelFilterChange(level: LogLevel?) {
        _uiState.update { state ->
            state.copy(
                selectedLevel = level,
                filteredLogs = applyFilters(state.logs, state.searchQuery, level, state.selectedSource)
            )
        }
    }

    fun onSourceFilterChange(source: LogSource?) {
        _uiState.update { state ->
            state.copy(
                selectedSource = source,
                filteredLogs = applyFilters(state.logs, state.searchQuery, state.selectedLevel, source)
            )
        }
    }

    private fun applyFilters(
        logs: List<LogModel>,
        query: String,
        level: LogLevel?,
        source: LogSource?
    ): List<LogModel> {
        return logs
            .filter { level == null || it.level == level }
            .filter { source == null || it.source == source }
            .filter { query.isBlank() || it.message.contains(query, ignoreCase = true) || (it.relatedServer?.contains(query, ignoreCase = true) == true) || (it.relatedProject?.contains(query, ignoreCase = true) == true) }
    }

    fun triggerClearLogsDialog() {
        _uiState.update { it.copy(showClearConfirmDialog = true) }
    }

    fun dismissClearLogsDialog() {
        _uiState.update { it.copy(showClearConfirmDialog = false) }
    }

    fun confirmClearLogs() {
        MockDataStore.clearLogs()
        _uiState.update { it.copy(showClearConfirmDialog = false) }
    }

    fun exportLogs() {
        _uiState.update { it.copy(showExportSuccess = true) }
        viewModelScope.launch {
            kotlinx.coroutines.delay(3000)
            _uiState.update { it.copy(showExportSuccess = false) }
        }
    }
}