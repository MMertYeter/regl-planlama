package com.mert.reglplanlama.data.repository

import com.mert.reglplanlama.data.local.entities.CycleHistoryEntity
import com.mert.reglplanlama.data.model.CycleSettings
import kotlinx.coroutines.flow.Flow

interface CycleRepository {
    suspend fun getSettings(): CycleSettings?
    fun observeSettings(): Flow<CycleSettings?>
    suspend fun saveSettings(settings: CycleSettings)

    fun observeHistory(): Flow<List<CycleHistoryEntity>>
    suspend fun getMostRecentHistory(): CycleHistoryEntity?
    suspend fun archiveCurrentCycleAndStartNew(newStartDate: java.time.LocalDate)

    // İleride: suspend fun syncToCloud(), suspend fun restoreFromCloud()
}
