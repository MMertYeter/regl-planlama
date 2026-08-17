package com.mert.reglplanlama.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.mert.reglplanlama.data.local.entities.CycleHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CycleHistoryDao {

    @Insert
    suspend fun insert(entry: CycleHistoryEntity)

    @Query("SELECT * FROM cycle_history ORDER BY startDate DESC")
    fun observeHistory(): Flow<List<CycleHistoryEntity>>

    @Query("SELECT * FROM cycle_history ORDER BY startDate DESC LIMIT 1")
    suspend fun getMostRecent(): CycleHistoryEntity?
}
