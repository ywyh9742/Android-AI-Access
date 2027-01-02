package dev.feiyu.faar

/** Strict parsing for externally supplied gesture duration values. */
object GestureRequestPolicy {
    fun durationMs(raw: Any?, supplied: Boolean): Long? {
        if (!supplied) return 350L
        val value = when (raw) {
            is Number -> raw.toDouble().takeIf { it.isFinite() && it % 1.0 == 0.0 }?.toLong()
            is String -> raw.toLongOrNull()
            else -> null
        } ?: return null
        return value.takeIf { it in 80L..2000L }
    }
}
