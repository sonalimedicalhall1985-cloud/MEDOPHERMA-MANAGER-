package com.example.cloud

import android.content.Context
import androidx.room.withTransaction
import com.example.R
import com.example.data.PharmacyRepository
import com.example.data.local.PharmacyDatabase
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class FirebaseSyncManager(
    private val context: Context,
    private val database: PharmacyDatabase,
    private val pharmacyRepository: PharmacyRepository,
) {
    private val appContext = context.applicationContext
    private val pharmacyDao = database.pharmacyDao()
    private val operationsDao = database.operationsDao()

    private fun requireFirestore(): FirebaseFirestore {
        check(!runCatching { FirebaseApp.getApps(appContext) }.getOrNull().isNullOrEmpty()) {
            "Firebase is not initialized in this environment."
        }
        val dbId = appContext.getString(R.string.firestore_database_id)
        return FirebaseFirestore.getInstance(dbId)
    }

    private fun requireUserId(): String {
        val uid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull()
        return uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Please sign in with Google before syncing.")
    }

    private fun userRoot(db: FirebaseFirestore, uid: String) =
        db.collection("users").document(uid)

    fun observeSyncProfile(): Flow<Result<SyncProfileDoc?>> = flow {
        val uid = FirebaseAuthHelper.currentUserOrNull(appContext)?.uid
        if (uid.isNullOrBlank()) {
            emit(Result.success(null))
            return@flow
        }
        val db = requireFirestore()
        val profileRef = userRoot(db, uid).collection("sync_profiles").document("primary")
        val path = profileRef.path
        emitAll(
            profileRef.snapshots()
                .map { snapshot ->
                    val doc = if (snapshot.exists()) {
                        snapshot.toObject(
                            SyncProfileDoc::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                        )
                    } else {
                        null
                    }
                    Result.success(doc)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && FirebaseAuthHelper.currentUserOrNull(appContext)?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    emit(Result.failure(firestoreError ?: error))
                },
        )
    }

    suspend fun syncNow(): Result<CloudSyncSummary> = withContext(Dispatchers.IO) {
        var currentPath = "users/${runCatching { Firebase.auth.currentUser?.uid }.getOrNull() ?: "unauthenticated"}"
        var currentOp = OperationType.WRITE
        try {
            val uid = requireUserId()
            val email = runCatching { Firebase.auth.currentUser?.email }.getOrNull()
            val db = requireFirestore()
            val root = userRoot(db, uid)

            // Read local Room snapshot
            val localMedicines = pharmacyDao.getAllMedicinesOnce()
            val localInvoices = pharmacyRepository.getAllDecryptedInvoicesOnce()
            val localCompanies = operationsDao.getAllCompaniesOnce()
            val localOrders = operationsDao.getAllPurchaseOrdersOnce()
            val localReps = operationsDao.getAllSalesRepsOnce()
            val localCashbook = operationsDao.getAllCashbookEntriesOnce()
            val localJobs = operationsDao.getAllStaffJobsOnce()
            val localStaff = operationsDao.getAllStaffMembersOnce()
            val localSalaries = operationsDao.getAllSalaryPaymentsOnce()

            currentOp = OperationType.LIST
            currentPath = "${root.path}/invoices"
            val remoteInvoicesSnap = root.collection("invoices").get().await()
            currentPath = "${root.path}/purchase_orders"
            val remoteOrdersSnap = root.collection("purchase_orders").get().await()
            currentPath = "${root.path}/cashbook_entries"
            val remoteCashbookSnap = root.collection("cashbook_entries").get().await()
            currentPath = "${root.path}/staff_jobs"
            val remoteJobsSnap = root.collection("staff_jobs").get().await()
            currentPath = "${root.path}/salary_payments"
            val remoteSalariesSnap = root.collection("salary_payments").get().await()

            val localHasTransactions = localInvoices.isNotEmpty() ||
                localOrders.isNotEmpty() ||
                localCashbook.isNotEmpty() ||
                localJobs.isNotEmpty() ||
                localSalaries.isNotEmpty()
            val remoteHasTransactions = !remoteInvoicesSnap.isEmpty ||
                !remoteOrdersSnap.isEmpty ||
                !remoteCashbookSnap.isEmpty ||
                !remoteJobsSnap.isEmpty ||
                !remoteSalariesSnap.isEmpty

            if (!localHasTransactions && remoteHasTransactions) {
                // Fresh device / reinstall restore from cloud
                currentOp = OperationType.LIST
                currentPath = "${root.path}/medicines"
                val remoteMeds = root.collection("medicines").get().await()
                    .toObjects(CloudMedicineDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .map { it.toEntity() }
                currentPath = "${root.path}/companies"
                val remoteCompanies = root.collection("companies").get().await()
                    .toObjects(CloudCompanyDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .map { it.toEntity() }
                currentPath = "${root.path}/sales_reps"
                val remoteReps = root.collection("sales_reps").get().await()
                    .toObjects(CloudSalesRepDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .map { it.toEntity() }
                currentPath = "${root.path}/staff_members"
                val remoteStaff = root.collection("staff_members").get().await()
                    .toObjects(CloudStaffMemberDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .map { it.toEntity() }

                val remoteOrders = remoteOrdersSnap
                    .toObjects(CloudPurchaseOrderDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .map { it.toEntity() }
                val remoteCashbook = remoteCashbookSnap
                    .toObjects(CloudCashbookEntryDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .map { it.toEntity() }
                val remoteJobs = remoteJobsSnap
                    .toObjects(CloudStaffJobDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .map { it.toEntity() }
                val remoteSalaries = remoteSalariesSnap
                    .toObjects(CloudSalaryPaymentDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .map { it.toEntity() }
                val remoteInvoices = remoteInvoicesSnap
                    .toObjects(CloudInvoiceDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .map { pharmacyRepository.encryptInvoiceForStorage(it.toDomain()) }

                database.withTransaction {
                    if (remoteMeds.isNotEmpty()) {
                        pharmacyDao.clearAllMedicines()
                        pharmacyDao.insertMedicines(remoteMeds)
                    }
                    if (remoteInvoices.isNotEmpty()) {
                        pharmacyDao.clearAllInvoices()
                        pharmacyDao.insertInvoices(remoteInvoices)
                    }
                    if (remoteCompanies.isNotEmpty()) {
                        operationsDao.clearAllCompanies()
                        operationsDao.insertCompanies(remoteCompanies)
                    }
                    if (remoteOrders.isNotEmpty()) {
                        operationsDao.clearAllPurchaseOrders()
                        remoteOrders.forEach { operationsDao.insertPurchaseOrder(it) }
                    }
                    if (remoteReps.isNotEmpty()) {
                        operationsDao.clearAllSalesReps()
                        operationsDao.insertSalesReps(remoteReps)
                    }
                    if (remoteCashbook.isNotEmpty()) {
                        operationsDao.clearAllCashbookEntries()
                        remoteCashbook.forEach { operationsDao.insertCashbookEntry(it) }
                    }
                    if (remoteJobs.isNotEmpty()) {
                        operationsDao.clearAllStaffJobs()
                        remoteJobs.forEach { operationsDao.insertStaffJob(it) }
                    }
                    if (remoteStaff.isNotEmpty()) {
                        operationsDao.clearAllStaffMembers()
                        operationsDao.insertStaffMembers(remoteStaff)
                    }
                    if (remoteSalaries.isNotEmpty()) {
                        operationsDao.clearAllSalaryPayments()
                        remoteSalaries.forEach { operationsDao.insertSalaryPayment(it) }
                    }
                }

                return@withContext Result.success(
                    CloudSyncSummary(
                        syncedDirection = "RESTORED",
                        medicinesCount = remoteMeds.size,
                        invoicesCount = remoteInvoices.size,
                        companiesCount = remoteCompanies.size,
                        ordersCount = remoteOrders.size,
                        cashbookCount = remoteCashbook.size,
                        staffJobsCount = remoteJobs.size,
                        salesRepsCount = remoteReps.size,
                        staffMembersCount = remoteStaff.size,
                        salaryPaymentsCount = remoteSalaries.size,
                    ),
                )
            }

            // Push local records to user-scoped Firestore subcollections
            syncCollection(
                collection = root.collection("medicines"),
                onPathChange = { op, p -> currentOp = op; currentPath = p },
                items = localMedicines,
                docIdOf = { "med_${it.id}" },
                createMapOf = { CloudWriteMappers.medicineCreateMap(uid, it) },
                updateMapOf = { _, item -> CloudWriteMappers.medicineUpdateMap(item) },
            )

            syncCollection(
                collection = root.collection("companies"),
                onPathChange = { op, p -> currentOp = op; currentPath = p },
                items = localCompanies,
                docIdOf = { "co_${it.id}" },
                createMapOf = { CloudWriteMappers.companyCreateMap(uid, it) },
                updateMapOf = { _, item -> CloudWriteMappers.companyUpdateMap(item) },
            )

            syncCollection(
                collection = root.collection("purchase_orders"),
                onPathChange = { op, p -> currentOp = op; currentPath = p },
                items = localOrders,
                docIdOf = { "po_${it.id}" },
                createMapOf = { CloudWriteMappers.purchaseOrderCreateMap(uid, it) },
                updateMapOf = { _, item -> CloudWriteMappers.purchaseOrderUpdateMap(item) },
                preloadedSnapshot = remoteOrdersSnap.documents.associateBy { it.id },
            )

            syncCollection(
                collection = root.collection("sales_reps"),
                onPathChange = { op, p -> currentOp = op; currentPath = p },
                items = localReps,
                docIdOf = { "rep_${it.id}" },
                createMapOf = { CloudWriteMappers.salesRepCreateMap(uid, it) },
                updateMapOf = { _, item -> CloudWriteMappers.salesRepUpdateMap(item) },
            )

            syncCollection(
                collection = root.collection("cashbook_entries"),
                onPathChange = { op, p -> currentOp = op; currentPath = p },
                items = localCashbook,
                docIdOf = { "cb_${it.id}" },
                createMapOf = { CloudWriteMappers.cashbookCreateMap(uid, it) },
                updateMapOf = { _, item -> CloudWriteMappers.cashbookUpdateMap(item) },
                preloadedSnapshot = remoteCashbookSnap.documents.associateBy { it.id },
            )

            syncCollection(
                collection = root.collection("staff_jobs"),
                onPathChange = { op, p -> currentOp = op; currentPath = p },
                items = localJobs,
                docIdOf = { "job_${it.id}" },
                createMapOf = { CloudWriteMappers.staffJobCreateMap(uid, it) },
                updateMapOf = { _, item -> CloudWriteMappers.staffJobUpdateMap(item) },
                preloadedSnapshot = remoteJobsSnap.documents.associateBy { it.id },
            )

            syncCollection(
                collection = root.collection("invoices"),
                onPathChange = { op, p -> currentOp = op; currentPath = p },
                items = localInvoices,
                docIdOf = { "inv_${it.id}" },
                createMapOf = { CloudWriteMappers.invoiceCreateMap(uid, it) },
                updateMapOf = { existingDoc, inv ->
                    val existingLocked = existingDoc.getBoolean("cashLocked") == true
                    val existingReturned = existingDoc.getBoolean("returned") == true
                    if (existingLocked) {
                        if (!existingReturned && inv.isReturned) {
                            CloudWriteMappers.cashLockedReturnUpdateMap(inv)
                        } else {
                            null // Immutable cash-locked invoice already synced
                        }
                    } else {
                        CloudWriteMappers.unlockedInvoiceUpdateMap(inv)
                    }
                },
                preloadedSnapshot = remoteInvoicesSnap.documents.associateBy { it.id },
            )

            syncCollection(
                collection = root.collection("staff_members"),
                onPathChange = { op, p -> currentOp = op; currentPath = p },
                items = localStaff,
                docIdOf = { "staff_${it.id}" },
                createMapOf = { CloudWriteMappers.staffMemberCreateMap(uid, it) },
                updateMapOf = { _, item -> CloudWriteMappers.staffMemberUpdateMap(item) },
            )

            syncCollection(
                collection = root.collection("salary_payments"),
                onPathChange = { op, p -> currentOp = op; currentPath = p },
                items = localSalaries,
                docIdOf = { "sal_${it.id}" },
                createMapOf = { CloudWriteMappers.salaryPaymentCreateMap(uid, it) },
                updateMapOf = { _, item -> CloudWriteMappers.salaryPaymentUpdateMap(item) },
                preloadedSnapshot = remoteSalariesSnap.documents.associateBy { it.id },
            )

            // Update primary sync profile
            val profileRef = root.collection("sync_profiles").document("primary")
            currentOp = OperationType.GET
            currentPath = profileRef.path
            val profileSnap = profileRef.get().await()
            val nowMillis = System.currentTimeMillis()
            if (profileSnap.exists()) {
                currentOp = OperationType.UPDATE
                profileRef.update(
                    CloudWriteMappers.syncProfileUpdateMap(
                        email = email,
                        medicinesCount = localMedicines.size,
                        invoicesCount = localInvoices.size,
                        companiesCount = localCompanies.size,
                        ordersCount = localOrders.size,
                        cashbookCount = localCashbook.size,
                        staffJobsCount = localJobs.size,
                        nowMillis = nowMillis,
                    ),
                ).await()
            } else {
                currentOp = OperationType.CREATE
                profileRef.set(
                    CloudWriteMappers.syncProfileCreateMap(
                        uid = uid,
                        email = email,
                        medicinesCount = localMedicines.size,
                        invoicesCount = localInvoices.size,
                        companiesCount = localCompanies.size,
                        ordersCount = localOrders.size,
                        cashbookCount = localCashbook.size,
                        staffJobsCount = localJobs.size,
                        nowMillis = nowMillis,
                    ),
                ).await()
            }

            Result.success(
                CloudSyncSummary(
                    syncedDirection = "UPLOADED",
                    medicinesCount = localMedicines.size,
                    invoicesCount = localInvoices.size,
                    companiesCount = localCompanies.size,
                    ordersCount = localOrders.size,
                    cashbookCount = localCashbook.size,
                    staffJobsCount = localJobs.size,
                    salesRepsCount = localReps.size,
                    staffMembersCount = localStaff.size,
                    salaryPaymentsCount = localSalaries.size,
                ),
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, currentOp, currentPath)
            Result.failure(e)
        }
    }

    private suspend fun <T> syncCollection(
        collection: CollectionReference,
        onPathChange: (OperationType, String) -> Unit,
        items: List<T>,
        docIdOf: (T) -> String,
        createMapOf: (T) -> Map<String, Any>,
        updateMapOf: (DocumentSnapshot, T) -> Map<String, Any>?,
        preloadedSnapshot: Map<String, DocumentSnapshot>? = null,
    ) {
        val existingById = preloadedSnapshot ?: run {
            onPathChange(OperationType.LIST, collection.path)
            collection.get().await().documents.associateBy { it.id }
        }
        items.forEach { item ->
            val docId = docIdOf(item)
            val docRef = collection.document(docId)
            val existing = existingById[docId]
            if (existing == null) {
                onPathChange(OperationType.CREATE, docRef.path)
                docRef.set(createMapOf(item)).await()
            } else {
                val updatePayload = updateMapOf(existing, item)
                if (updatePayload != null) {
                    onPathChange(OperationType.UPDATE, docRef.path)
                    docRef.update(updatePayload).await()
                }
            }
        }
    }
}
