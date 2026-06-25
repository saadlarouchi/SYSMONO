package com.example.sysmonitor.data.repository

import com.example.sysmonitor.data.model.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

object MockDataStore {
    // ─────────────────────────────────────────
    // STATIC DATA
    // ─────────────────────────────────────────
    val users = mutableListOf<UserResponse>(
        UserResponse(id = "1", name = "Administrateur", email = "admin@sysmonitor.com", role = "admin"),
        UserResponse(id = "2", name = "Alice Dupont", email = "alice@sysmonitor.com", role = "user")
    )
    val passwords = mutableMapOf("admin@sysmonitor.com" to "admin123", "alice@sysmonitor.com" to "password")

    // ─────────────────────────────────────────
    // REACTIVE STATE FLOWS
    // ─────────────────────────────────────────
    private val _servers = MutableStateFlow<List<ServerModel>>(
        listOf(
            ServerModel(id = "srv-1", name = "Prod-Web-01", ipAddress = "192.168.1.10", statusRaw = "online", cpuUsage = 45f, ramUsage = 60f, os = "Ubuntu 22.04", location = "Paris", uptimeHours = 1240),
            ServerModel(id = "srv-2", name = "Prod-DB-01", ipAddress = "192.168.1.11", statusRaw = "online", cpuUsage = 75f, ramUsage = 85f, os = "Debian 11", location = "Paris", uptimeHours = 3450),
            ServerModel(id = "srv-3", name = "Test-Env-01", ipAddress = "192.168.1.20", statusRaw = "stopped", cpuUsage = 0f, ramUsage = 0f, os = "CentOS 8", location = "Lyon", uptimeHours = 0)
        )
    )
    val servers: StateFlow<List<ServerModel>> = _servers.asStateFlow()

    private val _projects = MutableStateFlow<List<ProjectModel>>(
        listOf(
            ProjectModel(id = "prj-1", name = "E-commerce Platform", description = "Main customer facing site", environment = "Production", status = "Running", health = "Healthy", version = "2.1.0", lastDeployment = "Hier", serverId = "srv-1", server = ServerInfo("srv-1", "Prod-Web-01")),
            ProjectModel(id = "prj-2", name = "Analytics Engine", description = "Internal data processing", environment = "Staging", status = "Running", health = "Healthy", version = "1.5.2", lastDeployment = "Il y a 3 jours", serverId = "srv-2", server = ServerInfo("srv-2", "Prod-DB-01"))
        )
    )
    val projects: StateFlow<List<ProjectModel>> = kotlinx.coroutines.flow.combine(_projects, _servers) { projs, srvs ->
        projs.map { p ->
            val srv = srvs.find { it.id == p.serverId }
            if (srv != null) {
                if (srv.statusRaw == "error") {
                    p.copy(health = "Degraded")
                } else if (srv.statusRaw == "stopped" || srv.statusRaw == "offline" || srv.statusRaw == "maintenance") {
                    p.copy(health = "Offline")
                } else {
                    p.copy(health = "Healthy")
                }
            } else {
                p.copy(health = p.health)
            }
        }
    }.stateIn(CoroutineScope(Dispatchers.Default), kotlinx.coroutines.flow.SharingStarted.Eagerly, emptyList())

    private val _alerts = MutableStateFlow<List<AlertModel>>(
        listOf(
            AlertModel(id = "alt-1", title = "High CPU Usage", description = "Prod-DB-01 CPU usage exceeds 90%", typeRaw = "critical", date = "A l'instant", status = "Active", server = "Prod-DB-01"),
            AlertModel(id = "alt-2", title = "Memory Warning", description = "Prod-Web-01 RAM usage is above 80%", typeRaw = "warning", date = "A l'instant", status = "Active", server = "Prod-Web-01")
        )
    )
    val alerts: StateFlow<List<AlertModel>> = _alerts.asStateFlow()

    private val _logs = MutableStateFlow<List<LogModel>>(
        listOf(
            LogModel(id = "log-1", timestamp = "A l'instant", levelRaw = "INFO", sourceRaw = "AUTH", message = "Administrateur s'est connecté"),
            LogModel(id = "log-2", timestamp = "Il y a 15 min", levelRaw = "SUCCESS", sourceRaw = "SERVER", message = "Redémarrage du serveur Prod-Web-01 terminé")
        )
    )
    val logs: StateFlow<List<LogModel>> = _logs.asStateFlow()

    // ─────────────────────────────────────────
    // GLOBAL EVENTS & NOTIFICATIONS
    // ─────────────────────────────────────────
    private val _globalEvents = MutableSharedFlow<GlobalEvent>(extraBufferCapacity = 64)
    val globalEvents: SharedFlow<GlobalEvent> = _globalEvents.asSharedFlow()

    private val _notifications = MutableStateFlow<List<NotificationModel>>(emptyList())
    val notifications: StateFlow<List<NotificationModel>> = _notifications.asStateFlow()

    fun pushEvent(event: GlobalEvent) {
        _globalEvents.tryEmit(event)
        
        val notification = when (event) {
            is GlobalEvent.ServerCreated -> NotificationModel(
                id = "notif-${System.currentTimeMillis()}",
                title = "Nouveau serveur",
                message = "Le serveur ${event.serverName} a été créé.",
                severity = "SUCCESS",
                timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()),
                source = "SERVER"
            )
            is GlobalEvent.ServerStarted -> NotificationModel(
                id = "notif-${System.currentTimeMillis()}",
                title = "Serveur démarré",
                message = "Le serveur ${event.serverName} est maintenant en ligne.",
                severity = "SUCCESS",
                timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()),
                source = "SERVER"
            )
            is GlobalEvent.ServerRestarted -> NotificationModel(
                id = "notif-${System.currentTimeMillis()}",
                title = "Redémarrage",
                message = "Le serveur ${event.serverName} a été redémarré.",
                severity = "INFO",
                timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()),
                source = "SERVER"
            )
            is GlobalEvent.ServerStopped -> NotificationModel(
                id = "notif-${System.currentTimeMillis()}",
                title = "Serveur arrêté",
                message = "Le serveur ${event.serverName} a été arrêté.",
                severity = "WARNING",
                timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()),
                source = "SERVER"
            )
            is GlobalEvent.ServerDeleted -> NotificationModel(
                id = "notif-${System.currentTimeMillis()}",
                title = "Serveur supprimé",
                message = "Le serveur ${event.serverName} a été supprimé.",
                severity = "WARNING",
                timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()),
                source = "SERVER"
            )
            is GlobalEvent.ServerError -> NotificationModel(
                id = "notif-${System.currentTimeMillis()}",
                title = "Erreur Serveur",
                message = "Le serveur ${event.serverName} a rencontré une erreur : ${event.reason}",
                severity = "CRITICAL",
                timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()),
                source = "SERVER"
            )
            is GlobalEvent.AlertCreated -> NotificationModel(
                id = "notif-${System.currentTimeMillis()}",
                title = "Nouvelle alerte",
                message = event.title,
                severity = "CRITICAL",
                timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()),
                source = "ALERT"
            )
            is GlobalEvent.AlertUpdated -> NotificationModel(
                id = "notif-${System.currentTimeMillis()}",
                title = "Alerte mise à jour",
                message = "${event.title} est maintenant ${event.status}.",
                severity = "INFO",
                timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()),
                source = "ALERT"
            )
            is GlobalEvent.ProjectDeployed -> NotificationModel(
                id = "notif-${System.currentTimeMillis()}",
                title = "Projet déployé",
                message = "Le projet ${event.projectName} a été déployé.",
                severity = "SUCCESS",
                timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()),
                source = "PROJECT"
            )
            is GlobalEvent.ProjectDeploymentFailed -> NotificationModel(
                id = "notif-${System.currentTimeMillis()}",
                title = "Échec du déploiement",
                message = "Le déploiement du projet ${event.projectName} a échoué.",
                severity = "CRITICAL",
                timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()),
                source = "PROJECT"
            )
            is GlobalEvent.UserLoggedIn -> NotificationModel(
                id = "notif-${System.currentTimeMillis()}",
                title = "Connexion",
                message = "L'utilisateur ${event.email} s'est connecté.",
                severity = "INFO",
                timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()),
                source = "AUTH"
            )
            is GlobalEvent.UserRegistered -> NotificationModel(
                id = "notif-${System.currentTimeMillis()}",
                title = "Nouvel Utilisateur",
                message = "L'utilisateur ${event.email} s'est inscrit.",
                severity = "SUCCESS",
                timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()),
                source = "AUTH"
            )
            is GlobalEvent.UserLoggedOut -> NotificationModel(
                id = "notif-${System.currentTimeMillis()}",
                title = "Déconnexion",
                message = "L'utilisateur ${event.email} s'est déconnecté.",
                severity = "INFO",
                timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()),
                source = "AUTH"
            )
        }

        _notifications.update { list ->
            (listOf(notification) + list).take(100)
        }
    }

    // ─────────────────────────────────────────
    // DASHBOARD METRICS STATE
    // ─────────────────────────────────────────
    private val _dashboardMetrics = MutableStateFlow(MetricsModel())
    val dashboardMetrics: StateFlow<MetricsModel> = _dashboardMetrics.asStateFlow()

    private val ramTotal = 128.0f
    private var currentDiskUsed = 1024.0f
    private val diskTotal = 2048.0f
    private var currentProcesses = 450

    private val coroutineScope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    init {
        // Start central simulation engine
        coroutineScope.launch {
            while (isActive) {
                evolveState()
                delay(3000)
            }
        }
    }

    private fun evolveState() {
        // Helper for realistic time
        val currentTime = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())

        // Evolve Servers based on profiles
        _servers.update { currentServers ->
            currentServers.map { server ->
                if (server.statusRaw == "online") {
                    if (Math.random() < 0.02) {
                        addLog("INFO", "SERVER", "Redémarrage spontané du serveur ${server.name}", server = server.name)
                        pushEvent(GlobalEvent.ServerRestarted(server.id, server.name))
                        server.copy(statusRaw = "restarting", cpuUsage = 0f, ramUsage = 0f)
                    } else if (Math.random() < 0.01) {
                        addLog("WARNING", "SERVER", "Arrêt spontané du serveur ${server.name}", server = server.name)
                        pushEvent(GlobalEvent.ServerStopped(server.id, server.name))
                        server.copy(statusRaw = "stopped", cpuUsage = 0f, ramUsage = 0f)
                    } else {
                        // Profiles based on name
                        val isDb = server.name.contains("db", ignoreCase = true)
                        val isWeb = server.name.contains("web", ignoreCase = true)
                        val isWorker = server.name.contains("worker", ignoreCase = true) || server.name.contains("job", ignoreCase = true)
                        val isCache = server.name.contains("cache", ignoreCase = true) || server.name.contains("redis", ignoreCase = true)

                        var cpuBase = server.cpuUsage
                        var ramBase = server.ramUsage

                        when {
                            isDb -> {
                                cpuBase = (cpuBase + Math.random().toFloat() * 6 - 3).coerceIn(10f, 100f)
                                ramBase = (ramBase + Math.random().toFloat() * 4 - 1).coerceIn(40f, 100f) // High RAM
                            }
                            isWeb -> {
                                cpuBase = (cpuBase + Math.random().toFloat() * 15 - 7.5f).coerceIn(5f, 100f) // Spiky CPU
                                ramBase = (ramBase + Math.random().toFloat() * 5 - 2.5f).coerceIn(20f, 100f)
                            }
                            isWorker -> {
                                cpuBase = (cpuBase + Math.random().toFloat() * 8 - 2).coerceIn(40f, 100f) // High CPU
                                ramBase = (ramBase + Math.random().toFloat() * 4 - 2).coerceIn(15f, 100f)
                            }
                            isCache -> {
                                cpuBase = (cpuBase + Math.random().toFloat() * 2 - 1).coerceIn(2f, 100f) // Low CPU
                                ramBase = (ramBase + Math.random().toFloat() * 2 - 0.5f).coerceIn(60f, 100f) // Very high RAM
                            }
                            else -> {
                                cpuBase = (cpuBase + Math.random().toFloat() * 10 - 5).coerceIn(5f, 100f)
                                ramBase = (ramBase + Math.random().toFloat() * 4 - 2).coerceIn(10f, 100f)
                            }
                        }
                        
                        val newCpu = cpuBase
                        val newRam = ramBase
                        
                        // Simulate random failure if CPU or RAM hits max
                        if ((newCpu > 96f || newRam > 96f) && Math.random() > 0.8) {
                            addLog("ERROR", "SERVER", "Surcharge critique, panne du serveur ${server.name}", server = server.name)
                            pushEvent(GlobalEvent.ServerError(server.id, server.name, "Surcharge critique (CPU: ${newCpu.toInt()}%, RAM: ${newRam.toInt()}%)"))
                            server.copy(statusRaw = "error", cpuUsage = newCpu, ramUsage = newRam)
                        } else {
                            server.copy(cpuUsage = newCpu, ramUsage = newRam)
                        }
                    }
                } else if (server.statusRaw == "error" || server.statusRaw == "stopped") {
                    if (Math.random() < 0.15) { // 15% chance to recover
                        addLog("SUCCESS", "SERVER", "Le serveur ${server.name} est à nouveau en ligne", server = server.name)
                        pushEvent(GlobalEvent.ServerStarted(server.id, server.name))
                        server.copy(statusRaw = "online", cpuUsage = 15f, ramUsage = 25f)
                    } else {
                        server
                    }
                } else if (server.statusRaw == "restarting") {
                    addLog("SUCCESS", "SERVER", "Le serveur ${server.name} a terminé de redémarrer", server = server.name)
                    pushEvent(GlobalEvent.ServerStarted(server.id, server.name))
                    server.copy(statusRaw = "online", cpuUsage = 15f, ramUsage = 25f)
                } else {
                    server
                }
            }
        }

        // Evolve Projects
        _projects.update { currentProjects ->
            currentProjects.map { project ->
                val server = _servers.value.find { it.id == project.serverId }
                if (server != null) {
                    when (server.statusRaw) {
                        "offline", "error", "stopped" -> project.copy(health = "Offline", status = "Stopped")
                        "restarting" -> project.copy(health = "Degraded", status = "Deploying")
                        else -> { // server online
                            if (project.status == "Deploying") {
                                if (Math.random() < 0.4) { // 40% chance to finish deploy
                                    if (Math.random() < 0.8) { // 80% success
                                        addLog("SUCCESS", "PROJECT", "Déploiement réussi pour ${project.name}", project = project.name)
                                        pushEvent(GlobalEvent.ProjectDeployed(project.id, project.name))
                                        project.copy(health = "Healthy", status = "Running")
                                    } else { // 20% fail
                                        addLog("ERROR", "PROJECT", "Échec du déploiement pour ${project.name}", project = project.name)
                                        pushEvent(GlobalEvent.ProjectDeploymentFailed(project.id, project.name))
                                        project.copy(health = "Degraded", status = "Failed")
                                    }
                                } else {
                                    project // Keep deploying
                                }
                            } else if (project.status == "Failed") {
                                if (Math.random() < 0.2) { // 20% chance to retry deployment
                                    addLog("INFO", "PROJECT", "Redéploiement automatique de ${project.name}", project = project.name)
                                    project.copy(status = "Deploying")
                                } else {
                                    project
                                }
                            } else {
                                // Running normally, maybe random deploy
                                if (Math.random() < 0.05) { // 5% chance to start deploy
                                    addLog("INFO", "PROJECT", "Déploiement automatique déclenché pour ${project.name}", project = project.name)
                                    project.copy(status = "Deploying")
                                } else {
                                    project.copy(health = "Healthy", status = "Running")
                                }
                            }
                        }
                    }
                } else {
                    project
                }
            }
        }

        // Calculate Dashboard Metrics based on new Servers state
        val onlineServers = _servers.value.filter { it.statusRaw == "online" }
        val avgCpu = if (onlineServers.isNotEmpty()) onlineServers.map { it.cpuUsage }.average().toFloat() else 0f
        val avgRamPercent = if (onlineServers.isNotEmpty()) onlineServers.map { it.ramUsage }.average().toFloat() else 0f
        val currentRamUsed = (avgRamPercent / 100f) * ramTotal

        currentDiskUsed = (currentDiskUsed + (Math.random() * 0.5f).toFloat()).coerceIn(500f, 1950f)
        val diskUsage = (currentDiskUsed / diskTotal) * 100f

        currentProcesses = (currentProcesses + (-10..10).random()).coerceIn(300, 800)

        _dashboardMetrics.value = MetricsModel(
            cpuUsage = avgCpu,
            ramUsage = avgRamPercent,
            diskUsage = diskUsage,
            runningProcesses = currentProcesses,
            ramUsedGb = currentRamUsed,
            ramTotalGb = ramTotal,
            diskUsedGb = currentDiskUsed,
            diskTotalGb = diskTotal
        )

        // ─────────────────────────────────────────
        // ALERT RECONCILIATION
        // ─────────────────────────────────────────
        _alerts.update { currentAlerts ->
            var newAlerts = currentAlerts
            
            _servers.value.forEach { server ->
                val cpuId = "auto-cpu-${server.id}"
                if (server.cpuUsage > 90f) {
                    if (newAlerts.none { it.id == cpuId }) {
                        newAlerts = listOf(AlertModel(cpuId, "Surcharge CPU", "Le CPU de ${server.name} est à ${server.cpuUsage.toInt()}%", "critical", currentTime, "Active", server.name)) + newAlerts
                        addLog("WARNING", "ALERT", "Surcharge CPU sur ${server.name}", server = server.name)
                        pushEvent(GlobalEvent.AlertCreated(cpuId, "Surcharge CPU sur ${server.name}"))
                    }
                } else {
                    val existing = newAlerts.find { it.id == cpuId }
                    if (existing != null) {
                        addLog("SUCCESS", "ALERT", "Problème CPU résolu sur ${server.name}", server = server.name)
                        pushEvent(GlobalEvent.AlertUpdated(cpuId, existing.title, "Resolved"))
                        newAlerts = newAlerts.filterNot { it.id == cpuId }
                    }
                }

                val ramId = "auto-ram-${server.id}"
                if (server.ramUsage > 90f) {
                    if (newAlerts.none { it.id == ramId }) {
                        newAlerts = listOf(AlertModel(ramId, "Surcharge Mémoire", "La RAM de ${server.name} est à ${server.ramUsage.toInt()}%", "warning", currentTime, "Active", server.name)) + newAlerts
                        addLog("WARNING", "ALERT", "Surcharge RAM sur ${server.name}", server = server.name)
                        pushEvent(GlobalEvent.AlertCreated(ramId, "Surcharge RAM sur ${server.name}"))
                    }
                } else {
                    val existing = newAlerts.find { it.id == ramId }
                    if (existing != null) {
                        addLog("SUCCESS", "ALERT", "Problème Mémoire résolu sur ${server.name}", server = server.name)
                        pushEvent(GlobalEvent.AlertUpdated(ramId, existing.title, "Resolved"))
                        newAlerts = newAlerts.filterNot { it.id == ramId }
                    }
                }

                val offlineId = "auto-off-${server.id}"
                if (server.statusRaw == "offline" || server.statusRaw == "error") {
                    if (newAlerts.none { it.id == offlineId }) {
                        newAlerts = listOf(AlertModel(offlineId, "Serveur Injoignable", "Le serveur ${server.name} est ${server.statusRaw}", "critical", currentTime, "Active", server.name)) + newAlerts
                        addLog("ERROR", "ALERT", "Serveur Injoignable: ${server.name}", server = server.name)
                        pushEvent(GlobalEvent.AlertCreated(offlineId, "Serveur ${server.name} Injoignable"))
                    }
                } else {
                    val existing = newAlerts.find { it.id == offlineId }
                    if (existing != null) {
                        addLog("SUCCESS", "ALERT", "Serveur ${server.name} à nouveau joignable", server = server.name)
                        pushEvent(GlobalEvent.AlertUpdated(offlineId, existing.title, "Resolved"))
                        newAlerts = newAlerts.filterNot { it.id == offlineId }
                    }
                }
            }

            projects.value.forEach { project ->
                val projOfflineId = "auto-proj-${project.id}"
                if (project.health == "Offline" || project.health == "Degraded") {
                    if (newAlerts.none { it.id == projOfflineId }) {
                        newAlerts = listOf(AlertModel(projOfflineId, "Projet ${project.health}", "Le projet ${project.name} est ${project.health}", "warning", currentTime, "Active", project.server?.name, project.name)) + newAlerts
                        addLog("WARNING", "ALERT", "Projet ${project.name} est ${project.health}", project = project.name)
                        pushEvent(GlobalEvent.AlertCreated(projOfflineId, "Projet ${project.name} ${project.health}"))
                    }
                } else {
                    val existing = newAlerts.find { it.id == projOfflineId }
                    if (existing != null) {
                        addLog("SUCCESS", "ALERT", "Projet ${project.name} est à nouveau Healthy", project = project.name)
                        pushEvent(GlobalEvent.AlertUpdated(projOfflineId, existing.title, "Resolved"))
                        newAlerts = newAlerts.filterNot { it.id == projOfflineId }
                    }
                }
            }
            newAlerts
        }
    }

    // ─────────────────────────────────────────
    // INTERNAL HELPERS
    // ─────────────────────────────────────────
    fun addLog(level: String, source: String, message: String, server: String? = null, project: String? = null) {
        val currentTime = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        val newLog = LogModel(
            id = "log-${System.currentTimeMillis()}",
            timestamp = currentTime,
            levelRaw = level,
            sourceRaw = source,
            message = message,
            relatedServer = server,
            relatedProject = project
        )
        // Keep only 500 logs max
        _logs.update { (listOf(newLog) + it).take(500) }
    }
    
    fun clearLogs() {
        _logs.update { emptyList() }
    }

    private fun addAlert(title: String, description: String, type: String, server: String? = null, project: String? = null) {
        val currentTime = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        val newAlert = AlertModel(
            id = "alt-${System.currentTimeMillis()}",
            title = title,
            description = description,
            typeRaw = type,
            date = currentTime,
            status = "Active",
            server = server,
            project = project
        )
        _alerts.update { listOf(newAlert) + it }
        pushEvent(GlobalEvent.AlertCreated(newAlert.id, title))
    }

    suspend fun acknowledgeAlert(id: String) {
        delay(1200)
        _alerts.update { list -> list.map { if (it.id == id) it.copy(status = "Acknowledged") else it } }
        val title = _alerts.value.find { it.id == id }?.title ?: id
        addLog("INFO", "ALERT", "Alerte acquittée: $title")
        pushEvent(GlobalEvent.AlertUpdated(id, title, "Acknowledged"))
    }

    suspend fun resolveAlert(id: String) {
        delay(1500)
        _alerts.update { list -> list.map { if (it.id == id) it.copy(status = "Resolved") else it } }
        val title = _alerts.value.find { it.id == id }?.title ?: id
        addLog("SUCCESS", "ALERT", "Alerte résolue: $title")
        pushEvent(GlobalEvent.AlertUpdated(id, title, "Resolved"))
    }
    
    fun deleteAlert(id: String) {
        val title = _alerts.value.find { it.id == id }?.title ?: id
        _alerts.update { list -> list.filterNot { it.id == id } }
        addLog("WARNING", "ALERT", "Alerte supprimée: $title")
    }

    // ─────────────────────────────────────────
    // SERVER MUTATIONS
    // ─────────────────────────────────────────
    fun addServer(request: CreateServerRequest): ServerModel {
        val newServer = ServerModel(
            id = "srv-${System.currentTimeMillis()}",
            name = request.name,
            ipAddress = request.ipAddress,
            statusRaw = "online",
            cpuUsage = 10f,
            ramUsage = 20f,
            os = request.os.ifBlank { "Linux" },
            location = request.location.ifBlank { "Unknown" },
            uptimeHours = 0
        )
        _servers.update { it + newServer }
        addLog("SUCCESS", "SERVER", "Nouveau serveur créé: ${request.name}", server = request.name)
        pushEvent(GlobalEvent.ServerCreated(newServer.id, newServer.name))
        return newServer
    }

    fun deleteServer(id: String) {
        val serverName = _servers.value.find { it.id == id }?.name ?: id
        _servers.update { list -> list.filterNot { it.id == id } }
        _projects.update { list -> list.filterNot { it.serverId == id } }
        addLog("WARNING", "SERVER", "Serveur supprimé: $serverName", server = serverName)
        pushEvent(GlobalEvent.ServerDeleted(id, serverName))
    }

    fun updateServerStatus(id: String, newStatus: String) {
        var serverName = id
        _servers.update { list ->
            list.map { server ->
                if (server.id == id) {
                    serverName = server.name
                    server.copy(
                        statusRaw = newStatus,
                        cpuUsage = if (newStatus in listOf("stopped", "error", "maintenance")) 0f else server.cpuUsage,
                        ramUsage = if (newStatus in listOf("stopped", "error", "maintenance")) 0f else server.ramUsage
                    )
                } else {
                    server
                }
            }
        }

        val logLevel = if (newStatus == "error") "ERROR" else if (newStatus == "maintenance") "WARNING" else "INFO"
        addLog(logLevel, "SERVER", "Le serveur $serverName est passé en '$newStatus'", server = serverName)

        if (newStatus == "error" || newStatus == "offline") {
            addAlert("Serveur Injoignable", "Le serveur $serverName a signalé une erreur: $newStatus", "critical")
            pushEvent(GlobalEvent.ServerError(id, serverName, "État: $newStatus"))
        } else if (newStatus == "online") {
            pushEvent(GlobalEvent.ServerStarted(id, serverName))
        } else if (newStatus == "restarting") {
            pushEvent(GlobalEvent.ServerRestarted(id, serverName))
        } else if (newStatus == "stopped") {
            pushEvent(GlobalEvent.ServerStopped(id, serverName))
        }
    }

    // ─────────────────────────────────────────
    // PROJECT MUTATIONS
    // ─────────────────────────────────────────
    fun addProject(request: CreateProjectRequest): ProjectModel {
        val newProject = ProjectModel(
            id = "prj-${System.currentTimeMillis()}",
            name = request.name,
            description = request.description,
            environment = "Production",
            status = "Deploying",
            health = "Healthy",
            version = "1.0.0",
            lastDeployment = "A l'instant",
            serverId = request.serverId,
            server = request.serverId?.let { sid -> _servers.value.find { it.id == sid }?.let { ServerInfo(it.id, it.name) } }
        )
        _projects.update { it + newProject }
        addLog("SUCCESS", "PROJECT", "Nouveau projet créé: ${request.name}", project = request.name)
        return newProject
    }

    fun deleteProject(id: String) {
        val projectName = _projects.value.find { it.id == id }?.name ?: id
        _projects.update { list -> list.filterNot { it.id == id } }
        addLog("WARNING", "PROJECT", "Projet supprimé: $projectName", project = projectName)
    }

    fun setProjectStatus(id: String, newStatus: String) {
        _projects.update { list ->
            list.map { if (it.id == id) it.copy(status = newStatus) else it }
        }
    }

    suspend fun deployProject(id: String) {
        val projectName = _projects.value.find { it.id == id }?.name ?: id
        addLog("INFO", "PROJECT", "Déploiement initié pour le projet $projectName", project = projectName)
        
        setProjectStatus(id, "Deploying")
        delay((2000..5000).random().toLong())
        
        if (Random.nextFloat() > 0.2f) {
            setProjectStatus(id, "Running")
            pushEvent(GlobalEvent.ProjectDeployed(id, projectName))
            addLog("SUCCESS", "PROJECT", "Projet $projectName déployé avec succès", project = projectName)
        } else {
            setProjectStatus(id, "Failed")
            pushEvent(GlobalEvent.ProjectDeploymentFailed(id, projectName))
            addLog("ERROR", "PROJECT", "Échec du déploiement du projet $projectName", project = projectName)
            addAlert("Déploiement Échoué", "Le projet $projectName n'a pas pu être déployé.", "warning")
        }
    }

    suspend fun restartProject(id: String) {
        val projectName = _projects.value.find { it.id == id }?.name ?: id
        setProjectStatus(id, "Restarting")
        delay(2000)
        setProjectStatus(id, "Running")
        addLog("INFO", "PROJECT", "Projet $projectName redémarré", project = projectName)
    }

    suspend fun stopProject(id: String) {
        val projectName = _projects.value.find { it.id == id }?.name ?: id
        setProjectStatus(id, "Stopping")
        delay(1500)
        setProjectStatus(id, "Stopped")
        addLog("WARNING", "PROJECT", "Projet $projectName arrêté", project = projectName)
    }

    // ─────────────────────────────────────────
    // SIMULATION HELPERS FOR ADMIN DASHBOARD
    // ─────────────────────────────────────────
    fun simulateCpuSpike() {
        val onlineServers = _servers.value.filter { it.statusRaw == "online" }
        if (onlineServers.isNotEmpty()) {
            val target = onlineServers.random()
            _servers.update { list ->
                list.map { if (it.id == target.id) it.copy(cpuUsage = 99f) else it }
            }
            addLog("WARNING", "SYSTEM", "Simulation de pic CPU déclenchée sur ${target.name}")
        }
    }

    fun simulateServerFailure() {
        val onlineServers = _servers.value.filter { it.statusRaw == "online" }
        if (onlineServers.isNotEmpty()) {
            val target = onlineServers.random()
            updateServerStatus(target.id, "error")
            addLog("ERROR", "SYSTEM", "Simulation de panne serveur déclenchée sur ${target.name}")
        }
    }

    suspend fun simulateDeploymentFailure() {
        val runningProjects = _projects.value.filter { it.status == "Running" }
        if (runningProjects.isNotEmpty()) {
            val target = runningProjects.random()
            addLog("WARNING", "SYSTEM", "Simulation d'échec de déploiement déclenchée sur ${target.name}")
            // Force deployment and make it fail
            setProjectStatus(target.id, "Deploying")
            delay((2000..5000).random().toLong())
            setProjectStatus(target.id, "Failed")
            pushEvent(GlobalEvent.ProjectDeploymentFailed(target.id, target.name))
            addLog("ERROR", "PROJECT", "Échec du déploiement du projet ${target.name}", project = target.name)
            addAlert("Déploiement Échoué", "Le projet ${target.name} n'a pas pu être déployé.", "warning")
        }
    }

    fun markNotificationAsRead(id: String) {
        _notifications.update { list ->
            list.map { if (it.id == id) it.copy(isRead = true) else it }
        }
    }

    fun markAllNotificationsAsRead() {
        _notifications.update { list ->
            list.map { it.copy(isRead = true) }
        }
    }

    fun deleteNotification(id: String) {
        _notifications.update { list ->
            list.filterNot { it.id == id }
        }
    }

    fun clearNotifications() {
        _notifications.update { emptyList() }
        addLog("INFO", "SYSTEM", "Toutes les notifications ont été effacées")
    }
}
