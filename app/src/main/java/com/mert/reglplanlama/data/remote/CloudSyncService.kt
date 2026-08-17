package com.mert.reglplanlama.data.remote

/**
 * Placeholder — ileride Firebase Firestore/Auth ile bulut yedekleme eklenecek.
 * CycleRepositoryImpl bu interface'i opsiyonel bir bağımlılık olarak alacak şekilde
 * genişletilebilir (bkz. Bölüm 10, CycleRepository dokümantasyonu).
 *
 * Aktifleştirmek için:
 *  1. build.gradle.kts'teki Firebase satırlarının yorumunu kaldır
 *  2. Bu interface'i gerçek bir FirebaseCloudSyncService ile implemente et
 *  3. AppContainer'da CycleRepositoryImpl'e inject et
 */
interface CloudSyncService {
    suspend fun syncToCloud(): Result<Unit>
    suspend fun restoreFromCloud(): Result<Unit>
    suspend fun isSignedIn(): Boolean
}
