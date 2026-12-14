package com.example.ui.theme

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.graphics.shapes.CornerRounding
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.rectangle
import androidx.graphics.shapes.toPath

/**
 * A rounded rectangle with continuous ("squircle") corners. A plain rounded
 * corner joins a straight edge to a circular arc and shows a seam; this curves
 * the whole corner so the transition is smooth.
 *
 * It is a [CornerBasedShape] so it drops into Material's `Shapes`. The per-corner
 * sizes are ignored in favour of one [radius] because a continuous corner is only
 * well defined when all four match.
 *
 * Building the outline allocates a [RoundedPolygon] and a path, which is far more
 * expensive than a plain rounded rect. During a scroll that cost lands on every
 * card on every frame, so the outline is cached by size and radius. The cache is
 * shared across the (value-equal) shape instances Compose rebuilds, and is
 * bounded so it cannot grow without limit.
 */
class SmoothCornerShape(
    private val radius: Dp,
    private val smoothing: Float = 0.6f
) : CornerBasedShape(
    topStart = CornerSize(radius),
    topEnd = CornerSize(radius),
    bottomEnd = CornerSize(radius),
    bottomStart = CornerSize(radius)
) {
    override fun createOutline(
        size: Size,
        topStart: Float,
        topEnd: Float,
        bottomEnd: Float,
        bottomStart: Float,
        layoutDirection: LayoutDirection
    ): Outline {
        if (size.width <= 0f || size.height <= 0f) {
            return Outline.Rectangle(Rect(0f, 0f, size.width, size.height))
        }
        val r = maxOf(topStart, topEnd, bottomEnd, bottomStart)
            .coerceAtMost(size.minDimension / 2f)
        val key = OutlineKey(size.width, size.height, r, smoothing)

        outlineCache.get(key)?.let { return it }

        val polygon = RoundedPolygon.rectangle(
            width = size.width,
            height = size.height,
            rounding = CornerRounding(radius = r, smoothing = smoothing),
            centerX = size.width / 2f,
            centerY = size.height / 2f
        )
        val outline = Outline.Generic(polygon.toPath().asComposePath())
        outlineCache.put(key, outline)
        return outline
    }

    override fun copy(
        topStart: CornerSize,
        topEnd: CornerSize,
        bottomEnd: CornerSize,
        bottomStart: CornerSize
    ): CornerBasedShape = SmoothCornerShape(radius, smoothing)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SmoothCornerShape) return false
        return radius == other.radius && smoothing == other.smoothing
    }

    override fun hashCode(): Int = 31 * radius.hashCode() + smoothing.hashCode()

    override fun toString(): String = "SmoothCornerShape(radius=$radius, smoothing=$smoothing)"

    private data class OutlineKey(
        val width: Float,
        val height: Float,
        val radius: Float,
        val smoothing: Float
    )

    private companion object {
        // Access-ordered LRU: the hottest (current size) entries survive, and the
        // map is capped so a scroll through many sizes cannot grow it forever.
        val outlineCache = object : LinkedHashMap<OutlineKey, Outline>(64, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<OutlineKey, Outline>): Boolean =
                size > MAX_CACHED_OUTLINES
        }
        private const val MAX_CACHED_OUTLINES = 96
    }
}