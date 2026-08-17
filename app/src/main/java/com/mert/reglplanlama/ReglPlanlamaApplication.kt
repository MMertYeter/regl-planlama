package com.mert.reglplanlama

import android.app.Application
import com.mert.reglplanlama.logging.FileLoggingTree
import timber.log.Timber
import java.io.File

class ReglPlanlamaApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        Timber.plant(FileLoggingTree(File(filesDir, "technical.log")))
        Timber.i("Uygulama başlatıldı")
    }
}
