package com.mert.reglplanlama.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.mert.reglplanlama.data.local.dao.CycleHistoryDao
import com.mert.reglplanlama.data.local.dao.CycleSettingsDao
import com.mert.reglplanlama.data.local.dao.UserLogDao
import com.mert.reglplanlama.data.local.entities.CycleHistoryEntity
import com.mert.reglplanlama.data.local.entities.CycleSettingsEntity
import com.mert.reglplanlama.data.local.entities.UserLogEntity

@Database(
    entities = [
        CycleSettingsEntity::class,
        CycleHistoryEntity::class,
        UserLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cycleSettingsDao(): CycleSettingsDao
    abstract fun cycleHistoryDao(): CycleHistoryDao
    abstract fun userLogDao(): UserLogDao

    companion object {
        const val DATABASE_NAME = "reglplanlama.db"
    }
}
