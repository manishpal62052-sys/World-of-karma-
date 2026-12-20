package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.GameViewModel
import com.example.viewmodel.WorldType

@Composable
fun WorldEndingScreen(viewModel: GameViewModel) {
    val worldType by viewModel.worldType.collectAsState()
    val timer by viewModel.endingTimer.collectAsState()
    val currentLevel by viewModel.currentLevel.collectAsState()

    val (worldTitle, bgColors, voiceText) = when (worldType) {
        WorldType.HEAVEN -> Triple(
            "✨ HEAVEN MAP & REALM ✨",
            listOf(Color(0xFFFEF08A), Color(0xFFFDE047), Color(0xFFCA8A04)),
            "\"Welcome to your respective world, to reach your respective house.\""
        )
        WorldType.MID_WORLD -> Triple(
            "🌍 MID WORLD MAP & REALM 🌍",
            listOf(Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFF0369A1)),
            "\"Welcome to your respective world, to reach your respective house.\""
        )
        WorldType.HELL -> Triple(
            "🔥 HELL MAP & REALM 🔥",
            listOf(Color(0xFF991B1B), Color(0xFF7F1D1D), Color(0xFF450A0A)),
            "\"Welcome to your respective world, to reach your respective house.\""
        )
        else -> Triple(
            "KARMA REALM",
            listOf(Color(0xFF1E293B), Color(0xFF0F172A)),
            "\"Welcome to your respective world, to reach your respective house.\""
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors = bgColors))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().wrapContentHeight(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.7f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = worldTitle,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    ),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "🔊 Voice from Above:",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFBBF24)
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = voiceText,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = Color.White,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    ),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Level $currentLevel ending in $timer seconds...",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF38BDF8)
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Advancing to next level automatically...",
                    style = MaterialTheme.typography.bodySmall.copy(color = Color.LightGray)
                )
            }
        }
    }
}
