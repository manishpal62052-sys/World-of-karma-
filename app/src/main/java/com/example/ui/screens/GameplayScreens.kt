package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GameData
import com.example.ui.components.AnimatedGameBackdrop
import com.example.ui.components.AnimatedHouseRunTrack
import com.example.ui.components.CoinBurstOverlay
import com.example.ui.components.KarmaButton
import com.example.ui.components.KarmaGlassCard
import com.example.ui.components.LiveMissionMiniArena
import com.example.ui.theme.*
import com.example.viewmodel.GameScreen
import com.example.viewmodel.GameViewModel
import kotlinx.coroutines.delay
import java.util.Locale

private data class MissionSceneMeta(
    val npcEmoji: String,
    val npcLabel: String,
    val dialogue: String,
    val objective: String
)

private fun resolveMissionSceneMeta(
    level: Int,
    task: Int,
    missionText: String,
    lostChildStep: Int
): MissionSceneMeta {
    val lower = missionText.lowercase(Locale.US)
    if (level == 1 && task == 1) {
        return when (lostChildStep) {
            0 -> MissionSceneMeta("😭", "Lost Boy", "Mummy kahan hain?", "Approach crying boy")
            1 -> MissionSceneMeta("👦", "Child", "Mujhe ghar jana hai!", "Comfort the child")
            2 -> MissionSceneMeta("🎡", "Village Fair", "Mela aa gaya!", "Take boy to Fair")
            3 -> MissionSceneMeta("👩", "Mother", "Mera beta mil gaya!", "Reunite with mother")
            else -> MissionSceneMeta("🙏", "Mother", "Thank you so much!", "Choose your Karma")
        }
    }
    return when {
        listOf("dog", "kutte", "kutta", "janwar", "gaay", "pakshi", "chidiya").any { it in lower } ->
            MissionSceneMeta("🐾", "Animal", "Madad chahiye!", "Reach & help safely")
        listOf("budhi", "dadi", "buzurg", "andhe", "bimar").any { it in lower } ->
            MissionSceneMeta("👵", "Elder", "Beta, sahara doge?", "Walk to elder")
        listOf("purse", "bag", "phone", "aadhar", "cycle", "paise").any { it in lower } ->
            MissionSceneMeta("👜", "Lost Item", "Ye kisi ka gir gaya!", "Inspect & return")
        listOf("ped", "safai", "kachra", "park", "nadi", "plastic", "mandir", "clean").any { it in lower } ->
            MissionSceneMeta("🌱", "Clean Spot", "Gaon saaf rakho!", "Reach spot")
        listOf("pani", "nal", "pyau", "tanki", "kuwe", "pump", "flood", "baadh").any { it in lower } ->
            MissionSceneMeta("💧", "Water Spot", "Paani bachana hai!", "Check & act")
        listOf("aag", "taar", "chori", "cheating", "alert").any { it in lower } ->
            MissionSceneMeta("🚨", "Alert!", "Bado ko turant batao!", "Reach safely")
        listOf("padhai", "homework", "school", "tuition", "library", "notes", "kitab").any { it in lower } ->
            MissionSceneMeta("📚", "Student", "Help karoge dost?", "Approach student")
        else -> MissionSceneMeta("🧍", "Villager", "Ek accha kaam karo!", "Reach villager")
    }
}

@Composable
fun MissionGameScreen(viewModel: GameViewModel) {
    val level by viewModel.level.collectAsState()
    val task by viewModel.task.collectAsState()
    val wallet by viewModel.wallet.collectAsState()
    val rewardedMissions by viewModel.rewardedMissions.collectAsState()
    val lostChildStep by viewModel.lostChildStep.collectAsState()
    val betterPending by viewModel.betterPending.collectAsState()
    val selectedGender by viewModel.selectedGender.collectAsState()

    val missionKey = "L${level}_M${task}"
    val isAlreadyRewarded = rewardedMissions.contains(missionKey)
    val missionText = GameData.missionText(level, task)
    val totalMissionNum = (level - 1) * 10 + task
    val playerEmoji = if (selectedGender == "Female") "👧" else "👦"

    var isApproached by remember(level, task) { mutableStateOf(false) }
    var burstToken by remember { mutableStateOf(0) }
    var burstText by remember { mutableStateOf("") }
    var burstPositive by remember { mutableStateOf(true) }

    val sceneMeta = remember(level, task, missionText, lostChildStep) {
        resolveMissionSceneMeta(level, task, missionText, lostChildStep)
    }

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
        targetValue = if (pulseWallet) KarmaEmerald else KarmaGold.copy(alpha = 0.55f),
        label = "walletPulse"
    )

    val sceneResId = when {
        level == 1 && task == 1 -> R.drawable.img_fair_mission
        level == 4 && task == 1 -> R.drawable.img_fair_mission
        task % 2 == 0 -> R.drawable.img_middle_world
        else -> R.drawable.img_village_lobby
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Subtle animated atmospheric background behind the mission HUD
        AnimatedGameBackdrop(
            resId = sceneResId,
            contentDescription = "Mission background atmosphere",
            particleColor = KarmaGold,
            showSunbeams = false,
            showBirds = false,
            overlayAlpha = 0.66f,
            zoomBase = 1.15f,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Compact Top Mission HUD
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xDD120826),
                    border = BorderStroke(1.dp, walletBorderColor)
                ) {
                    Text(
                        text = "LVL $level  •  TASK $task/10  •  #$totalMissionNum/100",
                        color = KarmaGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
                if (isAlreadyRewarded) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xDD0E3A28),
                        border = BorderStroke(1.dp, KarmaEmerald)
                    ) {
                        Text(
                            text = "REWARDED ✅",
                            color = KarmaEmerald,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xDD120826),
                        border = BorderStroke(1.dp, KarmaViolet.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = "₹${String.format(Locale.US, "%.2f", wallet)}",
                            color = KarmaViolet,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Playable Live Mission Arena with Joystick, NPC Beacon, Dialogue & Footsteps!
            LiveMissionMiniArena(
                sceneResId = sceneResId,
                playerEmoji = playerEmoji,
                npcEmoji = sceneMeta.npcEmoji,
                npcLabel = sceneMeta.npcLabel,
                objectiveText = sceneMeta.objective,
                dialogueBubble = sceneMeta.dialogue,
                isApproached = isApproached,
                onReachedTarget = {
                    isApproached = true
                    viewModel.playFootstep()
                },
                onFootstep = { viewModel.playFootstep() }
            )

            Spacer(modifier = Modifier.height(8.dp))

            KarmaGlassCard(borderColor = walletBorderColor) {
                Text(
                    text = missionText,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )

                // Interactive Step-by-Step Lost Child Sequence for Level 1, Mission 1
                if (level == 1 && task == 1) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1A1030),
                        border = BorderStroke(1.5.dp, KarmaViolet.copy(alpha = 0.7f))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "🎡 Lost Child Story (${lostChildStep + 1}/${GameData.lostChildSteps.size})",
                                color = KarmaGold,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = GameData.lostChildSteps[lostChildStep.coerceIn(0, GameData.lostChildSteps.lastIndex)],
                                color = Color.White,
                                fontSize = 12.sp,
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

                Spacer(modifier = Modifier.height(8.dp))

                // Mission decision hint & progress
                Text(
                    text = if (isApproached) {
                        "✅ NPC ke paas pahunch gaye! Ab apna Karma chuno • BETTER Pending: $betterPending/2"
                    } else {
                        "🕹️ Joystick se NPC ke paas jao (ya seedha apna Karma choose karo) • BETTER: $betterPending/2"
                    },
                    color = if (isApproached) KarmaEmerald else KarmaTextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                KarmaButton(
                    text = if (isAlreadyRewarded) "✅ BEST (Rewarded)" else "✅ BEST (+₹1.00 • Level +1)",
                    onClick = {
                        burstPositive = true
                        burstText = if (isAlreadyRewarded) "✅ Already Rewarded" else "🪙 +₹1.00 BEST KARMA!"
                        burstToken++
                        viewModel.doKarma("BEST")
                    },
                    containerColor = KarmaEmerald,
                    contentColor = KarmaMidnight,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "karma_best_btn"
                )
                Spacer(modifier = Modifier.height(8.dp))
                KarmaButton(
                    text = if (isAlreadyRewarded) "👍 BETTER (Rewarded)" else "👍 BETTER (+₹0.50 • 2x = Level +1)",
                    onClick = {
                        burstPositive = true
                        burstText = if (isAlreadyRewarded) "👍 Already Rewarded" else "🪙 +₹0.50 BETTER!"
                        burstToken++
                        viewModel.doKarma("BETTER")
                    },
                    containerColor = KarmaGold,
                    contentColor = KarmaMidnight,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "karma_better_btn"
                )
                Spacer(modifier = Modifier.height(8.dp))
                KarmaButton(
                    text = "❌ BAD (+₹0) TRY AGAIN",
                    onClick = {
                        burstPositive = false
                        burstText = "❌ BAD KARMA — TRY AGAIN"
                        burstToken++
                        viewModel.doKarma("BAD")
                    },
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
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Celebratory rising coin burst popup
        CoinBurstOverlay(
            burstToken = burstToken,
            amountText = burstText,
            isPositive = burstPositive,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

@Composable
fun WorldEndingResultScreen(viewModel: GameViewModel) {
    val ending by viewModel.worldEnding.collectAsState()
    val timer by viewModel.endTimer.collectAsState()
    val selectedGender by viewModel.selectedGender.collectAsState()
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
    val houseEmoji = when (info.type) {
        "HELL" -> "🏰"
        "MIDDLE" -> "🏠"
        else -> "🏛️"
    }
    val playerEmoji = if (selectedGender == "Female") "👧" else "👦"

    Box(modifier = Modifier.fillMaxSize()) {
        // Living animated Heaven / Middle / Hell world backdrop with drifting particles & motion
        AnimatedGameBackdrop(
            resId = bgResId,
            contentDescription = info.title,
            particleColor = accent,
            showSunbeams = info.type != "HELL",
            showBirds = info.type == "HEAVEN",
            overlayAlpha = 0.42f,
            zoomBase = 1.15f,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(18.dp)
                .navigationBarsPadding(),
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

                Spacer(modifier = Modifier.height(14.dp))

                // Interactive animated run-to-house track
                AnimatedHouseRunTrack(
                    progress = walkProgress,
                    accent = accent,
                    houseEmoji = houseEmoji,
                    playerEmoji = playerEmoji,
                    onRunStep = {
                        if (!reachedHouse) {
                            walkProgress = (walkProgress + 0.2f).coerceAtMost(1f)
                            viewModel.playFootstep()
                        }
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))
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
