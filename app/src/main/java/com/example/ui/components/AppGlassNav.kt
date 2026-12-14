package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.glass.backdrops.LayerBackdrop
import com.example.ui.glass.backdrops.layerBackdrop
import com.example.ui.glass.backdrops.rememberLayerBackdrop
import com.example.ui.glass.drawBackdrop
import com.example.ui.glass.effects.blur
import com.example.ui.glass.effects.lens
import com.example.ui.glass.effects.vibrancy
import com.example.ui.glass.highlight.Highlight
import com.example.ui.glass.isRenderEffectSupported
import com.example.ui.glass.shadow.Shadow
import com.example.ui.theme.Accent
import com.example.ui.theme.CloudMuted

/** Remembers the app-content backdrop that glass surfaces sample behind them. */
@Composable
fun rememberAppBackdrop(): LayerBackdrop = rememberLayerBackdrop()

/** Marks a composable's subtree as the source content the glass samples. */
fun Modifier.appBackdrop(backdrop: LayerBackdrop): Modifier =
    if (isRenderEffectSupported()) layerBackdrop(backdrop) else this

private val GlassSolidFallback = Color(0xF212141A)

/**
 * The nav pill is a touch more transparent than the flat surfaces, so the
 * blurred page behind it stays visible and it reads as glass.
 */
private val GlassNavTint = Color(0xFF101218).copy(alpha = 0.42f)

/** One destination in the floating nav. */
data class GlassNavItem(
    val label: String,
    val icon: ImageVector,
    val tag: String,
    val selectedIcon: ImageVector = icon
)

/**
 * Floating liquid-glass navigation bar.
 *
 * With a [backdrop] and RenderEffect available (Android 12+) the bar draws a real
 * blurred, refracted sample of the page behind it, with a glass rim and a soft
 * shadow. Without one it falls back to a solid translucent surface.
 *
 * Each item is a fixed icon-over-label stack, so the bar never reflows when the
 * selection changes; the active item is simply tinted with the accent.
 */
@Composable
fun AppGlassNav(
    items: List<GlassNavItem>,
    activeIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    backdrop: LayerBackdrop? = null
) {
    val shape = remember { RoundedCornerShape(percent = 50) }
    val density = LocalDensity.current
    // Process the sampled page at half resolution: a quarter of the pixels, the
    // upscale hidden by the blur. Pixel-sized effect params scale with it so the
    // on-screen blur stays the same.
    val backdropScale = 0.5f
    val blurPx = with(density) { 28.dp.toPx() } * backdropScale
    val lensHeightPx = with(density) { 12.dp.toPx() } * backdropScale
    val lensAmountPx = with(density) { 4.dp.toPx() } * backdropScale

    val glassModifier = if (backdrop != null && isRenderEffectSupported()) {
        Modifier.drawBackdrop(
            backdrop = backdrop,
            shape = { shape },
            effects = {
                vibrancy()
                blur(blurPx)
                lens(
                    refractionHeight = lensHeightPx,
                    refractionAmount = lensAmountPx,
                    depthEffect = true,
                    chromaticAberration = true
                )
            },
            highlight = { Highlight.Default },
            shadow = { Shadow.Default },
            backdropScale = backdropScale,
            onDrawSurface = {
                drawRect(color = GlassNavTint, size = size)
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to Color.White.copy(alpha = 0.10f),
                        0.5f to Color.Transparent
                    ),
                    size = size
                )
            }
        )
    } else {
        Modifier
            .clip(shape)
            .background(GlassSolidFallback)
    }

    Box(modifier = modifier.then(glassModifier)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, item ->
                GlassNavItemView(
                    icon = if (activeIndex == index) item.selectedIcon else item.icon,
                    label = item.label,
                    tag = item.tag,
                    selected = activeIndex == index
                ) { onSelect(index) }
            }
        }
    }
}

@Composable
private fun GlassNavItemView(
    icon: ImageVector,
    label: String,
    tag: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val haptics = rememberHaptics()
    val color by animateColorAsState(
        targetValue = if (selected) Accent else CloudMuted,
        label = "glassNavColor"
    )
    val bg by animateColorAsState(
        targetValue = if (selected) Accent.copy(alpha = 0.14f) else Color.Transparent,
        label = "glassNavBg"
    )

    Pressable(
        onClick = {
            haptics.play(Haptic.Select)
            onClick()
        },
        modifier = Modifier.testTag(tag)
    ) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(bg)
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = label,
                color = color,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}