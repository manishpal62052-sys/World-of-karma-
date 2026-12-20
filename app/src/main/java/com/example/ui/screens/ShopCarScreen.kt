package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameData
import com.example.viewmodel.GameViewModel

@Composable
fun ShopCarScreen(viewModel: GameViewModel) {
    val walletRupees by viewModel.walletRupees.collectAsState()
    val inventory by viewModel.unlockedInventory.collectAsState()
    val isSPressoCarUnlocked by viewModel.isSPressoCarUnlocked.collectAsState()
    val playerGender = viewModel.playerGender

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1E1B4B), Color(0xFF311042), Color(0xFF0F172A))
                )
            )
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "🎁 INVENTORY & GARAGE 🎁",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE879F9)
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Wallet: ₹${String.format("%.2f", walletRupees)} | Gender: $playerGender",
                style = MaterialTheme.typography.titleMedium.copy(color = Color(0xFF38BDF8))
            )
            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Maruti Suzuki S-Presso Car Status
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSPressoCarUnlocked) Color(0xFF065F46) else Color(0xFF1E293B)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "🚗", fontSize = 36.sp)
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = "Maruti Suzuki S-Presso Car",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                )
                                Text(
                                    text = if (isSPressoCarUnlocked) "Unlocked! Parked in front of your house with your team." else "Unlocked at ₹50 wallet balance (Current: ₹${String.format("%.2f", walletRupees)}).",
                                    style = MaterialTheme.typography.bodySmall.copy(color = Color.LightGray)
                                )
                            }
                        }
                    }
                }

                // Level Milestone Rewards & Unlocked Items
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "🏆 Unlocked Level Rewards:",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                items(GameData.levelRewards.entries.toList()) { entry ->
                    val (transition, reward) = entry
                    val isUnlocked = inventory.contains(reward.rewardName) || (reward.rewardName.contains("Garnet Dress") && inventory.any { it.contains("Garnet Dress") })

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isUnlocked) Color(0xFF047857).copy(alpha = 0.8f) else Color(0xFF1E293B).copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = reward.icon, fontSize = 28.sp)
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${reward.levelTransition}: ${reward.rewardName}",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (isUnlocked) Color.White else Color.Gray
                                    )
                                )
                                Text(
                                    text = reward.description,
                                    style = MaterialTheme.typography.bodySmall.copy(color = if (isUnlocked) Color.LightGray else Color.DarkGray)
                                )
                            }
                            Text(
                                text = if (isUnlocked) "Unlocked ✓" else "Locked",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isUnlocked) Color(0xFF34D399) else Color.Gray
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { viewModel.returnToOutside() },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF64748B)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Return to Outside / Journey", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
