package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ReaderScreen
import com.example.ui.screens.SampleDocsScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.DocumentViewModel
import com.example.ui.viewmodel.ReaderScreenState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: DocumentViewModel = viewModel()
                val state by viewModel.uiState.collectAsState()

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    when (state.currentScreen) {
                        ReaderScreenState.HOME -> HomeScreen(viewModel)
                        ReaderScreenState.SAMPLES -> SampleDocsScreen(viewModel)
                        ReaderScreenState.READER -> ReaderScreen(viewModel)
                    }
                }
            }
        }
    }
}
