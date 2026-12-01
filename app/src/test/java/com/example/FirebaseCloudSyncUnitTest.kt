package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.cloud.CloudCashbookEntryDoc
import com.example.cloud.CloudCompanyDoc
import com.example.cloud.CloudInvoiceDoc
import com.example.cloud.CloudMedicineDoc
import com.example.cloud.CloudPurchaseOrderDoc
import com.example.cloud.CloudSalaryPaymentDoc
import com.example.cloud.CloudSalesRepDoc
import com.example.cloud.CloudStaffJobDoc
import com.example.cloud.CloudStaffMemberDoc
import com.example.cloud.CloudWriteMappers
import com.example.data.local.CashbookEntryEntity
import com.example.data.local.CompanyEntity
import com.example.data.local.MedicineEntity
import com.example.data.local.PurchaseOrderEntity
import com.example.data.local.SalaryPaymentEntity
import com.example.data.local.SalesRepEntity
import com.example.data.local.StaffJobEntity
import com.example.data.local.StaffMemberEntity
import com.example.domain.AppLanguage
import com.example.domain.BillMode
import com.example.domain.CartLineItem
import com.example.domain.CustomerInfo
import com.example.domain.CustomerType
import com.example.domain.DecryptedInvoice
import com.example.domain.DiscountMode
import com.example.domain.MedicineForm
import com.example.domain.PosLayoutTheme
import com.example.domain.ThermalPaperWidth
import com.example.domain.UnitMode
import com.example.ui.billing.components.SettingsTabContent
import com.example.ui.billing.stringsFor
import com.example.ui.theme.SonaliMedicalTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class FirebaseCloudSyncUnitTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun cloudWriteMappers_omitNullOptionalFieldsAndDocumentIdKey() {
        val uid = "uid_123"
        val profileMap = CloudWriteMappers.syncProfileCreateMap(
            uid = uid,
            email = null,
            medicinesCount = 10,
            invoicesCount = 3,
            companiesCount = 2,
            ordersCount = 1,
            cashbookCount = 4,
            staffJobsCount = 2,
            nowMillis = 1_700_000_000_000L,
        )
        assertFalse(profileMap.containsKey("id"))
        assertFalse(profileMap.containsKey("email"))
        assertEquals(uid, profileMap["userId"])

        val jobMap = CloudWriteMappers.staffJobCreateMap(
            uid = uid,
            j = StaffJobEntity(
                id = 5L,
                title = "Order Napa",
                category = "STAFF_TASKS",
                dueDateMillis = null,
                priority = "NORMAL",
                status = "PENDING",
            ),
        )
        assertFalse(jobMap.containsKey("id"))
        assertFalse(jobMap.containsKey("dueDateMillis"))
        assertEquals(5L, jobMap["localId"])

        val poMap = CloudWriteMappers.purchaseOrderCreateMap(
            uid = uid,
            po = PurchaseOrderEntity(
                id = 7L,
                orderNumber = "PO-101",
                companyId = 1L,
                companyName = "Beximco",
                orderDateMillis = 1_700_000_000_000L,
                expectedDeliveryDateMillis = null,
                scheduleType = "ONE_TIME",
                deliveryStatus = "ORDERED",
                itemsJson = "[{\"medicineName\":\"Ace Plus\"}]",
                totalAmountCents = 2500L,
            ),
        )
        assertFalse(poMap.containsKey("itemsJson"))
        assertFalse(poMap.containsKey("expectedDeliveryDateMillis"))
        assertEquals(1, poMap["lineItemsCount"])
    }

    @Test
    fun cloudModels_roundTripToEntitiesAndDomainCleanly() {
        val medEntity = CloudMedicineDoc(
            id = "med_1",
            userId = "u1",
            localId = 1L,
            name = "Ace Plus",
            powerNumber = "500+65",
            formType = "TABLET",
            sellingPriceCents = 225L,
            defaultCartItem = true,
            defaultCartQuantity = 30L,
        ).toEntity()
        assertEquals(1L, medEntity.id)
        assertEquals("Ace Plus", medEntity.name)
        assertTrue(medEntity.isDefaultCartItem)

        val coEntity = CloudCompanyDoc(localId = 2L, name = "Square", active = true).toEntity()
        assertEquals("Square", coEntity.name)
        assertTrue(coEntity.isActive)

        val poEntity = CloudPurchaseOrderDoc(localId = 3L, orderNumber = "PO-3", companyId = 2L, companyName = "Square").toEntity()
        assertEquals("PO-3", poEntity.orderNumber)

        val repEntity = CloudSalesRepDoc(localId = 4L, companyId = 2L, companyName = "Square", name = "Karim").toEntity()
        assertEquals("Karim", repEntity.name)

        val cbEntity = CloudCashbookEntryDoc(localId = 5L, entryType = "CASH_OUT", amountCents = 500L).toEntity()
        assertEquals("CASH_OUT", cbEntity.entryType)

        val jobEntity = CloudStaffJobDoc(localId = 6L, title = "Check Shelf", status = "DONE").toEntity()
        assertEquals("DONE", jobEntity.status)

        val inv = DecryptedInvoice(
            id = 9L,
            invoiceNumber = "CB-261130-0001",
            createdAt = 1_700_000_000_000L,
            customer = CustomerInfo(),
            customerType = CustomerType.REGULAR,
            discountMode = DiscountMode.AMOUNT,
            items = listOf(
                CartLineItem(
                    medicineId = 1L,
                    name = "Ace Plus",
                    powerNumber = "500+65",
                    formType = MedicineForm.TABLET,
                    sellingPriceCents = 225L,
                    quantity = 10,
                    unitMode = UnitMode.PIECE,
                    discountPercent = 0,
                ),
            ),
            subtotalCents = 2250L,
            discountCents = 0L,
            totalNetCents = 2250L,
            paidCents = 2250L,
            dueCents = 0L,
            returnCents = 0L,
            overallDiscountPercent = 0,
            isPaid = true,
            isDraft = false,
            isReturned = false,
            returnedCents = 0L,
            isEncryptedWithKeystore = false,
            billMode = BillMode.CASH,
            isCashLocked = true,
        )
        val invMap = CloudWriteMappers.invoiceCreateMap("u1", inv)
        assertFalse(invMap.containsKey("id"))
        assertEquals(true, invMap["cashLocked"])
        val returnMap = CloudWriteMappers.cashLockedReturnUpdateMap(inv.copy(isReturned = true, returnedCents = 2250L))
        assertEquals(setOf("returned", "returnedCents", "updatedAt"), returnMap.keys)

        val domainInv = CloudInvoiceDoc(
            localId = 9L,
            invoiceNumber = "CB-261130-0001",
            billMode = "CASH",
            paid = true,
            cashLocked = true,
            totalNetCents = 2250L,
            paidCents = 2250L,
            items = listOf(
                mapOf(
                    "medicineId" to 1L,
                    "name" to "Ace Plus",
                    "powerNumber" to "500+65",
                    "formType" to "TABLET",
                    "sellingPriceCents" to 225L,
                    "quantity" to 10L,
                    "unitMode" to "PIECE",
                    "discountPercent" to 0L,
                ),
            ),
        ).toDomain()
        assertEquals(BillMode.CASH, domainInv.billMode)
        assertTrue(domainInv.isCashLocked)
        assertEquals(1, domainInv.items.size)

        val staffMap = CloudWriteMappers.staffMemberCreateMap(
            uid = "u1",
            s = StaffMemberEntity(
                id = 11L,
                name = "Rahim",
                role = "Dispenser",
                phone = "01711",
                monthlySalaryCents = 1_500_000L,
                isActive = true,
                createdAt = 1_700_000_000_000L,
            ),
        )
        assertFalse(staffMap.containsKey("id"))
        assertEquals(true, staffMap["active"])
        val staffEntity = CloudStaffMemberDoc(
            localId = 11L,
            name = "Rahim",
            role = "Dispenser",
            monthlySalaryCents = 1_500_000L,
            active = true,
        ).toEntity()
        assertEquals("Rahim", staffEntity.name)
        assertEquals(1_500_000L, staffEntity.monthlySalaryCents)

        val salaryMap = CloudWriteMappers.salaryPaymentCreateMap(
            uid = "u1",
            p = SalaryPaymentEntity(
                id = 12L,
                staffId = 11L,
                staffName = "Rahim",
                salaryMonth = "2026-11",
                paymentType = "ADVANCE",
                amountCents = 300_000L,
                paymentMethod = "BKASH",
                paidAtMillis = 1_700_000_000_000L,
                note = "Mid-month advance",
                createdAt = 1_700_000_000_000L,
            ),
        )
        assertFalse(salaryMap.containsKey("id"))
        assertEquals("ADVANCE", salaryMap["paymentType"])
        val salaryEntity = CloudSalaryPaymentDoc(
            localId = 12L,
            staffId = 11L,
            staffName = "Rahim",
            salaryMonth = "2026-11",
            paymentType = "ADVANCE",
            amountCents = 300_000L,
            paymentMethod = "BKASH",
        ).toEntity()
        assertEquals("ADVANCE", salaryEntity.paymentType)
        assertEquals(300_000L, salaryEntity.amountCents)
    }

    @Test
    fun settingsTab_rendersGoogleSignInWhenSignedOut() {
        var signInClicked = false

        composeRule.setContent {
            SonaliMedicalTheme {
                SettingsTabContent(
                    isDarkTheme = false,
                    language = AppLanguage.EN,
                    layoutTheme = PosLayoutTheme.COMPACT_LIST,
                    thermalPaperWidth = ThermalPaperWidth.MM_80,
                    strings = stringsFor(AppLanguage.EN),
                    onToggleTheme = {},
                    onSelectLanguage = {},
                    onSelectLayoutTheme = {},
                    onSelectThermalPaperWidth = {},
                    cloudSignedInEmail = null,
                    onCloudSignIn = { signInClicked = true },
                    onCloudSyncNow = {},
                    onCloudSignOut = {},
                )
            }
        }

        composeRule.onNodeWithTag("settings_cloud_sign_in_btn")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        assertTrue(signInClicked)
    }

    @Test
    fun settingsTab_rendersSyncButtonsWhenSignedIn() {
        var syncClicked = false
        var signOutClicked = false

        composeRule.setContent {
            SonaliMedicalTheme {
                SettingsTabContent(
                    isDarkTheme = false,
                    language = AppLanguage.EN,
                    layoutTheme = PosLayoutTheme.COMPACT_LIST,
                    thermalPaperWidth = ThermalPaperWidth.MM_80,
                    strings = stringsFor(AppLanguage.EN),
                    onToggleTheme = {},
                    onSelectLanguage = {},
                    onSelectLayoutTheme = {},
                    onSelectThermalPaperWidth = {},
                    cloudSignedInEmail = "owner@sonali.example",
                    cloudSyncStatusText = "Synced 4 bills",
                    onCloudSignIn = {},
                    onCloudSyncNow = { syncClicked = true },
                    onCloudSignOut = { signOutClicked = true },
                )
            }
        }

        composeRule.onNodeWithTag("settings_cloud_sync_btn")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        composeRule.onNodeWithTag("settings_cloud_sign_out_btn")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        assertTrue(syncClicked)
        assertTrue(signOutClicked)
    }
}
