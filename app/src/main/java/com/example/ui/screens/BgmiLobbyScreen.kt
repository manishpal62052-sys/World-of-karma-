package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.GameViewModel
import kotlinx.coroutines.delay

@Composable
fun BgmiLobbyScreen(viewModel: GameViewModel) {
    val teamMembers by viewModel.teamMembers.collectAsState()
    val parents = viewModel.selectedParentCouple
    val currentLevel by viewModel.currentLevel.collectAsState()
    val walletRupees by viewModel.walletRupees.collectAsState()
    val isSPressoCarUnlocked by viewModel.isSPressoCarUnlocked.collectAsState()
    val inventory by viewModel.unlockedInventory.collectAsState()
    val isSpeakerOn by viewModel.isSpeakerOn.collectAsState()
    val divineAnnouncement by viewModel.divineAnnouncement.collectAsState()
    val hasEnergyPack by viewModel.hasEnergyPackBoost.collectAsState()

    // Pre-match 2-minute countdown timer (120 seconds)
    var lobbyCountdownSeconds by remember { mutableStateOf(120) }
    LaunchedEffect(Unit) {
        while (lobbyCountdownSeconds > 0) {
            delay(1000)
            lobbyCountdownSeconds--
        }
    }

    val allReady = teamMembers.all { it.isReady }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF090D16))
                )
            )
    ) {
        // BGMI Lobby Scene Background Canvas (Terrain, Sky, Horizon)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Sky gradient effect
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF1E1B4B), Color(0xFF312E81), Color(0xFF4338CA)),
                    startY = 0f,
                    endY = height * 0.6f
                )
            )
            // Ground / Battleground Terrain
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF064E3B), Color(0xFF022C22)),
                    startY = height * 0.6f,
                    endY = height
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar: Level, Wallet, Speaker, VIP Menu
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { viewModel.openProFeatureMenu() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("💎 VIP Pro Menu", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { viewModel.toggleSpeaker() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSpeakerOn) Color(0xFF10B981) else Color(0xFF64748B)
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(if (isSpeakerOn) "🔊 Speaker ON" else "🔇 Muted", fontSize = 11.sp)
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF8B5CF6).copy(alpha = 0.4f))
                ) {
                    Text(
                        text = "💰 ₹${String.format("%.2f", walletRupees)}",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFFE879F9), fontWeight = FontWeight.Bold)
                    )
                }
            }

            // Divine Voice Announcement Banner
            if (divineAnnouncement != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF7C3AED)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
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

            Spacer(modifier = Modifier.height(16.dp))

            // Pre-match 2-Minute Lobby Countdown Timer & Match Status
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A).copy(alpha = 0.85f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "⚔️ BGMI-STYLE KARMA BATTLEFIELD LOBBY ⚔️",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF38BDF8))
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Pre-Match Countdown: ${lobbyCountdownSeconds / 60}:${String.format("%02d", lobbyCountdownSeconds % 60)}",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, color = Color(0xFFFBBF24))
                    )
                    Text(
                        text = "Parents: ${parents?.femaleName} & ${parents?.maleName} | Level $currentLevel",
                        style = MaterialTheme.typography.bodySmall.copy(color = Color.LightGray)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // BGMI LOBBY CHARACTERS FORMATION DISPLAY (4 Team Members standing together)
            Text(
                text = "Squad Members Standing in Lobby:",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White)
            )
            Spacer(modifier = Modifier.height(12.dp))

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(teamMembers) { member ->
                    Card(
                        modifier = Modifier.width(130.dp).height(160.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (member.isReady) Color(0xFF065F46).copy(alpha = 0.9f) else Color(0xFF1E293B).copy(alpha = 0.9f)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .background(Color(0xFF3B82F6), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "🛡️", fontSize = 24.sp)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = member.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = Color.White),
                                    maxLines = 1
                                )
                                Text(
                                    text = member.role,
                                    style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF38BDF8))
                                )
                            }
                            Button(
                                onClick = { viewModel.toggleTeamMemberReady(member.id) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (member.isReady) Color(0xFF10B981) else Color(0xFF475569)
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Text(if (member.isReady) "Ready ✓" else "Not Ready", fontSize = 10.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Parked S-Presso Car & Inventory display
            if (isSPressoCarUnlocked) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF065F46).copy(alpha = 0.9f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "🚗", fontSize = 28.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Maruti Suzuki S-Presso Car Parked in Lobby",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color.White)
                            )
                            Text(
                                text = "Ready for fast squad transport across the map.",
                                style = MaterialTheme.typography.bodySmall.copy(color = Color.LightGray)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Social Sidebar for Online Friends & Auto Match
            SocialSidebar(viewModel = viewModel)

            Spacer(modifier = Modifier.height(16.dp))

            // Enter Match Button
            Button(
                onClick = { viewModel.enterGameWorld() },
                enabled = allReady,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = if (allReady) "🚀 START MATCH (ENTER)" else "Waiting for all squad members to be Ready...",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
