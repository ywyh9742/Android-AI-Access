package dev.feiyu.faar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AiToolSchemasTest {
    @Test
    fun controlDagSchemaOnlyAdvertisesCurrentlyAllowedActions() {
        val restricted = AiToolSchemas.controlDagSchema(allowIntents = false, allowGestures = true)
        val restrictedActions = restricted.getJSONObject("properties")
            .getJSONObject("steps").getJSONObject("items")
            .getJSONObject("properties").getJSONObject("action").getJSONArray("enum")
        assertEquals(2, restrictedActions.length())
        assertEquals("android_tap", restrictedActions.getString(0))
        assertEquals("android_swipe", restrictedActions.getString(1))

        val open = AiToolSchemas.controlDagSchema(allowIntents = true, allowGestures = true)
        val actions = open.getJSONObject("properties").getJSONObject("steps")
            .getJSONObject("items").getJSONObject("properties")
            .getJSONObject("action").getJSONArray("enum")
        assertEquals(4, actions.length())
        assertFalse(open.getBoolean("additionalProperties"))
    }

    @Test
    fun semanticUiToolsUseLabelsAndBoundedScrollVocabulary() {
        val tap = AiToolSchemas.semanticTapSchema()
        val tapTarget = tap.getJSONObject("properties").getJSONObject("target")
        assertEquals(120, tapTarget.getInt("maxLength"))
        assertFalse(tap.getJSONArray("required").toString().contains("target"))
        assertTrue(tap.getJSONObject("properties").has("frameTimestampMs"))
        assertTrue(tap.getJSONObject("properties").has("screenWidthPx"))

        val scroll = AiToolSchemas.semanticScrollSchema()
        val properties = scroll.getJSONObject("properties")
        assertEquals(4, properties.getJSONObject("direction").getJSONArray("enum").length())
        assertEquals(3, properties.getJSONObject("amount").getJSONArray("enum").length())
        assertFalse(scroll.getJSONArray("required").toString().contains("target"))
        assertFalse(scroll.getBoolean("additionalProperties"))
    }

    @Test
    fun allToolArgumentSchemasRejectUnexpectedProperties() {
        val schemas = listOf(
            AiToolSchemas.emptyObjectSchema(),
            AiToolSchemas.webSearchSchema(),
            AiToolSchemas.nativeReadSchema(),
            AiToolSchemas.speechSchema(),
            AiToolSchemas.coordinateSchema("x", "y"),
            AiToolSchemas.swipeSchema(),
            AiToolSchemas.semanticTapSchema(),
            AiToolSchemas.semanticScrollSchema(),
            AiToolSchemas.objectSchema("packageName", "string", "Exact package", true),
            AiToolSchemas.enumObjectSchema("page", listOf("wifi"), "Settings page")
        )
        assertTrue(schemas.all { !it.getBoolean("additionalProperties") })
    }
}
