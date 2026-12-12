package com.example.krawadkomierz.feature.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.krawadkomierz.core.db.MaxForcePoint

@Composable
fun HistoryScreen(
    modifier: Modifier = Modifier,
    viewModel: HistoryViewModel = viewModel(
        factory = HistoryViewModel.provideFactory(LocalContext.current)
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    state.pointToDelete?.let { point ->
        DeleteMeasurementDialog(
            point = point,
            onConfirm = viewModel::onConfirmDelete,
            onDismiss = viewModel::onDismissDelete
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        HistoryModeSelector(
            selectedMode = state.selectedMode,
            onModeSelected = viewModel::onSelectMode,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        when (state.selectedMode) {
            HistoryMode.MAX_FORCE -> MaxForceHistoryContent(
                state = state,
                onPointSelected = viewModel::onSelectPoint,
                onDeleteClick = viewModel::onRequestDelete
            )
            HistoryMode.REPEATERS -> {
                Text("Prace nad tym ekranem wciąż trwają, prosimy o wyrozumiałość")
            }
        }
    }
}

@Composable
private fun MaxForceHistoryContent(
    state: HistoryUiState,
    onPointSelected: (MaxForcePoint) -> Unit,
    onDeleteClick: (MaxForcePoint) -> Unit
) {
    if (state.isEmpty) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Brak zapisanych pomiarów", fontSize = 16.sp)
        }
        return
    }

    VicoHistoryChart(
        points = state.points,
        onPointSelected = onPointSelected,
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp)
    )

    Text(
        text = "Kliknij punkt na wykresie, aby zobaczyć szczegóły:",
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
    )

    state.selectedPoint?.let { currentPoint ->
        MeasurementDetailCard(
            point = currentPoint,
            onDeleteClick = { onDeleteClick(currentPoint) }
        )
    }
}

@Composable
private fun DeleteMeasurementDialog(
    point: MaxForcePoint,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Usunięcie pomiaru") },
        text = {
            Text("Czy na pewno chcesz usunąć pomiar '${point.name}' z wynikiem %.1f kg?".format(point.maxForce))
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Usuń")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Anuluj")
            }
        }
    )
}