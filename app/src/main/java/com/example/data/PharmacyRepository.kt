package com.example.data

import com.example.data.local.ActiveSessionEntity
import com.example.data.local.EncryptedInvoiceEntity
import com.example.data.local.MedicineEntity
import com.example.data.local.PharmacyDao
import com.example.domain.ActiveBillingSession
import com.example.domain.BillMode
import com.example.domain.BillingCalculator
import com.example.domain.CartLineItem
import com.example.domain.CatalogMedicine
import com.example.domain.CustomerInfo
import com.example.domain.CustomerType
import com.example.domain.DecryptedInvoice
import com.example.domain.DiscountMode
import com.example.domain.MedicineForm
import com.example.domain.UnitMode
import com.example.security.KeystoreCryptoManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PharmacyRepository(
    private val dao: PharmacyDao,
    private val cryptoManager: KeystoreCryptoManager,
) {
    val catalogMedicines: Flow<List<CatalogMedicine>> = dao.observeAllMedicines().map { list ->
        list.map { it.toDomain() }
    }

    val recentInvoices: Flow<List<DecryptedInvoice>> = dao.observeRecentInvoices().map { entities ->
        withContext(Dispatchers.Default) {
            entities.map { entity -> decryptEntity(entity) }
        }
    }

    suspend fun ensureSeeded(): Unit = withContext(Dispatchers.IO) {
        if (dao.countMedicines() == 0) {
            dao.insertMedicines(defaultSeedMedicines())
        }
    }

    suspend fun getAllDecryptedInvoicesOnce(): List<DecryptedInvoice> = withContext(Dispatchers.IO) {
        dao.getAllInvoicesOnce().map { entity -> decryptEntity(entity) }
    }

    fun encryptInvoiceForStorage(invoice: DecryptedInvoice): EncryptedInvoiceEntity {
        val payload = JSONObject().apply {
            put("customerName", invoice.customer.name)
            put("customerAddress", invoice.customer.address)
            put("customerMobile", invoice.customer.mobile)
            put("customerType", invoice.customerType.name)
            put("discountMode", invoice.discountMode.name)
            put("subtotalCents", invoice.subtotalCents)
            put("discountCents", invoice.discountCents)
            put("paidCents", invoice.paidCents)
            put("dueCents", invoice.dueCents)
            put("returnCents", invoice.returnCents)
            put("isDraft", invoice.isDraft)
            put("isReturned", invoice.isReturned)
            put("returnedCents", invoice.returnedCents)
            put("billMode", invoice.billMode.name)
            put("isCashLocked", invoice.isCashLocked)
            put("items", itemsToJsonArray(invoice.items))
        }.toString()
        val encrypted = cryptoManager.encrypt(payload)
        return EncryptedInvoiceEntity(
            id = invoice.id,
            invoiceNumber = invoice.invoiceNumber,
            createdAt = invoice.createdAt,
            totalNetCents = invoice.totalNetCents,
            totalMrpCents = invoice.subtotalCents,
            overallDiscountPercent = invoice.overallDiscountPercent,
            paidCents = invoice.paidCents,
            isPaid = invoice.isPaid,
            isDraft = invoice.isDraft,
            encryptedPayloadBase64 = encrypted.cipherTextBase64,
            ivBase64 = encrypted.ivBase64,
            isEncryptedWithKeystore = encrypted.backedByKeystore,
        )
    }

    fun buildDefaultStarterCart(medicines: List<CatalogMedicine>): List<CartLineItem> {
        val starterOrder = listOf(
            "Ace Plus" to 30,
            "Seclo" to 30,
            "Napa Extra" to 30,
        )
        val byName = medicines.associateBy { it.name }
        return starterOrder.mapNotNull { (name, qty) ->
            val med = byName[name] ?: return@mapNotNull null
            CartLineItem(
                medicineId = med.id,
                name = med.name,
                powerNumber = med.powerNumber,
                formType = med.formType,
                sellingPriceCents = med.sellingPriceCents,
                quantity = qty,
                unitMode = UnitMode.PIECE,
                discountPercent = 0,
                imagePath = med.imagePath,
            )
        }
    }

    suspend fun addMedicine(
        name: String,
        powerNumber: String,
        formType: MedicineForm,
        sellingPriceCents: Long,
        barcode: String = "",
        imagePath: String = "",
    ): CatalogMedicine = withContext(Dispatchers.IO) {
        val entity = MedicineEntity(
            name = name.trim(),
            powerNumber = powerNumber.trim(),
            formType = formType.name,
            sellingPriceCents = sellingPriceCents.coerceAtLeast(0L),
            barcode = barcode.trim(),
            imagePath = imagePath.trim(),
        )
        val newId = dao.insertMedicine(entity)
        entity.copy(id = newId).toDomain()
    }

    suspend fun updateMedicine(
        id: Long,
        name: String,
        powerNumber: String,
        formType: MedicineForm,
        sellingPriceCents: Long,
        barcode: String = "",
        imagePath: String = "",
    ): CatalogMedicine? = withContext(Dispatchers.IO) {
        val previous = dao.getMedicineById(id)
        val cleanImagePath = imagePath.trim()
        if (previous != null && previous.imagePath.isNotBlank() && previous.imagePath != cleanImagePath) {
            ProductImageStorage.deleteImageIfLocal(previous.imagePath)
        }
        dao.updateMedicineFields(
            id = id,
            name = name.trim(),
            powerNumber = powerNumber.trim(),
            formType = formType.name,
            sellingPriceCents = sellingPriceCents.coerceAtLeast(0L),
            barcode = barcode.trim(),
            imagePath = cleanImagePath,
        )
        dao.getMedicineById(id)?.toDomain()
    }

    suspend fun deleteMedicine(medicineId: Long) = withContext(Dispatchers.IO) {
        val previous = dao.getMedicineById(medicineId)
        if (previous != null && previous.imagePath.isNotBlank()) {
            ProductImageStorage.deleteImageIfLocal(previous.imagePath)
        }
        dao.deleteMedicineById(medicineId)
    }

    suspend fun saveActiveSession(session: ActiveBillingSession) = withContext(Dispatchers.IO) {
        val json = JSONObject().apply {
            put("isOnBillPage", session.isOnBillPage)
            put("hasSavedCustomer", session.hasSavedCustomer)
            put("customerName", session.customer.name)
            put("customerAddress", session.customer.address)
            put("customerMobile", session.customer.mobile)
            put("customerType", session.customerType.name)
            put("discountMode", session.discountMode.name)
            put("discountInputText", session.discountInputText)
            put("cashTenderedText", session.cashTenderedText)
            put("billMode", session.billMode.name)
            if (session.editingInvoiceId != null) {
                put("editingInvoiceId", session.editingInvoiceId)
            }
            if (!session.editingInvoiceNumber.isNullOrBlank()) {
                put("editingInvoiceNumber", session.editingInvoiceNumber)
            }
            put("updatedAt", session.updatedAt)
            put("items", itemsToJsonArray(session.cartItems))
        }.toString()

        val encrypted = cryptoManager.encrypt(json)
        dao.upsertActiveSession(
            ActiveSessionEntity(
                id = 1,
                encryptedPayloadBase64 = encrypted.cipherTextBase64,
                ivBase64 = encrypted.ivBase64,
                isEncryptedWithKeystore = encrypted.backedByKeystore,
                updatedAt = session.updatedAt,
            ),
        )
    }

    suspend fun loadActiveSession(): ActiveBillingSession? = withContext(Dispatchers.IO) {
        val entity = dao.getActiveSession() ?: return@withContext null
        try {
            val plain = cryptoManager.decrypt(
                cipherTextBase64 = entity.encryptedPayloadBase64,
                ivBase64 = entity.ivBase64,
            )
            val obj = JSONObject(plain)
            val customer = CustomerInfo(
                name = obj.optString("customerName", ""),
                address = obj.optString("customerAddress", ""),
                mobile = obj.optString("customerMobile", ""),
            )
            val customerType = runCatching {
                CustomerType.valueOf(obj.optString("customerType", CustomerType.REGULAR.name))
            }.getOrDefault(CustomerType.REGULAR)
            val discountMode = runCatching {
                DiscountMode.valueOf(obj.optString("discountMode", DiscountMode.AMOUNT.name))
            }.getOrDefault(DiscountMode.AMOUNT)
            val editingId = if (obj.has("editingInvoiceId")) obj.optLong("editingInvoiceId", -1L).takeIf { it > 0L } else null
            val editingNum = obj.optString("editingInvoiceNumber", "").takeIf { it.isNotBlank() }
            val billMode = runCatching {
                BillMode.valueOf(obj.optString("billMode", BillMode.CASH.name))
            }.getOrDefault(BillMode.CASH)

            ActiveBillingSession(
                isOnBillPage = obj.optBoolean("isOnBillPage", true),
                hasSavedCustomer = obj.optBoolean("hasSavedCustomer", true),
                customer = customer,
                cartItems = parseItemsJsonArray(obj.optJSONArray("items")),
                customerType = customerType,
                discountMode = discountMode,
                discountInputText = obj.optString("discountInputText", "0"),
                cashTenderedText = obj.optString("cashTenderedText", ""),
                billMode = billMode,
                editingInvoiceId = editingId,
                editingInvoiceNumber = editingNum,
                updatedAt = obj.optLong("updatedAt", entity.updatedAt),
            )
        } catch (_: Throwable) {
            null
        }
    }

    suspend fun clearActiveSession() = withContext(Dispatchers.IO) {
        dao.clearActiveSession()
    }

    suspend fun generateNextCashBillNumber(timestamp: Long = System.currentTimeMillis()): String =
        withContext(Dispatchers.IO) {
            val datePart = SimpleDateFormat("yyMMdd", Locale.US).format(Date(timestamp))
            val prefix = "CB-$datePart-"
            val existingNumbers = dao.getInvoiceNumbersLike("$prefix%")
            val maxSeq = existingNumbers.mapNotNull { number ->
                number.removePrefix(prefix).toIntOrNull()
            }.maxOrNull() ?: 0
            val nextSeq = (maxSeq + 1).coerceAtLeast(1)
            "$prefix${nextSeq.toString().padStart(4, '0')}"
        }

    suspend fun saveEncryptedInvoice(
        customer: CustomerInfo,
        customerType: CustomerType,
        discountMode: DiscountMode,
        discountInputText: String,
        items: List<CartLineItem>,
        cashTenderedCents: Long,
        isDraft: Boolean = false,
        existingInvoiceId: Long? = null,
        billMode: BillMode = BillMode.CREDIT,
    ): DecryptedInvoice = withContext(Dispatchers.IO) {
        val existing = existingInvoiceId?.let { dao.getInvoiceById(it)?.let(::decryptEntity) }
        if (existing != null && existing.isCashLocked && !isDraft) {
            throw IllegalStateException("Cash bill ${existing.invoiceNumber} is locked after saving and cannot be edited.")
        }
        val effectiveBillMode = if (isDraft) billMode else (existing?.billMode ?: billMode)
        val isCashLocked = !isDraft && effectiveBillMode == BillMode.CASH
        val activeItems = items.filter { it.quantity > 0 }
        val preSettlement = BillingCalculator.calculateSettlement(
            items = activeItems,
            discountMode = discountMode,
            discountInputText = discountInputText,
            cashTenderedCents = cashTenderedCents,
        )
        val effectiveCashCents = if (isCashLocked && cashTenderedCents < preSettlement.finalTotalCents) {
            preSettlement.finalTotalCents
        } else {
            cashTenderedCents
        }
        val settlement = BillingCalculator.calculateSettlement(
            items = activeItems,
            discountMode = discountMode,
            discountInputText = discountInputText,
            cashTenderedCents = effectiveCashCents,
        )
        val now = existing?.createdAt ?: System.currentTimeMillis()
        val invoiceNumber = existing?.invoiceNumber ?: when {
            isDraft -> generateInvoiceNumber(now, isDraft = true)
            effectiveBillMode == BillMode.CASH -> generateNextCashBillNumber(now)
            else -> generateInvoiceNumber(now, isDraft = false)
        }
        val returnedCents = existing?.returnedCents ?: 0L
        val isReturned = existing?.isReturned ?: false

        persistInvoiceRecord(
            id = existing?.id ?: 0L,
            invoiceNumber = invoiceNumber,
            createdAt = now,
            customer = customer,
            customerType = customerType,
            discountMode = discountMode,
            items = activeItems,
            subtotalCents = settlement.subtotalCents,
            discountCents = settlement.discountCents,
            totalNetCents = settlement.finalTotalCents,
            paidCents = settlement.cashTenderedCents,
            dueCents = settlement.dueCents,
            returnCents = settlement.returnCents,
            overallDiscountPercent = settlement.discountPercentApplied,
            isPaid = settlement.isPaid,
            isDraft = isDraft,
            isReturned = isReturned,
            returnedCents = returnedCents,
            billMode = effectiveBillMode,
            isCashLocked = isCashLocked,
        )
    }

    suspend fun collectDuePayment(
        invoiceId: Long,
        collectedCents: Long,
    ): DecryptedInvoice? = withContext(Dispatchers.IO) {
        if (collectedCents <= 0L) return@withContext null
        val entity = dao.getInvoiceById(invoiceId) ?: return@withContext null
        val current = decryptEntity(entity)
        val newPaidCents = (current.paidCents + collectedCents).coerceAtLeast(0L)
        val newDueCents = (current.totalNetCents - newPaidCents).coerceAtLeast(0L)
        val newReturnCents = (newPaidCents - current.totalNetCents).coerceAtLeast(0L)
        val newIsPaid = current.totalNetCents == 0L || newDueCents == 0L

        persistInvoiceRecord(
            id = current.id,
            invoiceNumber = current.invoiceNumber,
            createdAt = current.createdAt,
            customer = current.customer,
            customerType = current.customerType,
            discountMode = current.discountMode,
            items = current.items,
            subtotalCents = current.subtotalCents,
            discountCents = current.discountCents,
            totalNetCents = current.totalNetCents,
            paidCents = newPaidCents,
            dueCents = newDueCents,
            returnCents = newReturnCents,
            overallDiscountPercent = current.overallDiscountPercent,
            isPaid = newIsPaid,
            isDraft = current.isDraft,
            isReturned = current.isReturned,
            returnedCents = current.returnedCents,
            billMode = current.billMode,
            isCashLocked = current.isCashLocked,
        )
    }

    suspend fun processInvoiceReturn(
        invoiceId: Long,
        returnedQuantitiesByIndex: Map<Int, Int>,
    ): DecryptedInvoice? = withContext(Dispatchers.IO) {
        val entity = dao.getInvoiceById(invoiceId) ?: return@withContext null
        val current = decryptEntity(entity)

        val updatedItems = current.items.mapIndexedNotNull { idx, item ->
            val returnQty = (returnedQuantitiesByIndex[idx] ?: 0).coerceIn(0, item.quantity)
            val remaining = (item.quantity - returnQty).coerceAtLeast(0)
            if (remaining > 0) item.copy(quantity = remaining) else null
        }

        val newSubtotalCents = BillingCalculator.calculateSubtotalCents(updatedItems)
        val newDiscountCents = if (newSubtotalCents <= 0L) {
            0L
        } else if (current.subtotalCents > 0L && current.discountCents > 0L) {
            java.math.BigDecimal(current.discountCents)
                .multiply(java.math.BigDecimal(newSubtotalCents))
                .divide(java.math.BigDecimal(current.subtotalCents), 0, java.math.RoundingMode.HALF_UP)
                .toLong()
                .coerceIn(0L, newSubtotalCents)
        } else {
            0L
        }
        val newTotalNetCents = (newSubtotalCents - newDiscountCents).coerceAtLeast(0L)
        val deltaReturned = (current.totalNetCents - newTotalNetCents).coerceAtLeast(0L)
        if (deltaReturned == 0L && updatedItems.size == current.items.size) {
            return@withContext current
        }

        val newDueCents = (newTotalNetCents - current.paidCents).coerceAtLeast(0L)
        val newReturnCents = (current.paidCents - newTotalNetCents).coerceAtLeast(0L)
        val newIsPaid = newTotalNetCents == 0L || newDueCents == 0L
        val totalReturnedCents = current.returnedCents + deltaReturned

        persistInvoiceRecord(
            id = current.id,
            invoiceNumber = current.invoiceNumber,
            createdAt = current.createdAt,
            customer = current.customer,
            customerType = current.customerType,
            discountMode = current.discountMode,
            items = updatedItems,
            subtotalCents = newSubtotalCents,
            discountCents = newDiscountCents,
            totalNetCents = newTotalNetCents,
            paidCents = current.paidCents,
            dueCents = newDueCents,
            returnCents = newReturnCents,
            overallDiscountPercent = current.overallDiscountPercent,
            isPaid = newIsPaid,
            isDraft = current.isDraft,
            isReturned = true,
            returnedCents = totalReturnedCents,
            billMode = current.billMode,
            isCashLocked = current.isCashLocked,
        )
    }

    private suspend fun persistInvoiceRecord(
        id: Long,
        invoiceNumber: String,
        createdAt: Long,
        customer: CustomerInfo,
        customerType: CustomerType,
        discountMode: DiscountMode,
        items: List<CartLineItem>,
        subtotalCents: Long,
        discountCents: Long,
        totalNetCents: Long,
        paidCents: Long,
        dueCents: Long,
        returnCents: Long,
        overallDiscountPercent: Int,
        isPaid: Boolean,
        isDraft: Boolean,
        isReturned: Boolean,
        returnedCents: Long,
        billMode: BillMode,
        isCashLocked: Boolean,
    ): DecryptedInvoice {
        val payloadJson = JSONObject().apply {
            put("invoiceNumber", invoiceNumber)
            put("createdAt", createdAt)
            put("isDraft", isDraft)
            put("isReturned", isReturned)
            put("returnedCents", returnedCents)
            put("billMode", billMode.name)
            put("isCashLocked", isCashLocked)
            put("customerName", customer.name)
            put("customerAddress", customer.address)
            put("customerMobile", customer.mobile)
            put("customerType", customerType.name)
            put("discountMode", discountMode.name)
            put("subtotalCents", subtotalCents)
            put("discountCents", discountCents)
            put("finalTotalCents", totalNetCents)
            put("paidCents", paidCents)
            put("dueCents", dueCents)
            put("returnCents", returnCents)
            put("items", itemsToJsonArray(items))
        }.toString()

        val encrypted = cryptoManager.encrypt(payloadJson)
        val entity = EncryptedInvoiceEntity(
            id = id,
            invoiceNumber = invoiceNumber,
            createdAt = createdAt,
            totalNetCents = totalNetCents,
            totalMrpCents = subtotalCents,
            overallDiscountPercent = overallDiscountPercent,
            paidCents = paidCents,
            isPaid = isPaid,
            isDraft = isDraft,
            encryptedPayloadBase64 = encrypted.cipherTextBase64,
            ivBase64 = encrypted.ivBase64,
            isEncryptedWithKeystore = encrypted.backedByKeystore,
        )
        val insertedId = dao.insertInvoice(entity)

        return DecryptedInvoice(
            id = if (id > 0L) id else insertedId,
            invoiceNumber = invoiceNumber,
            createdAt = createdAt,
            customer = customer,
            customerType = customerType,
            discountMode = discountMode,
            items = items,
            subtotalCents = subtotalCents,
            discountCents = discountCents,
            totalNetCents = totalNetCents,
            paidCents = paidCents,
            dueCents = dueCents,
            returnCents = returnCents,
            overallDiscountPercent = overallDiscountPercent,
            isPaid = isPaid,
            isDraft = isDraft,
            isReturned = isReturned,
            returnedCents = returnedCents,
            isEncryptedWithKeystore = encrypted.backedByKeystore,
            billMode = billMode,
            isCashLocked = isCashLocked,
        )
    }

    suspend fun deleteInvoice(id: Long) = withContext(Dispatchers.IO) {
        dao.deleteInvoiceById(id)
    }

    private fun itemsToJsonArray(items: List<CartLineItem>): JSONArray {
        val itemsArray = JSONArray()
        items.forEach { item ->
            itemsArray.put(
                JSONObject().apply {
                    put("medicineId", item.medicineId)
                    put("name", item.name)
                    put("powerNumber", item.powerNumber)
                    put("formType", item.formType.name)
                    put("sellingPriceCents", item.sellingPriceCents)
                    put("quantity", item.quantity)
                    put("unitMode", item.unitMode.name)
                    put("discountPercent", item.discountPercent)
                    put("imagePath", item.imagePath)
                },
            )
        }
        return itemsArray
    }

    private fun parseItemsJsonArray(itemsArray: JSONArray?): List<CartLineItem> {
        if (itemsArray == null) return emptyList()
        return buildList {
            for (i in 0 until itemsArray.length()) {
                val itemObj = itemsArray.getJSONObject(i)
                val form = runCatching {
                    MedicineForm.valueOf(itemObj.optString("formType", MedicineForm.TABLET.name))
                }.getOrDefault(MedicineForm.TABLET)
                val unitMode = runCatching {
                    UnitMode.valueOf(itemObj.optString("unitMode", UnitMode.PIECE.name))
                }.getOrDefault(UnitMode.PIECE)
                add(
                    CartLineItem(
                        medicineId = itemObj.optLong("medicineId"),
                        name = itemObj.optString("name"),
                        powerNumber = itemObj.optString("powerNumber"),
                        formType = form,
                        sellingPriceCents = itemObj.optLong("sellingPriceCents"),
                        quantity = itemObj.optInt("quantity"),
                        unitMode = unitMode,
                        discountPercent = itemObj.optInt("discountPercent", 0).coerceIn(0, 100),
                        imagePath = itemObj.optString("imagePath", ""),
                    ),
                )
            }
        }
    }

    private fun decryptEntity(entity: EncryptedInvoiceEntity): DecryptedInvoice {
        return try {
            val plainJson = cryptoManager.decrypt(
                cipherTextBase64 = entity.encryptedPayloadBase64,
                ivBase64 = entity.ivBase64,
            )
            val obj = JSONObject(plainJson)
            val items = parseItemsJsonArray(obj.optJSONArray("items"))
            val customer = CustomerInfo(
                name = obj.optString("customerName", ""),
                address = obj.optString("customerAddress", ""),
                mobile = obj.optString("customerMobile", ""),
            )
            val customerType = runCatching {
                CustomerType.valueOf(obj.optString("customerType", CustomerType.REGULAR.name))
            }.getOrDefault(CustomerType.REGULAR)
            val discountMode = runCatching {
                DiscountMode.valueOf(obj.optString("discountMode", DiscountMode.AMOUNT.name))
            }.getOrDefault(DiscountMode.AMOUNT)

            val resolvedIsDraft = obj.optBoolean("isDraft", entity.isDraft)
            val fallbackMode = if (entity.invoiceNumber.startsWith("CB-")) BillMode.CASH else BillMode.CREDIT
            val billMode = runCatching {
                BillMode.valueOf(obj.optString("billMode", fallbackMode.name))
            }.getOrDefault(fallbackMode)
            val isCashLocked = obj.optBoolean("isCashLocked", !resolvedIsDraft && billMode == BillMode.CASH)

            DecryptedInvoice(
                id = entity.id,
                invoiceNumber = entity.invoiceNumber,
                createdAt = entity.createdAt,
                customer = customer,
                customerType = customerType,
                discountMode = discountMode,
                items = items,
                subtotalCents = obj.optLong("subtotalCents", entity.totalMrpCents),
                discountCents = obj.optLong("discountCents", 0L),
                totalNetCents = entity.totalNetCents,
                paidCents = obj.optLong("paidCents", entity.paidCents),
                dueCents = obj.optLong("dueCents", 0L),
                returnCents = obj.optLong("returnCents", 0L),
                overallDiscountPercent = entity.overallDiscountPercent,
                isPaid = entity.isPaid,
                isDraft = resolvedIsDraft,
                isReturned = obj.optBoolean("isReturned", false),
                returnedCents = obj.optLong("returnedCents", 0L),
                isEncryptedWithKeystore = entity.isEncryptedWithKeystore,
                billMode = billMode,
                isCashLocked = isCashLocked,
            )
        } catch (_: Throwable) {
            val fallbackMode = if (entity.invoiceNumber.startsWith("CB-")) BillMode.CASH else BillMode.CREDIT
            DecryptedInvoice(
                id = entity.id,
                invoiceNumber = entity.invoiceNumber,
                createdAt = entity.createdAt,
                customer = CustomerInfo(),
                customerType = CustomerType.REGULAR,
                discountMode = DiscountMode.AMOUNT,
                items = emptyList(),
                subtotalCents = entity.totalMrpCents,
                discountCents = (entity.totalMrpCents - entity.totalNetCents).coerceAtLeast(0L),
                totalNetCents = entity.totalNetCents,
                paidCents = entity.paidCents,
                dueCents = (entity.totalNetCents - entity.paidCents).coerceAtLeast(0L),
                returnCents = (entity.paidCents - entity.totalNetCents).coerceAtLeast(0L),
                overallDiscountPercent = entity.overallDiscountPercent,
                isPaid = entity.isPaid,
                isDraft = entity.isDraft,
                isReturned = false,
                returnedCents = 0L,
                isEncryptedWithKeystore = entity.isEncryptedWithKeystore,
                billMode = fallbackMode,
                isCashLocked = !entity.isDraft && fallbackMode == BillMode.CASH,
            )
        }
    }

    private fun MedicineEntity.toDomain(): CatalogMedicine {
        val parsedForm = runCatching { MedicineForm.valueOf(formType) }.getOrDefault(MedicineForm.TABLET)
        return CatalogMedicine(
            id = id,
            name = name,
            powerNumber = powerNumber,
            formType = parsedForm,
            sellingPriceCents = sellingPriceCents,
            barcode = barcode,
            imagePath = imagePath,
        )
    }

    private fun generateInvoiceNumber(timestamp: Long, isDraft: Boolean): String {
        val formatter = SimpleDateFormat("yyMMdd-HHmmss", Locale.US)
        val prefix = if (isDraft) "DRF" else "SM"
        return "$prefix-${formatter.format(Date(timestamp))}"
    }

    private fun defaultSeedMedicines(): List<MedicineEntity> = listOf(
        MedicineEntity(
            name = "Ace Plus",
            powerNumber = "500+65",
            formType = MedicineForm.TABLET.name,
            sellingPriceCents = 225L,
            barcode = "8901001000017",
            isDefaultCartItem = true,
            defaultCartQuantity = 30,
        ),
        MedicineEntity(
            name = "Seclo",
            powerNumber = "20",
            formType = MedicineForm.CAPSULE.name,
            sellingPriceCents = 540L,
            barcode = "8901001000024",
            isDefaultCartItem = true,
            defaultCartQuantity = 30,
        ),
        MedicineEntity(
            name = "Napa Extra",
            powerNumber = "500+65",
            formType = MedicineForm.TABLET.name,
            sellingPriceCents = 220L,
            barcode = "8901001000031",
            isDefaultCartItem = true,
            defaultCartQuantity = 30,
        ),
        MedicineEntity(
            name = "Maxpro",
            powerNumber = "20",
            formType = MedicineForm.CAPSULE.name,
            sellingPriceCents = 630L,
            barcode = "8901001000048",
        ),
        MedicineEntity(
            name = "Sertraline / Zoloft",
            powerNumber = "50",
            formType = MedicineForm.CAPSULE.name,
            sellingPriceCents = 1056L,
            barcode = "8901001000055",
        ),
        MedicineEntity(
            name = "Azithrocin",
            powerNumber = "500",
            formType = MedicineForm.TABLET.name,
            sellingPriceCents = 3080L,
            barcode = "8901001000062",
        ),
        MedicineEntity(
            name = "Tuska Plus",
            powerNumber = "100",
            formType = MedicineForm.SYRUP.name,
            sellingPriceCents = 8500L,
            barcode = "8901001000079",
        ),
        MedicineEntity(
            name = "Napa Syrup",
            powerNumber = "60",
            formType = MedicineForm.SYRUP.name,
            sellingPriceCents = 3500L,
            barcode = "8901001000086",
        ),
        MedicineEntity(
            name = "Sergel",
            powerNumber = "20",
            formType = MedicineForm.CAPSULE.name,
            sellingPriceCents = 630L,
            barcode = "8901001000093",
        ),
        MedicineEntity(
            name = "Monas",
            powerNumber = "10",
            formType = MedicineForm.TABLET.name,
            sellingPriceCents = 1575L,
            barcode = "8901001000109",
        ),
        MedicineEntity(
            name = "Ciprocin",
            powerNumber = "500",
            formType = MedicineForm.TABLET.name,
            sellingPriceCents = 1320L,
            barcode = "8901001000116",
        ),
        MedicineEntity(
            name = "Fexo",
            powerNumber = "120",
            formType = MedicineForm.TABLET.name,
            sellingPriceCents = 720L,
            barcode = "8901001000123",
        ),
    )
}
