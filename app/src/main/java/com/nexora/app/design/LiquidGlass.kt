package com.nexora.app.design

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Indication
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Native Jetpack Compose interpretation of Glisse's Liquid Glass material.
 *
 * Android/Compose cannot sample and refract arbitrary content behind a composable as Glisse does
 * in the browser. This implementation keeps the same visual hierarchy with a translucent tint,
 * directional rim light, soft depth and restrained press response. It deliberately avoids a
 * WebView and expensive live blur so scrolling remains smooth on mid-range devices.
 */
enum class LiquidGlassVariant { Regular, Clear }

@Composable
fun Modifier.liquidGlass(
    shape: Shape = RoundedCornerShape(24.dp),
    variant: LiquidGlassVariant = LiquidGlassVariant.Regular,
    tint: Color? = null,
    elevation: Dp = 12.dp,
): Modifier {
    val colors = LocalNexoraColors.current
    val baseTint = tint ?: if (colors.isDark) Color.White else Color(0xFF5B3B76)
    val topAlpha = when (variant) {
        LiquidGlassVariant.Regular -> if (colors.isDark) 0.18f else 0.15f
        LiquidGlassVariant.Clear -> if (colors.isDark) 0.10f else 0.08f
    }
    val bottomAlpha = when (variant) {
        LiquidGlassVariant.Regular -> if (colors.isDark) 0.055f else 0.045f
        LiquidGlassVariant.Clear -> if (colors.isDark) 0.025f else 0.02f
    }
    val shadowColor = if (colors.isDark) Color.Black.copy(alpha = 0.48f) else colors.primaryDeep.copy(alpha = 0.18f)
    val fill = Brush.linearGradient(
        colorStops = arrayOf(
            0.0f to baseTint.copy(alpha = topAlpha),
            0.42f to colors.surface.copy(alpha = if (colors.isDark) 0.72f else 0.58f),
            1.0f to baseTint.copy(alpha = bottomAlpha),
        )
    )
    val rim = Brush.linearGradient(
        colorStops = arrayOf(
            0.0f to Color.White.copy(alpha = if (colors.isDark) 0.44f else 0.72f),
            0.38f to Color.White.copy(alpha = 0.10f),
            0.72f to colors.primary.copy(alpha = if (colors.isDark) 0.22f else 0.14f),
            1.0f to Color.Black.copy(alpha = if (colors.isDark) 0.20f else 0.06f),
        )
    )

    return this
        .shadow(elevation = elevation, shape = shape, ambientColor = shadowColor, spotColor = shadowColor)
        .clip(shape)
        .background(fill)
        .border(BorderStroke(1.dp, rim), shape)
}

@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    variant: LiquidGlassVariant = LiquidGlassVariant.Regular,
    tint: Color? = null,
    padding: PaddingValues = PaddingValues(16.dp),
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    role: Role? = null,
    indication: Indication? = LocalIndication.current,
    content: @Composable BoxScope.() -> Unit,
) {
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && onClick != null) 0.982f else 1f,
        label = "liquidGlassPress",
    )
    val clickable = if (onClick == null) {
        Modifier
    } else {
        Modifier.clickable(
            interactionSource = interactions,
            indication = indication,
            enabled = enabled,
            role = role,
            onClick = onClick,
        )
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .liquidGlass(shape = shape, variant = variant, tint = tint)
            .then(clickable)
            .padding(padding),
        content = content,
    )
}
