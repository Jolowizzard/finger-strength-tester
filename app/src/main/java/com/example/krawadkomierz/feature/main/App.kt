package com.example.krawadkomierz.feature.main

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.krawadkomierz.feature.history.HistoryActivity
import com.example.krawadkomierz.core.db.AppDatabase
import com.example.krawadkomierz.core.db.HistoryViewModel
import com.example.krawadkomierz.core.db.TrainingRepository

enum class Screen { HOME, RFD, MAX_FORCE, REPEATERS, SETTINGS }

@Composable
fun App()
{
    val currentScreen = remember { mutableStateOf(Screen.HOME) }

    val context = LocalContext.current
    val settings = remember { mutableStateOf(loadSettings(context)) }
    val viewModel: HistoryViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val db = AppDatabase.getDatabase(context)
                HistoryViewModel(TrainingRepository(db.trainingDao()))
            }
        },
    )
    BackHandler(enabled = currentScreen.value != Screen.HOME) {
        currentScreen.value = Screen.HOME
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentScreen.value != Screen.SETTINGS,
                    onClick = { currentScreen.value = Screen.HOME },
                    icon = { Text("🧗‍♀️") },
                    label = { Text("Testy") },
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { context.startActivity(Intent(context, HistoryActivity::class.java)) },
                    icon = { Text("🗓️") },
                    label = { Text("Historia") },
                )
                NavigationBarItem(
                    selected = currentScreen.value == Screen.SETTINGS,
                    onClick = { currentScreen.value = Screen.SETTINGS },
                    icon = { Text("⚙️") },
                    label = { Text("Ustawienia") },
                )
            }
        },
    content = { innerPadding ->
        val screenModifier = Modifier.padding(innerPadding)
        when (currentScreen.value) {
            Screen.HOME -> HomeScreen(
                onTestClick = { screen -> currentScreen.value = screen },
                modifier = screenModifier,
                viewModel = viewModel,
            )
            Screen.RFD -> MeasurementScreen(
                title = "RFD",
                isRfd = true,
                countdownSeconds = settings.value.countdownSeconds,
                testSeconds = settings.value.rfdTestSeconds,
                modifier = screenModifier,
                viewModel = viewModel,
            )
            Screen.MAX_FORCE -> MeasurementScreen(
                title = "Max Force",
                isRfd = false,
                countdownSeconds = settings.value.countdownSeconds,
                testSeconds = settings.value.maxTestSeconds,
                modifier = screenModifier,
                viewModel = viewModel,
            )
            Screen.REPEATERS -> RepeatersScreen(
                settings = settings.value,
                modifier = screenModifier,
            )

            Screen.SETTINGS -> SettingsScreen(
                settings = settings.value,
                onSettingsChange = { newSettings ->
                    settings.value = newSettings
                    saveSettings(context, newSettings)
                },
                modifier = screenModifier,
            )
        }
    }
)
}