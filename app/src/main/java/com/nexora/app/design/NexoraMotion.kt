package com.nexora.app.design

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay

/** Native motion primitives. They keep effects intact and avoid per-frame allocations. */
fun Modifier.pressScale(onClick: () -> Unit): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) .965f else 1f,
        animationSpec = spring(dampingRatio = .72f, stiffness = 520f),
        label = "nexora-press",
    )
    graphicsLayer { scaleX = scale; scaleY = scale }
        .clickable(interactionSource = source, indication = null, onClick = onClick)
}

fun Modifier.staggeredReveal(index: Int = 0, enabled: Boolean = true): Modifier = composed {
    if (!enabled) return@composed this
    val progress = remember { Animatable(0f) }
    LaunchedEffect(index) {
        delay((index.coerceIn(0, 8) * 38L))
        progress.animateTo(1f, spring(dampingRatio = .84f, stiffness = 310f))
    }
    graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * 28f
        scaleX = .985f + progress.value * .015f
        scaleY = .985f + progress.value * .015f
    }
}

@Composable
fun TypewriterText(
    text: String,
    modifier: Modifier = Modifier,
    color: androidx.compose.ui.graphics.Color = androidx.compose.ui.graphics.Color.Unspecified,
    style: androidx.compose.ui.text.TextStyle = androidx.compose.material3.LocalTextStyle.current,
    enabled: Boolean = true,
) {
    var shown = remember(text) { androidx.compose.runtime.mutableIntStateOf(if (enabled) 0 else text.length) }
    LaunchedEffect(text, enabled) {
        if (!enabled) { shown.intValue = text.length; return@LaunchedEffect }
        shown.intValue = 0
        while (shown.intValue < text.length) {
            delay(if (text[shown.intValue].isWhitespace()) 8L else 16L)
            shown.intValue++
        }
    }
    androidx.compose.material3.Text(text.take(shown.intValue), modifier = modifier, color = color, style = style)
}

@Composable
fun TypingIndicator(modifier: Modifier = Modifier) {
    val phase = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            phase.animateTo(1f, androidx.compose.animation.core.tween(650, easing = FastOutSlowInEasing))
            phase.snapTo(0f)
        }
    }
    androidx.compose.foundation.layout.Row(modifier, horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(androidx.compose.ui.unit.dp(4))) {
        repeat(3) { i ->
            val distance = kotlin.math.abs(phase.value - i / 3f)
            androidx.compose.foundation.layout.Box(
                Modifier
                    .graphicsLayer { translationY = -6f * (1f - (distance * 2.2f).coerceIn(0f, 1f)); alpha = .45f + .55f * (1f - distance.coerceIn(0f, 1f)) }
                    .then(Modifier)
                    .run { androidx.compose.foundation.layout.size(androidx.compose.ui.unit.dp(6)) }
                    .run { androidx.compose.foundation.background(LocalNexoraColors.current.primary, androidx.compose.foundation.shape.CircleShape) }
            )
        }
    }
}
