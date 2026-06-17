package com.madhusiri.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.madhusiri.model.BeeTip
import com.madhusiri.model.TipCategory
import com.madhusiri.repository.BeeTipsData
import com.madhusiri.ui.components.MadhuTopBar
import com.madhusiri.ui.theme.*
import androidx.navigation.NavController

@Composable
fun BeeTipsScreen(navController: NavController) {
    var selectedCategory by remember { mutableStateOf<TipCategory?>(null) }

    val filtered = if (selectedCategory == null)
        BeeTipsData.tips
    else
        BeeTipsData.tips.filter { it.category == selectedCategory }

    val safeCount = BeeTipsData.tips.count { it.isSafe }
    val dangerCount = BeeTipsData.tips.count { !it.isSafe }

    Scaffold(
        topBar = {
            MadhuTopBar(
                title = "🌿 Bee-Safe Guide",
                subtitle = "Pesticide & farming tips",
                onBack = { navController.popBackStack() }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Cream100),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header stats
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = SafeGreen.copy(0.12f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("✅", fontSize = 28.sp)
                            Text("$safeCount", style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold, color = SafeGreen)
                            Text("Bee-Safe Tips", style = MaterialTheme.typography.labelSmall, color = SafeGreen)
                        }
                    }
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = AlertRed.copy(0.1f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("⚠️", fontSize = 28.sp)
                            Text("$dangerCount", style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold, color = AlertRed)
                            Text("Warnings", style = MaterialTheme.typography.labelSmall, color = AlertRed)
                        }
                    }
                }
            }

            // Category filter
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Filter by Category", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("All") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Honey200, selectedLabelColor = Honey800
                            )
                        )
                        TipCategory.values().forEach { cat ->
                            val emoji = when (cat) {
                                TipCategory.PESTICIDE -> "🧪"
                                TipCategory.TIMING -> "⏰"
                                TipCategory.HABITAT -> "🌻"
                                TipCategory.GENERAL -> "📚"
                            }
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                                label = { Text("$emoji ${cat.name.take(5)}") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Honey200, selectedLabelColor = Honey800
                                )
                            )
                        }
                    }
                }
            }

            items(filtered) { tip ->
                BeeTipCard(tip = tip)
            }

            // Footer
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Forest100)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("🐝 Why Bees Matter", fontWeight = FontWeight.Bold, color = Forest800,
                            style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Bees pollinate ⅓ of all food crops globally. In India, they contribute to cotton, sunflower, mustard, and fruit production worth thousands of crores annually. One healthy beehive within 500m can increase your crop yield by 20-30%.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Forest700
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun BeeTipCard(tip: BeeTip) {
    val borderColor = if (tip.isSafe) SafeGreen else AlertRed
    val bgColor = if (tip.isSafe) SafeGreen.copy(0.05f) else AlertRed.copy(0.05f)

    val catEmoji = when (tip.category) {
        TipCategory.PESTICIDE -> "🧪"
        TipCategory.TIMING -> "⏰"
        TipCategory.HABITAT -> "🌻"
        TipCategory.GENERAL -> "📚"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(catEmoji, fontSize = 20.sp)
                    Text(
                        tip.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = WarmGray900
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = borderColor.copy(0.15f)
                ) {
                    Text(
                        text = if (tip.isSafe) "✅ Safe" else "⚠️ Avoid",
                        style = MaterialTheme.typography.labelSmall,
                        color = borderColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                tip.description,
                style = MaterialTheme.typography.bodyMedium,
                color = WarmGray700
            )

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = borderColor.copy(0.08f)
            ) {
                Text(
                    text = "${tip.category.name} TIP",
                    style = MaterialTheme.typography.labelSmall,
                    color = borderColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

