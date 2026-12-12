package com.example.krawadkomierz.feature.history

import com.example.krawadkomierz.core.db.MaxForcePoint

enum class HistoryMode(val label: String) {
    MAX_FORCE("Pomiary siły maksymalnej"),
    REPEATERS("Repeaters")
}

data class HistoryUiState(
    val selectedMode: HistoryMode = HistoryMode.MAX_FORCE,
    val points: List<MaxForcePoint> = emptyList(),
    val selectedPoint: MaxForcePoint? = null,
    val pointToDelete: MaxForcePoint? = null
) {
    val isEmpty: Boolean
        get() = points.isEmpty()
}