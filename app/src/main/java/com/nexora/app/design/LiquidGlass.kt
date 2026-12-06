package com.nexora.app.design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Elevation above which glass is treated as floating chrome and gets a real shadow. */
private val FloatingThreshold = 10.dp

/**
 * Liquid Glass material, native Compose interpretation of Glisse.
 *
 * Performance rule: shadows are only drawn for floating chrome (elevation > 10dp:
 * bottom bar, bottom sheets). Cards and buttons inside scrolling lists get the
 * lightweight variant with no shadow RenderNode, which was the main cause of
 * scroll jank on mid-range devices.
 */
fun Modifier.liquidGlass(
    shape: Shape,
    tint: Color = Color.Transparent,
    elevation: Dp = 0.dp,
): Modifier =
    if (elevation > FloatingThreshold) floatingGlass(shape, tint, elevation)
    else lightGlass(shape, tint)

/** Cheap glass for list items: one gradient fill + one solid hairline border. */
fun Modifier.lightGlass(
    shape: Shape,
    tint: Color = Color.Transparent,
): Modifier = this
    .clip(shape)
    .background(
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.10f),
                tint.copy(alpha = 0.07f),
                Color(0x1A1B1040),
            )
        )
    )
    .border(
        width = 1.dp,
        color = Color.White.copy(alpha = 0.12f),
        shape = shape,
    )

/** Floating glass for chrome: shadow + brighter fill + lit gradient rim. Use 1-2 per screen. */
fun Modifier.floatingGlass(
    shape: Shape,
    tint: Color = Color.Transparent,
    elevation: Dp = 14.dp,
): Modifier = this
    .shadow(
        elevation = elevation,
        shape = shape,
        ambientColor = Color.Black.copy(alpha = 0.30f),
        spotColor = tint.copy(alpha = 0.35f),
    )
    .clip(shape)
    .background(
        Brush.verticalGradient(
            listOf(
                Color(0xE6241452),
                Color(0xF0130A2E),
            )
        )
    )
    .border(
        width = 1.dp,
        brush = Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.32f),
                tint.copy(alpha = 0.45f),
                Color.White.copy(alpha = 0.08f),
            )
        ),
        shape = shape,
    )

/** A reusable Liquid Glass container for cards, floating controls and navigation chrome. */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = CardShape,
    tint: Color = LocalNexoraColors.current.primary,
    elevation: Dp = 14.dp,
    padding: Dp = 16.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .liquidGlass(shape = shape, tint = tint, elevation = elevation)
            .padding(padding),
        content = content,
    )
}
