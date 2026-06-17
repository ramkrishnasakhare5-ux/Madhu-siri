package com.madhusiri.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.madhusiri.model.UserRole
import com.madhusiri.navigation.Screen
import com.madhusiri.ui.components.MadhuTopBar
import com.madhusiri.ui.theme.*
import com.madhusiri.viewmodel.AuthViewModel
import com.madhusiri.viewmodel.HiveViewModel
import com.madhusiri.viewmodel.SprayAlertViewModel

@Composable
fun ProfileScreen(navController: NavController) {
    val authVm: AuthViewModel = viewModel()
    val hiveVm: HiveViewModel = viewModel()
    val alertVm: SprayAlertViewModel = viewModel()

    val authState by authVm.uiState.collectAsState()
    val hiveState by hiveVm.uiState.collectAsState()
    val alertState by alertVm.uiState.collectAsState()

    val user = authState.currentUser
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(authState.isLoggedIn) {
        if (!authState.isLoggedIn) {
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    Scaffold(
        topBar = {
            MadhuTopBar(
                title = "My Profile",
                onBack = { navController.popBackStack() }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .background(Cream100),
        ) {
            // Profile Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Honey500, Honey300)))
                    .padding(top = 32.dp, bottom = 48.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Avatar circle
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (user?.role == UserRole.BEEKEEPER) "🐝" else "🌾",
                            fontSize = 40.sp
                        )
                    }
                    Text(
                        text = user?.name ?: "User",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.25f)
                    ) {
                        Text(
                            text = if (user?.role == UserRole.BEEKEEPER) "🐝 Beekeeper" else "🌾 Farmer",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            // Cards overlap
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .offset(y = (-24).dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Stats card
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileStat(
                            emoji = "🐝",
                            value = "${hiveState.myHives.size}",
                            label = "Hives"
                        )
                        VerticalDivider(modifier = Modifier.height(48.dp))
                        ProfileStat(
                            emoji = "🚨",
                            value = "${alertState.allAlerts.count { it.farmerId == user?.uid }}",
                            label = "Alerts Sent"
                        )
                        VerticalDivider(modifier = Modifier.height(48.dp))
                        ProfileStat(
                            emoji = "🏘️",
                            value = hiveState.myHives.firstOrNull()?.village ?: user?.village ?: "-",
                            label = "Village"
                        )
                    }
                }

                // Info Card
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text("Account Details", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        HorizontalDivider(color = Cream200)

                        ProfileInfoRow(icon = "👤", label = "Name", value = user?.name ?: "-")
                        ProfileInfoRow(icon = "📞", label = "Phone", value = user?.phone?.ifBlank { "-" } ?: "-")
                        ProfileInfoRow(icon = "📍", label = "Village", value = user?.village ?: "-")
                        ProfileInfoRow(
                            icon = if (user?.role == UserRole.BEEKEEPER) "🐝" else "🌾",
                            label = "Role",
                            value = user?.role?.name?.lowercase()?.replaceFirstChar { it.uppercase() } ?: "-"
                        )
                    }
                }

                // Quick Actions
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(
                            "Quick Actions",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                        if (user?.role == UserRole.BEEKEEPER) {
                            ProfileAction(icon = Icons.Filled.Home, label = "My Hives") {
                                navController.navigate(Screen.HiveHealth.route)
                            }
                            ProfileAction(icon = Icons.Filled.Add, label = "Add New Hive") {
                                navController.navigate(Screen.AddHive.route)
                            }
                        } else {
                            ProfileAction(icon = Icons.Filled.Warning, label = "Send Spray Alert") {
                                navController.navigate(Screen.SprayAlert.route)
                            }
                            ProfileAction(icon = Icons.Filled.History, label = "Alert History") {
                                navController.navigate(Screen.AlertHistory.route)
                            }
                        }
                        ProfileAction(icon = Icons.Filled.Map, label = "Hive Map") {
                            navController.navigate(Screen.HiveMap.route)
                        }
                        ProfileAction(icon = Icons.Filled.Eco, label = "Bee-Safe Tips") {
                            navController.navigate(Screen.BeeTips.route)
                        }
                    }
                }

                // App Info
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Forest100)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("🐝 Madhu-Siri", fontWeight = FontWeight.Bold, color = Forest800)
                        Text("Version 1.0 • Bee-Farmer Harmony Platform", style = MaterialTheme.typography.bodySmall, color = Forest700, textAlign = TextAlign.Center)
                        Text("Together we protect the pollinators 🌻", style = MaterialTheme.typography.bodySmall, color = Forest600, textAlign = TextAlign.Center)
                    }
                }

                // Logout
                OutlinedButton(
                    onClick = { showLogoutDialog = true },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertRed),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = androidx.compose.ui.graphics.SolidColor(AlertRed)
                    )
                ) {
                    Icon(Icons.Filled.Logout, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Sign Out", fontWeight = FontWeight.SemiBold)
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Sign Out?") },
            text = { Text("You will need to sign in again to access Madhu-Siri.") },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        authVm.logout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlertRed)
                ) { Text("Sign Out") }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ProfileStat(emoji: String, value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(emoji, fontSize = 22.sp)
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Honey700, maxLines = 1)
        Text(label, style = MaterialTheme.typography.labelSmall, color = WarmGray600)
    }
}

@Composable
private fun ProfileInfoRow(icon: String, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(icon, fontSize = 18.sp)
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = WarmGray400)
            Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = WarmGray900)
        }
    }
}

@Composable
private fun ProfileAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = Honey600, modifier = Modifier.size(20.dp))
            Text(label, color = WarmGray800, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Spacer(Modifier.weight(1f))
            Icon(Icons.Filled.ChevronRight, null, tint = WarmGray400, modifier = Modifier.size(18.dp))
        }
    }
}
