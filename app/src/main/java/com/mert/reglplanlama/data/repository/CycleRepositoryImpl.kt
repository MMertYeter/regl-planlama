package com.mert.reglplanlama.data.repository

import com.mert.reglplanlama.data.local.dao.CycleHistoryDao
import com.mert.reglplanlama.data.local.dao.CycleSettingsDao
import com.mert.reglplanlama.data.local.entities.CycleHistoryEntity
import com.mert.reglplanlama.data.local.entities.CycleSettingsEntity
import com.mert.reglplanlama.data.model.CycleSettings
import com.mert.reglplanlama.logging.UserLogger
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/**
 * Şimdilik tamamen Room üzerinden çalışır. İleride buraya cloudDataSource: CloudSyncService?
 * eklenerek bulut yedekleme aktifleştirilebilir — ekran/ViewModel kodlarına dokunulmadan.
 */
class CycleRepositoryImpl(
    private val settingsDao: CycleSettingsDao,
    private val historyDao: CycleHistoryDao,
    private val userLogger: UserLogger
) : CycleRepository {

    override suspend fun getSettings(): CycleSettings? =
        settingsDao.getSettings()?.toDomain()

    override fun observeSettings(): Flow<CycleSettings?> =
        settingsDao.observeSettings().map { it?.toDomain() }

    override suspend fun saveSettings(settings: CycleSettings) {
        settingsDao.upsert(settings.toEntity())
    }

    override fun observeHistory(): Flow<List<CycleHistoryEntity>> =
        historyDao.observeHistory()

    override suspend fun getMostRecentHistory(): CycleHistoryEntity? =
        historyDao.getMostRecent()

    override suspend fun archiveCurrentCycleAndStartNew(newStartDate: LocalDate) {
        val current = settingsDao.getSettings()
        if (current != null) {
            historyDao.insert(
                CycleHistoryEntity(
                    startDate = LocalDate.ofEpochDay(current.currentCycleStartDate).toEpochDay(),
                    cycleLengthDays = current.cycleLengthDays,
                    bleedingDurationDays = current.bleedingDurationDays
                )
            )
            settingsDao.upsert(current.copy(currentCycleStartDate = newStartDate.toEpochDay()))
        }
        userLogger.log("Yeni döngü başlatıldı", category = "DÖNGÜ")
    }
}

private fun CycleSettingsEntity.toDomain() = CycleSettings(
    cycleLengthDays = cycleLengthDays,
    bleedingDurationDays = bleedingDurationDays,
    lutealPhaseDays = lutealPhaseDays,
    ovulationWindowDays = ovulationWindowDays,
    currentCycleStartDate = LocalDate.ofEpochDay(currentCycleStartDate)
)

private fun CycleSettings.toEntity() = CycleSettingsEntity(
    cycleLengthDays = cycleLengthDays,
    bleedingDurationDays = bleedingDurationDays,
    lutealPhaseDays = lutealPhaseDays,
    ovulationWindowDays = ovulationWindowDays,
    currentCycleStartDate = currentCycleStartDate.toEpochDay()
)
