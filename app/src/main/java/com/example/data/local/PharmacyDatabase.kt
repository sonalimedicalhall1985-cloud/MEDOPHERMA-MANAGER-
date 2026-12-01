package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        MedicineEntity::class,
        EncryptedInvoiceEntity::class,
        ActiveSessionEntity::class,
        CompanyEntity::class,
        PurchaseOrderEntity::class,
        OrderScheduleEntity::class,
        CompanyInvoiceEntity::class,
        CompanyPaymentEntity::class,
        CashbookEntryEntity::class,
        SalesRepEntity::class,
        RepVisitEntity::class,
        CommunicationLogEntity::class,
        StaffJobEntity::class,
        StaffMemberEntity::class,
        SalaryPaymentEntity::class,
    ],
    version = 8,
    exportSchema = false,
)
abstract class PharmacyDatabase : RoomDatabase() {
    abstract fun pharmacyDao(): PharmacyDao
    abstract fun operationsDao(): OperationsDao

    companion object {
        @Volatile
        private var INSTANCE: PharmacyDatabase? = null

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE medicines ADD COLUMN imagePath TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `companies` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `shortCode` TEXT NOT NULL,
                        `phone` TEXT NOT NULL,
                        `email` TEXT NOT NULL,
                        `address` TEXT NOT NULL,
                        `paymentTerms` TEXT NOT NULL,
                        `notes` TEXT NOT NULL,
                        `isActive` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_companies_name` ON `companies` (`name`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `purchase_orders` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `orderNumber` TEXT NOT NULL,
                        `companyId` INTEGER NOT NULL,
                        `companyName` TEXT NOT NULL,
                        `orderDateMillis` INTEGER NOT NULL,
                        `expectedDeliveryDateMillis` INTEGER,
                        `scheduleType` TEXT NOT NULL,
                        `deliveryStatus` TEXT NOT NULL,
                        `itemsJson` TEXT NOT NULL,
                        `totalAmountCents` INTEGER NOT NULL,
                        `notes` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_purchase_orders_companyId` ON `purchase_orders` (`companyId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_purchase_orders_orderDateMillis` ON `purchase_orders` (`orderDateMillis`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_purchase_orders_expectedDeliveryDateMillis` ON `purchase_orders` (`expectedDeliveryDateMillis`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_purchase_orders_deliveryStatus` ON `purchase_orders` (`deliveryStatus`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `order_schedules` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `companyId` INTEGER NOT NULL,
                        `companyName` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `scheduleType` TEXT NOT NULL,
                        `dayOfMonth` INTEGER NOT NULL,
                        `nextRunDateMillis` INTEGER NOT NULL,
                        `expectedLeadDays` INTEGER NOT NULL,
                        `itemsJson` TEXT NOT NULL,
                        `notes` TEXT NOT NULL,
                        `isActive` INTEGER NOT NULL,
                        `lastGeneratedAt` INTEGER,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_order_schedules_companyId` ON `order_schedules` (`companyId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_order_schedules_nextRunDateMillis` ON `order_schedules` (`nextRunDateMillis`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `company_invoices` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `invoiceNumber` TEXT NOT NULL,
                        `companyId` INTEGER NOT NULL,
                        `companyName` TEXT NOT NULL,
                        `purchaseOrderId` INTEGER,
                        `purchaseOrderNumber` TEXT NOT NULL,
                        `invoiceDateMillis` INTEGER NOT NULL,
                        `dueDateMillis` INTEGER,
                        `subtotalCents` INTEGER NOT NULL,
                        `discountCents` INTEGER NOT NULL,
                        `netTotalCents` INTEGER NOT NULL,
                        `notes` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_company_invoices_companyId` ON `company_invoices` (`companyId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_company_invoices_purchaseOrderId` ON `company_invoices` (`purchaseOrderId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_company_invoices_invoiceDateMillis` ON `company_invoices` (`invoiceDateMillis`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `company_payments` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `companyId` INTEGER NOT NULL,
                        `companyName` TEXT NOT NULL,
                        `invoiceId` INTEGER,
                        `invoiceNumber` TEXT NOT NULL,
                        `amountCents` INTEGER NOT NULL,
                        `paymentMethod` TEXT NOT NULL,
                        `referenceNumber` TEXT NOT NULL,
                        `paidAtMillis` INTEGER NOT NULL,
                        `notes` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_company_payments_companyId` ON `company_payments` (`companyId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_company_payments_invoiceId` ON `company_payments` (`invoiceId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_company_payments_paidAtMillis` ON `company_payments` (`paidAtMillis`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `cashbook_entries` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `entryType` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `amountCents` INTEGER NOT NULL,
                        `paymentMethod` TEXT NOT NULL,
                        `referenceLabel` TEXT NOT NULL,
                        `note` TEXT NOT NULL,
                        `entryTimestampMillis` INTEGER NOT NULL,
                        `linkedEntityType` TEXT NOT NULL,
                        `linkedEntityId` INTEGER,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_cashbook_entries_entryTimestampMillis` ON `cashbook_entries` (`entryTimestampMillis`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_cashbook_entries_entryType` ON `cashbook_entries` (`entryType`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_cashbook_entries_category` ON `cashbook_entries` (`category`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `sales_reps` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `companyId` INTEGER NOT NULL,
                        `companyName` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `phone` TEXT NOT NULL,
                        `whatsappPhone` TEXT NOT NULL,
                        `territory` TEXT NOT NULL,
                        `designation` TEXT NOT NULL,
                        `notes` TEXT NOT NULL,
                        `isActive` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_sales_reps_companyId` ON `sales_reps` (`companyId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_sales_reps_name` ON `sales_reps` (`name`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `rep_visits` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `repId` INTEGER NOT NULL,
                        `repName` TEXT NOT NULL,
                        `companyId` INTEGER NOT NULL,
                        `companyName` TEXT NOT NULL,
                        `visitTimestampMillis` INTEGER NOT NULL,
                        `discussionSummary` TEXT NOT NULL,
                        `followUpDateMillis` INTEGER,
                        `visitStatus` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_rep_visits_repId` ON `rep_visits` (`repId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_rep_visits_companyId` ON `rep_visits` (`companyId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_rep_visits_visitTimestampMillis` ON `rep_visits` (`visitTimestampMillis`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_rep_visits_followUpDateMillis` ON `rep_visits` (`followUpDateMillis`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `communication_logs` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `companyId` INTEGER NOT NULL,
                        `companyName` TEXT NOT NULL,
                        `repId` INTEGER,
                        `repName` TEXT NOT NULL,
                        `channel` TEXT NOT NULL,
                        `direction` TEXT NOT NULL,
                        `summary` TEXT NOT NULL,
                        `timestampMillis` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_communication_logs_companyId` ON `communication_logs` (`companyId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_communication_logs_repId` ON `communication_logs` (`repId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_communication_logs_timestampMillis` ON `communication_logs` (`timestampMillis`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `staff_jobs` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `notes` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `assigneeName` TEXT NOT NULL,
                        `dueDateMillis` INTEGER,
                        `priority` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `reminderEnabled` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_staff_jobs_status` ON `staff_jobs` (`status`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_staff_jobs_dueDateMillis` ON `staff_jobs` (`dueDateMillis`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_staff_jobs_category` ON `staff_jobs` (`category`)")
            }
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `staff_members` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `role` TEXT NOT NULL,
                        `phone` TEXT NOT NULL,
                        `monthlySalaryCents` INTEGER NOT NULL,
                        `isActive` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_staff_members_name` ON `staff_members` (`name`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_staff_members_isActive` ON `staff_members` (`isActive`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `salary_payments` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `staffId` INTEGER NOT NULL,
                        `staffName` TEXT NOT NULL,
                        `salaryMonth` TEXT NOT NULL,
                        `paymentType` TEXT NOT NULL,
                        `amountCents` INTEGER NOT NULL,
                        `paymentMethod` TEXT NOT NULL,
                        `paidAtMillis` INTEGER NOT NULL,
                        `note` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_salary_payments_staffId` ON `salary_payments` (`staffId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_salary_payments_salaryMonth` ON `salary_payments` (`salaryMonth`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_salary_payments_paidAtMillis` ON `salary_payments` (`paidAtMillis`)")
            }
        }

        fun getInstance(context: Context): PharmacyDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PharmacyDatabase::class.java,
                    "sonali_medical_encrypted_pos.db",
                )
                    .addMigrations(MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8)
                    .fallbackToDestructiveMigrationOnDowngrade(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }

        internal fun resetInstanceForTests() {
            synchronized(this) {
                INSTANCE?.close()
                INSTANCE = null
            }
        }
    }
}
