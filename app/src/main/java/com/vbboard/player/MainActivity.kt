package com.vbboard.player

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.vbboard.player.ui.VibeApp
import com.vbboard.player.ui.theme.VibeBoardTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            VibeBoardTheme {
                VibeApp(viewModel)
            }
        }
    }
}
