package com.example.ui.billing

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.print.PrintAttributes
import android.print.PrintManager
import com.example.domain.AppLanguage
import com.example.domain.BillingCalculator
import com.example.domain.CartLineItem
import com.example.domain.CustomerInfo
import com.example.domain.CustomerType
import com.example.domain.ThermalPaperWidth
import com.example.domain.UnitMode
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PrintableReceiptPayload(
    val invoiceNumber: String,
    val timestamp: Long,
    val customer: CustomerInfo,
    val items: List<CartLineItem>,
    val subtotalCents: Long,
    val discountCents: Long,
    val totalCents: Long,
    val paidCents: Long,
    val dueCents: Long,
    val returnCents: Long,
    val isDraft: Boolean = false,
    val customerType: CustomerType = CustomerType.REGULAR,
)

object ReceiptActionHelper {

    fun normalizePhoneForDial(rawMobile: String): String {
        val trimmed = rawMobile.trim()
        if (trimmed.isEmpty()) return ""
        val keepPlus = trimmed.startsWith("+")
        val digits = trimmed.filter { it.isDigit() }
        if (digits.isEmpty()) return ""
        return if (keepPlus) "+$digits" else digits
    }

    fun normalizeBangladeshMobileForWhatsApp(rawMobile: String): String {
        val digits = rawMobile.filter { it.isDigit() }
        if (digits.isEmpty()) return ""
        return when {
            digits.startsWith("880") && digits.length >= 13 -> digits
            digits.startsWith("0") && digits.length == 11 -> "88$digits"
            digits.startsWith("1") && digits.length == 10 -> "880$digits"
            else -> digits
        }
    }

    fun buildCustomerReceiptMessage(
        payload: PrintableReceiptPayload,
        language: AppLanguage,
    ): String {
        val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date(payload.timestamp))
        val header = if (language == AppLanguage.BN) {
            "SONALI MEDICAL - নিয়ামতি"
        } else {
            "SONALI MEDICAL - Niamati"
        }
        return buildString {
            appendLine(header)
            if (payload.isDraft) appendLine("[DRAFT / খসড়া]")
            if (payload.invoiceNumber.isNotBlank()) appendLine("Bill: ${payload.invoiceNumber}")
            appendLine("Date: $dateStr")
            if (payload.customer.name.isNotBlank()) appendLine("Customer: ${payload.customer.name}")
            if (payload.customer.mobile.isNotBlank()) appendLine("Mobile: ${payload.customer.mobile}")
            if (payload.customer.address.isNotBlank()) appendLine("Address: ${payload.customer.address}")
            appendLine("----------------")
            payload.items.filter { it.quantity > 0 }.forEach { item ->
                val unit = if (item.unitMode == UnitMode.PATA) {
                    "${item.quantity} পাতা (${item.effectivePieceCount} পিস)"
                } else {
                    "${item.quantity} পিস"
                }
                val discNote = if (item.discountPercent > 0) " [-${item.discountPercent}%]" else ""
                appendLine("${item.name} (${item.formattedPower}) • $unit$discNote = ${BillingCalculator.formatCurrency(item.lineTotalCents)}")
            }
            appendLine("----------------")
            appendLine("উপমোট: ${BillingCalculator.formatCurrency(payload.subtotalCents)}")
            if (payload.discountCents > 0L) {
                appendLine("ছাড়: -${BillingCalculator.formatCurrency(payload.discountCents)}")
            }
            appendLine("মোট: ${BillingCalculator.formatCurrency(payload.totalCents)}")
            appendLine("জমা: ${BillingCalculator.formatCurrency(payload.paidCents)}")
            if (payload.dueCents > 0L) {
                appendLine("বাকি: ${BillingCalculator.formatCurrency(payload.dueCents)}")
            } else if (payload.returnCents > 0L) {
                appendLine("ফেরত: ${BillingCalculator.formatCurrency(payload.returnCents)}")
            }
        }
    }

    fun buildDueReminderMessage(
        invoice: com.example.domain.DecryptedInvoice,
        language: AppLanguage,
    ): String {
        val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date(invoice.createdAt))
        val customerName = invoice.customer.name.ifBlank {
            if (language == AppLanguage.BN) "গ্রাহক" else "Customer"
        }
        return if (language == AppLanguage.BN) {
            buildString {
                appendLine("SONALI MEDICAL - নিয়ামতি")
                appendLine("সম্মানিত $customerName,")
                appendLine("বিল নং: ${invoice.invoiceNumber} ($dateStr)")
                appendLine("মোট বিল: ${BillingCalculator.formatCurrency(invoice.totalNetCents)}")
                appendLine("জমা: ${BillingCalculator.formatCurrency(invoice.paidCents)}")
                appendLine("বাকি: ${BillingCalculator.formatCurrency(invoice.dueCents)}")
                append("অনুগ্রহ করে আপনার বাকি টাকা পরিশোধ করার জন্য অনুরোধ রইল। ধন্যবাদ।")
            }
        } else {
            buildString {
                appendLine("SONALI MEDICAL - Niamati")
                appendLine("Dear $customerName,")
                appendLine("Bill: ${invoice.invoiceNumber} ($dateStr)")
                appendLine("Total: ${BillingCalculator.formatCurrency(invoice.totalNetCents)}")
                appendLine("Paid: ${BillingCalculator.formatCurrency(invoice.paidCents)}")
                appendLine("Due Amount: ${BillingCalculator.formatCurrency(invoice.dueCents)}")
                append("Kindly clear the remaining due at your earliest convenience. Thank you.")
            }
        }
    }

    fun openDialer(
        context: Context,
        mobile: String,
        onMissingMobile: () -> Unit,
        onNoApp: () -> Unit,
    ) {
        val clean = normalizePhoneForDial(mobile)
        if (clean.isEmpty()) {
            onMissingMobile()
            return
        }
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean"))
        tryLaunchActivity(context, intent, onNoApp)
    }

    fun openSms(
        context: Context,
        mobile: String,
        message: String,
        onMissingMobile: () -> Unit,
        onNoApp: () -> Unit,
    ) {
        val clean = normalizePhoneForDial(mobile)
        if (clean.isEmpty()) {
            onMissingMobile()
            return
        }
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$clean")).apply {
            putExtra("sms_body", message)
        }
        tryLaunchActivity(context, intent, onNoApp)
    }

    fun openWhatsApp(
        context: Context,
        mobile: String,
        message: String,
        onNoApp: () -> Unit,
    ) {
        val waDigits = normalizeBangladeshMobileForWhatsApp(mobile)
        if (waDigits.isNotEmpty()) {
            val url = "https://wa.me/$waDigits?text=${Uri.encode(message)}"
            val viewIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            if (canResolve(context, viewIntent)) {
                tryLaunchActivity(context, viewIntent, onNoApp)
                return
            }
        }
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        }
        tryLaunchActivity(
            context,
            Intent.createChooser(shareIntent, "WhatsApp"),
            onNoApp,
        )
    }

    fun buildThermalPrintAttributes(
        payload: PrintableReceiptPayload,
        language: AppLanguage,
        paperWidth: ThermalPaperWidth,
    ): PrintAttributes {
        val plan = ThermalReceiptPdfRenderer.measurePlan(payload, paperWidth, language)
        val mediaLabel = if (paperWidth == ThermalPaperWidth.MM_80) {
            "80mm Thermal Roll"
        } else {
            "58mm Thermal Roll"
        }
        val mediaSize = PrintAttributes.MediaSize(
            "SONALI_${paperWidth.widthMm}MM",
            mediaLabel,
            paperWidth.widthMils,
            plan.primaryPageHeightMils(),
        )
        return PrintAttributes.Builder()
            .setMediaSize(mediaSize)
            .setColorMode(PrintAttributes.COLOR_MODE_MONOCHROME)
            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
            .build()
    }

    fun printReceipt(
        context: Context,
        payload: PrintableReceiptPayload,
        language: AppLanguage,
        paperWidth: ThermalPaperWidth = ThermalPaperWidth.MM_80,
        onError: () -> Unit,
    ) {
        try {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
            if (printManager == null) {
                onError()
                return
            }
            val jobName = payload.invoiceNumber.ifBlank { "Sonali_Medical_Bill" }
            val adapter = ThermalPdfPrintDocumentAdapter(
                jobName = jobName,
                payload = payload,
                preferredPaperWidth = paperWidth,
                language = language,
                onPrintError = onError,
            )
            val attributes = buildThermalPrintAttributes(
                payload = payload,
                language = language,
                paperWidth = paperWidth,
            )
            printManager.print(jobName, adapter, attributes)
        } catch (_: Throwable) {
            onError()
        }
    }

    private fun canResolve(context: Context, intent: Intent): Boolean {
        return intent.resolveActivity(context.packageManager) != null
    }

    private fun tryLaunchActivity(context: Context, intent: Intent, onError: () -> Unit) {
        try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (_: Throwable) {
            onError()
        }
    }
}
