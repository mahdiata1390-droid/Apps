package com.nexora.app.design

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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

/**
 * Native Compose interpretation of Glisse / iOS 26 Liquid Glass.
 *
 * Performance policy:
 * - scrolling cards use [lightGlass]: gradient + lit border, no blur or shadow
 * - floating chrome uses [floatingGlass]: blur on API 31+, optimized visual fallback on API 26-30
 */
private val FloatingThreshold = 10.dp

fun Modifier.liquidGlass(
    shape: Shape,
    tint: Color = Color.Transparent,
    elevation: Dp = 0.dp,
): Modifier = if (elevation > FloatingThreshold) floatingGlass(shape, tint, elevation)
              else lightGlass(shape, tint)

/** Fast glass used throughout lists, supported identically on every Android 8+ phone. */
fun Modifier.lightGlass(shape: Shape, tint: Color = Color.Transparent): Modifier = this
    .clip(shape)
    .background(
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.00f to Color.White.copy(alpha = 0.15f),
                0.35f to tint.copy(alpha = 0.10f),
                0.72f to tint.copy(alpha = 0.06f),
                1.00f to Color.White.copy(alpha = 0.035f),
            )
        )
    )
    .border(
        width = 1.dp,
        brush = Brush.linearGradient(
            colorStops = arrayOf(
                0.00f to Color.White.copy(alpha = 0.72f),
                0.22f to Color.White.copy(alpha = 0.38f),
                0.62f to Color.White.copy(alpha = 0.14f),
                1.00f to Color.White.copy(alpha = 0.06f),
            ),
            start = Offset.Zero,
            end = Offset(900f, 900f),
        ),
        shape = shape,
    )

/** Full floating glass used only for the bottom bar, sheets and floating controls. */
fun Modifier.floatingGlass(
    shape: Shape,
    tint: Color = Color.Transparent,
    elevation: Dp = 18.dp,
): Modifier {
    val base = this
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = tint.copy(alpha = 0.35f),
            spotColor = tint.copy(alpha = 0.52f),
        )
        .clip(shape)

    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        base
            .graphicsLayer {
                renderEffect = RenderEffect.createBlurEffect(
                    radiusX = 22f,
                    radiusY = 22f,
                    edgeTreatment = TileMode.Clamp,
                )
            }
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.00f to Color.White.copy(alpha = 0.25f),
                        0.38f to tint.copy(alpha = 0.16f),
                        1.00f to Color.White.copy(alpha = 0.07f),
                    )
                )
            )
            .litRim(shape)
    } else {
        // Android 8-11 cannot sample content behind a Compose layer. A stronger translucent
        // fill keeps the same glass language without bitmap capture or per-frame CPU work.
        base
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.00f to Color.White.copy(alpha = 0.31f),
                        0.30f to tint.copy(alpha = 0.48f),
                        1.00f to tint.copy(alpha = 0.64f),
                    )
                )
            )
            .litRim(shape)
    }
}

private fun Modifier.litRim(shape: Shape): Modifier = border(
    width = 1.2.dp,
    brush = Brush.linearGradient(
        colorStops = arrayOf(
            0.00f to Color.White.copy(alpha = 0.92f),
            0.24f to Color.White.copy(alpha = 0.58f),
            0.62f to Color.White.copy(alpha = 0.17f),
            1.00f to Color.White.copy(alpha = 0.05f),
        ),
        start = Offset.Zero,
        end = Offset(1100f, 1100f),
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
