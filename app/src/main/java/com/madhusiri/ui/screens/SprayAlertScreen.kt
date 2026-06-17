package com.madhusiri.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.madhusiri.model.PesticideType
import com.madhusiri.ui.components.*
import com.madhusiri.ui.theme.*
import com.madhusiri.viewmodel.AuthViewModel
import com.madhusiri.viewmodel.SprayAlertViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SprayAlertScreen(navController: NavController) {
    val alertVm: SprayAlertViewModel = viewModel()
    val authVm: AuthViewModel = viewModel()
    val state by alertVm.uiState.collectAsState()
    val authState by authVm.uiState.collectAsState()

    var latitude by remember { mutableStateOf("") }
    var longitude by remember { mutableStateOf("") }
    var village by remember { mutableStateOf(authState.currentUser?.village ?: "") }
    var selectedPesticide by remember { mutableStateOf(PesticideType.UNKNOWN) }
    var radius by remember { mutableStateOf("2.0") }
    var duration by remember { mutableStateOf("4") }
    var notes by remember { mutableStateOf("") }
    var expandedPesticide by remember { mutableStateOf(false) }
    var sent by remember { mutableStateOf(false) }

    LaunchedEffect(state.success) {
        if (state.success != null) {
            sent = true
        }
    }

    Scaffold(
        topBar = {
            MadhuTopBar(
                title = "🌾 Spray Alert",
                subtitle = "Notify beekeepers in your area",
                onBack = { navController.popBackStack() }
            )
        }
    ) { padding ->
        if (sent) {
            // Success state
            Box(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Forest100, Cream100))),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(40.dp)
                ) {
                    Text("✅", fontSize = 72.sp)
                    Text(
                        "Alert Sent!",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                        color = SafeGreen
                    )
                    Text(
                        "Beekeepers within ${radius}km have been notified. They will close their hives within the next hour.",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        color = WarmGray700
                    )
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Forest100)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("🐝 Bee-Safe Reminder", fontWeight = FontWeight.Bold, color = Forest700)
                            Text("• Spray after 6 PM when bees return home", style = MaterialTheme.typography.bodySmall, color = Forest800)
                            Text("• Wait ${duration}h before opening treated area to bees", style = MaterialTheme.typography.bodySmall, color = Forest800)
                            Text("• Thank you for protecting our pollinators!", style = MaterialTheme.typography.bodySmall, color = Forest800)
                        }
                    }
                    HoneyButton(
                        text = "Done",
                        onClick = { navController.popBackStack() }
                    )
                }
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
                // Warning Card
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = AlertRed.copy(alpha = 0.1f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text("⚠️", fontSize = 28.sp)
                        Column {
                            Text(
                                "This will alert all beekeepers nearby!",
                                fontWeight = FontWeight.Bold, color = AlertRed,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                "They will be notified instantly and will close their hives to protect the bees.",
                                style = MaterialTheme.typography.bodySmall, color = WarmGray700
                            )
                        }
                    }
                }

                SectionHeader("📍 Location")

                MadhuTextField(
                    value = village,
                    onValueChange = { village = it },
                    label = "Village / Field Location Name"
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = latitude, onValueChange = { latitude = it },
                        label = { Text("Latitude") },
                        modifier = Modifier.weight(1f), singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Honey500, focusedLabelColor = Honey600)
                    )
                    OutlinedTextField(
                        value = longitude, onValueChange = { longitude = it },
                        label = { Text("Longitude") },
                        modifier = Modifier.weight(1f), singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Honey500, focusedLabelColor = Honey600)
                    )
                }

                HorizontalDivider(color = Cream200)

                SectionHeader("🧪 Spray Details")

                // Pesticide Dropdown
                ExposedDropdownMenuBox(
                    expanded = expandedPesticide,
                    onExpandedChange = { expandedPesticide = it }
                ) {
                    OutlinedTextField(
                        value = selectedPesticide.label,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Pesticide Type") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedPesticide) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (selectedPesticide.isBeeSafe) SafeGreen else AlertRed,
                            focusedLabelColor = Honey600
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = expandedPesticide,
                        onDismissRequest = { expandedPesticide = false }
                    ) {
                        PesticideType.values().forEach { type ->
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(if (type.isBeeSafe) "🟢" else "🔴")
                                        Text(type.label)
                                    }
                                },
                                onClick = {
                                    selectedPesticide = type
                                    expandedPesticide = false
                                }
                            )
                        }
                    }
                }

                // Bee-safe indicator
                if (selectedPesticide != PesticideType.UNKNOWN) {
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (selectedPesticide.isBeeSafe) SafeGreen.copy(0.1f) else AlertRed.copy(0.1f)
                        )
                    ) {
                        Text(
                            text = if (selectedPesticide.isBeeSafe)
                                "✅ This pesticide is relatively bee-safe. Still notify beekeepers as a courtesy!"
                            else
                                "🚨 WARNING: This pesticide is highly toxic to bees! Close all hives for at least 4 hours.",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (selectedPesticide.isBeeSafe) SafeGreen else AlertRed,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                // Radius Slider
                Text(
                    "Alert Radius: ${radius}km",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Slider(
                    value = radius.toFloatOrNull() ?: 2f,
                    onValueChange = { radius = String.format("%.1f", it) },
                    valueRange = 0.5f..5f,
                    steps = 9,
                    colors = SliderDefaults.colors(thumbColor = Honey500, activeTrackColor = Honey500)
                )
                Text(
                    "Beekeepers within ${radius}km will receive a notification",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmGray600
                )

                // Duration
                Text(
                    "Duration: ${duration} hours",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("2", "4", "6", "8", "12").forEach { h ->
                        FilterChip(
                            selected = duration == h,
                            onClick = { duration = h },
                            label = { Text("${h}h") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Honey200,
                                selectedLabelColor = Honey800
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = notes, onValueChange = { notes = it },
                    label = { Text("Additional Notes (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Honey500, focusedLabelColor = Honey600)
                )

                state.error?.let {
                    Text("⚠️ $it", color = AlertRed, style = MaterialTheme.typography.bodySmall)
                }

                if (state.isLoading) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Honey500)
                    }
                } else {
                    val lat = latitude.toDoubleOrNull()
                    val lng = longitude.toDoubleOrNull()
                    val isValid = village.isNotBlank() && lat != null && lng != null

                    DangerButton(
                        text = "🚨 Send Spray Alert Now",
                        onClick = {
                            alertVm.sendSprayAlert(
                                lat = lat!!,
                                lng = lng!!,
                                village = village,
                                pesticideType = selectedPesticide,
                                radiusKm = radius.toDoubleOrNull() ?: 2.0,
                                durationHours = duration.toIntOrNull() ?: 4,
                                notes = notes,
                                farmerName = authState.currentUser?.name ?: "Farmer"
                            )
                        },
                        enabled = isValid
                    )
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

