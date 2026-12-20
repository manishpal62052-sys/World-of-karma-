package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.GameScreen
import com.example.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val gameViewModel: GameViewModel = viewModel()
                val currentScreen by gameViewModel.currentScreen.collectAsState()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        when (currentScreen) {
                            GameScreen.REGISTER -> {
                                AuthScreen(viewModel = gameViewModel, isRegister = true)
                            }
                            GameScreen.LOGIN -> {
                                AuthScreen(viewModel = gameViewModel, isRegister = false)
                            }
                            GameScreen.DOWNLOAD_ASSETS -> {
                                DownloadScreen(viewModel = gameViewModel)
                            }
                            GameScreen.PARENT_SELECTION -> {
                                ParentSelectionScreen(viewModel = gameViewModel)
                            }
                            GameScreen.EXPLORE_MEMBERS -> {
                                ExploreMembersScreen(viewModel = gameViewModel)
                            }
                            GameScreen.OUTSIDE_HOUSE -> {
                                OutsideHouseScreen(viewModel = gameViewModel)
                            }
                            GameScreen.PRO_FEATURE_MENU -> {
                                ProFeatureScreen(viewModel = gameViewModel)
                            }
                            GameScreen.CRYING_BOY -> {
                                CryingBoyEventScreen(viewModel = gameViewModel)
                            }
                            GameScreen.TASK_STAGE -> {
                                TaskScreen(viewModel = gameViewModel)
                            }
                            GameScreen.WORLD_ENDING -> {
                                WorldEndingScreen(viewModel = gameViewModel)
                            }
                            GameScreen.SHOP_CAR -> {
                                ShopCarScreen(viewModel = gameViewModel)
                            }
                        }
                    }
                }
            }
            }
        }
    }
