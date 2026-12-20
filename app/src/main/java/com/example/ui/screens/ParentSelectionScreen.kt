package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameData
import com.example.model.ParentCouple
import com.example.viewmodel.GameViewModel

@Composable
fun ParentSelectionScreen(viewModel: GameViewModel) {
    val couples = GameData.parentCouples

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF2C3E50), Color(0xFF1F4068), Color(0xFF1B1B2F))
                )
            )
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "BE THE SON",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE94560)
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Choose your parent couple for your life journey:",
                style = MaterialTheme.typography.bodyLarge.copy(color = Color.LightGray)
            )
            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(couples) { couple ->
                    ParentCard(couple = couple) {
                        viewModel.selectParents(couple)
                    }
                }
            }
        }
    }
}

@Composable
fun ParentCard(couple: ParentCouple, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF162447).copy(alpha = 0.9f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${couple.id}. ${couple.femaleName} (Female) & ${couple.maleName} (Male)",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00F2FE)
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = couple.description,
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.LightGray)
                )
            }
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE94560)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Select", color = Color.White)
            }
        }
    }
}
