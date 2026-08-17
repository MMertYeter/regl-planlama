package com.mert.reglplanlama

import android.content.Context
import androidx.room.Room
import com.mert.reglplanlama.data.local.AppDatabase
import com.mert.reglplanlama.data.repository.CycleRepository
import com.mert.reglplanlama.data.repository.CycleRepositoryImpl
import com.mert.reglplanlama.logging.UserLogger

/**
 * Basit servis konteyneri (manuel dependency injection). Proje küçük tutulduğu ve
 * Hilt/Koin gibi bir DI kütüphanesi dokümanda talep edilmediği için tercih edildi.
 * İleride büyürse Hilt'e geçiş kolaydır: bu sınıf yerine @Module/@Provides eklenir.
 */
class AppContainer(context: Context) {

    private val database: AppDatabase = Room.databaseBuilder(
        context.applicationContext,
        AppDatabase::class.java,
        AppDatabase.DATABASE_NAME
    ).build()

    val userLogger: UserLogger by lazy {
        UserLogger(database.userLogDao())
    }

    val cycleRepository: CycleRepository by lazy {
        CycleRepositoryImpl(
            settingsDao = database.cycleSettingsDao(),
            historyDao = database.cycleHistoryDao(),
            userLogger = userLogger
        )
    }

    val userLogDao get() = database.userLogDao()
}
