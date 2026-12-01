package com.example.ui.ecodesign

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class EcoVectorIconKind(
    val id: String,
    val label: String,
    val primaryColor: Color,
    val tintColor: Color,
) {
    SOLAR_GRID("solar", "Solar Grid", EcoPalette.DeepOceanBlue, EcoPalette.IceBlueTint),
    WIND_TURBINE("wind", "Wind Energy", EcoPalette.HydroCyan, EcoPalette.IceBlueTint),
    CARBON_LEAF("leaf", "Zero Carbon", EcoPalette.ForestEmerald, EcoPalette.BioMintTint),
    BATTERY_STORAGE("battery", "Grid Storage", EcoPalette.SignalMint, EcoPalette.BioMintTint),
    WATER_LOOP("water", "Water Cycle", EcoPalette.HydroCyan, EcoPalette.IceBlueTint),
    SMART_SENSOR("sensor", "Eco Telemetry", EcoPalette.CobaltAnchor, EcoPalette.IceBlueTint),
}

@Composable
fun EcoMinimalVectorIcon(
    kind: EcoVectorIconKind,
    iconSize: Dp = 32.dp,
    modifier: Modifier = Modifier,
) {
    val accent = kind.primaryColor
    val secondary = EcoPalette.SignalMint
    Canvas(
        modifier = modifier
            .size(iconSize)
            .semantics { contentDescription = kind.label }
            .testTag("eco_vector_icon_${kind.id}"),
    ) {
        val w = size.width
        val h = size.height
        val strokeWidth = (w * 0.075f).coerceIn(2f, 7f)
        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (kind) {
            EcoVectorIconKind.SOLAR_GRID -> {
                drawCircle(
                    color = secondary.copy(alpha = 0.22f),
                    radius = w * 0.22f,
                    center = Offset(w * 0.5f, h * 0.28f),
                )
                drawCircle(
                    color = secondary,
                    radius = w * 0.14f,
                    center = Offset(w * 0.5f, h * 0.28f),
                    style = stroke,
                )
                val panel = Path().apply {
                    moveTo(w * 0.22f, h * 0.54f)
                    lineTo(w * 0.78f, h * 0.54f)
                    lineTo(w * 0.88f, h * 0.82f)
                    lineTo(w * 0.12f, h * 0.82f)
                    close()
                }
                drawPath(panel, color = accent.copy(alpha = 0.10f))
                drawPath(panel, color = accent, style = stroke)
                drawLine(accent, Offset(w * 0.5f, h * 0.54f), Offset(w * 0.5f, h * 0.82f), strokeWidth)
                drawLine(accent, Offset(w * 0.18f, h * 0.68f), Offset(w * 0.82f, h * 0.68f), strokeWidth)
            }

            EcoVectorIconKind.WIND_TURBINE -> {
                val hub = Offset(w * 0.5f, h * 0.42f)
                drawLine(accent, Offset(w * 0.5f, h * 0.46f), Offset(w * 0.5f, h * 0.88f), strokeWidth)
                drawLine(accent, Offset(w * 0.34f, h * 0.88f), Offset(w * 0.66f, h * 0.88f), strokeWidth)
                drawLine(accent, hub, Offset(w * 0.5f, h * 0.12f), strokeWidth)
                drawLine(accent, hub, Offset(w * 0.22f, h * 0.62f), strokeWidth)
                drawLine(accent, hub, Offset(w * 0.78f, h * 0.62f), strokeWidth)
                drawCircle(secondary, radius = w * 0.08f, center = hub)
            }

            EcoVectorIconKind.CARBON_LEAF -> {
                val leaf = Path().apply {
                    moveTo(w * 0.22f, h * 0.78f)
                    cubicTo(w * 0.18f, h * 0.36f, w * 0.48f, h * 0.16f, w * 0.82f, h * 0.18f)
                    cubicTo(w * 0.84f, h * 0.54f, w * 0.64f, h * 0.82f, w * 0.22f, h * 0.78f)
                    close()
                }
                drawPath(leaf, color = secondary.copy(alpha = 0.16f))
                drawPath(leaf, color = accent, style = stroke)
                drawLine(accent, Offset(w * 0.18f, h * 0.84f), Offset(w * 0.64f, h * 0.36f), strokeWidth)
            }

            EcoVectorIconKind.BATTERY_STORAGE -> {
                drawRoundRect(
                    color = secondary.copy(alpha = 0.12f),
                    topLeft = Offset(w * 0.22f, h * 0.22f),
                    size = Size(w * 0.56f, h * 0.66f),
                    cornerRadius = CornerRadius(w * 0.1f, w * 0.1f),
                )
                drawRoundRect(
                    color = accent,
                    topLeft = Offset(w * 0.22f, h * 0.22f),
                    size = Size(w * 0.56f, h * 0.66f),
                    cornerRadius = CornerRadius(w * 0.1f, w * 0.1f),
                    style = stroke,
                )
                drawLine(accent, Offset(w * 0.38f, h * 0.14f), Offset(w * 0.62f, h * 0.14f), strokeWidth)
                val bolt = Path().apply {
                    moveTo(w * 0.54f, h * 0.36f)
                    lineTo(w * 0.40f, h * 0.56f)
                    lineTo(w * 0.52f, h * 0.56f)
                    lineTo(w * 0.46f, h * 0.74f)
                    lineTo(w * 0.60f, h * 0.52f)
                    lineTo(w * 0.48f, h * 0.52f)
                    close()
                }
                drawPath(bolt, color = accent)
            }

            EcoVectorIconKind.WATER_LOOP -> {
                val drop = Path().apply {
                    moveTo(w * 0.5f, h * 0.16f)
                    cubicTo(w * 0.74f, h * 0.46f, w * 0.78f, h * 0.68f, w * 0.5f, h * 0.84f)
                    cubicTo(w * 0.22f, h * 0.68f, w * 0.26f, h * 0.46f, w * 0.5f, h * 0.16f)
                    close()
                }
                drawPath(drop, color = EcoPalette.HydroCyan.copy(alpha = 0.14f))
                drawPath(drop, color = accent, style = stroke)
                drawArc(
                    color = secondary,
                    startAngle = 20f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(w * 0.34f, h * 0.48f),
                    size = Size(w * 0.32f, h * 0.22f),
                    style = stroke,
                )
            }

            EcoVectorIconKind.SMART_SENSOR -> {
                drawCircle(
                    color = secondary.copy(alpha = 0.18f),
                    radius = w * 0.16f,
                    center = Offset(w * 0.5f, h * 0.5f),
                )
                drawCircle(
                    color = secondary,
                    radius = w * 0.08f,
                    center = Offset(w * 0.5f, h * 0.5f),
                )
                drawArc(
                    color = accent,
                    startAngle = -45f,
                    sweepAngle = 90f,
                    useCenter = false,
                    topLeft = Offset(w * 0.24f, h * 0.24f),
                    size = Size(w * 0.52f, h * 0.52f),
                    style = stroke,
                )
                drawArc(
                    color = accent,
                    startAngle = 135f,
                    sweepAngle = 90f,
                    useCenter = false,
                    topLeft = Offset(w * 0.24f, h * 0.24f),
                    size = Size(w * 0.52f, h * 0.52f),
                    style = stroke,
                )
                drawArc(
                    color = EcoPalette.HydroCyan,
                    startAngle = -55f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(w * 0.12f, h * 0.12f),
                    size = Size(w * 0.76f, h * 0.76f),
                    style = stroke,
                )
                drawArc(
                    color = EcoPalette.HydroCyan,
                    startAngle = 125f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(w * 0.12f, h * 0.12f),
                    size = Size(w * 0.76f, h * 0.76f),
                    style = stroke,
                )
            }
        }
    }
}

@Composable
fun EcoEnergyMixDonutChart(modifier: Modifier = Modifier) {
    val segments = listOf(
        Triple("Solar", 0.42f, EcoPalette.ForestEmerald),
        Triple("Wind", 0.28f, EcoPalette.HydroCyan),
        Triple("Hydro", 0.18f, EcoPalette.DeepOceanBlue),
        Triple("Storage", 0.12f, EcoPalette.LeafAccent),
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(156.dp),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(
                modifier = Modifier
                    .size(144.dp)
                    .testTag("eco_chart_donut"),
            ) {
                val strokeWidth = size.minDimension * 0.18f
                val inset = strokeWidth / 2f
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                val topLeft = Offset(inset, inset)
                drawArc(
                    color = EcoPalette.HairlineBorder,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth),
                )
                var startAngle = -90f
                segments.forEach { (_, ratio, color) ->
                    val sweep = (ratio * 360f) - 4f
                    drawArc(
                        color = color,
                        startAngle = startAngle,
                        sweepAngle = sweep.coerceAtLeast(4f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                    startAngle += ratio * 360f
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "88.4%",
                    style = EcoTypography.headlineSmall.copy(
                        fontFamily = EcoMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                    ),
                    color = EcoPalette.DeepOceanBlue,
                )
                Text(
                    text = "CLEAN MIX",
                    style = EcoTypography.labelMedium.copy(fontSize = 9.sp),
                    color = EcoPalette.MutedSlate,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            segments.forEach { (label, ratio, color) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = color,
                        modifier = Modifier.size(8.dp),
                    ) {}
                    Text(
                        text = "$label ${(ratio * 100).toInt()}%",
                        style = EcoTypography.labelMedium.copy(fontSize = 10.sp),
                        color = EcoPalette.MutedSlate,
                    )
                }
            }
        }
    }
}

@Composable
fun EcoCarbonTrendAreaChart(modifier: Modifier = Modifier) {
    val points = listOf(0.18f, 0.31f, 0.44f, 0.62f, 0.77f, 0.91f)
    val years = listOf("21", "22", "23", "24", "25", "26")

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
                .padding(horizontal = 4.dp, vertical = 6.dp)
                .testTag("eco_chart_trend"),
        ) {
            val w = size.width
            val h = size.height
            val padX = w * 0.04f
            val padY = h * 0.1f
            val usableW = w - (padX * 2f)
            val usableH = h - (padY * 2f)

            val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
            listOf(0.25f, 0.55f, 0.85f).forEach { yFactor ->
                val y = padY + usableH * yFactor
                drawLine(
                    color = EcoPalette.HairlineBorder,
                    start = Offset(padX, y),
                    end = Offset(w - padX, y),
                    strokeWidth = 2f,
                    pathEffect = dash,
                )
            }

            val coords = points.mapIndexed { idx, value ->
                val x = padX + (usableW * idx / (points.size - 1).coerceAtLeast(1))
                val y = padY + usableH * (1f - value)
                Offset(x, y)
            }

            val linePath = Path().apply {
                moveTo(coords.first().x, coords.first().y)
                for (i in 0 until coords.lastIndex) {
                    val p0 = coords[i]
                    val p1 = coords[i + 1]
                    val cx = (p0.x + p1.x) / 2f
                    cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                }
            }
            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(coords.last().x, padY + usableH)
                lineTo(coords.first().x, padY + usableH)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        EcoPalette.SignalMint.copy(alpha = 0.24f),
                        EcoPalette.HydroCyan.copy(alpha = 0.03f),
                    ),
                ),
            )
            drawPath(
                path = linePath,
                color = EcoPalette.ForestEmerald,
                style = Stroke(width = (w * 0.01f).coerceIn(4f, 8f), cap = StrokeCap.Round),
            )
            coords.forEach { pt ->
                drawCircle(color = EcoPalette.PureWhite, radius = 8f, center = pt)
                drawCircle(color = EcoPalette.DeepOceanBlue, radius = 5f, center = pt)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            years.forEach { yr ->
                Text(
                    text = "'$yr",
                    style = EcoTypography.labelMedium.copy(fontSize = 10.sp),
                    color = EcoPalette.MutedSlate,
                )
            }
        }
    }
}

@Composable
fun EcoGridEfficiencyBarChart(modifier: Modifier = Modifier) {
    val groups = listOf(
        Triple("Q1", 0.54f, 0.72f),
        Triple("Q2", 0.58f, 0.81f),
        Triple("Q3", 0.61f, 0.88f),
        Triple("Q4", 0.60f, 0.94f),
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
                .testTag("eco_chart_bars"),
        ) {
            val w = size.width
            val h = size.height
            val padX = w * 0.06f
            val padTop = h * 0.10f
            val usableW = w - (padX * 2f)
            val usableH = h - padTop - (h * 0.06f)

            val targetY = padTop + usableH * (1f - 0.85f)
            drawLine(
                color = EcoPalette.ForestEmerald.copy(alpha = 0.75f),
                start = Offset(padX, targetY),
                end = Offset(w - padX, targetY),
                strokeWidth = 2.5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)),
            )

            val slotW = usableW / groups.size
            val barW = (slotW * 0.28f).coerceIn(14f, 44f)
            val gap = barW * 0.28f
            val radius = CornerRadius(barW * 0.35f, barW * 0.35f)

            groups.forEachIndexed { idx, (_, base, clean) ->
                val centerX = padX + slotW * (idx + 0.5f)
                val baseH = usableH * base
                val cleanH = usableH * clean
                val bottomY = padTop + usableH

                drawRoundRect(
                    color = EcoPalette.HairlineBorder,
                    topLeft = Offset(centerX - barW - (gap / 2f), bottomY - baseH),
                    size = Size(barW, baseH),
                    cornerRadius = radius,
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(EcoPalette.HydroCyan, EcoPalette.ForestEmerald),
                    ),
                    topLeft = Offset(centerX + (gap / 2f), bottomY - cleanH),
                    size = Size(barW, cleanH),
                    cornerRadius = radius,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            groups.forEach { (quarter, _, clean) ->
                Text(
                    text = "$quarter ${(clean * 100).toInt()}%",
                    style = EcoTypography.labelMedium.copy(fontSize = 10.sp),
                    color = EcoPalette.DeepOceanBlue,
                )
            }
        }
    }
}
