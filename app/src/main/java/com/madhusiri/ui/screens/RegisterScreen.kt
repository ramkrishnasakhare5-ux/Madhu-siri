package com.madhusiri.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.madhusiri.model.UserRole
import com.madhusiri.navigation.Screen
import com.madhusiri.ui.components.HoneyButton
import com.madhusiri.ui.components.MadhuTextField
import com.madhusiri.ui.components.MadhuTopBar
import com.madhusiri.ui.theme.*
import com.madhusiri.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(navController: NavController) {
    val vm: AuthViewModel = viewModel()
    val state by vm.uiState.collectAsState()

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(UserRole.FARMER) }

    LaunchedEffect(state.isLoggedIn) {
        if (state.isLoggedIn) {
            navController.navigate(Screen.Home.route) {
                popUpTo(Screen.Register.route) { inclusive = true }
            }
        }
    }

    Scaffold(
        topBar = {
            MadhuTopBar(
                title = "Create Account",
                subtitle = "Join the Bee-Farmer community",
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
            // Role Selection
            Text(
                "I am a...",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RoleCard(
                    emoji = "🌾",
                    title = "Farmer",
                    subtitle = "I spray pesticides",
                    selected = role == UserRole.FARMER,
                    onClick = { role = UserRole.FARMER },
                    modifier = Modifier.weight(1f)
                )
                RoleCard(
                    emoji = "🐝",
                    title = "Beekeeper",
                    subtitle = "I manage hives",
                    selected = role == UserRole.BEEKEEPER,
                    onClick = { role = UserRole.BEEKEEPER },
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = Cream200)

            MadhuTextField(
                value = name,
                onValueChange = { name = it },
                label = "Full Name",
                leadingIcon = { Icon(Icons.Filled.Person, null, tint = Honey500) }
            )

            MadhuTextField(
                value = phone,
                onValueChange = { phone = it },
                label = "Phone Number",
                leadingIcon = { Icon(Icons.Filled.Phone, null, tint = Honey500) }
            )

            MadhuTextField(
                value = village,
                onValueChange = { village = it },
                label = "Village / Town",
                leadingIcon = { Icon(Icons.Filled.LocationOn, null, tint = Honey500) }
            )

            MadhuTextField(
                value = email,
                onValueChange = { email = it },
                label = "Email Address",
                leadingIcon = { Icon(Icons.Filled.Email, null, tint = Honey500) }
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Lock, null, tint = Honey500) },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Honey500,
                    focusedLabelColor = Honey600,
                    cursorColor = Honey500
                )
            )

            state.error?.let {
                Card(
                    colors = CardDefaults.cardColors(containerColor = AlertRed.copy(alpha = 0.1f)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "⚠️ $it",
                        color = AlertRed,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (state.isLoading) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Honey500)
                }
            } else {
                HoneyButton(
                    text = "Register as ${if (role == UserRole.FARMER) "Farmer 🌾" else "Beekeeper 🐝"}",
                    onClick = {
                        vm.register(email, password, name, phone, role, village)
                    },
                    enabled = name.isNotBlank() && email.isNotBlank() &&
                            password.isNotBlank() && village.isNotBlank()
                )
            }

            TextButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Already registered? Sign In", color = Honey700)
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun RoleCard(
    emoji: String,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (selected) Honey100 else Color.White
    val borderColor = if (selected) Honey500 else WarmGray400.copy(alpha = 0.3f)

    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = CardDefaults.outlinedCardBorder().copy(
            width = if (selected) 2.dp else 1.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(emoji, fontSize = 32.sp)
            Text(title, fontWeight = FontWeight.Bold, color = if (selected) Honey700 else WarmGray900)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = WarmGray600)
        }
    }
}
