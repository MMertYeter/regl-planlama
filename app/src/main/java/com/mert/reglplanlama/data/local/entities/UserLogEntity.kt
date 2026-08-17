package com.mert.reglplanlama.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_log")
data class UserLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val message: String,   // "Yeni döngü başlatıldı" — sade, kullanıcı dilinde
    val category: String   // "DÖNGÜ" | "AYAR" | "SİSTEM"
)
