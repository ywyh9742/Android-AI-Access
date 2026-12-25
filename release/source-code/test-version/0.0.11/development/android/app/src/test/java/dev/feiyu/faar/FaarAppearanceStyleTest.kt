package dev.feiyu.faar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode
import android.graphics.drawable.ColorDrawable
import android.widget.TextView

@RunWith(RobolectricTestRunner::class)
class FaarAppearanceStyleTest {
    @Test fun curatedThemesHaveUniqueIdsAndMaterialFamilies() {
        assertEquals(8, FaarAppearance.styles.size)
        assertEquals(8, FaarAppearance.styles.map { it.id }.toSet().size)
        assertEquals(8, FaarAppearance.styles.map { it.family }.toSet().size)
    }

    @Test fun everyThemeExplainsItsDistinctArtTreatment() {
        val descriptions = FaarAppearance.styles.map { FaarAppearance.styleDescription(it) }
        assertTrue(descriptions.toSet().size >= 8)
        assertTrue(descriptions.all { it.isNotBlank() })
    }

    @Test fun themesUseTheEightApprovedArtDirections() {
        assertEquals(
            setOf("instrument", "paper", "terminal", "glass", "nature", "retro", "clay", "oled"),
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

    @Test fun everyPresetDrawableSurfacesKeepTextReadableInBothColorModes() {
        val context = RuntimeEnvironment.getApplication()
        FaarAppearance.styles.forEach { style ->
            listOf(false, true).forEach { dark ->
                val surface = FaarAppearance.surfaceFor(style, dark)
                val drawable = FaarAppearance.artSurface(
                    context, style, surface, style.radiusDp,
                    FaarAppearance.accentFor(style, dark, surface), dark
                )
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

    @Test fun customGradientSurfaceReportsItsPaintedColorsToContrastGuard() {
        val context = RuntimeEnvironment.getApplication()
        val style = FaarAppearance.styles.first { it.id == "glass-retro" }
        val fill = FaarAppearance.surfaceFor(style, false)
        val drawable = FaarAppearance.artSurface(
            context, style, fill, style.radiusDp,
            FaarAppearance.accentFor(style, false, fill), false
        )
        val samples = FaarAppearance.drawableSurfaceColors(drawable, android.graphics.Color.BLACK)
        assertTrue("custom gradient must expose multiple real surface colors", samples.size >= 2)
        assertTrue("base fill must be included in sampled colors", fill in samples)
        val readable = FaarAppearance.readableTextColorForSurfaces(
            android.graphics.Color.WHITE, samples
        )
        assertTrue("selected text must contrast with every painted stop",
            samples.all { FaarAppearance.contrastRatio(readable, it) >= 4.5f })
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


    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Test fun gradientSurfaceBaseFillDoesNotLeakOutsideRoundedCorners() {
        val context = RuntimeEnvironment.getApplication()
        val gradientStyles = FaarAppearance.styles.filter { it.family in setOf("glass", "nature", "clay") }
        assertEquals(3, gradientStyles.size)
        gradientStyles.forEach { style ->
            listOf(false, true).forEach { dark ->
                val fill = FaarAppearance.surfaceFor(style, dark)
                val drawable = FaarAppearance.artSurface(
                    context, style, fill, style.radiusDp,
                    FaarAppearance.accentFor(style, dark, fill), dark
                )
                val bitmap = android.graphics.Bitmap.createBitmap(
                    96, 96, android.graphics.Bitmap.Config.ARGB_8888
                )
                drawable.setBounds(0, 0, 96, 96)
                drawable.draw(android.graphics.Canvas(bitmap))
                val cornerAlpha = android.graphics.Color.alpha(bitmap.getPixel(0, 0))
                assertEquals(
                    "${style.id} dark=$dark rounded-corner alpha must be transparent; actual=$cornerAlpha",
                    0,
                    cornerAlpha
                )
                val centerAlpha = android.graphics.Color.alpha(bitmap.getPixel(48, 48))
                assertEquals(
                    "${style.id} dark=$dark center fill must be opaque; actual=$centerAlpha",
                    255,
                    centerAlpha
                )
                bitmap.recycle()
            }
        }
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
