package dev.feiyu.faar

import android.content.ComponentName
import android.provider.Settings
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class AccessibilityServiceSettingsStateTest {
    @Test
    fun recognizesTheExactEnabledServiceComponentAmongMultipleEntries() {
        val component = "dev.feiyu.faar/dev.feiyu.faar.FaarAccessibilityService"
        val other = "com.example.other/com.example.other.AccessibilityService"
        assertTrue(
            FaarAccessibilityService.isComponentEnabledInSettings(
                "$other:$component", component
            )
        )
    }

    @Test
    fun rejectsMissingOrDifferentServiceComponents() {
        val component = "dev.feiyu.faar/dev.feiyu.faar.FaarAccessibilityService"
        assertFalse(FaarAccessibilityService.isComponentEnabledInSettings(null, component))
        assertFalse(FaarAccessibilityService.isComponentEnabledInSettings("", component))
        assertFalse(
            FaarAccessibilityService.isComponentEnabledInSettings(
                "com.example.other/com.example.other.AccessibilityService", component
            )
        )
    }

    @Test
    fun readsTheAndroidSecureSettingsServiceList() {
        val context = RuntimeEnvironment.getApplication()
        val component = ComponentName(context, FaarAccessibilityService::class.java).flattenToString()
        Settings.Secure.putString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
            component
        )
        assertTrue(FaarAccessibilityService.isEnabledInSystemSettings(context))
        Settings.Secure.putString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
            ""
        )
        assertFalse(FaarAccessibilityService.isEnabledInSystemSettings(context))
    } 
    @Test
    fun gestureCoordinatesUseRealDisplayBoundsAndRejectNonFiniteValues() {
        assertTrue(FaarAccessibilityService.isWithinDisplay(0f, 0f, 1080, 2400))
        assertTrue(FaarAccessibilityService.isWithinDisplay(1079.9f, 2399.9f, 1080, 2400))
        assertFalse(FaarAccessibilityService.isWithinDisplay(1080f, 1200f, 1080, 2400))
        assertFalse(FaarAccessibilityService.isWithinDisplay(500f, 2400f, 1080, 2400))
        assertFalse(FaarAccessibilityService.isWithinDisplay(Float.NaN, 10f, 1080, 2400))
        assertFalse(FaarAccessibilityService.isWithinDisplay(Float.POSITIVE_INFINITY, 10f, 1080, 2400))
    }

}
