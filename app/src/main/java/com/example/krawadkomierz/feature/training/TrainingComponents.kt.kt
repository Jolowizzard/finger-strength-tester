package com.example.krawadkomierz.feature.training

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.krawadkomierz.core.designsystem.ForceChart

@Composable
fun TrainingActionButton(
    isRunning: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
    ) {
        Text(if (isRunning) "Przerwij" else "Start")
    }
}

@Composable
fun PrimaryForceReadout(
    valueText: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = valueText,
        fontSize = 64.sp,
        fontWeight = FontWeight.Bold,
        modifier = modifier
    )
}

@Composable
fun TrainingForceChartCard(
    readings: List<Float>,
    sampleCount: Int,
    modifier: Modifier = Modifier,
    chartHeight: Dp = 220.dp,
    zoneLowKg: Float = 0f,
    zoneHighKg: Float = 0f,
    signalSample: Int = -1,
    maxSample: Int = -1
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        ForceChart(
            readings = readings,
            sampleCount = sampleCount,
            zoneLowKg = zoneLowKg,
            zoneHighKg = zoneHighKg,
            signalSample = signalSample,
            maxSample = maxSample,
            modifier = Modifier
                .fillMaxWidth()
                .height(chartHeight)
                .padding(8.dp)
        )
    }
}