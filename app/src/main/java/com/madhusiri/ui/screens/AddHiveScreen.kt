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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.madhusiri.ui.components.*
import com.madhusiri.ui.theme.*
import com.madhusiri.viewmodel.AuthViewModel
import com.madhusiri.viewmodel.HiveViewModel

@Composable
fun AddHiveScreen(navController: NavController) {
    val hiveVm: HiveViewModel = viewModel()
    val authVm: AuthViewModel = viewModel()
    val state by hiveVm.uiState.collectAsState()
    val authState by authVm.uiState.collectAsState()

    var hiveName by remember { mutableStateOf("") }
    var village by remember { mutableStateOf(authState.currentUser?.village ?: "") }
    var latitude by remember { mutableStateOf("") }
    var longitude by remember { mutableStateOf("") }
    var colonyCount by remember { mutableStateOf("1") }
    var notes by remember { mutableStateOf("") }

    LaunchedEffect(state.success) {
        if (state.success != null) {
            navController.popBackStack()
            hiveVm.clearMessages()
        }
    }

    Scaffold(
        topBar = {
            MadhuTopBar(
                title = "Add New Hive",
                subtitle = "Register your hive location",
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
            // Info Card
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Honey50)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("🐝", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "Pin your hive location so nearby farmers know where bees are foraging. This helps them avoid spraying during active hours.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Honey800
                    )
                }
            }

            SectionHeader("Hive Details")

            MadhuTextField(
                value = hiveName,
                onValueChange = { hiveName = it },
                label = "Hive Name (e.g., 'North Field Box A')",
                leadingIcon = { Text("🏠", modifier = Modifier.padding(start = 12.dp)) }
            )

            MadhuTextField(
                value = village,
                onValueChange = { village = it },
                label = "Village / Location Name",
                leadingIcon = { Icon(Icons.Filled.LocationOn, null, tint = Honey500) }
            )

            OutlinedTextField(
                value = colonyCount,
                onValueChange = { colonyCount = it.filter { c -> c.isDigit() } },
                label = { Text("Number of Colonies") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                leadingIcon = { Text("🐝", modifier = Modifier.padding(start = 12.dp)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Honey500,
                    focusedLabelColor = Honey600,
                    cursorColor = Honey500
                )
            )

            HorizontalDivider(color = Cream200)

            SectionHeader("GPS Coordinates", "Tap the map to get coordinates, or enter manually")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = latitude,
                    onValueChange = { latitude = it },
                    label = { Text("Latitude") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Honey500,
                        focusedLabelColor = Honey600,
                        cursorColor = Honey500
                    )
                )
                OutlinedTextField(
                    value = longitude,
                    onValueChange = { longitude = it },
                    label = { Text("Longitude") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Honey500,
                        focusedLabelColor = Honey600,
                        cursorColor = Honey500
                    )
                )
            }

            Card(
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = Forest100)
            ) {
                Text(
                    "💡 Tip: Open Google Maps, long-press your hive location, and copy the coordinates shown at the top.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Forest800,
                    modifier = Modifier.padding(12.dp)
                )
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (optional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = false,
                maxLines = 3,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Honey500,
                    focusedLabelColor = Honey600,
                    cursorColor = Honey500
                )
            )

            state.error?.let {
                Text(text = "⚠️ $it", color = AlertRed, style = MaterialTheme.typography.bodySmall)
            }

            if (state.isLoading) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Honey500)
                }
            } else {
                val lat = latitude.toDoubleOrNull()
                val lng = longitude.toDoubleOrNull()
                val isValid = hiveName.isNotBlank() && village.isNotBlank() &&
                        lat != null && lng != null

                HoneyButton(
                    text = "Pin Hive Location 📍",
                    onClick = {
                        hiveVm.addHive(
                            name = hiveName,
                            lat = lat!!,
                            lng = lng!!,
                            village = village,
                            colonyCount = colonyCount.toIntOrNull() ?: 1,
                            notes = notes,
                            ownerName = authState.currentUser?.name ?: ""
                        )
                    },
                    enabled = isValid
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
