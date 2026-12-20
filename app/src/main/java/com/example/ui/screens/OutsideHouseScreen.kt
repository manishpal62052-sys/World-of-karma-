package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.GameViewModel

@Composable
fun OutsideHouseScreen(viewModel: GameViewModel) {
    val teamMembers by viewModel.teamMembers.collectAsState()
    val parents = viewModel.selectedParentCouple
    val currentLevel by viewModel.currentLevel.collectAsState()
    val walletRupees by viewModel.walletRupees.collectAsState()
    val isSPressoCarUnlocked by viewModel.isSPressoCarUnlocked.collectAsState()
    val inventory by viewModel.unlockedInventory.collectAsState()
    val divineAnnouncement by viewModel.divineAnnouncement.collectAsState()
    val hasEnergyPack by viewModel.hasEnergyPackBoost.collectAsState()

    // Pro Feature active states in pre-match lobby
    val hasDog by viewModel.hasDogCompanion.collectAsState()
    val voiceActive by viewModel.voiceChangerActive.collectAsState()
    val ridingHorse by viewModel.isRidingHorse.collectAsState()
    val invisibleActive by viewModel.isInvisibleTeleportActive.collectAsState()

    val allReady = teamMembers.all { it.isReady }
    var showWaitDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF334155))
                )
            )
            .padding(10.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Divine Voice Announcement Banner
            if (divineAnnouncement != null) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF7C3AED)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "✨ CELESTIAL VOICE FROM ABOVE ✨",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFFFDE047))
                        )
                        Text(
                            text = divineAnnouncement!!,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            ),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            // Social sidebar component for online players & auto-match
            SocialSidebar(viewModel = viewModel)

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Level $currentLevel: Lobby" + if (hasEnergyPack) " ⚡" else "",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF38BDF8)
                    )
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = { viewModel.openProFeatureMenu() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("💎 VIP Pro Menu", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF8B5CF6).copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = "💰 ₹${String.format("%.2f", walletRupees)}",
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFE879F9), fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Pre-match active pro features (Dog, Horse, Teleport, Voice changer)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (hasDog) {
                    AssistChip(onClick = {}, label = { Text("🐕 Dog Active", fontSize = 10.sp) })
                }
                if (voiceActive) {
                    AssistChip(onClick = {}, label = { Text("🎙️ Cross-Voice", fontSize = 10.sp) })
                }
                if (ridingHorse) {
                    AssistChip(onClick = {}, label = { Text("🐎 Horse Ready", fontSize = 10.sp) })
                }
                if (invisibleActive) {
                    AssistChip(onClick = {}, label = { Text("👻 Teleport Ready", fontSize = 10.sp) })
                }
            }

            if (isSPressoCarUnlocked) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF065F46)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "🚗", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Maruti Suzuki S-Presso Parked in Front!",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = Color.White)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
            }

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(teamMembers) { member ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (member.isReady) Color(0xFF065F46) else Color(0xFF1E293B)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${member.name} (${member.role})",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = Color.White)
                            )
                            Button(
                                onClick = { viewModel.toggleTeamMemberReady(member.id) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (member.isReady) Color(0xFF10B981) else Color(0xFF64748B)
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(if (member.isReady) "Ready ✓" else "Set Ready", fontSize = 10.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { showWaitDialog = true },
                    modifier = Modifier.weight(1f).height(38.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Wait", fontSize = 13.sp)
                }

                Button(
                    onClick = { viewModel.enterGameWorld() },
                    enabled = allReady,
                    modifier = Modifier.weight(1f).height(38.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Enter Match", fontSize = 13.sp)
                }
            }
        }
    }

    if (showWaitDialog) {
        AlertDialog(
            onDismissRequest = { showWaitDialog = false },
            title = { Text("Waiting in Lobby...") },
            text = { Text("You are waiting in the 2-minute pre-match lobby. Use your horse, teleport, or social options freely.") },
            confirmButton = {
                Button(onClick = { showWaitDialog = false }) { Text("Resume") }
            }
        )
    }
}
