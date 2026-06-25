package com.example.sysmonitor.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sysmonitor.data.model.NotificationModel
import com.example.sysmonitor.data.repository.MockDataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class NotificationsUiState(
    val notifications: List<NotificationModel> = emptyList(),
    val unreadCount: Int = 0,
    val searchQuery: String = "",
    val severityFilter: String = "ALL" // "ALL", "INFO", "SUCCESS", "WARNING", "CRITICAL"
)

class NotificationsViewModel : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _severityFilter = MutableStateFlow("ALL")

    val uiState: StateFlow<NotificationsUiState> = combine(
        MockDataStore.notifications,
        _searchQuery,
        _severityFilter
    ) { notifications, query, severity ->
        val unread = notifications.count { !it.isRead }
        
        val filtered = notifications
            .filter { if (severity == "ALL") true else it.severity.uppercase() == severity }
            .filter {
                if (query.isBlank()) true
                else it.title.contains(query, ignoreCase = true) || it.message.contains(query, ignoreCase = true)
            }
            .sortedByDescending { it.id } // simple newest first based on id timestamps
            
        NotificationsUiState(
            notifications = filtered,
            unreadCount = unread,
            searchQuery = query,
            severityFilter = severity
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NotificationsUiState()
    )

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSeverityFilter(severity: String) {
        _severityFilter.value = severity
    }

    fun markAsRead(id: String) {
        MockDataStore.markNotificationAsRead(id)
    }

    fun markAllAsRead() {
        MockDataStore.markAllNotificationsAsRead()
    }

    fun deleteNotification(id: String) {
        MockDataStore.deleteNotification(id)
    }

    fun clearAll() {
        MockDataStore.clearNotifications()
    }
}
