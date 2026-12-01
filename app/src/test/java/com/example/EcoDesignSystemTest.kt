package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.PharmacyDatabase
import com.example.data.preferences.AppPreferencesRepository
import com.example.ui.ecodesign.EcoPalette
import com.example.ui.ecodesign.buildEcoInfographicSvg
import com.example.ui.ecodesign.ecoColorTokens
import com.example.ui.ecodesign.ecoTypeScaleSpecs
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class EcoDesignSystemTest {

    private val composeRule = createAndroidComposeRule<MainActivity>()

    private val resetRule = object : ExternalResource() {
        override fun before() {
            val context = ApplicationProvider.getApplicationContext<Context>()
            PharmacyDatabase.resetInstanceForTests()
            context.deleteDatabase("sonali_medical_encrypted_pos.db")
            runBlocking {
                AppPreferencesRepository(context).resetForTests()
            }
        }

        override fun after() {
            PharmacyDatabase.resetInstanceForTests()
        }
    }

    @get:Rule
    val ruleChain: RuleChain = RuleChain.outerRule(resetRule).around(composeRule)

    @Test
    fun ecoDesignSystem_tokensSvgAndNavigationFromSettingsWorkCleanly() {
        assertTrue(ecoTypeScaleSpecs.any { it.fontLabel.contains("Montserrat") })
        assertTrue(ecoTypeScaleSpecs.any { it.fontLabel.contains("Inter") })
        assertTrue(ecoTypeScaleSpecs.any { it.fontLabel.contains("JetBrains Mono") })
        assertTrue(ecoColorTokens.any { it.hex == "#0F3D6E" })
        assertTrue(ecoColorTokens.any { it.hex == "#059669" })
        val svg = buildEcoInfographicSvg()
        assertTrue(svg.contains("<svg"))
        assertTrue(svg.contains("Montserrat"))

        composeRule.waitUntil(timeoutMillis = 8000) {
            composeRule.onAllNodes(hasTestTag("home_screen")).fetchSemanticsNodes().isNotEmpty()
        }

        // Open Settings tab and navigate to Sustainable Tech Design System
        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.onNodeWithTag("open_eco_design_system_btn").performScrollTo().performClick()

        composeRule.onNodeWithTag("eco_design_system_screen").assertIsDisplayed()
        composeRule.onNodeWithText("Minimalist Infographic Kit").assertIsDisplayed()

        // Switch to Vector Wireframe layout mode and verify wireframe renders
        composeRule.onNodeWithTag("eco_layout_mode_blueprint_grid").performClick()
        composeRule.onNodeWithTag("eco_blueprint_wireframe").assertIsDisplayed()

        // Scroll to Typography, Palette, Icons, and 3 Scalable Charts
        composeRule.onNodeWithTag("eco_design_system_list").performScrollToNode(hasTestTag("eco_typography_card"))
        composeRule.onNodeWithTag("eco_typography_card").assertIsDisplayed()

        composeRule.onNodeWithTag("eco_design_system_list").performScrollToNode(hasTestTag("eco_palette_card"))
        composeRule.onNodeWithTag("eco_swatch_deep_ocean").assertIsDisplayed()

        composeRule.onNodeWithTag("eco_design_system_list").performScrollToNode(hasTestTag("eco_icons_card"))
        composeRule.onNodeWithTag("eco_icon_scale_52dp").performClick()
        composeRule.onNodeWithTag("eco_vector_icon_solar").assertIsDisplayed()

        composeRule.onNodeWithTag("eco_design_system_list").performScrollToNode(hasTestTag("eco_charts_card"))
        composeRule.onNodeWithTag("eco_chart_donut").assertIsDisplayed()
        composeRule.onNodeWithTag("eco_chart_trend").assertIsDisplayed()
        composeRule.onNodeWithTag("eco_chart_bars").assertIsDisplayed()

        // Navigate back to Settings cleanly
        composeRule.onNodeWithTag("eco_design_system_list").performScrollToNode(hasTestTag("eco_view_svg_btn"))
        composeRule.onNodeWithTag("eco_view_svg_btn").performClick()
        composeRule.onNodeWithText("Scalable Vector SVG Layout").assertIsDisplayed()
        composeRule.onNodeWithText("Copy SVG").performClick()

        composeRule.onNodeWithTag("eco_back_button").performClick()
        composeRule.onNodeWithTag("settings_tab_screen").assertIsDisplayed()
    }
}
