package com.example.krawadkomierz.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.krawadkomierz.core.designsystem.ui.theme.KrawadkomierzTheme
import com.example.krawadkomierz.feature.main.App

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KrawadkomierzTheme {
                App()
            }
        }
    }
}