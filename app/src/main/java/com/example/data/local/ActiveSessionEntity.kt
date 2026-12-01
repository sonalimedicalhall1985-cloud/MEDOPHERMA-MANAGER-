package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "active_session")
data class ActiveSessionEntity(
    @PrimaryKey val id: Int = 1,
    val encryptedPayloadBase64: String,
    val ivBase64: String,
    val isEncryptedWithKeystore: Boolean,
    val updatedAt: Long = System.currentTimeMillis(),
)
