package com.nexora.app.design

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// ---------------------------------------------------------------------------
// iOS 26 Liquid Glass — native Compose implementation inspired by Glisse
//
// Architecture:
//   lightGlass   — for list cards and buttons. No shadow, no blur, cheap GPU.
//   floatingGlass — for bottom bar, bottom sheets, FABs. Real blur on API 31+,
//                   gradient fallback on API 26-30. Always has a shadow.
//
// The blur in floatingGlass samples what is BEHIND the composable (the
// background and content scrolling under it), giving the iOS 26 "frosted
// window" effect. On API 26-30 we approximate it with a semi-opaque gradient
// that is visually similar and costs nothing extra.
// ---------------------------------------------------------------------------

private val FloatingThreshold = 10.dp

/**
 * Main entry point. Dispatches to lightGlass or floatingGlass based on elevation.
 * Cards inside LazyColumn should pass elevation = 0 (default). Bottom bar / sheets
 * should pass elevation > 10dp.
 */
fun Modifier.liquidGlass(
    shape: Shape,
    tint: Color = Color.Transparent,
    elevation: Dp = 0.dp,
): Modifier = if (elevation > FloatingThreshold) floatingGlass(shape, tint, elevation)
              else lightGlass(shape, tint)

// ---------------------------------------------------------------------------
// lightGlass — cheap, no blur, no shadow.  Used for list cards, buttons.
// ---------------------------------------------------------------------------

fun Modifier.lightGlass(shape: Shape, tint: Color = Color.Transparent): Modifier = this
    .clip(shape)
    .background(
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.00f to Color.White.copy(alpha = 0.13f),
                0.40f to tint.copy(alpha = 0.08f),
                1.00f to Color.White.copy(alpha = 0.04f),
            )
        )
    )
    .border(
        width = 1.dp,
        brush = Brush.verticalGradient(
            colorStops = arrayOf(
                0.00f to Color.White.copy(alpha = 0.55f),
                0.50f to Color.White.copy(alpha = 0.18f),
                1.00f to Color.White.copy(alpha = 0.08f),
            )
        ),
        shape = shape,
    )

// ---------------------------------------------------------------------------
// floatingGlass — full iOS 26 effect for chrome (bottom bar, sheets, FABs).
//
// API 31+: RenderEffect blur samples the layer below → real frosted glass.
// API 26-30: opaque gradient approximation, no extra GPU cost.
// Shadow is always drawn; it lifts the element visually.
// ---------------------------------------------------------------------------

fun Modifier.floatingGlass(shape: Shape, tint: Color = Color.Transparent, elevation: Dp = 18.dp): Modifier {
    val base = this
        .shadow(elevation, shape, ambientColor = tint.copy(alpha = 0.4f), spotColor = tint.copy(alpha = 0.6f))
        .clip(shape)

    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        // API 31+: real backdrop blur.
        // We draw the blur effect on the graphicsLayer that clips the shape,
        // then layer semi-transparent fill and the lit rim on top.
        base
            .graphicsLayer {
                @Suppress("NewApi")
                renderEffect = RenderEffect.createBlurEffect(
                    /* radiusX= */ 28f,
                    /* radiusY= */ 28f,
                    /* inputEffect= */ null,
                    TileMode.Clamp,
                )
            }
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.00f to Color.White.copy(alpha = 0.22f),
                        0.35f to tint.copy(alpha = 0.14f),
                        1.00f to Color.White.copy(alpha = 0.06f),
                    )
                )
            )
            .litRim(shape)
    } else {
        // API 26-30: opaque approximation. Use stronger tint so the element still
        // stands out against the background without blur.
        base
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.00f to Color.White.copy(alpha = 0.30f),
                        0.30f to tint.copy(alpha = 0.55f),
                        1.00f to tint.copy(alpha = 0.70f),
                    )
                )
            )
            .litRim(shape)
    }
}

// ---------------------------------------------------------------------------
// litRim — bright top/left specular highlight (the "lit edge" in iOS 26 glass)
// ---------------------------------------------------------------------------

private fun Modifier.litRim(shape: Shape): Modifier = this
    .border(
        width = 1.2.dp,
        brush = Brush.linearGradient(
            colorStops = arrayOf(
                0.00f to Color.White.copy(alpha = 0.90f),
                0.25f to Color.White.copy(alpha = 0.55f),
                0.60f to Color.White.copy(alpha = 0.18f),
                1.00f to Color.White.copy(alpha = 0.06f),
            ),
            start = Offset(0f, 0f),
            end = Offset(Float.MAX_VALUE, Float.MAX_VALUE),
        ),
        shape = shape,
    )

// ---------------------------------------------------------------------------
// LiquidGlassSurface — composable wrapper (unchanged public API)
// ---------------------------------------------------------------------------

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
