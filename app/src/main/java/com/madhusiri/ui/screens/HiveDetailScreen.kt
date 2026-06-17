package com.madhusiri.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.madhusiri.model.HiveStatus
import com.madhusiri.navigation.Screen
import com.madhusiri.ui.components.*
import com.madhusiri.ui.theme.*
import com.madhusiri.viewmodel.AuthViewModel
import com.madhusiri.viewmodel.HiveViewModel

// ─── Hive Detail Screen ──────────────────────────────────────────────────────

@Composable
fun HiveDetailScreen(navController: NavController, hiveId: String) {
    val hiveVm: HiveViewModel = viewModel()
    val authVm: AuthViewModel = viewModel()
    val state by hiveVm.uiState.collectAsState()
    val authState by authVm.uiState.collectAsState()

    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(hiveId) { hiveVm.loadHive(hiveId) }

    LaunchedEffect(state.success) {
        if (state.success?.contains("removed") == true) {
            navController.popBackStack()
        }
    }

    val hive = state.selectedHive
    val isOwner = hive?.ownerId == authState.currentUser?.uid

    Scaffold(
        topBar = {
            MadhuTopBar(
                title = hive?.name ?: "Hive Details",
                subtitle = hive?.village,
                onBack = { navController.popBackStack() },
                actions = {
                    if (isOwner) {
                        IconButton(onClick = {
                            navController.navigate(Screen.EditHive.createRoute(hiveId))
                        }) {
                            Icon(Icons.Filled.Edit, "Edit", tint = Color.White)
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (hive == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Honey500)
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header Card
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Honey100),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("🐝", fontSize = 48.sp)
                            Column {
                                Text(
                                    hive.name,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Honey800
                                )
                                Text(hive.village, color = WarmGray600)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        HiveStatusChip(hive.status)
                    }
                }

                // Stats
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard("🐝", "Colonies", "${hive.colonyCount}", Honey500, Modifier.weight(1f))
                    StatCard(
                        "📍", "Location",
                        "${String.format("%.4f", hive.location.latitude)},\n${String.format("%.4f", hive.location.longitude)}",
                        Forest500, Modifier.weight(1f)
                    )
                }

                // Details Card
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        HorizontalDivider(color = Cream200)
                        InfoRow("Owner", hive.ownerName, "👤")
                        InfoRow("Village", hive.village, "📍")
                        InfoRow("Colonies", "${hive.colonyCount}", "🐝")
                        InfoRow("Status", hive.status.name.replace("_", " "), "✅")
                        if (hive.notes.isNotBlank()) {
                            InfoRow("Notes", hive.notes, "📝")
                        }
                    }
                }

                // Status Quick Change (owner only)
                if (isOwner) {
                    Text(
                        "Quick Status Update",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HiveStatus.values().forEach { status ->
                            val selected = hive.status == status
                            FilterChip(
                                selected = selected,
                                onClick = { hiveVm.updateHiveStatus(hiveId, status) },
                                label = { Text(status.name.take(7), style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Honey200,
                                    selectedLabelColor = Honey800
                                )
                            )
                        }
                    }
                }

                // Health Log Button
                if (isOwner) {
                    HoneyButton(
                        text = "📊 Add Health Check",
                        onClick = { navController.navigate(Screen.AddHealthLog.createRoute(hiveId)) }
                    )
                }

                // Delete (owner only)
                if (isOwner) {
                    OutlinedButton(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertRed),
                        border = ButtonDefaults.outlinedButtonBorder.copy(
                            brush = androidx.compose.ui.graphics.SolidColor(AlertRed)
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.Delete, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Delete Hive")
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Hive?") },
            text = { Text("This will permanently remove this hive from the map. This cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        hiveVm.deleteHive(hiveId)
                        showDeleteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlertRed)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }
}

// ─── Edit Hive Screen ─────────────────────────────────────────────────────────

@Composable
fun EditHiveScreen(navController: NavController, hiveId: String) {
    val hiveVm: HiveViewModel = viewModel()
    val state by hiveVm.uiState.collectAsState()

    var name by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("") }
    var colonyCount by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var initialized by remember { mutableStateOf(false) }

    LaunchedEffect(hiveId) { hiveVm.loadHive(hiveId) }

    LaunchedEffect(state.selectedHive) {
        val h = state.selectedHive
        if (h != null && !initialized) {
            name = h.name
            village = h.village
            colonyCount = h.colonyCount.toString()
            notes = h.notes
            initialized = true
        }
    }

    LaunchedEffect(state.success) {
        if (state.success?.contains("updated") == true) {
            navController.popBackStack()
            hiveVm.clearMessages()
        }
    }

    Scaffold(
        topBar = {
            MadhuTopBar(
                title = "Edit Hive",
                onBack = { navController.popBackStack() }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            MadhuTextField(value = name, onValueChange = { name = it }, label = "Hive Name")
            MadhuTextField(value = village, onValueChange = { village = it }, label = "Village")
            OutlinedTextField(
                value = colonyCount,
                onValueChange = { colonyCount = it.filter { c -> c.isDigit() } },
                label = { Text("Colonies") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Honey500, focusedLabelColor = Honey600)
            )
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 4,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Honey500, focusedLabelColor = Honey600)
            )

            if (state.isLoading) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Honey500)
                }
            } else {
                HoneyButton(
                    text = "Save Changes",
                    onClick = {
                        val hive = state.selectedHive ?: return@HoneyButton
                        hiveVm.updateHive(
                            hive.copy(
                                name = name,
                                village = village,
                                colonyCount = colonyCount.toIntOrNull() ?: hive.colonyCount,
                                notes = notes
                            )
                        )
                    },
                    enabled = name.isNotBlank() && village.isNotBlank()
                )
            }
        }
    }
}
