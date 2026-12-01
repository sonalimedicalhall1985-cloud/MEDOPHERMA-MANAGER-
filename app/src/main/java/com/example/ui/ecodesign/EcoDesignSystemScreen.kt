package com.example.ui.ecodesign

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun EcoDesignSystemScreen(
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    var previewMode by remember { mutableStateOf(EcoLayoutPreviewMode.MOBILE_SINGLE) }
    var iconPreviewSize by remember { mutableStateOf(36.dp) }
    var showSvgDialog by remember { mutableStateOf(false) }

    val svgBlueprint = remember { buildEcoInfographicSvg() }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(EcoPalette.AlabasterCanvas)
            .testTag("eco_design_system_screen"),
    ) {
        val wideLayout = maxWidth >= 600.dp || previewMode == EcoLayoutPreviewMode.TABLET_SPLIT

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("eco_design_system_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "eco_hero_header") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = EcoPalette.PureWhite,
                    border = BorderStroke(1.dp, EcoPalette.HairlineBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                IconButton(
                                    onClick = onBack,
                                    modifier = Modifier
                                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                        .testTag("eco_back_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back",
                                        tint = EcoPalette.DeepOceanBlue,
                                    )
                                }
                                Column {
                                    Text(
                                        text = "SUSTAINABLE TECH SYSTEM",
                                        style = EcoTypography.labelMedium,
                                        color = EcoPalette.ForestEmerald,
                                    )
                                    Text(
                                        text = "Minimalist Infographic Kit",
                                        style = EcoTypography.headlineSmall,
                                        color = EcoPalette.SlateInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = { showSvgDialog = true },
                                border = BorderStroke(1.dp, EcoPalette.HairlineBorder),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("eco_view_svg_btn"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Code,
                                    contentDescription = "View SVG",
                                    tint = EcoPalette.DeepOceanBlue,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "SVG Spec",
                                    style = EcoTypography.labelMedium,
                                    color = EcoPalette.DeepOceanBlue,
                                )
                            }
                        }

                        // Minimalist Blue-Green Banner Sample
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            EcoPalette.DeepOceanBlue,
                                            EcoPalette.HydroCyan,
                                            EcoPalette.ForestEmerald,
                                        ),
                                    ),
                                )
                                .padding(16.dp),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Clean Grid Transition 2030",
                                    style = EcoTypography.displaySmall.copy(fontSize = 22.sp, lineHeight = 28.sp),
                                    color = EcoPalette.PureWhite,
                                )
                                Text(
                                    text = "Montserrat + Inter + JetBrains Mono • 8dp Vector Grid • Blue & Emerald Tokens",
                                    style = EcoTypography.bodySmall,
                                    color = EcoPalette.IceBlueTint,
                                )
                            }
                        }

                        // Layout Mode Switcher
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(
                                EcoLayoutPreviewMode.MOBILE_SINGLE to "1-Col Minimal",
                                EcoLayoutPreviewMode.TABLET_SPLIT to "2-Col Bento",
                                EcoLayoutPreviewMode.BLUEPRINT_GRID to "Vector Wireframe",
                            ).forEach { (mode, label) ->
                                EcoChoiceChip(
                                    label = label,
                                    selected = previewMode == mode,
                                    onClick = { previewMode = mode },
                                    testTag = "eco_layout_mode_${mode.name.lowercase()}",
                                )
                            }
                        }
                    }
                }
            }

            if (previewMode == EcoLayoutPreviewMode.BLUEPRINT_GRID) {
                item(key = "eco_vector_blueprint") {
                    HairlineSectionCard(
                        title = "Vector Layout Structure (1200×1600)",
                        subtitle = "8dp modular baseline • Proportional Canvas wireframe",
                    ) {
                        EcoVectorBlueprintWireframe()
                    }
                }
            }

            // Typography Hierarchy Card
            item(key = "eco_typography_section") {
                HairlineSectionCard(
                    title = "Typography Hierarchy",
                    subtitle = "Montserrat headings • Inter editorial body • JetBrains Mono KPIs",
                    modifier = Modifier.testTag("eco_typography_card"),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ecoTypeScaleSpecs.forEach { spec ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = EcoPalette.AlabasterCanvas,
                                border = BorderStroke(1.dp, EcoPalette.HairlineBorder),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "${spec.role} • ${spec.fontLabel}",
                                            style = EcoTypography.labelMedium,
                                            color = EcoPalette.DeepOceanBlue,
                                        )
                                        Text(
                                            text = spec.metricsLabel,
                                            style = EcoTypography.labelMedium.copy(fontSize = 10.sp),
                                            color = EcoPalette.MutedSlate,
                                        )
                                    }
                                    Text(
                                        text = spec.sampleText,
                                        style = spec.style,
                                        color = EcoPalette.SlateInk,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Blue & Green Color Palette
            item(key = "eco_palette_section") {
                HairlineSectionCard(
                    title = "Blue & Green Palette Tokens",
                    subtitle = "Tap any swatch to copy its hex code",
                    modifier = Modifier.testTag("eco_palette_card"),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        listOf(
                            EcoPaletteGroup.BLUE_TONES to "Ocean & Hydro Blues",
                            EcoPaletteGroup.GREEN_TONES to "Emerald & Bio Greens",
                            EcoPaletteGroup.CANVAS to "Crisp Light Slate Neutrals",
                        ).forEach { (group, groupTitle) ->
                            val groupTokens = remember(group) { ecoColorTokens.filter { it.group == group } }
                            Text(
                                text = groupTitle,
                                style = EcoTypography.titleMedium.copy(fontSize = 14.sp),
                                color = EcoPalette.SlateInk,
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                groupTokens.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        pair.forEach { token ->
                                            EcoPaletteSwatchCard(
                                                token = token,
                                                onClick = {
                                                    clipboardManager.setText(AnnotatedString(token.hex))
                                                    onShowMessage("Copied ${token.name} (${token.hex})")
                                                },
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                        if (pair.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Minimal Vector Iconography
            item(key = "eco_icons_section") {
                HairlineSectionCard(
                    title = "Minimal Vector Iconography",
                    subtitle = "Resolution-independent geometry across every density",
                    modifier = Modifier.testTag("eco_icons_card"),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Scale:",
                                style = EcoTypography.labelMedium,
                                color = EcoPalette.MutedSlate,
                            )
                            listOf(24.dp to "24dp", 36.dp to "36dp", 52.dp to "52dp").forEach { (sz, label) ->
                                EcoChoiceChip(
                                    label = label,
                                    selected = iconPreviewSize == sz,
                                    onClick = { iconPreviewSize = sz },
                                    testTag = "eco_icon_scale_${label}",
                                )
                            }
                        }

                        EcoVectorIconKind.entries.chunked(3).forEach { rowIcons ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                rowIcons.forEach { kind ->
                                    EcoIconShowcaseTile(
                                        kind = kind,
                                        iconSize = iconPreviewSize,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3 Scalable Vector Data Chart Layouts
            item(key = "eco_charts_section") {
                HairlineSectionCard(
                    title = "Scalable Vector Data Charts",
                    subtitle = "Pure relative Canvas geometry — crisp on phones, tablets & print",
                    modifier = Modifier.testTag("eco_charts_card"),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (wideLayout) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                EcoChartContainer(
                                    title = "1. Clean Energy Mix",
                                    metricTag = "DONUT VECTOR",
                                    modifier = Modifier.weight(1f),
                                ) { EcoEnergyMixDonutChart() }

                                EcoChartContainer(
                                    title = "2. Carbon Offset Trend",
                                    metricTag = "BEZIER AREA",
                                    modifier = Modifier.weight(1f),
                                ) { EcoCarbonTrendAreaChart() }
                            }
                        } else {
                            EcoChartContainer(
                                title = "1. Clean Energy Mix",
                                metricTag = "DONUT VECTOR",
                            ) { EcoEnergyMixDonutChart() }

                            EcoChartContainer(
                                title = "2. Carbon Offset Trend",
                                metricTag = "BEZIER AREA",
                            ) { EcoCarbonTrendAreaChart() }
                        }

                        EcoChartContainer(
                            title = "3. Grid Efficiency Benchmark",
                            metricTag = "GROUPED BAR",
                        ) { EcoGridEfficiencyBarChart() }
                    }
                }
            }
        }
    }

    if (showSvgDialog) {
        AlertDialog(
            onDismissRequest = { showSvgDialog = false },
            containerColor = EcoPalette.PureWhite,
            title = {
                Text(
                    text = "Scalable Vector SVG Layout",
                    style = EcoTypography.headlineSmall,
                    color = EcoPalette.SlateInk,
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = svgBlueprint,
                        style = EcoTypography.labelMedium.copy(fontSize = 10.sp),
                        color = EcoPalette.DeepOceanBlue,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "sustainable-tech-infographic.svg")
                            putExtra(Intent.EXTRA_TEXT, svgBlueprint)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share SVG Blueprint"))
                        showSvgDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EcoPalette.DeepOceanBlue),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share SVG")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(svgBlueprint))
                        onShowMessage("SVG blueprint copied to clipboard")
                        showSvgDialog = false
                    },
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Copy SVG")
                }
            },
        )
    }
}

@Composable
private fun HairlineSectionCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = EcoPalette.PureWhite,
        border = BorderStroke(1.dp, EcoPalette.HairlineBorder),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = EcoTypography.headlineSmall.copy(fontSize = 18.sp),
                    color = EcoPalette.SlateInk,
                )
                Text(
                    text = subtitle,
                    style = EcoTypography.bodySmall,
                    color = EcoPalette.MutedSlate,
                )
            }
            content()
        }
    }
}

@Composable
private fun EcoChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) EcoPalette.IceBlueTint else EcoPalette.PureWhite,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) EcoPalette.DeepOceanBlue else EcoPalette.HairlineBorder,
        ),
        modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Text(
                text = label,
                style = EcoTypography.bodySmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (selected) EcoPalette.DeepOceanBlue else EcoPalette.MutedSlate,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun EcoPaletteSwatchCard(
    token: EcoColorToken,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = EcoPalette.AlabasterCanvas,
        border = BorderStroke(1.dp, EcoPalette.HairlineBorder),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("eco_swatch_${token.id}"),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = token.color,
                border = BorderStroke(1.dp, EcoPalette.HairlineBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    contentAlignment = Alignment.BottomStart,
                ) {
                    Text(
                        text = token.hex,
                        style = EcoTypography.labelMedium.copy(fontSize = 10.sp),
                        color = token.onColor,
                    )
                }
            }
            Text(
                text = token.name,
                style = EcoTypography.titleMedium.copy(fontSize = 13.sp),
                color = EcoPalette.SlateInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${token.role} • ${token.contrastNote}",
                style = EcoTypography.bodySmall.copy(fontSize = 11.sp),
                color = EcoPalette.MutedSlate,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun EcoIconShowcaseTile(
    kind: EcoVectorIconKind,
    iconSize: Dp,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = EcoPalette.PureWhite,
        border = BorderStroke(1.dp, EcoPalette.HairlineBorder),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = kind.tintColor,
                modifier = Modifier.size(iconSize + 20.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    EcoMinimalVectorIcon(kind = kind, iconSize = iconSize)
                }
            }
            Text(
                text = kind.label,
                style = EcoTypography.bodySmall.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
                color = EcoPalette.SlateInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun EcoChartContainer(
    title: String,
    metricTag: String,
    modifier: Modifier = Modifier,
    chartContent: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = EcoPalette.AlabasterCanvas,
        border = BorderStroke(1.dp, EcoPalette.HairlineBorder),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = EcoTypography.titleMedium.copy(fontSize = 14.sp),
                    color = EcoPalette.SlateInk,
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = EcoPalette.BioMintTint,
                ) {
                    Text(
                        text = metricTag,
                        style = EcoTypography.labelMedium.copy(fontSize = 9.sp),
                        color = EcoPalette.ForestEmerald,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
            chartContent()
        }
    }
}

@Composable
private fun EcoVectorBlueprintWireframe() {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .testTag("eco_blueprint_wireframe"),
    ) {
        val w = size.width
        val h = size.height
        val pad = w * 0.04f
        val innerW = w - pad * 2f

        // 12-column guide bars
        val colW = innerW / 12f
        for (i in 0 until 12) {
            drawRect(
                color = EcoPalette.IceBlueTint,
                topLeft = Offset(pad + i * colW + 2f, pad),
                size = Size(colW - 4f, h - pad * 2f),
            )
        }
        // Hero region
        drawRoundRect(
            color = EcoPalette.DeepOceanBlue.copy(alpha = 0.22f),
            topLeft = Offset(pad, pad),
            size = Size(innerW, h * 0.22f),
            cornerRadius = CornerRadius(12f, 12f),
        )
        drawRoundRect(
            color = EcoPalette.DeepOceanBlue,
            topLeft = Offset(pad, pad),
            size = Size(innerW, h * 0.22f),
            cornerRadius = CornerRadius(12f, 12f),
            style = Stroke(width = 2f),
        )
        // 3-up KPI placeholders
        val kpiTop = pad + h * 0.27f
        val kpiW = (innerW - 16f) / 3f
        for (i in 0..2) {
            drawRoundRect(
                color = EcoPalette.ForestEmerald,
                topLeft = Offset(pad + i * (kpiW + 8f), kpiTop),
                size = Size(kpiW, h * 0.16f),
                cornerRadius = CornerRadius(10f, 10f),
                style = Stroke(width = 2f),
            )
        }
        // 2-up Chart placeholders
        val chartTop = pad + h * 0.48f
        val halfW = (innerW - 8f) / 2f
        for (i in 0..1) {
            drawRoundRect(
                color = EcoPalette.HydroCyan,
                topLeft = Offset(pad + i * (halfW + 8f), chartTop),
                size = Size(halfW, h * 0.42f),
                cornerRadius = CornerRadius(10f, 10f),
                style = Stroke(width = 2f),
            )
        }
    }
}
