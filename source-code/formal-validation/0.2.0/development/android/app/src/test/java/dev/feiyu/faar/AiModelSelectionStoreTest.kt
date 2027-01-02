package dev.feiyu.faar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class AiModelSelectionStoreTest {
    @Test fun migratesLegacySingleModelAndPreservesExistingModels() {
        assertEquals(listOf("model-old"), AiModelSelectionStore.read(null, "model-old"))
        assertEquals(
            listOf("model-a", "model-b"),
            AiModelSelectionStore.read("""["model-a","model-b","model-a"]""", "legacy-model")
        )
    }

    @Test fun importsTheCompleteCatalogueInOneOperation() {
        val imported = AiModelSelectionStore.mergeCatalog(
            emptyList(), listOf("model-a", "model-b", "model-c")
        )
        assertEquals(listOf("model-a", "model-b", "model-c"), imported)
    }

    @Test fun refreshAddsNewModelsAndPreservesExistingSelectionsWithoutDuplicates() {
        val merged = AiModelSelectionStore.mergeCatalog(
            listOf("legacy-model", "model-a"),
            listOf("model-a", "model-b", "model-c")
        )
        assertEquals(listOf("legacy-model", "model-a", "model-b", "model-c"), merged)
    }

    @Test fun rejectsEmptyOrInvalidCatalogEntries() {
        assertThrows(IllegalArgumentException::class.java) {
            AiModelSelectionStore.mergeCatalog(emptyList(), emptyList())
        }
        assertThrows(IllegalArgumentException::class.java) {
            AiModelSelectionStore.mergeCatalog(emptyList(), listOf("model-a", "bad\nmodel"))
        }
    }

    @Test fun rejectsModelCatalogsAboveTheSafetyLimit() {
        val oversized = (0..200).map { "model-$it" }
        assertThrows(IllegalArgumentException::class.java) {
            AiModelSelectionStore.mergeCatalog(emptyList(), oversized)
        }
    }

    @Test fun encodesAndReadsTheEntireProviderModelList() {
        val encoded = AiModelSelectionStore.encode(listOf("model-a", "model-b", "model-c"))
        assertEquals(listOf("model-a", "model-b", "model-c"), AiModelSelectionStore.read(encoded))
    }
}
