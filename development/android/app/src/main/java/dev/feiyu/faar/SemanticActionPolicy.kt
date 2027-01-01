package dev.feiyu.faar

import org.json.JSONArray
import java.util.Locale

/** Resolves natural-language UI targets against one fresh Accessibility snapshot. */
object SemanticActionPolicy {
    data class Bounds(val left: Int, val top: Int, val right: Int, val bottom: Int) {
        val width: Int get() = right - left
        val height: Int get() = bottom - top
        val area: Long get() = width.toLong().coerceAtLeast(0L) * height.toLong().coerceAtLeast(0L)
        val isUsable: Boolean get() = width > 8 && height > 8
        fun contains(x: Int, y: Int): Boolean = x >= left && x < right && y >= top && y < bottom
    }

    data class Node(
        val id: Int,
        val parentId: Int,
        val text: String,
        val description: String,
        val bounds: Bounds,
        val clickable: Boolean,
        val scrollable: Boolean,
        val enabled: Boolean,
        val visible: Boolean,
        val editable: Boolean,
        val password: Boolean
    )

    sealed class Resolution {
        data class Found(val nodeId: Int, val label: String, val bounds: Bounds) : Resolution()
        data class Ambiguous(val labels: List<String>) : Resolution()
        object NotFound : Resolution()
    }

    data class SwipePath(val x1: Int, val y1: Int, val x2: Int, val y2: Int)

    fun parseNodes(array: JSONArray): List<Node> = buildList {
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index) ?: continue
            val rect = item.optJSONObject("bounds") ?: continue
            val bounds = Bounds(
                rect.optInt("left"), rect.optInt("top"),
                rect.optInt("right"), rect.optInt("bottom")
            )
            add(Node(
                id = item.optInt("id", index),
                parentId = item.optInt("parentId", -1),
                text = item.optString("text", ""),
                description = item.optString("contentDescription", ""),
                bounds = bounds,
                clickable = item.optBoolean("clickable", false),
                scrollable = item.optBoolean("scrollable", false),
                enabled = item.optBoolean("enabled", false),
                visible = item.optBoolean("visible", true),
                editable = item.optBoolean("editable", false),
                password = item.optBoolean("password", false)
            ))
        }
    }

    fun resolveTap(nodes: List<Node>, query: String): Resolution {
        val normalizedQuery = normalize(query)
        if (normalizedQuery.isBlank() || normalizedQuery.length > 120) return Resolution.NotFound
        val byId = nodes.associateBy { it.id }
        val candidates = matchingNodes(nodes, normalizedQuery)
        val exactTargets = clickableAncestors(candidates.filter { matchesExactly(it, normalizedQuery) }, byId)
        val targets = if (exactTargets.isNotEmpty()) exactTargets
            else clickableAncestors(candidates.filter { matchesPartially(it, normalizedQuery) }, byId)
        return collapse(targets)
    }

    /** Resolve a model-selected normalized screenshot point to one unique clickable node. */
    fun resolveTapAt(nodes: List<Node>, x: Int, y: Int): Resolution {
        val byId = nodes.associateBy { it.id }
        val hitNodes = nodes.filter {
            it.visible && it.enabled && !it.editable && !it.password && it.bounds.isUsable &&
                it.bounds.contains(x, y)
        }
        val targets = clickableAncestors(hitNodes, byId).distinctBy { it.id }
        if (targets.isEmpty()) return Resolution.NotFound
        val smallestArea = targets.minOf { it.bounds.area }
        return collapse(targets.filter { it.bounds.area == smallestArea })
    }

    fun resolveScroll(nodes: List<Node>, target: String = ""): Resolution {
        val byId = nodes.associateBy { it.id }
        val query = normalize(target)
        if (query.isNotBlank()) {
            if (query.length > 120) return Resolution.NotFound
            val candidates = matchingNodes(nodes, query)
            val exact = scrollableAncestors(candidates.filter { matchesExactly(it, query) }, byId)
            val targets = if (exact.isNotEmpty()) exact
                else scrollableAncestors(candidates.filter { matchesPartially(it, query) }, byId)
            return collapse(targets)
        }

        val scrollables = nodes.filter {
            it.visible && it.enabled && it.scrollable && it.bounds.isUsable
        }
        if (scrollables.isEmpty()) return Resolution.NotFound
        val maxArea = scrollables.maxOf { it.bounds.area }
        val largest = scrollables.filter { it.bounds.area == maxArea }
        return collapse(largest.map { it })
    }

    /** A direction describes content movement, not finger movement. */
    fun scrollPath(bounds: Bounds, direction: String, amount: String): SwipePath? {
        if (!bounds.isUsable) return null
        val travel = when (amount.lowercase(Locale.ROOT)) {
            "small" -> 220
            "medium" -> 420
            "large" -> 650
            else -> return null
        }
        val half = travel / 2
        val startX: Int
        val startY: Int
        val endX: Int
        val endY: Int
        when (direction.lowercase(Locale.ROOT)) {
            "down" -> {
                startX = 500; endX = 500
                startY = 500 + half; endY = 500 - half
            }
            "up" -> {
                startX = 500; endX = 500
                startY = 500 - half; endY = 500 + half
            }
            "left" -> {
                startY = 500; endY = 500
                startX = 500 + half; endX = 500 - half
            }
            "right" -> {
                startY = 500; endY = 500
                startX = 500 - half; endX = 500 + half
            }
            else -> return null
        }
        val p1 = CoordinateConverter.normalizedToAbsolute(startX, startY, bounds.width, bounds.height)
        val p2 = CoordinateConverter.normalizedToAbsolute(endX, endY, bounds.width, bounds.height)
        return SwipePath(bounds.left + p1.first, bounds.top + p1.second,
            bounds.left + p2.first, bounds.top + p2.second)
    }

    fun fallbackContentBounds(width: Int, height: Int): Bounds? {
        if (width <= 0 || height <= 0) return null
        val top = (height * 0.12f).toInt()
        val bottom = (height * 0.88f).toInt()
        return Bounds(0, top, width, bottom).takeIf { it.isUsable }
    }

    private fun matchingNodes(nodes: List<Node>, query: String): List<Node> =
        nodes.filter { node ->
            node.visible && node.enabled && !node.editable && !node.password && node.bounds.isUsable &&
                (matchesExactly(node, query) || matchesPartially(node, query))
        }

    private fun matchesExactly(node: Node, query: String): Boolean =
        labels(node).any { normalize(it) == query }

    private fun matchesPartially(node: Node, query: String): Boolean =
        labels(node).any { val label = normalize(it); label.isNotBlank() && label.contains(query) }

    private fun labels(node: Node): List<String> = listOf(node.text, node.description).filter { it.isNotBlank() }

    private fun clickableAncestors(candidates: List<Node>, byId: Map<Int, Node>): List<Node> =
        candidates.mapNotNull { nearestAncestor(it, byId) { node -> node.clickable } }

    private fun scrollableAncestors(candidates: List<Node>, byId: Map<Int, Node>): List<Node> =
        candidates.mapNotNull { nearestAncestor(it, byId) { node -> node.scrollable } }

    private fun nearestAncestor(
        start: Node,
        byId: Map<Int, Node>,
        predicate: (Node) -> Boolean
    ): Node? {
        var current: Node? = start
        var depth = 0
        while (current != null && depth <= 10) {
            if (current.visible && current.enabled && current.bounds.isUsable && predicate(current)) return current
            current = byId[current.parentId]
            depth++
        }
        return null
    }

    private fun collapse(nodes: List<Node>): Resolution {
        val unique = nodes.distinctBy { it.id }
        return when (unique.size) {
            0 -> Resolution.NotFound
            1 -> unique.single().let { Resolution.Found(it.id, (it.text.ifBlank { it.description }).take(100), it.bounds) }
            else -> Resolution.Ambiguous(unique.map { (it.text.ifBlank { it.description }).ifBlank { "未命名控件" }.take(60) }.distinct())
        }
    }

    private fun normalize(value: String): String =
        value.trim().lowercase(Locale.ROOT).replace(Regex("\\s+"), "")
}
