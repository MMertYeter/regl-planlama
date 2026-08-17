package com.mert.reglplanlama.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mert.reglplanlama.data.model.CycleSettings
import com.mert.reglplanlama.data.model.PhaseSegment
import com.mert.reglplanlama.data.repository.CycleRepository
import com.mert.reglplanlama.domain.calculatePhaseSegments
import com.mert.reglplanlama.domain.getCurrentDayInCycle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

data class CalendarUiState(
    val visibleMonth: YearMonth = YearMonth.now(),
    val settings: CycleSettings? = null,
    val segments: List<PhaseSegment> = emptyList(),
    val selectedDate: LocalDate = LocalDate.now(),
    val previousPeriodStart: LocalDate? = null,
    val nextPeriodEstimate: LocalDate? = null,
    val daysUntilNextPeriod: Int? = null
)

class CalendarViewModel(private val repository: CycleRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeSettings().collect { settings ->
                if (settings == null) return@collect
                val segments = calculatePhaseSegments(settings)
                val nextPeriod = settings.currentCycleStartDate.plusDays(settings.cycleLengthDays.toLong())
                val daysUntil = ChronoUnit.DAYS.between(LocalDate.now(), nextPeriod).toInt()
                val previous = repository.getMostRecentHistory()?.let { LocalDate.ofEpochDay(it.startDate) }

                _uiState.value = _uiState.value.copy(
                    settings = settings,
                    segments = segments,
                    previousPeriodStart = previous,
                    nextPeriodEstimate = nextPeriod,
                    daysUntilNextPeriod = daysUntil
                )
            }
        }
    }

    fun onMonthChanged(delta: Long) {
        _uiState.value = _uiState.value.copy(visibleMonth = _uiState.value.visibleMonth.plusMonths(delta))
    }

    fun onDateSelected(date: LocalDate) {
        _uiState.value = _uiState.value.copy(selectedDate = date)
    }

    /** Verilen tarih için o günkü evreyi döner (döngü başlangıcına göre). */
    fun phaseForDate(date: LocalDate): PhaseSegment? {
        val settings = _uiState.value.settings ?: return null
        val segments = _uiState.value.segments
        val dayInCycle = getCurrentDayInCycle(settings.currentCycleStartDate, date, settings.cycleLengthDays)
        return segments.firstOrNull { dayInCycle in it.startDay..it.endDay }
    }
}
