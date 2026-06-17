package com.madhusiri.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import com.madhusiri.ui.components.*
import com.madhusiri.ui.theme.*
import com.madhusiri.viewmodel.HiveHealthViewModel
import com.madhusiri.viewmodel.HiveViewModel

@Composable
fun AddHealthLogScreen(navController: NavController, hiveId: String) {
    val healthVm: HiveHealthViewModel = viewModel()
    val hiveVm: HiveViewModel = viewModel()
    val healthState by healthVm.uiState.collectAsState()
    val hiveState by hiveVm.uiState.collectAsState()

    var queenSeen by remember { mutableStateOf(false) }
    var honeyFrames by remember { mutableStateOf("0") }
    var broodFrames by remember { mutableStateOf("0") }
    var beePopulation by remember { mutableStateOf("0") }
    var varroa by remember { mutableStateOf(false) }
    var mood by remember { mutableStateOf("Calm") }
    var honeyHarvested by remember { mutableStateOf("0.0") }
    var notes by remember { mutableStateOf("") }

    LaunchedEffect(hiveId) { hiveVm.loadHive(hiveId) }

    LaunchedEffect(healthState.success) {
        if (healthState.success != null) {
            navController.popBackStack()
            healthVm.clearMessages()
        }
    }

    val hive = hiveState.selectedHive

    Scaffold(
        topBar = {
            MadhuTopBar(
                title = "📊 Health Check",
                subtitle = hive?.name ?: "Log inspection results",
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
            // Date indicator
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Honey50)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("📅 Inspection Date", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault())
                            .format(java.util.Date()),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Honey700,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            SectionHeader("👑 Queen & Colony")

            // Queen Seen
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = if (queenSeen) SafeGreen.copy(0.1f) else Cream100)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("👑", fontSize = 22.sp)
                        Text("Queen Seen?", style = MaterialTheme.typography.titleMedium)
                    }
                    Switch(
                        checked = queenSeen,
                        onCheckedChange = { queenSeen = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = SafeGreen, checkedTrackColor = SafeGreen.copy(0.4f))
                    )
                }
            }

            // Varroa
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = if (varroa) AlertRed.copy(0.08f) else Cream100)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("🦠", fontSize = 22.sp)
                        Column {
                            Text("Varroa Mites?", style = MaterialTheme.typography.titleMedium)
                            Text("Visible mites on bees", style = MaterialTheme.typography.bodySmall, color = WarmGray600)
                        }
                    }
                    Switch(
                        checked = varroa,
                        onCheckedChange = { varroa = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = AlertRed, checkedTrackColor = AlertRed.copy(0.4f))
                    )
                }
            }

            HorizontalDivider(color = Cream200)
            SectionHeader("🍯 Frames Count")

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NumberField("🍯 Honey Frames", honeyFrames, { honeyFrames = it }, Modifier.weight(1f))
                NumberField("🐣 Brood Frames", broodFrames, { broodFrames = it }, Modifier.weight(1f))
            }
            NumberField("🐝 Bee Population\n(frames of bees)", beePopulation, { beePopulation = it })

            HorizontalDivider(color = Cream200)
            SectionHeader("😤 Colony Mood")

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Calm" to "😌", "Defensive" to "😠", "Aggressive" to "😡").forEach { (m, emoji) ->
                    FilterChip(
                        selected = mood == m,
                        onClick = { mood = m },
                        label = { Text("$emoji $m") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Honey200,
                            selectedLabelColor = Honey800
                        )
                    )
                }
            }

            HorizontalDivider(color = Cream200)
            SectionHeader("🍯 Honey Harvest")

            OutlinedTextField(
                value = honeyHarvested,
                onValueChange = { honeyHarvested = it },
                label = { Text("Honey Harvested (kg)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                leadingIcon = { Text("🍯", modifier = Modifier.padding(start = 12.dp)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Honey500, focusedLabelColor = Honey600)
            )

            HorizontalDivider(color = Cream200)

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Inspection Notes") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 4,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Honey500, focusedLabelColor = Honey600),
                placeholder = { Text("Disease signs, unusual behaviour, environment notes…", style = MaterialTheme.typography.bodySmall) }
            )

            healthState.error?.let {
                Text("⚠️ $it", color = AlertRed, style = MaterialTheme.typography.bodySmall)
            }

            if (healthState.isLoading) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Honey500)
                }
            } else {
                HoneyButton(
                    text = "💾 Save Health Log",
                    onClick = {
                        healthVm.addHealthLog(
                            hiveId = hiveId,
                            queenSeen = queenSeen,
                            honeyFrames = honeyFrames.toIntOrNull() ?: 0,
                            broodFrames = broodFrames.toIntOrNull() ?: 0,
                            beePopulation = beePopulation.toIntOrNull() ?: 0,
                            varroa = varroa,
                            mood = mood,
                            honeyHarvestedKg = honeyHarvested.toDoubleOrNull() ?: 0.0,
                            notes = notes
                        )
                    }
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun NumberField(
    label: String, value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(it.filter { c -> c.isDigit() }) },
        label = { Text(label, maxLines = 2) },
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Honey500, focusedLabelColor = Honey600, cursorColor = Honey500)
    )
}
