package com.example.ui.billing

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.domain.AppLanguage
import com.example.domain.BillingCalculator
import com.example.domain.CustomerType
import com.example.domain.ThermalPaperWidth
import com.example.domain.UnitMode
import java.io.ByteArrayOutputStream
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

private const val MAX_THERMAL_PAGE_HEIGHT_PT = 2200f
private const val MIN_THERMAL_PAGE_HEIGHT_PT = 180
private const val TOP_BOTTOM_MARGIN_PT = 10f

internal data class ThermalReceiptPagePlan(
    val pageNumber: Int,
    val widthPt: Int,
    val heightPt: Int,
    val blocks: List<ThermalReceiptBlock>,
)

internal data class ThermalReceiptLayoutPlan(
    val paperWidth: ThermalPaperWidth,
    val pages: List<ThermalReceiptPagePlan>,
    val totalHeightPt: Int,
) {
    fun primaryPageHeightMils(): Int {
        val firstHeightPt = pages.firstOrNull()?.heightPt ?: MIN_THERMAL_PAGE_HEIGHT_PT
        return ((firstHeightPt / 72f) * 1000f).roundToInt().coerceAtLeast(2500)
    }
}

internal class ThermalReceiptBlock(
    val heightPt: Float,
    val draw: (Canvas, Float) -> Unit,
)

interface ThermalPdfDocumentSession : AutoCloseable {
    fun startPage(widthPt: Int, heightPt: Int, pageNumber: Int): Canvas
    fun finishPage()
    fun writeTo(output: OutputStream)
}

class AndroidThermalPdfDocumentSession : ThermalPdfDocumentSession {
    private val document = PdfDocument()
    private var activePage: PdfDocument.Page? = null

    override fun startPage(widthPt: Int, heightPt: Int, pageNumber: Int): Canvas {
        val pageInfo = PdfDocument.PageInfo.Builder(widthPt, heightPt, pageNumber).create()
        val page = document.startPage(pageInfo)
        activePage = page
        return page.canvas
    }

    override fun finishPage() {
        activePage?.let { document.finishPage(it) }
        activePage = null
    }

    override fun writeTo(output: OutputStream) {
        document.writeTo(output)
    }

    override fun close() {
        activePage = null
        document.close()
    }
}

object ThermalReceiptPdfRenderer {

    internal fun measurePlan(
        payload: PrintableReceiptPayload,
        paperWidth: ThermalPaperWidth,
        language: AppLanguage,
    ): ThermalReceiptLayoutPlan {
        val blocks = buildBlocks(payload, paperWidth, language)
        val usableMaxHeight = MAX_THERMAL_PAGE_HEIGHT_PT - (TOP_BOTTOM_MARGIN_PT * 2f)

        val pages = mutableListOf<ThermalReceiptPagePlan>()
        var currentBlocks = mutableListOf<ThermalReceiptBlock>()
        var currentHeight = 0f

        for (block in blocks) {
            if (currentBlocks.isNotEmpty() && currentHeight + block.heightPt > usableMaxHeight) {
                val pageHeight = ceil(currentHeight + TOP_BOTTOM_MARGIN_PT * 2f)
                    .toInt()
                    .coerceAtLeast(MIN_THERMAL_PAGE_HEIGHT_PT)
                pages += ThermalReceiptPagePlan(
                    pageNumber = pages.size + 1,
                    widthPt = paperWidth.pageWidthPt,
                    heightPt = pageHeight,
                    blocks = currentBlocks,
                )
                currentBlocks = mutableListOf()
                currentHeight = 0f
            }
            currentBlocks += block
            currentHeight += block.heightPt
        }

        if (currentBlocks.isNotEmpty() || pages.isEmpty()) {
            val pageHeight = ceil(currentHeight + TOP_BOTTOM_MARGIN_PT * 2f)
                .toInt()
                .coerceAtLeast(MIN_THERMAL_PAGE_HEIGHT_PT)
            pages += ThermalReceiptPagePlan(
                pageNumber = pages.size + 1,
                widthPt = paperWidth.pageWidthPt,
                heightPt = pageHeight,
                blocks = currentBlocks,
            )
        }

        return ThermalReceiptLayoutPlan(
            paperWidth = paperWidth,
            pages = pages,
            totalHeightPt = pages.sumOf { it.heightPt },
        )
    }

    fun generatePdfBytes(
        payload: PrintableReceiptPayload,
        paperWidth: ThermalPaperWidth,
        language: AppLanguage,
        sessionFactory: () -> ThermalPdfDocumentSession = { AndroidThermalPdfDocumentSession() },
    ): ByteArray {
        val plan = measurePlan(payload, paperWidth, language)
        sessionFactory().use { session ->
            plan.pages.forEach { pagePlan ->
                val canvas = session.startPage(pagePlan.widthPt, pagePlan.heightPt, pagePlan.pageNumber)
                drawPage(canvas, pagePlan)
                session.finishPage()
            }
            val output = ByteArrayOutputStream()
            session.writeTo(output)
            return output.toByteArray()
        }
    }

    internal fun drawPage(canvas: Canvas, pagePlan: ThermalReceiptPagePlan) {
        canvas.drawColor(Color.WHITE)
        var y = TOP_BOTTOM_MARGIN_PT
        for (block in pagePlan.blocks) {
            block.draw(canvas, y)
            y += block.heightPt
        }
    }

    private fun buildBlocks(
        payload: PrintableReceiptPayload,
        paperWidth: ThermalPaperWidth,
        language: AppLanguage,
    ): List<ThermalReceiptBlock> {
        val isCompact58 = paperWidth == ThermalPaperWidth.MM_58
        val marginX = paperWidth.horizontalMarginPt
        val contentWidth = (paperWidth.pageWidthPt - (marginX * 2f)).roundToInt().coerceAtLeast(100)

        val titlePaint = createTextPaint(
            textSize = if (isCompact58) 9.5f else 11.5f,
            bold = true,
            color = Color.BLACK,
            monospace = false,
        )
        val subtitlePaint = createTextPaint(
            textSize = if (isCompact58) 6.5f else 7.5f,
            bold = false,
            color = Color.DKGRAY,
            monospace = false,
        )
        val bodyPaint = createTextPaint(
            textSize = if (isCompact58) 6.6f else 7.6f,
            bold = false,
            color = Color.BLACK,
            monospace = false,
        )
        val bodyBoldPaint = createTextPaint(
            textSize = if (isCompact58) 6.6f else 7.6f,
            bold = true,
            color = Color.BLACK,
            monospace = false,
        )
        val smallMutedPaint = createTextPaint(
            textSize = if (isCompact58) 5.8f else 6.6f,
            bold = false,
            color = Color.DKGRAY,
            monospace = false,
        )
        val monoPaint = createTextPaint(
            textSize = if (isCompact58) 6.4f else 7.3f,
            bold = false,
            color = Color.BLACK,
            monospace = true,
        )
        val monoBoldPaint = createTextPaint(
            textSize = if (isCompact58) 6.6f else 7.5f,
            bold = true,
            color = Color.BLACK,
            monospace = true,
        )
        val grandTotalPaint = createTextPaint(
            textSize = if (isCompact58) 8.4f else 9.8f,
            bold = true,
            color = Color.BLACK,
            monospace = false,
        )
        val grandTotalValuePaint = createTextPaint(
            textSize = if (isCompact58) 8.4f else 9.8f,
            bold = true,
            color = Color.BLACK,
            monospace = true,
        )
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            strokeWidth = 0.7f
            style = Paint.Style.STROKE
            pathEffect = DashPathEffect(floatArrayOf(3f, 2.5f), 0f)
        }
        val solidLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            strokeWidth = 0.9f
            style = Paint.Style.STROKE
        }

        val blocks = mutableListOf<ThermalReceiptBlock>()
        val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date(payload.timestamp))
        val pharmacyTitle = if (language == AppLanguage.BN) {
            "SONALI MEDICAL - নিয়ামতি"
        } else {
            "SONALI MEDICAL - Niamati"
        }
        val subtitleText = if (language == AppLanguage.BN) {
            "ফার্মেসি ক্যাশ মেমো • ${paperWidth.widthMm}mm"
        } else {
            "Pharmacy Cash Memo • ${paperWidth.widthMm}mm"
        }

        // 1. Pharmacy Header
        blocks += staticTextBlock(
            text = pharmacyTitle,
            paint = titlePaint,
            leftX = marginX,
            widthPx = contentWidth,
            alignment = Layout.Alignment.ALIGN_CENTER,
            extraBottomPt = 1.5f,
        )
        blocks += staticTextBlock(
            text = subtitleText,
            paint = subtitlePaint,
            leftX = marginX,
            widthPx = contentWidth,
            alignment = Layout.Alignment.ALIGN_CENTER,
            extraBottomPt = 2f,
        )
        if (payload.isDraft) {
            val draftLabel = if (language == AppLanguage.BN) "[ খসড়া / DRAFT BILL ]" else "[ DRAFT BILL ]"
            blocks += staticTextBlock(
                text = draftLabel,
                paint = bodyBoldPaint,
                leftX = marginX,
                widthPx = contentWidth,
                alignment = Layout.Alignment.ALIGN_CENTER,
                extraBottomPt = 2f,
            )
        }

        blocks += dashedDividerBlock(marginX, contentWidth.toFloat(), dividerPaint)

        // 2. Invoice Number & Date
        val invoiceNo = payload.invoiceNumber.ifBlank { "SM-DRAFT" }
        val invLabel = if (language == AppLanguage.BN) "ইনভয়েস: $invoiceNo" else "Invoice: $invoiceNo"
        val dateLabel = if (language == AppLanguage.BN) "তারিখ: $dateStr" else "Date: $dateStr"
        blocks += staticTextBlock(invLabel, monoBoldPaint, marginX, contentWidth, Layout.Alignment.ALIGN_NORMAL, 1f)
        blocks += staticTextBlock(dateLabel, subtitlePaint, marginX, contentWidth, Layout.Alignment.ALIGN_NORMAL, 2f)

        // 3. Customer Info & Type
        val customerName = payload.customer.name.ifBlank { "Walk-in Customer" }
        val customerTypeText = when (payload.customerType) {
            CustomerType.PAIKARI -> if (language == AppLanguage.BN) "পাইকারি / Wholesale" else "Wholesale"
            CustomerType.REGULAR -> if (language == AppLanguage.BN) "খুচরা / Regular" else "Regular"
        }
        val custLine = if (language == AppLanguage.BN) {
            "গ্রাহক: $customerName ($customerTypeText)"
        } else {
            "Customer: $customerName ($customerTypeText)"
        }
        blocks += staticTextBlock(custLine, bodyPaint, marginX, contentWidth, Layout.Alignment.ALIGN_NORMAL, 1f)

        if (payload.customer.mobile.isNotBlank()) {
            val mobileLine = if (language == AppLanguage.BN) {
                "মোবাইল: ${payload.customer.mobile}"
            } else {
                "Mobile: ${payload.customer.mobile}"
            }
            blocks += staticTextBlock(mobileLine, smallMutedPaint, marginX, contentWidth, Layout.Alignment.ALIGN_NORMAL, 1f)
        }
        if (payload.customer.address.isNotBlank()) {
            val addrLine = if (language == AppLanguage.BN) {
                "ঠিকানা: ${payload.customer.address}"
            } else {
                "Address: ${payload.customer.address}"
            }
            blocks += staticTextBlock(addrLine, smallMutedPaint, marginX, contentWidth, Layout.Alignment.ALIGN_NORMAL, 2f)
        }

        blocks += dashedDividerBlock(marginX, contentWidth.toFloat(), dividerPaint)

        // 4. Itemized Table Header & Rows
        val activeItems = payload.items.filter { it.quantity > 0 }
        if (!isCompact58) {
            // 80mm 4-column table layout
            val itemColW = (contentWidth * 0.41f).roundToInt()
            val qtyColW = (contentWidth * 0.19f).roundToInt()
            val rateColW = (contentWidth * 0.18f).roundToInt()
            val amtColW = contentWidth - itemColW - qtyColW - rateColW

            val colHeaderItem = if (language == AppLanguage.BN) "ওষুধ" else "Medicine"
            val colHeaderQty = if (language == AppLanguage.BN) "পরিমাণ" else "Qty"
            val colHeaderRate = if (language == AppLanguage.BN) "দর" else "Rate"
            val colHeaderAmt = if (language == AppLanguage.BN) "মোট" else "Amount"

            blocks += fourColumnRowBlock(
                marginX = marginX,
                colWidths = intArrayOf(itemColW, qtyColW, rateColW, amtColW),
                texts = arrayOf(colHeaderItem, colHeaderQty, colHeaderRate, colHeaderAmt),
                paints = arrayOf(bodyBoldPaint, bodyBoldPaint, bodyBoldPaint, bodyBoldPaint),
                alignments = arrayOf(
                    Layout.Alignment.ALIGN_NORMAL,
                    Layout.Alignment.ALIGN_CENTER,
                    Layout.Alignment.ALIGN_OPPOSITE,
                    Layout.Alignment.ALIGN_OPPOSITE,
                ),
                extraBottomPt = 2f,
            )
            blocks += solidDividerBlock(marginX, contentWidth.toFloat(), solidLinePaint)

            activeItems.forEach { item ->
                val powerTag = if (item.formattedPower.isNotEmpty()) " (${item.formattedPower})" else ""
                val discTag = if (item.discountPercent > 0) "\n[-${item.discountPercent}%]" else ""
                val itemLabel = "${item.name}$powerTag$discTag"
                val qtyLabel = if (item.unitMode == UnitMode.PATA) {
                    "${item.quantity} পাতা\n(${item.effectivePieceCount}p)"
                } else {
                    "${item.quantity} পিস"
                }
                val rateLabel = BillingCalculator.formatCurrency(item.sellingPriceCents)
                val amtLabel = BillingCalculator.formatCurrency(item.lineTotalCents)

                blocks += fourColumnRowBlock(
                    marginX = marginX,
                    colWidths = intArrayOf(itemColW, qtyColW, rateColW, amtColW),
                    texts = arrayOf(itemLabel, qtyLabel, rateLabel, amtLabel),
                    paints = arrayOf(bodyPaint, smallMutedPaint, monoPaint, monoBoldPaint),
                    alignments = arrayOf(
                        Layout.Alignment.ALIGN_NORMAL,
                        Layout.Alignment.ALIGN_CENTER,
                        Layout.Alignment.ALIGN_OPPOSITE,
                        Layout.Alignment.ALIGN_OPPOSITE,
                    ),
                    extraBottomPt = 3f,
                )
            }
        } else {
            // 58mm compact 2-line-per-item layout so long names never clip
            val leftColW = (contentWidth * 0.65f).roundToInt()
            val rightColW = contentWidth - leftColW
            val headerLeft = if (language == AppLanguage.BN) "ওষুধ ও পরিমাণ" else "Item / Qty"
            val headerRight = if (language == AppLanguage.BN) "মোট" else "Amount"
            blocks += twoColumnRowBlock(
                marginX = marginX,
                leftWidth = leftColW,
                rightWidth = rightColW,
                leftText = headerLeft,
                rightText = headerRight,
                leftPaint = bodyBoldPaint,
                rightPaint = bodyBoldPaint,
                extraBottomPt = 2f,
            )
            blocks += solidDividerBlock(marginX, contentWidth.toFloat(), solidLinePaint)

            activeItems.forEach { item ->
                val powerTag = if (item.formattedPower.isNotEmpty()) " (${item.formattedPower})" else ""
                val unitText = if (item.unitMode == UnitMode.PATA) {
                    "${item.quantity} Pata (${item.effectivePieceCount}p)"
                } else {
                    "${item.quantity} pcs"
                }
                val discText = if (item.discountPercent > 0) " [-${item.discountPercent}%]" else ""
                val subLine = "$unitText × ${BillingCalculator.formatCurrency(item.sellingPriceCents)}$discText"

                blocks += staticTextBlock(
                    text = "${item.name}$powerTag",
                    paint = bodyBoldPaint,
                    leftX = marginX,
                    widthPx = contentWidth,
                    alignment = Layout.Alignment.ALIGN_NORMAL,
                    extraBottomPt = 0.5f,
                )
                blocks += twoColumnRowBlock(
                    marginX = marginX,
                    leftWidth = leftColW,
                    rightWidth = rightColW,
                    leftText = subLine,
                    rightText = BillingCalculator.formatCurrency(item.lineTotalCents),
                    leftPaint = smallMutedPaint,
                    rightPaint = monoBoldPaint,
                    extraBottomPt = 2.5f,
                )
            }
        }

        blocks += dashedDividerBlock(marginX, contentWidth.toFloat(), dividerPaint)

        // 5. Payment Summary Block
        val sumLabelW = (contentWidth * 0.52f).roundToInt()
        val sumValueW = contentWidth - sumLabelW

        val subtotalLabel = if (language == AppLanguage.BN) "উপমোট (Subtotal)" else "Subtotal"
        val discountLabel = if (language == AppLanguage.BN) "মোট ছাড় (Discount)" else "Discount"
        val netTotalLabel = if (language == AppLanguage.BN) "মোট বিল (Net Total)" else "NET TOTAL"
        val paidLabel = if (language == AppLanguage.BN) "নগদ জমা (Paid)" else "Paid"
        val dueLabel = if (language == AppLanguage.BN) "বাকি (Due)" else "Due Balance"
        val returnLabel = if (language == AppLanguage.BN) "ফেরত (Change)" else "Change Return"

        blocks += twoColumnRowBlock(
            marginX, sumLabelW, sumValueW,
            subtotalLabel, BillingCalculator.formatCurrency(payload.subtotalCents),
            bodyPaint, monoPaint, 1.5f,
        )
        if (payload.discountCents > 0L) {
            blocks += twoColumnRowBlock(
                marginX, sumLabelW, sumValueW,
                discountLabel, "-${BillingCalculator.formatCurrency(payload.discountCents)}",
                bodyPaint, monoPaint, 1.5f,
            )
        }
        blocks += solidDividerBlock(marginX, contentWidth.toFloat(), solidLinePaint)
        blocks += twoColumnRowBlock(
            marginX, sumLabelW, sumValueW,
            netTotalLabel, BillingCalculator.formatCurrency(payload.totalCents),
            grandTotalPaint, grandTotalValuePaint, 2.5f,
        )
        blocks += twoColumnRowBlock(
            marginX, sumLabelW, sumValueW,
            paidLabel, BillingCalculator.formatCurrency(payload.paidCents),
            bodyBoldPaint, monoBoldPaint, 1.5f,
        )
        if (payload.dueCents > 0L) {
            blocks += twoColumnRowBlock(
                marginX, sumLabelW, sumValueW,
                dueLabel, BillingCalculator.formatCurrency(payload.dueCents),
                bodyBoldPaint, monoBoldPaint, 1.5f,
            )
        }
        if (payload.returnCents > 0L) {
            blocks += twoColumnRowBlock(
                marginX, sumLabelW, sumValueW,
                returnLabel, BillingCalculator.formatCurrency(payload.returnCents),
                bodyBoldPaint, monoBoldPaint, 1.5f,
            )
        }

        blocks += dashedDividerBlock(marginX, contentWidth.toFloat(), dividerPaint)

        // 6. Footer Note
        val footerText = if (language == AppLanguage.BN) {
            "ধন্যবাদ, সুস্থ থাকুন • সোনালী মেডিকেল"
        } else {
            "Thank you! Get well soon • Sonali Medical"
        }
        blocks += staticTextBlock(
            text = footerText,
            paint = smallMutedPaint,
            leftX = marginX,
            widthPx = contentWidth,
            alignment = Layout.Alignment.ALIGN_CENTER,
            extraBottomPt = 2f,
        )

        return blocks
    }

    private fun createTextPaint(
        textSize: Float,
        bold: Boolean,
        color: Int,
        monospace: Boolean,
    ): TextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        this.textSize = textSize
        this.color = color
        this.typeface = Typeface.create(
            if (monospace) Typeface.MONOSPACE else Typeface.SANS_SERIF,
            if (bold) Typeface.BOLD else Typeface.NORMAL,
        )
    }

    private fun buildLayout(
        text: String,
        paint: TextPaint,
        widthPx: Int,
        alignment: Layout.Alignment,
    ): StaticLayout {
        return StaticLayout.Builder
            .obtain(text, 0, text.length, paint, widthPx.coerceAtLeast(1))
            .setAlignment(alignment)
            .setIncludePad(false)
            .setLineSpacing(0f, 1.12f)
            .build()
    }

    private fun staticTextBlock(
        text: String,
        paint: TextPaint,
        leftX: Float,
        widthPx: Int,
        alignment: Layout.Alignment,
        extraBottomPt: Float,
    ): ThermalReceiptBlock {
        val layout = buildLayout(text, paint, widthPx, alignment)
        return ThermalReceiptBlock(
            heightPt = layout.height + extraBottomPt,
        ) { canvas, topY ->
            canvas.save()
            canvas.translate(leftX, topY)
            layout.draw(canvas)
            canvas.restore()
        }
    }

    private fun twoColumnRowBlock(
        marginX: Float,
        leftWidth: Int,
        rightWidth: Int,
        leftText: String,
        rightText: String,
        leftPaint: TextPaint,
        rightPaint: TextPaint,
        extraBottomPt: Float,
    ): ThermalReceiptBlock {
        val leftLayout = buildLayout(leftText, leftPaint, leftWidth, Layout.Alignment.ALIGN_NORMAL)
        val rightLayout = buildLayout(rightText, rightPaint, rightWidth, Layout.Alignment.ALIGN_OPPOSITE)
        val height = max(leftLayout.height, rightLayout.height) + extraBottomPt
        return ThermalReceiptBlock(heightPt = height) { canvas, topY ->
            canvas.save()
            canvas.translate(marginX, topY)
            leftLayout.draw(canvas)
            canvas.translate(leftWidth.toFloat(), 0f)
            rightLayout.draw(canvas)
            canvas.restore()
        }
    }

    private fun fourColumnRowBlock(
        marginX: Float,
        colWidths: IntArray,
        texts: Array<String>,
        paints: Array<TextPaint>,
        alignments: Array<Layout.Alignment>,
        extraBottomPt: Float,
    ): ThermalReceiptBlock {
        val layouts = Array(4) { i ->
            buildLayout(texts[i], paints[i], colWidths[i], alignments[i])
        }
        val maxH = layouts.maxOf { it.height }
        return ThermalReceiptBlock(heightPt = maxH + extraBottomPt) { canvas, topY ->
            var x = marginX
            for (i in 0 until 4) {
                canvas.save()
                canvas.translate(x, topY)
                layouts[i].draw(canvas)
                canvas.restore()
                x += colWidths[i].toFloat()
            }
        }
    }

    private fun dashedDividerBlock(
        marginX: Float,
        contentWidth: Float,
        paint: Paint,
    ): ThermalReceiptBlock {
        val totalHeight = 6f
        return ThermalReceiptBlock(heightPt = totalHeight) { canvas, topY ->
            val midY = topY + (totalHeight / 2f)
            canvas.drawLine(marginX, midY, marginX + contentWidth, midY, paint)
        }
    }

    private fun solidDividerBlock(
        marginX: Float,
        contentWidth: Float,
        paint: Paint,
    ): ThermalReceiptBlock {
        val totalHeight = 4.5f
        return ThermalReceiptBlock(heightPt = totalHeight) { canvas, topY ->
            val midY = topY + (totalHeight / 2f)
            canvas.drawLine(marginX, midY, marginX + contentWidth, midY, paint)
        }
    }
}

class ThermalPdfPrintDocumentAdapter(
    private val jobName: String,
    private val payload: PrintableReceiptPayload,
    private val preferredPaperWidth: ThermalPaperWidth,
    private val language: AppLanguage,
    private val onPrintError: () -> Unit = {},
    private val sessionFactory: () -> ThermalPdfDocumentSession = { AndroidThermalPdfDocumentSession() },
) : PrintDocumentAdapter() {

    private var activePlan: ThermalReceiptLayoutPlan =
        ThermalReceiptPdfRenderer.measurePlan(payload, preferredPaperWidth, language)

    override fun onLayout(
        oldAttributes: PrintAttributes?,
        newAttributes: PrintAttributes?,
        cancellationSignal: CancellationSignal?,
        callback: LayoutResultCallback?,
        extras: Bundle?,
    ) {
        layoutDocument(
            oldAttributes = oldAttributes,
            newAttributes = newAttributes,
            cancellationSignal = cancellationSignal,
            onFinished = { info, changed -> callback?.onLayoutFinished(info, changed) },
            onCancelled = { callback?.onLayoutCancelled() },
        )
    }

    internal fun layoutDocument(
        oldAttributes: PrintAttributes?,
        newAttributes: PrintAttributes?,
        cancellationSignal: CancellationSignal?,
        onFinished: (PrintDocumentInfo, Boolean) -> Unit,
        onCancelled: () -> Unit,
    ) {
        if (cancellationSignal?.isCanceled == true) {
            onCancelled()
            return
        }

        val resolvedWidth = resolvePaperWidth(newAttributes)
        val oldWidth = oldAttributes?.mediaSize?.widthMils
        val newWidth = newAttributes?.mediaSize?.widthMils
        val widthChanged = resolvedWidth != activePlan.paperWidth || (oldWidth != null && oldWidth != newWidth)

        activePlan = ThermalReceiptPdfRenderer.measurePlan(payload, resolvedWidth, language)

        val info = PrintDocumentInfo.Builder("$jobName.pdf")
            .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
            .setPageCount(activePlan.pages.size)
            .build()

        onFinished(info, widthChanged)
    }

    override fun onWrite(
        pages: Array<out PageRange>?,
        destination: ParcelFileDescriptor?,
        cancellationSignal: CancellationSignal?,
        callback: WriteResultCallback?,
    ) {
        writeDocument(
            pages = pages,
            destination = destination,
            cancellationSignal = cancellationSignal,
            onFinished = { ranges -> callback?.onWriteFinished(ranges) },
            onCancelled = { callback?.onWriteCancelled() },
            onFailed = { error -> callback?.onWriteFailed(error) },
        )
    }

    internal fun writeDocument(
        pages: Array<out PageRange>?,
        destination: ParcelFileDescriptor?,
        cancellationSignal: CancellationSignal?,
        onFinished: (Array<PageRange>) -> Unit,
        onCancelled: () -> Unit,
        onFailed: (String) -> Unit,
    ) {
        if (destination == null) {
            onFailed("Missing output destination")
            onPrintError()
            return
        }

        try {
            sessionFactory().use { session ->
                val writtenPages = mutableListOf<PageRange>()
                for ((index, pagePlan) in activePlan.pages.withIndex()) {
                    if (cancellationSignal?.isCanceled == true) {
                        onCancelled()
                        return
                    }
                    if (isPageInRange(index, pages)) {
                        val canvas = session.startPage(
                            pagePlan.widthPt,
                            pagePlan.heightPt,
                            pagePlan.pageNumber,
                        )
                        ThermalReceiptPdfRenderer.drawPage(canvas, pagePlan)
                        session.finishPage()
                        writtenPages += PageRange(index, index)
                    }
                }

                FileOutputStream(destination.fileDescriptor).use { out ->
                    session.writeTo(out)
                    out.flush()
                }
                val resultRanges = if (writtenPages.isEmpty()) {
                    arrayOf(PageRange.ALL_PAGES)
                } else {
                    writtenPages.toTypedArray()
                }
                onFinished(resultRanges)
            }
        } catch (t: Throwable) {
            onFailed(t.message ?: "PDF generation error")
            onPrintError()
        }
    }

    private fun resolvePaperWidth(attributes: PrintAttributes?): ThermalPaperWidth {
        val widthMils = attributes?.mediaSize?.widthMils ?: return preferredPaperWidth
        return if (widthMils <= 2600) ThermalPaperWidth.MM_58 else ThermalPaperWidth.MM_80
    }

    private fun isPageInRange(pageIndex: Int, ranges: Array<out PageRange>?): Boolean {
        if (ranges.isNullOrEmpty()) return true
        return ranges.any { range ->
            range == PageRange.ALL_PAGES || (pageIndex >= range.start && pageIndex <= range.end)
        }
    }
}
