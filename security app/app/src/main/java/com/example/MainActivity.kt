package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.ui.screens.GateDashboardScreen
import com.example.ui.screens.QRScannerScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.GateViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: GateViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                var currentScreen by remember { mutableStateOf(Screen.Dashboard) }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    when (currentScreen) {
                        Screen.Dashboard -> {
                            GateDashboardScreen(
                                viewModel = viewModel,
                                onNavigateToScanner = {
                                    currentScreen = Screen.Scanner
                                },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        Screen.Scanner -> {
                            QRScannerScreen(
                                viewModel = viewModel,
                                onBack = {
                                    currentScreen = Screen.Dashboard
                                },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }
                }
            }
        }
    }
}

enum class Screen {
    Dashboard,
    Scanner
}
