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

    @Test fun eachAddOperationAddsExactlyOneModel() {
        val first = AiModelSelectionStore.addOne(emptyList(), "model-a")
        assertEquals(listOf("model-a"), first)
        val second = AiModelSelectionStore.addOne(first, "model-b")
        assertEquals(listOf("model-a", "model-b"), second)
    }

    @Test fun rejectsDuplicateOrInvalidModelIds() {
        assertThrows(IllegalArgumentException::class.java) {
            AiModelSelectionStore.addOne(listOf("model-a"), "model-a")
        }
        assertThrows(IllegalArgumentException::class.java) {
            AiModelSelectionStore.addOne(emptyList(), " ")
        }
    }

    @Test fun encodesAndReadsTheProviderModelList() {
        val encoded = AiModelSelectionStore.encode(listOf("model-a", "model-b"))
        assertEquals(listOf("model-a", "model-b"), AiModelSelectionStore.read(encoded))
    }
}
