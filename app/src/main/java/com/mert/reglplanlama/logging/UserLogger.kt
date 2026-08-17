package com.mert.reglplanlama.logging

import com.mert.reglplanlama.data.local.dao.UserLogDao
import com.mert.reglplanlama.data.local.entities.UserLogEntity

/**
 * Sade, kullanıcının anlayacağı dilde olay kaydı. Kullanıcı bir şeyin neden öyle göründüğünü
 * ("neden bugün ovülasyon gösteriyor?") anlamak istediğinde bakabileceği bir liste.
 *
 * Örnek kayıtlar:
 *  "16 Ağustos 2026, 09:14 — Yeni döngü başlatıldı"
 *  "17 Ağustos 2026 — Ayarlar güncellendi: döngü uzunluğu 30 gün olarak değiştirildi"
 */
class UserLogger(private val userLogDao: UserLogDao) {
    suspend fun log(message: String, category: String = "SİSTEM") {
        userLogDao.insert(
            UserLogEntity(
                timestamp = System.currentTimeMillis(),
                message = message,
                category = category
            )
        )
    }
}
