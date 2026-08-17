package com.mert.reglplanlama.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mert.reglplanlama.data.model.CycleSettings
import com.mert.reglplanlama.data.repository.CycleRepository
import com.mert.reglplanlama.domain.validateCycleInput
import com.mert.reglplanlama.logging.UserLogger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SettingsUiState(
    val cycleLengthDays: Int = 28,
    val bleedingDurationDays: Int = 5,
    val validationMessage: String? = null,
    val isSaved: Boolean = false
)

class SettingsViewModel(
    private val repository: CycleRepository,
    private val userLogger: UserLogger
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private var originalSettings: CycleSettings? = null

    init {
        viewModelScope.launch {
            val settings = repository.getSettings()
            originalSettings = settings
            if (settings != null) {
                _uiState.value = _uiState.value.copy(
                    cycleLengthDays = settings.cycleLengthDays,
                    bleedingDurationDays = settings.bleedingDurationDays
                )
            }
        }
    }

    fun onCycleLengthChanged(value: Int) {
        _uiState.value = _uiState.value.copy(cycleLengthDays = value.coerceIn(15, 60), isSaved = false)
    }

    fun onBleedingDurationChanged(value: Int) {
        _uiState.value = _uiState.value.copy(bleedingDurationDays = value.coerceIn(1, 15), isSaved = false)
    }

    fun onSave() {
        viewModelScope.launch {
            val state = _uiState.value
            val validation = validateCycleInput(state.cycleLengthDays, state.bleedingDurationDays)
            val current = originalSettings ?: return@launch
            val updated = current.copy(
                cycleLengthDays = state.cycleLengthDays,
                bleedingDurationDays = state.bleedingDurationDays
            )
            repository.saveSettings(updated)

            val changes = mutableListOf<String>()
            if (current.cycleLengthDays != state.cycleLengthDays) {
                changes += "döngü uzunluğu ${state.cycleLengthDays} gün olarak değiştirildi"
            }
            if (current.bleedingDurationDays != state.bleedingDurationDays) {
                changes += "kanama süresi ${state.bleedingDurationDays} gün olarak değiştirildi"
            }
            if (changes.isNotEmpty()) {
                userLogger.log("Ayarlar güncellendi: ${changes.joinToString(", ")}", category = "AYAR")
            }

            originalSettings = updated
            _uiState.value = state.copy(validationMessage = validation, isSaved = true)
        }
    }
}
