package com.example.krawadkomierz.core.db

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class HistoryMode(val label: String) {
    MAX_FORCE("Pomiary siły maksymalnej"),
    REPEATERS("Repeaters")
}
class HistoryViewModel (private val repository: TrainingRepository) : ViewModel() {
    private val _selectedMode = MutableStateFlow(HistoryMode.MAX_FORCE)
    val selectedMode: StateFlow<HistoryMode> = _selectedMode.asStateFlow()
    val maxForcePoints: Flow<List<MaxForcePoint>> = repository.maxForcePoints
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(500),
            initialValue = emptyList()
        )

    private val _dismissedInSession = MutableStateFlow(false)


    val shouldShowInfoDialog: StateFlow<Boolean> = combine(
        repository.infoDialogStatus,
        _dismissedInSession
    ) { dbShowDialog, dismissedInSession ->
        (dbShowDialog == true) && !dismissedInSession
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false //
    )

    fun dismissInfoDialogForSession() {
        _dismissedInSession.value = true
    }

    fun deactivateInfoDialogForever() {
        _dismissedInSession.value = true
        viewModelScope.launch {
            repository.deactivateInfoDialog()
        }
    }

    fun selectMode(mode: HistoryMode){
        _selectedMode.value = mode
    }
    fun saveMaxForceTraining(name: String, notes: String?, maxForceValue: Float) {
        viewModelScope.launch {
            repository.saveMaxForceTraining(name, notes, maxForceValue)
        }
    }

    fun deleteSession(sessionId: Long) {
        viewModelScope.launch {
            repository.deleteTrainingSession(sessionId)
        }
    }
}