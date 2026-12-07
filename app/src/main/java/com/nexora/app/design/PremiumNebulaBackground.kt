package com.nexora.app.design

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * High-detail, GPU-cheap nebula layer.
 *
 * It replaces heavy bitmap backdrops with cached vector gradients. The brushes are created
 * once per size in drawWithCache, so the iOS-like depth stays while scrolling remains smooth.
 */
@Composable
fun PremiumNebulaBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val c = LocalNexoraColors.current
    Box(
        modifier.drawWithCache {
            val base = Brush.verticalGradient(
                listOf(c.background, c.backgroundAlt.copy(alpha = .98f), Color(0xFF070116))
            )
            val violetCore = Brush.radialGradient(
                listOf(c.primary.copy(alpha = .34f), c.primaryDeep.copy(alpha = .16f), Color.Transparent),
                center = Offset(size.width * .18f, size.height * .12f),
                radius = size.maxDimension * .78f,
            )
            val blueCloud = Brush.radialGradient(
                listOf(c.secondary.copy(alpha = .28f), c.info.copy(alpha = .10f), Color.Transparent),
                center = Offset(size.width * .95f, size.height * .28f),
                radius = size.maxDimension * .62f,
            )
            val roseCloud = Brush.radialGradient(
                listOf(Color(0xFFFF7AD9).copy(alpha = .16f), c.primary.copy(alpha = .09f), Color.Transparent),
                center = Offset(size.width * .36f, size.height * .92f),
                radius = size.maxDimension * .70f,
            )
            val topShine = Brush.linearGradient(
                listOf(Color.White.copy(alpha = .10f), Color.Transparent, Color.Transparent),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height * .75f),
            )
            onDrawBehind {
                drawRect(base)
                drawRect(violetCore, blendMode = BlendMode.Screen)
                drawRect(blueCloud, blendMode = BlendMode.Screen)
                drawRect(roseCloud, blendMode = BlendMode.Screen)
                drawCircle(c.glow.copy(alpha = .05f), radius = size.minDimension * .46f, center = Offset(size.width * .72f, size.height * .78f), blendMode = BlendMode.Screen)
                drawRect(topShine, blendMode = BlendMode.Screen)
            }
        },
        content = content,
    )
}
