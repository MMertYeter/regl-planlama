package com.mert.reglplanlama.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mert.reglplanlama.data.model.CycleSettings
import com.mert.reglplanlama.data.model.PhaseSegment
import com.mert.reglplanlama.data.repository.CycleRepository
import com.mert.reglplanlama.domain.calculatePhaseSegments
import com.mert.reglplanlama.domain.validateCycleInput
import com.mert.reglplanlama.logging.UserLogger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

data class OnboardingUiState(
    val cycleLengthDays: Int = 28,
    val bleedingDurationDays: Int = 5,
    val step: Int = 1, // 1: döngü uzunluğu, 2: kanama süresi, 3: önizleme
    val validationMessage: String? = null,
    val previewSegments: List<PhaseSegment> = emptyList(),
    val isComplete: Boolean = false
)

class OnboardingViewModel(
    private val repository: CycleRepository,
    private val userLogger: UserLogger
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun onCycleLengthChanged(value: Int) {
        _uiState.value = _uiState.value.copy(cycleLengthDays = value.coerceIn(15, 60))
    }

    fun onBleedingDurationChanged(value: Int) {
        _uiState.value = _uiState.value.copy(bleedingDurationDays = value.coerceIn(1, 15))
    }

    fun onNextFromCycleLength() {
        _uiState.value = _uiState.value.copy(step = 2)
    }

    fun onNextFromBleeding() {
        val state = _uiState.value
        val validation = validateCycleInput(state.cycleLengthDays, state.bleedingDurationDays)
        val settings = CycleSettings(
            cycleLengthDays = state.cycleLengthDays,
            bleedingDurationDays = state.bleedingDurationDays,
            currentCycleStartDate = LocalDate.now()
        )
        _uiState.value = state.copy(
            step = 3,
            validationMessage = validation,
            previewSegments = calculatePhaseSegments(settings)
        )
    }

    fun onBack() {
        val step = _uiState.value.step
        if (step > 1) _uiState.value = _uiState.value.copy(step = step - 1)
    }

    fun onConfirm() {
        viewModelScope.launch {
            val state = _uiState.value
            val settings = CycleSettings(
                cycleLengthDays = state.cycleLengthDays,
                bleedingDurationDays = state.bleedingDurationDays,
                currentCycleStartDate = LocalDate.now()
            )
            repository.saveSettings(settings)
            userLogger.log(
                "Uygulama ilk kez ayarlandı: döngü ${state.cycleLengthDays} gün, kanama ${state.bleedingDurationDays} gün",
                category = "AYAR"
            )
            _uiState.value = state.copy(isComplete = true)
        }
    }
}
