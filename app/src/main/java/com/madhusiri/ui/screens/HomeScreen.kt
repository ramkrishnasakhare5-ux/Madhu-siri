package com.madhusiri.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.madhusiri.model.AlertStatus
import com.madhusiri.model.Hive
import com.madhusiri.model.SprayAlert
import com.madhusiri.model.UserRole
import com.madhusiri.navigation.Screen
import com.madhusiri.ui.components.*
import com.madhusiri.ui.theme.*
import com.madhusiri.viewmodel.AuthViewModel
import com.madhusiri.viewmodel.HiveViewModel
import com.madhusiri.viewmodel.SprayAlertViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController) {
    val authVm: AuthViewModel = viewModel()
    val hiveVm: HiveViewModel = viewModel()
    val alertVm: SprayAlertViewModel = viewModel()

    val authState by authVm.uiState.collectAsState()
    val hiveState by hiveVm.uiState.collectAsState()
    val alertState by alertVm.uiState.collectAsState()

    val user = authState.currentUser
    val isBeekeeper = user?.role == UserRole.BEEKEEPER

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "🐝 Madhu-Siri",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        if (user != null) {
                            Text(
                                "Welcome, ${user.name} • ${user.village}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.Profile.route) }) {
                        Icon(Icons.Filled.AccountCircle, "Profile", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Honey500)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Cream100),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Active Spray Alert Banner
            if (alertState.activeAlerts.isNotEmpty()) {
                item {
                    ActiveAlertBanner(
                        count = alertState.activeAlerts.size,
                        onClick = { navController.navigate(Screen.AlertHistory.route) }
                    )
                }
            }

            // Stats Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        icon = "🏠",
                        label = "Total Hives",
                        value = "${hiveState.allHives.size}",
                        color = Honey500,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        icon = "🚨",
                        label = "Active Alerts",
                        value = "${alertState.activeAlerts.size}",
                        color = if (alertState.activeAlerts.isEmpty()) SafeGreen else AlertRed,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        icon = "🌿",
                        label = "My Hives",
                        value = "${hiveState.myHives.size}",
                        color = Forest500,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Quick Actions
            item {
                SectionHeader(title = "Quick Actions")
                Spacer(Modifier.height(8.dp))
                QuickActionsGrid(
                    isBeekeeper = isBeekeeper,
                    navController = navController
                )
            }

            // Recent Spray Alerts
            if (alertState.activeAlerts.isNotEmpty()) {
                item { SectionHeader("🔴 Live Spray Alerts", "Close hives immediately") }
                items(alertState.activeAlerts.take(3)) { alert ->
                    AlertCard(alert = alert, onClick = {
                        navController.navigate(Screen.AlertHistory.route)
                    })
                }
            }

            // My Hives (beekeepers)
            if (isBeekeeper && hiveState.myHives.isNotEmpty()) {
                item { SectionHeader("🐝 My Hives") }
                items(hiveState.myHives.take(3)) { hive ->
                    HiveSummaryCard(
                        hive = hive,
                        onClick = { navController.navigate(Screen.HiveDetail.createRoute(hive.id)) }
                    )
                }
                if (hiveState.myHives.size > 3) {
                    item {
                        TextButton(onClick = { navController.navigate(Screen.HiveHealth.route) }) {
                            Text("View all ${hiveState.myHives.size} hives →", color = Honey600)
                        }
                    }
                }
            }

            // Tip of the day
            item {
                TipOfDayCard(onClick = { navController.navigate(Screen.BeeTips.route) })
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun ActiveAlertBanner(count: Int, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AlertRed)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("🚨", fontSize = 32.sp)
            Column(Modifier.weight(1f)) {
                Text(
                    "$count Active Spray Alert${if (count > 1) "s" else ""}!",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    "Close your hives now! Tap to see details",
                    color = Color.White.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Icon(Icons.Filled.ChevronRight, null, tint = Color.White)
        }
    }
}

@Composable
private fun QuickActionsGrid(isBeekeeper: Boolean, navController: NavController) {
    val farmerActions = listOf(
        Triple("🌾", "Send Spray\nAlert", Screen.SprayAlert.route),
        Triple("🗺️", "Hive Map", Screen.HiveMap.route),
        Triple("📋", "Alert History", Screen.AlertHistory.route),
        Triple("🌿", "Bee-Safe Tips", Screen.BeeTips.route)
    )
    val keeperActions = listOf(
        Triple("🐝", "My Hives", Screen.HiveHealth.route),
        Triple("🗺️", "Hive Map", Screen.HiveMap.route),
        Triple("➕", "Add Hive", Screen.AddHive.route),
        Triple("🌿", "Bee-Safe Tips", Screen.BeeTips.route)
    )
    val actions = if (isBeekeeper) keeperActions else farmerActions

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        actions.take(2).forEach { (emoji, label, route) ->
            QuickActionCard(emoji, label, onClick = { navController.navigate(route) },
                modifier = Modifier.weight(1f))
        }
    }
    Spacer(Modifier.height(10.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        actions.drop(2).take(2).forEach { (emoji, label, route) ->
            QuickActionCard(emoji, label, onClick = { navController.navigate(route) },
                modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun QuickActionCard(
    emoji: String, label: String,
    onClick: () -> Unit, modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(emoji, fontSize = 32.sp)
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = WarmGray800,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun AlertCard(alert: SprayAlert, onClick: () -> Unit) {
    val sdf = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = AlertRed.copy(alpha = 0.08f)),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("⚠️", fontSize = 24.sp)
            Column(Modifier.weight(1f)) {
                Text(
                    alert.farmerName,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    "${alert.village} • ${alert.pesticideType.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmGray600
                )
                Text(
                    "Reported: ${sdf.format(alert.createdAt.toDate())}",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmGray400
                )
            }
            AlertStatusChip(alert.status)
        }
    }
}

@Composable
private fun HiveSummaryCard(hive: com.madhusiri.model.Hive, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("🐝", fontSize = 28.sp)
            Column(Modifier.weight(1f)) {
                Text(hive.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text("${hive.colonyCount} colonies • ${hive.village}", style = MaterialTheme.typography.bodySmall, color = WarmGray600)
            }
            HiveStatusChip(hive.status)
        }
    }
}

@Composable
private fun TipOfDayCard(onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Forest100
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("🌿", fontSize = 36.sp)
            Column(Modifier.weight(1f)) {
                Text(
                    "Bee-Friendly Tip",
                    style = MaterialTheme.typography.labelLarge,
                    color = Forest700,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Spray in the evening after 6 PM when bees return to hives. Always alert beekeepers first!",
                    style = MaterialTheme.typography.bodySmall,
                    color = Forest800
                )
            }
            Icon(Icons.Filled.ChevronRight, null, tint = Forest600)
        }
    }
}
