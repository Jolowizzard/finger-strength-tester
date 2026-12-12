package com.example.krawadkomierz.core.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "info_dialog_status")
data class InfoDialogStatus(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val isActive: Boolean
)
