package com.madhusiri.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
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
import com.madhusiri.model.Hive
import com.madhusiri.model.HiveStatus
import com.madhusiri.navigation.Screen
import com.madhusiri.ui.components.*
import com.madhusiri.ui.theme.*
import com.madhusiri.viewmodel.HiveViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HiveHealthScreen(navController: NavController) {
    val hiveVm: HiveViewModel = viewModel()
    val state by hiveVm.uiState.collectAsState()

    Scaffold(
        topBar = {
            MadhuTopBar(
                title = "🐝 My Hives",
                subtitle = "${state.myHives.size} hive(s) registered",
                onBack = { navController.popBackStack() }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Screen.AddHive.route) },
                containerColor = Honey500
            ) {
                Icon(Icons.Filled.Add, "Add Hive", tint = Color.White)
            }
        }
    ) { padding ->
        if (state.myHives.isEmpty()) {
            Box(
                Modifier.padding(padding).fillMaxSize().background(Cream100),
                contentAlignment = Alignment.Center
            ) {
                EmptyState(
                    emoji = "🐝",
                    title = "No Hives Yet",
                    subtitle = "Tap the + button to register your first hive location on the map."
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .background(Cream100),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Summary stats
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val healthy = state.myHives.count { it.status == HiveStatus.HEALTHY }
                        val needsAttn = state.myHives.count { it.status == HiveStatus.NEEDS_ATTENTION }
                        val closed = state.myHives.count { it.status == HiveStatus.CLOSED }
                        StatCard("✅", "Healthy", "$healthy", SafeGreen, Modifier.weight(1f))
                        StatCard("⚠️", "Attention", "$needsAttn", AlertOrange, Modifier.weight(1f))
                        StatCard("🔒", "Closed", "$closed", WarmGray600, Modifier.weight(1f))
                    }
                }

                item {
                    SectionHeader("Your Hives", "Tap a hive to view or log health")
                }

                items(state.myHives) { hive ->
                    HiveHealthCard(
                        hive = hive,
                        onViewDetail = { navController.navigate(Screen.HiveDetail.createRoute(hive.id)) },
                        onLogHealth = { navController.navigate(Screen.AddHealthLog.createRoute(hive.id)) },
                        onEdit = { navController.navigate(Screen.EditHive.createRoute(hive.id)) }
                    )
                }

                item { Spacer(Modifier.height(72.dp)) }
            }
        }
    }
}

@Composable
private fun HiveHealthCard(
    hive: Hive,
    onViewDetail: () -> Unit,
    onLogHealth: () -> Unit,
    onEdit: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🐝", fontSize = 36.sp)
                    Column {
                        Text(
                            hive.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = WarmGray900
                        )
                        Text(
                            hive.village,
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmGray600
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HiveStatusChip(hive.status)
                    IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Filled.Edit, "Edit", tint = WarmGray400, modifier = Modifier.size(18.dp))
                    }
                }
            }

            HorizontalDivider(color = Cream200)

            // Stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MiniStat("🐝", "Colonies", "${hive.colonyCount}")
                MiniStat("📍", "Location", "${String.format("%.3f", hive.location.latitude)}")
                MiniStat("📋", "Status", hive.status.name.take(8))
            }

            if (hive.notes.isNotBlank()) {
                Text(
                    "📝 ${hive.notes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmGray600
                )
            }

            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onViewDetail,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Honey600)
                ) {
                    Text("View Details")
                }
                Button(
                    onClick = onLogHealth,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Honey500)
                ) {
                    Text("+ Log Health", color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun MiniStat(emoji: String, label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(emoji, fontSize = 18.sp)
        Text(value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = WarmGray900)
        Text(label, style = MaterialTheme.typography.labelSmall, color = WarmGray400)
    }
}
