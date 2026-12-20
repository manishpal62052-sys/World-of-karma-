package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.GameViewModel

@Composable
fun TaskScreen(viewModel: GameViewModel) {
    val currentLevel by viewModel.currentLevel.collectAsState()
    val tasks by viewModel.currentTasks.collectAsState()
    val taskIndex by viewModel.currentTaskIndex.collectAsState()
    val walletRupees by viewModel.walletRupees.collectAsState()

    val task = tasks.getOrNull(taskIndex)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0F172A), Color(0xFF1E1B4B), Color(0xFF311042))
                )
            )
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Level $currentLevel | Task ${taskIndex + 1}/10",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF38BDF8)
                    )
                )
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF8B5CF6).copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "💰 Wallet: ₹${String.format("%.2f", walletRupees)}",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE879F9)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (task != null) {
                Card(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B).copy(alpha = 0.95f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp).fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = task.description,
                                style = MaterialTheme.typography.bodyLarge.copy(color = Color.LightGray),
                                fontSize = 18.sp
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            Text(
                                text = "Choose Karma Action:",
                                style = MaterialTheme.typography.titleSmall.copy(color = Color(0xFFFBBF24))
                            )
                        }

                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Bad option (0 rupees, same level)
                            Button(
                                onClick = { viewModel.submitTaskChoice("bad") },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF991B1B)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "1. Bad: ${task.badOption} (₹0, Same Level)",
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                            }

                            // Better option (50 paise = ₹0.50, 2 better = 1 level up)
                            Button(
                                onClick = { viewModel.submitTaskChoice("better") },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "2. Better: ${task.betterOption} (50 paise, 2x = Level Up)",
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                            }

                            // Best option (1 rupee = ₹1.00, 1 best = instant level up)
                            Button(
                                onClick = { viewModel.submitTaskChoice("best") },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "3. Best: ${task.bestOption} (₹1, Instant Level Up!)",
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(
                    onClick = { viewModel.returnToOutside() },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.LightGray)
                ) {
                    Text("← Back / Outside")
                }
                Button(
                    onClick = { viewModel.openShop() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE94560))
                ) {
                    Text("🎁 Inventory & Rewards")
                }
            }
        }
    }
}
