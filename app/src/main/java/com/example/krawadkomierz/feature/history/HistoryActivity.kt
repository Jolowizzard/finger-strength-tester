package com.example.krawadkomierz.feature.history

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.krawadkomierz.core.db.AppDatabase
import com.example.krawadkomierz.core.db.HistoryViewModel
import com.example.krawadkomierz.core.db.TrainingRepository
import com.example.krawadkomierz.core.designsystem.ui.theme.KrawądkomierzTheme

class HistoryActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KrawądkomierzTheme {
                val viewModel: HistoryViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer {
                            val db = AppDatabase.getDatabase(applicationContext)
                            HistoryViewModel(TrainingRepository(db.trainingDao()))
                        }
                    }
                )
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    HistoryScreen(
                        modifier = Modifier.padding(innerPadding),
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}