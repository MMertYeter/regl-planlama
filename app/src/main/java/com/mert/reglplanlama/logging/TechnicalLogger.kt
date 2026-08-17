package com.mert.reglplanlama.logging

import android.util.Log
import timber.log.Timber
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Hata ayıklama için — Timber tabanlı, dosyaya da yazan bir logger. Zaman damgası,
 * log seviyesi (DEBUG/INFO/WARNING/ERROR), işlem detayı, hata durumunda stack trace içerir.
 *
 * Application.onCreate() içinde plant edilir:
 *   Timber.plant(FileLoggingTree(File(filesDir, "technical.log")))
 */
class FileLoggingTree(private val logFile: File) : Timber.Tree() {
    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        val level = when (priority) {
            Log.DEBUG -> "DEBUG"
            Log.INFO -> "INFO"
            Log.WARN -> "WARNING"
            Log.ERROR -> "ERROR"
            else -> "VERBOSE"
        }
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        val entry = "[$timestamp] [$level] [$tag] $message${t?.let { "\n${it.stackTraceToString()}" } ?: ""}\n"
        runCatching { logFile.appendText(entry) }
    }
}

/** technical.log dosyasının tamamını okur (Teknik Günlük ekranında gösterilecek). */
fun readTechnicalLog(logFile: File): String =
    if (logFile.exists()) logFile.readText() else ""

/** Teknik günlüğü temizler. */
fun clearTechnicalLog(logFile: File) {
    if (logFile.exists()) logFile.writeText("")
}
