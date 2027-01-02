package dev.feiyu.faar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4

@RunWith(AndroidJUnit4::class)
class CollaborationEvidenceTest {
    @Test
    fun normalizesVersionOneEvidenceIntoReadableSections() {
        val raw = """
            {
              "schemaVersion": 1,
              "summary": "核心结论",
              "claims": [{"claim":"判断 A","evidence":"依据 A","confidence":"high"}],
              "risks": ["风险 A"],
              "unknowns": ["未知 A"],
              "recommendation": "先做验证"
            }
        """.trimIndent()

        val normalized = CollaborationEvidence.normalizeResponse(raw)

        assertTrue(normalized.contains("摘要：核心结论"))
        assertTrue(normalized.contains("判断与依据："))
        assertTrue(normalized.contains("判断 A"))
        assertTrue(normalized.contains("依据：依据 A"))
        assertTrue(normalized.contains("置信度：high"))
        assertTrue(normalized.contains("风险："))
        assertTrue(normalized.contains("未知项："))
        assertTrue(normalized.contains("建议：先做验证"))
    }

    @Test
    fun acceptsJsonWrappedInMarkdownFence() {
        val raw = """
            模型说明：
            ```json
            {"schemaVersion":1,"summary":"结论","claims":[],"risks":[],"unknowns":[],"recommendation":"验证"}
            ```
        """.trimIndent()

        assertTrue(CollaborationEvidence.normalizeResponse(raw).contains("摘要：结论"))
    }

    @Test
    fun malformedPlainTextAndUnknownVersionsFallBackWithoutInventingStructure() {
        val plain = "这是模型返回的普通文本"
        assertEquals(plain, CollaborationEvidence.normalizeResponse(plain))
        val malformed = """{"schemaVersion":1,"summary":"""
        assertEquals(malformed, CollaborationEvidence.normalizeResponse(malformed))
        val unknown = """{"schemaVersion":2,"summary":"future"}"""
        assertEquals(unknown, CollaborationEvidence.normalizeResponse(unknown))
    }

    @Test
    fun boundsClaimsRisksUnknownsAndTotalOutput() {
        val claims = (0..20).joinToString(",") {
            """{"claim":"claim-$it","evidence":"evidence-$it","confidence":"high"}"""
        }
        val risks = (0..20).joinToString(",") { "\"risk-$it\"" }
        val unknowns = (0..20).joinToString(",") { "\"unknown-$it\"" }
        val raw = """{"schemaVersion":1,"summary":"summary","claims":[$claims],"risks":[$risks],"unknowns":[$unknowns],"recommendation":"next"}"""

        val normalized = CollaborationEvidence.normalizeResponse(raw)

        assertTrue(normalized.length <= 24_000)
        assertTrue(normalized.contains("claim-7"))
        assertFalse(normalized.contains("claim-8"))
        assertTrue(normalized.contains("risk-7"))
        assertFalse(normalized.contains("risk-8"))
        assertTrue(normalized.contains("unknown-7"))
        assertFalse(normalized.contains("unknown-8"))
    }
}
