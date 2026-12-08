package com.rsp.vokalmix

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.rsp.vokalmix.data.VocalPreferences
import com.rsp.vokalmix.data.VocalSettings
import com.rsp.vokalmix.ui.screens.MainScreen
import com.rsp.vokalmix.ui.screens.SettingsScreen
import com.rsp.vokalmix.ui.theme.RspVokalmixTheme
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(private val preferences: VocalPreferences) : ViewModel() {
    val settings: StateFlow<VocalSettings> = preferences.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = VocalSettings()
    )

    fun updateSettings(newSettings: VocalSettings) {
        viewModelScope.launch {
            preferences.saveSettings(newSettings)
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val vocalPreferences = VocalPreferences(applicationContext)
        val viewModel = MainViewModel(vocalPreferences)

        setContent {
            RspVokalmixTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val navController = rememberNavController()
                    val settings by viewModel.settings.collectAsStateWithLifecycle()

                    NavHost(navController = navController, startDestination = "main") {
                        composable("main") {
                            MainScreen(
                                settings = settings,
                                onUpdateSettings = { viewModel.updateSettings(it) },
                                onNavigateToSettings = { navController.navigate("settings") }
                            )
                        }
                        composable("settings") {
                            SettingsScreen(
                                settings = settings,
                                onUpdateSettings = { viewModel.updateSettings(it) },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
