package dev.feiyu.faar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AiProviderCatalogTest {
    @Test
    fun providerIdsAreUniqueAndLabelsCoverEveryProvider() {
        assertEquals(AiProviderCatalog.ids.size, AiProviderCatalog.ids.toSet().size)
        assertEquals(AiProviderCatalog.ids.toSet(), AiProviderCatalog.names.keys)
        assertTrue(AiProviderCatalog.ids.containsAll(listOf("deepseek", "qwen", "baidu", "zhipu", "moonshot", "siliconflow", "volcengine", "tencent", "openai", "anthropic", "gemini", "custom")))
    }

    @Test
    fun qianfanIsIncludedInTheSameProviderRegistryAsChatAndStatus() {
        val qianfan = AiProviderCatalog.providers.single { it.id == "baidu" }
        assertEquals("百度智能云千帆", qianfan.name)
        assertEquals("平台专用 / 兼容接口", qianfan.protocol)
    }
}
