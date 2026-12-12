package com.example.krawadkomierz.feature.history

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.krawadkomierz.core.db.MaxForcePoint
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottom
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStart
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.marker.rememberDefaultCartesianMarker
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.common.component.rememberShapeComponent
import com.patrykandpatrick.vico.compose.common.component.rememberTextComponent
import com.patrykandpatrick.vico.compose.common.fill
import com.patrykandpatrick.vico.core.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.core.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries
import com.patrykandpatrick.vico.core.cartesian.layer.LineCartesianLayer
import com.patrykandpatrick.vico.core.cartesian.marker.CartesianMarker
import com.patrykandpatrick.vico.core.cartesian.marker.CartesianMarkerVisibilityListener
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val ChartLineColor = Color(0xFF2E7D32)
private val ChartPointColor = Color(0xFF1565C0)

@Composable
internal fun VicoHistoryChart(
    points: List<MaxForcePoint>,
    onPointSelected: (MaxForcePoint) -> Unit,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) return

    val modelProducer = remember { CartesianChartModelProducer() }
    val coroutineScope = rememberCoroutineScope()
    val currentPoints by rememberUpdatedState(points)
    val currentOnPointSelected by rememberUpdatedState(onPointSelected)
    val dateFormatter = remember { SimpleDateFormat("dd.MM HH:mm", Locale.getDefault()) }

    LaunchedEffect(points) {
        modelProducer.runTransaction {
            lineSeries {
                series(
                    x = points.indices.toList(),
                    y = points.map { it.maxForce }
                )
            }
        }
    }

    val pointComponent = rememberShapeComponent(fill = fill(ChartPointColor))

    val markerVisibilityListener = remember {
        object : CartesianMarkerVisibilityListener {
            override fun onShown(marker: CartesianMarker, targets: List<CartesianMarker.Target>) {
                val index = targets.firstOrNull()?.x?.toInt() ?: return
                val point = currentPoints.getOrNull(index) ?: return
                coroutineScope.launch {
                    currentOnPointSelected(point)
                }
            }

            override fun onHidden(marker: CartesianMarker) = Unit
        }
    }

    CartesianChartHost(
        chart = rememberCartesianChart(
            rememberLineCartesianLayer(
                lineProvider = LineCartesianLayer.LineProvider.series(
                    LineCartesianLayer.Line(
                        fill = LineCartesianLayer.LineFill.single(fill(ChartLineColor)),
                        pointProvider = LineCartesianLayer.PointProvider.single(
                            LineCartesianLayer.Point(pointComponent)
                        )
                    )
                )
            ),
            startAxis = VerticalAxis.rememberStart(
                valueFormatter = { _, value, _ -> "%.1f kg".format(value) }
            ),
            bottomAxis = HorizontalAxis.rememberBottom(
                valueFormatter = { _, value, _ ->
                    currentPoints.getOrNull(value.toInt())
                        ?.let { dateFormatter.format(Date(it.date)) }
                        ?: " "
                }
            ),
            marker = rememberDefaultCartesianMarker(label = rememberTextComponent()),
            markerVisibilityListener = markerVisibilityListener
        ),
        modelProducer = modelProducer,
        modifier = modifier,
        animationSpec = null
    )
}