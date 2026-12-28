package dev.feiyu.faar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import android.graphics.drawable.ColorDrawable
import android.widget.TextView

@RunWith(RobolectricTestRunner::class)
class FaarAppearanceStyleTest {
    @Test fun curatedThemesHaveUniqueIdsAndMaterialFamilies() {
        assertEquals(8, FaarAppearance.styles.size)
        assertEquals(8, FaarAppearance.styles.map { it.id }.toSet().size)
        assertEquals(8, FaarAppearance.styles.map { it.family }.toSet().size)
    }

    @Test fun everyThemeKeepsADistinctBrandAccentInBothColorModes() {
        val darkAccents = FaarAppearance.styles.map { FaarAppearance.accentFor(it, true) }
        val lightAccents = FaarAppearance.styles.map { FaarAppearance.accentFor(it, false) }
        assertEquals(8, darkAccents.toSet().size)
        assertEquals(8, lightAccents.toSet().size)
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
                    drawable is android.graphics.drawable.GradientDrawable ||
                        drawable is android.graphics.drawable.LayerDrawable)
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

    @Test fun swissMinimalUsesASolidSurfaceWhileOtherThemesKeepLayeredGradients() {
        val context = RuntimeEnvironment.getApplication()
        FaarAppearance.styles.forEach { style ->
            listOf(false, true).forEach { dark ->
                val fill = FaarAppearance.surfaceFor(style, dark)
                val drawable = FaarAppearance.artSurface(
                    context, style, fill, style.radiusDp,
                    FaarAppearance.accentFor(style, dark, fill), dark
                )
                assertTrue("${style.id} must expose a rounded drawable directly",
                    drawable is android.graphics.drawable.GradientDrawable)
                val stops = (drawable as android.graphics.drawable.GradientDrawable).colors
                if (style.id == "swiss") {
                    assertTrue("Swiss minimal must not use a decorative gradient", stops == null || stops.size <= 1)
                } else {
                    assertTrue("${style.id} should retain visible material depth", stops != null && stops.size >= 2)
                }
            }
        }
    }

    @Test fun roundedSurfaceHasNoRectangularUnderlayLayer() {
        val context = RuntimeEnvironment.getApplication()
        FaarAppearance.styles.forEach { style ->
            listOf(false, true).forEach { dark ->
                val drawable = FaarAppearance.artSurface(
                    context, style, FaarAppearance.surfaceFor(style, dark),
                    style.radiusDp, FaarAppearance.accentFor(style, dark), dark
                )
                assertTrue(
                    "${style.id} must not place a square ColorDrawable beneath its rounded surface",
                    drawable !is android.graphics.drawable.LayerDrawable
                )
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

    @Test fun everyThemeSurfaceKeepsItsOwnRoundedDrawableAndMaterialStops() {
        val context = RuntimeEnvironment.getApplication()
        FaarAppearance.styles.forEach { style ->
            listOf(false, true).forEach { dark ->
                val fill = FaarAppearance.surfaceFor(style, dark)
                val drawable = FaarAppearance.artSurface(
                    context, style, fill, style.radiusDp,
                    FaarAppearance.accentFor(style, dark, fill), dark
                ) as? android.graphics.drawable.GradientDrawable
                assertTrue("${style.id} must expose its rounded drawable directly in dark=$dark",
                    drawable != null && drawable.cornerRadius > 0f)
                val stops = drawable!!.colors
                if (style.id == "swiss") {
                    assertTrue("Swiss minimal remains solid", stops == null || stops.size <= 1)
                } else {
                    assertTrue("${style.id} must keep its material gradient", stops != null && stops.size >= 2)
                }
            }
        }
    }

    @Test fun everyThemeSurfaceExposesItsRoundedOutline() {
        val context = RuntimeEnvironment.getApplication()
        FaarAppearance.styles.forEach { style ->
            listOf(false, true).forEach { dark ->
                val drawable = FaarAppearance.artSurface(
                    context, style, FaarAppearance.surfaceFor(style, dark),
                    style.radiusDp, FaarAppearance.accentFor(style, dark), dark
                ) as android.graphics.drawable.GradientDrawable
                // GradientDrawable exposes its outline only after Android assigns view bounds.
                // Give the drawable realistic non-empty bounds before inspecting its outline.
                drawable.setBounds(0, 0, 100, 100)
                val outline = android.graphics.Outline()
                drawable.getOutline(outline)
                assertTrue("${style.id} must expose a non-empty rounded outline in dark=$dark",
                    !outline.isEmpty)
                assertTrue("${style.id} must retain a positive corner radius in dark=$dark",
                    outline.radius > 0f)
            }
        }
    }

    @Test fun roundedClippingUsesOnlyTheViewsOwnRoundedBackground() {
        val context = RuntimeEnvironment.getApplication()
        val rounded = android.widget.LinearLayout(context).apply {
            background = android.graphics.drawable.GradientDrawable().apply {
                cornerRadius = 24f
                setColor(android.graphics.Color.WHITE)
            }
        }
        val square = android.widget.LinearLayout(context).apply {
            background = ColorDrawable(android.graphics.Color.WHITE)
        }
        FaarAppearance.applyRoundedClipping(rounded)
        FaarAppearance.applyRoundedClipping(square)
        assertTrue("rounded surfaces must clip to their own outline", rounded.clipToOutline)
        assertTrue("square containers must retain default clipping behavior", !square.clipToOutline)
    }

    @Test fun interactiveSurfacesReceiveShapeMatchedRippleFeedback() {
        val context = RuntimeEnvironment.getApplication()
        val view = android.widget.LinearLayout(context).apply {
            background = android.graphics.drawable.GradientDrawable().apply {
                cornerRadius = 18f
                setColor(android.graphics.Color.WHITE)
            }
            isClickable = true
        }
        FaarAppearance.applyInteractiveFeedback(
            view, 18, android.graphics.Color.rgb(49, 86, 224)
        )
        if (android.os.Build.VERSION.SDK_INT >= 21) {
            assertTrue("interactive rounded surface must clip to its outline", view.clipToOutline)
        }
        if (android.os.Build.VERSION.SDK_INT >= 23) {
            assertTrue(
                "interactive rounded surface must receive a ripple foreground",
                view.foreground is android.graphics.drawable.RippleDrawable
            )
        }
    }

    @Test fun everyThemeHasItsOwnInteractionChoreography() {
        val specs = FaarAppearance.styles.map { FaarAppearance.interactionSpec(it) }
        assertEquals("all eight interaction signatures must differ", 8, specs.toSet().size)
        assertTrue(specs.all { it.rippleAlpha in 0..255 })
        assertTrue(specs.all { it.maskRadiusDp >= 0 })
        assertTrue(specs.all { it.pressedScaleX in 0.95f..1.03f })
        assertTrue(specs.all { it.pressedScaleY in 0.95f..1.03f })
        assertTrue(specs.all { it.pressedAlpha in 0.85f..1f })
        assertTrue(specs.all { it.durationMs in 40L..250L })
        assertEquals(
            setOf("precision", "ink", "pulse", "spring", "organic", "snap", "compression", "edge"),
            specs.map { it.motionCurve }.toSet()
        )
    }

    @Test fun eachThemeInstallsItsOwnMotionAndShapeBoundRipple() {
        val context = RuntimeEnvironment.getApplication()
        FaarAppearance.styles.forEach { style ->
            context.getSharedPreferences("faar_settings", android.content.Context.MODE_PRIVATE)
                .edit().putString("ui_style", style.id).commit()
            val view = android.widget.LinearLayout(context).apply {
                background = android.graphics.drawable.GradientDrawable().apply {
                    cornerRadius = 20f
                    setColor(android.graphics.Color.WHITE)
                }
                isClickable = true
            }
            FaarAppearance.applyInteractiveFeedback(view, 20, style.accent)
            if (android.os.Build.VERSION.SDK_INT >= 21) {
                assertTrue("${style.id} must install press motion", view.stateListAnimator != null)
            }
            if (android.os.Build.VERSION.SDK_INT >= 23) {
                assertTrue(
                    "${style.id} must install a shape-bound ripple",
                    view.foreground is android.graphics.drawable.RippleDrawable
                )
            }
        }
    }

    @Test fun themeInteractionPassDoesNotReplaceExistingStateAnimators() {
        val context = RuntimeEnvironment.getApplication()
        val root = android.widget.LinearLayout(context)
        val target = TextView(context).apply {
            isClickable = true
            if (android.os.Build.VERSION.SDK_INT >= 21) {
                stateListAnimator = android.animation.StateListAnimator()
            }
        }
        val original = if (android.os.Build.VERSION.SDK_INT >= 21) target.stateListAnimator else null
        root.addView(target)
        FaarAppearance.applyThemeInteractions(root)
        if (android.os.Build.VERSION.SDK_INT >= 21) {
            assertTrue("existing state animator must remain intact", target.stateListAnimator === original)
        }
    }

    @Test fun nestedClickableTargetsDoNotReceiveCompoundedPressMotion() {
        val context = RuntimeEnvironment.getApplication()
        val root = android.widget.LinearLayout(context)
        val card = android.widget.LinearLayout(context).apply { isClickable = true }
        val action = TextView(context).apply { isClickable = true }
        card.addView(action)
        root.addView(card)
        FaarAppearance.applyThemeInteractions(root)
        if (android.os.Build.VERSION.SDK_INT >= 21) {
            assertTrue("nested card should not receive a second press animation", card.stateListAnimator == null)
            assertTrue("innermost action should receive the theme animation", action.stateListAnimator != null)
        }
    }

    @Test fun globalPassAddsMotionWithoutReplacingCustomForeground() {
        if (android.os.Build.VERSION.SDK_INT < 23) return
        val context = RuntimeEnvironment.getApplication()
        val root = android.widget.LinearLayout(context)
        val target = TextView(context).apply {
            isClickable = true
            foreground = ColorDrawable(android.graphics.Color.RED)
        }
        val original = target.foreground
        root.addView(target)
        FaarAppearance.applyThemeInteractions(root)
        assertTrue("custom foreground must remain intact", target.foreground === original)
        assertTrue("missing theme motion should still be installed", target.stateListAnimator != null)
    }

    @Test fun pressMotionPreservesDisabledAlphaAndAuthoredTransforms() {
        val context = RuntimeEnvironment.getApplication()
        val view = TextView(context).apply {
            isClickable = true
            alpha = 0.46f
            scaleX = 0.97f
            scaleY = 0.98f
            translationX = 3f
            translationY = 4f
        }
        FaarAppearance.applyInteractiveFeedback(view, 16, android.graphics.Color.BLUE)
        assertEquals("disabled/intentional alpha must not be reset during installation",
            0.46f, view.alpha, 0.001f)
        assertEquals("authored horizontal scale must remain intact",
            0.97f, view.scaleX, 0.001f)
        assertEquals("authored vertical scale must remain intact",
            0.98f, view.scaleY, 0.001f)
        assertEquals("authored translation must remain intact",
            3f, view.translationX, 0.001f)
    }

    @Test fun existingCustomForegroundIsNotReplacedByThemeRipple() {
        if (android.os.Build.VERSION.SDK_INT < 23) return
        val context = RuntimeEnvironment.getApplication()
        val view = TextView(context).apply {
            isClickable = true
            foreground = ColorDrawable(android.graphics.Color.RED)
        }
        val original = view.foreground
        FaarAppearance.applyInteractiveFeedback(view, 16, android.graphics.Color.BLUE)
        assertTrue("custom foreground must be preserved", view.foreground === original)
    }

    @Test fun themeInteractionPassCoversUnstyledTargetsButLeavesNativeInputsAlone() {
        val context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences("faar_settings", android.content.Context.MODE_PRIVATE)
            .edit().putString("ui_style", "clay").commit()
        val root = android.widget.LinearLayout(context)
        val target = TextView(context).apply { isClickable = true }
        val toggle = android.widget.Switch(context).apply { isClickable = true }
        val originalToggleAnimator = toggle.stateListAnimator
        root.addView(target)
        root.addView(toggle)
        FaarAppearance.applyThemeInteractions(root)
        if (android.os.Build.VERSION.SDK_INT >= 21) {
            assertTrue("clickable text target must receive theme motion", target.stateListAnimator != null)
        }
        assertTrue("native switch interaction must remain untouched", toggle.stateListAnimator === originalToggleAnimator)
    }
}
