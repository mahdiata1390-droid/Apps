package com.nexora.app.design

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.abs

val LocalReduceMotion = staticCompositionLocalOf { false }

/** Native motion primitives. They keep effects intact and avoid per-frame allocations. */
fun Modifier.pressScale(onClick: () -> Unit): Modifier = composed {
    val reduceMotion = LocalReduceMotion.current
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (!reduceMotion && pressed) .965f else 1f,
        animationSpec = spring(dampingRatio = .72f, stiffness = 520f),
        label = "nexora-press",
    )
    Modifier
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .clickable(interactionSource = source, indication = null, onClick = onClick)
}

fun Modifier.staggeredReveal(index: Int = 0, enabled: Boolean = true): Modifier = composed {
    val animate = enabled && !LocalReduceMotion.current
    if (!animate) {
        Modifier
    } else {
        val progress = remember { Animatable(0f) }
        LaunchedEffect(index) {
            delay(index.coerceIn(0, 8) * 38L)
            progress.animateTo(1f, spring(dampingRatio = .84f, stiffness = 310f))
        }
        Modifier.graphicsLayer {
            alpha = progress.value
            translationY = (1f - progress.value) * 28f
            scaleX = .985f + progress.value * .015f
            scaleY = .985f + progress.value * .015f
        }
    }
}

@Composable
fun TypewriterText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = LocalTextStyle.current,
    enabled: Boolean = true,
) {
    val animate = enabled && !LocalReduceMotion.current
    val shown = remember(text, animate) { mutableIntStateOf(if (animate) 0 else text.length) }
    LaunchedEffect(text, animate) {
        if (!animate) {
            shown.intValue = text.length
            return@LaunchedEffect
        }
        shown.intValue = 0
        while (shown.intValue < text.length) {
            delay(if (text[shown.intValue].isWhitespace()) 8L else 16L)
            shown.intValue++
        }
    }
    Text(text.take(shown.intValue), modifier = modifier, color = color, style = style)
}

@Composable
fun TypingIndicator(modifier: Modifier = Modifier) {
    val c = LocalNexoraColors.current
    val reduceMotion = LocalReduceMotion.current
    if (reduceMotion) {
        Row(modifier, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(3) { Box(Modifier.size(6.dp).background(c.primary, CircleShape)) }
        }
        return
    }
    val phase = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            phase.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
            phase.snapTo(0f)
        }
    }
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(3) { i ->
            val distance = abs(phase.value - i / 3f)
            Box(
                Modifier
                    .size(6.dp)
                    .graphicsLayer {
                        translationY = -6f * (1f - (distance * 2.2f).coerceIn(0f, 1f))
                        alpha = .45f + .55f * (1f - distance.coerceIn(0f, 1f))
                    }
                    .background(c.primary, CircleShape)
            )
        }
    }
}
