package dev.feiyu.faar

import org.junit.Assert.*
import org.junit.Test

class SemanticActionPolicyTest {
    private fun node(
        id: Int, parent: Int = -1, text: String = "", description: String = "",
        clickable: Boolean = false, scrollable: Boolean = false,
        bounds: SemanticActionPolicy.Bounds = SemanticActionPolicy.Bounds(0, 0, 200, 100),
        editable: Boolean = false, password: Boolean = false
    ) = SemanticActionPolicy.Node(id, parent, text, description, bounds, clickable, scrollable,
        enabled = true, visible = true, editable = editable, password = password)

    @Test fun exactLabelWinsOverPartialMatchesAndUsesClickableParent() {
        val nodes = listOf(
            node(0, text = "设置页面", clickable = true),
            node(1, parent = 2, text = "设置"),
            node(2, clickable = true)
        )
        val result = SemanticActionPolicy.resolveTap(nodes, "设置")
        assertTrue(result is SemanticActionPolicy.Resolution.Found)
        assertEquals(2, (result as SemanticActionPolicy.Resolution.Found).nodeId)
    }

    @Test fun duplicateExactLabelsAreAmbiguousInsteadOfGuessing() {
        val nodes = listOf(
            node(0, text = "确定", clickable = true),
            node(1, text = "确定", clickable = true, bounds = SemanticActionPolicy.Bounds(210, 0, 410, 100))
        )
        assertTrue(SemanticActionPolicy.resolveTap(nodes, "确定") is SemanticActionPolicy.Resolution.Ambiguous)
    }

    @Test fun editableAndPasswordNodesAreNeverChosenAsTapTargets() {
        val nodes = listOf(
            node(0, text = "密码", clickable = true, editable = true),
            node(1, text = "验证码", clickable = true, password = true)
        )
        assertSame(SemanticActionPolicy.Resolution.NotFound, SemanticActionPolicy.resolveTap(nodes, "密码"))
        assertSame(SemanticActionPolicy.Resolution.NotFound, SemanticActionPolicy.resolveTap(nodes, "验证码"))
    }

    @Test fun targetScrollResolvesToNearestScrollableAncestor() {
        val nodes = listOf(
            node(0, parent = 1, text = "消息列表"),
            node(1, scrollable = true, bounds = SemanticActionPolicy.Bounds(10, 20, 390, 780))
        )
        val result = SemanticActionPolicy.resolveScroll(nodes, "消息列表")
        assertTrue(result is SemanticActionPolicy.Resolution.Found)
        assertEquals(1, (result as SemanticActionPolicy.Resolution.Found).nodeId)
    }

    @Test fun downScrollMovesFingerUpAndAmountChangesTravelDistance() {
        val bounds = SemanticActionPolicy.Bounds(0, 100, 400, 900)
        val small = SemanticActionPolicy.scrollPath(bounds, "down", "small")!!
        val large = SemanticActionPolicy.scrollPath(bounds, "down", "large")!!
        assertTrue(small.y1 > small.y2)
        assertTrue(large.y1 > large.y2)
        assertTrue(large.y1 - large.y2 > small.y1 - small.y2)
        assertTrue(small.x1 in bounds.left until bounds.right)
        assertTrue(small.y1 in bounds.top until bounds.bottom)
    }

    @Test fun missingScrollableRegionHasNoImplicitTarget() {
        assertSame(SemanticActionPolicy.Resolution.NotFound,
            SemanticActionPolicy.resolveScroll(listOf(node(0, text = "普通文字")), ""))
    }
}
