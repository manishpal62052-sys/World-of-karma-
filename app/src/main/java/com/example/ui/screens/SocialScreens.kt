package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.model.OnlinePlayer
import com.example.model.RequestStatus
import com.example.ui.components.KarmaButton
import com.example.ui.components.KarmaGlassCard
import com.example.ui.theme.*
import com.example.viewmodel.GameScreen
import com.example.viewmodel.GameViewModel

@Composable
fun TeamExploreScreen(viewModel: GameViewModel) {
    val teamMembers by viewModel.teamMembers.collectAsState()
    val cloudRooms by viewModel.cloudRooms.collectAsState()
    val activeRoom by viewModel.activeRoom.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .padding(bottom = 86.dp)
    ) {
        KarmaGlassCard {
            Text(
                text = "EXPLORE YOUR MEMBER",
                color = KarmaGold,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Squad Cap: ${teamMembers.size} / 4 Members  •  Live Rooms: ${cloudRooms.size}",
                color = KarmaTextMuted,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(12.dp))

            teamMembers.forEach { member ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF1F1634),
                    border = BorderStroke(1.dp, if (member.isOnline) KarmaEmerald.copy(alpha = 0.45f) else KarmaCardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = member.name,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${member.role} • ${if (member.isOnline) "🟢 Online" else "⚪ Offline"}",
                                color = if (member.isOnline) KarmaEmerald else KarmaTextMuted,
                                fontSize = 11.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        KarmaButton(
                            text = if (member.isMuted) "🔇" else "🔊",
                            onClick = { viewModel.toggleTeamMemberMute(member.id) },
                            containerColor = if (member.isMuted) KarmaCrimson else Color(0xFF2E2247),
                            contentColor = Color.White,
                            testTag = "team_mute_${member.id}"
                        )
                    }
                }
            }

            // Live Global Multiplayer Squad Rooms
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "🌐 Live Online Squad Rooms",
                color = KarmaSky,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            if (cloudRooms.isEmpty()) {
                Text(
                    text = "Abhi koi open room nahi hai. Naya room banayein!",
                    color = KarmaTextMuted,
                    fontSize = 11.sp
                )
            } else {
                cloudRooms.forEach { room ->
                    val inRoom = activeRoom?.id == room.id || room.memberUids.contains(viewModel.currentUserId)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF14112B),
                        border = BorderStroke(1.dp, if (inRoom) KarmaEmerald else KarmaSky.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(room.roomName, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    "Players: ${room.memberUids.size}/4 • Ready: ${room.readyUids.size}",
                                    color = KarmaTextMuted,
                                    fontSize = 11.sp
                                )
                            }
                            KarmaButton(
                                text = if (inRoom) "JOINED ✅" else "JOIN",
                                onClick = { viewModel.joinCloudRoom(room) },
                                enabled = !inRoom && room.memberUids.size < 4,
                                containerColor = if (inRoom) KarmaEmerald else KarmaSky,
                                contentColor = KarmaMidnight
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            KarmaButton(
                text = "➕ CREATE ONLINE ROOM",
                onClick = { viewModel.createCloudRoom() },
                containerColor = KarmaSky,
                contentColor = KarmaMidnight,
                modifier = Modifier.fillMaxWidth(),
                testTag = "team_create_room_btn"
            )

            Spacer(modifier = Modifier.height(10.dp))
            KarmaButton(
                text = "⚡ AUTO MATCH",
                onClick = { viewModel.autoMatch() },
                containerColor = KarmaGold,
                modifier = Modifier.fillMaxWidth(),
                testTag = "team_auto_match_btn"
            )
            Spacer(modifier = Modifier.height(8.dp))
            KarmaButton(
                text = "READY ➡️",
                onClick = { viewModel.navigate(GameScreen.READY_CHECK) },
                containerColor = KarmaEmerald,
                modifier = Modifier.fillMaxWidth(),
                testTag = "team_ready_btn"
            )
            Spacer(modifier = Modifier.height(8.dp))
            KarmaButton(
                text = "BACK",
                onClick = { viewModel.navigate(GameScreen.WORLD_HUB) },
                outlined = true,
                modifier = Modifier.fillMaxWidth(),
                testTag = "team_back_btn"
            )
        }
    }
}

@Composable
fun FriendsScreen(viewModel: GameViewModel) {
    val players by viewModel.availablePlayers.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var messageTarget by remember { mutableStateOf<OnlinePlayer?>(null) }
    var messageText by remember { mutableStateOf("") }
    val hasAcceptedFriend = players.any { it.status == RequestStatus.FRIEND }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .padding(bottom = 86.dp)
    ) {
        KarmaGlassCard(modifier = Modifier.weight(1f)) {
            Text(
                text = "FRIENDS",
                color = KarmaGold,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search Username", color = KarmaTextMuted) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("friend_search_input"),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = KarmaGold,
                    unfocusedBorderColor = KarmaCardBorder,
                    focusedContainerColor = Color(0xFF0E0521),
                    unfocusedContainerColor = Color(0xFF0E0521),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            KarmaButton(
                text = "SEND REQUEST",
                onClick = {
                    viewModel.sendFriendRequest(searchQuery)
                    searchQuery = ""
                },
                containerColor = Color.White,
                contentColor = KarmaMidnight,
                modifier = Modifier.fillMaxWidth(),
                testTag = "friend_send_req_btn"
            )

            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(players, key = { it.id }) { player ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = if (player.status == RequestStatus.BLOCKED) Color(0xFF28121B) else Color(0xFF201634),
                        border = BorderStroke(
                            1.dp,
                            when (player.status) {
                                RequestStatus.FRIEND -> KarmaEmerald.copy(alpha = 0.6f)
                                RequestStatus.BLOCKED -> KarmaCrimson.copy(alpha = 0.5f)
                                else -> KarmaCardBorder
                            }
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${if (player.isOnline) "🟢" else "⚪"} ${player.name}",
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${player.characterLabel} • Rank: ${player.rank}" +
                                            (player.lastMessage?.let { " • $it" } ?: ""),
                                        color = if (player.status == RequestStatus.FRIEND) KarmaEmerald else KarmaTextMuted,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))

                            // Strict rule: MESSAGE / INVITE ONLY when status == FRIEND
                            when (player.status) {
                                RequestStatus.NONE -> {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        KarmaButton(
                                            text = "Add",
                                            onClick = { viewModel.sendFriendRequest(player.name) },
                                            containerColor = KarmaSky,
                                            contentColor = KarmaMidnight,
                                            modifier = Modifier.weight(1f)
                                        )
                                        KarmaButton(
                                            text = "Block",
                                            onClick = { viewModel.blockPlayer(player.id) },
                                            containerColor = Color(0xFF3E1C28),
                                            contentColor = Color.White,
                                            modifier = Modifier.weight(1f)
                                        )
                                        KarmaButton(
                                            text = "Report",
                                            onClick = { viewModel.reportPlayer(player.name) },
                                            outlined = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                RequestStatus.REQUEST_SENT, RequestStatus.CONNECTED -> {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        KarmaButton(
                                            text = "Accept",
                                            onClick = { viewModel.acceptFriendRequest(player.id) },
                                            containerColor = KarmaEmerald,
                                            contentColor = KarmaMidnight,
                                            modifier = Modifier.weight(1f)
                                        )
                                        KarmaButton(
                                            text = "Reject",
                                            onClick = { viewModel.rejectFriendRequest(player.id) },
                                            containerColor = KarmaCrimson,
                                            contentColor = Color.White,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                RequestStatus.FRIEND -> {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        KarmaButton(
                                            text = "MESSAGE",
                                            onClick = { messageTarget = player },
                                            containerColor = KarmaViolet,
                                            contentColor = KarmaMidnight,
                                            modifier = Modifier.weight(1.2f)
                                        )
                                        KarmaButton(
                                            text = "Remove",
                                            onClick = { viewModel.removeFriend(player.id) },
                                            containerColor = Color(0xFF33254D),
                                            contentColor = Color.White,
                                            modifier = Modifier.weight(0.9f)
                                        )
                                        KarmaButton(
                                            text = "Report",
                                            onClick = { viewModel.reportPlayer(player.name) },
                                            outlined = true,
                                            modifier = Modifier.weight(0.9f)
                                        )
                                    }
                                }
                                RequestStatus.BLOCKED -> {
                                    Text(
                                        text = "🚫 BLOCKED — Message & Invite disabled",
                                        color = KarmaCrimson,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (hasAcceptedFriend) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "YOUR FRIENDS ARE ONLINE\nSEND HIM A MESSAGE TO PLAY",
                    color = KarmaEmerald,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KarmaButton(
                        text = "MESSAGE",
                        onClick = {
                            messageTarget = players.firstOrNull { it.status == RequestStatus.FRIEND }
                        },
                        containerColor = KarmaEmerald,
                        contentColor = KarmaMidnight,
                        modifier = Modifier.weight(1f)
                    )
                    KarmaButton(
                        text = "INVITE TO PLAY",
                        onClick = { viewModel.navigate(GameScreen.READY_CHECK) },
                        containerColor = KarmaGold,
                        contentColor = KarmaMidnight,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Friend request accept hone ke baad hi Message & Invite option milega.",
                    color = KarmaTextMuted,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            KarmaButton(
                text = "BACK",
                onClick = { viewModel.navigate(GameScreen.WORLD_HUB) },
                outlined = true,
                modifier = Modifier.fillMaxWidth(),
                testTag = "friend_back_btn"
            )
        }
    }

    messageTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { messageTarget = null },
            containerColor = KarmaDeepPurple,
            titleContentColor = KarmaGold,
            textContentColor = Color.White,
            title = { Text("Message ${target.name}", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(
                        "Your friend is online! Send a message to play:",
                        fontSize = 13.sp,
                        color = KarmaTextMuted
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        label = { Text("Type message...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.sendMessageToFriend(target.id, messageText.ifBlank { "Aao khelein!" })
                        messageText = ""
                        messageTarget = null
                    }
                ) {
                    Text("SEND")
                }
            },
            dismissButton = {
                TextButton(onClick = { messageTarget = null }) {
                    Text("CLOSE", color = Color.White)
                }
            }
        )
    }
}

@Composable
fun VoiceChatScreen(viewModel: GameViewModel) {
    val context = LocalContext.current
    val micOn by viewModel.isMicOn.collectAsState()
    val spkOn by viewModel.isSpeakerOn.collectAsState()
    val isSpeaking by viewModel.isSpeakingIndicator.collectAsState()
    val teamMembers by viewModel.teamMembers.collectAsState()

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.toggleMic(granted)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .padding(bottom = 86.dp),
        verticalArrangement = Arrangement.Center
    ) {
        KarmaGlassCard(borderColor = if (isSpeaking) KarmaEmerald else KarmaViolet.copy(alpha = 0.55f)) {
            Text(
                text = "VOICE CHAT",
                color = KarmaGold,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black
            )
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF120826),
                border = BorderStroke(1.dp, if (isSpeaking) KarmaEmerald else KarmaViolet.copy(alpha = 0.5f))
            ) {
                Text(
                    text = "Mic: ${if (micOn) "ON" else "OFF"}  |  Speaker: ${if (spkOn) "ON" else "OFF"}" +
                        if (isSpeaking) "\n🎙️ Speaking..." else "",
                    color = if (isSpeaking || spkOn) KarmaEmerald else KarmaTextMuted,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KarmaButton(
                    text = if (micOn) "MIC ON" else "MIC",
                    onClick = {
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (granted) {
                            viewModel.toggleMic(true)
                        } else {
                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    containerColor = if (micOn) KarmaEmerald else Color(0xFF53436D),
                    contentColor = if (micOn) KarmaMidnight else Color.White,
                    modifier = Modifier.weight(1f),
                    testTag = "voice_mic_btn"
                )
                KarmaButton(
                    text = if (spkOn) "SPEAKER ON" else "MUTED",
                    onClick = { viewModel.toggleSpeaker() },
                    containerColor = Color.White,
                    contentColor = KarmaMidnight,
                    modifier = Modifier.weight(1f),
                    testTag = "voice_speaker_btn"
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            KarmaButton(
                text = "🎙️ PUSH TO TALK",
                onClick = { viewModel.pushToTalk() },
                containerColor = KarmaGold,
                modifier = Modifier.fillMaxWidth(),
                testTag = "voice_ptt_btn"
            )

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Squad Audio Controls",
                color = KarmaViolet,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            teamMembers.forEach { member ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${member.name} (${member.role})",
                        color = Color.White,
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f)
                    )
                    KarmaButton(
                        text = if (member.isMuted) "🔇 MUTED" else "🔊 ON",
                        onClick = { viewModel.toggleTeamMemberMute(member.id) },
                        containerColor = if (member.isMuted) KarmaCrimson else KarmaEmerald,
                        contentColor = if (member.isMuted) Color.White else KarmaMidnight,
                        testTag = "voice_member_mute_${member.id}"
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            KarmaButton(
                text = "BACK",
                onClick = { viewModel.navigate(GameScreen.WORLD_HUB) },
                outlined = true,
                modifier = Modifier.fillMaxWidth(),
                testTag = "voice_back_btn"
            )
        }
    }
}

@Composable
fun ReadyCheckScreen(viewModel: GameViewModel) {
    val teamMembers by viewModel.teamMembers.collectAsState()
    val count = teamMembers.count { it.isReady }
    val allReady = count >= teamMembers.size && teamMembers.isNotEmpty()
    var showWaitDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .padding(bottom = 86.dp),
        verticalArrangement = Arrangement.Center
    ) {
        KarmaGlassCard(borderColor = if (allReady) KarmaEmerald else KarmaGold.copy(alpha = 0.5f)) {
            Text(
                text = "READY TO ENTER",
                color = KarmaGold,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "$count / ${teamMembers.size} Ready",
                color = if (allReady) KarmaEmerald else Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(14.dp))

            teamMembers.forEachIndexed { idx, member ->
                KarmaButton(
                    text = if (member.isReady) "✅ ${member.name} READY" else "${member.name} READY",
                    onClick = { viewModel.markMemberReady(idx) },
                    enabled = !member.isReady,
                    containerColor = if (member.isReady) KarmaEmerald else KarmaGold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    testTag = "ready_member_${idx + 1}"
                )
            }

            if (allReady) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KarmaButton(
                        text = "WAIT",
                        onClick = { showWaitDialog = true },
                        containerColor = Color.White,
                        contentColor = KarmaMidnight,
                        modifier = Modifier.weight(1f),
                        testTag = "ready_wait_btn"
                    )
                    KarmaButton(
                        text = "ENTER ➡️",
                        onClick = { viewModel.startMissionFromReady() },
                        containerColor = KarmaEmerald,
                        contentColor = KarmaMidnight,
                        modifier = Modifier.weight(1f),
                        testTag = "ready_enter_btn"
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            KarmaButton(
                text = "BACK",
                onClick = { viewModel.navigate(GameScreen.WORLD_HUB) },
                outlined = true,
                modifier = Modifier.fillMaxWidth(),
                testTag = "ready_back_btn"
            )
        }
    }

    if (showWaitDialog) {
        AlertDialog(
            onDismissRequest = { showWaitDialog = false },
            title = { Text("Wait...") },
            text = { Text("Team village ke bahar wait kar rahi hai. Jab chaho ENTER dabakar mission shuru karo.") },
            confirmButton = {
                Button(onClick = { showWaitDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
}
