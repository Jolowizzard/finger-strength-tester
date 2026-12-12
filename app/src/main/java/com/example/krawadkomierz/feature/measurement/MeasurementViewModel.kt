package com.example.krawadkomierz.feature.measurement

import android.annotation.SuppressLint
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.krawadkomierz.core.db.AppDatabase
import com.example.krawadkomierz.core.db.TrainingRepository
import com.example.krawadkomierz.core.designsystem.MAX_CHART_POINTS
import com.example.krawadkomierz.feature.training.TrainingTonePlayer
import com.example.krawadkomierz.feature.training.countDownSeconds
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MeasurementViewModel(
    private val config: MeasurementConfig,
    private val repository: TrainingRepository,
    private val tonePlayer: TrainingTonePlayer = TrainingTonePlayer()
) : ViewModel() {

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<MeasurementUiState> = _uiState.asStateFlow()

    private var measurementJob: Job? = null

    fun onToggleMeasurement() {
        if (_uiState.value.phase.isActive) {
            cancelMeasurement()
        } else {
            startMeasurement()
        }
    }

    fun onForceSample(forceKg: Float) {
        _uiState.update { current ->
            val isNewMax = forceKg > current.maxForceKg
            current.copy(
                currentForceKg = forceKg,
                maxForceKg = if (isNewMax) forceKg else current.maxForceKg,
                maxSampleIndex = if (isNewMax) current.sampleCount else current.maxSampleIndex,
                readings = (current.readings + forceKg).takeLast(MAX_CHART_POINTS),
                sampleCount = current.sampleCount + 1
            )
        }
    }

    fun onOpenSaveDialog() {
        _uiState.update { it.copy(isSaveDialogVisible = true) }
    }

    fun onCloseSaveDialog() {
        _uiState.update { it.copy(isSaveDialogVisible = false) }
    }

    fun onSaveTraining(name: String, notes: String?) {
        val maxForce = _uiState.value.maxForceKg
        _uiState.update { it.copy(isSaveDialogVisible = false) }

        viewModelScope.launch {
            repository.saveMaxForceTraining(
                name = name,
                notes = notes,
                maxForceValue = maxForce
            )
        }
    }

    @SuppressLint("EmptySuperCall")
    override fun onCleared() {
        measurementJob?.cancel()
        tonePlayer.release()
        super.onCleared()
    }

    private fun createInitialState() = MeasurementUiState(
        title = config.title,
        isRfd = config.isRfd
    )

    private fun startMeasurement() {
        measurementJob = viewModelScope.launch {
            _uiState.value = createInitialState().copy(isRecordingSamples = config.isRfd)
            runCountdownPhase()
            runTestPhase()
            completeMeasurement()
        }
    }

    private fun cancelMeasurement() {
        measurementJob?.cancel()
        _uiState.update {
            it.copy(
                phase = MeasurementPhase.READY,
                isRecordingSamples = false,
                secondsLeft = 0
            )
        }
    }

    private suspend fun runCountdownPhase() {
        _uiState.update { it.copy(phase = MeasurementPhase.COUNTDOWN) }
        countDownSeconds(config.countdownSeconds) { remaining ->
            _uiState.update { it.copy(secondsLeft = remaining) }
            tonePlayer.playCountdownTick()
        }
    }

    private suspend fun runTestPhase() {
        tonePlayer.playPhaseStart()
        _uiState.update { current ->
            current.copy(
                phase = MeasurementPhase.MEASURING,
                isRecordingSamples = true,
                signalSampleIndex = current.sampleCount
            )
        }
        countDownSeconds(config.testSeconds) { remaining ->
            _uiState.update { it.copy(secondsLeft = remaining) }
        }
    }

    private fun completeMeasurement() {
        tonePlayer.playPhaseEnd()
        _uiState.update {
            it.copy(
                phase = MeasurementPhase.COMPLETED,
                isRecordingSamples = false,
                secondsLeft = 0
            )
        }
    }

    companion object {
        fun provideFactory(
            config: MeasurementConfig,
            context: Context
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val db = AppDatabase.getDatabase(context.applicationContext)
                MeasurementViewModel(
                    config = config,
                    repository = TrainingRepository(db.trainingDao())
                )
            }
        }
    }
}