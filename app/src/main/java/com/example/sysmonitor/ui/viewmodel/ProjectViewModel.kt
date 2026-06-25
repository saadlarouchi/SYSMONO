package com.example.sysmonitor.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sysmonitor.data.model.CreateProjectRequest
import com.example.sysmonitor.data.model.ProjectModel
import com.example.sysmonitor.data.model.ServerDropdownItem
import com.example.sysmonitor.data.repository.ProjectRepository
import com.example.sysmonitor.data.repository.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collectLatest

// ── List State
data class ProjectListUiState(
    val isLoading: Boolean         = false,
    val projects: List<ProjectModel> = emptyList(),
    val errorMessage: String?      = null,
    val loadingProjectIds: Set<String> = emptySet()
)

// ── Create State
data class ProjectCreateUiState(
    val isLoading: Boolean              = false,
    val isSuccess: Boolean              = false,
    val errorMessage: String?           = null,
    val servers: List<ServerDropdownItem> = emptyList(),
    val serversLoading: Boolean         = false
)

class ProjectViewModel(application: Application) : AndroidViewModel(application) {

    private val _listState   = MutableStateFlow(ProjectListUiState())
    val listState: StateFlow<ProjectListUiState> = _listState.asStateFlow()

    private val _createState = MutableStateFlow(ProjectCreateUiState())
    val createState: StateFlow<ProjectCreateUiState> = _createState.asStateFlow()

    private val repo = ProjectRepository()

    init { 
        observeProjects() 
    }

    private fun observeProjects() {
        viewModelScope.launch {
            repo.projectsFlow.collectLatest { list ->
                _listState.update { it.copy(projects = list, isLoading = false) }
            }
        }
    }

    fun loadProjects() {
        // Just a refresh stub, flow updates automatically
    }

    fun deployProject(id: String) {
        viewModelScope.launch {
            _listState.update { it.copy(loadingProjectIds = it.loadingProjectIds + id) }
            repo.deployProject(id)
            _listState.update { it.copy(loadingProjectIds = it.loadingProjectIds - id) }
        }
    }

    fun restartProject(id: String) {
        viewModelScope.launch {
            _listState.update { it.copy(loadingProjectIds = it.loadingProjectIds + id) }
            repo.restartProject(id)
            _listState.update { it.copy(loadingProjectIds = it.loadingProjectIds - id) }
        }
    }

    fun stopProject(id: String) {
        viewModelScope.launch {
            _listState.update { it.copy(loadingProjectIds = it.loadingProjectIds + id) }
            repo.stopProject(id)
            _listState.update { it.copy(loadingProjectIds = it.loadingProjectIds - id) }
        }
    }

    fun loadServers() {
        viewModelScope.launch {
            _createState.update { it.copy(serversLoading = true) }
            repo.getServersForDropdown().fold(
                onSuccess = { list -> _createState.update { it.copy(serversLoading = false, servers = list) } },
                onFailure = { _createState.update { it.copy(serversLoading = false) } }
            )
        }
    }

    fun createProject(name: String, description: String?, serverId: String?) {
        viewModelScope.launch {
            _createState.update { it.copy(isLoading = true, errorMessage = null) }
            repo.createProject(CreateProjectRequest(name, description, serverId)).fold(
                onSuccess = {
                    _createState.update { it.copy(isLoading = false, isSuccess = true) }
                    loadProjects()
                },
                onFailure = { err ->
                    _createState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    fun deleteProject(id: String) {
        viewModelScope.launch {
            _listState.update { it.copy(loadingProjectIds = it.loadingProjectIds + id) }
            repo.deleteProject(id)
            _listState.update { it.copy(loadingProjectIds = it.loadingProjectIds - id) }
        }
    }

    fun resetCreateState() { _createState.update { ProjectCreateUiState() } }
}