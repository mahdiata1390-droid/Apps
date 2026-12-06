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
 * Native Jetpack Compose interpretation of Glisse's Liquid Glass material.
 *
 * This intentionally avoids a WebView and expensive real-time blur. The layered translucent
 * fill, lit rim and soft elevation keep scrolling smooth on mid-range Android devices while
 * retaining the iOS 26-style depth over [NexoraBackground]'s colourful backdrop.
 */
fun Modifier.liquidGlass(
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
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .liquidGlass(shape = shape, tint = tint, elevation = elevation)
            .padding(padding),
        content = content,
    )
}
