package com.example.ui.screens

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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.auth.findActivity
import com.example.billing.PlayBillingManager
import com.example.model.GameData
import com.example.model.ProStoreItem
import com.example.ui.components.KarmaButton
import com.example.ui.components.KarmaGlassCard
import com.example.ui.theme.*
import com.example.viewmodel.GameScreen
import com.example.viewmodel.GameViewModel
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InventoryScreen(viewModel: GameViewModel) {
    val inv by viewModel.inventory.collectAsState()
    val equipped by viewModel.equippedItems.collectAsState()
    val wallet by viewModel.wallet.collectAsState()
    val level by viewModel.level.collectAsState()
    val rank by viewModel.rank.collectAsState()
    val energySec by viewModel.energyPackSecondsLeft.collectAsState()
    val magnetOn by viewModel.isMagnetActive.collectAsState()
    val activeFace by viewModel.activeFace.collectAsState()
    val activeCloth by viewModel.activeCloth.collectAsState()
    val activeVoice by viewModel.activeVoicePack.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val purchaseHistory by viewModel.purchaseHistory.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .padding(bottom = 86.dp)
    ) {
        KarmaGlassCard {
            Text(
                text = "🎒 INVENTORY",
                color = KarmaGold,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Rank: $rank  •  Level: $level  •  Wallet: ₹${String.format(Locale.US, "%.2f", wallet)}",
                color = KarmaViolet,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            // Active Boost Controls
            if (inv.contains("Energy Pack") || inv.contains("MAGNET")) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (inv.contains("Energy Pack")) {
                        KarmaButton(
                            text = if (energySec > 0) "⚡ ACTIVE (${energySec}s)" else "⚡ USE ENERGY",
                            onClick = { viewModel.activateEnergyPack() },
                            containerColor = if (energySec > 0) KarmaEmerald else KarmaGold,
                            contentColor = KarmaMidnight,
                            modifier = Modifier.weight(1f),
                            testTag = "inv_use_energy"
                        )
                    }
                    if (inv.contains("MAGNET")) {
                        KarmaButton(
                            text = if (magnetOn) "🧲 MAGNET ON" else "🧲 MAGNET OFF",
                            onClick = { viewModel.toggleMagnet() },
                            containerColor = if (magnetOn) KarmaEmerald else KarmaViolet,
                            contentColor = KarmaMidnight,
                            modifier = Modifier.weight(1f),
                            testTag = "inv_toggle_magnet"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text("Owned Items (Tap to Equip / Unequip)", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                inv.forEach { item ->
                    val isEq = equipped.contains(item)
                    Surface(
                        onClick = { viewModel.toggleEquipItem(item) },
                        shape = RoundedCornerShape(20.dp),
                        color = if (isEq) Color(0xFF103F2B) else Color(0xFF2B1C45),
                        border = BorderStroke(1.2.dp, if (isEq) KarmaEmerald else KarmaViolet.copy(alpha = 0.6f)),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(
                                text = if (isEq) "✅ $item" else item,
                                color = if (isEq) KarmaEmerald else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (wallet >= 50.0) Color(0xFF0B3F2A) else Color(0xFF2D223E),
                    border = BorderStroke(1.dp, if (wallet >= 50.0) KarmaEmerald else KarmaCardBorder)
                ) {
                    Text(
                        text = if (wallet >= 50.0) "🚗 S-Presso Car Unlocked" else "🔒 Car Locked (₹50)",
                        color = if (wallet >= 50.0) KarmaEmerald else KarmaTextMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (level >= 6) Color(0xFF0B3F2A) else Color(0xFF2D223E),
                    border = BorderStroke(1.dp, if (level >= 6) KarmaEmerald else KarmaCardBorder)
                ) {
                    Text(
                        text = if (level >= 6) "🚲 Bicycle Unlocked" else "🔒 Cycle Locked (Lvl 6)",
                        color = if (level >= 6) KarmaEmerald else KarmaTextMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            // Instant Face / Cloth / Voice Pack Switchers
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "🎭 Instant Face (${if (inv.contains("Face")) "Unlocked" else "Pro Store"})",
                color = KarmaGold,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                GameData.faceOptions.forEach { face ->
                    val unlocked = face == "Natural" || inv.contains("Face")
                    KarmaButton(
                        text = face,
                        onClick = { viewModel.setFace(face) },
                        enabled = unlocked,
                        containerColor = if (activeFace == face) KarmaEmerald else Color(0xFF33254D),
                        contentColor = if (activeFace == face) KarmaMidnight else Color.White,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "🧥 Instant Cloth (${if (inv.contains("Cloth")) "Unlocked" else "Pro Store"})",
                color = KarmaGold,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GameData.clothOptions.forEach { cloth ->
                    val unlocked = cloth == "Basic Cloth" || inv.contains("Cloth")
                    KarmaButton(
                        text = cloth,
                        onClick = { viewModel.setCloth(cloth) },
                        enabled = unlocked,
                        containerColor = if (activeCloth == cloth) KarmaEmerald else Color(0xFF33254D),
                        contentColor = if (activeCloth == cloth) KarmaMidnight else Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "🎙️ Voice Pack (${if (inv.contains("Voice")) "Unlocked" else "Pro Store"})",
                color = KarmaGold,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Default", "Boy", "Girl").forEach { pack ->
                    val unlocked = pack == "Default" || inv.contains("Voice")
                    KarmaButton(
                        text = pack,
                        onClick = { viewModel.setVoicePack(pack) },
                        enabled = unlocked,
                        containerColor = if (activeVoice == pack) KarmaViolet else Color(0xFF33254D),
                        contentColor = if (activeVoice == pack) KarmaMidnight else Color.White,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Violet Wallet Transaction History
            Spacer(modifier = Modifier.height(14.dp))
            Text("🟣 Violet Wallet History", color = KarmaViolet, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            if (transactions.isEmpty()) {
                Text("Abhi koi transaction nahi hai. Missions khelo!", color = KarmaTextMuted, fontSize = 11.sp)
            } else {
                transactions.take(8).forEach { tx ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF150C28)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(tx.label, color = Color.White, fontSize = 11.sp)
                            Text(
                                text = "+₹${String.format(Locale.US, "%.2f", tx.delta)} → ₹${String.format(Locale.US, "%.2f", tx.newBalance)}",
                                color = KarmaEmerald,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Purchase History
            if (purchaseHistory.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text("🧾 Store Purchase History", color = KarmaGold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                purchaseHistory.forEach { entry ->
                    Text("• $entry", color = KarmaTextMuted, fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            KarmaButton(
                text = "BACK",
                onClick = { viewModel.navigate(GameScreen.WORLD_HUB) },
                outlined = true,
                modifier = Modifier.fillMaxWidth(),
                testTag = "inventory_back_btn"
            )
        }
    }
}

@Composable
fun ProStoreScreen(viewModel: GameViewModel) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val inv by viewModel.inventory.collectAsState()
    val billingStatus by viewModel.playBillingStatus.collectAsState()
    val playPrices by viewModel.playFormattedPrices.collectAsState()
    var pendingItem by remember { mutableStateOf<ProStoreItem?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .padding(bottom = 86.dp)
    ) {
        KarmaGlassCard(modifier = Modifier.weight(1f)) {
            Text(
                text = "🛍️ PRO FEATURES",
                color = KarmaGold,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "💳 $billingStatus",
                color = KarmaSky,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(GameData.proStoreItems, key = { it.id }) { item ->
                    val allBundleChildrenOwned = item.bundleIds.isNotEmpty() && item.bundleIds.all { inv.contains(it) }
                    val owned = inv.contains(item.id) || allBundleChildrenOwned
                    val alreadyOwnedKids = item.bundleIds.filter { inv.contains(it) }
                    val displayPrice = playPrices[item.id] ?: "₹${item.price}"

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = if (owned) Color(0xFF0E3927) else Color(0xFF201634),
                        border = BorderStroke(1.dp, if (owned) KarmaEmerald else KarmaCardBorder)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = item.icon, fontSize = 26.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${item.name} - $displayPrice",
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = item.description,
                                        color = KarmaTextMuted,
                                        fontSize = 11.sp
                                    )
                                    if (item.bundleIds.isNotEmpty()) {
                                        Text(
                                            text = if (alreadyOwnedKids.isEmpty()) {
                                                "Includes: ${item.bundleIds.joinToString(" + ")}"
                                            } else {
                                                "Already owned: ${alreadyOwnedKids.joinToString(", ")} (skipped on unlock)"
                                            },
                                            color = KarmaGold,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            KarmaButton(
                                text = if (owned) "OWNED ✅" else "BUY ($displayPrice)",
                                onClick = { pendingItem = item },
                                enabled = !owned,
                                containerColor = if (owned) KarmaEmerald else KarmaGold,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "store_buy_${item.id}"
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
                testTag = "store_back_btn"
            )
        }
    }

    pendingItem?.let { item ->
        val hasLivePlayPrice = playPrices.containsKey(item.id)
        AlertDialog(
            onDismissRequest = { pendingItem = null },
            containerColor = KarmaDeepPurple,
            titleContentColor = KarmaGold,
            textContentColor = Color.White,
            title = { Text("${item.icon} ${item.displayTitle}") },
            text = {
                Text(
                    if (hasLivePlayPrice) {
                        "${item.name} (${playPrices[item.id]}) ko Google Play Billing se kharidna hai?"
                    } else {
                        "${item.name} (₹${item.price})\n\nGoogle Play Billing connected hai par product ID '${com.example.billing.PlayBillingManager.PRODUCT_ID_MAP[item.id]}' abhi Play Console par active nahi hai. Preview ke liye 'TEST UNLOCK' dabaa sakte ho."
                    },
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val launched = viewModel.launchPlayBillingPurchase(activity, item.id)
                        if (!launched) {
                            viewModel.buyProItem(item.id)
                        }
                        pendingItem = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KarmaGold, contentColor = KarmaMidnight)
                ) {
                    Text(if (hasLivePlayPrice) "PAY WITH PLAY" else "TEST UNLOCK", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingItem = null }) {
                    Text("CANCEL", color = Color.White)
                }
            }
        )
    }
}

@Composable
fun SettingsScreen(viewModel: GameViewModel) {
    val current by viewModel.settings.collectAsState()
    var graphics by remember(current) { mutableStateOf(current.graphics) }
    var sound by remember(current) { mutableStateOf(current.soundVolume) }
    var music by remember(current) { mutableStateOf(current.musicVolume) }
    var voiceVol by remember(current) { mutableStateOf(current.voiceVolume) }
    var camSens by remember(current) { mutableStateOf(current.cameraSensitivity) }
    var ctrlSens by remember(current) { mutableStateOf(current.controlSensitivity) }
    var fpsTarget by remember(current) { mutableStateOf(current.fpsTarget) }
    var language by remember(current) { mutableStateOf(current.language) }
    var allowFriendReq by remember(current) { mutableStateOf(current.allowFriendRequests) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .padding(bottom = 86.dp)
    ) {
        KarmaGlassCard {
            Text(
                text = "⚙️ SETTINGS",
                color = KarmaGold,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black
            )
            Spacer(modifier = Modifier.height(12.dp))

            Text("Graphics Quality", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Low", "Medium", "High").forEach { option ->
                    KarmaButton(
                        text = option,
                        onClick = { graphics = option },
                        containerColor = if (graphics == option) KarmaEmerald else Color(0xFF33254D),
                        contentColor = if (graphics == option) KarmaMidnight else Color.White,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text("FPS Target", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(30, 60, 90).forEach { fps ->
                    KarmaButton(
                        text = "$fps FPS",
                        onClick = { fpsTarget = fps },
                        containerColor = if (fpsTarget == fps) KarmaSky else Color(0xFF33254D),
                        contentColor = if (fpsTarget == fps) KarmaMidnight else Color.White,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text("Sound SFX Volume: ${(sound * 100).toInt()}%", color = Color.White, fontSize = 13.sp)
            Slider(value = sound, onValueChange = { sound = it })

            Text("Music Volume: ${(music * 100).toInt()}%", color = Color.White, fontSize = 13.sp)
            Slider(value = music, onValueChange = { music = it })

            Text("Voice Announcement Volume: ${(voiceVol * 100).toInt()}%", color = Color.White, fontSize = 13.sp)
            Slider(value = voiceVol, onValueChange = { voiceVol = it })

            Text("Camera Sensitivity: ${(camSens * 100).toInt()}%", color = Color.White, fontSize = 13.sp)
            Slider(value = camSens, onValueChange = { camSens = it })

            Text("Control Sensitivity: ${(ctrlSens * 100).toInt()}%", color = Color.White, fontSize = 13.sp)
            Slider(value = ctrlSens, onValueChange = { ctrlSens = it })

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Allow Friend Requests", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Switch(
                    checked = allowFriendReq,
                    onCheckedChange = { allowFriendReq = it },
                    modifier = Modifier.testTag("settings_friend_req_switch")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text("Language", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Hindi", "English").forEach { lang ->
                    KarmaButton(
                        text = lang,
                        onClick = { language = lang },
                        containerColor = if (language == lang) KarmaViolet else Color(0xFF33254D),
                        contentColor = if (language == lang) KarmaMidnight else Color.White,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            KarmaButton(
                text = "SAVE",
                onClick = {
                    viewModel.saveSettings(
                        current.copy(
                            graphics = graphics,
                            soundVolume = sound,
                            musicVolume = music,
                            voiceVolume = voiceVol,
                            cameraSensitivity = camSens,
                            controlSensitivity = ctrlSens,
                            fpsTarget = fpsTarget,
                            language = language,
                            allowFriendRequests = allowFriendReq
                        )
                    )
                },
                containerColor = KarmaGold,
                modifier = Modifier.fillMaxWidth(),
                testTag = "settings_save_btn"
            )
            Spacer(modifier = Modifier.height(8.dp))
            KarmaButton(
                text = "LOGOUT",
                onClick = { viewModel.logout() },
                containerColor = KarmaCrimson,
                contentColor = Color.White,
                modifier = Modifier.fillMaxWidth(),
                testTag = "settings_logout_btn"
            )
            Spacer(modifier = Modifier.height(8.dp))
            KarmaButton(
                text = "BACK",
                onClick = { viewModel.navigate(GameScreen.WORLD_HUB) },
                outlined = true,
                modifier = Modifier.fillMaxWidth(),
                testTag = "settings_back_btn"
            )
        }
    }
}
