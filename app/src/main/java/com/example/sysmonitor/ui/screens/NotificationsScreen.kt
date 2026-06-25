package com.example.sysmonitor.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sysmonitor.data.model.NotificationModel
import com.example.sysmonitor.ui.viewmodel.NotificationsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    viewModel: NotificationsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showClearDialog by remember { mutableStateOf(false) }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = Color(0xFF0D1B2A),
            title = { Text("Vider les notifications", color = Color.White) },
            text = { Text("Êtes-vous sûr de vouloir supprimer toutes les notifications ?", color = Color(0xFF9AAFC2)) },
            confirmButton = {
                TextButton(onClick = { viewModel.clearAll(); showClearDialog = false }) {
                    Text("Confirmer", color = Color(0xFFFF4D6D))
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Annuler", color = Color(0xFF7A8BA0))
                }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0A0E1A), Color(0xFF0D1B2A), Color(0xFF0A1628))))
            .padding(horizontal = 20.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Spacer(modifier = Modifier.height(16.dp))
            
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Centre de Notifications",
                            style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        )
                        if (uiState.unreadCount > 0) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color(0xFFFF4D6D))
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${uiState.unreadCount}",
                                    style = TextStyle(color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                    Text(
                        text = "Suivez les événements en temps réel",
                        style = TextStyle(fontSize = 13.sp, color = Color(0xFF7A8BA0))
                    )
                }

                IconButton(
                    onClick = { viewModel.markAllAsRead() },
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0x1A00C2FF))
                        .size(40.dp)
                ) {
                    Icon(Icons.Outlined.DoneAll, "Tout marquer comme lu", tint = Color(0xFF00C2FF))
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Search
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                placeholder = { Text("Rechercher une notification...", color = Color(0xFF4A6580)) },
                leadingIcon = { Icon(Icons.Outlined.Search, null, tint = Color(0xFF4A6580)) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF00C2FF),
                    unfocusedBorderColor = Color(0x331E3A5F),
                    focusedContainerColor = Color(0x1A1E3A5F),
                    unfocusedContainerColor = Color(0x0D1E3A5F),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Filters & Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val severities = listOf("ALL" to "Tous", "INFO" to "Info", "SUCCESS" to "Succès", "WARNING" to "Avertissement", "CRITICAL" to "Critique")
                    severities.forEach { (key, label) ->
                        val isSelected = uiState.severityFilter == key
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) Color(0xFF00C2FF).copy(0.2f) else Color(0x0DFFFFFF))
                                .border(1.dp, if (isSelected) Color(0xFF00C2FF) else Color(0x1AFFFFFF), RoundedCornerShape(12.dp))
                                .clickable { viewModel.setSeverityFilter(key) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = label,
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    color = if (isSelected) Color(0xFF00C2FF) else Color(0xFF9AAFC2)
                                )
                            )
                        }
                    }
                }

                TextButton(onClick = { showClearDialog = true }) {
                    Text("Vider", color = Color(0xFFFF4D6D), fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Notifications List
            if (uiState.notifications.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Aucune notification trouvée", color = Color(0xFF4A6580), fontSize = 14.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.notifications, key = { it.id }) { notif ->
                        NotificationItem(
                            notification = notif,
                            onMarkAsRead = { viewModel.markAsRead(notif.id) },
                            onDelete = { viewModel.deleteNotification(notif.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationItem(
    notification: NotificationModel,
    onMarkAsRead: () -> Unit,
    onDelete: () -> Unit
) {
    val (icon, color) = when (notification.severity.uppercase()) {
        "INFO" -> Icons.Outlined.Info to Color(0xFF00C2FF)
        "SUCCESS" -> Icons.Outlined.CheckCircle to Color(0xFF00D4AA)
        "WARNING" -> Icons.Outlined.Warning to Color(0xFFFFA500)
        "CRITICAL" -> Icons.Outlined.ErrorOutline to Color(0xFFFF4D6D)
        else -> Icons.Outlined.Notifications to Color(0xFF9AAFC2)
    }
    
    val bgColor = if (notification.isRead) Color(0x0AFFFFFF) else color.copy(alpha = 0.08f)
    val borderColor = if (notification.isRead) Color(0x1AFFFFFF) else color.copy(alpha = 0.3f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(color.copy(0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
                }
                
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = notification.title,
                            style = TextStyle(
                                fontSize = 14.sp,
                                fontWeight = if (notification.isRead) FontWeight.Medium else FontWeight.Bold,
                                color = if (notification.isRead) Color(0xFFCDD9E5) else Color.White
                            )
                        )
                        if (!notification.isRead) {
                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF00C2FF)))
                        }
                    }
                    Text(
                        text = notification.message,
                        style = TextStyle(
                            fontSize = 13.sp,
                            color = Color(0xFF9AAFC2),
                            lineHeight = 18.sp
                        )
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = notification.source,
                            style = TextStyle(fontSize = 11.sp, color = color, fontWeight = FontWeight.SemiBold)
                        )
                        Text("•", color = Color(0xFF4A6580))
                        Text(
                            text = notification.timestamp,
                            style = TextStyle(fontSize = 11.sp, color = Color(0xFF4A6580))
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Outlined.Delete, "Supprimer", tint = Color(0xFF7A8BA0), modifier = Modifier.size(18.dp))
                }
                if (!notification.isRead) {
                    IconButton(onClick = onMarkAsRead, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Outlined.Check, "Marquer comme lu", tint = Color(0xFF00C2FF), modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
