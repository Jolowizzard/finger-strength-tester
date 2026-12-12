package com.example.krawadkomierz.feature.history

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.krawadkomierz.core.db.AppDatabase
import com.example.krawadkomierz.core.db.MaxForcePoint
import com.example.krawadkomierz.core.db.TrainingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HistoryViewModel (
    private val repository: TrainingRepository
) : ViewModel() {

    private val selectedMode = MutableStateFlow(HistoryMode.MAX_FORCE)
    private val selectedPointId = MutableStateFlow<Long?>(null)
    private val pointToDelete = MutableStateFlow<MaxForcePoint?>(null)
    private var hasInitializedSelection = false

    private val pointsFlow = repository.maxForcePoints
        .onEach { points ->
            if (!hasInitializedSelection && points.isNotEmpty()) {
                selectedPointId.value = points.last().sessionId
                hasInitializedSelection = true
            }
        }

    val uiState: StateFlow<HistoryUiState> = combine(
        selectedMode,
        pointsFlow,
        selectedPointId,
        pointToDelete
    ) { mode, points, currentSelectedId, pendingDelete ->
        HistoryUiState(
            selectedMode = mode,
            points = points,
            selectedPoint = points.find { it.sessionId == currentSelectedId },
            pointToDelete = pendingDelete
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HistoryUiState()
    )

    fun onSelectMode(mode: HistoryMode) {
        selectedMode.value = mode
    }

    fun onSelectPoint(point: MaxForcePoint) {
        selectedPointId.value = point.sessionId
    }

    fun onRequestDelete(point: MaxForcePoint) {
        pointToDelete.value = point
    }

    fun onDismissDelete() {
        pointToDelete.value = null
    }

    fun onConfirmDelete() {
        val target = pointToDelete.value ?: return
        pointToDelete.value = null

        if (selectedPointId.value == target.sessionId) {
            selectedPointId.value = null
        }

        viewModelScope.launch {
            repository.deleteTrainingSession(target.sessionId)
        }
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val db = AppDatabase.getDatabase(context.applicationContext)
                HistoryViewModel(TrainingRepository(db.trainingDao()))
            }
        }
    }
}