package com.example.krawadkomierz.feature.repeaters

import android.annotation.SuppressLint
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.krawadkomierz.feature.settings.AppSettings
import com.example.krawadkomierz.core.designsystem.MAX_CHART_POINTS
import com.example.krawadkomierz.feature.training.TrainingTonePlayer
import com.example.krawadkomierz.feature.training.countDownSeconds
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RepeatersViewModel(
    private val settings: AppSettings,
    private val tonePlayer: TrainingTonePlayer = TrainingTonePlayer()
) : ViewModel() {

    private val targetZone = ForceTargetZone.fromSettings(settings)

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<RepeatersUiState> = _uiState.asStateFlow()

    private var trainingJob: Job? = null

    fun onToggleTraining() {
        if (_uiState.value.phase.isActive) {
            stopTraining()
        } else {
            startTraining()
        }
    }

    fun onForceSample(forceKg: Float) {
        _uiState.update { current ->
            val isWorkPhase = current.phase == TrainingPhase.WORK
            val isInTargetZone = targetZone.evaluate(forceKg) == ForceZoneStatus.IN_ZONE

            current.copy(
                currentForceKg = forceKg,
                readings = (current.readings + forceKg).takeLast(MAX_CHART_POINTS),
                totalSamples = current.totalSamples + 1,
                workSamples = if (isWorkPhase) current.workSamples + 1 else current.workSamples,
                goodSamples = if (isWorkPhase && isInTargetZone) current.goodSamples + 1 else current.goodSamples
            )
        }
    }

    @SuppressLint("EmptySuperCall")
    override fun onCleared() {
        trainingJob?.cancel()
        tonePlayer.release()
        super.onCleared()
    }

    private fun createInitialState() = RepeatersUiState(
        targetZone = targetZone,
        totalRepetitions = settings.repetitions
    )

    private fun startTraining() {
        trainingJob = viewModelScope.launch {
            _uiState.value = createInitialState()
            runCountdownPhase()
            runRepetitionsLoop()
            completeTraining()
        }
    }

    private fun stopTraining() {
        trainingJob?.cancel()
        completeTraining()
    }

    private suspend fun runCountdownPhase() {
        _uiState.update { it.copy(phase = TrainingPhase.COUNTDOWN) }
        countDownSeconds(settings.countdownSeconds) { remaining ->
            _uiState.update { it.copy(secondsLeft = remaining) }
            tonePlayer.playCountdownTick()
        }
    }

    private suspend fun runRepetitionsLoop() {
        for (rep in 1..settings.repetitions) {
            _uiState.update { it.copy(currentRepetition = rep) }
            runWorkPhase()
            if (rep < settings.repetitions) {
                runRestPhase()
            }
        }
    }

    private suspend fun runWorkPhase() {
        _uiState.update { it.copy(phase = TrainingPhase.WORK) }
        tonePlayer.playPhaseStart()
        countDownSeconds(settings.workSeconds) { remaining ->
            _uiState.update { it.copy(secondsLeft = remaining) }
        }
        tonePlayer.playPhaseEnd()
    }

    private suspend fun runRestPhase() {
        _uiState.update { it.copy(phase = TrainingPhase.REST) }
        countDownSeconds(settings.restSeconds) { remaining ->
            _uiState.update { it.copy(secondsLeft = remaining) }
        }
    }

    private fun completeTraining() {
        _uiState.update { it.copy(phase = TrainingPhase.DONE, secondsLeft = 0) }
    }

    companion object {
        fun provideFactory(settings: AppSettings): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                RepeatersViewModel(settings = settings)
            }
        }
    }
}