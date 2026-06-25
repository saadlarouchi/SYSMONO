package com.example.sysmonitor.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sysmonitor.data.model.LogLevel
import com.example.sysmonitor.data.model.LogSource
import com.example.sysmonitor.data.model.LogModel
import com.example.sysmonitor.ui.viewmodel.LogsViewModel

@Composable
fun LogsScreen(
    viewModel: LogsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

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
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x15AB7EFF), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.15f),
                    radius = size.width * 0.5f
                ),
                center = Offset(size.width * 0.85f, size.height * 0.15f),
                radius = size.width * 0.5f
            )
        }

        LazyColumn(
            modifier            = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item { Spacer(modifier = Modifier.height(16.dp)) }

            if (!uiState.isLoading) {
                item {
                    LogsStatsRow(
                        total   = uiState.totalLogs,
                        auth    = uiState.totalAuth,
                        success = uiState.totalSuccess,
                        errors  = uiState.totalErrors
                    )
                }
            }

            item {
                LogsSearchBar(
                    query    = uiState.searchQuery,
                    onChange = { viewModel.onSearchQueryChange(it) }
                )
            }

            item {
                LogsLevelFilterChips(
                    selected = uiState.selectedLevel,
                    onSelect = { viewModel.onLevelFilterChange(it) }
                )
            }
            
            item {
                LogsSourceFilterChips(
                    selected = uiState.selectedSource,
                    onSelect = { viewModel.onSourceFilterChange(it) }
                )
            }

            item {
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Text(
                        text  = "Journal d'activité (${uiState.filteredLogs.size})",
                        style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF9AAFC2))
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(onClick = { viewModel.exportLogs() }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Outlined.Download, "Exporter", tint = Color(0xFF00C2FF), modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = { viewModel.triggerClearLogsDialog() }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Outlined.DeleteOutline, "Vider", tint = Color(0xFFFF4D6D), modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            if (uiState.isLoading) { items(5) { LogCardShimmer() } }

            if (!uiState.isLoading && uiState.errorMessage != null) {
                item { LogsErrorState(message = uiState.errorMessage!!, onRetry = { }) }
            }

            if (!uiState.isLoading && uiState.filteredLogs.isEmpty() && uiState.errorMessage == null) {
                item { LogsEmptyState() }
            }

            items(uiState.filteredLogs, key = { it.id }) { log -> LogCard(log = log) }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
        
        if (uiState.showExportSuccess) {
            Box(Modifier.fillMaxSize().padding(bottom = 90.dp), contentAlignment = Alignment.BottomCenter) {
                Box(Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFF00D4AA)).padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Text("Logs exportés avec succès !", style = TextStyle(color = Color.Black, fontSize = 13.sp, fontWeight = FontWeight.SemiBold))
                }
            }
        }
        
        if (uiState.showClearConfirmDialog) {
            AlertDialog(
                onDismissRequest = { viewModel.dismissClearLogsDialog() },
                title = { Text("Vider les logs", color = Color.White) },
                text = { Text("Êtes-vous sûr de vouloir supprimer tous les logs ? Cette action est irréversible.", color = Color(0xFFCDD9E5)) },
                confirmButton = {
                    TextButton(onClick = { viewModel.confirmClearLogs() }) {
                        Text("Vider", color = Color(0xFFFF4D6D))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.dismissClearLogsDialog() }) {
                        Text("Annuler", color = Color(0xFF00C2FF))
                    }
                },
                containerColor = Color(0xFF132338)
            )
        }
    }
}

@Composable
private fun LogsStatsRow(total: Int, auth: Int, success: Int, errors: Int) {
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
        LogStatCard("Total",   total.toString(),   Icons.Outlined.List,         Color(0xFF00C2FF), Modifier.weight(1f))
        LogStatCard("Auth",    auth.toString(),    Icons.Outlined.Security,     Color(0xFF00D4AA), Modifier.weight(1f))
        LogStatCard("Succès",  success.toString(), Icons.Outlined.CheckCircleOutline, Color(0xFFFFA500), Modifier.weight(1f))
        LogStatCard("Erreurs", errors.toString(),  Icons.Outlined.ErrorOutline, Color(0xFFFF4D6D), Modifier.weight(1f))
    }
}

@Composable
private fun LogStatCard(label: String, value: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier) {
    var visible by remember { mutableStateOf(false) }
    val alpha by animateFloatAsState(if (visible) 1f else 0f, tween(500, easing = EaseOutCubic), label = "statAlpha")
    LaunchedEffect(Unit) { visible = true }
    Box(modifier.clip(RoundedCornerShape(14.dp))
        .background(Brush.linearGradient(listOf(Color(0x1AFFFFFF), Color(0x0AFFFFFF))))
        .border(1.dp, Color(0x12FFFFFF), RoundedCornerShape(14.dp))
        .graphicsLayer { this.alpha = alpha }.padding(12.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(icon, null, tint = color, modifier = Modifier.size(16.dp))
            Text(text = value, style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White))
            Text(text = label, style = TextStyle(fontSize = 10.sp, color = Color(0xFF7A8BA0)))
        }
    }
}

@Composable
private fun LogsSearchBar(query: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = query, onValueChange = onChange,
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)),
        placeholder = { Text("Rechercher par utilisateur, action…", style = TextStyle(fontSize = 13.sp, color = Color(0xFF3D5166))) },
        leadingIcon = { Icon(Icons.Outlined.Search, null, tint = Color(0xFF4A6580), modifier = Modifier.size(20.dp)) },
        trailingIcon = {
            if (query.isNotBlank()) {
                IconButton(onClick = { onChange("") }) {
                    Icon(Icons.Default.Close, "Effacer", tint = Color(0xFF4A6580), modifier = Modifier.size(18.dp))
                }
            }
        },
        singleLine = true, shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White, unfocusedTextColor = Color(0xFFCDD9E5),
            focusedContainerColor = Color(0x1A1E3A5F), unfocusedContainerColor = Color(0x0D1E3A5F),
            focusedBorderColor = Color(0xFFAB7EFF), unfocusedBorderColor = Color(0x221E3A5F), cursorColor = Color(0xFFAB7EFF)
        ), textStyle = TextStyle(fontSize = 14.sp, color = Color.White)
    )
}

@Composable
private fun LogsLevelFilterChips(selected: LogLevel?, onSelect: (LogLevel?) -> Unit) {
    val filters = listOf(null to "Tous les niveaux", LogLevel.INFO to "Info", LogLevel.WARNING to "Warning",
        LogLevel.ERROR to "Erreur", LogLevel.SUCCESS to "Success")
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), Arrangement.spacedBy(6.dp)) {
        filters.forEach { (level, label) ->
            val isSelected = selected == level
            val color = logLevelColor(level)
            Box(Modifier.clip(RoundedCornerShape(20.dp))
                .background(if (isSelected) color.copy(0.18f) else Color(0x0AFFFFFF))
                .border(1.dp, if (isSelected) color.copy(0.45f) else Color(0x12FFFFFF), RoundedCornerShape(20.dp))
                .clickable { onSelect(level) }.padding(horizontal = 13.dp, vertical = 7.dp)) {
                Text(text = label, style = TextStyle(fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isSelected) color else Color(0xFF7A8BA0)))
            }
        }
    }
}

@Composable
private fun LogsSourceFilterChips(selected: LogSource?, onSelect: (LogSource?) -> Unit) {
    val filters = listOf(null to "Toutes les sources", LogSource.SERVER to "Serveur", LogSource.PROJECT to "Projet",
        LogSource.AUTH to "Auth", LogSource.ALERT to "Alerte", LogSource.SYSTEM to "Système")
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), Arrangement.spacedBy(6.dp)) {
        filters.forEach { (source, label) ->
            val isSelected = selected == source
            val color = Color(0xFFAB7EFF) // Same color for source chips
            Box(Modifier.clip(RoundedCornerShape(20.dp))
                .background(if (isSelected) color.copy(0.18f) else Color(0x0AFFFFFF))
                .border(1.dp, if (isSelected) color.copy(0.45f) else Color(0x12FFFFFF), RoundedCornerShape(20.dp))
                .clickable { onSelect(source) }.padding(horizontal = 13.dp, vertical = 7.dp)) {
                Text(text = label, style = TextStyle(fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isSelected) color else Color(0xFF7A8BA0)))
            }
        }
    }
}

@Composable
fun LogCard(log: LogModel) {
    val color = logLevelColor(log.level)
    val icon  = logLevelIcon(log.level)
    val isError = log.level == LogLevel.ERROR
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
        .background(Brush.linearGradient(listOf(Color(0x18FFFFFF), Color(0x0AFFFFFF))))
        .border(1.dp, if (isError) Color(0x30FF4D6D) else Color(0x0DFFFFFF), RoundedCornerShape(14.dp))
        .padding(14.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
            Box(Modifier.size(38.dp).clip(CircleShape).background(color.copy(0.13f)), Alignment.Center) {
                Icon(icon, null, tint = color, modifier = Modifier.size(19.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Text(text = log.source.label, style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White),
                        modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.clip(RoundedCornerShape(6.dp)).background(color.copy(0.13f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)) {
                        Text(text = log.level.label, style = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Medium, color = color))
                    }
                }
                Text(text = log.message, style = TextStyle(fontSize = 12.sp, color = Color(0xFF7A8BA0)), maxLines = 2, overflow = TextOverflow.Ellipsis)
                
                // Show related entity if any
                val related = listOfNotNull(log.relatedServer, log.relatedProject).joinToString(" • ")
                if (related.isNotBlank()) {
                    Text(text = related, style = TextStyle(fontSize = 11.sp, color = Color(0xFF4A5C6A)), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Outlined.AccessTime, null, tint = Color(0xFF3A4D5C), modifier = Modifier.size(11.dp))
                    Text(text = log.timestamp, style = TextStyle(fontSize = 11.sp, color = Color(0xFF3A4D5C)))
                }
            }
        }
    }
}

@Composable
private fun LogCardShimmer() {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val ta by transition.animateFloat(0f, 1000f, infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Restart), "t")
    val brush = Brush.linearGradient(listOf(Color(0xFF1A2A3A), Color(0xFF243445), Color(0xFF1A2A3A)), Offset(ta - 300f, 0f), Offset(ta, 0f))
    Box(Modifier.fillMaxWidth().height(75.dp).clip(RoundedCornerShape(14.dp)).background(brush))
}

@Composable
private fun LogsErrorState(message: String, onRetry: () -> Unit) {
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
        .background(Color(0x1AFF4D6D)).border(1.dp, Color(0x30FF4D6D), RoundedCornerShape(14.dp)).padding(24.dp),
        Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Outlined.CloudOff, null, tint = Color(0xFFFF7A93), modifier = Modifier.size(32.dp))
            Text(text = message, style = TextStyle(fontSize = 13.sp, color = Color(0xFFFF7A93)), textAlign = TextAlign.Center)
            Button(onClick = onRetry, shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF4D6D))) {
                Text("Réessayer", color = Color.White)
            }
        }
    }
}

@Composable
private fun LogsEmptyState() {
    Box(Modifier.fillMaxWidth().padding(top = 48.dp), Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Outlined.SearchOff, null, tint = Color(0xFF2A3D52), modifier = Modifier.size(52.dp))
            Text(text = "Aucun log trouvé", style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Medium, color = Color(0xFF7A8BA0)))
            Text(text = "Modifiez vos filtres ou votre recherche", style = TextStyle(fontSize = 12.sp, color = Color(0xFF4A5C6A)), textAlign = TextAlign.Center)
        }
    }
}

fun logLevelColor(level: LogLevel?): Color = when (level) {
    LogLevel.INFO    -> Color(0xFF00C2FF)
    LogLevel.SUCCESS -> Color(0xFF00D4AA)
    LogLevel.WARNING -> Color(0xFFFFA500)
    LogLevel.ERROR   -> Color(0xFFFF4D6D)
    null             -> Color(0xFF7A8BA0)
}

fun logLevelIcon(level: LogLevel): ImageVector = when (level) {
    LogLevel.INFO    -> Icons.Outlined.Info
    LogLevel.SUCCESS -> Icons.Outlined.CheckCircleOutline
    LogLevel.WARNING -> Icons.Outlined.Warning
    LogLevel.ERROR   -> Icons.Outlined.ErrorOutline
}