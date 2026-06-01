package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.NasheetViewModel
import com.example.ui.NasheetViewModelFactory
import com.example.ui.navigation.MainAppNavigation
import com.example.ui.screens.NasheetTTS
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    private val viewModel: NasheetViewModel by viewModels {
        NasheetViewModelFactory(NasheetApplication.instance.repository)
    }

    private var tts: NasheetTTS? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        tts = NasheetTTS(applicationContext)
        setContent {
            MyApplicationTheme {
                MainAppNavigation(viewModel = viewModel, tts = tts)
            }
        }
    }

    override fun onDestroy() {
        try { tts?.shutdown() } catch (_: Exception) {}
        tts = null
        super.onDestroy()
    }
}
