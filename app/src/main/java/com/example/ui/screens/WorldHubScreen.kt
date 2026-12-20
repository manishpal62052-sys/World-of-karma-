package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.KarmaButton
import com.example.ui.components.KarmaGlassCard
import com.example.ui.theme.*
import com.example.viewmodel.GameScreen
import com.example.viewmodel.GameViewModel
import java.util.Locale

@Composable
fun WorldHubScreen(viewModel: GameViewModel) {
    val family = viewModel.selectedFamily
    val rank by viewModel.rank.collectAsState()
    val wallet by viewModel.wallet.collectAsState()
    val level by viewModel.level.collectAsState()
    val teamMembers by viewModel.teamMembers.collectAsState()
    val preMatchSecondsLeft by viewModel.preMatchSecondsLeft.collectAsState()
    val energyPackSecondsLeft by viewModel.energyPackSecondsLeft.collectAsState()
    val matchStarted by viewModel.matchStarted.collectAsState()
    val inv by viewModel.inventory.collectAsState()
    val vehicleMode by viewModel.activeVehicleMode.collectAsState()
    val isInvisible by viewModel.isInvisibleActive.collectAsState()
    val cloudSyncStatus by viewModel.cloudSyncStatus.collectAsState()
    val cloudOnlinePlayers by viewModel.cloudOnlinePlayers.collectAsState()

    val preMin = preMatchSecondsLeft / 60
    val preSec = preMatchSecondsLeft % 60
    val preMatchFormatted = String.format(Locale.US, "%02d:%02d", preMin, preSec)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .padding(bottom = 86.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        KarmaGlassCard(borderColor = KarmaViolet.copy(alpha = 0.45f)) {
            Text(
                text = "Welcome ${family.femaleName} & ${family.maleName} Family",
                color = KarmaGold,
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Live Cloud Sync, Online Players & Lobby Timers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StatusChip(
                    text = "☁️ $cloudSyncStatus",
                    color = if (cloudSyncStatus == "Cloud Synced") KarmaEmerald else KarmaGold,
                    modifier = Modifier.weight(1f)
                )
                StatusChip(
                    text = "🌐 Online: ${cloudOnlinePlayers.size + 1}",
                    color = KarmaSky,
                    modifier = Modifier.weight(1f)
                )
                StatusChip(
                    text = if (!matchStarted && preMatchSecondsLeft > 0) "⏱️ $preMatchFormatted" else "Match ON",
                    color = if (!matchStarted && preMatchSecondsLeft > 0) KarmaGold else KarmaTextMuted,
                    modifier = Modifier.weight(0.9f)
                )
            }
            if (energyPackSecondsLeft > 0) {
                Spacer(modifier = Modifier.height(6.dp))
                StatusChip(
                    text = "⚡ Energy Pack Active: ${energyPackSecondsLeft}s",
                    color = KarmaEmerald,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Interactive Realistic Village Lobby Scene Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(205.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { viewModel.navigate(GameScreen.VILLAGE_EXPLORATION) }
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_village_lobby),
                    contentDescription = "Realistic Indian village lobby",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.25f),
                                    Color.Black.copy(alpha = 0.15f),
                                    Color.Black.copy(alpha = 0.78f)
                                )
                            )
                        )
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = KarmaEmerald,
                    shadowElevation = 4.dp
                ) {
                    Text(
                        text = "🕹️ TAP TO EXPLORE 3D MAP",
                        color = KarmaMidnight,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🏠 Tumhara Ghar  •  👨 Papa | 👩 Mummy | 🧒 Tum",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "🌳 Village  |  🛣️ Road  |  🏘️ Padosi Ghar",
                        color = KarmaGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Squad (${teamMembers.size}/4): " + teamMembers.joinToString(", ") { it.name.substringBefore(" ") },
                color = Color.White,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StatusChip(
                    text = "Rank: $rank",
                    color = if (rank == "AMETHY") KarmaViolet else if (rank == "GARNET") Color(0xFFFF6B6B) else KarmaTextMuted,
                    modifier = Modifier.weight(1f)
                )
                StatusChip(
                    text = if (wallet >= 50.0) "Car: S-Presso ✅" else "Car: 🔒 ₹50",
                    color = if (wallet >= 50.0) KarmaEmerald else KarmaTextMuted,
                    modifier = Modifier.weight(1f)
                )
                StatusChip(
                    text = if (level >= 6) "Cycle: Ready ✅" else "Cycle: 🔒 Lvl 6",
                    color = if (level >= 6) KarmaEmerald else KarmaTextMuted,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            HubActionRow(
                leftText = "🔊 VOICE",
                leftColor = Color.White,
                leftContent = KarmaMidnight,
                leftTag = "hub_voice_btn",
                onLeft = {
                    val line = "Welcome to the world of karma, play your karma, sorry play your role safe because karma always returns back"
                    viewModel.speak(line)
                    viewModel.showBanner("🔊 $line")
                },
                rightText = "👥 TEAM",
                rightColor = KarmaEmerald,
                rightContent = KarmaMidnight,
                rightTag = "hub_team_btn",
                onRight = { viewModel.navigate(GameScreen.TEAM_EXPLORE) }
            )
            Spacer(modifier = Modifier.height(8.dp))

            HubActionRow(
                leftText = "👫 FRIENDS",
                leftColor = KarmaViolet,
                leftContent = KarmaMidnight,
                leftTag = "hub_friends_btn",
                onLeft = { viewModel.navigate(GameScreen.FRIENDS) },
                rightText = "🎤 VOICE CHAT",
                rightColor = KarmaViolet,
                rightContent = KarmaMidnight,
                rightTag = "hub_voice_chat_btn",
                onRight = { viewModel.navigate(GameScreen.VOICE_CHAT) }
            )
            Spacer(modifier = Modifier.height(8.dp))

            HubActionRow(
                leftText = "🎒 INVENTORY",
                leftColor = KarmaGold,
                leftContent = KarmaMidnight,
                leftTag = "hub_inventory_btn",
                onLeft = { viewModel.navigate(GameScreen.INVENTORY) },
                rightText = "🛍️ PRO STORE",
                rightColor = KarmaGold,
                rightContent = KarmaMidnight,
                rightTag = "hub_store_btn",
                onRight = { viewModel.navigate(GameScreen.PRO_STORE) }
            )
            Spacer(modifier = Modifier.height(8.dp))

            HubActionRow(
                leftText = "⚙️ SETTINGS",
                leftColor = Color.White,
                leftContent = KarmaMidnight,
                leftTag = "hub_settings_btn",
                onLeft = { viewModel.navigate(GameScreen.SETTINGS) },
                rightText = "✅ READY",
                rightColor = KarmaEmerald,
                rightContent = KarmaMidnight,
                rightTag = "hub_ready_btn",
                onRight = { viewModel.navigate(GameScreen.READY_CHECK) }
            )
            Spacer(modifier = Modifier.height(8.dp))

            HubActionRow(
                leftText = "🚗 CAR",
                leftColor = KarmaSky,
                leftContent = KarmaMidnight,
                leftTag = "hub_car_btn",
                onLeft = { viewModel.driveCar() },
                rightText = "🚲 CYCLE",
                rightColor = KarmaSky,
                rightContent = KarmaMidnight,
                rightTag = "hub_cycle_btn",
                onRight = { viewModel.rideCycle() }
            )
            Spacer(modifier = Modifier.height(8.dp))

            val hasHorse = inv.contains("Horse")
            val hasInvisible = inv.contains("Invisible")
            val canPreMatch = !matchStarted && preMatchSecondsLeft > 0
            HubActionRow(
                leftText = when {
                    !hasHorse -> "🐎 HORSE (₹968)"
                    !canPreMatch -> "🐎 LOBBY ONLY"
                    vehicleMode == "HORSE" -> "🐎 RIDING ✅"
                    else -> "🐎 MOUNT HORSE"
                },
                leftColor = if (vehicleMode == "HORSE" && canPreMatch) KarmaEmerald else if (hasHorse && canPreMatch) KarmaViolet else Color(0xFF33254D),
                leftContent = if (hasHorse && canPreMatch) KarmaMidnight else Color.White,
                leftTag = "hub_horse_btn",
                onLeft = { viewModel.toggleHorse() },
                rightText = when {
                    !hasInvisible -> "👻 INVIS (₹2060)"
                    !canPreMatch -> "👻 LOBBY ONLY"
                    isInvisible -> "👻 INVISIBLE ON"
                    else -> "👻 INVISIBLE"
                },
                rightColor = if (isInvisible && canPreMatch) KarmaEmerald else if (hasInvisible && canPreMatch) KarmaViolet else Color(0xFF33254D),
                rightContent = if (hasInvisible && canPreMatch) KarmaMidnight else Color.White,
                rightTag = "hub_invisible_btn",
                onRight = { viewModel.toggleInvisible() }
            )
            Spacer(modifier = Modifier.height(8.dp))

            KarmaButton(
                text = "📋 100 MISSIONS",
                onClick = { viewModel.navigate(GameScreen.ALL_MISSIONS) },
                outlined = true,
                modifier = Modifier.fillMaxWidth(),
                testTag = "hub_missions_btn"
            )
        }
    }
}

@Composable
private fun HubActionRow(
    leftText: String,
    leftColor: Color,
    leftContent: Color,
    leftTag: String,
    onLeft: () -> Unit,
    rightText: String,
    rightColor: Color,
    rightContent: Color,
    rightTag: String,
    onRight: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        KarmaButton(
            text = leftText,
            onClick = onLeft,
            containerColor = leftColor,
            contentColor = leftContent,
            modifier = Modifier.weight(1f),
            testTag = leftTag
        )
        KarmaButton(
            text = rightText,
            onClick = onRight,
            containerColor = rightColor,
            contentColor = rightContent,
            modifier = Modifier.weight(1f),
            testTag = rightTag
        )
    }
}

@Composable
private fun StatusChip(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF120826),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f))
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
        )
    }
}
