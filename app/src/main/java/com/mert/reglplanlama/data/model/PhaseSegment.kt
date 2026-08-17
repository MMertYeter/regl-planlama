package com.mert.reglplanlama.data.model

import androidx.compose.ui.graphics.Color

data class PhaseSegment(
    val simpleName: String,     // "Kanama" — kullanıcıya gösterilen ana isim
    val medicalName: String,    // "Menstrüasyon" — parantez içinde/alt başlık olarak
    val startDay: Int,          // döngünün kaçıncı günü başlıyor (1'den başlar)
    val endDay: Int,            // kaçıncı gün bitiyor (dahil)
    val durationDays: Int,
    val color: Color
)
