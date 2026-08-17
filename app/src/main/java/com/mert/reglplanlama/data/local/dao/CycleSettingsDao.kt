package com.mert.reglplanlama.data.local.dao

import androidx.room.Dao
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.mert.reglplanlama.data.local.entities.CycleSettingsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CycleSettingsDao {

    @Query("SELECT * FROM cycle_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettings(): CycleSettingsEntity?

    @Query("SELECT * FROM cycle_settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<CycleSettingsEntity?>

    @Upsert
    suspend fun upsert(settings: CycleSettingsEntity)
}
