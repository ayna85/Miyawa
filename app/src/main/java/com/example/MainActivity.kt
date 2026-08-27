package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.ui.MiyawaViewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.dashboard.DashboardScreen
import com.example.ui.onboarding.WalkthroughScreen
import com.example.ui.table.SpreadsheetScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

  private val viewModel: MiyawaViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val isDarkTheme by viewModel.isDarkTheme.collectAsState()
      val currentUser by viewModel.currentUser.collectAsState()
      val currentTableId by viewModel.currentTableId.collectAsState()
      val showWalkthrough by viewModel.showWalkthrough.collectAsState()

      MyApplicationTheme(darkTheme = isDarkTheme) {
        Surface(modifier = Modifier.fillMaxSize()) {
          AnimatedContent(
            targetState = when {
              showWalkthrough -> ScreenState.WALKTHROUGH
              currentUser == null -> ScreenState.AUTH
              currentTableId != null -> ScreenState.SPREADSHEET
              else -> ScreenState.DASHBOARD
            },
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "screen_transition"
          ) { screen ->
            when (screen) {
              ScreenState.WALKTHROUGH -> WalkthroughScreen(
                onFinish = { viewModel.completeWalkthrough() }
              )
              ScreenState.AUTH -> AuthScreen(viewModel = viewModel)
              ScreenState.DASHBOARD -> DashboardScreen(viewModel = viewModel)
              ScreenState.SPREADSHEET -> SpreadsheetScreen(viewModel = viewModel)
            }
          }
        }
      }
    }
  }
}

enum class ScreenState {
  WALKTHROUGH,
  AUTH,
  DASHBOARD,
  SPREADSHEET
}

