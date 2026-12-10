package com.nexora.app.design

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp

/**
 * Compatibility overloads for dashboard call sites that pass sizing arguments positionally.
 * Keeping these adapters here avoids changing the canonical component APIs or removing any UI.
 */
@Composable
fun ProgressRing(
    progress: Float,
    size: Dp,
    stroke: Dp,
    color: Color,
) {
    ProgressRing(
        progress = progress,
        modifier = Modifier,
        size = size,
        stroke = stroke,
        color = color,
    )
}

@Composable
fun BarChart(
    values: List<Float>,
    labels: List<String>,
    height: Dp,
) {
    BarChart(
        values = values,
        labels = labels,
        modifier = Modifier,
        height = height,
    )
}
