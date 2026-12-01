package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "encrypted_invoices",
    indices = [Index(value = ["createdAt"])],
)
data class EncryptedInvoiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val invoiceNumber: String,
    val createdAt: Long,
    val totalNetCents: Long,
    val totalMrpCents: Long,
    val overallDiscountPercent: Int,
    val paidCents: Long,
    val isPaid: Boolean,
    val isDraft: Boolean = false,
    val encryptedPayloadBase64: String,
    val ivBase64: String,
    val isEncryptedWithKeystore: Boolean,
)
