package com.example.ui.billing.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.MedicineForm
import com.example.ui.theme.LocalSonaliColors

@Composable
fun MedicineFormIcon(
    formType: MedicineForm,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    accentColor: Color = LocalSonaliColors.current.priceHighlight,
    secondaryColor: Color = Color(0xFF93C5FD),
) {
    val tag = when (formType) {
        MedicineForm.TABLET -> "form_icon_tablet"
        MedicineForm.CAPSULE -> "form_icon_capsule"
        MedicineForm.SYRUP -> "form_icon_syrup"
    }
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { this.contentDescription = contentDescription }
            .testTag(tag),
    ) {
        val w = this.size.width
        val h = this.size.height
        val stroke = (w * 0.09f).coerceAtLeast(1.8f)

        when (formType) {
            MedicineForm.TABLET -> {
                val radius = w * 0.38f
                val center = Offset(w / 2f, h / 2f)
                drawCircle(
                    color = accentColor.copy(alpha = 0.20f),
                    radius = radius,
                    center = center,
                )
                drawCircle(
                    color = accentColor,
                    radius = radius,
                    center = center,
                    style = Stroke(width = stroke),
                )
                // Scored pill groove
                val delta = radius * 0.68f
                drawLine(
                    color = accentColor,
                    start = Offset(center.x - delta, center.y + delta),
                    end = Offset(center.x + delta, center.y - delta),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
            }

            MedicineForm.CAPSULE -> {
                rotate(degrees = -38f, pivot = Offset(w / 2f, h / 2f)) {
                    val pillW = w * 0.78f
                    val pillH = h * 0.40f
                    val left = (w - pillW) / 2f
                    val top = (h - pillH) / 2f
                    val corner = CornerRadius(pillH / 2f, pillH / 2f)

                    // Left half (tinted fill)
                    drawRoundRect(
                        color = accentColor,
                        topLeft = Offset(left, top),
                        size = Size(pillW * 0.52f, pillH),
                        cornerRadius = corner,
                    )
                    // Right half (subtle secondary fill)
                    drawRoundRect(
                        color = secondaryColor.copy(alpha = 0.30f),
                        topLeft = Offset(left + pillW * 0.45f, top),
                        size = Size(pillW * 0.55f, pillH),
                        cornerRadius = corner,
                    )
                    // Full crisp capsule outline
                    drawRoundRect(
                        color = accentColor,
                        topLeft = Offset(left, top),
                        size = Size(pillW, pillH),
                        cornerRadius = corner,
                        style = Stroke(width = stroke),
                    )
                    // Center seam
                    drawLine(
                        color = accentColor,
                        start = Offset(w / 2f, top + stroke * 0.3f),
                        end = Offset(w / 2f, top + pillH - stroke * 0.3f),
                        strokeWidth = stroke * 0.85f,
                    )
                }
            }

            MedicineForm.SYRUP -> {
                // Bottle cap
                val capW = w * 0.34f
                val capH = h * 0.14f
                val capLeft = (w - capW) / 2f
                val capTop = h * 0.10f
                drawRoundRect(
                    color = secondaryColor,
                    topLeft = Offset(capLeft, capTop),
                    size = Size(capW, capH),
                    cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
                )

                // Bottle body
                val bodyW = w * 0.50f
                val bodyH = h * 0.62f
                val bodyLeft = (w - bodyW) / 2f
                val bodyTop = h * 0.28f
                drawRoundRect(
                    color = accentColor.copy(alpha = 0.24f),
                    topLeft = Offset(bodyLeft, bodyTop + bodyH * 0.38f),
                    size = Size(bodyW, bodyH * 0.62f),
                    cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                )
                val bottlePath = Path().apply {
                    moveTo(w * 0.38f, h * 0.24f)
                    lineTo(w * 0.62f, h * 0.24f)
                    lineTo(bodyLeft + bodyW, bodyTop + h * 0.10f)
                    lineTo(bodyLeft + bodyW, bodyTop + bodyH)
                    lineTo(bodyLeft, bodyTop + bodyH)
                    lineTo(bodyLeft, bodyTop + h * 0.10f)
                    close()
                }
                drawPath(
                    path = bottlePath,
                    color = accentColor,
                    style = Stroke(width = stroke),
                )
            }
        }
    }
}
