package com.madhusiri.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.madhusiri.model.AlertStatus
import com.madhusiri.model.SprayAlert
import com.madhusiri.model.UserRole
import com.madhusiri.ui.components.*
import com.madhusiri.ui.theme.*
import com.madhusiri.viewmodel.AuthViewModel
import com.madhusiri.viewmodel.SprayAlertViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AlertHistoryScreen(navController: NavController) {
    val alertVm: SprayAlertViewModel = viewModel()
    val authVm: AuthViewModel = viewModel()
    val state by alertVm.uiState.collectAsState()
    val authState by authVm.uiState.collectAsState()

    val activeAlerts = state.allAlerts.filter { it.status == AlertStatus.ACTIVE }
    val pastAlerts = state.allAlerts.filter { it.status != AlertStatus.ACTIVE }

    Scaffold(
        topBar = {
            MadhuTopBar(
                title = "📋 Spray History",
                subtitle = "${activeAlerts.size} active alerts",
                onBack = { navController.popBackStack() }
            )
        }
    ) { padding ->
        if (state.allAlerts.isEmpty()) {
            Box(
                Modifier.padding(padding).fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                EmptyState(
                    emoji = "✅",
                    title = "All Clear!",
                    subtitle = "No spray alerts in your area. The bees are safe to forage."
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize().background(Cream100),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (activeAlerts.isNotEmpty()) {
                    item {
                        Text(
                            "🔴 Active Alerts",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = AlertRed
                        )
                    }
                    items(activeAlerts) { alert ->
                        AlertDetailCard(
                            alert = alert,
                            isOwner = alert.farmerId == authState.currentUser?.uid,
                            onCancel = { alertVm.cancelAlert(alert.id) }
                        )
                    }
                }

                if (pastAlerts.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "📅 Past Alerts",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = WarmGray600
                        )
                    }
                    items(pastAlerts) { alert ->
                        AlertDetailCard(
                            alert = alert,
                            isOwner = alert.farmerId == authState.currentUser?.uid,
                            onCancel = {}
                        )
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun AlertDetailCard(
    alert: SprayAlert,
    isOwner: Boolean,
    onCancel: () -> Unit
) {
    val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
    val isActive = alert.status == AlertStatus.ACTIVE
    val bgColor = if (isActive) AlertRed.copy(0.07f) else Color.White

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(if (isActive) 4.dp else 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (isActive) "🚨" else "📋", fontSize = 24.sp)
                    Column {
                        Text(
                            alert.farmerName,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            alert.village,
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmGray600
                        )
                    }
                }
                AlertStatusChip(alert.status)
            }

            HorizontalDivider(color = Cream200)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                InfoChip("🧪", alert.pesticideType.label)
                InfoChip("📡", "${alert.radiusKm}km radius")
                InfoChip("⏱️", "${alert.durationHours}h")
            }

            Text(
                "Reported: ${sdf.format(alert.createdAt.toDate())}",
                style = MaterialTheme.typography.bodySmall,
                color = WarmGray400
            )

            if (alert.notes.isNotBlank()) {
                Text(
                    "📝 ${alert.notes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmGray600
                )
            }

            if (!alert.pesticideType.isBeeSafe && isActive) {
                Card(
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = AlertRed.copy(0.12f))
                ) {
                    Text(
                        "⚠️ High toxicity to bees! Close hive entrances immediately.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AlertRed,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            if (isOwner && isActive) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = WarmGray600),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Filled.Cancel, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Cancel This Alert")
                }
            }
        }
    }
}

@Composable
private fun InfoChip(emoji: String, label: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Cream200
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(emoji, fontSize = 12.sp)
            Text(label, style = MaterialTheme.typography.labelSmall, color = WarmGray800)
        }
    }
}
