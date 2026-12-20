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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.RequestStatus
import com.example.viewmodel.GameViewModel

@Composable
fun SocialSidebar(viewModel: GameViewModel) {
    val onlinePlayers by viewModel.onlinePlayers.collectAsState()
    var showChatDialogForPlayer by remember { mutableStateOf<String?>(null) }
    var messageText by remember { mutableStateOf("") }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A).copy(alpha = 0.95f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🟢 Online Players & Friends",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF38BDF8)
                    )
                )
                Button(
                    onClick = { viewModel.autoMatch() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6)),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("Auto Match ⚡", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.height(180.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(onlinePlayers) { player ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = player.name,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = Color.White)
                                )
                                Text(
                                    text = "Rank: ${player.rank}" + if (player.unreadMessage != null) " | ${player.unreadMessage}" else "",
                                    style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFFBBF24))
                                )
                            }

                            // Strict rule: Message option ONLY appears when status == RequestStatus.FRIEND
                            when (player.status) {
                                RequestStatus.NONE -> {
                                    Button(
                                        onClick = { viewModel.sendRequest(player.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6)),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text("Send Request", fontSize = 10.sp)
                                    }
                                }
                                RequestStatus.REQUEST_SENT -> {
                                    Button(
                                        onClick = { viewModel.acceptRequest(player.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text("Accept Request", fontSize = 10.sp)
                                    }
                                }
                                RequestStatus.CONNECTED -> {
                                    Button(
                                        onClick = { viewModel.acceptRequest(player.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text("Accept Match", fontSize = 10.sp)
                                    }
                                }
                                RequestStatus.FRIEND -> {
                                    // ONLY when friends, show Msg to Play
                                    Button(
                                        onClick = { showChatDialogForPlayer = player.name },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899)),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text("Msg to Play 💬", fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showChatDialogForPlayer != null) {
        val playerName = showChatDialogForPlayer!!
        val player = onlinePlayers.find { it.name == playerName }

        AlertDialog(
            onDismissRequest = { showChatDialogForPlayer = null },
            title = { Text("Chat with Friend: $playerName") },
            text = {
                Column {
                    Text("Your friend is online! Send a message to play:")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        label = { Text("Type invite message...") },
                        singleLine = true
                    )
                    if (player?.unreadMessage != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = player.unreadMessage!!, color = Color(0xFF34D399), fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (player != null && messageText.isNotBlank()) {
                            viewModel.sendMessageToFriend(player.id, messageText)
                            messageText = ""
                        }
                    }
                ) {
                    Text("Send Message")
                }
            },
            dismissButton = {
                TextButton(onClick = { showChatDialogForPlayer = null }) {
                    Text("Close")
                }
            }
        )
    }
}
