package dev.feiyu.faar

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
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


    val styles = listOf(
        FaarStyle("neo-brutalism", "新粗野主义", "neobrutal", 4294929259.toInt(), 0),
        FaarStyle("swiss", "瑞士 / 国际主义", "minimal", 4279900698.toInt(), 0),
        FaarStyle("japanese-editorial", "日系编辑美学", "paper", 4290225434.toInt(), 0),
        FaarStyle("terminal", "终端 / CLI", "terminal", 4292869888.toInt(), 0),
        FaarStyle("glass-retro", "玻璃拟态·复古未来", "glass", 4280571135.toInt(), 18),
        FaarStyle("voxel", "体素美学", "voxel", 4286287674.toInt(), 0),
        FaarStyle("neumorphism", "新拟物化", "soft", 4284711644.toInt(), 22),
        FaarStyle("retro-95", "复古 Windows 95", "retro", 4278222976.toInt(), 0),
        FaarStyle("biophilic", "有机自然", "nature", 4285237854.toInt(), 16),
        FaarStyle("hyperrealism", "3D 超写实", "dimensional", 4287274424.toInt(), 14),
        FaarStyle("vibrant", "鲜艳块状", "vibrant", 4294929259.toInt(), 0),
        FaarStyle("dark-oled", "OLED 暗黑", "oled", 4294967295.toInt(), 0),
        FaarStyle("accessible", "无障碍伦理", "accessible", 4278214604.toInt(), 4),
        FaarStyle("clay", "粘土风", "clay", 4290805840.toInt(), 24),
        FaarStyle("aurora", "极光界面", "aurora", 4279080072.toInt(), 18),
        FaarStyle("retro-futurism", "复古未来", "retrofuture", 4294929309.toInt(), 16),
        FaarStyle("flat", "扁平设计", "flat", 4281635036.toInt(), 4),
        FaarStyle("liquid-glass", "液态玻璃", "glass", 4288317183.toInt(), 20),
        FaarStyle("motion", "动效驱动", "motion", 4293086042.toInt(), 14),
        FaarStyle("micro-interactions", "微交互", "flat", 4283270872.toInt(), 12),
        FaarStyle("inclusive", "包容性设计", "accessible", 4278217556.toInt(), 6),
        FaarStyle("zero-interface", "零界面", "minimal", 4286019447.toInt(), 0),
        FaarStyle("soft-ui", "柔和 UI 进化", "soft", 4284711644.toInt(), 16),
        FaarStyle("neubrutalism", "新粗野 2.0", "neobrutal", 4294929259.toInt(), 0),
        FaarStyle("bento", "便当盒网格", "bento", 4278219235.toInt(), 20),
        FaarStyle("y2k", "Y2K 美学", "y2k", 4294928820.toInt(), 18),
        FaarStyle("cyberpunk", "赛博朋克", "cyberpunk", 4294902015.toInt(), 0),
        FaarStyle("ai-native", "AI 原生界面", "ai", 4284907242.toInt(), 12),
        FaarStyle("memphis", "孟菲斯设计", "memphis", 4283354564.toInt(), 20),
        FaarStyle("vaporwave", "蒸汽波", "vaporwave", 4293435647.toInt(), 18),
        FaarStyle("dimensional", "维度层叠", "dimensional", 4284711644.toInt(), 16),
        FaarStyle("exaggerated-minimalism", "极度极简", "minimal", 4280427042.toInt(), 0),
        FaarStyle("kinetic-type", "动态排版", "kinetic", 4294967295.toInt(), 0),
        FaarStyle("parallax", "视差叙事", "paper", 4287326484.toInt(), 18),
        FaarStyle("swiss-modern", "瑞士现代 2.0", "minimal", 4279308561.toInt(), 0),
        FaarStyle("hud", "科幻 HUD", "hud", 4278233855.toInt(), 0),
        FaarStyle("bento-2", "便当网格 2.0", "bento", 4294916912.toInt(), 20),
        FaarStyle("spatial", "空间计算", "glass", 4287405823.toInt(), 22),
        FaarStyle("eink", "电子墨水", "paper", 4285227602.toInt(), 0),
        FaarStyle("genz", "Z 世代混沌", "genz", 4294957373.toInt(), 24),
        FaarStyle("biomimetic", "仿生有机 2.0", "nature", 4284124002.toInt(), 20),
        FaarStyle("anti-polish", "反精致粗糙", "raw", 4283782485.toInt(), 0),
        FaarStyle("tactile", "触觉数字", "tactile", 4287325512.toInt(), 10),
        FaarStyle("nature-distilled", "自然精粹", "nature", 4284115530.toInt(), 14),
        FaarStyle("cursor", "光标交互", "cursor", 4285357288.toInt(), 12),
        FaarStyle("voice", "语音优先", "voice", 4288522480.toInt(), 16),
        FaarStyle("3d-product", "3D 产品展示", "product", 4280098079.toInt(), 12),
        FaarStyle("gradient-mesh", "渐变网格", "aurora", 4292701131.toInt(), 18),
        FaarStyle("chromatic", "色差 RGB 分裂", "cyberpunk", 4294916971.toInt(), 0),
        FaarStyle("vintage-film", "复古胶片", "paper", 4287326484.toInt(), 10),
    )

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
        "paper", "eink" -> if (dark) Color.rgb(17, 16, 14) else Color.rgb(250, 249, 245)
        "nature" -> if (dark) Color.rgb(15, 22, 18) else Color.rgb(247, 248, 242)
        "terminal", "oled", "cyberpunk", "hud", "vaporwave", "voice", "retrofuture", "y2k", "kinetic" ->
            if (dark) Color.rgb(7, 9, 13) else Color.rgb(242, 245, 249)
        "glass", "aurora", "ai", "cursor" -> if (dark) Color.rgb(13, 15, 27) else Color.rgb(246, 247, 253)
        "clay", "soft", "tactile" -> if (dark) Color.rgb(25, 21, 18) else Color.rgb(250, 242, 232)
        "bento", "product", "dimensional", "voxel", "flat", "motion" ->
            if (dark) Color.rgb(15, 17, 21) else Color.rgb(249, 249, 251)
        "neobrutal", "vibrant", "memphis", "genz", "retro", "raw" ->
            if (dark) Color.rgb(19, 18, 17) else Color.rgb(255, 251, 242)
        else -> if (dark) Color.rgb(12, 12, 12) else Color.rgb(248, 248, 248)
    }

    fun surfaceFor(style: FaarStyle, dark: Boolean): Int = when (style.family) {
        "paper","eink" -> if (dark) Color.rgb(25,23,19) else Color.rgb(250,248,240)
        "nature" -> if (dark) Color.rgb(22,31,25) else Color.rgb(243,240,232)
        "terminal","oled","cyberpunk","hud","vaporwave","voice","retrofuture","y2k","kinetic" ->
            if (dark) Color.rgb(12,14,18) else Color.rgb(238,241,245)
        "glass","aurora","ai","cursor" -> if (dark) Color.rgb(24,25,38) else Color.rgb(241,243,250)
        "clay","soft","tactile" -> if (dark) Color.rgb(39,33,28) else Color.rgb(245,230,213)
        "bento","product","dimensional","voxel","flat","motion" ->
            if (dark) Color.rgb(25,27,31) else Color.rgb(245,245,247)
        "neobrutal","vibrant","memphis","genz","retro","raw" ->
            if (dark) Color.rgb(30,30,30) else Color.rgb(255,250,238)
        else -> if (dark) Color.rgb(17,17,17) else Color.rgb(245,245,245)
    }

    /** Accent used by the UI, adjusted only as much as needed for readable text contrast. */
    fun accentFor(style: FaarStyle, dark: Boolean, surface: Int = surfaceFor(style, dark)): Int {
        val base = when (style.family) {
            "oled","minimal","accessible","raw","kinetic" -> if (dark) Color.WHITE else Color.BLACK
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
        return styles.firstOrNull { it.id == id } ?: styles[1]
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
            muted = if (dark) Color.rgb(180,180,180) else Color.rgb(82,82,82),
            success = if (dark) Color.rgb(91,210,155) else Color.rgb(20,130,82),
            isDark = dark, radiusDp = style.radiusDp
        )
    }

    /** Select readable foreground text for a filled control or accent surface. */
    fun contentColorFor(background: Int): Int =
        if (Color.luminance(background) >= 0.42f) Color.BLACK else Color.WHITE

    fun dialogContext(activity: Activity): Context {
        val palette = resolve(activity)
        val style = if (palette.isDark) R.style.Theme_FAAR_Dialog_Dark else R.style.Theme_FAAR_Dialog_Light
        return android.view.ContextThemeWrapper(activity, style)
    }

    fun applyWindow(activity: Activity, palette: FaarPalette) {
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
