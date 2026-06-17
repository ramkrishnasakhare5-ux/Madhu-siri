package com.madhusiri.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import com.google.android.gms.maps.model.*
import com.google.maps.android.compose.*
import com.madhusiri.model.HiveStatus
import com.madhusiri.model.UserRole
import com.madhusiri.navigation.Screen
import com.madhusiri.ui.components.MadhuTopBar
import com.madhusiri.ui.theme.*
import com.madhusiri.viewmodel.AuthViewModel
import com.madhusiri.viewmodel.HiveViewModel
import com.madhusiri.viewmodel.SprayAlertViewModel

@Composable
fun HiveMapScreen(navController: NavController) {
    val hiveVm: HiveViewModel = viewModel()
    val alertVm: SprayAlertViewModel = viewModel()
    val authVm: AuthViewModel = viewModel()

    val hiveState by hiveVm.uiState.collectAsState()
    val alertState by alertVm.uiState.collectAsState()
    val authState by authVm.uiState.collectAsState()

    val isBeekeeper = authState.currentUser?.role == UserRole.BEEKEEPER

    // Default: center of India / Karnataka
    val defaultLatLng = LatLng(15.3173, 75.7139)
    val cameraState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(defaultLatLng, 11f)
    }

    var selectedHiveId by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            MadhuTopBar(
                title = "🗺️ Hive Map",
                subtitle = "${hiveState.allHives.size} hives in your area",
                onBack = { navController.popBackStack() }
            )
        },
        floatingActionButton = {
            if (isBeekeeper) {
                FloatingActionButton(
                    onClick = { navController.navigate(Screen.AddHive.route) },
                    containerColor = Honey500
                ) {
                    Icon(Icons.Filled.Add, "Add Hive", tint = Color.White)
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraState,
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = true,
                    myLocationButtonEnabled = true,
                    compassEnabled = true
                ),
                properties = MapProperties(
                    mapType = MapType.HYBRID
                )
            ) {
                // Hive Markers
                hiveState.allHives.forEach { hive ->
                    val markerColor = when (hive.status) {
                        HiveStatus.HEALTHY       -> BitmapDescriptorFactory.HUE_YELLOW
                        HiveStatus.NEEDS_ATTENTION -> BitmapDescriptorFactory.HUE_ORANGE
                        HiveStatus.CLOSED        -> BitmapDescriptorFactory.HUE_RED
                        HiveStatus.INACTIVE      -> BitmapDescriptorFactory.HUE_CYAN
                    }
                    val pos = LatLng(hive.location.latitude, hive.location.longitude)
                    Marker(
                        state = MarkerState(position = pos),
                        title = "🐝 ${hive.name}",
                        snippet = "${hive.ownerName} • ${hive.colonyCount} colonies • ${hive.status.name}",
                        icon = BitmapDescriptorFactory.defaultMarker(markerColor),
                        onClick = {
                            selectedHiveId = hive.id
                            false
                        }
                    )
                }

                // Spray Alert Circles
                alertState.activeAlerts.forEach { alert ->
                    val center = LatLng(alert.location.latitude, alert.location.longitude)
                    Circle(
                        center = center,
                        radius = alert.radiusKm * 1000,
                        strokeColor = AlertRed,
                        strokeWidth = 3f,
                        fillColor = AlertRed.copy(alpha = 0.15f)
                    )
                    Marker(
                        state = MarkerState(position = center),
                        title = "⚠️ Spray Alert",
                        snippet = "${alert.farmerName} • ${alert.pesticideType.label}",
                        icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)
                    )
                }
            }

            // Legend
            Card(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f))
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Legend", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    LegendItem("🟡", "Healthy Hive")
                    LegendItem("🟠", "Needs Attention")
                    LegendItem("🔴", "Closed / Alert")
                }
            }

            // Selected hive bottom sheet hint
            selectedHiveId?.let { hiveId ->
                val hive = hiveState.allHives.find { it.id == hiveId }
                if (hive != null) {
                    Card(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(16.dp)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("🐝", fontSize = 32.sp)
                            Column(Modifier.weight(1f)) {
                                Text(hive.name, fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium)
                                Text("${hive.ownerName} • ${hive.colonyCount} colonies",
                                    style = MaterialTheme.typography.bodySmall, color = WarmGray600)
                            }
                            if (authState.currentUser?.uid == hive.ownerId || isBeekeeper) {
                                Button(
                                    onClick = { navController.navigate(Screen.HiveDetail.createRoute(hive.id)) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Honey500),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("View", color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendItem(dot: String, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(dot, fontSize = 12.sp)
        Text(label, style = MaterialTheme.typography.bodySmall, color = WarmGray800)
    }
}
