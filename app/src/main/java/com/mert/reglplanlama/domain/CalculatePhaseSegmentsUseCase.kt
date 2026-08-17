package com.mert.reglplanlama.domain

import com.mert.reglplanlama.data.model.CycleSettings
import com.mert.reglplanlama.data.model.PhaseSegment
import com.mert.reglplanlama.ui.theme.PhaseAdetOncesi
import com.mert.reglplanlama.ui.theme.PhaseBekleme
import com.mert.reglplanlama.ui.theme.PhaseKanama
import com.mert.reglplanlama.ui.theme.PhaseYumurtlama
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * 28 gün toplam döngü, 6 gün kanama örneğinde: 22 gün kanama-dışı süre 3 alt evreye bölünür
 * (Bekleme/Foliküler, Yumurtlama/Ovülasyon, Adet Öncesi/Luteal).
 *
 * Luteal faz biyolojik olarak nispeten sabittir (~14 gün, ovülasyondan bir sonraki adete kadar),
 * bu yüzden ovülasyon günü "bir sonraki adetten 14 gün önce" olarak hesaplanır. Foliküler/Bekleme
 * evresi geriye kalan gün sayısından çıkarılır. Bu, çoğu regl takip uygulamasının kullandığı
 * standart yaklaşımdır.
 */
fun calculatePhaseSegments(settings: CycleSettings): List<PhaseSegment> {
    val cycle = settings.cycleLengthDays
    val bleeding = settings.bleedingDurationDays
    val ovulation = settings.ovulationWindowDays

    // Kısa döngülerde luteal fazı otomatik daralt (güvenlik payı — asla negatif olmasın)
    val luteal = settings.lutealPhaseDays.coerceAtMost((cycle - bleeding - ovulation - 1).coerceAtLeast(1))
    val follicular = (cycle - bleeding - luteal - ovulation).coerceAtLeast(1)

    var day = 1
    val segments = mutableListOf<PhaseSegment>()

    segments += PhaseSegment("Kanama", "Menstrüasyon", day, day + bleeding - 1, bleeding, PhaseKanama)
    day += bleeding

    segments += PhaseSegment("Bekleme", "Foliküler Faz", day, day + follicular - 1, follicular, PhaseBekleme)
    day += follicular

    segments += PhaseSegment("Yumurtlama", "Ovülasyon", day, day + ovulation - 1, ovulation, PhaseYumurtlama)
    day += ovulation

    segments += PhaseSegment("Adet Öncesi", "Luteal Faz", day, cycle, cycle - day + 1, PhaseAdetOncesi)

    return segments
}

fun getCurrentDayInCycle(startDate: LocalDate, today: LocalDate, cycleLength: Int): Int {
    val daysSinceStart = ChronoUnit.DAYS.between(startDate, today).toInt()
    // Negatif farklar (ör. cihaz saati geride) veya çok büyük farklar için de güvenli modulo
    val normalized = ((daysSinceStart % cycleLength) + cycleLength) % cycleLength
    return normalized + 1
}

fun getCurrentPhase(segments: List<PhaseSegment>, currentDay: Int): PhaseSegment =
    segments.firstOrNull { currentDay in it.startDay..it.endDay } ?: segments.last()

/**
 * Girdi doğrulaması (Ayarlar / Onboarding ekranlarında kullanılacak).
 * Engellemez, sadece uyarı mesajı döner — null ise girdi sorunsuz demektir.
 */
fun validateCycleInput(cycleLengthDays: Int, bleedingDurationDays: Int): String? {
    return when {
        bleedingDurationDays >= cycleLengthDays ->
            "Kanama süresi, döngü uzunluğundan kısa olmalı."
        cycleLengthDays !in 15..60 ->
            "Döngü uzunluğu genelde 15-60 gün arasındadır. Yine de devam edebilirsin, ama bu aralık dışı bir değer girdin."
        bleedingDurationDays !in 1..15 ->
            "Kanama süresi genelde 1-15 gün arasındadır. Yine de devam edebilirsin, ama bu aralık dışı bir değer girdin."
        else -> null
    }
}
