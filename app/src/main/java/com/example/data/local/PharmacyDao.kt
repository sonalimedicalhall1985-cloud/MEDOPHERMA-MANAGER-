package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PharmacyDao {
    @Query("SELECT * FROM medicines ORDER BY isDefaultCartItem DESC, name ASC")
    fun observeAllMedicines(): Flow<List<MedicineEntity>>

    @Query("SELECT COUNT(*) FROM medicines")
    suspend fun countMedicines(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicine(medicine: MedicineEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicines(medicines: List<MedicineEntity>)

    @Query(
        "UPDATE medicines SET name = :name, powerNumber = :powerNumber, formType = :formType, sellingPriceCents = :sellingPriceCents, barcode = :barcode, imagePath = :imagePath WHERE id = :id",
    )
    suspend fun updateMedicineFields(
        id: Long,
        name: String,
        powerNumber: String,
        formType: String,
        sellingPriceCents: Long,
        barcode: String,
        imagePath: String,
    )

    @Query("SELECT * FROM medicines WHERE id = :id LIMIT 1")
    suspend fun getMedicineById(id: Long): MedicineEntity?

    @Query("DELETE FROM medicines WHERE id = :id")
    suspend fun deleteMedicineById(id: Long)

    @Query("SELECT * FROM encrypted_invoices ORDER BY createdAt DESC")
    fun observeRecentInvoices(): Flow<List<EncryptedInvoiceEntity>>

    @Query("SELECT * FROM encrypted_invoices WHERE id = :id LIMIT 1")
    suspend fun getInvoiceById(id: Long): EncryptedInvoiceEntity?

    @Query("SELECT invoiceNumber FROM encrypted_invoices WHERE invoiceNumber LIKE :prefixPattern")
    suspend fun getInvoiceNumbersLike(prefixPattern: String): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoice(invoice: EncryptedInvoiceEntity): Long

    @Query("DELETE FROM encrypted_invoices WHERE id = :id")
    suspend fun deleteInvoiceById(id: Long)

    @Query("SELECT * FROM active_session WHERE id = 1 LIMIT 1")
    suspend fun getActiveSession(): ActiveSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertActiveSession(session: ActiveSessionEntity)

    @Query("DELETE FROM active_session")
    suspend fun clearActiveSession()

    @Query("SELECT * FROM medicines")
    suspend fun getAllMedicinesOnce(): List<MedicineEntity>

    @Query("SELECT * FROM encrypted_invoices")
    suspend fun getAllInvoicesOnce(): List<EncryptedInvoiceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoices(invoices: List<EncryptedInvoiceEntity>)

    @Query("DELETE FROM medicines")
    suspend fun clearAllMedicines()

    @Query("DELETE FROM encrypted_invoices")
    suspend fun clearAllInvoices()
}
