package dev.feiyu.faar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import android.graphics.drawable.ColorDrawable
import android.widget.TextView

@RunWith(RobolectricTestRunner::class)
class FaarAppearanceStyleTest {
    @Test fun freshInstallDefaultsToBuild18SwissAppearanceAndSystemMode() {
        val context = RuntimeEnvironment.getApplication()
        val preferences = context.getSharedPreferences("faar_settings", android.content.Context.MODE_PRIVATE)
        val original = preferences.all
        preferences.edit().clear().commit()
        try {
            val systemDark = (context.resources.configuration.uiMode and
                android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
                android.content.res.Configuration.UI_MODE_NIGHT_YES
            assertEquals("swiss", FaarAppearance.selectedStyle(context).id)
            assertEquals("system", preferences.getString("appearance", "system"))
            assertEquals(
                FaarAppearance.backgroundFor(FaarAppearance.styles.first(), systemDark),
                FaarAppearance.resolve(context).background
            )
        } finally {
            preferences.edit().clear().commit()
            original.forEach { (key, value) ->
                @Suppress("UNCHECKED_CAST")
                when (value) {
                    is String -> preferences.edit().putString(key, value).apply()
                    is Boolean -> preferences.edit().putBoolean(key, value).apply()
                    is Int -> preferences.edit().putInt(key, value).apply()
                    is Long -> preferences.edit().putLong(key, value).apply()
                    is Float -> preferences.edit().putFloat(key, value).apply()
                    is Set<*> -> preferences.edit().putStringSet(key, value as Set<String>).apply()
                }
            }
        }
    }

    @Test fun curatedThemesRestoreAllEightBuild18MaterialFamilies() {
        assertEquals(8, FaarAppearance.styles.size)
        assertEquals(8, FaarAppearance.styles.map { it.id }.toSet().size)
        assertEquals(
            mapOf(
                "swiss" to "instrument",
                "japanese-editorial" to "paper",
                "terminal" to "terminal",
                "glass-retro" to "glass",
                "biophilic" to "nature",
                "retro-95" to "retro",
                "clay" to "clay",
                "dark-oled" to "oled"
            ),
            FaarAppearance.styles.associate { it.id to it.family }
        )
    }

    @Test fun everyThemeExplainsItsRestoredBuild18MaterialTreatment() {
        val descriptions = FaarAppearance.styles.map { FaarAppearance.styleDescription(it) }
        assertEquals(8, descriptions.toSet().size)
        assertTrue(descriptions.any { it.contains("冷色渐层") })
        assertTrue(descriptions.any { it.contains("苔绿层次") })
        assertTrue(descriptions.any { it.contains("暖陶渐层") })
        assertTrue(descriptions.all { it.isNotBlank() })
    }

    @Test fun gradientMaterialFamiliesHaveDistinctCanvasesSurfacesAndAccents() {
        listOf(false, true).forEach { dark ->
            assertEquals(8, FaarAppearance.styles.map { FaarAppearance.backgroundFor(it, dark) }.toSet().size)
            assertEquals(8, FaarAppearance.styles.map { FaarAppearance.surfaceFor(it, dark) }.toSet().size)
        }
        assertEquals(8, FaarAppearance.styles.map { it.accent }.toSet().size)
        assertTrue(FaarAppearance.styles.first { it.id == "glass-retro" }.family == "glass")
        assertTrue(FaarAppearance.styles.first { it.id == "biophilic" }.family == "nature")
        assertTrue(FaarAppearance.styles.first { it.id == "clay" }.family == "clay")
    }

    @Test fun glassNatureAndClayExposeRoundedMultiStopGradientDrawables() {
        val context = RuntimeEnvironment.getApplication()
        val gradientStyles = FaarAppearance.styles.filter { it.family in setOf("glass", "nature", "clay") }
        assertEquals(setOf("glass", "nature", "clay"), gradientStyles.map { it.family }.toSet())
        gradientStyles.forEach { style ->
            listOf(false, true).forEach { dark ->
                val fill = FaarAppearance.surfaceFor(style, dark)
                val drawable = FaarAppearance.artSurface(
                    context, style, fill, style.radiusDp,
                    FaarAppearance.accentFor(style, dark, fill), dark
                )
                assertTrue("${style.id} must expose a clip-compatible rounded outline", drawable is android.graphics.drawable.GradientDrawable)
                val stops = FaarAppearance.drawableSurfaceColors(drawable, fill)
                assertTrue("${style.id} must expose more than one rendered color stop", stops.size > 1)
            }
        }
    }

    @Test fun gradientSurfaceProvidesARealOutlineForRoundedClipping() {
        val context = RuntimeEnvironment.getApplication()
        FaarAppearance.styles.filter { it.family in setOf("glass", "nature", "clay") }.forEach { style ->
            val fill = FaarAppearance.surfaceFor(style, true)
            val drawable = FaarAppearance.artSurface(
                context, style, fill, style.radiusDp,
                FaarAppearance.accentFor(style, true, fill), true
            ) as android.graphics.drawable.GradientDrawable
            drawable.setBounds(0, 0, 240, 120)
            val outline = android.graphics.Outline()
            drawable.getOutline(outline)
            assertFalse("${style.id} must provide a non-empty rounded clipping outline", outline.isEmpty())
        }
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

    @Test fun everyPresetUsesDistinctCanvasAndSurfaceInBothColorModes() {
        FaarAppearance.styles.forEach { style ->
            listOf(false, true).forEach { dark ->
                val canvas = FaarAppearance.backgroundFor(style, dark)
                val surface = FaarAppearance.surfaceFor(style, dark)
                assertTrue("${style.id} canvas and surface must be visibly distinct dark=$dark", canvas != surface)
                val primary = if (dark) android.graphics.Color.WHITE else android.graphics.Color.BLACK
                val muted = if (dark) android.graphics.Color.rgb(177, 186, 201)
                    else android.graphics.Color.rgb(91, 99, 112)
                assertTrue("${style.id} primary/canvas dark=$dark",
                    FaarAppearance.contrastRatio(primary, canvas) >= 4.5f)
                assertTrue("${style.id} primary/surface dark=$dark",
                    FaarAppearance.contrastRatio(primary, surface) >= 4.5f)
                assertTrue("${style.id} muted/canvas dark=$dark",
                    FaarAppearance.contrastRatio(muted, canvas) >= 4.5f)
                assertTrue("${style.id} muted/surface dark=$dark",
                    FaarAppearance.contrastRatio(muted, surface) >= 4.5f)
            }
        }
    }

    @Test fun contrastGuardCorrectsTextThatMatchesItsOwnBackground() {
        val context = RuntimeEnvironment.getApplication()
        val label = TextView(context).apply {
            text = "FAAR contrast check"
            setTextColor(android.graphics.Color.WHITE)
            background = ColorDrawable(android.graphics.Color.WHITE)
        }
        FaarAppearance.applyTextContrast(label, android.graphics.Color.WHITE)
        assertTrue(
            FaarAppearance.contrastRatio(label.currentTextColor, android.graphics.Color.WHITE) >= 4.5f
        )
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


    @Test fun cardEdgesStaySubtleInBothColorModes() {
        val context = RuntimeEnvironment.getApplication()
        FaarAppearance.styles.forEach { style ->
            listOf(false, true).forEach { dark ->
                val surface = FaarAppearance.surfaceFor(style, dark)
                val drawable = FaarAppearance.artSurface(
                    context, style, surface, style.radiusDp,
                    FaarAppearance.accentFor(style, dark, surface), dark
                )
                assertTrue(drawable is android.graphics.drawable.GradientDrawable)
                val width = FaarAppearance.cardStrokeWidthPx(context)
                val color = FaarAppearance.cardEdgeColor(surface, dark)
                assertTrue("Card outline should remain a hairline", width <=
                    (context.resources.displayMetrics.density * 0.6f).toInt().coerceAtLeast(1))
                assertTrue("Card outline should not compete with its fill",
                    FaarAppearance.contrastRatio(color, surface) < 1.5f)
            }
        }
    }

    @Test fun everyPresetUsesNativeDrawableSurfacesInBothColorModes() {
        val context = RuntimeEnvironment.getApplication()
        FaarAppearance.styles.forEach { style ->
            listOf(false, true).forEach { dark ->
                val surface = FaarAppearance.surfaceFor(style, dark)
                val drawable = FaarAppearance.artSurface(
                    context, style, surface, style.radiusDp,
                    FaarAppearance.accentFor(style, dark, surface), dark
                )
                assertTrue("${style.id} must use native Android drawables in dark=$dark",
                    drawable is android.graphics.drawable.GradientDrawable)
                val label = TextView(context).apply {
                    setTextColor(android.graphics.Color.WHITE)
                    background = drawable
                }
                FaarAppearance.applyTextContrast(
                    label,
                    if (dark) android.graphics.Color.WHITE else android.graphics.Color.BLACK
                )
                assertTrue("${style.id} text must contrast with its real surface in dark=$dark",
                    FaarAppearance.contrastRatio(label.currentTextColor, surface) >= 4.5f)
            }
        }
    }

    @Test fun textContrastCoversEveryGradientStopForAllEightStyles() {
        val context = RuntimeEnvironment.getApplication()
        FaarAppearance.styles.forEach { style ->
            listOf(false, true).forEach { dark ->
                val fill = FaarAppearance.surfaceFor(style, dark)
                val accent = FaarAppearance.accentFor(style, dark, fill)
                val root = android.widget.LinearLayout(context).apply {
                    background = FaarAppearance.artSurface(context, style, fill, style.radiusDp, accent, dark)
                }
                val text = TextView(context).apply {
                    setTextColor(android.graphics.Color.WHITE)
                    text = style.title
                }
                root.addView(text)
                FaarAppearance.applyTextContrast(root, FaarAppearance.backgroundFor(style, dark))
                val samples = FaarAppearance.drawableSurfaceColors(root.background, fill)
                samples.forEach { stop ->
                    assertTrue(
                        "${style.id} text contrast below AA in dark=$dark against stop=$stop",
                        FaarAppearance.contrastRatio(text.currentTextColor, stop) >= 4.5f
                    )
                }
            }
        }
    }

    @Test fun transparentNestedTextInheritsAllParentGradientStops() {
        val context = RuntimeEnvironment.getApplication()
        val light = android.graphics.Color.rgb(246, 240, 230)
        val mid = android.graphics.Color.rgb(220, 205, 184)
        val root = android.widget.LinearLayout(context).apply {
            background = android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(light, mid)
            )
        }
        val child = TextView(context).apply {
            text = "Readable text"
            setTextColor(light)
        }
        root.addView(child)
        FaarAppearance.applyTextContrast(root, android.graphics.Color.WHITE)
        listOf(light, mid).forEach { stop ->
            assertTrue(
                FaarAppearance.contrastRatio(child.currentTextColor, stop) >= 4.5f
            )
        }
    }

    @Test fun translucentSurfaceBackgroundIsCompositedOverItsParentBeforeContrastCheck() {
        val white = android.graphics.Color.WHITE
        val translucentBlack = android.graphics.Color.argb(128, 0, 0, 0)
        val visibleSurface = FaarAppearance.drawableSurfaceColors(
            android.graphics.drawable.ColorDrawable(translucentBlack),
            white
        ).single()
        assertTrue(
            "Expected opaque mid-gray after alpha compositing, got #${Integer.toHexString(visibleSurface)}",
            android.graphics.Color.alpha(visibleSurface) == 255 &&
                kotlin.math.abs(android.graphics.Color.red(visibleSurface) - 127) <= 1 &&
                kotlin.math.abs(android.graphics.Color.green(visibleSurface) - 127) <= 1 &&
                kotlin.math.abs(android.graphics.Color.blue(visibleSurface) - 127) <= 1
        )
        val corrected = FaarAppearance.readableTextColorForSurfaces(
            android.graphics.Color.BLACK,
            listOf(visibleSurface)
        )
        assertEquals(android.graphics.Color.BLACK, corrected)
        assertTrue(FaarAppearance.contrastRatio(corrected, visibleSurface) >= 4.5f)
    }

    @Test fun translucentGradientLayerIsCompositedOverTheLayerBelowIt() {
        val white = android.graphics.Color.WHITE
        val translucentGradient = android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(
                android.graphics.Color.argb(128, 0, 0, 0),
                android.graphics.Color.argb(128, 0, 0, 0)
            )
        )
        val layered = android.graphics.drawable.LayerDrawable(
            arrayOf(android.graphics.drawable.ColorDrawable(white), translucentGradient)
        )
        val visible = FaarAppearance.drawableSurfaceColors(layered, android.graphics.Color.BLACK)
        assertTrue(visible.isNotEmpty())
        visible.forEach { surface ->
            assertTrue(
                "Expected opaque mid-gray after layered alpha compositing, got #${Integer.toHexString(surface)}",
                android.graphics.Color.alpha(surface) == 255 &&
                    kotlin.math.abs(android.graphics.Color.red(surface) - 127) <= 1 &&
                    kotlin.math.abs(android.graphics.Color.green(surface) - 127) <= 1 &&
                    kotlin.math.abs(android.graphics.Color.blue(surface) - 127) <= 1
            )
            assertTrue(FaarAppearance.contrastRatio(android.graphics.Color.BLACK, surface) >= 4.5f)
        }
    }

    @Test fun dialogWindowContrastIsCorrectedAfterTheDialogIsShown() {
        val activity = org.robolectric.Robolectric
            .buildActivity(android.app.Activity::class.java)
            .setup()
            .get()
        activity.getSharedPreferences("faar_settings", android.content.Context.MODE_PRIVATE)
            .edit().putString("appearance", "light").commit()
        val dialog = android.app.AlertDialog.Builder(FaarAppearance.dialogContext(activity))
            .setMessage("Dialog contrast check")
            .setPositiveButton("确认", null)
            .create()
        dialog.show()
        val message = dialog.findViewById<TextView>(android.R.id.message)!!
        message.setTextColor(android.graphics.Color.WHITE)
        FaarAppearance.applyDialogTextContrast(dialog)
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
        assertTrue(
            "Dialog message must remain readable on its own window surface",
            FaarAppearance.contrastRatio(message.currentTextColor, android.graphics.Color.WHITE) >= 4.5f
        )
        dialog.dismiss()
        activity.finish()
    }

    @Test fun translucentTextCannotPassContrastUsingItsUnblendedRgbValue() {
        val pale = android.graphics.Color.rgb(246, 240, 230)
        val translucentWhite = android.graphics.Color.argb(150, 255, 255, 255)
        val resolved = FaarAppearance.readableTextColorForSurfaces(
            translucentWhite, listOf(pale)
        )
        assertEquals(android.graphics.Color.BLACK, resolved)
        assertTrue(FaarAppearance.contrastRatio(resolved, pale) >= 4.5f)
    }


    @Test fun everyPresetDrawableCanBeRenderedWithoutInvalidGradientStops() {
        val context = RuntimeEnvironment.getApplication()
        val bitmap = android.graphics.Bitmap.createBitmap(
            64, 64, android.graphics.Bitmap.Config.ARGB_8888
        )
        val canvas = android.graphics.Canvas(bitmap)
        FaarAppearance.styles.forEach { style ->
            listOf(false, true).forEach { dark ->
                val fill = FaarAppearance.surfaceFor(style, dark)
                val drawable = FaarAppearance.artSurface(
                    context, style, fill, style.radiusDp,
                    FaarAppearance.accentFor(style, dark, fill), dark
                )
                drawable.setBounds(0, 0, 64, 64)
                // GradientDrawable validates its color stops when it is drawn.
                drawable.draw(canvas)
            }
        }
        bitmap.recycle()
    }
}
