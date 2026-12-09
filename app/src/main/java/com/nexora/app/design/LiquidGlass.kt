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

private val FloatingThreshold = 10.dp

fun Modifier.liquidGlass(shape: Shape, tint: Color = Color.Transparent, elevation: Dp = 0.dp): Modifier =
    if (elevation > FloatingThreshold) floatingGlass(shape, tint, elevation) else lightGlass(shape, tint)

/** Lightweight liquid glass for scrolling content. It keeps the full reflection and rim without a GPU shadow layer. */
fun Modifier.lightGlass(shape: Shape, tint: Color = Color.Transparent): Modifier = this
    .clip(shape)
    .background(Color.White.copy(alpha = .025f))
    .glassBody(tint, strength = 1f)
    .litRim(shape, tint, alpha = .70f, width = 1.dp)

/** Stronger liquid glass for fixed chrome such as navigation, sheets, and floating controls. */
fun Modifier.floatingGlass(shape: Shape, tint: Color = Color.Transparent, elevation: Dp = 18.dp): Modifier = this
    .shadow(
        elevation = elevation,
        shape = shape,
        ambientColor = tint.copy(alpha = .28f),
        spotColor = tint.copy(alpha = .48f),
    )
    .clip(shape)
    .background(Color(0xFF141027).copy(alpha = .86f))
    .glassBody(tint, strength = 1.55f)
    .litRim(shape, tint, alpha = .92f, width = 1.2.dp)

private fun Modifier.glassBody(tint: Color, strength: Float): Modifier = drawWithCache {
    val body = Brush.verticalGradient(
        colorStops = arrayOf(
            0f to Color.White.copy(alpha = (.18f * strength).coerceAtMost(.30f)),
            .34f to tint.copy(alpha = (.10f * strength).coerceAtMost(.18f)),
            .76f to tint.copy(alpha = (.055f * strength).coerceAtMost(.12f)),
            1f to Color.White.copy(alpha = .025f),
        )
    )
    val sheen = Brush.radialGradient(
        colors = listOf(
            Color.White.copy(alpha = (.24f * strength).coerceAtMost(.34f)),
            Color.White.copy(alpha = .06f),
            Color.Transparent,
        ),
        center = Offset(size.width * .22f, 0f),
        radius = (size.width * .78f).coerceAtLeast(1f),
    )
    val sideRefraction = Brush.linearGradient(
        colors = listOf(Color.White.copy(alpha = .09f), Color.Transparent, tint.copy(alpha = .08f)),
        start = Offset.Zero,
        end = Offset(size.width, size.height),
    )
    val lowerPool = Brush.verticalGradient(
        colors = listOf(Color.Transparent, tint.copy(alpha = .085f * strength.coerceAtMost(1.25f))),
    )
    onDrawBehind {
        drawRect(body)
        drawRect(sheen, size = size.copy(height = size.height * .58f))
        drawRect(sideRefraction)
        drawRect(lowerPool, topLeft = Offset(0f, size.height * .55f), size = size.copy(height = size.height * .45f))
    }
}

private fun Modifier.litRim(shape: Shape, tint: Color, alpha: Float, width: Dp): Modifier = border(
    width = width,
    brush = Brush.linearGradient(
        colorStops = arrayOf(
            0f to Color.White.copy(alpha = alpha),
            .23f to Color.White.copy(alpha = alpha * .50f),
            .58f to tint.copy(alpha = alpha * .25f),
            1f to Color.White.copy(alpha = alpha * .09f),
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
    Box(modifier = modifier.liquidGlass(shape, tint, elevation), content = content)
}
