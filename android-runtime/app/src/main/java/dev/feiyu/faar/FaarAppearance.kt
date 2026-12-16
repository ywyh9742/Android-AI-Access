package dev.feiyu.faar

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.os.Build
import android.view.View

data class FaarPalette(
    val background: Int,
    val surface: Int,
    val accent: Int,
    val text: Int,
    val muted: Int,
    val success: Int,
    val isDark: Boolean
)

object FaarAppearance {
    fun resolve(context: Context): FaarPalette {
        val selected = context.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
            .getString("appearance", "system") ?: "system"
        val systemDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        val dark = when (selected) {
            "dark" -> true
            "light" -> false
            else -> systemDark
        }
        return if (dark) FaarPalette(
            background = Color.BLACK,
            surface = Color.rgb(18, 18, 18),
            accent = Color.rgb(130, 183, 245),
            text = Color.WHITE,
            muted = Color.rgb(180, 180, 180),
            success = Color.rgb(91, 210, 155),
            isDark = true
        ) else FaarPalette(
            background = Color.WHITE,
            surface = Color.rgb(245, 245, 245),
            accent = Color.rgb(28, 94, 160),
            text = Color.BLACK,
            muted = Color.rgb(82, 82, 82),
            success = Color.rgb(20, 130, 82),
            isDark = false
        )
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
