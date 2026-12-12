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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.krawadkomierz.feature.history.HistoryActivity
import com.example.krawadkomierz.feature.measurement.MeasurementConfig
import com.example.krawadkomierz.feature.measurement.MeasurementScreen
import com.example.krawadkomierz.feature.repeaters.RepeatersScreen
import com.example.krawadkomierz.feature.settings.SettingsScreen
import com.example.krawadkomierz.feature.settings.loadSettings
import com.example.krawadkomierz.feature.settings.saveSettings

enum class Screen { HOME, RFD, MAX_FORCE, REPEATERS, SETTINGS }

@Composable
fun App() {
    var currentScreen by remember { mutableStateOf(Screen.HOME) }
    val context = LocalContext.current
    var settings by remember { mutableStateOf(loadSettings(context)) }

    BackHandler(enabled = currentScreen != Screen.HOME) {
        currentScreen = Screen.HOME
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentScreen != Screen.SETTINGS,
                    onClick = { currentScreen = Screen.HOME },
                    icon = { Text("🧗‍♀️") },
                    label = { Text("Testy") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { context.startActivity(Intent(context, HistoryActivity::class.java)) },
                    icon = { Text("🗓️") },
                    label = { Text("Historia") }
                )
                NavigationBarItem(
                    selected = currentScreen == Screen.SETTINGS,
                    onClick = { currentScreen = Screen.SETTINGS },
                    icon = { Text("⚙️") },
                    label = { Text("Ustawienia") }
                )
            }
        }
    ) { innerPadding ->
        val screenModifier = Modifier.padding(innerPadding)

        when (currentScreen) {
            Screen.HOME -> HomeScreen(
                onTestClick = { screen -> currentScreen = screen },
                modifier = screenModifier
            )

            Screen.RFD -> MeasurementScreen(
                config = MeasurementConfig(
                    title = "RFD",
                    isRfd = true,
                    countdownSeconds = settings.countdownSeconds,
                    testSeconds = settings.rfdTestSeconds
                ),
                modifier = screenModifier
            )

            Screen.MAX_FORCE -> MeasurementScreen(
                config = MeasurementConfig(
                    title = "Max Force",
                    isRfd = false,
                    countdownSeconds = settings.countdownSeconds,
                    testSeconds = settings.maxTestSeconds
                ),
                modifier = screenModifier
            )

            Screen.REPEATERS -> RepeatersScreen(
                settings = settings,
                modifier = screenModifier
            )

            Screen.SETTINGS -> SettingsScreen(
                settings = settings,
                onSettingsChange = { newSettings ->
                    settings = newSettings
                    saveSettings(context, newSettings)
                },
                modifier = screenModifier
            )
        }
    }
}