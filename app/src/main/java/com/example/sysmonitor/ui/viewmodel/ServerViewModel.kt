package com.example.sysmonitor.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sysmonitor.data.model.CreateServerRequest
import com.example.sysmonitor.data.model.ServerModel
import com.example.sysmonitor.data.repository.ServerRepositoryImpl
import com.example.sysmonitor.data.repository.TokenManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ─────────────────────────────────────────
// LIST STATE
// ─────────────────────────────────────────

data class ServerListUiState(
    val isLoading: Boolean         = false,
    val servers: List<ServerModel> = emptyList(),
    val errorMessage: String?      = null
)

// ─────────────────────────────────────────
// CREATE STATE
// ─────────────────────────────────────────

data class ServerCreateUiState(
    val isLoading: Boolean    = false,
    val isSuccess: Boolean    = false,   // ✅ isSuccess (not "success")
    val errorMessage: String? = null
)

// ─────────────────────────────────────────
// DETAIL STATE  ← NEW
// ─────────────────────────────────────────

data class ServerDetailUiState(
    val isLoading: Boolean    = false,
    val isActionLoading: Boolean = false,
    val server: ServerModel?  = null,
    val errorMessage: String? = null,
    val actionSuccess: String? = null,
    val actionError: String?  = null
)

// ─────────────────────────────────────────
// VIEWMODEL
// ─────────────────────────────────────────

class ServerViewModel(application: Application) : AndroidViewModel(application) {

    private val _listState   = MutableStateFlow(ServerListUiState())
    val listState: StateFlow<ServerListUiState>   = _listState.asStateFlow()

    private val _createState = MutableStateFlow(ServerCreateUiState())
    val createState: StateFlow<ServerCreateUiState> = _createState.asStateFlow()

    // ✅ NEW — detail state for ServerDetailScreen
    private val _detailState = MutableStateFlow(ServerDetailUiState())
    val detailState: StateFlow<ServerDetailUiState> = _detailState.asStateFlow()

    private val repo = ServerRepositoryImpl(TokenManager(application))
    private var currentDetailId: String? = null

    init { startObserving() }

    // ─────────────────────────────────────
    // REACTIVE OBSERVER
    // ─────────────────────────────────────

    private fun startObserving() {
        _listState.update { it.copy(isLoading = true, errorMessage = null) }
        repo.serversFlow.onEach { list ->
            if (_listState.value.isLoading) delay(400) // Initial loading realism
            
            _listState.update { it.copy(isLoading = false, servers = list) }
            
            // Auto-update detail screen if viewing one
            currentDetailId?.let { id ->
                val server = list.find { it.id == id }
                _detailState.update { it.copy(server = server) }
            }
        }.launchIn(viewModelScope)
    }

    // ─────────────────────────────────────
    // LIST
    // ─────────────────────────────────────

    fun loadServers() {
        // Handled reactively
    }

    fun deleteServer(id: String) {
        viewModelScope.launch {
            repo.deleteServer(id).fold(
                onSuccess = { /* Flow handles update */ },
                onFailure = { err ->
                    _listState.update { it.copy(errorMessage = err.message) }
                }
            )
        }
    }

    // ─────────────────────────────────────
    // CREATE
    // ─────────────────────────────────────

    fun createServer(
        name: String,
        ipAddress: String,
        os: String = "",
        location: String = ""
    ) {
        viewModelScope.launch {
            _createState.update { it.copy(isLoading = true, errorMessage = null) }
            repo.createServer(CreateServerRequest(name, ipAddress, os, location)).fold(
                onSuccess = {
                    _createState.update { it.copy(isLoading = false, isSuccess = true) }
                    // Flow handles update
                },
                onFailure = { err ->
                    _createState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    fun resetCreateState() { _createState.update { ServerCreateUiState() } }

    // ─────────────────────────────────────
    // DETAIL
    // ─────────────────────────────────────

    // Load a single server from the already-loaded list
    fun loadServerDetail(serverId: String) {
        currentDetailId = serverId
        val server = _listState.value.servers.find { it.id == serverId }
        _detailState.update { 
            it.copy(
                isLoading = false, 
                server = server, 
                errorMessage = if (server == null && !_listState.value.isLoading) "Serveur introuvable" else null
            ) 
        }
    }

    fun restartServer(serverId: String) {
        viewModelScope.launch {
            _detailState.update { it.copy(isActionLoading = true, actionSuccess = null, actionError = null) }
            
            repo.updateServerStatus(serverId, "restarting") // Emits UI update instantly
            delay(2500) // Simulate execution
            
            repo.updateServerStatus(serverId, "online")
            _detailState.update { it.copy(isActionLoading = false, actionSuccess = "Serveur redémarré avec succès") }
        }
    }

    fun stopServer(serverId: String) {
        viewModelScope.launch {
            _detailState.update { it.copy(isActionLoading = true, actionSuccess = null, actionError = null) }
            
            repo.updateServerStatus(serverId, "stopping") // Emits UI update instantly
            delay(2000) // Simulate execution
            
            repo.updateServerStatus(serverId, "stopped")
            _detailState.update { it.copy(isActionLoading = false, actionSuccess = "Serveur arrêté") }
        }
    }

    fun clearDetailMessages() {
        _detailState.update { it.copy(actionSuccess = null, actionError = null) }
    }
}