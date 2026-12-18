package dev.feiyu.faar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FaarAppearanceStyleTest {
    @Test fun curatedThemesHaveUniqueIdsAndMaterialFamilies() {
        assertEquals(12, FaarAppearance.styles.size)
        assertEquals(12, FaarAppearance.styles.map { it.id }.toSet().size)
        assertTrue(FaarAppearance.styles.map { it.family }.toSet().size >= 8)
    }

    @Test fun everyThemeExplainsItsDistinctArtTreatment() {
        val descriptions = FaarAppearance.styles.map { FaarAppearance.styleDescription(it) }
        assertTrue(descriptions.toSet().size >= 8)
        assertTrue(descriptions.all { it.isNotBlank() })
    }

    @Test fun themesUseTheEightApprovedArtDirections() {
        assertEquals(
            setOf("instrument", "paper", "terminal", "glass", "nature", "retro", "clay", "oled", "ai", "soft", "product"),
            FaarAppearance.styles.map { it.family }.toSet()
        )
    }

    @Test fun textColorsMeetWcagAaAcrossEveryCuratedTheme() {
        FaarAppearance.styles.forEach { style ->
            listOf(false, true).forEach { dark ->
                val background = FaarAppearance.backgroundFor(style, dark)
                val surface = FaarAppearance.surfaceFor(style, dark)
                val primary = if (dark) android.graphics.Color.WHITE else android.graphics.Color.BLACK
                val muted = if (dark) android.graphics.Color.rgb(180, 180, 180)
                    else android.graphics.Color.rgb(82, 82, 82)
                assertTrue("${style.id} primary/background dark=$dark",
                    FaarAppearance.contrastRatio(primary, background) >= 4.5f)
                assertTrue("${style.id} primary/surface dark=$dark",
                    FaarAppearance.contrastRatio(primary, surface) >= 4.5f)
                assertTrue("${style.id} muted/background dark=$dark",
                    FaarAppearance.contrastRatio(muted, background) >= 4.5f)
                assertTrue("${style.id} muted/surface dark=$dark",
                    FaarAppearance.contrastRatio(muted, surface) >= 4.5f)
            }
        }
    }

    @Test fun lowContrastForegroundIsCorrectedAgainstItsActualSurface() {
        val lightBackground = android.graphics.Color.WHITE
        val darkBackground = android.graphics.Color.BLACK
        val correctedOnLight = FaarAppearance.readableTextColor(
            android.graphics.Color.rgb(245, 245, 245), lightBackground
        )
        val correctedOnDark = FaarAppearance.readableTextColor(
            android.graphics.Color.rgb(8, 8, 8), darkBackground
        )
        assertTrue(FaarAppearance.contrastRatio(correctedOnLight, lightBackground) >= 4.5f)
        assertTrue(FaarAppearance.contrastRatio(correctedOnDark, darkBackground) >= 4.5f)
    }

    @Test fun instrumentThemeHasDistinctLightAndDarkBrandPalettes() {
        val style = FaarAppearance.styles.first { it.id == "swiss" }
        val lightBackground = FaarAppearance.backgroundFor(style, false)
        val darkBackground = FaarAppearance.backgroundFor(style, true)
        val lightAccent = FaarAppearance.accentFor(style, false)
        val darkAccent = FaarAppearance.accentFor(style, true)
        assertTrue(lightBackground != darkBackground)
        assertTrue(lightAccent != darkAccent)
        assertTrue(FaarAppearance.contrastRatio(lightAccent, FaarAppearance.surfaceFor(style, false)) >= 4.5f)
        assertTrue(FaarAppearance.contrastRatio(darkAccent, FaarAppearance.surfaceFor(style, true)) >= 4.5f)
    }

    @Test fun readableTextPreservesAccessibleSemanticColors() {
        val accent = android.graphics.Color.rgb(35, 82, 151)
        val surface = android.graphics.Color.rgb(252, 253, 255)
        assertEquals(accent, FaarAppearance.readableTextColor(accent, surface))
    }

    @Test fun filledControlChoosesTheHigherContrastNeutralForeground() {
        val light = android.graphics.Color.rgb(220, 230, 245)
        val dark = android.graphics.Color.rgb(20, 28, 40)
        assertTrue(FaarAppearance.contrastRatio(
            FaarAppearance.contentColorFor(light), light
        ) >= 4.5f)
        assertTrue(FaarAppearance.contrastRatio(
            FaarAppearance.contentColorFor(dark), dark
        ) >= 4.5f)
    }

}
