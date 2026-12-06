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

/**
 * Lightweight Liquid Glass used for cards inside scrolling lists.
 *
 * No elevation/shadow (shadow RenderNodes per-item in a LazyColumn are the
 * single biggest Compose scroll cost on mid-range Android devices). The
 * material look still reads clearly over [NexoraBackground] thanks to the
 * soft vertical gradient and the thin lit border.
 */
fun Modifier.liquidGlass(
    shape: Shape,
    tint: Color = Color.Transparent,
): Modifier = this
    .clip(shape)
    .background(
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.14f),
                tint.copy(alpha = 0.06f),
                Color.White.copy(alpha = 0.03f),
            )
        )
    )
    .border(
        width = 1.dp,
        color = Color.White.copy(alpha = 0.18f),
        shape = shape,
    )

/**
 * Floating Liquid Glass for chrome that visually hovers over the content
 * (bottom bar, bottom sheets, floating buttons). Keeps the hero iOS 26
 * look with a drop shadow and a gradient rim.
 *
 * Use sparingly – one or two of these per screen max.
 */
fun Modifier.floatingGlass(
    shape: Shape,
    tint: Color = Color.Transparent,
    elevation: Dp = 14.dp,
): Modifier = this
    .shadow(
        elevation = elevation,
        shape = shape,
        ambientColor = Color.Black.copy(alpha = 0.22f),
        spotColor = tint.copy(alpha = 0.18f),
    )
    .clip(shape)
    .background(
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.22f),
                tint.copy(alpha = 0.10f),
                Color.White.copy(alpha = 0.055f),
            )
        )
    )
    .border(
        width = 1.dp,
        brush = Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.48f),
                Color.White.copy(alpha = 0.12f),
                tint.copy(alpha = 0.30f),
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
    floating: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .then(
                if (floating) Modifier.floatingGlass(shape = shape, tint = tint, elevation = elevation)
                else Modifier.liquidGlass(shape = shape, tint = tint)
            )
            .padding(padding),
        content = content,
    )
}
