package com.example.security

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.example.data.local.CashbookEntryEntity
import com.example.data.local.CommunicationLogEntity
import com.example.data.local.CompanyEntity
import com.example.data.local.CompanyInvoiceEntity
import com.example.data.local.CompanyPaymentEntity
import com.example.data.local.EncryptedInvoiceEntity
import com.example.data.local.MedicineEntity
import com.example.data.local.OrderScheduleEntity
import com.example.data.local.PharmacyDatabase
import com.example.data.local.PurchaseOrderEntity
import com.example.data.local.RepVisitEntity
import com.example.data.local.SalaryPaymentEntity
import com.example.data.local.SalesRepEntity
import com.example.data.local.StaffJobEntity
import com.example.data.local.StaffMemberEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.nio.charset.StandardCharsets

data class BackupRestoreSummary(
    val medicinesCount: Int,
    val invoicesCount: Int,
    val companiesCount: Int,
    val purchaseOrdersCount: Int,
    val cashbookEntriesCount: Int,
    val staffJobsCount: Int,
    val staffMembersCount: Int = 0,
    val salaryPaymentsCount: Int = 0,
)

class EncryptedBackupManager(
    private val database: PharmacyDatabase,
    private val cryptoManager: KeystoreCryptoManager = KeystoreCryptoManager(BACKUP_KEY_ALIAS),
) {
    private val pharmacyDao = database.pharmacyDao()
    private val operationsDao = database.operationsDao()

    suspend fun exportToUri(context: Context, targetUri: Uri): Result<BackupRestoreSummary> =
        withContext(Dispatchers.IO) {
            runCatching {
                val (envelope, summary) = createEncryptedBackupEnvelope()
                val stream = context.contentResolver.openOutputStream(targetUri)
                    ?: error("Unable to open output stream for backup file.")
                stream.use { out ->
                    out.write(envelope.toByteArray(StandardCharsets.UTF_8))
                    out.flush()
                }
                summary
            }
        }

    suspend fun importFromUri(context: Context, sourceUri: Uri): Result<BackupRestoreSummary> =
        withContext(Dispatchers.IO) {
            runCatching {
                val stream = context.contentResolver.openInputStream(sourceUri)
                    ?: error("Unable to open input stream for backup file.")
                val envelope = stream.bufferedReader(StandardCharsets.UTF_8).use { it.readText() }
                restoreFromEncryptedBackupEnvelope(envelope)
            }
        }

    suspend fun createEncryptedBackupEnvelope(): Pair<String, BackupRestoreSummary> =
        withContext(Dispatchers.IO) {
            val (plainJson, summary) = exportPlainSnapshotJson()
            val encrypted = cryptoManager.encrypt(plainJson)
            val envelope = JSONObject().apply {
                put("format", FORMAT_VERSION)
                put("exportedAtMillis", System.currentTimeMillis())
                put("ivBase64", encrypted.ivBase64)
                put("cipherTextBase64", encrypted.cipherTextBase64)
                put("backedByKeystore", encrypted.backedByKeystore)
            }.toString()
            envelope to summary
        }

    suspend fun restoreFromEncryptedBackupEnvelope(envelopeJson: String): BackupRestoreSummary =
        withContext(Dispatchers.IO) {
            val root = JSONObject(envelopeJson)
            val format = root.optString("format", "")
            require(format == FORMAT_VERSION) { "Unsupported backup format: $format" }
            val ivBase64 = root.getString("ivBase64")
            val cipherTextBase64 = root.getString("cipherTextBase64")
            val decrypted = cryptoManager.decrypt(cipherTextBase64, ivBase64)
            restorePlainSnapshotJson(decrypted)
        }

    suspend fun exportPlainSnapshotJson(): Pair<String, BackupRestoreSummary> =
        withContext(Dispatchers.IO) {
            val medicines = pharmacyDao.getAllMedicinesOnce()
            val invoices = pharmacyDao.getAllInvoicesOnce()
            val companies = operationsDao.getAllCompaniesOnce()
            val orders = operationsDao.getAllPurchaseOrdersOnce()
            val schedules = operationsDao.getAllOrderSchedulesOnce()
            val companyInvoices = operationsDao.getAllCompanyInvoicesOnce()
            val companyPayments = operationsDao.getAllCompanyPaymentsOnce()
            val cashbook = operationsDao.getAllCashbookEntriesOnce()
            val reps = operationsDao.getAllSalesRepsOnce()
            val visits = operationsDao.getAllRepVisitsOnce()
            val commLogs = operationsDao.getAllCommunicationLogsOnce()
            val staffJobs = operationsDao.getAllStaffJobsOnce()
            val staffMembers = operationsDao.getAllStaffMembersOnce()
            val salaryPayments = operationsDao.getAllSalaryPaymentsOnce()

            val payload = JSONObject().apply {
                put("schemaVersion", 2)
                put("medicines", encodeMedicines(medicines))
                put("invoices", encodeInvoices(invoices))
                put("companies", encodeCompanies(companies))
                put("purchaseOrders", encodePurchaseOrders(orders))
                put("orderSchedules", encodeOrderSchedules(schedules))
                put("companyInvoices", encodeCompanyInvoices(companyInvoices))
                put("companyPayments", encodeCompanyPayments(companyPayments))
                put("cashbookEntries", encodeCashbookEntries(cashbook))
                put("salesReps", encodeSalesReps(reps))
                put("repVisits", encodeRepVisits(visits))
                put("communicationLogs", encodeCommunicationLogs(commLogs))
                put("staffJobs", encodeStaffJobs(staffJobs))
                put("staffMembers", encodeStaffMembers(staffMembers))
                put("salaryPayments", encodeSalaryPayments(salaryPayments))
            }.toString()

            val summary = BackupRestoreSummary(
                medicinesCount = medicines.size,
                invoicesCount = invoices.size,
                companiesCount = companies.size,
                purchaseOrdersCount = orders.size,
                cashbookEntriesCount = cashbook.size,
                staffJobsCount = staffJobs.size,
                staffMembersCount = staffMembers.size,
                salaryPaymentsCount = salaryPayments.size,
            )
            payload to summary
        }

    suspend fun restorePlainSnapshotJson(plainJson: String): BackupRestoreSummary =
        withContext(Dispatchers.IO) {
            val root = JSONObject(plainJson)
            val medicines = decodeMedicines(root.optJSONArray("medicines"))
            val invoices = decodeInvoices(root.optJSONArray("invoices"))
            val companies = decodeCompanies(root.optJSONArray("companies"))
            val orders = decodePurchaseOrders(root.optJSONArray("purchaseOrders"))
            val schedules = decodeOrderSchedules(root.optJSONArray("orderSchedules"))
            val companyInvoices = decodeCompanyInvoices(root.optJSONArray("companyInvoices"))
            val companyPayments = decodeCompanyPayments(root.optJSONArray("companyPayments"))
            val cashbook = decodeCashbookEntries(root.optJSONArray("cashbookEntries"))
            val reps = decodeSalesReps(root.optJSONArray("salesReps"))
            val visits = decodeRepVisits(root.optJSONArray("repVisits"))
            val commLogs = decodeCommunicationLogs(root.optJSONArray("communicationLogs"))
            val staffJobs = decodeStaffJobs(root.optJSONArray("staffJobs"))
            val staffMembers = decodeStaffMembers(root.optJSONArray("staffMembers"))
            val salaryPayments = decodeSalaryPayments(root.optJSONArray("salaryPayments"))

            database.withTransaction {
                pharmacyDao.clearAllInvoices()
                pharmacyDao.clearAllMedicines()
                operationsDao.clearAllSalaryPayments()
                operationsDao.clearAllStaffMembers()
                operationsDao.clearAllStaffJobs()
                operationsDao.clearAllCommunicationLogs()
                operationsDao.clearAllRepVisits()
                operationsDao.clearAllSalesReps()
                operationsDao.clearAllCashbookEntries()
                operationsDao.clearAllCompanyPayments()
                operationsDao.clearAllCompanyInvoices()
                operationsDao.clearAllOrderSchedules()
                operationsDao.clearAllPurchaseOrders()
                operationsDao.clearAllCompanies()

                if (medicines.isNotEmpty()) pharmacyDao.insertMedicines(medicines)
                if (invoices.isNotEmpty()) pharmacyDao.insertInvoices(invoices)
                if (companies.isNotEmpty()) operationsDao.insertCompanies(companies)
                orders.forEach { operationsDao.insertPurchaseOrder(it) }
                schedules.forEach { operationsDao.insertOrderSchedule(it) }
                companyInvoices.forEach { operationsDao.insertCompanyInvoice(it) }
                companyPayments.forEach { operationsDao.insertCompanyPayment(it) }
                cashbook.forEach { operationsDao.insertCashbookEntry(it) }
                if (reps.isNotEmpty()) operationsDao.insertSalesReps(reps)
                visits.forEach { operationsDao.insertRepVisit(it) }
                commLogs.forEach { operationsDao.insertCommunicationLog(it) }
                staffJobs.forEach { operationsDao.insertStaffJob(it) }
                if (staffMembers.isNotEmpty()) operationsDao.insertStaffMembers(staffMembers)
                salaryPayments.forEach { operationsDao.insertSalaryPayment(it) }
            }

            BackupRestoreSummary(
                medicinesCount = medicines.size,
                invoicesCount = invoices.size,
                companiesCount = companies.size,
                purchaseOrdersCount = orders.size,
                cashbookEntriesCount = cashbook.size,
                staffJobsCount = staffJobs.size,
                staffMembersCount = staffMembers.size,
                salaryPaymentsCount = salaryPayments.size,
            )
        }

    private fun encodeMedicines(list: List<MedicineEntity>) = JSONArray().apply {
        list.forEach { m ->
            put(
                JSONObject().apply {
                    put("id", m.id)
                    put("name", m.name)
                    put("powerNumber", m.powerNumber)
                    put("formType", m.formType)
                    put("sellingPriceCents", m.sellingPriceCents)
                    put("barcode", m.barcode)
                    put("isDefaultCartItem", m.isDefaultCartItem)
                    put("defaultCartQuantity", m.defaultCartQuantity)
                    put("updatedAt", m.updatedAt)
                    put("imagePath", m.imagePath)
                },
            )
        }
    }

    private fun decodeMedicines(arr: JSONArray?): List<MedicineEntity> {
        if (arr == null) return emptyList()
        return List(arr.length()) { idx ->
            val o = arr.getJSONObject(idx)
            MedicineEntity(
                id = o.optLong("id", 0L),
                name = o.optString("name", ""),
                powerNumber = o.optString("powerNumber", ""),
                formType = o.optString("formType", "TABLET"),
                sellingPriceCents = o.optLong("sellingPriceCents", 0L),
                barcode = o.optString("barcode", ""),
                isDefaultCartItem = o.optBoolean("isDefaultCartItem", false),
                defaultCartQuantity = o.optInt("defaultCartQuantity", 0),
                updatedAt = o.optLong("updatedAt", 0L),
                imagePath = o.optString("imagePath", ""),
            )
        }
    }

    private fun encodeInvoices(list: List<EncryptedInvoiceEntity>) = JSONArray().apply {
        list.forEach { inv ->
            put(
                JSONObject().apply {
                    put("id", inv.id)
                    put("invoiceNumber", inv.invoiceNumber)
                    put("createdAt", inv.createdAt)
                    put("totalNetCents", inv.totalNetCents)
                    put("totalMrpCents", inv.totalMrpCents)
                    put("overallDiscountPercent", inv.overallDiscountPercent)
                    put("paidCents", inv.paidCents)
                    put("isPaid", inv.isPaid)
                    put("isDraft", inv.isDraft)
                    put("encryptedPayloadBase64", inv.encryptedPayloadBase64)
                    put("ivBase64", inv.ivBase64)
                    put("isEncryptedWithKeystore", inv.isEncryptedWithKeystore)
                },
            )
        }
    }

    private fun decodeInvoices(arr: JSONArray?): List<EncryptedInvoiceEntity> {
        if (arr == null) return emptyList()
        return List(arr.length()) { idx ->
            val o = arr.getJSONObject(idx)
            EncryptedInvoiceEntity(
                id = o.optLong("id", 0L),
                invoiceNumber = o.optString("invoiceNumber", ""),
                createdAt = o.optLong("createdAt", 0L),
                totalNetCents = o.optLong("totalNetCents", 0L),
                totalMrpCents = o.optLong("totalMrpCents", 0L),
                overallDiscountPercent = o.optInt("overallDiscountPercent", 0),
                paidCents = o.optLong("paidCents", 0L),
                isPaid = o.optBoolean("isPaid", false),
                isDraft = o.optBoolean("isDraft", false),
                encryptedPayloadBase64 = o.optString("encryptedPayloadBase64", ""),
                ivBase64 = o.optString("ivBase64", ""),
                isEncryptedWithKeystore = o.optBoolean("isEncryptedWithKeystore", false),
            )
        }
    }

    private fun encodeCompanies(list: List<CompanyEntity>) = JSONArray().apply {
        list.forEach { c ->
            put(
                JSONObject().apply {
                    put("id", c.id)
                    put("name", c.name)
                    put("shortCode", c.shortCode)
                    put("phone", c.phone)
                    put("email", c.email)
                    put("address", c.address)
                    put("paymentTerms", c.paymentTerms)
                    put("notes", c.notes)
                    put("isActive", c.isActive)
                    put("createdAt", c.createdAt)
                },
            )
        }
    }

    private fun decodeCompanies(arr: JSONArray?): List<CompanyEntity> {
        if (arr == null) return emptyList()
        return List(arr.length()) { idx ->
            val o = arr.getJSONObject(idx)
            CompanyEntity(
                id = o.optLong("id", 0L),
                name = o.optString("name", ""),
                shortCode = o.optString("shortCode", ""),
                phone = o.optString("phone", ""),
                email = o.optString("email", ""),
                address = o.optString("address", ""),
                paymentTerms = o.optString("paymentTerms", ""),
                notes = o.optString("notes", ""),
                isActive = o.optBoolean("isActive", true),
                createdAt = o.optLong("createdAt", 0L),
            )
        }
    }

    private fun encodePurchaseOrders(list: List<PurchaseOrderEntity>) = JSONArray().apply {
        list.forEach { po ->
            put(
                JSONObject().apply {
                    put("id", po.id)
                    put("orderNumber", po.orderNumber)
                    put("companyId", po.companyId)
                    put("companyName", po.companyName)
                    put("orderDateMillis", po.orderDateMillis)
                    put("expectedDeliveryDateMillis", po.expectedDeliveryDateMillis ?: JSONObject.NULL)
                    put("scheduleType", po.scheduleType)
                    put("deliveryStatus", po.deliveryStatus)
                    put("itemsJson", po.itemsJson)
                    put("totalAmountCents", po.totalAmountCents)
                    put("notes", po.notes)
                    put("createdAt", po.createdAt)
                    put("updatedAt", po.updatedAt)
                },
            )
        }
    }

    private fun decodePurchaseOrders(arr: JSONArray?): List<PurchaseOrderEntity> {
        if (arr == null) return emptyList()
        return List(arr.length()) { idx ->
            val o = arr.getJSONObject(idx)
            PurchaseOrderEntity(
                id = o.optLong("id", 0L),
                orderNumber = o.optString("orderNumber", ""),
                companyId = o.optLong("companyId", 0L),
                companyName = o.optString("companyName", ""),
                orderDateMillis = o.optLong("orderDateMillis", 0L),
                expectedDeliveryDateMillis = if (o.isNull("expectedDeliveryDateMillis")) null else o.optLong("expectedDeliveryDateMillis"),
                scheduleType = o.optString("scheduleType", "ONE_TIME"),
                deliveryStatus = o.optString("deliveryStatus", "ORDERED"),
                itemsJson = o.optString("itemsJson", "[]"),
                totalAmountCents = o.optLong("totalAmountCents", 0L),
                notes = o.optString("notes", ""),
                createdAt = o.optLong("createdAt", 0L),
                updatedAt = o.optLong("updatedAt", 0L),
            )
        }
    }

    private fun encodeOrderSchedules(list: List<OrderScheduleEntity>) = JSONArray().apply {
        list.forEach { s ->
            put(
                JSONObject().apply {
                    put("id", s.id)
                    put("companyId", s.companyId)
                    put("companyName", s.companyName)
                    put("title", s.title)
                    put("scheduleType", s.scheduleType)
                    put("dayOfMonth", s.dayOfMonth)
                    put("nextRunDateMillis", s.nextRunDateMillis)
                    put("expectedLeadDays", s.expectedLeadDays)
                    put("itemsJson", s.itemsJson)
                    put("notes", s.notes)
                    put("isActive", s.isActive)
                    put("lastGeneratedAt", s.lastGeneratedAt ?: JSONObject.NULL)
                    put("createdAt", s.createdAt)
                },
            )
        }
    }

    private fun decodeOrderSchedules(arr: JSONArray?): List<OrderScheduleEntity> {
        if (arr == null) return emptyList()
        return List(arr.length()) { idx ->
            val o = arr.getJSONObject(idx)
            OrderScheduleEntity(
                id = o.optLong("id", 0L),
                companyId = o.optLong("companyId", 0L),
                companyName = o.optString("companyName", ""),
                title = o.optString("title", ""),
                scheduleType = o.optString("scheduleType", "MONTHLY"),
                dayOfMonth = o.optInt("dayOfMonth", 1),
                nextRunDateMillis = o.optLong("nextRunDateMillis", 0L),
                expectedLeadDays = o.optInt("expectedLeadDays", 2),
                itemsJson = o.optString("itemsJson", "[]"),
                notes = o.optString("notes", ""),
                isActive = o.optBoolean("isActive", true),
                lastGeneratedAt = if (o.isNull("lastGeneratedAt")) null else o.optLong("lastGeneratedAt"),
                createdAt = o.optLong("createdAt", 0L),
            )
        }
    }

    private fun encodeCompanyInvoices(list: List<CompanyInvoiceEntity>) = JSONArray().apply {
        list.forEach { inv ->
            put(
                JSONObject().apply {
                    put("id", inv.id)
                    put("invoiceNumber", inv.invoiceNumber)
                    put("companyId", inv.companyId)
                    put("companyName", inv.companyName)
                    put("purchaseOrderId", inv.purchaseOrderId ?: JSONObject.NULL)
                    put("purchaseOrderNumber", inv.purchaseOrderNumber)
                    put("invoiceDateMillis", inv.invoiceDateMillis)
                    put("dueDateMillis", inv.dueDateMillis ?: JSONObject.NULL)
                    put("subtotalCents", inv.subtotalCents)
                    put("discountCents", inv.discountCents)
                    put("netTotalCents", inv.netTotalCents)
                    put("notes", inv.notes)
                    put("createdAt", inv.createdAt)
                },
            )
        }
    }

    private fun decodeCompanyInvoices(arr: JSONArray?): List<CompanyInvoiceEntity> {
        if (arr == null) return emptyList()
        return List(arr.length()) { idx ->
            val o = arr.getJSONObject(idx)
            CompanyInvoiceEntity(
                id = o.optLong("id", 0L),
                invoiceNumber = o.optString("invoiceNumber", ""),
                companyId = o.optLong("companyId", 0L),
                companyName = o.optString("companyName", ""),
                purchaseOrderId = if (o.isNull("purchaseOrderId")) null else o.optLong("purchaseOrderId"),
                purchaseOrderNumber = o.optString("purchaseOrderNumber", ""),
                invoiceDateMillis = o.optLong("invoiceDateMillis", 0L),
                dueDateMillis = if (o.isNull("dueDateMillis")) null else o.optLong("dueDateMillis"),
                subtotalCents = o.optLong("subtotalCents", 0L),
                discountCents = o.optLong("discountCents", 0L),
                netTotalCents = o.optLong("netTotalCents", 0L),
                notes = o.optString("notes", ""),
                createdAt = o.optLong("createdAt", 0L),
            )
        }
    }

    private fun encodeCompanyPayments(list: List<CompanyPaymentEntity>) = JSONArray().apply {
        list.forEach { p ->
            put(
                JSONObject().apply {
                    put("id", p.id)
                    put("companyId", p.companyId)
                    put("companyName", p.companyName)
                    put("invoiceId", p.invoiceId ?: JSONObject.NULL)
                    put("invoiceNumber", p.invoiceNumber)
                    put("amountCents", p.amountCents)
                    put("paymentMethod", p.paymentMethod)
                    put("referenceNumber", p.referenceNumber)
                    put("paidAtMillis", p.paidAtMillis)
                    put("notes", p.notes)
                    put("createdAt", p.createdAt)
                },
            )
        }
    }

    private fun decodeCompanyPayments(arr: JSONArray?): List<CompanyPaymentEntity> {
        if (arr == null) return emptyList()
        return List(arr.length()) { idx ->
            val o = arr.getJSONObject(idx)
            CompanyPaymentEntity(
                id = o.optLong("id", 0L),
                companyId = o.optLong("companyId", 0L),
                companyName = o.optString("companyName", ""),
                invoiceId = if (o.isNull("invoiceId")) null else o.optLong("invoiceId"),
                invoiceNumber = o.optString("invoiceNumber", ""),
                amountCents = o.optLong("amountCents", 0L),
                paymentMethod = o.optString("paymentMethod", "CASH"),
                referenceNumber = o.optString("referenceNumber", ""),
                paidAtMillis = o.optLong("paidAtMillis", 0L),
                notes = o.optString("notes", ""),
                createdAt = o.optLong("createdAt", 0L),
            )
        }
    }

    private fun encodeCashbookEntries(list: List<CashbookEntryEntity>) = JSONArray().apply {
        list.forEach { c ->
            put(
                JSONObject().apply {
                    put("id", c.id)
                    put("entryType", c.entryType)
                    put("category", c.category)
                    put("amountCents", c.amountCents)
                    put("paymentMethod", c.paymentMethod)
                    put("referenceLabel", c.referenceLabel)
                    put("note", c.note)
                    put("entryTimestampMillis", c.entryTimestampMillis)
                    put("linkedEntityType", c.linkedEntityType)
                    put("linkedEntityId", c.linkedEntityId ?: JSONObject.NULL)
                    put("createdAt", c.createdAt)
                },
            )
        }
    }

    private fun decodeCashbookEntries(arr: JSONArray?): List<CashbookEntryEntity> {
        if (arr == null) return emptyList()
        return List(arr.length()) { idx ->
            val o = arr.getJSONObject(idx)
            CashbookEntryEntity(
                id = o.optLong("id", 0L),
                entryType = o.optString("entryType", "CASH_IN"),
                category = o.optString("category", "OTHER"),
                amountCents = o.optLong("amountCents", 0L),
                paymentMethod = o.optString("paymentMethod", "CASH"),
                referenceLabel = o.optString("referenceLabel", ""),
                note = o.optString("note", ""),
                entryTimestampMillis = o.optLong("entryTimestampMillis", 0L),
                linkedEntityType = o.optString("linkedEntityType", ""),
                linkedEntityId = if (o.isNull("linkedEntityId")) null else o.optLong("linkedEntityId"),
                createdAt = o.optLong("createdAt", 0L),
            )
        }
    }

    private fun encodeSalesReps(list: List<SalesRepEntity>) = JSONArray().apply {
        list.forEach { r ->
            put(
                JSONObject().apply {
                    put("id", r.id)
                    put("companyId", r.companyId)
                    put("companyName", r.companyName)
                    put("name", r.name)
                    put("phone", r.phone)
                    put("whatsappPhone", r.whatsappPhone)
                    put("territory", r.territory)
                    put("designation", r.designation)
                    put("notes", r.notes)
                    put("isActive", r.isActive)
                    put("createdAt", r.createdAt)
                },
            )
        }
    }

    private fun decodeSalesReps(arr: JSONArray?): List<SalesRepEntity> {
        if (arr == null) return emptyList()
        return List(arr.length()) { idx ->
            val o = arr.getJSONObject(idx)
            SalesRepEntity(
                id = o.optLong("id", 0L),
                companyId = o.optLong("companyId", 0L),
                companyName = o.optString("companyName", ""),
                name = o.optString("name", ""),
                phone = o.optString("phone", ""),
                whatsappPhone = o.optString("whatsappPhone", ""),
                territory = o.optString("territory", ""),
                designation = o.optString("designation", "Medical Representative"),
                notes = o.optString("notes", ""),
                isActive = o.optBoolean("isActive", true),
                createdAt = o.optLong("createdAt", 0L),
            )
        }
    }

    private fun encodeRepVisits(list: List<RepVisitEntity>) = JSONArray().apply {
        list.forEach { v ->
            put(
                JSONObject().apply {
                    put("id", v.id)
                    put("repId", v.repId)
                    put("repName", v.repName)
                    put("companyId", v.companyId)
                    put("companyName", v.companyName)
                    put("visitTimestampMillis", v.visitTimestampMillis)
                    put("discussionSummary", v.discussionSummary)
                    put("followUpDateMillis", v.followUpDateMillis ?: JSONObject.NULL)
                    put("visitStatus", v.visitStatus)
                    put("createdAt", v.createdAt)
                },
            )
        }
    }

    private fun decodeRepVisits(arr: JSONArray?): List<RepVisitEntity> {
        if (arr == null) return emptyList()
        return List(arr.length()) { idx ->
            val o = arr.getJSONObject(idx)
            RepVisitEntity(
                id = o.optLong("id", 0L),
                repId = o.optLong("repId", 0L),
                repName = o.optString("repName", ""),
                companyId = o.optLong("companyId", 0L),
                companyName = o.optString("companyName", ""),
                visitTimestampMillis = o.optLong("visitTimestampMillis", 0L),
                discussionSummary = o.optString("discussionSummary", ""),
                followUpDateMillis = if (o.isNull("followUpDateMillis")) null else o.optLong("followUpDateMillis"),
                visitStatus = o.optString("visitStatus", "COMPLETED"),
                createdAt = o.optLong("createdAt", 0L),
            )
        }
    }

    private fun encodeCommunicationLogs(list: List<CommunicationLogEntity>) = JSONArray().apply {
        list.forEach { l ->
            put(
                JSONObject().apply {
                    put("id", l.id)
                    put("companyId", l.companyId)
                    put("companyName", l.companyName)
                    put("repId", l.repId ?: JSONObject.NULL)
                    put("repName", l.repName)
                    put("channel", l.channel)
                    put("direction", l.direction)
                    put("summary", l.summary)
                    put("timestampMillis", l.timestampMillis)
                    put("createdAt", l.createdAt)
                },
            )
        }
    }

    private fun decodeCommunicationLogs(arr: JSONArray?): List<CommunicationLogEntity> {
        if (arr == null) return emptyList()
        return List(arr.length()) { idx ->
            val o = arr.getJSONObject(idx)
            CommunicationLogEntity(
                id = o.optLong("id", 0L),
                companyId = o.optLong("companyId", 0L),
                companyName = o.optString("companyName", ""),
                repId = if (o.isNull("repId")) null else o.optLong("repId"),
                repName = o.optString("repName", ""),
                channel = o.optString("channel", "NOTE"),
                direction = o.optString("direction", "OUTBOUND"),
                summary = o.optString("summary", ""),
                timestampMillis = o.optLong("timestampMillis", 0L),
                createdAt = o.optLong("createdAt", 0L),
            )
        }
    }

    private fun encodeStaffJobs(list: List<StaffJobEntity>) = JSONArray().apply {
        list.forEach { j ->
            put(
                JSONObject().apply {
                    put("id", j.id)
                    put("title", j.title)
                    put("notes", j.notes)
                    put("category", j.category)
                    put("assigneeName", j.assigneeName)
                    put("dueDateMillis", j.dueDateMillis ?: JSONObject.NULL)
                    put("priority", j.priority)
                    put("status", j.status)
                    put("reminderEnabled", j.reminderEnabled)
                    put("createdAt", j.createdAt)
                    put("updatedAt", j.updatedAt)
                },
            )
        }
    }

    private fun decodeStaffJobs(arr: JSONArray?): List<StaffJobEntity> {
        if (arr == null) return emptyList()
        return List(arr.length()) { idx ->
            val o = arr.getJSONObject(idx)
            StaffJobEntity(
                id = o.optLong("id", 0L),
                title = o.optString("title", ""),
                notes = o.optString("notes", ""),
                category = o.optString("category", "STAFF_TASKS"),
                assigneeName = o.optString("assigneeName", ""),
                dueDateMillis = if (o.isNull("dueDateMillis")) null else o.optLong("dueDateMillis"),
                priority = o.optString("priority", "NORMAL"),
                status = o.optString("status", "PENDING"),
                reminderEnabled = o.optBoolean("reminderEnabled", true),
                createdAt = o.optLong("createdAt", 0L),
                updatedAt = o.optLong("updatedAt", 0L),
            )
        }
    }

    private fun encodeStaffMembers(list: List<StaffMemberEntity>) = JSONArray().apply {
        list.forEach { s ->
            put(
                JSONObject().apply {
                    put("id", s.id)
                    put("name", s.name)
                    put("role", s.role)
                    put("phone", s.phone)
                    put("monthlySalaryCents", s.monthlySalaryCents)
                    put("isActive", s.isActive)
                    put("createdAt", s.createdAt)
                },
            )
        }
    }

    private fun decodeStaffMembers(arr: JSONArray?): List<StaffMemberEntity> {
        if (arr == null) return emptyList()
        return List(arr.length()) { idx ->
            val o = arr.getJSONObject(idx)
            StaffMemberEntity(
                id = o.optLong("id", 0L),
                name = o.optString("name", ""),
                role = o.optString("role", "Counter Staff"),
                phone = o.optString("phone", ""),
                monthlySalaryCents = o.optLong("monthlySalaryCents", 0L),
                isActive = o.optBoolean("isActive", true),
                createdAt = o.optLong("createdAt", 0L),
            )
        }
    }

    private fun encodeSalaryPayments(list: List<SalaryPaymentEntity>) = JSONArray().apply {
        list.forEach { p ->
            put(
                JSONObject().apply {
                    put("id", p.id)
                    put("staffId", p.staffId)
                    put("staffName", p.staffName)
                    put("salaryMonth", p.salaryMonth)
                    put("paymentType", p.paymentType)
                    put("amountCents", p.amountCents)
                    put("paymentMethod", p.paymentMethod)
                    put("paidAtMillis", p.paidAtMillis)
                    put("note", p.note)
                    put("createdAt", p.createdAt)
                },
            )
        }
    }

    private fun decodeSalaryPayments(arr: JSONArray?): List<SalaryPaymentEntity> {
        if (arr == null) return emptyList()
        return List(arr.length()) { idx ->
            val o = arr.getJSONObject(idx)
            SalaryPaymentEntity(
                id = o.optLong("id", 0L),
                staffId = o.optLong("staffId", 0L),
                staffName = o.optString("staffName", ""),
                salaryMonth = o.optString("salaryMonth", ""),
                paymentType = o.optString("paymentType", "MONTHLY_SALARY"),
                amountCents = o.optLong("amountCents", 0L),
                paymentMethod = o.optString("paymentMethod", "CASH"),
                paidAtMillis = o.optLong("paidAtMillis", 0L),
                note = o.optString("note", ""),
                createdAt = o.optLong("createdAt", 0L),
            )
        }
    }

    companion object {
        const val FORMAT_VERSION = "SMHBAK-1"
        private const val BACKUP_KEY_ALIAS = "sonali_medical_smhbak_aes_key"
    }
}
