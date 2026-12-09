package com.nexora.app.design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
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

fun Modifier.liquidGlass(shape: Shape, tint: Color = Color.Transparent, elevation: Dp = 0.dp): Modifier = composed {
    if (LocalLiquidGlassEnabled.current) {
        if (elevation > FloatingThreshold) floatingGlassRaw(shape, tint, elevation) else lightGlassRaw(shape, tint)
    } else {
        signatureSurface(shape, tint, elevation)
    }
}

fun Modifier.lightGlass(shape: Shape, tint: Color = Color.Transparent): Modifier = composed {
    if (LocalLiquidGlassEnabled.current) lightGlassRaw(shape, tint) else signatureSurface(shape, tint, 0.dp)
}

fun Modifier.floatingGlass(shape: Shape, tint: Color = Color.Transparent, elevation: Dp = 18.dp): Modifier = composed {
    if (LocalLiquidGlassEnabled.current) floatingGlassRaw(shape, tint, elevation) else signatureSurface(shape, tint, elevation)
}

private fun Modifier.signatureSurface(shape: Shape, tint: Color, elevation: Dp): Modifier {
    val accent = if (tint == Color.Transparent) Color(0xFF7C5CFF) else tint
    val raised = elevation > FloatingThreshold
    return this
        .then(if (raised) Modifier.shadow(elevation.coerceAtMost(14.dp), shape, ambientColor = accent.copy(alpha = .18f), spotColor = accent.copy(alpha = .22f)) else Modifier)
        .clip(shape)
        .background(
            Brush.linearGradient(
                colors = listOf(Color(0xFF211A38), Color(0xFF151426), accent.copy(alpha = .16f)),
                start = Offset.Zero,
                end = Offset(900f, 700f),
            )
        )
        .border(1.dp, Brush.linearGradient(listOf(accent.copy(alpha = .48f), Color.White.copy(alpha = .10f), Color.Transparent)), shape)
        .drawWithCache {
            val glow = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = .15f), Color.Transparent),
                center = Offset(size.width * .86f, size.height * .08f),
                radius = size.maxDimension * .72f,
            )
            onDrawWithContent { drawContent(); drawRect(glow) }
        }
}

private fun Modifier.lightGlassRaw(shape: Shape, tint: Color): Modifier = this
    .clip(shape)
    .background(Color.White.copy(alpha = 0.025f))
    .glassBody(tint, 1f)
    .litRim(shape, tint, 0.70f, 1.dp)

private fun Modifier.floatingGlassRaw(shape: Shape, tint: Color, elevation: Dp): Modifier = this
    .shadow(elevation, shape, ambientColor = tint.copy(alpha = 0.28f), spotColor = tint.copy(alpha = 0.34f))
    .clip(shape)
    .background(Color(0xB8140C2E))
    .glassBody(tint, 1.12f)
    .litRim(shape, tint, 0.88f, 1.dp)

private fun Modifier.glassBody(tint: Color, strength: Float): Modifier = drawWithCache {
    val actualTint = if (tint == Color.Transparent) Color(0xFF9E68FF) else tint
    val body = Brush.verticalGradient(
        colorStops = arrayOf(
            0f to Color.White.copy(alpha = 0.16f * strength),
            0.20f to actualTint.copy(alpha = 0.095f * strength),
            0.58f to Color.White.copy(alpha = 0.028f),
            1f to actualTint.copy(alpha = 0.10f * strength),
        )
    )
    val highlight = Brush.radialGradient(
        colors = listOf(Color.White.copy(alpha = 0.25f * strength), Color.White.copy(alpha = 0.07f), Color.Transparent),
        center = Offset(size.width * 0.20f, size.height * 0.02f),
        radius = size.maxDimension * 0.72f,
    )
    val pool = Brush.radialGradient(
        colors = listOf(actualTint.copy(alpha = 0.17f * strength), Color.Transparent),
        center = Offset(size.width * 0.82f, size.height * 1.05f),
        radius = size.maxDimension * 0.60f,
    )
    onDrawWithContent { drawRect(body); drawRect(highlight); drawRect(pool); drawContent() }
}

private fun Modifier.litRim(shape: Shape, tint: Color, alpha: Float, width: Dp): Modifier {
    val actualTint = if (tint == Color.Transparent) Color(0xFF9E68FF) else tint
    return border(
        width,
        Brush.linearGradient(
            colorStops = arrayOf(
                0f to Color.White.copy(alpha = alpha),
                .22f to Color.White.copy(alpha = alpha * .32f),
                .62f to actualTint.copy(alpha = alpha * .20f),
                1f to Color.Transparent,
            )
        ),
        shape,
    )
}

@Composable
fun LiquidGlassSurface(modifier: Modifier = Modifier, shape: Shape, tint: Color = Color.Transparent, elevation: Dp = 0.dp, content: @Composable BoxScope.() -> Unit) {
    Box(modifier.liquidGlass(shape, tint, elevation), content = content)
}
