package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.signOutWithCleanup
import com.example.firebase.KarmaCloudRepository
import com.example.ui.components.KarmaFloatingControls
import com.example.ui.components.KarmaScreenBackdrop
import com.example.ui.components.KarmaToastBanner
import com.example.ui.components.KarmaTopHud
import com.example.ui.screens.AllMissionsScreen
import com.example.ui.screens.CharacterSelectionScreen
import com.example.ui.screens.CreateProfileScreen
import com.example.ui.screens.FriendsScreen
import com.example.ui.screens.GoogleAuthWelcomeScreen
import com.example.ui.screens.InventoryScreen
import com.example.ui.screens.LoadingAssetsScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MissionGameScreen
import com.example.ui.screens.ProStoreScreen
import com.example.ui.screens.ReadyCheckScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TeamExploreScreen
import com.example.ui.screens.VillageExplorationScreen
import com.example.ui.screens.VoiceChatScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.screens.WorldEndingResultScreen
import com.example.ui.screens.WorldHubScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.GameScreen
import com.example.viewmodel.GameViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                AppContent()
            }
        }
    }
}

@Composable
private fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        KarmaScreenBackdrop {
            GoogleAuthWelcomeScreen(
                onAuthSuccess = { currentUser = Firebase.auth.currentUser }
            )
        }
    } else {
        val uid = user.uid
        val displayName = user.displayName
            ?.substringBefore(" ")
            ?.take(20)
            ?: user.email?.substringBefore("@")?.take(20)
            ?: "PLAYER"

        key(uid) {
            AuthenticatedGameHost(
                currentUserId = uid,
                initialDisplayName = displayName,
                onSignedOut = { currentUser = null }
            )
        }
    }
}

@Composable
private fun AuthenticatedGameHost(
    currentUserId: String,
    initialDisplayName: String,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val gameViewModel: GameViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                GameViewModel(
                    application = app,
                    cloudRepo = KarmaCloudRepository(db),
                    currentUserId = currentUserId,
                    initialDisplayName = initialDisplayName
                )
            }
        }
    )

    DisposableEffect(gameViewModel, credentialManager) {
        gameViewModel.onRequestSignOut = {
            signOutWithCleanup(
                credentialManager = credentialManager,
                scope = scope,
                beforeSignOut = { gameViewModel.prepareForSignOut() },
                onSignOutComplete = onSignedOut
            )
        }
        onDispose {
            gameViewModel.onRequestSignOut = null
        }
    }

    val currentScreen by gameViewModel.currentScreen.collectAsState()
    val wallet by gameViewModel.wallet.collectAsState()
    val level by gameViewModel.level.collectAsState()
    val best by gameViewModel.best.collectAsState()
    val better by gameViewModel.better.collectAsState()
    val username by gameViewModel.currentUser.collectAsState()
    val bannerMsg by gameViewModel.bannerMessage.collectAsState()
    val bannerIsError by gameViewModel.bannerIsError.collectAsState()
    val isRunning by gameViewModel.isRunning.collectAsState()

    BackHandler(
        enabled = currentScreen != GameScreen.WELCOME && currentScreen != GameScreen.WORLD_HUB
    ) {
        gameViewModel.handleBackPressed()
    }

    val showFloatingControls = currentScreen in setOf(
        GameScreen.WORLD_HUB,
        GameScreen.TEAM_EXPLORE,
        GameScreen.FRIENDS,
        GameScreen.VOICE_CHAT,
        GameScreen.READY_CHECK,
        GameScreen.MISSION_GAME,
        GameScreen.ALL_MISSIONS,
        GameScreen.INVENTORY,
        GameScreen.PRO_STORE,
        GameScreen.SETTINGS
    )

    KarmaScreenBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            KarmaTopHud(
                wallet = wallet,
                level = level,
                best = best,
                better = better,
                username = username
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                Crossfade(targetState = currentScreen, label = "screen_crossfade") { screen ->
                    when (screen) {
                        GameScreen.WELCOME -> WelcomeScreen(gameViewModel)
                        GameScreen.CREATE_PROFILE -> CreateProfileScreen(gameViewModel)
                        GameScreen.LOGIN -> LoginScreen(gameViewModel)
                        GameScreen.LOADING_ASSETS -> LoadingAssetsScreen(gameViewModel)
                        GameScreen.CHARACTER_SELECTION -> CharacterSelectionScreen(gameViewModel)
                        GameScreen.WORLD_HUB -> WorldHubScreen(gameViewModel)
                        GameScreen.VILLAGE_EXPLORATION -> VillageExplorationScreen(gameViewModel)
                        GameScreen.TEAM_EXPLORE -> TeamExploreScreen(gameViewModel)
                        GameScreen.FRIENDS -> FriendsScreen(gameViewModel)
                        GameScreen.VOICE_CHAT -> VoiceChatScreen(gameViewModel)
                        GameScreen.READY_CHECK -> ReadyCheckScreen(gameViewModel)
                        GameScreen.MISSION_GAME -> MissionGameScreen(gameViewModel)
                        GameScreen.WORLD_ENDING -> WorldEndingResultScreen(gameViewModel)
                        GameScreen.ALL_MISSIONS -> AllMissionsScreen(gameViewModel)
                        GameScreen.INVENTORY -> InventoryScreen(gameViewModel)
                        GameScreen.PRO_STORE -> ProStoreScreen(gameViewModel)
                        GameScreen.SETTINGS -> SettingsScreen(gameViewModel)
                    }
                }

                KarmaToastBanner(
                    message = bannerMsg,
                    isError = bannerIsError,
                    onDismiss = { gameViewModel.dismissBanner() },
                    modifier = Modifier.align(Alignment.TopCenter)
                )

                if (showFloatingControls) {
                    KarmaFloatingControls(
                        isRunning = isRunning,
                        onJoystickClick = { gameViewModel.navigate(GameScreen.VILLAGE_EXPLORATION) },
                        onJumpClick = { gameViewModel.triggerJump() },
                        onRunClick = { gameViewModel.toggleRun() },
                        onMissionClick = { gameViewModel.navigate(GameScreen.MISSION_GAME) },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }
    }
}
