package dev.feiyu.faar

import android.app.Activity
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.StateListAnimator
import android.animation.ValueAnimator
import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.graphics.drawable.ColorDrawable
import android.view.ViewGroup
import android.os.Build
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator

data class FaarStyle(val id: String, val title: String, val family: String, val accent: Int, val radiusDp: Int)
data class FaarPalette(
    val background: Int, val surface: Int, val accent: Int, val text: Int,
    val muted: Int, val success: Int, val isDark: Boolean, val radiusDp: Int
)
data class FaarInteractionSpec(
    val rippleAlpha: Int,
    val maskRadiusDp: Int,
    val pressedScaleX: Float,
    val pressedScaleY: Float,
    val pressedTranslationXDp: Float,
    val pressedTranslationYDp: Float,
    val pressedTranslationZDp: Float,
    val pressedAlpha: Float,
    val durationMs: Long
)

object FaarAppearance {
    /** Layout metrics based on the available window width, not a specific handset model. */
    fun horizontalGutterDp(context: Context): Int {
        val width = context.resources.configuration.screenWidthDp
        return when {
            width < 360 -> 14
            width < 600 -> 18
            width < 840 -> 28
            else -> 36
        }
    }

    fun contentMaxWidthDp(context: Context): Int {
        val width = context.resources.configuration.screenWidthDp
        if (width < 600) return Int.MAX_VALUE
        val preferred = if (width >= 840) 760 else 720
        // Never let a tablet-oriented max width exceed the actual window.
        return minOf(preferred, (width - horizontalGutterDp(context) * 2).coerceAtLeast(320))
    }

    fun dialogWidthPx(context: Context, fraction: Float = 0.92f): Int {
        val metrics = context.resources.displayMetrics
        val available = (metrics.widthPixels / metrics.density).toInt()
        val safeAvailable = available.coerceAtLeast(1)
        val maxDp = if (safeAvailable >= 840) 640 else (safeAvailable - horizontalGutterDp(context) * 2).coerceAtLeast(1)
        return (minOf(maxDp, (safeAvailable * fraction).toInt().coerceAtLeast(1)) * metrics.density).toInt()
    }

    fun dialogHeightPx(context: Context, fraction: Float = 0.82f): Int {
        val metrics = context.resources.displayMetrics
        val available = (metrics.heightPixels / metrics.density).toInt().coerceAtLeast(1)
        // Leave room for system bars and never force a 180dp minimum on short landscape windows.
        val usable = (available - 32).coerceAtLeast(1)
        val maxDp = if (context.resources.configuration.screenWidthDp >= 840) 720 else usable
        val safeFraction = fraction.coerceIn(0.35f, 0.95f)
        return (minOf(maxDp, (usable * safeFraction).toInt().coerceAtLeast(1)) * metrics.density).toInt()
    }

    fun isCompactHeight(context: Context): Boolean =
        context.resources.configuration.screenHeightDp < 600

    fun isLargeScreen(context: Context): Boolean =
        context.resources.configuration.screenWidthDp >= 600


    // Eight curated visual systems share interaction geometry, not visual identity.
    // Each has a distinct canvas, surface material, accent behavior and signature artwork.
    // Text contrast is enforced against the actual rendered surface at layout time.
    val styles = listOf(
        FaarStyle("swiss", "瑞士极简", "instrument", Color.rgb(49, 86, 224), 14),
        FaarStyle("japanese-editorial", "纸感编辑", "paper", Color.rgb(181, 107, 74), 8),
        FaarStyle("terminal", "终端绿", "terminal", Color.rgb(23, 155, 112), 6),
        FaarStyle("glass-retro", "极光玻璃", "glass", Color.rgb(145, 167, 255), 18),
        FaarStyle("biophilic", "森境自然", "nature", Color.rgb(75, 145, 105), 16),
        FaarStyle("retro-95", "复古像素", "retro", Color.rgb(217, 91, 80), 4),
        FaarStyle("clay", "柔陶暖调", "clay", Color.rgb(201, 120, 76), 22),
        FaarStyle("dark-oled", "OLED 黑曜", "oled", Color.WHITE, 6)
    )

    private fun typefaceFamily(style: FaarStyle): String = when (style.family) {
        "paper" -> "serif"
        "terminal", "retro" -> "monospace"
        "nature", "clay" -> "sans-serif-rounded"
        "glass" -> "sans-serif-light"
        "oled" -> "sans-serif-medium"
        else -> "sans-serif"
    }

    fun typefaceFor(context: Context, bold: Boolean = false): android.graphics.Typeface =
        typefaceFor(context, if (bold) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL)

    fun typefaceFor(context: Context, textStyle: Int): android.graphics.Typeface =
        android.graphics.Typeface.create(typefaceFamily(selectedStyle(context)), textStyle)

    fun typefaceFor(style: FaarStyle, bold: Boolean = false): android.graphics.Typeface =
        android.graphics.Typeface.create(
            typefaceFamily(style),
            if (bold) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL
        )

    fun styleDescription(style: FaarStyle): String = when (style.family) {
        "instrument" -> "精密轻触 · 清晰层级 · 克制留白"
        "paper" -> "纸页压痕 · 衬线排版 · 编辑式留白"
        "terminal" -> "快速脉冲 · 等宽字形 · 高对比状态色"
        "glass" -> "悬浮抬升 · 冷色渐层 · 轻盈边界"
        "nature" -> "柔性回弹 · 圆润字形 · 苔绿层次"
        "ai" -> "深空渐层 · 智能科技蓝"
        "soft" -> "薰衣草雾面 · 柔光紫调"
        "product" -> "石墨结构 · 翡翠效率色"
        "retro" -> "硬边瞬击 · 等宽字形 · 方正几何"
        "clay" -> "按压形变 · 圆润字形 · 暖陶渐层"
        "oled" -> "边缘微光 · 纯黑画布 · 高密度排版"
        else -> "统一布局 · 专属材质"
    }

    fun styleLabel(style: FaarStyle, dark: Boolean = false): String {
        val actualAccent = accentFor(style, dark, surfaceFor(style, dark))
        val hsv = FloatArray(3)
        Color.colorToHSV(actualAccent, hsv)
        val colorName = when {
            hsv[2] < 0.18f -> "黑色"
            hsv[1] < 0.16f && hsv[2] > 0.88f -> "白色"
            hsv[1] < 0.16f -> "灰色"
            hsv[0] < 15f || hsv[0] >= 345f -> "红色"
            hsv[0] < 42f -> "橙色"
            hsv[0] < 68f -> "黄色"
            hsv[0] < 155f -> "绿色"
            hsv[0] < 195f -> "青色"
            hsv[0] < 255f -> "蓝色"
            hsv[0] < 290f -> "紫色"
            hsv[0] < 330f -> "洋红"
            else -> "粉色"
        }
        return "${style.title} · ${colorName}"
    }

    /**
     * Deliberately separated canvases: the eight presets must remain recognizable
     * at a glance, including in light mode where near-white palettes used to blur together.
     */
    fun backgroundFor(style: FaarStyle, dark: Boolean): Int = when (style.family) {
        "instrument" -> if (dark) Color.rgb(13, 18, 28) else Color.rgb(244, 246, 250)
        "paper" -> if (dark) Color.rgb(33, 26, 22) else Color.rgb(245, 235, 221)
        "terminal" -> if (dark) Color.rgb(6, 23, 21) else Color.rgb(226, 241, 235)
        "glass" -> if (dark) Color.rgb(16, 22, 45) else Color.rgb(232, 237, 255)
        "nature" -> if (dark) Color.rgb(18, 34, 27) else Color.rgb(232, 240, 228)
        "retro" -> if (dark) Color.rgb(38, 26, 28) else Color.rgb(245, 232, 218)
        "clay" -> if (dark) Color.rgb(41, 29, 25) else Color.rgb(245, 227, 212)
        "oled" -> if (dark) Color.BLACK else Color.rgb(232, 236, 240)
        else -> if (dark) Color.rgb(13, 18, 28) else Color.rgb(244, 246, 250)
    }

    fun surfaceFor(style: FaarStyle, dark: Boolean): Int = when (style.family) {
        "instrument" -> if (dark) Color.rgb(25, 32, 45) else Color.WHITE
        "paper" -> if (dark) Color.rgb(51, 40, 32) else Color.rgb(255, 249, 239)
        "terminal" -> if (dark) Color.rgb(14, 42, 37) else Color.rgb(245, 251, 247)
        "glass" -> if (dark) Color.rgb(32, 46, 75) else Color.rgb(248, 250, 255)
        "nature" -> if (dark) Color.rgb(33, 58, 44) else Color.rgb(247, 251, 243)
        "retro" -> if (dark) Color.rgb(58, 39, 42) else Color.rgb(255, 246, 232)
        "clay" -> if (dark) Color.rgb(60, 43, 36) else Color.rgb(255, 244, 232)
        "oled" -> if (dark) Color.rgb(7, 9, 13) else Color.rgb(248, 250, 252)
        else -> if (dark) Color.rgb(25, 32, 45) else Color.WHITE
    }

    /** Accent used by the UI, adjusted only as much as needed for readable text contrast. */
    fun accentFor(style: FaarStyle, dark: Boolean, surface: Int = surfaceFor(style, dark)): Int {
        val base = when (style.family) {
            "oled","minimal","accessible","raw","kinetic" -> if (dark) Color.WHITE else Color.BLACK
            "instrument" -> if (dark) Color.rgb(169, 187, 255) else Color.rgb(49, 86, 224)
            else -> style.accent
        }
        fun ratio(foreground: Int): Float {
            val a = Color.luminance(foreground)
            val b = Color.luminance(surface)
            return (maxOf(a, b) + 0.05f) / (minOf(a, b) + 0.05f)
        }
        if (ratio(base) >= 4.5f) return base
        val hsv = FloatArray(3)
        Color.colorToHSV(base, hsv)
        if (Color.luminance(surface) > 0.5f) {
            var value = hsv[2]
            while (value > 0f) {
                value = (value - 0.02f).coerceAtLeast(0f)
                hsv[2] = value
                val candidate = Color.HSVToColor(hsv)
                if (ratio(candidate) >= 4.5f) return candidate
            }
            return Color.BLACK
        }
        var value = hsv[2]
        while (value < 1f) {
            value = (value + 0.02f).coerceAtMost(1f)
            hsv[2] = value
            val candidate = Color.HSVToColor(hsv)
            if (ratio(candidate) >= 4.5f) return candidate
        }
        return Color.WHITE
    }

    fun selectedStyle(context: Context): FaarStyle {
        val storedId = context.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
            .getString("ui_style", "swiss") ?: "swiss"
        // Preserve existing installations when the curated preset list is reduced.
        val id = when (storedId) {
            "midnight" -> "glass-retro"
            "lavender", "amber" -> "japanese-editorial"
            "graphite" -> "swiss"
            else -> storedId
        }
        return styles.firstOrNull { it.id == id } ?: styles.first()
    }

    fun resolve(context: Context): FaarPalette {
        val prefs = context.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
        val selected = prefs.getString("appearance", "system") ?: "system"
        val systemDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        val dark = when (selected) { "dark" -> true; "light" -> false; else -> systemDark }
        val style = selectedStyle(context)
        // Give every declared visual family a deliberate surface treatment rather than
        // silently falling back to the same neutral card color.
        val surface = surfaceFor(style, dark)
        val accent = accentFor(style, dark, surface)
        return FaarPalette(
            background = backgroundFor(style, dark), surface = surface, accent = accent,
            text = if (dark) Color.WHITE else Color.BLACK,
            muted = if (dark) Color.rgb(177,186,201) else Color.rgb(91,99,112),
            success = if (dark) Color.rgb(89,211,151) else Color.rgb(18,132,83),
            isDark = dark, radiusDp = style.radiusDp
        )
    }

    /**
     * Forced neutral inversion: every text run is rendered as whichever of pure black
     * or pure white has the higher WCAG contrast against its actual surface.
     * This deliberately prioritizes legibility over decorative text colors.
     */
    fun readableTextColor(foreground: Int, background: Int, minimumRatio: Float = 4.5f): Int {
        // Preserve semantic colors when they already meet WCAG AA on the actual surface.
        // Fall back to neutral black/white only when contrast would otherwise be unsafe.
        if (contrastRatio(foreground, background) >= minimumRatio) return foreground
        val luminance = Color.luminance(background)
        val blackContrast = (luminance + 0.05f) / 0.05f
        val whiteContrast = 1.05f / (luminance + 0.05f)
        return if (blackContrast >= whiteContrast) Color.BLACK else Color.WHITE
    }

    /** Select readable foreground text for a filled control or accent surface. */
    fun contentColorFor(background: Int): Int {
        val luminance = Color.luminance(background)
        val blackContrast = (luminance + 0.05f) / 0.05f
        val whiteContrast = 1.05f / (luminance + 0.05f)
        return if (blackContrast >= whiteContrast) Color.BLACK else Color.WHITE
    }

    /**
     * A shared art-direction surface. Every preset keeps the same layout and content,
     * but receives its own material language: paper rules, terminal grid, glass sheen,
     * botanical curves, pixel edges, clay rings, OLED hairlines or Swiss precision.
     */
    fun artSurface(context: Context, fill: Int, radiusDp: Int, accentOverride: Int? = null): Drawable {
        val style = selectedStyle(context)
        val palette = resolve(context)
        return artSurface(context, style, fill, radiusDp, accentOverride ?: palette.accent, palette.isDark)
    }

    fun artSurface(
        context: Context,
        style: FaarStyle,
        fill: Int,
        radiusDp: Int,
        accent: Int,
        dark: Boolean
    ): Drawable = nativeSurfaceDrawable(context, style.family, fill, accent, radiusDp, dark)

    private fun nativeSurfaceDrawable(context: Context, family: String, fill: Int, accent: Int, radiusDp: Int, dark: Boolean): Drawable {
        val density = context.resources.displayMetrics.density
        fun blend(a: Int, b: Int, amount: Float): Int {
            val t = amount.coerceIn(0f, 1f)
            return Color.rgb(
                (Color.red(a) * (1f - t) + Color.red(b) * t).toInt(),
                (Color.green(a) * (1f - t) + Color.green(b) * t).toInt(),
                (Color.blue(a) * (1f - t) + Color.blue(b) * t).toInt()
            )
        }
        // Keep most cards solid; only glass, nature and clay retain a restrained tonal transition.
        val colors = when (family) {
            "glass" -> intArrayOf(blend(fill, Color.WHITE, if (dark) 0.10f else 0.30f), blend(fill, accent, if (dark) 0.12f else 0.07f), fill)
            "nature" -> intArrayOf(blend(fill, accent, if (dark) 0.10f else 0.07f), fill)
            "clay" -> intArrayOf(blend(fill, Color.WHITE, if (dark) 0.07f else 0.20f), blend(fill, accent, if (dark) 0.08f else 0.06f))
            else -> intArrayOf(fill)
        }
        val orientation = when (family) {
            "glass", "clay" -> GradientDrawable.Orientation.TL_BR
            "nature" -> GradientDrawable.Orientation.TOP_BOTTOM
            else -> GradientDrawable.Orientation.LEFT_RIGHT
        }
        // Android's color-array GradientDrawable constructor requires at least
        // two stops. Presets without a gradient must use the solid-color constructor.
        val surfaceDrawable = (if (colors.size >= 2) {
            GradientDrawable(orientation, colors)
        } else {
            GradientDrawable().apply { setColor(colors.firstOrNull() ?: fill) }
        }).apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radiusDp.coerceAtLeast(0) * density
            val edge = when (family) {
                "paper" -> blend(accent, fill, 0.48f)
                "terminal" -> blend(accent, fill, if (dark) 0.24f else 0.34f)
                "glass" -> blend(Color.WHITE, accent, if (dark) 0.35f else 0.18f)
                "nature" -> blend(accent, fill, 0.52f)
                "retro" -> blend(accent, Color.BLACK, if (dark) 0.08f else 0.20f)
                "clay" -> blend(accent, fill, 0.56f)
                "oled" -> blend(Color.WHITE, fill, if (dark) 0.30f else 0.18f)
                else -> if (dark) Color.rgb(75, 88, 110) else Color.rgb(218, 224, 234)
            }
            val strokeDp = when (family) { "retro" -> 2.0f; "glass", "clay" -> 1.25f; "terminal" -> 1.5f; else -> 0.8f }
            setStroke((strokeDp * density).toInt().coerceAtLeast(1), edge)
        }
        // A square ColorDrawable beneath a rounded gradient paints into the corners.
        // Returning the rounded material alone removes that rectangular underlay.
        return surfaceDrawable
    }

    /**
     * Clip each rounded surface to its own drawable outline. Unrounded layout containers
     * are left untouched so their elevation shadows and intentional overflow are preserved.
     */
    fun applyRoundedClipping(root: View) {
        val roundedBackground = root.background is GradientDrawable ||
            root.background is android.graphics.drawable.RippleDrawable
        if (Build.VERSION.SDK_INT >= 21 && roundedBackground) {
            root.clipToOutline = true
            if (root is ViewGroup) {
                root.clipChildren = true
                root.clipToPadding = true
            }
        }
        if (root is ViewGroup) {
            for (index in 0 until root.childCount) {
                applyRoundedClipping(root.getChildAt(index))
            }
        }
    }

    /**
     * Each theme has its own interaction choreography, not just a recolored system ripple:
     * Swiss precision, paper ink, terminal flash, glass lift, organic give, pixel snap,
     * clay compression and OLED edge-light.
     */
    fun interactionSpec(style: FaarStyle): FaarInteractionSpec = when (style.family) {
        // Press states are intentionally perceptible at phone scale: a clear
        // compression, a visible accent ripple and a short, consistent release.
        "instrument" -> FaarInteractionSpec(92, 10, 0.975f, 0.975f, 0f, 0.5f, 1.5f, 0.96f, 115L)
        "paper" -> FaarInteractionSpec(88, 8, 0.978f, 0.972f, 0f, 1.6f, 0f, 0.92f, 145L)
        "terminal" -> FaarInteractionSpec(138, 4, 0.982f, 0.965f, 1f, 0f, 2.5f, 0.84f, 85L)
        "glass" -> FaarInteractionSpec(112, 22, 0.982f, 0.982f, 0f, -1f, 5f, 0.98f, 155L)
        "nature" -> FaarInteractionSpec(102, 18, 0.974f, 0.968f, 0f, -1.4f, 2f, 0.96f, 165L)
        "retro" -> FaarInteractionSpec(150, 4, 0.965f, 0.965f, 1.5f, 2f, -1f, 0.94f, 72L)
        "clay" -> FaarInteractionSpec(108, 26, 0.968f, 0.952f, 0f, 1.5f, -1f, 0.98f, 150L)
        "oled" -> FaarInteractionSpec(118, 8, 0.974f, 0.974f, 0f, 0f, 2f, 0.92f, 120L)
        else -> FaarInteractionSpec(96, radiusDpFallback(style), 0.975f, 0.975f, 0f, 0f, 1f, 0.96f, 120L)
    }

    private fun radiusDpFallback(style: FaarStyle): Int = style.radiusDp

    /**
     * A page is revealed as a sequence of tactile surfaces, not a static screen swap.
     * Each visual family gets its own motion signature; the content and layout stay native.
     */
    fun animatePageEntrance(root: ViewGroup) {
        if (!animationsEnabled()) return
        val style = selectedStyle(root.context)
        val density = root.resources.displayMetrics.density
        val children = (0 until root.childCount).map { root.getChildAt(it) }
        children.forEachIndexed { index, child ->
            if (child.visibility != View.VISIBLE) return@forEachIndexed
            val distance = when (style.family) {
                "terminal" -> 3f
                "retro" -> 0f
                "glass" -> 13f
                "nature" -> 9f
                "clay" -> 5f
                "paper" -> 11f
                "oled" -> 4f
                else -> 7f
            } * density
            val startScaleX = when (style.family) {
                "clay" -> 0.94f
                "retro" -> 0.97f
                "glass" -> 0.965f
                else -> 0.985f
            }
            val startScaleY = when (style.family) {
                "clay" -> 1.035f
                "retro" -> 0.97f
                else -> startScaleX
            }
            val baseAlpha = child.alpha
            val baseTranslationX = child.translationX
            val baseTranslationY = child.translationY
            val baseScaleX = child.scaleX
            val baseScaleY = child.scaleY
            child.alpha = 0f
            child.translationY = baseTranslationY + distance
            child.scaleX = baseScaleX * startScaleX
            child.scaleY = baseScaleY * startScaleY
            if (style.family == "terminal") child.translationX = baseTranslationX - 2f * density
            val duration = when (style.family) {
                "terminal", "retro" -> 170L
                "paper" -> 290L
                "glass", "nature", "clay" -> 330L
                "oled" -> 220L
                else -> 245L
            }
            val interpolator = when (style.family) {
                "nature", "clay" -> OvershootInterpolator(1.15f)
                "glass" -> android.view.animation.DecelerateInterpolator(1.8f)
                "terminal", "retro" -> android.view.animation.AccelerateDecelerateInterpolator()
                else -> DecelerateInterpolator(1.35f)
            }
            child.animate()
                .alpha(baseAlpha)
                .translationY(baseTranslationY)
                .translationX(baseTranslationX)
                .scaleX(baseScaleX)
                .scaleY(baseScaleY)
                .setStartDelay(index.coerceAtMost(6) * 38L)
                .setDuration(duration)
                .setInterpolator(interpolator)
                .start()
        }
    }

    /** Give the active navigation glyph a small, unmistakable arrival gesture. */
    fun animateNavigationSelection(view: View) {
        if (!animationsEnabled()) return
        val style = selectedStyle(view.context)
        view.animate().cancel()
        view.scaleX = if (style.family == "retro") 0.72f else 0.78f
        view.scaleY = if (style.family == "clay") 1.18f else 0.78f
        view.rotation = if (style.family == "retro") -7f else 0f
        view.alpha = 0.72f
        view.animate()
            .scaleX(1f).scaleY(1f).rotation(0f).alpha(1f)
            .setStartDelay(35L)
            .setDuration(if (style.family == "terminal" || style.family == "retro") 180L else 310L)
            .setInterpolator(if (style.family == "nature" || style.family == "clay") {
                OvershootInterpolator(1.65f)
            } else {
                DecelerateInterpolator(1.6f)
            })
            .start()
    }

    /** Chat bubbles arrive from their speaker's side with a theme-specific tactile finish. */
    fun animateMessageArrival(view: View, fromUser: Boolean) {
        if (!animationsEnabled()) return
        val style = selectedStyle(view.context)
        val density = view.resources.displayMetrics.density
        val offset = when (style.family) {
            "terminal" -> 9f
            "retro" -> 5f
            "glass" -> 24f
            "nature" -> 17f
            "clay" -> 14f
            "paper" -> 19f
            "oled" -> 11f
            else -> 15f
        } * density * if (fromUser) 1f else -1f
        val startScale = when (style.family) {
            "clay", "nature" -> 0.92f
            "glass" -> 0.96f
            "retro" -> 0.94f
            else -> 0.975f
        }
        view.alpha = 0f
        view.translationX = offset
        view.scaleX = startScale
        view.scaleY = startScale
        val interpolator = when (style.family) {
            "clay", "nature" -> OvershootInterpolator(1.25f)
            "terminal", "retro" -> android.view.animation.AccelerateDecelerateInterpolator()
            else -> DecelerateInterpolator(1.45f)
        }
        view.animate()
            .alpha(1f)
            .translationX(0f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(if (style.family == "terminal" || style.family == "retro") 185L else 285L)
            .setInterpolator(interpolator)
            .start()
    }

    /** Apply theme-specific press motion and a shape-matched foreground ripple. */
    fun applyInteractiveFeedback(
        view: View,
        radiusDp: Int,
        accent: Int,
        animatePress: Boolean = true
    ) {
        val style = selectedStyle(view.context)
        val spec = interactionSpec(style)
        val shouldAnimatePress = animatePress && animationsEnabled()
        val density = view.resources.displayMetrics.density
        if (Build.VERSION.SDK_INT >= 21) {
            if (view.background is GradientDrawable) {
                view.clipToOutline = true
                if (view is ViewGroup) {
                    view.clipChildren = true
                    view.clipToPadding = true
                }
            }
            // Never replace a component's own animator: it may encode selection,
            // loading, elevation or platform-specific state transitions.
            if (shouldAnimatePress && view.stateListAnimator == null) {
                // Animate relative to the view's authored state. Disabled buttons often
                // use alpha < 1; resetting to hard-coded 1f would silently re-enable them
                // visually when StateListAnimator enters its default state.
                val baseScaleX = view.scaleX
                val baseScaleY = view.scaleY
                val baseTranslationX = view.translationX
                val baseTranslationY = view.translationY
                val baseTranslationZ = view.translationZ
                val baseAlpha = view.alpha
                val pressed = AnimatorSet().apply {
                    playTogether(
                        ObjectAnimator.ofFloat(view, View.SCALE_X, baseScaleX * spec.pressedScaleX),
                        ObjectAnimator.ofFloat(view, View.SCALE_Y, baseScaleY * spec.pressedScaleY),
                        ObjectAnimator.ofFloat(view, View.TRANSLATION_X, baseTranslationX + spec.pressedTranslationXDp * density),
                        ObjectAnimator.ofFloat(view, View.TRANSLATION_Y, baseTranslationY + spec.pressedTranslationYDp * density),
                        ObjectAnimator.ofFloat(view, View.ALPHA, baseAlpha * spec.pressedAlpha),
                        ObjectAnimator.ofFloat(view, View.TRANSLATION_Z, baseTranslationZ + spec.pressedTranslationZDp * density)
                    )
                    duration = spec.durationMs
                    interpolator = android.view.animation.DecelerateInterpolator()
                }
                val released = AnimatorSet().apply {
                    playTogether(
                        ObjectAnimator.ofFloat(view, View.SCALE_X, baseScaleX),
                        ObjectAnimator.ofFloat(view, View.SCALE_Y, baseScaleY),
                        ObjectAnimator.ofFloat(view, View.TRANSLATION_X, baseTranslationX),
                        ObjectAnimator.ofFloat(view, View.TRANSLATION_Y, baseTranslationY),
                        ObjectAnimator.ofFloat(view, View.ALPHA, baseAlpha),
                        ObjectAnimator.ofFloat(view, View.TRANSLATION_Z, baseTranslationZ)
                    )
                    duration = (spec.durationMs * 1.35f).toLong()
                    interpolator = android.view.animation.DecelerateInterpolator()
                }
                view.stateListAnimator = StateListAnimator().apply {
                    addState(intArrayOf(android.R.attr.state_pressed), pressed)
                    addState(intArrayOf(), released)
                }
            }
        }
        if (Build.VERSION.SDK_INT >= 23 && view.foreground == null) {
            val shapeRadius = minOf(radiusDp.coerceAtLeast(0), spec.maskRadiusDp) * density
            val mask = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = shapeRadius
                setColor(Color.WHITE)
            }
            val ripple = Color.argb(
                spec.rippleAlpha.coerceIn(0, 255),
                Color.red(accent), Color.green(accent), Color.blue(accent)
            )
            view.foreground = android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(ripple), null, mask
            )
        }
    }

    /** Apply the selected theme's interaction language without double-animating nested targets. */
    fun applyThemeInteractions(root: View) {
        val style = selectedStyle(root.context)
        val accent = resolve(root.context).accent

        fun hasClickableDescendant(group: ViewGroup): Boolean {
            for (index in 0 until group.childCount) {
                val child = group.getChildAt(index)
                if (child.isClickable) return true
                if (child is ViewGroup && hasClickableDescendant(child)) return true
            }
            return false
        }

        fun visit(view: View) {
            val isNativeInput = view is android.widget.CompoundButton ||
                view is android.widget.EditText ||
                view is android.widget.AbsSeekBar
            val missingMotion = animationsEnabled() && Build.VERSION.SDK_INT >= 21 && view.stateListAnimator == null
            val missingRipple = Build.VERSION.SDK_INT >= 23 && view.foreground == null
            if (view.isClickable && !isNativeInput && (missingMotion || missingRipple)) {
                // A clickable card may contain its own buttons. Keep the card's ripple,
                // but animate only the innermost clickable target to avoid compounded scale.
                // Existing custom foregrounds and state animators are preserved independently.
                val animate = missingMotion && (view !is ViewGroup || !hasClickableDescendant(view))
                applyInteractiveFeedback(view, style.radiusDp, accent, animate)
            }
            if (view is ViewGroup) {
                for (index in 0 until view.childCount) visit(view.getChildAt(index))
            }
        }
        visit(root)
    }

    fun dialogContext(activity: Activity): Context {
        val palette = resolve(activity)
        val style = if (palette.isDark) R.style.Theme_FAAR_Dialog_Dark else R.style.Theme_FAAR_Dialog_Light
        return android.view.ContextThemeWrapper(activity, style)
    }

    /** Resolve solid fills hidden inside common Android background wrappers. */
    private fun drawableSurfaceColor(drawable: Drawable?, fallback: Int): Int = when (drawable) {
        is ColorDrawable -> drawable.color
        is android.graphics.drawable.GradientDrawable ->
            drawable.color?.defaultColor ?: fallback
        is android.graphics.drawable.RippleDrawable ->
            drawableSurfaceColor(drawable.getDrawable(0), fallback)
        is android.graphics.drawable.LayerDrawable -> {
            // The topmost opaque layer is the visible fill for our button/card surfaces.
            var resolved = fallback
            for (index in drawable.numberOfLayers - 1 downTo 0) {
                val candidate = drawableSurfaceColor(drawable.getDrawable(index), resolved)
                if (candidate != resolved) resolved = candidate
            }
            resolved
        }
        is android.graphics.drawable.InsetDrawable ->
            drawableSurfaceColor(drawable.drawable, fallback)
        is android.graphics.drawable.StateListDrawable ->
            drawableSurfaceColor(drawable.current, fallback)
        else -> fallback
    }

    /**
     * Enforce black/white foregrounds on every native text widget, including controls
     * added after the first render. Transparent children inherit their real parent fill.
     */
    /** Return every known solid/gradient stop that can appear beneath a text widget. */
    private fun compositeSurfaceColor(foreground: Int, background: Int): Int {
        val alpha = Color.alpha(foreground) / 255f
        if (alpha >= 1f) return foreground
        return Color.rgb(
            (Color.red(foreground) * alpha + Color.red(background) * (1f - alpha)).toInt(),
            (Color.green(foreground) * alpha + Color.green(background) * (1f - alpha)).toInt(),
            (Color.blue(foreground) * alpha + Color.blue(background) * (1f - alpha)).toInt()
        )
    }

    internal fun drawableSurfaceColors(drawable: Drawable?, fallback: Int): List<Int> = when (drawable) {
        is ColorDrawable -> listOf(compositeSurfaceColor(drawable.color, fallback))
        is GradientDrawable -> {
            val stops = drawable.colors
            if (stops == null || stops.isEmpty()) {
                listOf(compositeSurfaceColor(drawable.getColor()?.defaultColor ?: fallback, fallback))
            } else {
                stops.take(16).map { compositeSurfaceColor(it, fallback) }
            }
        }
        is android.graphics.drawable.RippleDrawable -> {
            // The ripple is a transient touch-state overlay. Sample its stable content
            // instead of relying on platform color accessors that vary across SDK stubs.
            drawableSurfaceColors(drawable.getDrawable(0), fallback)
        }
        is LayerDrawable -> {
            // Composite each layer over the already-rendered layers beneath it; sampling
            // each layer as an independent opaque surface misjudges translucent overlays.
            var samples = listOf(fallback)
            for (index in 0 until drawable.numberOfLayers) {
                val layer = drawable.getDrawable(index)
                samples = samples.flatMap { underlay -> drawableSurfaceColors(layer, underlay) }
                    .distinct()
                    .take(32)
            }
            samples.ifEmpty { listOf(fallback) }
        }
        is android.graphics.drawable.InsetDrawable ->
            drawableSurfaceColors(drawable.drawable, fallback)
        is android.graphics.drawable.StateListDrawable -> {
            // Bound work while collecting, not after flatMap has already allocated
            // every state/sample combination.
            val states = ArrayList<Int>(32)
            for (index in 0 until drawable.stateCount) {
                for (color in drawableSurfaceColors(drawable.getStateDrawable(index), fallback)) {
                    if (color !in states) states.add(color)
                    if (states.size >= 32) break
                }
                if (states.size >= 32) break
            }
            states.ifEmpty { drawableSurfaceColors(drawable.current, fallback) }
        }
        else -> listOf(fallback)
    }

    private fun visibleForegroundOn(foreground: Int, background: Int): Int {
        val alpha = Color.alpha(foreground) / 255f
        if (alpha >= 1f) return foreground
        return Color.rgb(
            (Color.red(foreground) * alpha + Color.red(background) * (1f - alpha)).toInt(),
            (Color.green(foreground) * alpha + Color.green(background) * (1f - alpha)).toInt(),
            (Color.blue(foreground) * alpha + Color.blue(background) * (1f - alpha)).toInt()
        )
    }

    private fun visibleContrastRatio(foreground: Int, background: Int): Float =
        contrastRatio(visibleForegroundOn(foreground, background), background)

    /** Choose a foreground that contrasts with every sampled stop, including alpha blending. */
    fun readableTextColorForSurfaces(foreground: Int, backgrounds: List<Int>, minimumRatio: Float = 4.5f): Int {
        val samples = backgrounds.ifEmpty { listOf(Color.BLACK) }
        if (samples.all { visibleContrastRatio(foreground, it) >= minimumRatio }) return foreground
        val blackWorst = samples.minOf { contrastRatio(Color.BLACK, it) }
        val whiteWorst = samples.minOf { contrastRatio(Color.WHITE, it) }
        return if (blackWorst >= whiteWorst) Color.BLACK else Color.WHITE
    }

    fun applyTextContrast(root: View, inheritedBackground: Int) =
        applyTextContrast(root, listOf(inheritedBackground))

    private fun applyTextContrast(root: View, inheritedBackgrounds: List<Int>) {
        val fallback = inheritedBackgrounds.firstOrNull() ?: Color.BLACK
        val effectiveBackgrounds = if (root.background == null) inheritedBackgrounds
            else runCatching { drawableSurfaceColors(root.background, fallback) }
                .getOrDefault(inheritedBackgrounds)
        if (root is android.widget.TextView) {
            // Do not rewrite typefaces during a global contrast pass. Repeated
            // Typeface creation can invalidate layouts; authored labels set their
            // selected family when they are created.
            val readable = readableTextColorForSurfaces(root.currentTextColor, effectiveBackgrounds)
            if (readable != root.currentTextColor) root.setTextColor(readable)
            if (root is android.widget.EditText) {
                val readableHint = readableTextColorForSurfaces(root.currentHintTextColor, effectiveBackgrounds)
                if (readableHint != root.currentHintTextColor) root.setHintTextColor(readableHint)
            }
        }
        if (root is ViewGroup) {
            for (index in 0 until root.childCount) {
                applyTextContrast(root.getChildAt(index), effectiveBackgrounds)
            }
        }
    }

    fun contrastRatio(foreground: Int, background: Int): Float {
        val a = Color.luminance(foreground)
        val b = Color.luminance(background)
        return (maxOf(a, b) + 0.05f) / (minOf(a, b) + 0.05f)
    }

    /** Apply the same contrast pass to a Dialog's independent window. Activity decor guards
     * do not cover AlertDialog windows, which otherwise keep platform-default text colors. */
    fun showReadableDialog(dialog: android.app.Dialog) {
        dialog.show()
        applyDialogTextContrast(dialog)
    }

    fun applyDialogTextContrast(dialog: android.app.Dialog) {
        val window = dialog.window ?: return
        val decor = window.decorView
        val fallback = run {
            val value = android.util.TypedValue()
            if (dialog.context.theme.resolveAttribute(android.R.attr.colorBackground, value, true) &&
                value.type in android.util.TypedValue.TYPE_FIRST_COLOR_INT..android.util.TypedValue.TYPE_LAST_COLOR_INT
            ) value.data else resolve(dialog.context).surface
        }
        // Post after show() so AlertDialog has installed its message, buttons and custom view.
        decor.post { applyTextContrast(decor, fallback) }
    }

    fun applyTextContrastWhenLaidOut(activity: Activity, background: Int) {
        val decor = activity.window.decorView
        // A permanent OnGlobalLayoutListener repeatedly walked the entire view tree
        // and rewrote TextView typefaces on every layout. That can create a layout /
        // invalidation feedback loop on real devices. Apply once after the current
        // render; future renders schedule their own pass from the Activity.
        decor.post {
            if (decor.width > 0 && decor.height > 0) {
                applyTextContrast(decor, background)
            } else {
                val observer = decor.viewTreeObserver
                val listener = object : android.view.ViewTreeObserver.OnGlobalLayoutListener {
                    override fun onGlobalLayout() {
                        if (decor.width <= 0 || decor.height <= 0) return
                        val currentObserver = decor.viewTreeObserver
                        if (currentObserver.isAlive) currentObserver.removeOnGlobalLayoutListener(this)
                        applyTextContrast(decor, background)
                    }
                }
                if (observer.isAlive) observer.addOnGlobalLayoutListener(listener)
            }
        }
    }

    fun applyWindow(activity: Activity, palette: FaarPalette) {
        applyTextContrastWhenLaidOut(activity, palette.background)
        activity.window.statusBarColor = palette.background
        activity.window.navigationBarColor = palette.background
        @Suppress("DEPRECATION")
        activity.window.decorView.systemUiVisibility = if (palette.isDark) 0 else (
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        )
        if (Build.VERSION.SDK_INT >= 29) {
            activity.window.isNavigationBarContrastEnforced = false
            activity.window.isStatusBarContrastEnforced = false
        }
    }

    fun animationsEnabled(): Boolean = ValueAnimator.areAnimatorsEnabled()

    /** Apply the shared immersive/keep-awake preferences to every in-app workspace. */
    fun applyDisplayPreferences(activity: Activity) {
        val prefs = activity.getSharedPreferences("faar_settings", android.content.Context.MODE_PRIVATE)
        if (prefs.getBoolean("keep_screen_awake", false)) {
            activity.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            activity.window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        val immersive = prefs.getBoolean("immersive_console", true)
        if (Build.VERSION.SDK_INT >= 30) {
            activity.window.setDecorFitsSystemWindows(false)
            activity.window.insetsController?.let { controller ->
                controller.systemBarsBehavior = android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                if (immersive) controller.hide(android.view.WindowInsets.Type.statusBars() or android.view.WindowInsets.Type.navigationBars())
                else controller.show(android.view.WindowInsets.Type.statusBars() or android.view.WindowInsets.Type.navigationBars())
            }
        } else {
            @Suppress("DEPRECATION")
            val oldFlags = activity.window.decorView.systemUiVisibility
            @Suppress("DEPRECATION")
            val lightFlags = oldFlags and (
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
            )
            @Suppress("DEPRECATION")
            val immersiveFlags = if (immersive) (
                View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            ) else 0
            @Suppress("DEPRECATION")
            activity.window.decorView.systemUiVisibility = lightFlags or immersiveFlags
        }
        if (Build.VERSION.SDK_INT >= 28) {
            val attrs = activity.window.attributes
            attrs.layoutInDisplayCutoutMode = android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT
            activity.window.attributes = attrs
        }
    }
}

