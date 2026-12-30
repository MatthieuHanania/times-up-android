package com.timesup.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.timesup.app.ui.screens.HomeScreen
import com.timesup.app.ui.theme.TimesUpTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TimesUpTheme {
                HomeScreen(onNewGameClick = {})
            }
        }
    }
}
