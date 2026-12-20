package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.KarmaButton
import com.example.ui.theme.*
import com.example.viewmodel.GameScreen
import com.example.viewmodel.GameViewModel
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun VillageExplorationScreen(viewModel: GameViewModel) {
    val level by viewModel.level.collectAsState()
    val wallet by viewModel.wallet.collectAsState()
    val vehicleMode by viewModel.activeVehicleMode.collectAsState()
    val isRunning by viewModel.isRunning.collectAsState()
    val isInvisible by viewModel.isInvisibleActive.collectAsState()
    val energySeconds by viewModel.energyPackSecondsLeft.collectAsState()
    val preMatchSeconds by viewModel.preMatchSecondsLeft.collectAsState()
    val matchStarted by viewModel.matchStarted.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val teamMembers by viewModel.teamMembers.collectAsState()
    val activeCloth by viewModel.activeCloth.collectAsState()
    val activeFace by viewModel.activeFace.collectAsState()
    val selectedGender by viewModel.selectedGender.collectAsState()
    val family = viewModel.selectedFamily

    // Smooth camera pan, zoom & character movement state
    var playerOffsetX by remember { mutableStateOf(0f) }
    var playerOffsetY by remember { mutableStateOf(0f) }
    var cameraYaw by remember { mutableStateOf(0f) } // -180..180 deg
    var cameraPitch by remember { mutableStateOf(0f) } // -25..25
    var cameraZoom by remember { mutableStateOf(1.32f) } // 1.15..1.8
    var joystick by remember { mutableStateOf(Offset.Zero) }
    var vehicleSpeed by remember { mutableStateOf(0f) } // km/h for Car/Cycle
    var steerAngle by remember { mutableStateOf(0f) } // -1..1
    var isJumping by remember { mutableStateOf(false) }
    var walkBobPhase by remember { mutableStateOf(0f) }
    var stepTick by remember { mutableStateOf(0) }
    var horseGallop by remember { mutableStateOf(false) }

    val controlSens = 0.6f + settings.controlSensitivity * 0.9f
    val cameraSens = 0.5f + settings.cameraSensitivity * 1.1f
    val energyBoost = if (energySeconds > 0) 1.45f else 1.0f

    val speedMultiplier = when (vehicleMode) {
        "CAR" -> 0f // driven by accelerator/brake/reverse
        "CYCLE" -> 0f
        "HORSE" -> if (horseGallop) 10.5f else 6.8f
        else -> (if (isRunning) 6.2f else 3.4f) * energyBoost
    } * controlSens

    val jumpOffset by animateFloatAsState(
        targetValue = if (isJumping) -56f else 0f,
        animationSpec = spring(dampingRatio = 0.48f, stiffness = 420f),
        label = "jump"
    )

    val compassLabel = remember(cameraYaw) {
        val norm = ((cameraYaw % 360f) + 360f) % 360f
        when {
            norm < 45f || norm >= 315f -> "N"
            norm < 135f -> "E"
            norm < 225f -> "S"
            else -> "W"
        }
    }

    // Main movement & footstep SFX loop
    LaunchedEffect(joystick, vehicleMode, speedMultiplier, vehicleSpeed, steerAngle) {
        while (joystick != Offset.Zero || (vehicleMode in listOf("CAR", "CYCLE") && abs(vehicleSpeed) > 0.4f)) {
            if (vehicleMode == "CAR" || vehicleMode == "CYCLE") {
                val rad = Math.toRadians((cameraYaw + steerAngle * 45f).toDouble())
                val factor = (vehicleSpeed / 22f) * controlSens
                playerOffsetX = (playerOffsetX + sin(rad).toFloat() * factor * 2.5f + joystick.x * 3.5f).coerceIn(-210f, 210f)
                playerOffsetY = (playerOffsetY - cos(rad).toFloat() * factor * 1.8f + joystick.y * 2.5f).coerceIn(-110f, 130f)
                walkBobPhase += 0.35f
            } else {
                playerOffsetX = (playerOffsetX + joystick.x * speedMultiplier).coerceIn(-210f, 210f)
                playerOffsetY = (playerOffsetY + joystick.y * speedMultiplier).coerceIn(-110f, 130f)
                walkBobPhase += if (isRunning || horseGallop) 0.52f else 0.30f
                stepTick += 1
                if (stepTick % (if (isRunning || horseGallop) 11 else 18) == 0) {
                    viewModel.playFootstep()
                }
            }
            delay(16)
        }
    }

    LaunchedEffect(isJumping) {
        if (isJumping) {
            delay(270)
            isJumping = false
        }
    }

    val isMoving = joystick != Offset.Zero || (vehicleMode in listOf("CAR", "CYCLE") && abs(vehicleSpeed) > 1f)
    val bobOffset = if (isMoving && !isJumping) sin(walkBobPhase) * (if (isRunning || horseGallop) 6f else 3f) else 0f

    Box(modifier = Modifier.fillMaxSize()) {
        // Panoramic village backdrop with 360° camera look drag & zoom on the right/center scene
        Image(
            painter = painterResource(id = R.drawable.img_village_lobby),
            contentDescription = "Explorable Indian Village",
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(cameraSens) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        cameraYaw = ((cameraYaw + dragAmount.x * 0.25f * cameraSens + 180f) % 360f + 360f) % 360f - 180f
                        cameraPitch = (cameraPitch + dragAmount.y * 0.08f * cameraSens).coerceIn(-25f, 25f)
                    }
                }
                .graphicsLayer {
                    scaleX = cameraZoom
                    scaleY = cameraZoom
                    translationX = (-playerOffsetX * 0.65f - cameraYaw * 1.15f).coerceIn(-220f, 220f)
                    translationY = (-playerOffsetY * 0.4f - cameraPitch * 2.1f).coerceIn(-120f, 120f)
                },
            contentScale = ContentScale.Crop
        )

        // Subtle atmospheric lighting gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.35f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.58f)
                        )
                    )
                )
        )

        // Parallax Anchor: Player's House & Parents
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .offset {
                    IntOffset(
                        (-130 - playerOffsetX * 0.35f - cameraYaw * 0.55f).roundToInt(),
                        (-42 - playerOffsetY * 0.25f - cameraPitch * 0.7f).roundToInt()
                    )
                }
        ) {
            SceneNpcChip(label = "🏠 Tumhara Ghar\n👨 ${family.maleName} | 👩 ${family.femaleName}")
        }

        // Parallax Anchor: Neighbouring House & Rival 4-Member Team
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .offset {
                    IntOffset(
                        (125 - playerOffsetX * 0.35f - cameraYaw * 0.55f).roundToInt(),
                        (-38 - playerOffsetY * 0.25f - cameraPitch * 0.7f).roundToInt()
                    )
                }
        ) {
            SceneNpcChip(label = "🏘️ Padosi Ghar\n👥 Rival Team (4)")
        }

        // Player's 4-member Squad near player house
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .offset {
                    IntOffset(
                        (-95 - playerOffsetX * 0.4f - cameraYaw * 0.55f).roundToInt(),
                        (30 - playerOffsetY * 0.3f - cameraPitch * 0.7f).roundToInt()
                    )
                }
        ) {
            SceneNpcChip(label = "🟢 Squad (${teamMembers.size}/4)")
        }

        // Parked Maruti Suzuki S-Presso car (locked indicator until ₹50)
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .offset {
                    IntOffset(
                        (105 - playerOffsetX * 0.45f - cameraYaw * 0.55f).roundToInt(),
                        (42 - playerOffsetY * 0.35f - cameraPitch * 0.7f).roundToInt()
                    )
                }
        ) {
            SceneNpcChip(
                label = if (wallet >= 50.0) "🚗 S-Presso (Ready)" else "🔒 S-Presso (₹50)",
                borderColor = if (wallet >= 50.0) KarmaEmerald else KarmaGold
            )
        }

        // Player Character / Vehicle Avatar with shadow, bob, dust puff & invisibility
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .offset {
                    IntOffset(
                        x = playerOffsetX.roundToInt(),
                        y = (playerOffsetY + jumpOffset + bobOffset + 62f).roundToInt()
                    )
                }
                .alpha(if (isInvisible) 0.35f else 1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = KarmaDeepPurple.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, KarmaGold)
            ) {
                Text(
                    text = when (vehicleMode) {
                        "CAR" -> "S-Presso • ${abs(vehicleSpeed).toInt()} km/h"
                        "CYCLE" -> "Bicycle • ${abs(vehicleSpeed).toInt()} km/h"
                        "HORSE" -> if (horseGallop) "Horse • Gallop!" else "Horse • Trot"
                        else -> {
                            val state = if (isInvisible) "Invisible" else if (isRunning) "Running" else "LVL $level"
                            "$activeFace • $activeCloth ($state)"
                        }
                    },
                    color = KarmaGold,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Box(contentAlignment = Alignment.BottomCenter) {
                // Ground Shadow
                Box(
                    modifier = Modifier
                        .width(if (isJumping) 36.dp else 50.dp)
                        .height(10.dp)
                        .offset(y = (6 - jumpOffset * 0.15f).dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f))
                )
                // Dust Puff when running/driving
                if (isMoving && (isRunning || horseGallop || vehicleMode in listOf("CAR", "CYCLE"))) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .offset(x = (-22).dp, y = 4.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFD7CCC8).copy(alpha = 0.55f))
                    )
                }
                Surface(
                    modifier = Modifier.size(62.dp),
                    shape = CircleShape,
                    color = when (vehicleMode) {
                        "CAR" -> KarmaCrimson
                        "CYCLE" -> KarmaSky
                        "HORSE" -> Color(0xFF8D6E63)
                        else -> if (energySeconds > 0) KarmaGold else KarmaEmerald
                    },
                    border = BorderStroke(3.dp, Color.White),
                    shadowElevation = 10.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = when (vehicleMode) {
                                "CAR" -> "🚗"
                                "CYCLE" -> "🚲"
                                "HORSE" -> "🐎"
                                else -> if (selectedGender == "Female") "👧" else "🧍"
                            },
                            fontSize = 30.sp
                        )
                    }
                }
            }
        }

        // Top Bar Controls inside Exploration Mode + Compass + Zoom + Minimap Radar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                KarmaButton(
                    text = "⬅️ HUB",
                    onClick = { viewModel.navigate(GameScreen.WORLD_HUB) },
                    containerColor = KarmaDeepPurple.copy(alpha = 0.9f),
                    contentColor = Color.White,
                    testTag = "explore_back_btn"
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = KarmaDeepPurple.copy(alpha = 0.86f),
                    border = BorderStroke(1.dp, KarmaGold.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "🧭 $compassLabel ${cameraYaw.roundToInt()}° • $vehicleMode",
                        color = KarmaGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SmallCircleIconBtn(label = "➕", tag = "explore_zoom_in") {
                        cameraZoom = (cameraZoom + 0.12f).coerceAtMost(1.8f)
                    }
                    SmallCircleIconBtn(label = "➖", tag = "explore_zoom_out") {
                        cameraZoom = (cameraZoom - 0.12f).coerceAtLeast(1.15f)
                    }
                }
            }

            // Minimap Radar Overlay
            Column(horizontalAlignment = Alignment.End) {
                MinimapRadar(
                    playerX = playerOffsetX / 210f,
                    playerY = playerOffsetY / 130f,
                    carUnlocked = wallet >= 50.0
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Drag sky/map to look 360°",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 10.sp
                )
            }
        }

        // Bottom Controls: Joystick + Vehicle / Action Cluster
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            // Draggable Movement Joystick
            Box(
                modifier = Modifier
                    .size(118.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.48f))
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragEnd = { joystick = Offset.Zero },
                            onDragCancel = { joystick = Offset.Zero }
                        ) { change, dragAmount ->
                            change.consume()
                            val nx = (joystick.x + dragAmount.x / 40f).coerceIn(-1f, 1f)
                            val ny = (joystick.y + dragAmount.y / 40f).coerceIn(-1f, 1f)
                            joystick = Offset(nx, ny)
                        }
                    }
                    .testTag("explore_joystick"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (joystick.x * 34f).roundToInt(),
                                y = (joystick.y * 34f).roundToInt()
                            )
                        }
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(KarmaGold.copy(alpha = 0.92f))
                )
            }

            // Right Action Cluster adapts to CAR / CYCLE / HORSE / WALK
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                when (vehicleMode) {
                    "CAR", "CYCLE" -> {
                        val isCar = vehicleMode == "CAR"
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            KarmaButton(
                                text = "⬅️",
                                onClick = { steerAngle = (steerAngle - 0.35f).coerceIn(-1f, 1f) },
                                containerColor = Color(0xFF2B2042),
                                contentColor = Color.White,
                                testTag = "veh_steer_left"
                            )
                            KarmaButton(
                                text = "➡️",
                                onClick = { steerAngle = (steerAngle + 0.35f).coerceIn(-1f, 1f) },
                                containerColor = Color(0xFF2B2042),
                                contentColor = Color.White,
                                testTag = "veh_steer_right"
                            )
                            KarmaButton(
                                text = if (isCar) "📢" else "🔔",
                                onClick = { if (isCar) viewModel.playHorn() else viewModel.playBell() },
                                containerColor = KarmaGold,
                                contentColor = KarmaMidnight,
                                testTag = "veh_horn_btn"
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            KarmaButton(
                                text = "REV",
                                onClick = { vehicleSpeed = (vehicleSpeed - 12f).coerceAtLeast(if (isCar) -24f else -8f) },
                                containerColor = KarmaViolet,
                                contentColor = KarmaMidnight,
                                testTag = "veh_rev_btn"
                            )
                            KarmaButton(
                                text = "BRK",
                                onClick = { vehicleSpeed = 0f; steerAngle = 0f },
                                containerColor = KarmaCrimson,
                                contentColor = Color.White,
                                testTag = "veh_brake_btn"
                            )
                            KarmaButton(
                                text = "GAS",
                                onClick = { vehicleSpeed = (vehicleSpeed + 18f).coerceAtMost(if (isCar) 80f else 32f) },
                                containerColor = KarmaEmerald,
                                contentColor = KarmaMidnight,
                                testTag = "veh_gas_btn"
                            )
                        }
                        KarmaButton(
                            text = "EXIT ${if (isCar) "CAR" else "CYCLE"}",
                            onClick = {
                                vehicleSpeed = 0f
                                steerAngle = 0f
                                viewModel.activeVehicleMode.value = "WALK"
                            },
                            containerColor = Color.White,
                            contentColor = KarmaMidnight,
                            testTag = "veh_exit_btn"
                        )
                    }
                    "HORSE" -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            KarmaButton(
                                text = if (horseGallop) "🏇 GALLOP ON" else "🐎 GALLOP",
                                onClick = { horseGallop = !horseGallop },
                                containerColor = if (horseGallop) KarmaEmerald else KarmaGold,
                                contentColor = KarmaMidnight,
                                testTag = "horse_gallop_btn"
                            )
                            KarmaButton(
                                text = "DISMOUNT",
                                onClick = {
                                    horseGallop = false
                                    viewModel.activeVehicleMode.value = "WALK"
                                },
                                containerColor = KarmaCrimson,
                                contentColor = Color.White,
                                testTag = "horse_dismount_btn"
                            )
                        }
                    }
                    else -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            KarmaButton(
                                text = "🚗 CAR",
                                onClick = { viewModel.driveCar() },
                                containerColor = KarmaSky,
                                contentColor = KarmaMidnight,
                                testTag = "explore_car_btn"
                            )
                            KarmaButton(
                                text = "🚲 CYCLE",
                                onClick = { viewModel.rideCycle() },
                                containerColor = KarmaSky,
                                contentColor = KarmaMidnight,
                                testTag = "explore_cycle_btn"
                            )
                        }
                        if (!matchStarted && preMatchSeconds > 0) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                KarmaButton(
                                    text = "🐎",
                                    onClick = { viewModel.toggleHorse() },
                                    containerColor = KarmaViolet,
                                    contentColor = KarmaMidnight,
                                    testTag = "explore_horse_btn"
                                )
                                KarmaButton(
                                    text = if (isInvisible) "👻 ON" else "👻",
                                    onClick = { viewModel.toggleInvisible() },
                                    containerColor = if (isInvisible) KarmaEmerald else KarmaViolet,
                                    contentColor = KarmaMidnight,
                                    testTag = "explore_invis_btn"
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            KarmaButton(
                                text = "⬆️",
                                onClick = {
                                    isJumping = true
                                    viewModel.triggerJump()
                                },
                                containerColor = Color.White,
                                contentColor = KarmaMidnight,
                                testTag = "explore_jump_btn"
                            )
                            KarmaButton(
                                text = if (isRunning) "🏃 ON" else "🚶 RUN",
                                onClick = { viewModel.toggleRun() },
                                containerColor = if (isRunning) KarmaEmerald else KarmaGold,
                                contentColor = KarmaMidnight,
                                testTag = "explore_run_btn"
                            )
                            KarmaButton(
                                text = "🎯",
                                onClick = { viewModel.navigate(GameScreen.MISSION_GAME) },
                                containerColor = KarmaEmerald,
                                contentColor = KarmaMidnight,
                                testTag = "explore_mission_btn"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SmallCircleIconBtn(label: String, tag: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = KarmaDeepPurple.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, KarmaGold.copy(alpha = 0.5f)),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .testTag(tag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text = label, fontSize = 14.sp)
        }
    }
}

@Composable
private fun MinimapRadar(
    playerX: Float,
    playerY: Float,
    carUnlocked: Boolean
) {
    Surface(
        modifier = Modifier.size(86.dp),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xBB0D041E),
        border = BorderStroke(1.5.dp, KarmaEmerald.copy(alpha = 0.7f))
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            // Road line
            drawLine(Color(0x66FFFFFF), Offset(0f, cy + 8f), Offset(w, cy + 8f), strokeWidth = 4f)
            // Player house (green)
            drawCircle(KarmaEmerald, radius = 6f, center = Offset(w * 0.22f, h * 0.28f))
            // Rival house (orange)
            drawCircle(KarmaGold, radius = 6f, center = Offset(w * 0.78f, h * 0.28f))
            // Car dot
            drawCircle(if (carUnlocked) KarmaSky else KarmaCrimson, radius = 4.5f, center = Offset(w * 0.75f, h * 0.72f))
            // Player dot
            val px = (cx + playerX * (w * 0.4f)).coerceIn(5f, w - 5f)
            val py = (cy + playerY * (h * 0.4f)).coerceIn(5f, h - 5f)
            drawCircle(Color.White, radius = 6.5f, center = Offset(px, py))
            drawCircle(KarmaViolet, radius = 4f, center = Offset(px, py))
        }
    }
}

@Composable
private fun SceneNpcChip(label: String, borderColor: Color = KarmaViolet.copy(alpha = 0.7f)) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.Black.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 13.sp,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
        )
    }
}
