package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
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
import com.example.model.GameData
import com.example.ui.components.KarmaButton
import com.example.ui.components.KarmaGlassCard
import com.example.ui.theme.*
import com.example.viewmodel.GameScreen
import com.example.viewmodel.GameViewModel
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun MissionGameScreen(viewModel: GameViewModel) {
    val level by viewModel.level.collectAsState()
    val task by viewModel.task.collectAsState()
    val wallet by viewModel.wallet.collectAsState()
    val rewardedMissions by viewModel.rewardedMissions.collectAsState()
    val lostChildStep by viewModel.lostChildStep.collectAsState()
    val betterPending by viewModel.betterPending.collectAsState()

    val missionKey = "L${level}_M${task}"
    val isAlreadyRewarded = rewardedMissions.contains(missionKey)
    val missionText = GameData.missionText(level, task)
    val totalMissionNum = (level - 1) * 10 + task

    // Subtle Violet Wallet glow pulse on positive karma reward
    var pulseWallet by remember { mutableStateOf(false) }
    var previousWallet by remember { mutableStateOf(wallet) }
    LaunchedEffect(wallet) {
        if (wallet > previousWallet) {
            pulseWallet = true
            delay(900)
            pulseWallet = false
        }
        previousWallet = wallet
    }
    val walletBorderColor by animateColorAsState(
        targetValue = if (pulseWallet) KarmaEmerald else KarmaGold.copy(alpha = 0.5f),
        label = "walletPulse"
    )

    val sceneResId = when {
        level == 1 && task == 1 -> R.drawable.img_fair_mission
        level == 4 && task == 1 -> R.drawable.img_fair_mission
        task % 2 == 0 -> R.drawable.img_middle_world
        else -> R.drawable.img_village_lobby
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .padding(bottom = 86.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        KarmaGlassCard(borderColor = walletBorderColor) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF120826),
                    border = BorderStroke(1.dp, KarmaGold.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "LEVEL $level  |  MISSION $task/10",
                        color = KarmaGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                if (isAlreadyRewarded) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFF0E3A28),
                        border = BorderStroke(1.dp, KarmaEmerald)
                    ) {
                        Text(
                            text = "ALREADY REWARDED ✅",
                            color = KarmaEmerald,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = missionText,
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Cinematic mission scene banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(14.dp))
            ) {
                Image(
                    painter = painterResource(id = sceneResId),
                    contentDescription = "Mission $task scene",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))
                            )
                        )
                )
                Text(
                    text = if (level == 1 && task == 1) "😭👦 ➡️ 🎡 Mela" else "🎯 Mission $task • ${GameData.levelThemes[level] ?: "Karma"}",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(12.dp)
                )
            }

            // Interactive Step-by-Step Lost Child Sequence for Level 1, Mission 1
            if (level == 1 && task == 1) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF1A1030),
                    border = BorderStroke(1.5.dp, KarmaViolet.copy(alpha = 0.7f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "🎡 Lost Child Story (${lostChildStep + 1}/${GameData.lostChildSteps.size})",
                            color = KarmaGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = GameData.lostChildSteps[lostChildStep.coerceIn(0, GameData.lostChildSteps.lastIndex)],
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (lostChildStep < GameData.lostChildSteps.lastIndex) {
                            Spacer(modifier = Modifier.height(8.dp))
                            KarmaButton(
                                text = "NEXT STORY STEP ➡️",
                                onClick = { viewModel.advanceLostChildStep() },
                                containerColor = KarmaViolet,
                                contentColor = KarmaMidnight,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "lost_child_next_step_btn"
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Mission description & Karma guide box
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color.Black.copy(alpha = 0.4f),
                border = BorderStroke(1.dp, KarmaCardBorder)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Karma Rules (No duplicate rewards):",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("BEST: Sabse helpful (+₹1.00)", color = KarmaEmerald, fontSize = 12.sp)
                    Text("BETTER: Positive (+₹0.50 | 2x = Level +1 • Pending: $betterPending/2)", color = KarmaGold, fontSize = 12.sp)
                    Text("BAD: Galat - Same mission repeat (+₹0)", color = KarmaCrimson, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Progress $task/10  |  Total $totalMissionNum/100  |  Violet ₹${String.format(Locale.US, "%.2f", wallet)}",
                color = if (pulseWallet) KarmaEmerald else KarmaTextMuted,
                fontSize = 12.sp,
                fontWeight = if (pulseWallet) FontWeight.Bold else FontWeight.Normal,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            KarmaButton(
                text = if (isAlreadyRewarded) "✅ BEST (Rewarded)" else "✅ BEST (+₹1)",
                onClick = { viewModel.doKarma("BEST") },
                containerColor = KarmaEmerald,
                contentColor = KarmaMidnight,
                modifier = Modifier.fillMaxWidth(),
                testTag = "karma_best_btn"
            )
            Spacer(modifier = Modifier.height(8.dp))
            KarmaButton(
                text = if (isAlreadyRewarded) "👍 BETTER (Rewarded)" else "👍 BETTER (+₹0.50)",
                onClick = { viewModel.doKarma("BETTER") },
                containerColor = KarmaGold,
                contentColor = KarmaMidnight,
                modifier = Modifier.fillMaxWidth(),
                testTag = "karma_better_btn"
            )
            Spacer(modifier = Modifier.height(8.dp))
            KarmaButton(
                text = "❌ BAD (+₹0) TRY AGAIN",
                onClick = { viewModel.doKarma("BAD") },
                containerColor = KarmaCrimson,
                contentColor = Color.White,
                modifier = Modifier.fillMaxWidth(),
                testTag = "karma_bad_btn"
            )

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KarmaButton(
                    text = "⬅️ BACK",
                    onClick = { viewModel.prevMission() },
                    outlined = true,
                    modifier = Modifier.weight(1f),
                    testTag = "mission_back_btn"
                )
                KarmaButton(
                    text = if (task < 10) "PROCEED ➡️" else "FINISH LEVEL ➡️",
                    onClick = { viewModel.nextMission() },
                    containerColor = Color.White,
                    contentColor = KarmaMidnight,
                    modifier = Modifier.weight(1f),
                    testTag = "mission_proceed_btn"
                )
            }
        }
    }
}

@Composable
fun WorldEndingResultScreen(viewModel: GameViewModel) {
    val ending by viewModel.worldEnding.collectAsState()
    val timer by viewModel.endTimer.collectAsState()
    var walkProgress by remember { mutableStateOf(0f) }
    val reachedHouse = walkProgress >= 0.95f

    val info = ending ?: return
    val bgResId = when (info.type) {
        "HELL" -> R.drawable.img_hell_world
        "MIDDLE" -> R.drawable.img_middle_world
        else -> R.drawable.img_heaven_world
    }
    val accent = when (info.type) {
        "HELL" -> KarmaCrimson
        "MIDDLE" -> KarmaEmerald
        else -> KarmaGold
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = bgResId),
            contentDescription = info.title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.58f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            KarmaGlassCard(borderColor = accent) {
                Text(
                    text = info.title,
                    color = accent,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = info.subtitle,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "\"Welcome to your respective world, to reach your respective house.\"",
                    color = KarmaGold,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF120826),
                    border = BorderStroke(1.5.dp, accent)
                ) {
                    Text(
                        text = if (reachedHouse) "🏠 LEVEL COMPLETE!" else "Match End in $timer sec",
                        color = if (reachedHouse) KarmaEmerald else Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                    )
                }

                // Interactive "Walk to Your House" slider
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (reachedHouse) "Tum apne ghar pahunch gaye! ✅" else "Slide karke apne ghar tak chalo (${(walkProgress * 100).toInt()}%)",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Slider(
                    value = walkProgress,
                    onValueChange = { walkProgress = it },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = info.rewardText,
                    color = KarmaEmerald,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                KarmaButton(
                    text = "NEXT LEVEL ➡️",
                    onClick = { viewModel.nextLevel() },
                    containerColor = KarmaGold,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "ending_next_level_btn"
                )
            }
        }
    }
}

@Composable
fun AllMissionsScreen(viewModel: GameViewModel) {
    var selectedFilterLevel by remember { mutableStateOf(0) }
    val rewardedMissions by viewModel.rewardedMissions.collectAsState()

    val displayed = remember(selectedFilterLevel) {
        GameData.allMissions.mapIndexedNotNull { index, text ->
            val lv = index / 10 + 1
            val tk = index % 10 + 1
            if (selectedFilterLevel == 0 || selectedFilterLevel == lv) {
                Triple(lv, tk, text)
            } else null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .padding(bottom = 86.dp)
    ) {
        KarmaGlassCard(modifier = Modifier.weight(1f)) {
            Text(
                text = "100 MISSIONS",
                color = KarmaGold,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black
            )
            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(11) { lv ->
                    FilterChip(
                        selected = selectedFilterLevel == lv,
                        onClick = { selectedFilterLevel = lv },
                        label = {
                            Text(
                                text = if (lv == 0) "All" else "L$lv",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                itemsIndexed(displayed) { _, (lv, tk, text) ->
                    val done = rewardedMissions.contains("L${lv}_M${tk}")
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { viewModel.openMission(lv, tk) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (done) Color(0xFF102E22) else Color(0xFF1F1634),
                        border = BorderStroke(1.dp, if (done) KarmaEmerald.copy(alpha = 0.55f) else KarmaCardBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "L$lv-M$tk: $text",
                                color = Color.White,
                                fontSize = 12.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = if (done) "DONE ✅" else "PLAY",
                                color = if (done) KarmaEmerald else KarmaGold,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            KarmaButton(
                text = "BACK",
                onClick = { viewModel.navigate(GameScreen.WORLD_HUB) },
                outlined = true,
                modifier = Modifier.fillMaxWidth(),
                testTag = "all_missions_back_btn"
            )
        }
    }
}
