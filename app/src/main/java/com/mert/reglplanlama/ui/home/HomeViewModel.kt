package com.mert.reglplanlama.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mert.reglplanlama.data.model.CycleSettings
import com.mert.reglplanlama.data.model.PhaseSegment
import com.mert.reglplanlama.data.repository.CycleRepository
import com.mert.reglplanlama.domain.calculatePhaseSegments
import com.mert.reglplanlama.domain.getCurrentDayInCycle
import com.mert.reglplanlama.logging.UserLogger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

data class HomeUiState(
    val isLoading: Boolean = true,
    val settings: CycleSettings? = null,
    val segments: List<PhaseSegment> = emptyList(),
    val currentDay: Int = 1,
    val showStartConfirmDialog: Boolean = false,
    // Regl yaklaştığında (son 3 gün içinde) "Bugün başladı" butonu belirginleşsin
    val isNearingPeriod: Boolean = false
)

class HomeViewModel(
    private val repository: CycleRepository,
    private val userLogger: UserLogger
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeSettings().collect { settings ->
                if (settings == null) {
                    _uiState.value = _uiState.value.copy(isLoading = false, settings = null)
                    return@collect
                }
                val segments = calculatePhaseSegments(settings)
                val today = LocalDate.now()
                val currentDay = getCurrentDayInCycle(settings.currentCycleStartDate, today, settings.cycleLengthDays)
                val daysUntilNextPeriod = settings.cycleLengthDays - currentDay + 1

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    settings = settings,
                    segments = segments,
                    currentDay = currentDay,
                    isNearingPeriod = daysUntilNextPeriod in 1..3
                )
            }
        }
    }

    fun onStartTodayClicked() {
        _uiState.value = _uiState.value.copy(showStartConfirmDialog = true)
    }

    fun onDismissStartDialog() {
        _uiState.value = _uiState.value.copy(showStartConfirmDialog = false)
    }

    fun onConfirmStartToday() {
        viewModelScope.launch {
            repository.archiveCurrentCycleAndStartNew(LocalDate.now())
            _uiState.value = _uiState.value.copy(showStartConfirmDialog = false)
        }
    }
}
