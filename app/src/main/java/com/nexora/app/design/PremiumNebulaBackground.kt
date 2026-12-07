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
import kotlin.math.absoluteValue

/** Rich vector nebula. Every brush and star is cached per size, so scrolling does not rebuild it. */
@Composable
fun PremiumNebulaBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val c = LocalNexoraColors.current
    Box(
        modifier.drawWithCache {
            val base = Brush.verticalGradient(listOf(c.background, c.backgroundAlt.copy(.98f), Color(0xFF070116)))
            fun cloud(color: Color, x: Float, y: Float, radius: Float) = Brush.radialGradient(
                listOf(color, color.copy(alpha = color.alpha * .35f), Color.Transparent),
                center = Offset(size.width * x, size.height * y), radius = size.maxDimension * radius,
            )
            val violet = cloud(c.primary.copy(.34f), .16f, .10f, .76f)
            val blue = cloud(c.secondary.copy(.25f), .98f, .27f, .61f)
            val rose = cloud(Color(0xFFFF70D2).copy(.15f), .30f, .90f, .66f)
            val cyan = cloud(Color(0xFF55E7FF).copy(.10f), .94f, .72f, .47f)
            val lowerViolet = cloud(c.primaryDeep.copy(.18f), .03f, .60f, .50f)
            val topShine = Brush.linearGradient(
                listOf(Color.White.copy(.10f), Color.Transparent, Color.Transparent),
                Offset.Zero, Offset(size.width, size.height * .72f),
            )
            // Deterministic stars: no animation, allocation or random work during frames.
            val stars = List(120) { i ->
                val x = ((i * 73 % 997) / 997f) * size.width
                val y = ((i * 151 % 991) / 991f) * size.height
                val r = .45f + ((i * 19 % 11) / 11f) * 1.15f
                Triple(Offset(x, y), r, .08f + ((i * 29 % 13) / 13f) * .18f)
            }
            onDrawBehind {
                drawRect(base)
                drawRect(violet, blendMode = BlendMode.Screen)
                drawRect(blue, blendMode = BlendMode.Screen)
                drawRect(rose, blendMode = BlendMode.Screen)
                drawRect(cyan, blendMode = BlendMode.Screen)
                drawRect(lowerViolet, blendMode = BlendMode.Screen)
                drawCircle(c.glow.copy(.055f), size.minDimension * .43f, Offset(size.width * .73f, size.height * .78f), blendMode = BlendMode.Screen)
                drawCircle(Color.White.copy(.035f), size.minDimension * .24f, Offset(size.width * .12f, size.height * .43f), blendMode = BlendMode.Screen)
                stars.forEach { (center, radius, alpha) -> drawCircle(Color.White.copy(alpha), radius, center) }
                drawRect(topShine, blendMode = BlendMode.Screen)
            }
        },
        content = content,
    )
}
