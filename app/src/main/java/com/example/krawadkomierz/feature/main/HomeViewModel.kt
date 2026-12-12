package com.example.krawadkomierz.feature.main

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.krawadkomierz.core.db.AppDatabase
import com.example.krawadkomierz.core.db.TrainingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: TrainingRepository
) : ViewModel() {

    private val dismissedInSession = MutableStateFlow(false)

    val shouldShowInfoDialog: StateFlow<Boolean> = combine(
        repository.infoDialogStatus,
        dismissedInSession
    ) { dbShowDialog, dismissed ->
        (dbShowDialog == true) && !dismissed
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = false
    )

    fun dismissInfoDialogForSession() {
        dismissedInSession.value = true
    }

    fun deactivateInfoDialogForever() {
        dismissedInSession.value = true
        viewModelScope.launch {
            repository.deactivateInfoDialog()
        }
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val db = AppDatabase.getDatabase(context.applicationContext)
                HomeViewModel(TrainingRepository(db.trainingDao()))
            }
        }
    }
}