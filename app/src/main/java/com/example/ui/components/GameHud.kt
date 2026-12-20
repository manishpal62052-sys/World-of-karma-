package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun KarmaTopHud(
    wallet: Double,
    level: Int,
    best: Int,
    better: Int,
    username: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = KarmaDeepPurple.copy(alpha = 0.96f),
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, KarmaViolet.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            HudPill(
                text = "₹${String.format(Locale.US, "%.2f", wallet)}",
                leadingDot = true,
                modifier = Modifier.testTag("hud_wallet")
            )
            HudPill(
                text = "LVL $level | B:$best | BT:$better",
                leadingDot = false,
                containerColor = KarmaGold,
                modifier = Modifier.padding(horizontal = 4.dp).testTag("hud_stats")
            )
            HudPill(
                text = username.take(10),
                leadingDot = false,
                modifier = Modifier.testTag("hud_user")
            )
        }
    }
}

@Composable
private fun HudPill(
    text: String,
    leadingDot: Boolean,
    modifier: Modifier = Modifier,
    containerColor: Color = KarmaViolet
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = containerColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (leadingDot) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(KarmaDeepPurple)
                )
            }
            Text(
                text = text,
                color = Color(0xFF140026),
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun KarmaToastBanner(
    message: String?,
    isError: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = message != null,
        enter = slideInVertically { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut(),
        modifier = modifier
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            shape = RoundedCornerShape(14.dp),
            color = if (isError) Color(0xFF4F0E16) else Color(0xFF0A3D28),
            border = BorderStroke(1.5.dp, if (isError) KarmaCrimson else KarmaEmerald),
            shadowElevation = 10.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = message.orEmpty(),
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Dismiss message",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun KarmaFloatingControls(
    isRunning: Boolean,
    onJoystickClick: () -> Unit,
    onJumpClick: () -> Unit,
    onRunClick: () -> Unit,
    onMissionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left joystick launcher button
        Surface(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .clickable(onClick = onJoystickClick)
                .testTag("floating_joystick_button"),
            shape = CircleShape,
            color = KarmaDeepPurple.copy(alpha = 0.9f),
            border = BorderStroke(2.dp, KarmaViolet.copy(alpha = 0.8f)),
            shadowElevation = 8.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.Gamepad,
                        contentDescription = "Open interactive village exploration",
                        tint = KarmaGold,
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = "MOVE",
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Right action cluster: Jump, Run, Mission
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FloatingCircleAction(
                icon = Icons.Rounded.KeyboardArrowUp,
                contentDescription = "Jump",
                containerColor = Color.White,
                contentColor = KarmaMidnight,
                onClick = onJumpClick,
                tag = "floating_jump_button"
            )
            FloatingCircleAction(
                icon = Icons.Rounded.DirectionsRun,
                contentDescription = if (isRunning) "Disable run mode" else "Enable run mode",
                containerColor = if (isRunning) KarmaEmerald else KarmaGold,
                contentColor = KarmaMidnight,
                onClick = onRunClick,
                tag = "floating_run_button"
            )
            FloatingCircleAction(
                icon = Icons.Rounded.GpsFixed,
                contentDescription = "Open current mission",
                containerColor = KarmaEmerald,
                contentColor = KarmaMidnight,
                onClick = onMissionClick,
                tag = "floating_mission_button"
            )
        }
    }
}

@Composable
private fun FloatingCircleAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        modifier = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = CircleShape,
        color = containerColor,
        shadowElevation = 6.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = contentColor,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun KarmaGlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = KarmaViolet.copy(alpha = 0.35f),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF1A0E30).copy(alpha = 0.88f),
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content
        )
    }
}

@Composable
fun KarmaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = KarmaGold,
    contentColor: Color = Color(0xFF160B00),
    enabled: Boolean = true,
    outlined: Boolean = false,
    testTag: String? = null
) {
    val taggedModifier = if (testTag != null) modifier.testTag(testTag) else modifier
    if (outlined) {
        OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            modifier = taggedModifier.heightIn(min = 48.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.85f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Text(
                text = text,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                maxLines = 2
            )
        }
    } else {
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = taggedModifier.heightIn(min = 48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = containerColor,
                contentColor = contentColor,
                disabledContainerColor = Color(0xFF392B4F),
                disabledContentColor = Color(0xFF9C8EB0)
            ),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Text(
                text = text,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                maxLines = 2
            )
        }
    }
}

@Composable
fun KarmaScreenBackdrop(
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(KarmaMidnight, Color(0xFF180834), KarmaMidnight)
                )
            ),
        content = content
    )
}
