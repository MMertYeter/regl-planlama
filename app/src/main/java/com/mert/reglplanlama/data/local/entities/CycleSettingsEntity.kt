package com.mert.reglplanlama.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cycle_settings")
data class CycleSettingsEntity(
    @PrimaryKey val id: Int = 1, // tek satırlık aktif ayar
    val cycleLengthDays: Int,
    val bleedingDurationDays: Int,
    val lutealPhaseDays: Int = 14,
    val ovulationWindowDays: Int = 2,
    val currentCycleStartDate: Long // LocalDate.toEpochDay() değeri (gün bazlı, saat dilimi sorunu yaşamamak için)
)
