package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import com.example.auth.attemptAutoSignIn
import com.example.auth.getAppSigningFingerprint
import com.example.auth.onGoogleSignInClicked
import com.example.model.GameData
import com.example.ui.components.KarmaButton
import com.example.ui.components.KarmaGlassCard
import com.example.ui.theme.*
import com.example.viewmodel.GameScreen
import com.example.viewmodel.GameViewModel

@Composable
fun GoogleAuthWelcomeScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = { }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_village_lobby),
            contentDescription = "World of Karma village scene",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            KarmaMidnight.copy(alpha = 0.65f),
                            KarmaDeepPurple.copy(alpha = 0.72f),
                            KarmaMidnight.copy(alpha = 0.94f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            KarmaGlassCard(borderColor = KarmaGold.copy(alpha = 0.55f)) {
                Text(
                    text = "WORLD OF KARMA",
                    color = KarmaGold,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Play Your Role Safe Because Karma Always Returns Back",
                    color = Color.White,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Cloud Save  •  Live Friends  •  Squad Rooms  •  Play Billing",
                    color = KarmaEmerald,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(22.dp))

                Button(
                    onClick = {
                        errorMsg = null
                        isLoading = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            scope = scope,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMsg = msg
                            },
                            onAuthCancelled = {
                                isLoading = false
                            }
                        )
                    },
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KarmaGold,
                        contentColor = KarmaMidnight
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("google_sign_in_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = KarmaMidnight,
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Text(
                            text = "🔐 Sign in with Google",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                    }
                }

                if (errorMsg != null) {
                    val isShaError = errorMsg.orEmpty().contains("SHA-1", ignoreCase = true)
                    val appSha1 = remember(isShaError) {
                        if (isShaError) getAppSigningFingerprint(context, "SHA-1") else null
                    }
                    val appSha256 = remember(isShaError) {
                        if (isShaError) getAppSigningFingerprint(context, "SHA-256") else null
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = KarmaCrimson.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, KarmaCrimson.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = errorMsg.orEmpty(),
                                color = Color(0xFFFFB4B4),
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.testTag("google_sign_in_error_text")
                            )
                            if (isShaError && (appSha1 != null || appSha256 != null)) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (appSha1 != null) {
                                        Button(
                                            onClick = {
                                                val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                cb.setPrimaryClip(ClipData.newPlainText("APK SHA-1", appSha1))
                                                Toast.makeText(context, "SHA-1 copied!", Toast.LENGTH_SHORT).show()
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = KarmaGold,
                                                contentColor = KarmaMidnight
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("copy_sha1_button"),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                                        ) {
                                            Text("COPY SHA-1", fontSize = 10.sp, fontWeight = FontWeight.Black)
                                        }
                                    }
                                    if (appSha256 != null) {
                                        Button(
                                            onClick = {
                                                val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                cb.setPrimaryClip(ClipData.newPlainText("APK SHA-256", appSha256))
                                                Toast.makeText(context, "SHA-256 copied!", Toast.LENGTH_SHORT).show()
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = KarmaViolet,
                                                contentColor = KarmaMidnight
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("copy_sha256_button"),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                                        ) {
                                            Text("COPY SHA-256", fontSize = 10.sp, fontWeight = FontWeight.Black)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "10 Levels  |  100 Missions  |  3 Worlds  |  Cloud Multiplayer",
                    color = KarmaTextMuted,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun WelcomeScreen(viewModel: GameViewModel) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_village_lobby),
            contentDescription = "World of Karma village scene",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            KarmaMidnight.copy(alpha = 0.65f),
                            KarmaDeepPurple.copy(alpha = 0.72f),
                            KarmaMidnight.copy(alpha = 0.94f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            KarmaGlassCard(borderColor = KarmaGold.copy(alpha = 0.55f)) {
                Text(
                    text = "WORLD OF KARMA",
                    color = KarmaGold,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Play Your Role Safe Because Karma Always Returns Back",
                    color = Color.White,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(22.dp))
                KarmaButton(
                    text = "ENTER WORLD",
                    onClick = { viewModel.navigate(GameScreen.WORLD_HUB) },
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = KarmaGold,
                    testTag = "welcome_enter_button"
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "10 Levels  |  100 Missions  |  3 Worlds  |  Cloud Multiplayer",
                    color = KarmaTextMuted,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun CreateProfileScreen(viewModel: GameViewModel) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    val errorMsg by viewModel.createError.collectAsState()
    val successMsg by viewModel.createSuccess.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        KarmaGlassCard {
            Text(
                text = "CREATE PROFILE",
                color = KarmaGold,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(16.dp))

            KarmaTextField(
                value = username,
                onValueChange = { username = it },
                label = "Username",
                testTag = "create_username_input"
            )
            Spacer(modifier = Modifier.height(10.dp))
            KarmaTextField(
                value = password,
                onValueChange = { password = it },
                label = "Password",
                isPassword = true,
                testTag = "create_password_input"
            )
            Spacer(modifier = Modifier.height(10.dp))
            KarmaTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = "Confirm Password",
                isPassword = true,
                testTag = "create_confirm_input"
            )

            if (errorMsg != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = errorMsg.orEmpty(),
                    color = KarmaCrimson,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (successMsg != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = successMsg.orEmpty(),
                    color = KarmaEmerald,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
            KarmaButton(
                text = "CREATE ACCOUNT",
                onClick = { viewModel.createAccount(username, password, confirmPassword) },
                modifier = Modifier.fillMaxWidth(),
                containerColor = KarmaGold,
                testTag = "create_submit_button"
            )
            Spacer(modifier = Modifier.height(8.dp))
            KarmaButton(
                text = "BACK",
                onClick = { viewModel.navigate(GameScreen.WELCOME) },
                modifier = Modifier.fillMaxWidth(),
                outlined = true,
                testTag = "create_back_button"
            )
        }
    }
}

@Composable
fun LoginScreen(viewModel: GameViewModel) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showRecovery by remember { mutableStateOf(false) }
    var recoverUser by remember { mutableStateOf("") }
    var recoverPass by remember { mutableStateOf("") }
    val errorMsg by viewModel.loginError.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        KarmaGlassCard {
            Text(
                text = "LOGIN",
                color = KarmaGold,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(16.dp))

            KarmaTextField(
                value = username,
                onValueChange = { username = it },
                label = "Username",
                testTag = "login_username_input"
            )
            Spacer(modifier = Modifier.height(10.dp))
            KarmaTextField(
                value = password,
                onValueChange = { password = it },
                label = "Password",
                isPassword = true,
                testTag = "login_password_input"
            )

            if (errorMsg != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = errorMsg.orEmpty(),
                    color = KarmaCrimson,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            TextButton(
                onClick = {
                    recoverUser = username
                    recoverPass = ""
                    showRecovery = true
                },
                modifier = Modifier
                    .align(Alignment.End)
                    .heightIn(min = 48.dp)
                    .testTag("login_forgot_password_btn")
            ) {
                Text(
                    text = "Forgot Password?",
                    color = KarmaViolet,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            KarmaButton(
                text = "LOGIN",
                onClick = { viewModel.login(username, password) },
                modifier = Modifier.fillMaxWidth(),
                containerColor = KarmaGold,
                testTag = "login_submit_button"
            )
            Spacer(modifier = Modifier.height(8.dp))
            KarmaButton(
                text = "BACK",
                onClick = { viewModel.navigate(GameScreen.WELCOME) },
                modifier = Modifier.fillMaxWidth(),
                outlined = true,
                testTag = "login_back_button"
            )
        }
    }

    if (showRecovery) {
        AlertDialog(
            onDismissRequest = { showRecovery = false },
            containerColor = KarmaDeepPurple,
            titleContentColor = KarmaGold,
            textContentColor = Color.White,
            title = { Text("Account Recovery", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Apna username aur naya password likho (local account reset):",
                        fontSize = 12.sp,
                        color = KarmaTextMuted
                    )
                    KarmaTextField(
                        value = recoverUser,
                        onValueChange = { recoverUser = it },
                        label = "Username",
                        testTag = "recover_username_input"
                    )
                    KarmaTextField(
                        value = recoverPass,
                        onValueChange = { recoverPass = it },
                        label = "New Password (4+ chars)",
                        isPassword = true,
                        testTag = "recover_password_input"
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.recoverAccount(recoverUser, recoverPass)
                        showRecovery = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KarmaGold,
                        contentColor = KarmaMidnight
                    ),
                    modifier = Modifier.testTag("recover_confirm_btn")
                ) {
                    Text("RESET PASSWORD", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRecovery = false }) {
                    Text("CANCEL", color = Color.White)
                }
            }
        )
    }
}

@Composable
private fun KarmaTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    isPassword: Boolean = false,
    testTag: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = KarmaGold,
            unfocusedBorderColor = KarmaCardBorder,
            focusedContainerColor = Color(0xFF0E0521),
            unfocusedContainerColor = Color(0xFF0E0521),
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedLabelColor = KarmaGold,
            unfocusedLabelColor = KarmaTextMuted
        )
    )
}

@Composable
fun LoadingAssetsScreen(viewModel: GameViewModel) {
    val pct by viewModel.loadPercent.collectAsState()
    val statusText by viewModel.loadStatusText.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_village_lobby),
            contentDescription = "Loading village world",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(KarmaMidnight.copy(alpha = 0.82f))
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            KarmaGlassCard(borderColor = KarmaEmerald.copy(alpha = 0.55f)) {
                Text(
                    text = "Downloading your assets...",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "$pct%",
                    color = KarmaGold,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Black
                )
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF2D2140))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth((pct / 100f).coerceIn(0.01f, 1f))
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF00E676), Color(0xFFAEEA00))
                                )
                            )
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = statusText,
                    color = KarmaTextMuted,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun CharacterSelectionScreen(viewModel: GameViewModel) {
    val selectedIndex by viewModel.selectedFamilyIndex.collectAsState()
    val selectedGender by viewModel.selectedGender.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "BE THE SON",
            color = KarmaGold,
            fontSize = 26.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp
        )
        Text(
            text = "Select family pair & your role (Female / Male)",
            color = KarmaTextMuted,
            fontSize = 12.sp
        )
        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(GameData.parentCouples) { idx, couple ->
                val isSelected = idx == selectedIndex
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { viewModel.selectFamilyAndGender(idx, selectedGender) }
                        .testTag("family_card_${couple.id}"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) Color(0xFF143528) else Color(0xFF201634),
                    border = BorderStroke(
                        width = if (isSelected) 2.5.dp else 1.dp,
                        color = if (isSelected) KarmaEmerald else KarmaCardBorder
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    modifier = Modifier.size(40.dp),
                                    shape = CircleShape,
                                    color = if (isSelected) KarmaEmerald.copy(alpha = 0.25f) else Color(0xFF2E2247),
                                    border = BorderStroke(1.dp, if (isSelected) KarmaEmerald else KarmaViolet.copy(alpha = 0.5f))
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = if (isSelected && selectedGender == "Female") "👧" else "👦",
                                            fontSize = 20.sp
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "${couple.id}. ${couple.femaleName} (F) & ${couple.maleName} (M)",
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (isSelected) "Playing as: $selectedGender • Family ${couple.id}" else "Family ${couple.id}",
                                        color = if (isSelected) KarmaEmerald else KarmaTextMuted,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            if (isSelected) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = KarmaEmerald
                                ) {
                                    Text(
                                        text = "SELECTED",
                                        color = KarmaMidnight,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        if (isSelected) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("Female" to "👩 Female", "Male" to "👨 Male").forEach { (genderKey, label) ->
                                    val gSel = selectedGender == genderKey
                                    KarmaButton(
                                        text = label,
                                        onClick = { viewModel.selectFamilyAndGender(idx, genderKey) },
                                        containerColor = if (gSel) KarmaGold else Color(0xFF2B2042),
                                        contentColor = if (gSel) KarmaMidnight else Color.White,
                                        modifier = Modifier.weight(1f),
                                        testTag = "gender_${genderKey.lowercase()}_${couple.id}"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        KarmaButton(
            text = "CONTINUE ➡️",
            onClick = { viewModel.continueToWorld() },
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
            containerColor = KarmaGold,
            testTag = "char_continue_button"
        )
    }
}
