package com.example.sysmonitor.data.model

import com.google.gson.annotations.SerializedName

// ═══════════════════════════════════════════
// AUTH
// ═══════════════════════════════════════════

data class LoginRequest(
    @SerializedName("email")    val email: String,
    @SerializedName("password") val password: String
)

data class LoginResponse(
    @SerializedName("access_token") val accessToken: String?,
    @SerializedName("token")        val token: String?,
    @SerializedName("user")         val user: UserResponse?
) {
    val resolvedToken: String? get() = accessToken ?: token
}

data class UserResponse(
    @SerializedName("id")    val id: String?,
    @SerializedName("name")  val name: String?,
    @SerializedName("email") val email: String?,
    @SerializedName("role")  val role: String?
)

data class ApiErrorResponse(
    @SerializedName("message") val message: String?,
    @SerializedName("detail")  val detail: String?
) {
    val resolved: String get() = message ?: detail ?: "Erreur inconnue"
}

// ═══════════════════════════════════════════
// DASHBOARD
// ═══════════════════════════════════════════

data class DashboardResponse(
    @SerializedName("total_servers")     val totalServers: Int = 0,
    @SerializedName("active_servers")    val activeServers: Int = 0,
    @SerializedName("total_projects")    val totalProjects: Int = 0,
    @SerializedName("total_alerts")      val totalAlerts: Int = 0,
    @SerializedName("total_users")       val totalUsers: Int = 0,
    @SerializedName("cpu_usage")         val cpuUsage: Float = 0f,
    @SerializedName("ram_usage")         val ramUsage: Float = 0f,
    @SerializedName("disk_usage")        val diskUsage: Float = 0f,
    @SerializedName("running_processes") val runningProcesses: Int = 0
)

// ═══════════════════════════════════════════
// METRICS
// ═══════════════════════════════════════════

data class MetricsModel(
    @SerializedName("cpu_usage")          val cpuUsage: Float = 0f,
    @SerializedName("ram_usage")          val ramUsage: Float = 0f,
    @SerializedName("disk_usage")         val diskUsage: Float = 0f,
    @SerializedName("running_processes")  val runningProcesses: Int = 0,
    @SerializedName("ram_used_gb")        val ramUsedGb: Float = 0f,
    @SerializedName("ram_total_gb")       val ramTotalGb: Float = 0f,
    @SerializedName("disk_used_gb")       val diskUsedGb: Float = 0f,
    @SerializedName("disk_total_gb")      val diskTotalGb: Float = 0f
)

// ═══════════════════════════════════════════
// SERVERS
// ═══════════════════════════════════════════

// ✅ Single enum — no duplicate in ServerModel.kt
enum class ServerStatus { ONLINE, STOPPED, RESTARTING, UNKNOWN }

data class ServerModel(
    @SerializedName("id")           val id: String,
    @SerializedName("name")         val name: String,
    @SerializedName("ip_address")   val ipAddress: String,
    @SerializedName("status")       val statusRaw: String = "unknown",
    @SerializedName("cpu_usage")    val cpuUsage: Float = 0f,
    @SerializedName("ram_usage")    val ramUsage: Float = 0f,
    @SerializedName("os")           val os: String = "",
    @SerializedName("location")     val location: String = "",
    @SerializedName("uptime_hours") val uptimeHours: Int = 0
) {
    val status: ServerStatus
        get() = when (statusRaw.lowercase()) {
            "online", "active", "running" -> ServerStatus.ONLINE
            "stopped", "offline"          -> ServerStatus.STOPPED
            "restarting"                  -> ServerStatus.RESTARTING
            else                          -> ServerStatus.UNKNOWN
        }
}

data class CreateServerRequest(
    @SerializedName("name")       val name: String,
    @SerializedName("ip_address") val ipAddress: String,
    @SerializedName("os")         val os: String = "",
    @SerializedName("location")   val location: String = ""
)

// ═══════════════════════════════════════════
// PROJECTS
// ═══════════════════════════════════════════

data class ProjectModel(
    @SerializedName("id")          val id: String,
    @SerializedName("name")        val name: String,
    @SerializedName("description") val description: String? = null,
    @SerializedName("environment") val environment: String = "Production",
    @SerializedName("status")      val status: String = "Running",
    @SerializedName("health")      val health: String = "Healthy",
    @SerializedName("version")     val version: String = "1.0.0",
    @SerializedName("last_deployment") val lastDeployment: String = "Il y a 2 jours",
    @SerializedName("server_id")   val serverId: String? = null,
    @SerializedName("server")      val server: ServerInfo? = null
)

data class ServerInfo(
    @SerializedName("id")   val id: String,
    @SerializedName("name") val name: String
)

data class ServerDropdownItem(
    val id: String,
    val name: String
)

data class CreateProjectRequest(
    @SerializedName("name")        val name: String,
    @SerializedName("description") val description: String? = null,
    @SerializedName("server_id")   val serverId: String? = null
)

// ═══════════════════════════════════════════
// ALERTS
// ═══════════════════════════════════════════

enum class AlertType { CRITICAL, WARNING, INFO }

data class AlertModel(
    @SerializedName("id")          val id: String,
    @SerializedName("title")       val title: String,
    @SerializedName("description") val description: String,
    @SerializedName("type")        val typeRaw: String = "info",
    @SerializedName("date")        val date: String = "",
    @SerializedName("status")      val status: String = "Active",
    @SerializedName("server")      val server: String? = null,
    @SerializedName("project")     val project: String? = null
) {
    val isResolved: Boolean get() = status.lowercase() == "resolved"
    val isAcknowledged: Boolean get() = status.lowercase() == "acknowledged"
    val type: AlertType
        get() = when (typeRaw.lowercase()) {
            "critical" -> AlertType.CRITICAL
            "warning"  -> AlertType.WARNING
            else       -> AlertType.INFO
        }
}

// ═══════════════════════════════════════════
// LOGS
// ═══════════════════════════════════════════

enum class LogLevel(val label: String) {
    INFO("Info"), WARNING("Warning"), ERROR("Erreur"), SUCCESS("Success")
}

enum class LogSource(val label: String) {
    SERVER("Server"), PROJECT("Project"), AUTH("Auth"), ALERT("Alert"), SYSTEM("System")
}

data class LogModel(
    @SerializedName("id")             val id: String,
    @SerializedName("timestamp")      val timestamp: String,
    @SerializedName("levelRaw")       val levelRaw: String,
    @SerializedName("sourceRaw")      val sourceRaw: String,
    @SerializedName("message")        val message: String,
    @SerializedName("relatedServer")  val relatedServer: String? = null,
    @SerializedName("relatedProject") val relatedProject: String? = null
) {
    val level: LogLevel
        get() = when (levelRaw.uppercase()) {
            "WARNING" -> LogLevel.WARNING
            "ERROR"   -> LogLevel.ERROR
            "SUCCESS" -> LogLevel.SUCCESS
            else      -> LogLevel.INFO
        }
        
    val source: LogSource
        get() = when (sourceRaw.uppercase()) {
            "SERVER"  -> LogSource.SERVER
            "PROJECT" -> LogSource.PROJECT
            "AUTH"    -> LogSource.AUTH
            "ALERT"   -> LogSource.ALERT
            else      -> LogSource.SYSTEM
        }
}