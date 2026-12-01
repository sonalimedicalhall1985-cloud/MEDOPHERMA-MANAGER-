package com.example.ui.ecodesign

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val MontserratFontFamily = FontFamily(
    Font(R.font.montserrat, FontWeight.Normal),
    Font(R.font.montserrat, FontWeight.Medium),
    Font(R.font.montserrat, FontWeight.SemiBold),
    Font(R.font.montserrat, FontWeight.Bold),
)

val InterFontFamily = FontFamily(
    Font(R.font.inter, FontWeight.Normal),
    Font(R.font.inter, FontWeight.Medium),
    Font(R.font.inter, FontWeight.SemiBold),
    Font(R.font.inter, FontWeight.Bold),
)

val EcoMonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.SemiBold),
    Font(R.font.jetbrains_mono, FontWeight.Bold),
)

val EcoTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.5).sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.25).sp,
    ),
    titleMedium = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.1.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.15.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = EcoMonoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.4.sp,
    ),
)

object EcoPalette {
    val PureWhite = Color(0xFFFFFFFF)
    val AlabasterCanvas = Color(0xFFF8FAFC)
    val MistSurface = Color(0xFFF1F5F9)
    val HairlineBorder = Color(0xFFE2E8F0)
    val SlateInk = Color(0xFF0F172A)
    val MutedSlate = Color(0xFF475569)

    val DeepOceanBlue = Color(0xFF0F3D6E)
    val CobaltAnchor = Color(0xFF1E3A8A)
    val HydroCyan = Color(0xFF0284C7)
    val SkyAccent = Color(0xFF38BDF8)
    val IceBlueTint = Color(0xFFEFF6FF)

    val ForestEmerald = Color(0xFF059669)
    val SignalMint = Color(0xFF10B981)
    val LeafAccent = Color(0xFF34D399)
    val BioMintTint = Color(0xFFECFDF5)
}

enum class EcoPaletteGroup {
    CANVAS,
    BLUE_TONES,
    GREEN_TONES,
}

@Immutable
data class EcoColorToken(
    val id: String,
    val name: String,
    val hex: String,
    val role: String,
    val contrastNote: String,
    val color: Color,
    val onColor: Color,
    val group: EcoPaletteGroup,
)

val ecoColorTokens: List<EcoColorToken> = listOf(
    EcoColorToken(
        id = "pure_white",
        name = "Pure White",
        hex = "#FFFFFF",
        role = "Primary Card Surface",
        contrastNote = "18.1:1 vs Ink",
        color = EcoPalette.PureWhite,
        onColor = EcoPalette.SlateInk,
        group = EcoPaletteGroup.CANVAS,
    ),
    EcoColorToken(
        id = "alabaster",
        name = "Alabaster Canvas",
        hex = "#F8FAFC",
        role = "Minimalist Page Canvas",
        contrastNote = "17.3:1 vs Ink",
        color = EcoPalette.AlabasterCanvas,
        onColor = EcoPalette.SlateInk,
        group = EcoPaletteGroup.CANVAS,
    ),
    EcoColorToken(
        id = "hairline",
        name = "Hairline Mist",
        hex = "#E2E8F0",
        role = "1dp Structural Gridline",
        contrastNote = "Divider Token",
        color = EcoPalette.HairlineBorder,
        onColor = EcoPalette.SlateInk,
        group = EcoPaletteGroup.CANVAS,
    ),
    EcoColorToken(
        id = "slate_ink",
        name = "Slate Ink",
        hex = "#0F172A",
        role = "Primary Headline Ink",
        contrastNote = "AAA 18.1:1",
        color = EcoPalette.SlateInk,
        onColor = EcoPalette.PureWhite,
        group = EcoPaletteGroup.CANVAS,
    ),
    EcoColorToken(
        id = "deep_ocean",
        name = "Deep Ocean Blue",
        hex = "#0F3D6E",
        role = "Primary Brand Anchor",
        contrastNote = "AAA 10.6:1",
        color = EcoPalette.DeepOceanBlue,
        onColor = EcoPalette.PureWhite,
        group = EcoPaletteGroup.BLUE_TONES,
    ),
    EcoColorToken(
        id = "cobalt_anchor",
        name = "Cobalt Trust",
        hex = "#1E3A8A",
        role = "Structural Header Accent",
        contrastNote = "AAA 10.3:1",
        color = EcoPalette.CobaltAnchor,
        onColor = EcoPalette.PureWhite,
        group = EcoPaletteGroup.BLUE_TONES,
    ),
    EcoColorToken(
        id = "hydro_cyan",
        name = "Hydro Cyan",
        hex = "#0284C7",
        role = "Primary Chart Series",
        contrastNote = "AA 4.1:1 Large",
        color = EcoPalette.HydroCyan,
        onColor = EcoPalette.PureWhite,
        group = EcoPaletteGroup.BLUE_TONES,
    ),
    EcoColorToken(
        id = "ice_blue_tint",
        name = "Ice Blue Tint",
        hex = "#EFF6FF",
        role = "Soft Metric Well",
        contrastNote = "16.5:1 vs Ink",
        color = EcoPalette.IceBlueTint,
        onColor = EcoPalette.DeepOceanBlue,
        group = EcoPaletteGroup.BLUE_TONES,
    ),
    EcoColorToken(
        id = "forest_emerald",
        name = "Forest Emerald",
        hex = "#059669",
        role = "Clean Impact Primary",
        contrastNote = "AA 3.8:1 / White",
        color = EcoPalette.ForestEmerald,
        onColor = EcoPalette.PureWhite,
        group = EcoPaletteGroup.GREEN_TONES,
    ),
    EcoColorToken(
        id = "signal_mint",
        name = "Signal Mint",
        hex = "#10B981",
        role = "Growth & Delta Series",
        contrastNote = "Chart Accent",
        color = EcoPalette.SignalMint,
        onColor = EcoPalette.PureWhite,
        group = EcoPaletteGroup.GREEN_TONES,
    ),
    EcoColorToken(
        id = "leaf_accent",
        name = "Bio Leaf",
        hex = "#34D399",
        role = "Secondary Arc Fill",
        contrastNote = "Dark Ink",
        color = EcoPalette.LeafAccent,
        onColor = EcoPalette.SlateInk,
        group = EcoPaletteGroup.GREEN_TONES,
    ),
    EcoColorToken(
        id = "bio_mint_tint",
        name = "Soft Bio Mint",
        hex = "#ECFDF5",
        role = "Eco Status Badge Well",
        contrastNote = "8.2:1 vs Emerald",
        color = EcoPalette.BioMintTint,
        onColor = EcoPalette.ForestEmerald,
        group = EcoPaletteGroup.GREEN_TONES,
    ),
)

@Immutable
data class EcoTypeSpec(
    val id: String,
    val role: String,
    val fontLabel: String,
    val metricsLabel: String,
    val sampleText: String,
    val style: TextStyle,
)

val ecoTypeScaleSpecs: List<EcoTypeSpec> = listOf(
    EcoTypeSpec(
        id = "display",
        role = "Display Title",
        fontLabel = "Montserrat Bold",
        metricsLabel = "28sp • LH 34 • -0.5ls",
        sampleText = "Clean Grid Transition 2030",
        style = EcoTypography.displaySmall,
    ),
    EcoTypeSpec(
        id = "section",
        role = "Section Heading",
        fontLabel = "Montserrat SemiBold",
        metricsLabel = "20sp • LH 26 • -0.25ls",
        sampleText = "Renewable Capacity & Carbon Offset",
        style = EcoTypography.headlineSmall,
    ),
    EcoTypeSpec(
        id = "card",
        role = "Card Title",
        fontLabel = "Montserrat SemiBold",
        metricsLabel = "16sp • LH 22 • 0.0ls",
        sampleText = "Solar + Wind Microgrid Share",
        style = EcoTypography.titleMedium,
    ),
    EcoTypeSpec(
        id = "body",
        role = "Editorial Body",
        fontLabel = "Inter Regular",
        metricsLabel = "14sp • LH 21 • +0.1ls",
        sampleText = "Minimalist gridlines and clean vector geometry keep complex climate telemetry legible at every density.",
        style = EcoTypography.bodyMedium,
    ),
    EcoTypeSpec(
        id = "caption",
        role = "Annotation",
        fontLabel = "Inter Medium",
        metricsLabel = "12sp • LH 17 • +0.15ls",
        sampleText = "Baseline benchmark measured across 12-column responsive poster grid",
        style = EcoTypography.bodySmall,
    ),
    EcoTypeSpec(
        id = "mono",
        role = "Tabular Metric",
        fontLabel = "JetBrains Mono SemiBold",
        metricsLabel = "11sp..24sp • Tabular",
        sampleText = "88.4% CLEAN  •  -42.6 tCO2e  •  #059669",
        style = EcoTypography.labelMedium,
    ),
)

enum class EcoLayoutPreviewMode {
    MOBILE_SINGLE,
    TABLET_SPLIT,
    BLUEPRINT_GRID,
}

fun buildEcoInfographicSvg(): String = """
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1200 1600" width="1200" height="1600">
  <defs>
    <linearGradient id="ecoHeroGrad" x1="0" y1="0" x2="1" y2="1">
      <stop offset="0%" stop-color="#0F3D6E"/>
      <stop offset="100%" stop-color="#059669"/>
    </linearGradient>
    <linearGradient id="ecoAreaGrad" x1="0" y1="0" x2="0" y2="1">
      <stop offset="0%" stop-color="#10B981" stop-opacity="0.28"/>
      <stop offset="100%" stop-color="#0284C7" stop-opacity="0.02"/>
    </linearGradient>
  </defs>
  <rect width="1200" height="1600" fill="#F8FAFC"/>
  <rect x="64" y="64" width="1072" height="220" rx="24" fill="url(#ecoHeroGrad)"/>
  <text x="104" y="148" fill="#FFFFFF" font-family="Montserrat, sans-serif" font-size="42" font-weight="700">SUSTAINABLE TECH INFOGRAPHIC</text>
  <text x="104" y="198" fill="#EFF6FF" font-family="Inter, sans-serif" font-size="22">8px Modular Vector Grid • Deep Ocean Blue (#0F3D6E) &amp; Emerald (#059669)</text>

  <!-- 3-Up KPI Vector Row -->
  <rect x="64" y="316" width="340" height="148" rx="18" fill="#FFFFFF" stroke="#E2E8F0" stroke-width="2"/>
  <rect x="430" y="316" width="340" height="148" rx="18" fill="#FFFFFF" stroke="#E2E8F0" stroke-width="2"/>
  <rect x="796" y="316" width="340" height="148" rx="18" fill="#FFFFFF" stroke="#E2E8F0" stroke-width="2"/>
  <text x="96" y="376" fill="#0F3D6E" font-family="JetBrains Mono, monospace" font-size="38" font-weight="700">88.4%</text>
  <text x="96" y="416" fill="#475569" font-family="Inter, sans-serif" font-size="18">Renewable Energy Mix</text>
  <text x="462" y="376" fill="#059669" font-family="JetBrains Mono, monospace" font-size="38" font-weight="700">-42.6%</text>
  <text x="462" y="416" fill="#475569" font-family="Inter, sans-serif" font-size="18">Net Carbon Intensity</text>
  <text x="828" y="376" fill="#0284C7" font-family="JetBrains Mono, monospace" font-size="38" font-weight="700">94.2%</text>
  <text x="828" y="416" fill="#475569" font-family="Inter, sans-serif" font-size="18">Smart Grid Efficiency</text>

  <!-- 2-Column Scalable Vector Charts -->
  <rect x="64" y="496" width="520" height="440" rx="20" fill="#FFFFFF" stroke="#E2E8F0" stroke-width="2"/>
  <circle cx="324" cy="726" r="120" fill="none" stroke="#E2E8F0" stroke-width="34"/>
  <circle cx="324" cy="726" r="120" fill="none" stroke="#059669" stroke-width="34" stroke-dasharray="316 440" transform="rotate(-90 324 726)"/>
  <circle cx="324" cy="726" r="120" fill="none" stroke="#0284C7" stroke-width="34" stroke-dasharray="210 546" transform="rotate(62 324 726)"/>

  <rect x="616" y="496" width="520" height="440" rx="20" fill="#FFFFFF" stroke="#E2E8F0" stroke-width="2"/>
  <path d="M664 844 C760 800, 820 710, 900 680 C970 652, 1020 590, 1088 576 L1088 864 L664 864 Z" fill="url(#ecoAreaGrad)"/>
  <path d="M664 844 C760 800, 820 710, 900 680 C970 652, 1020 590, 1088 576" fill="none" stroke="#059669" stroke-width="5" stroke-linecap="round"/>

  <!-- Efficiency Grouped Bar Chart Region -->
  <rect x="64" y="968" width="1072" height="540" rx="20" fill="#FFFFFF" stroke="#E2E8F0" stroke-width="2"/>
  <line x1="120" y1="1120" x2="1080" y2="1120" stroke="#059669" stroke-width="2" stroke-dasharray="8 8"/>
  <rect x="180" y="1230" width="54" height="190" rx="10" fill="#94A3B8"/>
  <rect x="248" y="1140" width="54" height="280" rx="10" fill="#0284C7"/>
  <rect x="420" y="1200" width="54" height="220" rx="10" fill="#94A3B8"/>
  <rect x="488" y="1095" width="54" height="325" rx="10" fill="#059669"/>
  <rect x="660" y="1180" width="54" height="240" rx="10" fill="#94A3B8"/>
  <rect x="728" y="1065" width="54" height="355" rx="10" fill="#10B981"/>
</svg>
""".trimIndent()
