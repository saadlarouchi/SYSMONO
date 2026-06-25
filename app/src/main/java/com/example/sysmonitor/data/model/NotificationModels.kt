package com.example.sysmonitor.data.model

sealed class GlobalEvent {
    data class ServerCreated(val serverId: String, val serverName: String) : GlobalEvent()
    data class ServerStarted(val serverId: String, val serverName: String) : GlobalEvent()
    data class ServerRestarted(val serverId: String, val serverName: String) : GlobalEvent()
    data class ServerStopped(val serverId: String, val serverName: String) : GlobalEvent()
    data class ServerDeleted(val serverId: String, val serverName: String) : GlobalEvent()
    data class ServerError(val serverId: String, val serverName: String, val reason: String) : GlobalEvent()
    data class AlertCreated(val alertId: String, val title: String) : GlobalEvent()
    data class AlertUpdated(val alertId: String, val title: String, val status: String) : GlobalEvent()
    data class ProjectDeployed(val projectId: String, val projectName: String) : GlobalEvent()
    data class ProjectDeploymentFailed(val projectId: String, val projectName: String) : GlobalEvent()
    data class UserLoggedIn(val email: String) : GlobalEvent()
    data class UserRegistered(val email: String) : GlobalEvent()
    data class UserLoggedOut(val email: String) : GlobalEvent()
}

data class NotificationModel(
    val id: String,
    val title: String,
    val message: String,
    val severity: String, // "INFO", "SUCCESS", "WARNING", "CRITICAL"
    val timestamp: String,
    val source: String = "SYSTEM", // "SERVER", "PROJECT", "ALERT", "AUTH", "SYSTEM"
    val isRead: Boolean = false
)
