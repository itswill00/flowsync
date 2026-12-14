package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.draw.scale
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

/** Remembers the app-content backdrop that glass surfaces sample behind them. */
@Composable
fun rememberAppBackdrop(): LayerBackdrop = rememberLayerBackdrop()

/** Marks a composable's subtree as the source content the glass samples. */
fun Modifier.appBackdrop(backdrop: LayerBackdrop): Modifier =
    if (isRenderEffectSupported()) layerBackdrop(backdrop) else this

private val GlassIndicator = Color.White.copy(alpha = 0.16f)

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
 * The selected item expands its label out of the icon, exactly like the reference
 * design: unselected items are a touch smaller, the selected one grows and shows
 * its name, all on a spring so switching tabs feels physical.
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
    // Process the sampled page at a lower resolution: fewer pixels through the
    // effect chain, and the blur hides the upscale. Pixel-sized effect params
    // scale with it so the on-screen blur stays the same.
    val backdropScale = 0.4f
    val blurPx = with(density) { 22.dp.toPx() } * backdropScale
    val lensHeightPx = with(density) { 12.dp.toPx() } * backdropScale
    val lensAmountPx = with(density) { 4.dp.toPx() } * backdropScale

    val glassModifier = if (backdrop != null && isRenderEffectSupported()) {
        Modifier.drawBackdrop(
            backdrop = backdrop,
            shape = { shape },
            effects = {
                vibrancy()
                blur(blurPx)
                // Keep the refraction bend but skip the dispersion pass: the
                // chromatic split is the costly shader and barely visible here.
                lens(
                    refractionHeight = lensHeightPx,
                    refractionAmount = lensAmountPx,
                    depthEffect = false,
                    chromaticAberration = false
                )
            },
            highlight = { Highlight.Default },
            shadow = { Shadow.Default },
            backdropScale = backdropScale,
            onDrawSurface = {
                drawRect(color = GlassNavTint, size = size)
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to Color.White.copy(alpha = 0.12f),
                        0.5f to Color.Transparent
                    ),
                    size = size
                )
            }
        )
    } else {
        // No backdrop sample (player, or pre-Android 12): a frosted glass look with
        // a tint, sheen and rim, so the bar still reads as glass rather than flat.
        Modifier
            .clip(shape)
            .background(Color(0xCC12141A))
            .background(
                Brush.verticalGradient(
                    0f to Color.White.copy(alpha = 0.10f),
                    0.5f to Color.Transparent
                )
            )
            .border(
                1.dp,
                Brush.verticalGradient(
                    0f to Color.White.copy(alpha = 0.16f),
                    1f to Color.White.copy(alpha = 0.02f)
                ),
                shape
            )
    }

    Box(modifier = modifier.then(glassModifier)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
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
        targetValue = if (selected) Color.White else Color.White.copy(alpha = 0.62f),
        label = "glassNavColor"
    )
    val bg by animateColorAsState(
        targetValue = if (selected) GlassIndicator else Color.Transparent,
        label = "glassNavBg"
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.94f,
        label = "glassNavScale"
    )

    Pressable(
        onClick = {
            haptics.play(Haptic.Select)
            onClick()
        },
        modifier = Modifier.testTag(tag)
    ) {
        Row(
            modifier = Modifier
                .scale(scale)
                .clip(RoundedCornerShape(percent = 50))
                .background(bg)
                .padding(horizontal = if (selected) 15.dp else 13.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(22.dp)
            )
            AnimatedVisibility(
                visible = selected,
                enter = expandHorizontally(expandFrom = Alignment.Start) + fadeIn(),
                exit = shrinkHorizontally(shrinkTowards = Alignment.Start) + fadeOut()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = label,
                        color = color,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}