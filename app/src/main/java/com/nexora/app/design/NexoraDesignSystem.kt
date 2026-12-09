package com.nexora.app.design

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.dp

/** Shared visual language for every NEXORA screen. Keep screen-specific magic numbers out of UI files. */
@Immutable
object NexoraSpacing {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 32.dp
    val xxl = 40.dp
    val screenHorizontal = 16.dp
    val screenTop = 12.dp
    val screenBottomWithNav = 118.dp
    val screenBottom = 28.dp
    val sectionGap = 20.dp
    val cardGap = 12.dp
}

@Immutable
object NexoraRadii {
    val control = RoundedCornerShape(14.dp)
    val card = RoundedCornerShape(22.dp)
    val hero = RoundedCornerShape(28.dp)
    val floating = RoundedCornerShape(30.dp)
    val sheet = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
}

@Immutable
object NexoraSizes {
    val minimumTouch = 44.dp
    val iconButton = 44.dp
    val largeIconButton = 52.dp
    val bottomBarHeight = 72.dp
    val assistantOrb = 56.dp
    val compactIconTile = 44.dp
}

object NexoraMotion {
    const val quick = 160
    const val standard = 260
    const val deliberate = 420
    val emphasized = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    fun <T> responsiveSpring() = spring<T>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)
}

val NexoraScreenPadding = PaddingValues(
    start = NexoraSpacing.screenHorizontal,
    top = NexoraSpacing.screenTop,
    end = NexoraSpacing.screenHorizontal,
    bottom = NexoraSpacing.screenBottomWithNav,
)

val NexoraInnerScreenPadding = PaddingValues(
    start = NexoraSpacing.screenHorizontal,
    top = NexoraSpacing.screenTop,
    end = NexoraSpacing.screenHorizontal,
    bottom = NexoraSpacing.screenBottom,
)
