package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "medicines",
    indices = [
        Index(value = ["name"]),
        Index(value = ["barcode"]),
    ],
)
data class MedicineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val powerNumber: String,
    val formType: String,
    val sellingPriceCents: Long,
    val barcode: String = "",
    val isDefaultCartItem: Boolean = false,
    val defaultCartQuantity: Int = 0,
    val updatedAt: Long = System.currentTimeMillis(),
    val imagePath: String = "",
)
