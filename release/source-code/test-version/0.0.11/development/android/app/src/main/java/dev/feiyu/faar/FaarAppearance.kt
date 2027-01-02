package dev.feiyu.faar

import android.app.Activity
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

data class FaarStyle(val id: String, val title: String, val family: String, val accent: Int, val radiusDp: Int)
data class FaarPalette(
    val background: Int, val surface: Int, val accent: Int, val text: Int,
    val muted: Int, val success: Int, val isDark: Boolean, val radiusDp: Int
)

/** Supplies the colors actually painted by a custom surface to the contrast guard. */
private interface SurfaceColorProvider {
    fun surfaceColors(): List<Int>
}

private class RoundedGradientSurfaceDrawable(
    private val fillColor: Int,
    private val gradientColors: IntArray,
    private val gradientOrientation: GradientDrawable.Orientation,
    private val radiusPx: Float,
    private val borderWidthPx: Int,
    private val borderColor: Int
) : Drawable(), SurfaceColorProvider {
    private val fillPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        style = android.graphics.Paint.Style.FILL
        color = fillColor
    }
    private val gradientPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        style = android.graphics.Paint.Style.FILL
    }
    private val borderPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        style = android.graphics.Paint.Style.STROKE
        strokeWidth = borderWidthPx.toFloat()
        color = borderColor
    }
    private val fillBounds = android.graphics.RectF()
    private val gradientBounds = android.graphics.RectF()
    private val borderBounds = android.graphics.RectF()

    override fun surfaceColors(): List<Int> =
        (listOf(fillColor) + gradientColors.toList()).distinct()

    override fun draw(canvas: android.graphics.Canvas) {
        val b = bounds
        if (b.isEmpty) return

        fillBounds.set(b)
        // Use Canvas primitives instead of framework GradientDrawable rendering.
        canvas.drawRoundRect(fillBounds, radiusPx, radiusPx, fillPaint)

        if (gradientColors.size >= 2) {
            val inset = borderWidthPx / 2f
            gradientBounds.set(
                b.left + inset, b.top + inset,
                b.right - inset, b.bottom - inset
            )
            if (gradientBounds.width() > 0f && gradientBounds.height() > 0f) {
                val innerRadius = (radiusPx - inset).coerceAtLeast(0f)
                gradientPaint.shader = when (gradientOrientation) {
                    GradientDrawable.Orientation.TOP_BOTTOM -> android.graphics.LinearGradient(
                        gradientBounds.centerX(), gradientBounds.top,
                        gradientBounds.centerX(), gradientBounds.bottom,
                        gradientColors, null, android.graphics.Shader.TileMode.CLAMP
                    )
                    GradientDrawable.Orientation.TL_BR -> android.graphics.LinearGradient(
                        gradientBounds.left, gradientBounds.top,
                        gradientBounds.right, gradientBounds.bottom,
                        gradientColors, null, android.graphics.Shader.TileMode.CLAMP
                    )
                    else -> android.graphics.LinearGradient(
                        gradientBounds.left, gradientBounds.centerY(),
                        gradientBounds.right, gradientBounds.centerY(),
                        gradientColors, null, android.graphics.Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRoundRect(gradientBounds, innerRadius, innerRadius, gradientPaint)
                gradientPaint.shader = null
            }
        }

        val halfStroke = borderPaint.strokeWidth / 2f
        borderBounds.set(
            b.left + halfStroke, b.top + halfStroke,
            b.right - halfStroke, b.bottom - halfStroke
        )
        if (borderBounds.width() > 0f && borderBounds.height() > 0f) {
            val borderRadius = (radiusPx - halfStroke).coerceAtLeast(0f)
            canvas.drawRoundRect(borderBounds, borderRadius, borderRadius, borderPaint)
        }
    }

    override fun setAlpha(alpha: Int) {
        val safeAlpha = alpha.coerceIn(0, 255)
        fillPaint.alpha = safeAlpha
        gradientPaint.alpha = safeAlpha
        borderPaint.alpha = safeAlpha
        invalidateSelf()
    }

    override fun setColorFilter(colorFilter: android.graphics.ColorFilter?) {
        fillPaint.colorFilter = colorFilter
        gradientPaint.colorFilter = colorFilter
        borderPaint.colorFilter = colorFilter
        invalidateSelf()
    }

    @Suppress("DEPRECATION")
    override fun getOpacity(): Int = android.graphics.PixelFormat.TRANSLUCENT
}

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
        FaarStyle("japanese-editorial", "纸感编辑", "paper", Color.rgb(151, 83, 48), 8),
        FaarStyle("terminal", "终端绿", "terminal", Color.rgb(34, 196, 130), 6),
        FaarStyle("glass-retro", "极光玻璃", "glass", Color.rgb(91, 125, 255), 18),
        FaarStyle("biophilic", "森境自然", "nature", Color.rgb(54, 139, 94), 16),
        FaarStyle("retro-95", "复古像素", "retro", Color.rgb(214, 78, 62), 4),
        FaarStyle("clay", "柔陶暖调", "clay", Color.rgb(193, 112, 64), 22),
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
        "instrument" -> "清晰层级 · 克制留白 · 精准强调"
        "paper" -> "衬线排版 · 编辑式留白 · 细线分隔"
        "terminal" -> "等宽字形 · 高对比状态色 · 紧凑信息层级"
        "glass" -> "冷色渐层 · 轻边界 · 宽松圆角"
        "nature" -> "圆润字形 · 苔绿层次 · 柔和边界"
        "ai" -> "深空渐层 · 智能科技蓝"
        "soft" -> "薰衣草雾面 · 柔光紫调"
        "product" -> "石墨结构 · 翡翠效率色"
        "retro" -> "等宽字形 · 硬朗边框 · 方正几何"
        "clay" -> "圆润字形 · 暖陶渐层 · 柔和轮廓"
        "oled" -> "纯黑画布 · 高密度排版 · 极简轮廓"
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
        "paper" -> if (dark) Color.rgb(29, 25, 21) else Color.rgb(244, 237, 222)
        "terminal" -> if (dark) Color.rgb(4, 15, 14) else Color.rgb(222, 237, 232)
        "glass" -> if (dark) Color.rgb(12, 17, 34) else Color.rgb(230, 236, 250)
        "nature" -> if (dark) Color.rgb(14, 27, 22) else Color.rgb(231, 239, 228)
        "retro" -> if (dark) Color.rgb(26, 19, 20) else Color.rgb(244, 230, 216)
        "clay" -> if (dark) Color.rgb(31, 23, 20) else Color.rgb(244, 225, 210)
        "oled" -> if (dark) Color.BLACK else Color.rgb(232, 236, 240)
        else -> if (dark) Color.rgb(13, 18, 28) else Color.rgb(244, 246, 250)
    }

    fun surfaceFor(style: FaarStyle, dark: Boolean): Int = when (style.family) {
        "instrument" -> if (dark) Color.rgb(25, 32, 45) else Color.WHITE
        "paper" -> if (dark) Color.rgb(38, 31, 25) else Color.rgb(252, 247, 235)
        "terminal" -> if (dark) Color.rgb(9, 24, 22) else Color.rgb(241, 249, 245)
        "glass" -> if (dark) Color.rgb(24, 34, 56) else Color.rgb(247, 249, 255)
        "nature" -> if (dark) Color.rgb(25, 41, 33) else Color.rgb(246, 249, 239)
        "retro" -> if (dark) Color.rgb(43, 30, 29) else Color.rgb(255, 244, 230)
        "clay" -> if (dark) Color.rgb(48, 36, 29) else Color.rgb(251, 237, 222)
        "oled" -> if (dark) Color.rgb(7, 9, 12) else Color.rgb(247, 249, 251)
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
        val colors = when (family) {
            "glass" -> intArrayOf(blend(fill, Color.WHITE, if (dark) 0.10f else 0.30f), blend(fill, accent, if (dark) 0.12f else 0.07f), fill)
            "nature" -> intArrayOf(blend(fill, accent, if (dark) 0.10f else 0.07f), fill)
            "clay" -> intArrayOf(blend(fill, Color.WHITE, if (dark) 0.07f else 0.20f), blend(fill, accent, if (dark) 0.08f else 0.06f), fill)
            else -> intArrayOf(fill)
        }
        val orientation = when (family) {
            "glass", "clay" -> GradientDrawable.Orientation.TL_BR
            "nature" -> GradientDrawable.Orientation.TOP_BOTTOM
            else -> GradientDrawable.Orientation.LEFT_RIGHT
        }
        val radiusPx = radiusDp.coerceAtLeast(0) * density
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
        val strokeWidth = (strokeDp * density).toInt().coerceAtLeast(1)

        if (colors.size >= 2) {
            // The solid native fill is authoritative; the gradient is decorative.
            // This avoids depending on LayerDrawable child compositing or shader alpha.
            return RoundedGradientSurfaceDrawable(
                fillColor = fill,
                gradientColors = colors,
                gradientOrientation = orientation,
                radiusPx = radiusPx,
                borderWidthPx = strokeWidth,
                borderColor = edge
            )
        }

        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radiusPx
            setColor(colors.firstOrNull() ?: fill)
            setStroke(strokeWidth, edge)
        }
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

    internal fun drawableSurfaceColors(drawable: Drawable?, fallback: Int): List<Int> =
        if (drawable is SurfaceColorProvider) {
            drawable.surfaceColors().map { compositeSurfaceColor(it, fallback) }.distinct()
                .ifEmpty { listOf(fallback) }
        } else when (drawable) {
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
}

