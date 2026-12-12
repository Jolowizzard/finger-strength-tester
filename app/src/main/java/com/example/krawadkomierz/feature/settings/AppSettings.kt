package com.example.krawadkomierz.feature.settings

import android.content.Context
import androidx.core.content.edit
data class AppSettings(
    val countdownSeconds: Int = 3,
    val maxTestSeconds: Int = 7,
    val rfdTestSeconds: Int = 7,
    val userMaxKg: Int = 30,
    val targetPercent: Int = 80,
    val marginPercent: Int = 5,
    val workSeconds: Int = 7,
    val restSeconds: Int = 3,
    val repetitions: Int = 6,
)

fun loadSettings(context: Context): AppSettings {
    val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    val (
        defaultCountdownSeconds,
        defaultMaxTestSeconds,
        defaultRfdTestSeconds,
        defaultUserMaxKg,
        defaultTargetPercent,
        defaultMarginPercent,
        defaultWorkSeconds,
        defaultRestSeconds,
        defaultRepetitions,
    ) = AppSettings()
    return AppSettings(
        countdownSeconds = prefs.getInt("countdown_seconds", defaultCountdownSeconds),
        maxTestSeconds = prefs.getInt("max_test_seconds", defaultMaxTestSeconds),
        rfdTestSeconds = prefs.getInt("rfd_test_seconds", defaultRfdTestSeconds),
        userMaxKg = prefs.getInt("user_max_kg", defaultUserMaxKg),
        targetPercent = prefs.getInt("target_percent", defaultTargetPercent),
        marginPercent = prefs.getInt("margin_percent", defaultMarginPercent),
        workSeconds = prefs.getInt("work_seconds", defaultWorkSeconds),
        restSeconds = prefs.getInt("rest_seconds", defaultRestSeconds),
        repetitions = prefs.getInt("repetitions", defaultRepetitions),
    )
}

fun saveSettings(context: Context, settings: AppSettings) {
    val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    prefs.edit {
        putInt("countdown_seconds", settings.countdownSeconds)
        putInt("max_test_seconds", settings.maxTestSeconds)
        putInt("rfd_test_seconds", settings.rfdTestSeconds)
        putInt("user_max_kg", settings.userMaxKg)
        putInt("target_percent", settings.targetPercent)
        putInt("margin_percent", settings.marginPercent)
        putInt("work_seconds", settings.workSeconds)
        putInt("rest_seconds", settings.restSeconds)
        putInt("repetitions", settings.repetitions)
    }
}