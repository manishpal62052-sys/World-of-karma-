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
fun ExploreMembersScreen(viewModel: GameViewModel) {
    val teamMembers by viewModel.teamMembers.collectAsState()
    val isSpeakerOn by viewModel.isSpeakerOn.collectAsState()
    var exploredCount by remember { mutableStateOf(1) } // Leader is already known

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TEAM RECRUITMENT",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE879F9)
                    )
                )
                // Speaker / Mute Toggle Button
                Button(
                    onClick = { viewModel.toggleSpeaker() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSpeakerOn) Color(0xFF10B981) else Color(0xFF64748B)
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(if (isSpeakerOn) "🔊 Speaker ON" else "🔇 Muted")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Explore and gather your 4 team members to form the ultimate karma squad:",
                style = MaterialTheme.typography.bodyMedium.copy(color = Color.LightGray)
            )
            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(teamMembers) { member ->
                    val isDiscovered = member.id <= exploredCount

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDiscovered) Color(0xFF1E293B).copy(alpha = 0.9f) else Color(0xFF0F172A).copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = if (isDiscovered) member.name else "??? (Undiscovered Member)",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDiscovered) Color(0xFF38BDF8) else Color.Gray
                                        )
                                    )
                                    Text(
                                        text = if (isDiscovered) "Role: ${member.role}" else "Tap 'Explore Member' to recruit",
                                        style = MaterialTheme.typography.bodySmall.copy(color = Color.LightGray)
                                    )
                                }
                                Text(
                                    text = if (isDiscovered) "Profile Active ✓" else "Locked 🔒",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = if (isDiscovered) Color(0xFF34D399) else Color.Gray,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }

                            if (isDiscovered) {
                                Spacer(modifier = Modifier.height(8.dp))
                                HorizontalDivider(color = Color.Gray.copy(alpha = 0.3f))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Bio: Dedicated team member ready for moral choices, tactical support, and protecting the household.",
                                    style = MaterialTheme.typography.bodySmall.copy(color = Color.White)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (isSpeakerOn) "🎙️ Voice channel connected (Talking...)" else "🔇 Voice channel muted",
                                    style = MaterialTheme.typography.bodySmall.copy(color = if (isSpeakerOn) Color(0xFF34D399) else Color.Gray)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (exploredCount < teamMembers.size) {
                Button(
                    onClick = { if (exploredCount < teamMembers.size) exploredCount++ },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("🔍 Explore Next Member (${exploredCount}/${teamMembers.size})", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = { viewModel.finishExploringTeam() },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("✅ Team Formed! Continue Journey", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
