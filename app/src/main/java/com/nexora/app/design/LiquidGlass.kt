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
 *  1. frosted body: white top -> tint -> faint bottom
 *  2. specular highlight: a bright elliptical sheen on the upper area (the "liquid" reflection)
 *  3. lower glow: a soft tint pool at the bottom edge, like light pooling in liquid
 *  4. lit rim: dual-tone edge, bright top-left fading to a thin tinted bottom-right
 *
 * Performance: brushes are built once per size in drawWithCache, no bitmaps, no
 * offscreen layers. Shadows are drawn only for floating chrome (elevation > threshold).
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
    .litRim(shape, tint, alpha = 0.78f, width = 1.dp)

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
    .litRim(shape, tint, alpha = 0.95f, width = 1.2.dp)

private fun Modifier.glassBody(tint: Color, strength: Float): Modifier = drawWithCache {
    val body = Brush.verticalGradient(
        colorStops = arrayOf(
            0.00f to Color.White.copy(alpha = (0.17f * strength).coerceAtMost(1f)),
            0.36f to tint.copy(alpha = (0.11f * strength).coerceAtMost(1f)),
            0.74f to tint.copy(alpha = (0.06f * strength).coerceAtMost(1f)),
            1.00f to Color.White.copy(alpha = 0.04f),
        ),
    )
    // Liquid specular sheen: a bright elliptical highlight near the top-left.
    val sheen = Brush.radialGradient(
        colors = listOf(
            Color.White.copy(alpha = (0.22f * strength).coerceAtMost(0.30f)),
            Color.White.copy(alpha = 0.05f),
            Color.Transparent,
        ),
        center = Offset(size.width * 0.28f, size.height * 0.02f),
        radius = (size.width * 0.85f).coerceAtLeast(1f),
    )
    // Light pooling along the bottom, the way liquid catches colour at its base.
    val pool = Brush.verticalGradient(
        colors = listOf(Color.Transparent, tint.copy(alpha = 0.10f * strength.coerceAtMost(1.2f))),
    )
    onDrawBehind {
        drawRect(body)
        drawRect(sheen, size = size.copy(height = size.height * 0.52f))
        drawRect(pool, topLeft = Offset(0f, size.height * 0.55f), size = size.copy(height = size.height * 0.45f))
    }
}

private fun Modifier.litRim(shape: Shape, tint: Color, alpha: Float, width: Dp): Modifier = border(
    width = width,
    brush = Brush.linearGradient(
        colorStops = arrayOf(
            0.00f to Color.White.copy(alpha = alpha),
            0.22f to Color.White.copy(alpha = alpha * 0.55f),
            0.55f to tint.copy(alpha = alpha * 0.22f),
            1.00f to Color.White.copy(alpha = alpha * 0.10f),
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
