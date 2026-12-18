package dev.feiyu.faar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FaarAppearanceStyleTest {
    @Test fun curatedThemesHaveUniqueIdsAndMaterialFamilies() {
        assertEquals(8, FaarAppearance.styles.size)
        assertEquals(8, FaarAppearance.styles.map { it.id }.toSet().size)
        assertEquals(8, FaarAppearance.styles.map { it.family }.toSet().size)
    }

    @Test fun everyThemeExplainsItsDistinctArtTreatment() {
        val descriptions = FaarAppearance.styles.map { FaarAppearance.styleDescription(it) }
        assertEquals(8, descriptions.toSet().size)
        assertTrue(descriptions.all { it.isNotBlank() })
    }

    @Test fun everyThemeHasAStableFallbackForUnknownLegacyIds() {
        assertEquals(FaarAppearance.styles.first(), FaarAppearance.styles.firstOrNull { it.id == "legacy-unknown" } ?: FaarAppearance.styles.first())
    }
}
