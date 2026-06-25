package com.example.sysmonitor.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sysmonitor.data.model.GlobalEvent
import com.example.sysmonitor.data.repository.AuthRepositoryImpl
import com.example.sysmonitor.data.repository.TokenManager
import com.example.sysmonitor.data.repository.MockDataStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean    = false,
    val isSuccess: Boolean    = false,
    val errorMessage: String? = null,
    val token: String?        = null
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val authRepository = AuthRepositoryImpl()
    val tokenManager = TokenManager(application)

    // ── LOGIN — REAL API
    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            authRepository.login(email, password).fold(
                onSuccess = { response ->
                    tokenManager.saveToken(response.resolvedToken!!)
                    MockDataStore.addLog("SUCCESS", "AUTH", "Connexion réussie: $email")
                    MockDataStore.pushEvent(GlobalEvent.UserLoggedIn(email))
                    _uiState.update { it.copy(isLoading = false, isSuccess = true, token = response.resolvedToken) }
                },
                onFailure = { error ->
                    MockDataStore.addLog("ERROR", "AUTH", "Échec de connexion: $email")
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
                }
            )
        }
    }

    // ── REGISTER — MOCK
    fun register(email: String, password: String, name: String = "") {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            authRepository.register(email, password, name).fold(
                onSuccess = { response ->
                    tokenManager.saveToken(response.resolvedToken!!)
                    MockDataStore.addLog("SUCCESS", "AUTH", "Nouveau compte créé: $email")
                    MockDataStore.pushEvent(GlobalEvent.UserRegistered(email))
                    _uiState.update { it.copy(isLoading = false, isSuccess = true, token = response.resolvedToken) }
                },
                onFailure = { error ->
                    MockDataStore.addLog("ERROR", "AUTH", "Échec de création de compte: $email")
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
                }
            )
        }
    }

    fun logout() { 
        tokenManager.clearToken()
        MockDataStore.addLog("INFO", "AUTH", "Utilisateur déconnecté")
        MockDataStore.pushEvent(GlobalEvent.UserLoggedOut("Utilisateur"))
        _uiState.update { AuthUiState() } 
    }
    fun resetState() { _uiState.update { AuthUiState() } }
}