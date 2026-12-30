package com.timesup.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.timesup.app.ui.GameViewModel
import com.timesup.app.ui.navigation.TimesUpNavHost
import com.timesup.app.ui.theme.TimesUpTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as TimesUpApplication
        setContent {
            TimesUpTheme {
                val gameViewModel: GameViewModel = viewModel(
                    factory = app.container.gameViewModelFactory(),
                )
                TimesUpNavHost(viewModel = gameViewModel)
            }
        }
    }
}
