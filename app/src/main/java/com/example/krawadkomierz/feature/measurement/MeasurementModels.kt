package com.example.krawadkomierz.feature.measurement

import com.example.krawadkomierz.core.designsystem.SAMPLE_INTERVAL_MS

enum class MeasurementPhase {
    READY, COUNTDOWN, MEASURING, COMPLETED;

    val isActive: Boolean
        get() = this == COUNTDOWN || this == MEASURING
}

data class MeasurementConfig(
    val title: String,
    val isRfd: Boolean,
    val countdownSeconds: Int,
    val testSeconds: Int
)

data class MeasurementUiState(
    val title: String = "",
    val isRfd: Boolean = false,
    val phase: MeasurementPhase = MeasurementPhase.READY,
    val isRecordingSamples: Boolean = false,
    val secondsLeft: Int = 0,
    val currentForceKg: Float = 0f,
    val maxForceKg: Float = 0f,
    val readings: List<Float> = emptyList(),
    val sampleCount: Int = 0,
    val signalSampleIndex: Int = -1,
    val maxSampleIndex: Int = -1,
    val isSaveDialogVisible: Boolean = false
) {
    val canSaveResult: Boolean
        get() = phase == MeasurementPhase.COMPLETED && maxForceKg > 0f

    val secondsToMax: Float?
        get() {
            val hasValidSamples = signalSampleIndex >= 0 && maxSampleIndex >= 0
            if (!isRfd || phase != MeasurementPhase.COMPLETED || !hasValidSamples) return null
            return (maxSampleIndex - signalSampleIndex) * SAMPLE_INTERVAL_MS / 1000f
        }
}