package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.BiometricsScreen
import com.example.ui.screens.ChildHubScreen
import com.example.ui.screens.LandingScreen
import com.example.ui.screens.ParentsHubScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: MainViewModel = viewModel()
                val currentScreen by viewModel.currentScreen.collectAsState()

                Crossfade(
                    targetState = currentScreen,
                    modifier = Modifier.fillMaxSize(),
                    label = "screen_navigation"
                ) { screen ->
                    when (screen) {
                        "landing" -> LandingScreen(viewModel = viewModel)
                        "register" -> RegisterScreen(viewModel = viewModel)
                        "biometrics" -> BiometricsScreen(viewModel = viewModel)
                        "hub" -> ChildHubScreen(viewModel = viewModel)
                        "parents" -> ParentsHubScreen(viewModel = viewModel)
                        else -> LandingScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}
