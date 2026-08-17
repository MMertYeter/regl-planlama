package com.mert.reglplanlama.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

// Geçmiş döngüleri saklar (takvim ekranı ve "Önceki Adet" kartı için)
@Entity(tableName = "cycle_history")
data class CycleHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startDate: Long,       // epoch day (LocalDate.toEpochDay())
    val cycleLengthDays: Int,
    val bleedingDurationDays: Int
)
