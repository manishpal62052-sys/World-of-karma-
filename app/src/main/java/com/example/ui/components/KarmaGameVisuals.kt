package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun AnimatedGameBackdrop(
    @DrawableRes resId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    particleColor: Color = KarmaGold,
    showSunbeams: Boolean = true,
    showBirds: Boolean = true,
    overlayAlpha: Float = 0.35f,
    zoomBase: Float = 1.12f
) {
    val transition = rememberInfiniteTransition(label = "living_backdrop")
    val panX by transition.animateFloat(
        initialValue = -22f,
        targetValue = 22f,
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "panX"
    )
    val panY by transition.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(18000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "panY"
    )
    val zoomPulse by transition.animateFloat(
        initialValue = zoomBase,
        targetValue = zoomBase + 0.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(16000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "zoomPulse"
    )
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particlePhase"
    )

    Box(modifier = modifier) {
        Image(
            painter = painterResource(id = resId),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = zoomPulse
                    scaleY = zoomPulse
                    translationX = panX
                    translationY = panY
                }
        )

        // Cinematic atmospheric shading
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = (overlayAlpha + 0.14f).coerceAtMost(0.85f)),
                            Color.Black.copy(alpha = (overlayAlpha * 0.45f).coerceAtLeast(0.08f)),
                            KarmaMidnight.copy(alpha = (overlayAlpha + 0.46f).coerceAtMost(0.95f))
                        )
                    )
                )
        )

        // Live animated sunbeams, drifting dust/fireflies, and distant soaring birds
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            if (showSunbeams) {
                for (i in 0..2) {
                    val drift = sin((phase * 2 * PI + i * 1.4)).toFloat() * w * 0.04f
                    val startX = w * (0.15f + i * 0.30f) + drift
                    val beamWidth = w * 0.14f
                    val path = Path().apply {
                        moveTo(startX, 0f)
                        lineTo(startX + beamWidth, 0f)
                        lineTo(startX + beamWidth * 1.85f - w * 0.18f, h * 0.78f)
                        lineTo(startX - w * 0.22f, h * 0.78f)
                        close()
                    }
                    drawPath(
                        path = path,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                particleColor.copy(alpha = 0.09f),
                                Color.Transparent
                            )
                        )
                    )
                }
            }

            if (showBirds) {
                for (b in 0..2) {
                    val bx = ((phase + b * 0.34f) % 1f) * (w + 120f) - 60f
                    val by = h * (0.14f + b * 0.06f) + sin(phase * 12.0 + b).toFloat() * 8f
                    val flap = sin(phase * 40.0 + b * 2.1).toFloat() * 6f
                    val birdPath = Path().apply {
                        moveTo(bx - 12f, by + flap)
                        quadraticTo(bx - 5f, by - 6f, bx, by)
                        quadraticTo(bx + 5f, by - 6f, bx + 12f, by + flap)
                    }
                    drawPath(
                        path = birdPath,
                        color = Color.White.copy(alpha = 0.45f),
                        style = Stroke(width = 2.2f, cap = StrokeCap.Round)
                    )
                }
            }

            // Floating fireflies / golden dust particles
            for (p in 0 until 20) {
                val seed = p * 37.3
                val px = (((seed * 19.7) % 100.0).toFloat() / 100f) * w +
                    sin(phase * 2 * PI + p).toFloat() * 20f
                val py = h - (((phase + (p / 20f)) % 1f) * (h * 0.85f)) - h * 0.05f
                val twinkle = 0.25f + 0.55f * abs(sin(phase * 4 * PI + p * 0.9).toFloat())
                val radius = 2.2f + (p % 4) * 1.1f
                drawCircle(
                    color = particleColor.copy(alpha = twinkle),
                    radius = radius,
                    center = Offset(px.coerceIn(0f, w), py.coerceIn(0f, h))
                )
            }
        }
    }
}

@Composable
fun LobbySquadPedestalSlot(
    name: String,
    role: String,
    avatarEmoji: String,
    rank: String,
    isLeader: Boolean,
    isOccupied: Boolean,
    isReady: Boolean,
    isOnline: Boolean,
    isMuted: Boolean,
    isInvisible: Boolean = false,
    slotIndex: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "avatar_idle_$slotIndex")
    val breathOffset by transition.animateFloat(
        initialValue = 0f,
        targetValue = if (isLeader) -7f else -5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600 + slotIndex * 220, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath"
    )
    val haloAlpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400 + slotIndex * 180, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "halo"
    )

    val ringColor = when {
        !isOccupied -> Color.White.copy(alpha = 0.35f)
        rank == "AMETHY" -> KarmaViolet
        rank == "GARNET" -> KarmaCrimson
        isReady -> KarmaEmerald
        isLeader -> KarmaGold
        else -> KarmaSky
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .testTag("lobby_squad_slot_$slotIndex"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Floating status pill above head
        if (isOccupied) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = when {
                    isReady -> KarmaEmerald.copy(alpha = 0.92f)
                    isLeader -> KarmaGold.copy(alpha = 0.92f)
                    else -> Color(0xCC120826)
                },
                border = BorderStroke(1.dp, ringColor.copy(alpha = 0.8f))
            ) {
                Text(
                    text = when {
                        isReady -> "READY"
                        isLeader -> "HOST"
                        else -> if (isMuted) "MUTED" else "ONLINE"
                    },
                    color = if (isReady || isLeader) KarmaMidnight else Color.White,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        } else {
            Spacer(modifier = Modifier.height(16.dp))
        }

        Spacer(modifier = Modifier.height(3.dp))

        // Standing character avatar + glowing pedestal ring
        Box(
            modifier = Modifier
                .width(if (isLeader) 78.dp else 66.dp)
                .height(if (isLeader) 98.dp else 86.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            // Pedestal ellipse glow
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp)
                    .align(Alignment.BottomCenter)
            ) {
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ringColor.copy(alpha = haloAlpha * 0.65f),
                            ringColor.copy(alpha = 0.08f)
                        )
                    ),
                    topLeft = Offset(4f, 4f),
                    size = androidx.compose.ui.geometry.Size(size.width - 8f, size.height - 8f)
                )
                drawOval(
                    color = ringColor.copy(alpha = if (isOccupied) haloAlpha else 0.45f),
                    topLeft = Offset(4f, 4f),
                    size = androidx.compose.ui.geometry.Size(size.width - 8f, size.height - 8f),
                    style = Stroke(width = if (isLeader) 3.5f else 2.5f)
                )
            }

            if (isOccupied) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset { IntOffset(0, (breathOffset - 12f).roundToInt()) }
                        .alpha(if (isInvisible) 0.35f else 1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Character bust silhouette bubble
                    Surface(
                        modifier = Modifier.size(if (isLeader) 54.dp else 44.dp),
                        shape = CircleShape,
                        color = Color(0xDD1A0E30),
                        border = BorderStroke(
                            width = if (isLeader) 2.5.dp else 2.dp,
                            color = ringColor
                        ),
                        shadowElevation = 6.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = avatarEmoji,
                                fontSize = if (isLeader) 28.sp else 22.sp
                            )
                        }
                    }
                    // Torso indicator bar (gives standing lobby silhouette)
                    Box(
                        modifier = Modifier
                            .offset(y = (-4).dp)
                            .width(if (isLeader) 36.dp else 28.dp)
                            .height(if (isLeader) 20.dp else 16.dp)
                            .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 6.dp, bottomEnd = 6.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(ringColor.copy(alpha = 0.85f), Color(0xFF1A0E30))
                                )
                            )
                    )
                }
            } else {
                Surface(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = (-6).dp)
                        .size(44.dp),
                    shape = CircleShape,
                    color = Color(0x77120826),
                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.55f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "+",
                            color = KarmaGold,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = if (isOccupied) name.substringBefore(" ") else "Invite",
            color = if (isOccupied) Color.White else KarmaTextMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            text = when {
                !isOccupied -> "Tap slot"
                isLeader -> rank
                isOnline -> role
                else -> "Offline"
            },
            color = when {
                !isOccupied -> KarmaTextMuted
                rank == "AMETHY" -> KarmaViolet
                rank == "GARNET" -> KarmaCrimson
                else -> KarmaGold.copy(alpha = 0.9f)
            },
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun CoinBurstOverlay(
    burstToken: Int,
    amountText: String,
    isPositive: Boolean,
    modifier: Modifier = Modifier
) {
    var visible by remember(burstToken) { mutableStateOf(burstToken > 0) }
    val rise by animateFloatAsState(
        targetValue = if (visible) -70f else 0f,
        animationSpec = tween(1100, easing = FastOutSlowInEasing),
        label = "coinRise"
    )

    LaunchedEffect(burstToken) {
        if (burstToken > 0) {
            visible = true
            delay(1300)
            visible = false
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(150)),
        exit = fadeOut(tween(400)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(0, rise.roundToInt()) },
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = if (isPositive) Color(0xEE0C3B27) else Color(0xEE4F0E16),
                border = BorderStroke(2.dp, if (isPositive) KarmaGold else KarmaCrimson),
                shadowElevation = 12.dp
            ) {
                Text(
                    text = amountText,
                    color = if (isPositive) KarmaGold else Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun LiveMissionMiniArena(
    @DrawableRes sceneResId: Int,
    playerEmoji: String,
    npcEmoji: String,
    npcLabel: String,
    objectiveText: String,
    dialogueBubble: String,
    isApproached: Boolean,
    onReachedTarget: () -> Unit,
    onFootstep: () -> Unit,
    modifier: Modifier = Modifier
) {
    var playerX by remember(sceneResId, objectiveText) { mutableStateOf(-105f) }
    var playerY by remember(sceneResId, objectiveText) { mutableStateOf(16f) }
    var joystick by remember { mutableStateOf(Offset.Zero) }
    var walkPhase by remember { mutableStateOf(0f) }
    var autoWalking by remember { mutableStateOf(false) }

    val targetX = 95f
    val targetY = 8f
    val distancePx = hypot(targetX - playerX, targetY - playerY)
    val distanceMeters = (distancePx / 12f).roundToInt().coerceAtLeast(0)

    LaunchedEffect(joystick, autoWalking, objectiveText) {
        var tick = 0
        while (joystick != Offset.Zero || autoWalking) {
            if (autoWalking) {
                val dx = targetX - playerX
                val dy = targetY - playerY
                val dist = hypot(dx, dy)
                if (dist <= 30f) {
                    autoWalking = false
                    onReachedTarget()
                    break
                }
                playerX += (dx / dist) * 5.2f
                playerY += (dy / dist) * 3.8f
                walkPhase += 0.45f
            } else {
                playerX = (playerX + joystick.x * 4.8f).coerceIn(-135f, 130f)
                playerY = (playerY + joystick.y * 3.2f).coerceIn(-25f, 45f)
                walkPhase += 0.38f
            }
            tick++
            if (tick % 14 == 0) onFootstep()
            if (hypot(targetX - playerX, targetY - playerY) <= 34f && !isApproached) {
                autoWalking = false
                onReachedTarget()
            }
            delay(16)
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "npc_beacon")
    val beaconRadius by pulseTransition.animateFloat(
        initialValue = 18f,
        targetValue = 40f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "beaconRadius"
    )
    val beaconAlpha by pulseTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "beaconAlpha"
    )

    val bobY = if (joystick != Offset.Zero || autoWalking) sin(walkPhase) * 4.5f else sin(walkPhase * 0.1f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(215.dp)
            .clip(RoundedCornerShape(16.dp))
    ) {
        AnimatedGameBackdrop(
            resId = sceneResId,
            contentDescription = npcLabel,
            particleColor = KarmaGold,
            showSunbeams = true,
            showBirds = true,
            overlayAlpha = 0.25f,
            zoomBase = 1.18f,
            modifier = Modifier.fillMaxSize()
        )

        // Glowing ground path between player and objective
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.62f)
            val p = Offset(center.x + playerX.dp.toPx() * 0.85f, center.y + playerY.dp.toPx() * 0.7f)
            val t = Offset(center.x + targetX.dp.toPx() * 0.85f, center.y + targetY.dp.toPx() * 0.7f)

            drawLine(
                color = if (isApproached) KarmaEmerald.copy(alpha = 0.9f) else KarmaGold.copy(alpha = 0.7f),
                start = p,
                end = t,
                strokeWidth = 6f,
                cap = StrokeCap.Round
            )
            // Objective pulsing ring
            drawCircle(
                color = (if (isApproached) KarmaEmerald else KarmaGold).copy(alpha = beaconAlpha),
                radius = beaconRadius.dp.toPx() * 0.75f,
                center = t,
                style = Stroke(width = 3.5f)
            )
        }

        // Top HUD bar inside arena
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xCC120826),
                border = BorderStroke(1.dp, KarmaGold.copy(alpha = 0.7f))
            ) {
                Text(
                    text = "🎯 $objectiveText",
                    color = KarmaGold,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isApproached) KarmaEmerald else Color(0xCC120826),
                border = BorderStroke(1.dp, if (isApproached) KarmaEmerald else KarmaSky)
            ) {
                Text(
                    text = if (isApproached) "ARRIVED ✅" else "${distanceMeters}m",
                    color = if (isApproached) KarmaMidnight else KarmaSky,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        // NPC target character + dialogue bubble
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .offset { IntOffset((targetX * 0.85f).roundToInt(), (targetY * 0.7f - 10f).roundToInt()) },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xDD0F0621),
                border = BorderStroke(1.dp, if (isApproached) KarmaEmerald else KarmaGold)
            ) {
                Text(
                    text = dialogueBubble,
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    modifier = Modifier
                        .widthIn(max = 115.dp)
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Surface(
                modifier = Modifier.size(44.dp),
                shape = CircleShape,
                color = Color(0xEE1A0E30),
                border = BorderStroke(2.dp, if (isApproached) KarmaEmerald else KarmaGold),
                shadowElevation = 6.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = npcEmoji, fontSize = 24.sp)
                }
            }
            Text(
                text = npcLabel,
                color = Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        // Playable Player Avatar
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .offset {
                    IntOffset(
                        (playerX * 0.85f).roundToInt(),
                        (playerY * 0.7f + bobY).roundToInt()
                    )
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = Color(0xEE0F2B1D),
                border = BorderStroke(2.5.dp, KarmaEmerald),
                shadowElevation = 8.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = playerEmoji, fontSize = 22.sp)
                }
            }
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = KarmaEmerald
            ) {
                Text(
                    text = "YOU",
                    color = KarmaMidnight,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                )
            }
        }

        // Bottom controls inside the playable arena: mini thumb joystick + quick RUN TO NPC button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            // Live drag joystick
            var knob by remember { mutableStateOf(Offset.Zero) }
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color(0x88120826))
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragEnd = {
                                knob = Offset.Zero
                                joystick = Offset.Zero
                            },
                            onDragCancel = {
                                knob = Offset.Zero
                                joystick = Offset.Zero
                            }
                        ) { change, dragAmount ->
                            change.consume()
                            autoWalking = false
                            val next = knob + dragAmount
                            val maxR = 20f
                            val d = hypot(next.x, next.y)
                            knob = if (d > maxR) next * (maxR / d) else next
                            joystick = Offset(knob.x / maxR, knob.y / maxR)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .offset { IntOffset(knob.x.roundToInt(), knob.y.roundToInt()) }
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(KarmaGold.copy(alpha = 0.92f))
                )
            }

            if (!isApproached) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = KarmaEmerald,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { autoWalking = true }
                        .testTag("mission_walk_to_target_btn")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                        Text(
                            text = if (autoWalking) "RUNNING... 🏃" else "RUN TO NPC →",
                            color = KarmaMidnight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = KarmaGold,
                    modifier = Modifier.heightIn(min = 38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                        Text(
                            text = "CHOOSE KARMA ↓",
                            color = KarmaMidnight,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AnimatedHouseRunTrack(
    progress: Float,
    accent: Color,
    houseEmoji: String,
    playerEmoji: String,
    onRunStep: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bob by animateFloatAsState(
        targetValue = if (progress in 0.02f..0.94f) -8f else 0f,
        animationSpec = spring(dampingRatio = 0.4f, stiffness = 350f),
        label = "houseRunBob"
    )
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(78.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0x990A0020))
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            // Glowing road line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.White.copy(alpha = 0.25f))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0.05f, 1f))
                    .height(6.dp)
                    .align(Alignment.BottomStart)
                    .padding(bottom = 14.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(accent)
            )
            // House at finish
            Text(
                text = houseEmoji,
                fontSize = 34.sp,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(y = (-6).dp)
            )
            // Running player avatar
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val travel = (maxWidth - 52.dp).coerceAtLeast(1.dp) * progress.coerceIn(0f, 1f)
                Text(
                    text = playerEmoji,
                    fontSize = 30.sp,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .offset(x = travel, y = (-6 + bob).dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        KarmaButton(
            text = if (progress >= 0.95f) "🏠 REACHED HOME ✅" else "🏃 TAP TO RUN TO HOUSE (${(progress * 100).toInt()}%)",
            onClick = onRunStep,
            containerColor = if (progress >= 0.95f) KarmaEmerald else accent,
            contentColor = KarmaMidnight,
            modifier = Modifier.fillMaxWidth(),
            testTag = "ending_run_to_house_btn"
        )
    }
}
