package com.mert.reglplanlama

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.mert.reglplanlama.ui.calendar.CalendarViewModel
import com.mert.reglplanlama.ui.home.HomeViewModel
import com.mert.reglplanlama.ui.onboarding.OnboardingViewModel
import com.mert.reglplanlama.ui.settings.SettingsViewModel
import com.mert.reglplanlama.ui.settings.UserLogViewModel

class AppViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return when {
            modelClass.isAssignableFrom(HomeViewModel::class.java) ->
                HomeViewModel(container.cycleRepository, container.userLogger) as T
            modelClass.isAssignableFrom(OnboardingViewModel::class.java) ->
                OnboardingViewModel(container.cycleRepository, container.userLogger) as T
            modelClass.isAssignableFrom(CalendarViewModel::class.java) ->
                CalendarViewModel(container.cycleRepository) as T
            modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                SettingsViewModel(container.cycleRepository, container.userLogger) as T
            modelClass.isAssignableFrom(UserLogViewModel::class.java) ->
                UserLogViewModel(container.userLogDao) as T
            else -> throw IllegalArgumentException("Bilinmeyen ViewModel sınıfı: ${modelClass.name}")
        }
    }
}
