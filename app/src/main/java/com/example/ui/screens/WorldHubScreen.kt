package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.AnimatedGameBackdrop
import com.example.ui.components.LobbySquadPedestalSlot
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
    val task by viewModel.task.collectAsState()
    val teamMembers by viewModel.teamMembers.collectAsState()
    val preMatchSecondsLeft by viewModel.preMatchSecondsLeft.collectAsState()
    val energyPackSecondsLeft by viewModel.energyPackSecondsLeft.collectAsState()
    val matchStarted by viewModel.matchStarted.collectAsState()
    val inv by viewModel.inventory.collectAsState()
    val vehicleMode by viewModel.activeVehicleMode.collectAsState()
    val isInvisible by viewModel.isInvisibleActive.collectAsState()
    val selectedGender by viewModel.selectedGender.collectAsState()
    val cloudSyncStatus by viewModel.cloudSyncStatus.collectAsState()
    val cloudOnlinePlayers by viewModel.cloudOnlinePlayers.collectAsState()

    val preMin = preMatchSecondsLeft / 60
    val preSec = preMatchSecondsLeft % 60
    val preMatchFormatted = String.format(Locale.US, "%02d:%02d", preMin, preSec)

    val hasHorse = inv.contains("Horse")
    val hasInvisible = inv.contains("Invisible")
    val canPreMatch = !matchStarted && preMatchSecondsLeft > 0
    val playerAvatar = if (selectedGender == "Female") "👧" else "👦"
    val rankColor = when (rank) {
        "AMETHY" -> KarmaViolet
        "GARNET" -> KarmaCrimson
        else -> KarmaGold
    }

    val pulse = rememberInfiniteTransition(label = "lobby_start_glow")
    val startGlow by pulse.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "startGlow"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-screen animated living village lobby backdrop (Ken-Burns pan/zoom + birds + sunbeams + particles)
        AnimatedGameBackdrop(
            resId = R.drawable.img_village_lobby,
            contentDescription = "Live animated World of Karma village lobby",
            particleColor = KarmaGold,
            showSunbeams = true,
            showBirds = true,
            overlayAlpha = 0.22f,
            zoomBase = 1.14f,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle dark lower edge for crisp bottom controls
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, KarmaMidnight.copy(alpha = 0.88f))
                    )
                )
        )

        // TOP OVERLAY: Compact BGMI-style Lobby Header + Live Status Pills
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xCC120826),
                    border = BorderStroke(1.2.dp, rankColor.copy(alpha = 0.8f)),
                    modifier = Modifier.clickable { viewModel.navigate(GameScreen.INVENTORY) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = playerAvatar, fontSize = 18.sp)
                        Column {
                            Text(
                                text = "${family.femaleName} & ${family.maleName}",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$rank  •  ☁️ $cloudSyncStatus",
                                color = rankColor,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Voice announcement speaker button (top-right)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LobbyStatusBadge(
                        text = "🌐 ${cloudOnlinePlayers.size + 1}",
                        accent = KarmaSky
                    )
                    LobbyStatusBadge(
                        text = if (canPreMatch) "⏱️ $preMatchFormatted" else "LIVE",
                        accent = if (canPreMatch) KarmaGold else KarmaEmerald
                    )
                    Surface(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable {
                                val line = "Welcome to the world of karma, play your karma, sorry play your role safe because karma always returns back"
                                viewModel.speak(line)
                                viewModel.showBanner("🔊 $line")
                            }
                            .testTag("hub_voice_btn"),
                        shape = CircleShape,
                        color = Color(0xCC120826),
                        border = BorderStroke(1.2.dp, KarmaGold.copy(alpha = 0.8f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = "🔊", fontSize = 18.sp)
                        }
                    }
                }
            }

            if (energyPackSecondsLeft > 0) {
                Spacer(modifier = Modifier.height(6.dp))
                LobbyStatusBadge(
                    text = "⚡ Energy Pack Active: ${energyPackSecondsLeft}s",
                    accent = KarmaEmerald
                )
            }
        }

        // RIGHT-SIDE FLOATING GAME ICON DOCK (BGMI Lobby Style)
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LobbySideIconButton(
                emoji = "👥",
                label = "TEAM",
                accent = KarmaEmerald,
                tag = "hub_team_btn",
                onClick = { viewModel.navigate(GameScreen.TEAM_EXPLORE) }
            )
            LobbySideIconButton(
                emoji = "👫",
                label = "FRIENDS",
                accent = KarmaViolet,
                tag = "hub_friends_btn",
                onClick = { viewModel.navigate(GameScreen.FRIENDS) }
            )
            LobbySideIconButton(
                emoji = "🎤",
                label = "MIC",
                accent = KarmaSky,
                tag = "hub_voice_chat_btn",
                onClick = { viewModel.navigate(GameScreen.VOICE_CHAT) }
            )
            LobbySideIconButton(
                emoji = "🎒",
                label = "BAG",
                accent = KarmaGold,
                tag = "hub_inventory_btn",
                onClick = { viewModel.navigate(GameScreen.INVENTORY) }
            )
            LobbySideIconButton(
                emoji = "🛍️",
                label = "SHOP",
                accent = KarmaGold,
                tag = "hub_store_btn",
                onClick = { viewModel.navigate(GameScreen.PRO_STORE) }
            )
            LobbySideIconButton(
                emoji = "⚙️",
                label = "SET",
                accent = Color.White,
                tag = "hub_settings_btn",
                onClick = { viewModel.navigate(GameScreen.SETTINGS) }
            )
        }

        // CENTER STAGE: 4 Standing BGMI-Style Squad Member Pedestals
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(end = 56.dp, top = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Subtle courtyard tag
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xAA0C041A),
                border = BorderStroke(1.dp, KarmaEmerald.copy(alpha = 0.6f)),
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { viewModel.navigate(GameScreen.VILLAGE_EXPLORATION) }
            ) {
                Text(
                    text = "🏠 Village Courtyard • Tap to Roam Free 🕹️",
                    color = KarmaEmerald,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                for (slotIdx in 0..3) {
                    val member = teamMembers.getOrNull(slotIdx)
                    val isLeader = slotIdx == 0
                    val avatar = when {
                        isLeader -> playerAvatar
                        slotIdx == 1 -> "🧑"
                        slotIdx == 2 -> "👩"
                        else -> "👨"
                    }
                    LobbySquadPedestalSlot(
                        name = member?.name ?: "Invite",
                        role = member?.role ?: "Slot ${slotIdx + 1}",
                        avatarEmoji = avatar,
                        rank = if (isLeader) rank else "SQUAD",
                        isLeader = isLeader,
                        isOccupied = member != null,
                        isReady = member?.isReady == true,
                        isOnline = member?.isOnline == true,
                        isMuted = member?.isMuted == true,
                        isInvisible = isLeader && isInvisible,
                        slotIndex = slotIdx,
                        onClick = {
                            if (isLeader) viewModel.navigate(GameScreen.INVENTORY)
                            else viewModel.navigate(GameScreen.TEAM_EXPLORE)
                        },
                        modifier = Modifier.width(if (isLeader) 78.dp else 68.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quick "Explore Your Member" / Ready pill right under the squad
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xCC120826),
                border = BorderStroke(1.dp, KarmaGold.copy(alpha = 0.55f)),
                modifier = Modifier
                    .heightIn(min = 38.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { viewModel.navigate(GameScreen.TEAM_EXPLORE) }
            ) {
                Text(
                    text = "EXPLORE YOUR MEMBER (${teamMembers.size}/4)  •  AUTO MATCH ⚡",
                    color = KarmaGold,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                )
            }
        }

        // BOTTOM GAME DOCK: START / READY button + Garage Strip (Car / Cycle / Horse / Invis) + 100 Missions
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Compact Garage Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GaragePill(
                    text = if (wallet >= 50.0) "🚗 S-Presso" else "🔒 ₹50",
                    active = vehicleMode == "CAR",
                    unlocked = wallet >= 50.0,
                    tag = "hub_car_btn",
                    onClick = { viewModel.driveCar() },
                    modifier = Modifier.weight(1f)
                )
                GaragePill(
                    text = if (level >= 6) "🚲 Cycle" else "🔒 Lvl 6",
                    active = vehicleMode == "CYCLE",
                    unlocked = level >= 6,
                    tag = "hub_cycle_btn",
                    onClick = { viewModel.rideCycle() },
                    modifier = Modifier.weight(1f)
                )
                GaragePill(
                    text = if (hasHorse && canPreMatch) "🐎 Horse" else "🐎 ₹968",
                    active = vehicleMode == "HORSE" && canPreMatch,
                    unlocked = hasHorse && canPreMatch,
                    tag = "hub_horse_btn",
                    onClick = { viewModel.toggleHorse() },
                    modifier = Modifier.weight(1f)
                )
                GaragePill(
                    text = if (hasInvisible && canPreMatch) (if (isInvisible) "👻 ON" else "👻 Invis") else "👻 ₹2060",
                    active = isInvisible && canPreMatch,
                    unlocked = hasInvisible && canPreMatch,
                    tag = "hub_invisible_btn",
                    onClick = { viewModel.toggleInvisible() },
                    modifier = Modifier.weight(1f)
                )
            }

            // BGMI-style Bottom Launch Bar: Big START / READY button + 100 MISSIONS + ROAM
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Big Golden/Emerald START MATCH button
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = KarmaGold.copy(alpha = startGlow),
                    shadowElevation = 10.dp,
                    border = BorderStroke(2.dp, Color.White.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .weight(1.4f)
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { viewModel.navigate(GameScreen.READY_CHECK) }
                        .testTag("hub_ready_btn")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "▶  READY TO ENTER",
                            color = KarmaMidnight,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.6.sp
                        )
                        Text(
                            text = "LEVEL $level  •  MISSION $task/10  •  SQUAD",
                            color = Color(0xFF2B1B00),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                // Quick 100 Missions selector
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xDD170B2F),
                    border = BorderStroke(1.5.dp, KarmaViolet.copy(alpha = 0.8f)),
                    modifier = Modifier
                        .weight(0.85f)
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { viewModel.navigate(GameScreen.ALL_MISSIONS) }
                        .testTag("hub_missions_btn")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(text = "📋 100", color = KarmaViolet, fontSize = 13.sp, fontWeight = FontWeight.Black)
                        Text(text = "MISSIONS", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Free-Roam Map button
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xDD0B2E22),
                    border = BorderStroke(1.5.dp, KarmaEmerald.copy(alpha = 0.9f)),
                    modifier = Modifier
                        .weight(0.8f)
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { viewModel.navigate(GameScreen.VILLAGE_EXPLORATION) }
                        .testTag("hub_explore_map_btn")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(text = "🕹️ MAP", color = KarmaEmerald, fontSize = 13.sp, fontWeight = FontWeight.Black)
                        Text(text = "PLAY", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun LobbySideIconButton(
    emoji: String,
    label: String,
    accent: Color,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(width = 50.dp, height = 50.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(12.dp),
        color = Color(0xC6120826),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.7f)),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = emoji, fontSize = 16.sp)
            Text(
                text = label,
                color = accent,
                fontSize = 8.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun GaragePill(
    text: String,
    active: Boolean,
    unlocked: Boolean,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(12.dp),
        color = when {
            active -> KarmaEmerald
            unlocked -> Color(0xCC12283B)
            else -> Color(0xBB160B29)
        },
        border = BorderStroke(
            width = 1.dp,
            color = when {
                active -> Color.White
                unlocked -> KarmaSky.copy(alpha = 0.7f)
                else -> KarmaCardBorder
            }
        )
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
            Text(
                text = text,
                color = if (active) KarmaMidnight else Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun LobbyStatusBadge(
    text: String,
    accent: Color
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xCC120826),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.7f)),
        modifier = Modifier.heightIn(min = 36.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
            Text(
                text = text,
                color = accent,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
        }
    }
}
