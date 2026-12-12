package com.example.krawadkomierz.feature.repeaters

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.krawadkomierz.core.designsystem.Dynamometer
import com.example.krawadkomierz.core.designsystem.DynamometerStatus
import com.example.krawadkomierz.core.designsystem.rememberDynamometer
import com.example.krawadkomierz.feature.settings.AppSettings
import com.example.krawadkomierz.feature.training.PrimaryForceReadout
import com.example.krawadkomierz.core.designsystem.SAMPLE_INTERVAL_MS
import com.example.krawadkomierz.feature.training.TrainingActionButton
import com.example.krawadkomierz.feature.training.TrainingForceChartCard
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private val ColorZoneOver = Color(0xFFC62828)
private val ColorZoneUnder = Color(0xFFFF8222)
private val ColorZoneTarget = Color(0xFF2E7D32)
private val ColorRestPhase = Color(0xFF1565C0)

@Composable
fun RepeatersScreen(
    settings: AppSettings,
    modifier: Modifier = Modifier,
    viewModel: RepeatersViewModel = viewModel(factory = RepeatersViewModel.provideFactory(settings))
) {
    val state by viewModel.uiState.collectAsState()
    val dynamometer = rememberDynamometer()

    LaunchedEffect(state.phase) {
        while (state.phase.isSampling) {
            viewModel.onForceSample(dynamometer.latestKg)
            delay(SAMPLE_INTERVAL_MS.milliseconds)
        }
    }

    val (backgroundColor, contentColor) = resolvePhaseColors(
        phase = state.phase,
        zoneStatus = state.currentZoneStatus
    )

    Surface(
        modifier = modifier.fillMaxSize(),
        color = backgroundColor,
        contentColor = contentColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            RepeatersHeader(
                dynamometer = dynamometer,
                zone = state.targetZone,
                currentRepetition = state.currentRepetition,
                totalRepetitions = state.totalRepetitions
            )

            Spacer(modifier = Modifier.height(16.dp))

            PrimaryForceReadout(valueText = "%.1f kg".format(state.currentForceKg))

            RepeatersStatusSection(state = state)

            Spacer(modifier = Modifier.height(16.dp))

            TrainingForceChartCard(
                readings = state.readings,
                sampleCount = state.totalSamples,
                zoneLowKg = state.targetZone.lowKg,
                zoneHighKg = state.targetZone.highKg
            )

            Spacer(modifier = Modifier.height(16.dp))

            TrainingActionButton(
                isRunning = state.phase.isActive,
                onClick = viewModel::onToggleTraining
            )
        }
    }
}

@Composable
private fun RepeatersHeader(
    dynamometer: Dynamometer,
    zone: ForceTargetZone,
    currentRepetition: Int,
    totalRepetitions: Int
) {
    Text("Repeaters", fontSize = 24.sp, fontWeight = FontWeight.Bold)
    DynamometerStatus(dynamometer)
    Text("Cel: %.1f kg (od %.1f do %.1f kg)".format(zone.targetKg, zone.lowKg, zone.highKg))
    Text("Powtórzenie $currentRepetition z $totalRepetitions")
}

@Composable
private fun RepeatersStatusSection(state: RepeatersUiState) {
    Text(
        text = resolvePhaseMessage(state.phase, state.currentZoneStatus),
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold
    )
    if (state.phase.isActive) {
        Text("Zostało: ${state.secondsLeft} s")
    }
    state.percentInZone?.let { percent ->
        Text("W strefie przez $percent% czasu ciągnięcia")
    }
}

@Composable
private fun resolvePhaseColors(
    phase: TrainingPhase,
    zoneStatus: ForceZoneStatus
): Pair<Color, Color> {
    val background = when (phase) {
        TrainingPhase.WORK -> when (zoneStatus) {
            ForceZoneStatus.OVER -> ColorZoneOver
            ForceZoneStatus.UNDER -> ColorZoneUnder
            ForceZoneStatus.IN_ZONE -> ColorZoneTarget
        }
        TrainingPhase.REST -> ColorRestPhase
        else -> MaterialTheme.colorScheme.background
    }
    val content = if (phase.isSampling) Color.White else MaterialTheme.colorScheme.onBackground
    return background to content
}

private fun resolvePhaseMessage(
    phase: TrainingPhase,
    zoneStatus: ForceZoneStatus
): String = when (phase) {
    TrainingPhase.READY -> "Naciśnij Start"
    TrainingPhase.COUNTDOWN -> "Przygotuj się…"
    TrainingPhase.WORK -> when (zoneStatus) {
        ForceZoneStatus.OVER -> "Za mocno!"
        ForceZoneStatus.UNDER -> "Mocniej!"
        ForceZoneStatus.IN_ZONE -> "Dobrze, trzymaj"
    }
    TrainingPhase.REST -> "Odpoczynek"
    TrainingPhase.DONE -> "Koniec treningu"
}