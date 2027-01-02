package dev.feiyu.faar

import android.content.ComponentName
import android.provider.Settings
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.xmlpull.v1.XmlPullParser
import android.accessibilityservice.AccessibilityServiceInfo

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
    fun recognizesAndroidShortFlattenedComponentNames() {
        val expected = "dev.feiyu.faar/dev.feiyu.faar.FaarAccessibilityService"
        assertTrue(FaarAccessibilityService.isComponentEnabledInSettings(
            "com.example.other/com.example.other.AccessibilityService:dev.feiyu.faar/.FaarAccessibilityService",
            expected
        ))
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
    fun accessibilityServiceMetadataDeclaresWindowReadAndGestureCapabilities() {
        val context = RuntimeEnvironment.getApplication()
        val parser = context.resources.getXml(R.xml.faar_accessibility_service)
        var found = false
        while (parser.eventType != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG && parser.name == "accessibility-service") {
                val namespace = "http://schemas.android.com/apk/res/android"
                assertTrue(parser.getAttributeBooleanValue(namespace, "canRetrieveWindowContent", false))
                assertTrue(parser.getAttributeBooleanValue(namespace, "canPerformGestures", false))
                val flags = parser.getAttributeIntValue(namespace, "accessibilityFlags", 0)
                // The XML enum flagDefault maps to bit 0x1; FLAG_DEFAULT is not exposed by the public SDK.
                assertTrue(flags and 0x1 != 0)
                assertTrue(flags and AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS != 0)
                assertTrue(flags and AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS != 0)
                found = true
                break
            }
            parser.next()
        }
        assertTrue(found)
        parser.close()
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
