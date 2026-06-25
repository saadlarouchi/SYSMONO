package com.example.sysmonitor.ui.screens

import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.automirrored.outlined.Message
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sysmonitor.data.model.GlobalEvent
import com.example.sysmonitor.ui.viewmodel.AdminDashboardViewModel

private data class AdminStat(
    val label: String,
    val value: String,
    val icon: ImageVector,
    val color: Color,
    val subtitle: String = ""
)

@Composable
fun AdminDashboardScreen(
    viewModel: AdminDashboardViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val adminStats = listOf(
        AdminStat("Utilisateurs",      "${uiState.totalUsers}",  Icons.Outlined.People,      Color(0xFF00C2FF), "Total inscrits"),
        AdminStat("Serveurs actifs",   "${uiState.onlineServers}/${uiState.totalServers}",   Icons.Outlined.Dns,         Color(0xFF4D9FFF), "En ligne"),
        AdminStat("Projets sains",     "${uiState.healthyProjects}/${uiState.totalProjects}",  Icons.Outlined.FolderOpen,  Color(0xFFAB7EFF), "En cours"),
        AdminStat("Alertes critiques", "${uiState.criticalAlerts}/${uiState.totalAlerts}",   Icons.Outlined.Notifications,Color(0xFFFF7A93), "Actives"),
        AdminStat("Notifications",     "${uiState.activeNotifications}", Icons.AutoMirrored.Outlined.Message,        Color(0xFF00D4AA), "Non lues"),
        AdminStat("Logs auj.",         "${uiState.totalLogsToday}", Icons.AutoMirrored.Outlined.List,        Color(0xFFFFA500), "Entrées"),
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A0E1A), Color(0xFF0D1B2A), Color(0xFF0A1628))
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush  = Brush.radialGradient(
                    listOf(Color(0x1AFFA500), Color.Transparent),
                    Offset(size.width * 0.85f, size.height * 0.1f), size.width * 0.5f
                ),
                center = Offset(size.width * 0.85f, size.height * 0.1f),
                radius = size.width * 0.5f
            )
            drawCircle(
                brush  = Brush.radialGradient(
                    listOf(Color(0x0D00C2FF), Color.Transparent),
                    Offset(size.width * 0.1f, size.height * 0.7f), size.width * 0.4f
                ),
                center = Offset(size.width * 0.1f, size.height * 0.7f),
                radius = size.width * 0.4f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Header
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text  = "Administration",
                        style = TextStyle(
                            fontSize   = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color      = Color.White
                        )
                    )
                    Text(
                        text  = "Vue globale du système",
                        style = TextStyle(fontSize = 13.sp, color = Color(0xFF7A8BA0))
                    )
                }
                HealthScoreBadge(uiState.healthScore)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Stats grid 2 columns
            Text(
                text  = "Statistiques globales",
                style = TextStyle(
                    fontSize   = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color      = Color(0xFF9AAFC2)
                )
            )
            Spacer(modifier = Modifier.height(12.dp))

            adminStats.chunked(2).forEach { row ->
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    row.forEach { stat ->
                        AdminStatCard(
                            stat    = stat,
                            visible = visible,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))
            
            // Quick Actions
            Text(
                text  = "Actions Rapides",
                style = TextStyle(
                    fontSize   = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color      = Color(0xFF9AAFC2)
                )
            )
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickActionCard("Pic CPU", Icons.Outlined.Speed, Color(0xFFFFA500), uiState.isSimulating, Modifier.weight(1f)) {
                    viewModel.simulateCpuSpike()
                }
                QuickActionCard("Panne Srv", Icons.Outlined.CloudOff, Color(0xFFFF4D6D), uiState.isSimulating, Modifier.weight(1f)) {
                    viewModel.simulateServerFailure()
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickActionCard("Échec Dépl", Icons.Outlined.ErrorOutline, Color(0xFFFF7A93), uiState.isSimulating, Modifier.weight(1f)) {
                    viewModel.simulateDeploymentFailure()
                }
                QuickActionCard("Vider Notifs", Icons.Outlined.DeleteOutline, Color(0xFF4D9FFF), uiState.isSimulating, Modifier.weight(1f)) {
                    viewModel.clearNotifications()
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Recent Logs -> Global Events
            Text(
                text  = "Événements globaux",
                style = TextStyle(
                    fontSize   = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color      = Color(0xFF9AAFC2)
                )
            )
            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        brush = Brush.linearGradient(
                            listOf(Color(0x1AFFFFFF), Color(0x0AFFFFFF))
                        )
                    )
                    .border(1.dp, Color(0x1AFFFFFF), RoundedCornerShape(18.dp))
                    .padding(20.dp)
            ) {
                if (uiState.recentGlobalEvents.isEmpty()) {
                    Text("Aucun événement récent", color = Color(0xFF7A8BA0), fontSize = 13.sp)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        uiState.recentGlobalEvents.forEachIndexed { index, event ->
                            GlobalEventRow(event = event)
                            if (index < uiState.recentGlobalEvents.lastIndex) {
                                HorizontalDivider(color = Color(0x0FFFFFFF))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

// ─────────────────────────────────────────
// COMPONENTS
// ─────────────────────────────────────────

@Composable
private fun HealthScoreBadge(score: String) {
    val (color, icon) = when (score) {
        "Excellent" -> Color(0xFF00D4AA) to Icons.Outlined.CheckCircle
        "Good" -> Color(0xFF00C2FF) to Icons.Outlined.Info
        "Warning" -> Color(0xFFFFA500) to Icons.Outlined.Warning
        else -> Color(0xFFFF4D6D) to Icons.Outlined.ErrorOutline
    }
    
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(0.15f))
            .border(1.dp, color.copy(0.3f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(icon, null, tint = color, modifier = Modifier.size(16.dp))
            Text(score, style = TextStyle(color = color, fontWeight = FontWeight.Bold, fontSize = 13.sp))
        }
    }
}

@Composable
private fun QuickActionCard(
    label: String,
    icon: ImageVector,
    color: Color,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(listOf(Color(0x1AFFFFFF), Color(0x0AFFFFFF))))
            .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(14.dp))
            .clickable(enabled = !isLoading, onClick = onClick)
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(color = color, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
                Text(label, style = TextStyle(color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium))
            }
        }
    }
}

@Composable
private fun AdminStatCard(
    stat: AdminStat,
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    val alpha by animateFloatAsState(
        targetValue   = if (visible) 1f else 0f,
        animationSpec = tween(600, easing = EaseOutCubic),
        label         = "alpha"
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                brush = Brush.linearGradient(listOf(Color(0x1AFFFFFF), Color(0x0AFFFFFF)))
            )
            .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(16.dp))
            .graphicsLayer { this.alpha = alpha }
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(stat.color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector        = stat.icon,
                    contentDescription = null,
                    tint               = stat.color,
                    modifier           = Modifier.size(18.dp)
                )
            }
            Text(
                text  = stat.value,
                style = TextStyle(
                    fontSize   = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color      = Color.White
                )
            )
            Text(
                text  = stat.label,
                style = TextStyle(
                    fontSize   = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color      = Color(0xFFCDD9E5)
                )
            )
            Text(
                text  = stat.subtitle,
                style = TextStyle(fontSize = 10.sp, color = Color(0xFF7A8BA0))
            )
        }
    }
}

@Composable
private fun GlobalEventRow(event: GlobalEvent) {
    val (title, icon, color) = when (event) {
        is GlobalEvent.ServerCreated -> Triple("Serveur Créé: ${event.serverName}", Icons.Outlined.AddCircleOutline, Color(0xFF00C2FF))
        is GlobalEvent.ServerStarted -> Triple("Serveur Démarré: ${event.serverName}", Icons.Outlined.PlayCircleOutline, Color(0xFF00D4AA))
        is GlobalEvent.ServerRestarted -> Triple("Redémarrage: ${event.serverName}", Icons.Outlined.Refresh, Color(0xFFFFA500))
        is GlobalEvent.ServerStopped -> Triple("Serveur Arrêté: ${event.serverName}", Icons.Outlined.StopCircle, Color(0xFFFF4D6D))
        is GlobalEvent.ServerDeleted -> Triple("Serveur Supprimé: ${event.serverName}", Icons.Outlined.DeleteOutline, Color(0xFFFF4D6D))
        is GlobalEvent.ServerError -> Triple("Erreur Serveur: ${event.serverName}", Icons.Outlined.ErrorOutline, Color(0xFFFF4D6D))
        is GlobalEvent.AlertCreated -> Triple("Alerte: ${event.title}", Icons.Outlined.Warning, Color(0xFFFF7A93))
        is GlobalEvent.AlertUpdated -> Triple("Alerte MAJ: ${event.title}", Icons.Outlined.Info, Color(0xFF00C2FF))
        is GlobalEvent.ProjectDeployed -> Triple("Projet Déployé: ${event.projectName}", Icons.Outlined.CloudDone, Color(0xFF00D4AA))
        is GlobalEvent.ProjectDeploymentFailed -> Triple("Échec Déploiement: ${event.projectName}", Icons.Outlined.CloudOff, Color(0xFFFF4D6D))
        is GlobalEvent.UserLoggedIn -> Triple("Connexion: ${event.email}", Icons.AutoMirrored.Outlined.Login, Color(0xFF00C2FF))
        is GlobalEvent.UserRegistered -> Triple("Nouvel Utilisateur: ${event.email}", Icons.Outlined.PersonAdd, Color(0xFF00D4AA))
        is GlobalEvent.UserLoggedOut -> Triple("Déconnexion: ${event.email}", Icons.AutoMirrored.Outlined.Logout, Color(0xFFFFA500))
    }
    
    Row(
        modifier              = Modifier.fillMaxWidth(),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text  = title,
                style = TextStyle(
                    fontSize   = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color      = Color(0xFFCDD9E5)
                )
            )
            Text(
                text  = "A l'instant",
                style = TextStyle(fontSize = 11.sp, color = Color(0xFF4A5C6A))
            )
        }
    }
}