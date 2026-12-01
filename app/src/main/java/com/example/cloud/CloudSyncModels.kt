package com.example.cloud

import androidx.annotation.Keep
import com.example.data.local.CashbookEntryEntity
import com.example.data.local.CompanyEntity
import com.example.data.local.MedicineEntity
import com.example.data.local.PurchaseOrderEntity
import com.example.data.local.SalaryPaymentEntity
import com.example.data.local.SalesRepEntity
import com.example.data.local.StaffJobEntity
import com.example.data.local.StaffMemberEntity
import com.example.domain.BillMode
import com.example.domain.CartLineItem
import com.example.domain.CustomerInfo
import com.example.domain.CustomerType
import com.example.domain.DecryptedInvoice
import com.example.domain.DeliveryStatus
import com.example.domain.DiscountMode
import com.example.domain.JobPriority
import com.example.domain.JobStatus
import com.example.domain.MedicineForm
import com.example.domain.OrderScheduleType
import com.example.domain.SalaryPaymentType
import com.example.domain.UnitMode
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import org.json.JSONArray

data class CloudSyncSummary(
    val syncedDirection: String,
    val medicinesCount: Int,
    val invoicesCount: Int,
    val companiesCount: Int,
    val ordersCount: Int,
    val cashbookCount: Int,
    val staffJobsCount: Int,
    val salesRepsCount: Int,
    val staffMembersCount: Int = 0,
    val salaryPaymentsCount: Int = 0,
)

@Keep
@IgnoreExtraProperties
data class SyncProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val shopName: String = "SONALI MEDICAL HALL",
    val email: String? = null,
    val medicinesCount: Long = 0L,
    val invoicesCount: Long = 0L,
    val companiesCount: Long = 0L,
    val ordersCount: Long = 0L,
    val cashbookCount: Long = 0L,
    val staffJobsCount: Long = 0L,
    val lastSyncedAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudMedicineDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val localId: Long = 0L,
    val name: String = "",
    val powerNumber: String = "",
    val formType: String = MedicineForm.TABLET.name,
    val sellingPriceCents: Long = 0L,
    val barcode: String = "",
    val defaultCartItem: Boolean = false,
    val defaultCartQuantity: Long = 0L,
    val updatedAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toEntity(): MedicineEntity = MedicineEntity(
        id = localId.coerceAtLeast(1L),
        name = name,
        powerNumber = powerNumber,
        formType = safeEnumName<MedicineForm>(formType, MedicineForm.TABLET.name),
        sellingPriceCents = sellingPriceCents.coerceAtLeast(0L),
        barcode = barcode,
        isDefaultCartItem = defaultCartItem,
        defaultCartQuantity = defaultCartQuantity.toInt().coerceIn(0, 100000),
        updatedAt = updatedAtMillis,
    )
}

@Keep
@IgnoreExtraProperties
data class CloudCompanyDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val localId: Long = 0L,
    val name: String = "",
    val shortCode: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val paymentTerms: String = "",
    val notes: String = "",
    val active: Boolean = true,
    val createdAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toEntity(): CompanyEntity = CompanyEntity(
        id = localId.coerceAtLeast(1L),
        name = name,
        shortCode = shortCode,
        phone = phone,
        email = email,
        address = address,
        paymentTerms = paymentTerms,
        notes = notes,
        isActive = active,
        createdAt = createdAtMillis,
    )
}

@Keep
@IgnoreExtraProperties
data class CloudPurchaseOrderDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val localId: Long = 0L,
    val orderNumber: String = "",
    val companyId: Long = 0L,
    val companyName: String = "",
    val orderDateMillis: Long = 0L,
    val expectedDeliveryDateMillis: Long? = null,
    val scheduleType: String = OrderScheduleType.ONE_TIME.name,
    val deliveryStatus: String = DeliveryStatus.ORDERED.name,
    val totalAmountCents: Long = 0L,
    val notes: String = "",
    val lineItemsCount: Long = 0L,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toEntity(): PurchaseOrderEntity = PurchaseOrderEntity(
        id = localId.coerceAtLeast(1L),
        orderNumber = orderNumber,
        companyId = companyId,
        companyName = companyName,
        orderDateMillis = orderDateMillis,
        expectedDeliveryDateMillis = expectedDeliveryDateMillis,
        scheduleType = safeEnumName<OrderScheduleType>(scheduleType, OrderScheduleType.ONE_TIME.name),
        deliveryStatus = safeEnumName<DeliveryStatus>(deliveryStatus, DeliveryStatus.ORDERED.name),
        itemsJson = "[]",
        totalAmountCents = totalAmountCents.coerceAtLeast(0L),
        notes = notes,
        createdAt = createdAtMillis,
        updatedAt = updatedAtMillis,
    )
}

@Keep
@IgnoreExtraProperties
data class CloudSalesRepDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val localId: Long = 0L,
    val companyId: Long = 0L,
    val companyName: String = "",
    val name: String = "",
    val phone: String = "",
    val whatsappPhone: String = "",
    val territory: String = "",
    val designation: String = "Medical Representative",
    val notes: String = "",
    val active: Boolean = true,
    val createdAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toEntity(): SalesRepEntity = SalesRepEntity(
        id = localId.coerceAtLeast(1L),
        companyId = companyId,
        companyName = companyName,
        name = name,
        phone = phone,
        whatsappPhone = whatsappPhone,
        territory = territory,
        designation = designation,
        notes = notes,
        isActive = active,
        createdAt = createdAtMillis,
    )
}

@Keep
@IgnoreExtraProperties
data class CloudCashbookEntryDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val localId: Long = 0L,
    val entryType: String = "CASH_IN",
    val category: String = "OTHER",
    val amountCents: Long = 0L,
    val paymentMethod: String = "CASH",
    val referenceLabel: String = "",
    val note: String = "",
    val entryTimestampMillis: Long = 0L,
    val linkedEntityType: String = "",
    val linkedEntityId: Long? = null,
    val createdAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toEntity(): CashbookEntryEntity = CashbookEntryEntity(
        id = localId.coerceAtLeast(1L),
        entryType = if (entryType == "CASH_OUT") "CASH_OUT" else "CASH_IN",
        category = category,
        amountCents = amountCents.coerceAtLeast(0L),
        paymentMethod = paymentMethod,
        referenceLabel = referenceLabel,
        note = note,
        entryTimestampMillis = entryTimestampMillis,
        linkedEntityType = linkedEntityType,
        linkedEntityId = linkedEntityId,
        createdAt = createdAtMillis,
    )
}

@Keep
@IgnoreExtraProperties
data class CloudStaffJobDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val localId: Long = 0L,
    val title: String = "",
    val notes: String = "",
    val category: String = "STAFF_TASKS",
    val assigneeName: String = "",
    val dueDateMillis: Long? = null,
    val priority: String = JobPriority.NORMAL.name,
    val status: String = JobStatus.PENDING.name,
    val reminderEnabled: Boolean = true,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toEntity(): StaffJobEntity = StaffJobEntity(
        id = localId.coerceAtLeast(1L),
        title = title,
        notes = notes,
        category = category,
        assigneeName = assigneeName,
        dueDateMillis = dueDateMillis,
        priority = safeEnumName<JobPriority>(priority, JobPriority.NORMAL.name),
        status = safeEnumName<JobStatus>(status, JobStatus.PENDING.name),
        reminderEnabled = reminderEnabled,
        createdAt = createdAtMillis,
        updatedAt = updatedAtMillis,
    )
}

@Keep
@IgnoreExtraProperties
data class CloudInvoiceDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val localId: Long = 0L,
    val invoiceNumber: String = "",
    val billMode: String = BillMode.CASH.name,
    val customerName: String = "",
    val customerMobile: String = "",
    val customerAddress: String = "",
    val customerType: String = CustomerType.REGULAR.name,
    val discountMode: String = DiscountMode.AMOUNT.name,
    val subtotalCents: Long = 0L,
    val discountCents: Long = 0L,
    val totalNetCents: Long = 0L,
    val paidCents: Long = 0L,
    val dueCents: Long = 0L,
    val returnCents: Long = 0L,
    val overallDiscountPercent: Long = 0L,
    val paid: Boolean = false,
    val draft: Boolean = false,
    val returned: Boolean = false,
    val returnedCents: Long = 0L,
    val cashLocked: Boolean = false,
    val items: List<Map<String, Any>> = emptyList(),
    val createdAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toDomain(): DecryptedInvoice {
        val parsedBillMode = safeEnum<BillMode>(billMode, BillMode.CASH)
        val parsedItems = items.map { map ->
            CartLineItem(
                medicineId = (map["medicineId"] as? Number)?.toLong() ?: 0L,
                name = (map["name"] as? String).orEmpty(),
                powerNumber = (map["powerNumber"] as? String).orEmpty(),
                formType = safeEnum<MedicineForm>((map["formType"] as? String).orEmpty(), MedicineForm.TABLET),
                sellingPriceCents = (map["sellingPriceCents"] as? Number)?.toLong() ?: 0L,
                quantity = (map["quantity"] as? Number)?.toInt() ?: 0,
                unitMode = safeEnum<UnitMode>((map["unitMode"] as? String).orEmpty(), UnitMode.PIECE),
                discountPercent = ((map["discountPercent"] as? Number)?.toInt() ?: 0).coerceIn(0, 100),
            )
        }
        return DecryptedInvoice(
            id = localId.coerceAtLeast(1L),
            invoiceNumber = invoiceNumber,
            createdAt = createdAtMillis,
            customer = CustomerInfo(
                name = customerName,
                address = customerAddress,
                mobile = customerMobile,
            ),
            customerType = safeEnum(customerType, CustomerType.REGULAR),
            discountMode = safeEnum(discountMode, DiscountMode.AMOUNT),
            items = parsedItems,
            subtotalCents = subtotalCents.coerceAtLeast(0L),
            discountCents = discountCents.coerceAtLeast(0L),
            totalNetCents = totalNetCents.coerceAtLeast(0L),
            paidCents = paidCents.coerceAtLeast(0L),
            dueCents = dueCents.coerceAtLeast(0L),
            returnCents = returnCents.coerceAtLeast(0L),
            overallDiscountPercent = overallDiscountPercent.toInt().coerceIn(0, 100),
            isPaid = paid,
            isDraft = draft,
            isReturned = returned,
            returnedCents = returnedCents.coerceAtLeast(0L),
            isEncryptedWithKeystore = false,
            billMode = parsedBillMode,
            isCashLocked = cashLocked,
        )
    }
}

@Keep
@IgnoreExtraProperties
data class CloudStaffMemberDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val localId: Long = 0L,
    val name: String = "",
    val role: String = "Counter Staff",
    val phone: String = "",
    val monthlySalaryCents: Long = 0L,
    val active: Boolean = true,
    val createdAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toEntity(): StaffMemberEntity = StaffMemberEntity(
        id = localId.coerceAtLeast(1L),
        name = name,
        role = role,
        phone = phone,
        monthlySalaryCents = monthlySalaryCents.coerceAtLeast(0L),
        isActive = active,
        createdAt = createdAtMillis,
    )
}

@Keep
@IgnoreExtraProperties
data class CloudSalaryPaymentDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val localId: Long = 0L,
    val staffId: Long = 0L,
    val staffName: String = "",
    val salaryMonth: String = "",
    val paymentType: String = SalaryPaymentType.MONTHLY_SALARY.name,
    val amountCents: Long = 0L,
    val paymentMethod: String = "CASH",
    val paidAtMillis: Long = 0L,
    val note: String = "",
    val createdAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toEntity(): SalaryPaymentEntity = SalaryPaymentEntity(
        id = localId.coerceAtLeast(1L),
        staffId = staffId.coerceAtLeast(1L),
        staffName = staffName,
        salaryMonth = salaryMonth,
        paymentType = safeEnumName<SalaryPaymentType>(paymentType, SalaryPaymentType.MONTHLY_SALARY.name),
        amountCents = amountCents.coerceAtLeast(0L),
        paymentMethod = paymentMethod,
        paidAtMillis = paidAtMillis,
        note = note,
        createdAt = createdAtMillis,
    )
}

internal inline fun <reified T : Enum<T>> safeEnum(raw: String, default: T): T =
    enumValues<T>().firstOrNull { it.name == raw } ?: default

internal inline fun <reified T : Enum<T>> safeEnumName(raw: String, defaultName: String): String =
    enumValues<T>().firstOrNull { it.name == raw }?.name ?: defaultName

internal object CloudWriteMappers {
    fun syncProfileCreateMap(
        uid: String,
        email: String?,
        medicinesCount: Int,
        invoicesCount: Int,
        companiesCount: Int,
        ordersCount: Int,
        cashbookCount: Int,
        staffJobsCount: Int,
        nowMillis: Long,
    ): Map<String, Any> = buildMap<String, Any?> {
        put("userId", uid)
        put("shopName", "SONALI MEDICAL HALL")
        put("email", email?.trim()?.take(160))
        put("medicinesCount", medicinesCount.coerceAtLeast(0))
        put("invoicesCount", invoicesCount.coerceAtLeast(0))
        put("companiesCount", companiesCount.coerceAtLeast(0))
        put("ordersCount", ordersCount.coerceAtLeast(0))
        put("cashbookCount", cashbookCount.coerceAtLeast(0))
        put("staffJobsCount", staffJobsCount.coerceAtLeast(0))
        put("lastSyncedAtMillis", nowMillis.coerceAtLeast(0L))
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }.filterValues { it != null }.mapValues { it.value!! }

    fun syncProfileUpdateMap(
        email: String?,
        medicinesCount: Int,
        invoicesCount: Int,
        companiesCount: Int,
        ordersCount: Int,
        cashbookCount: Int,
        staffJobsCount: Int,
        nowMillis: Long,
    ): Map<String, Any> = buildMap<String, Any?> {
        put("shopName", "SONALI MEDICAL HALL")
        put("email", email?.trim()?.take(160))
        put("medicinesCount", medicinesCount.coerceAtLeast(0))
        put("invoicesCount", invoicesCount.coerceAtLeast(0))
        put("companiesCount", companiesCount.coerceAtLeast(0))
        put("ordersCount", ordersCount.coerceAtLeast(0))
        put("cashbookCount", cashbookCount.coerceAtLeast(0))
        put("staffJobsCount", staffJobsCount.coerceAtLeast(0))
        put("lastSyncedAtMillis", nowMillis.coerceAtLeast(0L))
        put("updatedAt", FieldValue.serverTimestamp())
    }.filterValues { it != null }.mapValues { it.value!! }

    fun medicineCreateMap(uid: String, m: MedicineEntity): Map<String, Any> = mapOf(
        "userId" to uid,
        "localId" to m.id,
        "name" to m.name.ifBlank { "Medicine" }.take(160),
        "powerNumber" to m.powerNumber.take(64),
        "formType" to safeEnumName<MedicineForm>(m.formType, MedicineForm.TABLET.name),
        "sellingPriceCents" to m.sellingPriceCents.coerceIn(0L, 1_000_000_000L),
        "barcode" to m.barcode.take(100),
        "defaultCartItem" to m.isDefaultCartItem,
        "defaultCartQuantity" to m.defaultCartQuantity.coerceIn(0, 100_000),
        "updatedAtMillis" to m.updatedAt.coerceAtLeast(0L),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )

    fun medicineUpdateMap(m: MedicineEntity): Map<String, Any> = mapOf(
        "name" to m.name.ifBlank { "Medicine" }.take(160),
        "powerNumber" to m.powerNumber.take(64),
        "formType" to safeEnumName<MedicineForm>(m.formType, MedicineForm.TABLET.name),
        "sellingPriceCents" to m.sellingPriceCents.coerceIn(0L, 1_000_000_000L),
        "barcode" to m.barcode.take(100),
        "defaultCartItem" to m.isDefaultCartItem,
        "defaultCartQuantity" to m.defaultCartQuantity.coerceIn(0, 100_000),
        "updatedAtMillis" to m.updatedAt.coerceAtLeast(0L),
        "updatedAt" to FieldValue.serverTimestamp(),
    )

    fun companyCreateMap(uid: String, c: CompanyEntity): Map<String, Any> = mapOf(
        "userId" to uid,
        "localId" to c.id,
        "name" to c.name.ifBlank { "Company" }.take(160),
        "shortCode" to c.shortCode.take(32),
        "phone" to c.phone.take(40),
        "email" to c.email.take(160),
        "address" to c.address.take(240),
        "paymentTerms" to c.paymentTerms.take(120),
        "notes" to c.notes.take(500),
        "active" to c.isActive,
        "createdAtMillis" to c.createdAt.coerceAtLeast(0L),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )

    fun companyUpdateMap(c: CompanyEntity): Map<String, Any> = mapOf(
        "name" to c.name.ifBlank { "Company" }.take(160),
        "shortCode" to c.shortCode.take(32),
        "phone" to c.phone.take(40),
        "email" to c.email.take(160),
        "address" to c.address.take(240),
        "paymentTerms" to c.paymentTerms.take(120),
        "notes" to c.notes.take(500),
        "active" to c.isActive,
        "updatedAt" to FieldValue.serverTimestamp(),
    )

    fun purchaseOrderCreateMap(uid: String, po: PurchaseOrderEntity): Map<String, Any> = buildMap<String, Any?> {
        put("userId", uid)
        put("localId", po.id)
        put("orderNumber", po.orderNumber.ifBlank { "PO-${po.id}" }.take(64))
        put("companyId", po.companyId.coerceAtLeast(0L))
        put("companyName", po.companyName.ifBlank { "Supplier" }.take(160))
        put("orderDateMillis", po.orderDateMillis.coerceAtLeast(0L))
        put("expectedDeliveryDateMillis", po.expectedDeliveryDateMillis?.coerceAtLeast(0L))
        put("scheduleType", safeEnumName<OrderScheduleType>(po.scheduleType, OrderScheduleType.ONE_TIME.name))
        put("deliveryStatus", safeEnumName<DeliveryStatus>(po.deliveryStatus, DeliveryStatus.ORDERED.name))
        put("totalAmountCents", po.totalAmountCents.coerceIn(0L, 10_000_000_000L))
        put("notes", po.notes.take(500))
        put("lineItemsCount", runCatching { JSONArray(po.itemsJson).length() }.getOrDefault(0).coerceIn(0, 1000))
        put("createdAtMillis", po.createdAt.coerceAtLeast(0L))
        put("updatedAtMillis", po.updatedAt.coerceAtLeast(0L))
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }.filterValues { it != null }.mapValues { it.value!! }

    fun purchaseOrderUpdateMap(po: PurchaseOrderEntity): Map<String, Any> = buildMap<String, Any?> {
        put("orderNumber", po.orderNumber.ifBlank { "PO-${po.id}" }.take(64))
        put("companyId", po.companyId.coerceAtLeast(0L))
        put("companyName", po.companyName.ifBlank { "Supplier" }.take(160))
        put("orderDateMillis", po.orderDateMillis.coerceAtLeast(0L))
        put("expectedDeliveryDateMillis", po.expectedDeliveryDateMillis?.coerceAtLeast(0L))
        put("scheduleType", safeEnumName<OrderScheduleType>(po.scheduleType, OrderScheduleType.ONE_TIME.name))
        put("deliveryStatus", safeEnumName<DeliveryStatus>(po.deliveryStatus, DeliveryStatus.ORDERED.name))
        put("totalAmountCents", po.totalAmountCents.coerceIn(0L, 10_000_000_000L))
        put("notes", po.notes.take(500))
        put("lineItemsCount", runCatching { JSONArray(po.itemsJson).length() }.getOrDefault(0).coerceIn(0, 1000))
        put("updatedAtMillis", po.updatedAt.coerceAtLeast(0L))
        put("updatedAt", FieldValue.serverTimestamp())
    }.filterValues { it != null }.mapValues { it.value!! }

    fun salesRepCreateMap(uid: String, r: SalesRepEntity): Map<String, Any> = mapOf(
        "userId" to uid,
        "localId" to r.id,
        "companyId" to r.companyId.coerceAtLeast(0L),
        "companyName" to r.companyName.take(160),
        "name" to r.name.ifBlank { "Sales Rep" }.take(120),
        "phone" to r.phone.take(40),
        "whatsappPhone" to r.whatsappPhone.take(40),
        "territory" to r.territory.take(120),
        "designation" to r.designation.take(120),
        "notes" to r.notes.take(500),
        "active" to r.isActive,
        "createdAtMillis" to r.createdAt.coerceAtLeast(0L),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )

    fun salesRepUpdateMap(r: SalesRepEntity): Map<String, Any> = mapOf(
        "companyId" to r.companyId.coerceAtLeast(0L),
        "companyName" to r.companyName.take(160),
        "name" to r.name.ifBlank { "Sales Rep" }.take(120),
        "phone" to r.phone.take(40),
        "whatsappPhone" to r.whatsappPhone.take(40),
        "territory" to r.territory.take(120),
        "designation" to r.designation.take(120),
        "notes" to r.notes.take(500),
        "active" to r.isActive,
        "updatedAt" to FieldValue.serverTimestamp(),
    )

    fun cashbookCreateMap(uid: String, c: CashbookEntryEntity): Map<String, Any> = buildMap<String, Any?> {
        put("userId", uid)
        put("localId", c.id)
        put("entryType", if (c.entryType == "CASH_OUT") "CASH_OUT" else "CASH_IN")
        put("category", c.category.ifBlank { "OTHER" }.take(40))
        put("amountCents", c.amountCents.coerceIn(0L, 10_000_000_000L))
        put("paymentMethod", c.paymentMethod.ifBlank { "CASH" }.take(40))
        put("referenceLabel", c.referenceLabel.take(120))
        put("note", c.note.take(500))
        put("entryTimestampMillis", c.entryTimestampMillis.coerceAtLeast(0L))
        put("linkedEntityType", c.linkedEntityType.take(40))
        put("linkedEntityId", c.linkedEntityId?.coerceAtLeast(0L))
        put("createdAtMillis", c.createdAt.coerceAtLeast(0L))
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }.filterValues { it != null }.mapValues { it.value!! }

    fun cashbookUpdateMap(c: CashbookEntryEntity): Map<String, Any> = buildMap<String, Any?> {
        put("entryType", if (c.entryType == "CASH_OUT") "CASH_OUT" else "CASH_IN")
        put("category", c.category.ifBlank { "OTHER" }.take(40))
        put("amountCents", c.amountCents.coerceIn(0L, 10_000_000_000L))
        put("paymentMethod", c.paymentMethod.ifBlank { "CASH" }.take(40))
        put("referenceLabel", c.referenceLabel.take(120))
        put("note", c.note.take(500))
        put("entryTimestampMillis", c.entryTimestampMillis.coerceAtLeast(0L))
        put("linkedEntityType", c.linkedEntityType.take(40))
        put("linkedEntityId", c.linkedEntityId?.coerceAtLeast(0L))
        put("updatedAt", FieldValue.serverTimestamp())
    }.filterValues { it != null }.mapValues { it.value!! }

    fun staffJobCreateMap(uid: String, j: StaffJobEntity): Map<String, Any> = buildMap<String, Any?> {
        put("userId", uid)
        put("localId", j.id)
        put("title", j.title.ifBlank { "Task" }.take(160))
        put("notes", j.notes.take(500))
        put("category", j.category.ifBlank { "STAFF_TASKS" }.take(40))
        put("assigneeName", j.assigneeName.take(80))
        put("dueDateMillis", j.dueDateMillis?.coerceAtLeast(0L))
        put("priority", safeEnumName<JobPriority>(j.priority, JobPriority.NORMAL.name))
        put("status", safeEnumName<JobStatus>(j.status, JobStatus.PENDING.name))
        put("reminderEnabled", j.reminderEnabled)
        put("createdAtMillis", j.createdAt.coerceAtLeast(0L))
        put("updatedAtMillis", j.updatedAt.coerceAtLeast(0L))
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }.filterValues { it != null }.mapValues { it.value!! }

    fun staffJobUpdateMap(j: StaffJobEntity): Map<String, Any> = buildMap<String, Any?> {
        put("title", j.title.ifBlank { "Task" }.take(160))
        put("notes", j.notes.take(500))
        put("category", j.category.ifBlank { "STAFF_TASKS" }.take(40))
        put("assigneeName", j.assigneeName.take(80))
        put("dueDateMillis", j.dueDateMillis?.coerceAtLeast(0L))
        put("priority", safeEnumName<JobPriority>(j.priority, JobPriority.NORMAL.name))
        put("status", safeEnumName<JobStatus>(j.status, JobStatus.PENDING.name))
        put("reminderEnabled", j.reminderEnabled)
        put("updatedAtMillis", j.updatedAt.coerceAtLeast(0L))
        put("updatedAt", FieldValue.serverTimestamp())
    }.filterValues { it != null }.mapValues { it.value!! }

    fun invoiceCreateMap(uid: String, inv: DecryptedInvoice): Map<String, Any> = mapOf(
        "userId" to uid,
        "localId" to inv.id,
        "invoiceNumber" to inv.invoiceNumber.ifBlank { "SM-${inv.id}" }.take(64),
        "billMode" to inv.billMode.name,
        "customerName" to inv.customer.name.take(120),
        "customerMobile" to inv.customer.mobile.take(40),
        "customerAddress" to inv.customer.address.take(240),
        "customerType" to inv.customerType.name,
        "discountMode" to inv.discountMode.name,
        "subtotalCents" to inv.subtotalCents.coerceIn(0L, 10_000_000_000L),
        "discountCents" to inv.discountCents.coerceIn(0L, 10_000_000_000L),
        "totalNetCents" to inv.totalNetCents.coerceIn(0L, 10_000_000_000L),
        "paidCents" to inv.paidCents.coerceIn(0L, 10_000_000_000L),
        "dueCents" to inv.dueCents.coerceIn(0L, 10_000_000_000L),
        "returnCents" to inv.returnCents.coerceIn(0L, 10_000_000_000L),
        "overallDiscountPercent" to inv.overallDiscountPercent.coerceIn(0, 100),
        "paid" to inv.isPaid,
        "draft" to inv.isDraft,
        "returned" to inv.isReturned,
        "returnedCents" to inv.returnedCents.coerceIn(0L, 10_000_000_000L),
        "cashLocked" to inv.isCashLocked,
        "items" to invoiceItemMaps(inv.items),
        "createdAtMillis" to inv.createdAt.coerceAtLeast(0L),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )

    fun unlockedInvoiceUpdateMap(inv: DecryptedInvoice): Map<String, Any> = mapOf(
        "customerName" to inv.customer.name.take(120),
        "customerMobile" to inv.customer.mobile.take(40),
        "customerAddress" to inv.customer.address.take(240),
        "customerType" to inv.customerType.name,
        "discountMode" to inv.discountMode.name,
        "subtotalCents" to inv.subtotalCents.coerceIn(0L, 10_000_000_000L),
        "discountCents" to inv.discountCents.coerceIn(0L, 10_000_000_000L),
        "totalNetCents" to inv.totalNetCents.coerceIn(0L, 10_000_000_000L),
        "paidCents" to inv.paidCents.coerceIn(0L, 10_000_000_000L),
        "dueCents" to inv.dueCents.coerceIn(0L, 10_000_000_000L),
        "returnCents" to inv.returnCents.coerceIn(0L, 10_000_000_000L),
        "overallDiscountPercent" to inv.overallDiscountPercent.coerceIn(0, 100),
        "paid" to inv.isPaid,
        "draft" to inv.isDraft,
        "returned" to inv.isReturned,
        "returnedCents" to inv.returnedCents.coerceIn(0L, 10_000_000_000L),
        "cashLocked" to inv.isCashLocked,
        "items" to invoiceItemMaps(inv.items),
        "updatedAt" to FieldValue.serverTimestamp(),
    )

    fun cashLockedReturnUpdateMap(inv: DecryptedInvoice): Map<String, Any> = mapOf(
        "returned" to true,
        "returnedCents" to inv.returnedCents.coerceIn(0L, 10_000_000_000L),
        "updatedAt" to FieldValue.serverTimestamp(),
    )

    fun staffMemberCreateMap(uid: String, s: StaffMemberEntity): Map<String, Any> = mapOf(
        "userId" to uid,
        "localId" to s.id,
        "name" to s.name.ifBlank { "Staff" }.take(120),
        "role" to s.role.take(80),
        "phone" to s.phone.take(40),
        "monthlySalaryCents" to s.monthlySalaryCents.coerceIn(0L, 1_000_000_000L),
        "active" to s.isActive,
        "createdAtMillis" to s.createdAt.coerceAtLeast(0L),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )

    fun staffMemberUpdateMap(s: StaffMemberEntity): Map<String, Any> = mapOf(
        "name" to s.name.ifBlank { "Staff" }.take(120),
        "role" to s.role.take(80),
        "phone" to s.phone.take(40),
        "monthlySalaryCents" to s.monthlySalaryCents.coerceIn(0L, 1_000_000_000L),
        "active" to s.isActive,
        "updatedAt" to FieldValue.serverTimestamp(),
    )

    fun salaryPaymentCreateMap(uid: String, p: SalaryPaymentEntity): Map<String, Any> = mapOf(
        "userId" to uid,
        "localId" to p.id,
        "staffId" to p.staffId.coerceAtLeast(1L),
        "staffName" to p.staffName.ifBlank { "Staff" }.take(120),
        "salaryMonth" to p.salaryMonth.ifBlank { "2026-01" }.take(16),
        "paymentType" to safeEnumName<SalaryPaymentType>(p.paymentType, SalaryPaymentType.MONTHLY_SALARY.name),
        "amountCents" to p.amountCents.coerceIn(1L, 1_000_000_000L),
        "paymentMethod" to p.paymentMethod.ifBlank { "CASH" }.take(40),
        "paidAtMillis" to p.paidAtMillis.coerceAtLeast(0L),
        "note" to p.note.take(500),
        "createdAtMillis" to p.createdAt.coerceAtLeast(0L),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )

    fun salaryPaymentUpdateMap(p: SalaryPaymentEntity): Map<String, Any> = mapOf(
        "staffId" to p.staffId.coerceAtLeast(1L),
        "staffName" to p.staffName.ifBlank { "Staff" }.take(120),
        "salaryMonth" to p.salaryMonth.ifBlank { "2026-01" }.take(16),
        "paymentType" to safeEnumName<SalaryPaymentType>(p.paymentType, SalaryPaymentType.MONTHLY_SALARY.name),
        "amountCents" to p.amountCents.coerceIn(1L, 1_000_000_000L),
        "paymentMethod" to p.paymentMethod.ifBlank { "CASH" }.take(40),
        "paidAtMillis" to p.paidAtMillis.coerceAtLeast(0L),
        "note" to p.note.take(500),
        "updatedAt" to FieldValue.serverTimestamp(),
    )

    private fun invoiceItemMaps(items: List<CartLineItem>): List<Map<String, Any>> =
        items.take(100).map { item ->
            mapOf(
                "medicineId" to item.medicineId,
                "name" to item.name.take(160),
                "powerNumber" to item.powerNumber.take(64),
                "formType" to item.formType.name,
                "sellingPriceCents" to item.sellingPriceCents.coerceAtLeast(0L),
                "quantity" to item.quantity.coerceAtLeast(0),
                "unitMode" to item.unitMode.name,
                "discountPercent" to item.discountPercent.coerceIn(0, 100),
            )
        }
}
