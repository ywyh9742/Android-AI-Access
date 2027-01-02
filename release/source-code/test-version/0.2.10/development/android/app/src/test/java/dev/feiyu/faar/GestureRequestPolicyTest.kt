package dev.feiyu.faar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GestureRequestPolicyTest {
    @Test
    fun usesSafeDefaultOnlyWhenDurationIsOmitted() {
        assertEquals(350L, GestureRequestPolicy.durationMs(null, supplied = false))
        assertNull(GestureRequestPolicy.durationMs(null, supplied = true))
    }

    @Test
    fun acceptsOnlyIntegralDurationsWithinAndroidGestureBounds() {
        assertEquals(80L, GestureRequestPolicy.durationMs(80, supplied = true))
        assertEquals(350L, GestureRequestPolicy.durationMs("350", supplied = true))
        assertEquals(2000L, GestureRequestPolicy.durationMs(2000L, supplied = true))
        assertNull(GestureRequestPolicy.durationMs(79, supplied = true))
        assertNull(GestureRequestPolicy.durationMs(2001, supplied = true))
        assertNull(GestureRequestPolicy.durationMs(350.5, supplied = true))
        assertNull(GestureRequestPolicy.durationMs("NaN", supplied = true))
        assertNull(GestureRequestPolicy.durationMs(true, supplied = true))
    }
}
