package dev.feiyu.faar

import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class ProviderModelCatalogPersistenceTest {
    @Test fun catalogIsPersistedWithoutCredentialsAndReusedAfterMemoryCacheReset() {
        val context = RuntimeEnvironment.getApplication()
        val preferences = context.getSharedPreferences("faar_ai_model_catalog_cache", Context.MODE_PRIVATE)
        preferences.edit().clear().commit()
        ProviderModelCatalog.clearMemoryCacheForTests()

        var networkCalls = 0
        val first = ProviderModelCatalog.refreshCached(
            context, "persistent-test", "https://catalog.example/v1", "secret-value"
        ) {
            networkCalls++
            listOf("model-a", "model-b")
        }
        assertEquals(listOf("model-a", "model-b"), first.models)
        assertEquals(1, networkCalls)

        ProviderModelCatalog.clearMemoryCacheForTests()
        val cached = ProviderModelCatalog.cached(
            context, "persistent-test", "https://catalog.example/v1", "secret-value"
        ) ?: ProviderModelCatalog.refreshCached(
            context, "persistent-test", "https://catalog.example/v1", "secret-value"
        ) {
            networkCalls++
            listOf("model-a", "model-b")
        }
        assertNotNull(cached)
        assertEquals(listOf("model-a", "model-b"), cached.models)
        assertFalse(cached.stale)
        assertEquals("Adding another model reuses the persisted catalog.", 1, networkCalls)

        assertTrue(preferences.all.keys.none { it.contains("secret-value") })
        assertTrue(preferences.all.values.none { it.toString().contains("secret-value") })
    }

    @Test fun refreshFailureFallsBackToPersistentLastKnownGoodCatalog() {
        val context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences("faar_ai_model_catalog_cache", Context.MODE_PRIVATE)
            .edit().clear().commit()
        ProviderModelCatalog.clearMemoryCacheForTests()

        ProviderModelCatalog.refreshCached(
            context, "persistent-fallback", "https://catalog.example/v1", "another-secret"
        ) { listOf("model-x", "model-y") }
        ProviderModelCatalog.clearMemoryCacheForTests()

        val failed = ProviderModelCatalog.refreshCached(
            context, "persistent-fallback", "https://catalog.example/v1", "another-secret"
        ) { throw IllegalStateException("offline") }
        assertEquals(listOf("model-x", "model-y"), failed.models)
        assertTrue(failed.stale)
        assertEquals("offline", failed.error)
    }
}
