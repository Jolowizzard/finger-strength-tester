package com.example.krawadkomierz.feature.repeaters

import com.example.krawadkomierz.feature.settings.AppSettings

enum class TrainingPhase {
    READY, COUNTDOWN, WORK, REST, DONE;

    val isActive: Boolean
        get() = this == COUNTDOWN || this == WORK || this == REST

    val isSampling: Boolean
        get() = this == WORK || this == REST
}

enum class ForceZoneStatus {
    UNDER, IN_ZONE, OVER
}

data class ForceTargetZone(
    val targetKg: Float,
    val lowKg: Float,
    val highKg: Float
) {
    fun evaluate(currentKg: Float): ForceZoneStatus = when {
        currentKg < lowKg -> ForceZoneStatus.UNDER
        currentKg > highKg -> ForceZoneStatus.OVER
        else -> ForceZoneStatus.IN_ZONE
    }

    companion object {
        fun fromSettings(settings: AppSettings): ForceTargetZone {
            val target = settings.userMaxKg * settings.targetPercent / 100f
            val low = settings.userMaxKg * (settings.targetPercent - settings.marginPercent) / 100f
            val high = settings.userMaxKg * (settings.targetPercent + settings.marginPercent) / 100f
            return ForceTargetZone(targetKg = target, lowKg = low, highKg = high)
        }
    }
}

data class RepeatersUiState(
    val targetZone: ForceTargetZone = ForceTargetZone(0f, 0f, 0f),
    val totalRepetitions: Int = 0,
    val phase: TrainingPhase = TrainingPhase.READY,
    val secondsLeft: Int = 0,
    val currentRepetition: Int = 0,
    val currentForceKg: Float = 0f,
    val readings: List<Float> = emptyList(),
    val totalSamples: Int = 0,
    val workSamples: Int = 0,
    val goodSamples: Int = 0
) {
    val currentZoneStatus: ForceZoneStatus
        get() = targetZone.evaluate(currentForceKg)

    val percentInZone: Int?
        get() = if (phase == TrainingPhase.DONE && workSamples > 0) {
            (goodSamples * 100) / workSamples
        } else {
            null
        }
}