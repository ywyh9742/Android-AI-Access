package dev.feiyu.faar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PairedAutomationPolicyTest {
    @Test
    fun allowsTouchOnlyWhenEveryGateIsActive() {
        assertTrue(PairedAutomationPolicy.isAllowed(
            runtimeMasterEnabled = true,
            highPrivilegeEnabled = true,
            consentEnabled = true,
            accessibilityServiceEnabled = true
        ))
        assertNull(PairedAutomationPolicy.blockReason(true, true, true, true))
    }

    @Test
    fun reportsTheFirstMissingGatePrecisely() {
        assertEquals(
            PairedAutomationPolicy.RUNTIME_MASTER_DISABLED,
            PairedAutomationPolicy.blockReason(false, true, true, true)
        )
        assertEquals(
            PairedAutomationPolicy.HIGH_PRIVILEGE_REQUIRED,
            PairedAutomationPolicy.blockReason(true, false, true, true)
        )
        assertEquals(
            PairedAutomationPolicy.CONSENT_REQUIRED,
            PairedAutomationPolicy.blockReason(true, true, false, true)
        )
        assertEquals(
            PairedAutomationPolicy.ACCESSIBILITY_NOT_ENABLED,
            PairedAutomationPolicy.blockReason(true, true, true, false)
        )
    }

    @Test
    fun consentPreferenceAloneNeverMeansTouchIsReady() {
        assertFalse(PairedAutomationPolicy.isAllowed(false, false, true, false))
        assertFalse(PairedAutomationPolicy.isAllowed(true, true, true, false))
    }
    @Test
    fun gestureCapabilityMustBePresentForAutomation() {
        assertEquals(
            PairedAutomationPolicy.ACCESSIBILITY_GESTURES_UNAVAILABLE,
            PairedAutomationPolicy.blockReason(
                runtimeMasterEnabled = true,
                highPrivilegeEnabled = true,
                consentEnabled = true,
                accessibilityServiceEnabled = true,
                accessibilityGesturesAvailable = false
            )
        )
        assertTrue(
            PairedAutomationPolicy.isAllowed(
                runtimeMasterEnabled = true,
                highPrivilegeEnabled = true,
                consentEnabled = true,
                accessibilityServiceEnabled = true,
                accessibilityGesturesAvailable = true
            )
        )
    }

}
