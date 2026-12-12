package com.example.krawadkomierz.feature.measurement

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.krawadkomierz.core.designsystem.DynamometerStatus
import com.example.krawadkomierz.core.designsystem.rememberDynamometer
import com.example.krawadkomierz.feature.training.PrimaryForceReadout
import com.example.krawadkomierz.core.designsystem.SAMPLE_INTERVAL_MS
import com.example.krawadkomierz.feature.training.TrainingActionButton
import com.example.krawadkomierz.feature.training.TrainingForceChartCard
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun MeasurementScreen(
    config: MeasurementConfig,
    modifier: Modifier = Modifier,
    viewModel: MeasurementViewModel = viewModel(
        key = "${config.title}_${config.isRfd}",
        factory = MeasurementViewModel.provideFactory(config, LocalContext.current)
    )
) {
    val state by viewModel.uiState.collectAsState()
    val dynamometer = rememberDynamometer()

    LaunchedEffect(state.isRecordingSamples) {
        while (state.isRecordingSamples) {
            viewModel.onForceSample(dynamometer.latestKg)
            delay(SAMPLE_INTERVAL_MS.milliseconds)
        }
    }

    if (state.isSaveDialogVisible) {
        SaveTrainingDialog(
            maxForceKg = state.maxForceKg,
            onDismiss = viewModel::onCloseSaveDialog,
            onConfirm = viewModel::onSaveTraining
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(state.title, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        DynamometerStatus(dynamometer)

        Spacer(modifier = Modifier.height(16.dp))

        val readoutText = if (state.phase == MeasurementPhase.COUNTDOWN) {
            "${state.secondsLeft}"
        } else {
            "%.1f kg".format(state.currentForceKg)
        }
        PrimaryForceReadout(valueText = readoutText)

        MeasurementStatusSection(state = state)

        Spacer(modifier = Modifier.height(24.dp))

        TrainingForceChartCard(
            readings = state.readings,
            sampleCount = state.sampleCount,
            chartHeight = 240.dp,
            signalSample = if (state.isRfd) state.signalSampleIndex else -1,
            maxSample = state.maxSampleIndex
        )

        Spacer(modifier = Modifier.height(24.dp))

        TrainingActionButton(
            isRunning = state.phase.isActive,
            onClick = viewModel::onToggleMeasurement
        )

        if (!state.isRfd) {
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = viewModel::onOpenSaveDialog,
                enabled = state.canSaveResult
            ) {
                Text("Zapisz pomiar")
            }
        }
    }
}

@Composable
private fun MeasurementStatusSection(state: MeasurementUiState) {
    Text("Max: %.1f kg".format(state.maxForceKg))

    state.secondsToMax?.let { seconds ->
        Text("Czas do max: %.2f s".format(seconds))
    }

    Text(text = resolveStatusMessage(state))
}

private fun resolveStatusMessage(state: MeasurementUiState): String = when (state.phase) {
    MeasurementPhase.READY -> "Naciśnij Start"
    MeasurementPhase.COUNTDOWN -> "Przygotuj się…"
    MeasurementPhase.MEASURING -> "Ciągnij! Zostało: ${state.secondsLeft} s"
    MeasurementPhase.COMPLETED -> "Koniec – puść"
}