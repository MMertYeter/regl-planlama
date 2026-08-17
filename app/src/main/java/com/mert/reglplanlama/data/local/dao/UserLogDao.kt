package com.mert.reglplanlama.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.mert.reglplanlama.data.local.entities.UserLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserLogDao {

    @Insert
    suspend fun insert(entry: UserLogEntity)

    @Query("SELECT * FROM user_log ORDER BY timestamp DESC")
    fun observeLogs(): Flow<List<UserLogEntity>>

    @Query("DELETE FROM user_log")
    suspend fun clearAll()
}
