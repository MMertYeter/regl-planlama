package com.mert.reglplanlama.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mert.reglplanlama.data.local.dao.UserLogDao
import com.mert.reglplanlama.data.local.entities.UserLogEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class UserLogViewModel(private val userLogDao: UserLogDao) : ViewModel() {

    val logs: StateFlow<List<UserLogEntity>> = userLogDao.observeLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun clearLogs() {
        viewModelScope.launch { userLogDao.clearAll() }
    }
}
