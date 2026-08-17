package com.mert.reglplanlama.data.model

import java.time.LocalDate

data class CycleSettings(
    val cycleLengthDays: Int,        // örn. 28 — toplam döngü uzunluğu
    val bleedingDurationDays: Int,   // örn. 6 — kanama süresi
    val lutealPhaseDays: Int = 14,   // biyolojik olarak nispeten sabit kabul edilir
    val ovulationWindowDays: Int = 2,
    val currentCycleStartDate: LocalDate
)
