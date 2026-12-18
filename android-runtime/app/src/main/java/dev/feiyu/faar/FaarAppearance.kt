package dev.feiyu.faar

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.LinearGradient
import android.graphics.Shader
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable
import android.graphics.drawable.ColorDrawable
import android.view.ViewGroup
import android.os.Build
import android.view.View

data class FaarStyle(val id: String, val title: String, val family: String, val accent: Int, val radiusDp: Int)
data class FaarPalette(
    val background: Int, val surface: Int, val accent: Int, val text: Int,
    val muted: Int, val success: Int, val isDark: Boolean, val radiusDp: Int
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


    // Eight curated visual skins share the same component geometry and interaction model.
    // Presets change only the art direction: palette, surface treatment and accent.
    val styles = listOf(
        FaarStyle("swiss", "清晰现代", "instrument", 4279900698.toInt(), 10),
        FaarStyle("japanese-editorial", "纸感编辑", "paper", 4290225434.toInt(), 8),
        FaarStyle("terminal", "终端暗色", "terminal", 4292869888.toInt(), 6),
        FaarStyle("glass-retro", "玻璃未来", "glass", 4280571135.toInt(), 18),
        FaarStyle("biophilic", "自然柔和", "nature", 4285237854.toInt(), 16),
        FaarStyle("retro-95", "复古像素", "retro", 4278222976.toInt(), 4),
        FaarStyle("clay", "柔软材质", "clay", 4290805840.toInt(), 22),
        FaarStyle("dark-oled", "纯粹 OLED", "oled", 4294967295.toInt(), 6)
    )

    fun styleDescription(style: FaarStyle): String = when (style.family) {
        "instrument" -> "仪表级排版 · 石墨与金属层次"
        "paper" -> "纸纹底色 · 编辑式分隔线"
        "terminal" -> "荧光网格 · 终端刻度"
        "glass" -> "半透渐层 · 高光边缘"
        "nature" -> "植物曲线 · 柔和层叠"
        "retro" -> "像素边框 · 方格装饰"
        "clay" -> "柔陶质感 · 双层柔边"
        "oled" -> "纯黑画布 · 极细光边"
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

    /** A subtle family-specific canvas tint makes the selected preset visible beyond its accent chip. */
    fun backgroundFor(style: FaarStyle, dark: Boolean): Int = when (style.family) {
        "instrument" -> if (dark) Color.rgb(10, 17, 27) else Color.rgb(241, 244, 248)
        "paper", "eink" -> if (dark) Color.rgb(22, 21, 19) else Color.rgb(246, 243, 235)
        "nature" -> if (dark) Color.rgb(15, 24, 21) else Color.rgb(239, 243, 235)
        "terminal", "oled", "cyberpunk", "hud", "vaporwave", "voice", "retrofuture", "y2k", "kinetic" ->
            if (dark) Color.rgb(5, 9, 12) else Color.rgb(236, 242, 243)
        "glass", "aurora", "ai", "cursor" -> if (dark) Color.rgb(12, 17, 29) else Color.rgb(239, 242, 249)
        "clay", "soft", "tactile" -> if (dark) Color.rgb(27, 23, 21) else Color.rgb(246, 237, 226)
        "bento", "product", "dimensional", "voxel", "flat", "motion" ->
            if (dark) Color.rgb(15, 18, 22) else Color.rgb(243, 245, 247)
        "neobrutal", "vibrant", "memphis", "genz", "retro", "raw" ->
            if (dark) Color.rgb(20, 19, 18) else Color.rgb(249, 246, 237)
        else -> if (dark) Color.rgb(12, 15, 18) else Color.rgb(242, 244, 246)
    }

    fun surfaceFor(style: FaarStyle, dark: Boolean): Int = when (style.family) {
        "instrument" -> if (dark) Color.rgb(24, 36, 51) else Color.rgb(252, 253, 255)
        "paper","eink" -> if (dark) Color.rgb(34, 31, 26) else Color.rgb(251, 248, 239)
        "nature" -> if (dark) Color.rgb(26, 39, 32) else Color.rgb(248, 247, 239)
        "terminal","oled","cyberpunk","hud","vaporwave","voice","retrofuture","y2k","kinetic" ->
            if (dark) Color.rgb(11, 17, 20) else Color.rgb(247, 250, 249)
        "glass","aurora","ai","cursor" -> if (dark) Color.rgb(22, 30, 46) else Color.rgb(249, 250, 253)
        "clay","soft","tactile" -> if (dark) Color.rgb(43, 35, 30) else Color.rgb(250, 239, 224)
        "bento","product","dimensional","voxel","flat","motion" ->
            if (dark) Color.rgb(26, 31, 37) else Color.rgb(251, 252, 253)
        "neobrutal","vibrant","memphis","genz","retro","raw" ->
            if (dark) Color.rgb(34, 31, 28) else Color.rgb(255, 252, 243)
        else -> if (dark) Color.rgb(20, 25, 30) else Color.rgb(250, 251, 252)
    }

    /** Accent used by the UI, adjusted only as much as needed for readable text contrast. */
    fun accentFor(style: FaarStyle, dark: Boolean, surface: Int = surfaceFor(style, dark)): Int {
        val base = when (style.family) {
            "oled","minimal","accessible","raw","kinetic" -> if (dark) Color.WHITE else Color.BLACK
            "instrument" -> if (dark) Color.rgb(139, 202, 255) else Color.rgb(35, 82, 151)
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
        val id = context.getSharedPreferences("faar_settings", Context.MODE_PRIVATE).getString("ui_style", "swiss") ?: "swiss"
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
            muted = if (dark) Color.rgb(169,184,202) else Color.rgb(91,105,123),
            success = if (dark) Color.rgb(91,210,155) else Color.rgb(20,130,82),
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
    ): Drawable = FaarArtSurfaceDrawable(
        family = style.family,
        fill = fill,
        accent = accent,
        radiusPx = radiusDp.coerceAtLeast(0) * context.resources.displayMetrics.density,
        dark = dark
    )

    fun dialogContext(activity: Activity): Context {
        val palette = resolve(activity)
        val style = if (palette.isDark) R.style.Theme_FAAR_Dialog_Dark else R.style.Theme_FAAR_Dialog_Light
        return android.view.ContextThemeWrapper(activity, style)
    }

    /** Resolve solid fills hidden inside common Android background wrappers. */
    private fun drawableSurfaceColor(drawable: Drawable?, fallback: Int): Int = when (drawable) {
        is ColorDrawable -> drawable.color
        is FaarArtSurfaceDrawable -> drawable.contrastBackground
        is android.graphics.drawable.GradientDrawable ->
            drawable.color?.defaultColor ?: fallback
        is android.graphics.drawable.LayerDrawable -> {
            var resolved = fallback
            for (index in drawable.numberOfLayers - 1 downTo 0) {
                val candidate = drawableSurfaceColor(drawable.getDrawable(index), resolved)
                if (candidate != resolved) resolved = candidate
            }
            resolved
        }
        else -> fallback
    }

    /**
     * Enforce black/white foregrounds on every native text widget, including controls
     * added after the first render. Transparent children inherit their real parent fill.
     */
    fun applyTextContrast(root: View, inheritedBackground: Int) {
        val effectiveBackground = drawableSurfaceColor(root.background, inheritedBackground)
        if (root is android.widget.TextView) {
            root.setTextColor(readableTextColor(root.currentTextColor, effectiveBackground))
            if (root is android.widget.EditText) {
                root.setHintTextColor(readableTextColor(root.currentHintTextColor, effectiveBackground))
            }
        }
        if (root is ViewGroup) {
            for (index in 0 until root.childCount) {
                applyTextContrast(root.getChildAt(index), effectiveBackground)
            }
        }
    }

    fun contrastRatio(foreground: Int, background: Int): Float {
        val a = Color.luminance(foreground)
        val b = Color.luminance(background)
        return (maxOf(a, b) + 0.05f) / (minOf(a, b) + 0.05f)
    }

    private class ContrastGuard(var background: Int) {
        lateinit var listener: android.view.ViewTreeObserver.OnGlobalLayoutListener
    }

    fun applyTextContrastWhenLaidOut(activity: Activity, background: Int) {
        val decor = activity.window.decorView
        val guard = (decor.getTag() as? ContrastGuard) ?: ContrastGuard(background).also { created ->
            created.listener = android.view.ViewTreeObserver.OnGlobalLayoutListener {
                if (decor.width > 0 && decor.height > 0) {
                    applyTextContrast(decor, created.background)
                }
            }
            decor.setTag(created)
            decor.viewTreeObserver.addOnGlobalLayoutListener(created.listener)
        }
        guard.background = background
        // Keep the listener for the Activity lifetime: render() and dialogs can replace
        // the content tree after onCreate/onResume, so a one-shot first-layout pass misses
        // precisely the controls that users later report as same-color text.
        decor.post {
            if (decor.width > 0 && decor.height > 0) applyTextContrast(decor, guard.background)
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


private class FaarArtSurfaceDrawable(
    private val family: String,
    private val fill: Int,
    private val accent: Int,
    private val radiusPx: Float,
    private val dark: Boolean
) : Drawable() {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val boundsRect = RectF()
    private var alphaValue = 255
    val contrastBackground: Int get() = fill

    override fun draw(canvas: Canvas) {
        boundsRect.set(bounds)
        if (boundsRect.isEmpty) return
        val radius = radiusPx.coerceAtMost(minOf(boundsRect.width(), boundsRect.height()) / 2f)
        val clip = Path().apply { addRoundRect(boundsRect, radius, radius, Path.Direction.CW) }
        val save = canvas.save()
        canvas.clipPath(clip)

        val base = when (family) {
            "glass" -> blend(fill, accent, if (dark) 0.16f else 0.10f)
            "clay" -> blend(fill, accent, if (dark) 0.10f else 0.07f)
            "nature" -> blend(fill, accent, if (dark) 0.09f else 0.06f)
            "instrument" -> blend(fill, if (dark) Color.rgb(133, 190, 238) else Color.rgb(44, 84, 132), if (dark) 0.055f else 0.035f)
            else -> fill
        }
        paint.alpha = alphaValue
        paint.shader = when (family) {
            "glass" -> LinearGradient(0f, boundsRect.top, boundsRect.right, boundsRect.bottom,
                blend(base, Color.WHITE, if (dark) 0.08f else 0.42f), base, Shader.TileMode.CLAMP)
            "clay" -> LinearGradient(0f, boundsRect.top, boundsRect.right, boundsRect.bottom,
                blend(base, Color.WHITE, if (dark) 0.06f else 0.24f), blend(base, Color.BLACK, 0.035f), Shader.TileMode.CLAMP)
            "nature" -> LinearGradient(0f, boundsRect.top, 0f, boundsRect.bottom,
                blend(base, accent, 0.08f), base, Shader.TileMode.CLAMP)
            "instrument" -> LinearGradient(0f, boundsRect.top, 0f, boundsRect.bottom,
                blend(base, if (dark) Color.rgb(111, 165, 220) else Color.WHITE, if (dark) 0.12f else 0.30f),
                blend(base, if (dark) Color.BLACK else Color.rgb(196, 207, 220), if (dark) 0.18f else 0.08f), Shader.TileMode.CLAMP)
            else -> null
        }
        canvas.drawRoundRect(boundsRect, radius, radius, paint)
        paint.shader = null

        // A restrained material pass gives even the quiet presets real depth:
        // a soft upper light, a lower falloff and a fine inset rim. Family details
        // below remain distinctive without reducing text contrast.
        val materialInset = (boundsRect.width().coerceAtMost(boundsRect.height()) * 0.012f).coerceAtLeast(1f)
        val highlightAlpha = when (family) {
            "glass" -> if (dark) 34 else 58
            "clay" -> if (dark) 28 else 48
            "instrument" -> if (dark) 42 else 54
            "paper" -> if (dark) 12 else 20
            "terminal", "retro" -> if (dark) 18 else 24
            "oled" -> if (dark) 20 else 12
            else -> if (dark) 22 else 30
        }
        paint.shader = LinearGradient(
            0f, boundsRect.top, 0f, boundsRect.bottom,
            intArrayOf(withAlpha(Color.WHITE, highlightAlpha), Color.TRANSPARENT,
                withAlpha(Color.BLACK, if (dark) 34 else 15)),
            floatArrayOf(0f, 0.58f, 1f), Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(
            boundsRect.left + materialInset, boundsRect.top + materialInset,
            boundsRect.right - materialInset, boundsRect.bottom - materialInset,
            (radius - materialInset).coerceAtLeast(0f),
            (radius - materialInset).coerceAtLeast(0f), paint
        )
        paint.shader = null
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = if (family == "glass" || family == "clay") 1.35f else 0.8f
        paint.color = withAlpha(Color.WHITE, if (dark) 24 else 62)
        canvas.drawRoundRect(
            boundsRect.left + materialInset, boundsRect.top + materialInset,
            boundsRect.right - materialInset, boundsRect.bottom - materialInset,
            (radius - materialInset).coerceAtLeast(0f),
            (radius - materialInset).coerceAtLeast(0f), paint
        )
        paint.style = Paint.Style.FILL

        val unit = (boundsRect.width().coerceAtMost(boundsRect.height()) / 18f).coerceAtLeast(3f)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = when (family) { "retro" -> 2.2f; "clay" -> 1.8f; else -> 1f }
        paint.color = when (family) {
            "paper" -> blend(accent, fill, 0.42f)
            "instrument" -> blend(if (dark) Color.WHITE else Color.BLACK, fill, 0.48f)
            "terminal" -> blend(accent, fill, 0.12f)
            "retro" -> blend(accent, Color.BLACK, if (dark) 0.05f else 0.18f)
            "clay" -> blend(accent, fill, 0.50f)
            "oled" -> blend(Color.WHITE, fill, 0.26f)
            else -> blend(accent, fill, 0.58f)
        }
        canvas.drawRoundRect(boundsRect, radius, radius, paint)
        paint.style = Paint.Style.FILL

        when (family) {
            "instrument" -> {
                paint.color = withAlpha(if (dark) Color.WHITE else Color.BLACK, if (dark) 20 else 18)
                val tick = (unit * 0.7f).coerceAtLeast(2f)
                val inset = unit * 1.5f
                canvas.drawRect(boundsRect.left + inset, boundsRect.top + inset,
                    boundsRect.right - inset, boundsRect.top + inset + 1f, paint)
                canvas.drawRect(boundsRect.left + inset, boundsRect.bottom - inset - 1f,
                    boundsRect.right - inset, boundsRect.bottom - inset, paint)
                var x = boundsRect.left + inset
                while (x < boundsRect.right - inset) {
                    canvas.drawLine(x, boundsRect.top + inset, x, boundsRect.top + inset + tick, paint)
                    x += unit * 2.4f
                }
                paint.color = withAlpha(accent, if (dark) 78 else 92)
                canvas.drawRect(boundsRect.left + inset, boundsRect.top + inset,
                    boundsRect.left + inset + unit * 0.22f, boundsRect.bottom - inset, paint)
            }
            "paper" -> {
                paint.color = withAlpha(accent, if (dark) 22 else 28)
                var y = boundsRect.top + unit * 2.2f
                while (y < boundsRect.bottom) {
                    canvas.drawLine(boundsRect.left + unit, y, boundsRect.right - unit, y, paint)
                    y += unit * 3.4f
                }
                paint.color = withAlpha(accent, 105)
                canvas.drawRect(boundsRect.left, boundsRect.top, boundsRect.left + unit * 0.45f, boundsRect.bottom, paint)
            }
            "terminal" -> {
                paint.color = withAlpha(accent, if (dark) 36 else 22)
                var x = boundsRect.left + unit * 2
                while (x < boundsRect.right) { canvas.drawLine(x, boundsRect.top, x, boundsRect.bottom, paint); x += unit * 3 }
                var y = boundsRect.top + unit * 2
                while (y < boundsRect.bottom) { canvas.drawLine(boundsRect.left, y, boundsRect.right, y, paint); y += unit * 3 }
                paint.color = accent
                canvas.drawRect(boundsRect.left, boundsRect.top, boundsRect.right, boundsRect.top + unit * 0.22f, paint)
            }
            "glass" -> {
                paint.color = withAlpha(Color.WHITE, if (dark) 24 else 82)
                canvas.drawRoundRect(boundsRect.left + unit, boundsRect.top + unit, boundsRect.right - unit, boundsRect.top + unit * 1.4f, unit, unit, paint)
                paint.color = withAlpha(accent, if (dark) 22 else 32)
                canvas.drawCircle(boundsRect.right - unit * 1.5f, boundsRect.top + unit * 1.5f, unit * 2.5f, paint)
            }
            "nature" -> {
                paint.color = withAlpha(accent, if (dark) 28 else 32)
                val path = Path().apply {
                    moveTo(boundsRect.right - unit * 5, boundsRect.bottom)
                    cubicTo(boundsRect.right - unit, boundsRect.bottom - unit * 2, boundsRect.right - unit * 6, boundsRect.top + unit * 2, boundsRect.right, boundsRect.top + unit)
                }
                stroke.color = paint.color; stroke.strokeWidth = unit * 0.18f
                canvas.drawPath(path, stroke)
                canvas.drawCircle(boundsRect.right - unit * 2, boundsRect.bottom - unit * 2, unit * 1.5f, paint)
            }
            "retro" -> {
                val cell = (unit * 0.75f).coerceAtLeast(3f)
                paint.color = withAlpha(accent, if (dark) 42 else 34)
                var x = boundsRect.left
                while (x < boundsRect.right) {
                    canvas.drawRect(x, boundsRect.top, minOf(x + cell, boundsRect.right), minOf(boundsRect.top + cell, boundsRect.bottom), paint)
                    x += cell * 2
                }
                canvas.drawRect(boundsRect.right - cell * 2, boundsRect.bottom - cell, boundsRect.right, boundsRect.bottom, paint)
            }
            "clay" -> {
                paint.color = withAlpha(Color.WHITE, if (dark) 15 else 70)
                canvas.drawRoundRect(boundsRect.left + unit, boundsRect.top + unit, boundsRect.right - unit, boundsRect.bottom - unit, radius * 0.8f, radius * 0.8f, paint)
                paint.color = withAlpha(accent, if (dark) 26 else 22)
                canvas.drawCircle(boundsRect.right - unit * 2, boundsRect.bottom - unit * 2, unit * 2.2f, paint)
            }
            "oled" -> {
                paint.color = withAlpha(Color.WHITE, if (dark) 38 else 24)
                canvas.drawRect(boundsRect.left, boundsRect.top, boundsRect.right, boundsRect.top + 1f, paint)
                canvas.drawRect(boundsRect.left, boundsRect.bottom - 1f, boundsRect.right, boundsRect.bottom, paint)
            }
            else -> {
                paint.color = withAlpha(accent, if (dark) 35 else 28)
                canvas.drawRect(boundsRect.left, boundsRect.top, boundsRect.right, boundsRect.top + 1.5f, paint)
                canvas.drawRect(boundsRect.left, boundsRect.top, boundsRect.left + 2f, boundsRect.bottom, paint)
            }
        }
        canvas.restoreToCount(save)
    }

    private fun blend(a: Int, b: Int, amount: Float): Int {
        val t = amount.coerceIn(0f, 1f)
        return Color.rgb(
            (Color.red(a) * (1f - t) + Color.red(b) * t).toInt(),
            (Color.green(a) * (1f - t) + Color.green(b) * t).toInt(),
            (Color.blue(a) * (1f - t) + Color.blue(b) * t).toInt()
        )
    }
    private fun withAlpha(color: Int, alpha: Int): Int = Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
    override fun setAlpha(alpha: Int) { alphaValue = alpha.coerceIn(0, 255); invalidateSelf() }
    override fun setColorFilter(colorFilter: android.graphics.ColorFilter?) { paint.colorFilter = colorFilter; invalidateSelf() }
    @Deprecated("Deprecated by Android")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}
