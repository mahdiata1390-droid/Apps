package com.nexora.app.design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * iOS 26 Liquid Glass, native Compose interpretation of Glisse.
 *
 * The SAME material is drawn on every Android version (minSdk 26 and up), so all phones
 * look identical. RenderEffect blur is intentionally NOT used: in Compose it blurs the
 * element's own children (icons/text), not what is behind it, and it is API 31+ only.
 *
 * Glass layers (bottom to top):
 *  1. translucent body: white top -> tint -> faint bottom (frosted look)
 *  2. specular highlight: soft white sheen on the upper part (the "liquid" reflection)
 *  3. lit rim: bright top-left edge fading to the bottom-right
 *
 * Performance: brushes are built once per size in drawWithCache, no bitmaps, no
 * offscreen layers. Shadows are drawn only for floating chrome (elevation > 10dp).
 */
private val FloatingThreshold = 10.dp

fun Modifier.liquidGlass(
    shape: Shape,
    tint: Color = Color.Transparent,
    elevation: Dp = 0.dp,
): Modifier = if (elevation > FloatingThreshold) floatingGlass(shape, tint, elevation)
              else lightGlass(shape, tint)

/** Glass for cards and buttons inside scrolling lists. No shadow. */
fun Modifier.lightGlass(shape: Shape, tint: Color = Color.Transparent): Modifier = this
    .clip(shape)
    .glassBody(tint, strength = 1f)
    .litRim(shape, alpha = 0.72f, width = 1.dp)

/** Glass for floating chrome: bottom bar, sheets, floating buttons. Adds depth shadow. */
fun Modifier.floatingGlass(
    shape: Shape,
    tint: Color = Color.Transparent,
    elevation: Dp = 18.dp,
): Modifier = this
    .shadow(
        elevation = elevation,
        shape = shape,
        ambientColor = tint.copy(alpha = 0.35f),
        spotColor = tint.copy(alpha = 0.55f),
    )
    .clip(shape)
    // Opaque-enough base so content scrolling underneath never makes labels unreadable.
    .background(Color(0xFF16122B).copy(alpha = 0.78f))
    .glassBody(tint, strength = 1.6f)
    .litRim(shape, alpha = 0.92f, width = 1.2.dp)

private fun Modifier.glassBody(tint: Color, strength: Float): Modifier = drawWithCache {
    val body = Brush.verticalGradient(
        colorStops = arrayOf(
            0.00f to Color.White.copy(alpha = (0.14f * strength).coerceAtMost(1f)),
            0.38f to tint.copy(alpha = (0.10f * strength).coerceAtMost(1f)),
            0.75f to tint.copy(alpha = (0.06f * strength).coerceAtMost(1f)),
            1.00f to Color.White.copy(alpha = 0.035f),
        ),
    )
    // Liquid specular sheen: an elliptical highlight across the top 45%.
    val sheen = Brush.radialGradient(
        colors = listOf(Color.White.copy(alpha = 0.16f * strength.coerceAtMost(1.2f)), Color.Transparent),
        center = Offset(size.width * 0.30f, 0f),
        radius = (size.width * 0.75f).coerceAtLeast(1f),
    )
    onDrawBehind {
        drawRect(body)
        drawRect(sheen, size = size.copy(height = size.height * 0.45f))
    }
}

private fun Modifier.litRim(shape: Shape, alpha: Float, width: Dp): Modifier = border(
    width = width,
    brush = Brush.linearGradient(
        colorStops = arrayOf(
            0.00f to Color.White.copy(alpha = alpha),
            0.25f to Color.White.copy(alpha = alpha * 0.55f),
            0.62f to Color.White.copy(alpha = alpha * 0.18f),
            1.00f to Color.White.copy(alpha = alpha * 0.06f),
        ),
        start = Offset.Zero,
        end = Offset(1000f, 1000f),
    ),
    shape = shape,
)

@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape,
    tint: Color = Color.Transparent,
    elevation: Dp = 0.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier.liquidGlass(shape, tint, elevation),
        content = content,
    )
}
