package com.example.krawadkomierz.feature.training

import android.media.AudioManager
import android.media.ToneGenerator
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds


class TrainingTonePlayer {
    private val toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, MAX_VOLUME)

    fun playCountdownTick() {
        toneGenerator.startTone(ToneGenerator.TONE_DTMF_1, 150)
    }

    fun playPhaseStart() {
        toneGenerator.startTone(ToneGenerator.TONE_DTMF_D, 600)
    }

    fun playPhaseEnd() {
        toneGenerator.startTone(ToneGenerator.TONE_PROP_ACK, 400)
    }

    fun release() {
        toneGenerator.release()
    }

    companion object {
        private const val MAX_VOLUME = 100
    }
}

suspend fun countDownSeconds(
    seconds: Int,
    onTick: (remainingSeconds: Int) -> Unit
) {
    for (remaining in seconds downTo 1) {
        onTick(remaining)
        delay(1.seconds)
    }
}