package dev.feiyu.faar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CoordinateConverterTest {
    @Test fun normalizedCoordinatesScaleToCurrentDisplayDimensions() {
        assertEquals(540 to 1200, CoordinateConverter.normalizedToAbsolute(500, 500, 1080, 2400))
        assertEquals(0 to 0, CoordinateConverter.normalizedToAbsolute(0, 0, 1080, 2400))
    }

    @Test fun upperBoundRemainsInsideDisplay() {
        assertEquals(1078 to 2397, CoordinateConverter.normalizedToAbsolute(999, 999, 1080, 2400))
    }

    @Test fun rejectsOutOfRangeCoordinatesAndInvalidDimensions() {
        assertThrows(IllegalArgumentException::class.java) {
            CoordinateConverter.normalizedToAbsolute(1000, 500, 1080, 2400)
        }
        assertThrows(IllegalArgumentException::class.java) {
            CoordinateConverter.normalizedToAbsolute(500, 500, 0, 2400)
        }
    }
}
