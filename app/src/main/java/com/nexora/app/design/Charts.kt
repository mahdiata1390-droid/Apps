package com.nexora.app.design

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nexora.app.core.Fmt
import kotlin.math.max

/** Neon bar chart with soft grid, used across dashboard and analytics. */
@Composable
fun BarChart(
    values: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    height: Dp = 160.dp,
    color: Color = LocalNexoraColors.current.primary,
    maxOverride: Float? = null,
) {
    val c = LocalNexoraColors.current
    if (values.isEmpty()) {
        Box(modifier.fillMaxWidth().height(height), contentAlignment = Alignment.Center) {
            Text("—", color = c.textMuted)
        }
        return
    }
    val maxValue = maxOverride ?: max(values.max(), 1f)
    Column(modifier) {
        Canvas(Modifier.fillMaxWidth().height(height)) {
            val bottom = size.height - 18.dp.toPx()
            val top = 8.dp.toPx()
            val usable = bottom - top
            // horizontal guides
            repeat(4) { i ->
                val y = top + usable * i / 3f
                drawLine(color = c.border.copy(alpha = 0.5f), start = Offset(0f, y), end = Offset(size.width, y), strokeWidth = 1f)
            }
            val slot = size.width / values.size
            val barWidth = (slot * 0.52f).coerceAtLeast(3.dp.toPx())
            values.forEachIndexed { index, value ->
                val ratio = (value / maxValue).coerceIn(0f, 1f)
                val barHeight = (usable * ratio).coerceAtLeast(if (value > 0f) 4.dp.toPx() else 2.dp.toPx())
                val x = slot * index + (slot - barWidth) / 2f
                val y = bottom - barHeight
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(color.copy(alpha = 0.95f), color.copy(alpha = 0.35f))),
                    topLeft = Offset(x, y),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(barWidth / 2, barWidth / 2)
                )
                if (index % max(1, values.size / 6) == 0) {
                    drawRoundRect(
                        color = color.copy(alpha = 0.10f),
                        topLeft = Offset(x - 2.dp.toPx(), top),
                        size = Size(barWidth + 4.dp.toPx(), usable),
                        cornerRadius = CornerRadius(barWidth / 2, barWidth / 2)
                    )
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween) {
            labels.forEach {
                Text(
                    it,
                    style = MaterialTheme.typography.labelSmall,
                    color = c.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Clip
                )
            }
        }
    }
}

/** Smooth neon line/area chart. */
@Composable
fun LineChart(
    values: List<Float>,
    labels: List<String> = emptyList(),
    modifier: Modifier = Modifier,
    height: Dp = 150.dp,
    color: Color = LocalNexoraColors.current.primary,
    showArea: Boolean = true,
) {
    val c = LocalNexoraColors.current
    if (values.size < 2) {
        Box(modifier.fillMaxWidth().height(height), contentAlignment = Alignment.Center) {
            Text("—", color = c.textMuted)
        }
        return
    }
    val maxValue = max(values.max(), 1f)
    val minValue = values.min()
    val range = max(maxValue - minValue, 0.0001f)
    Column(modifier) {
        Canvas(Modifier.fillMaxWidth().height(height)) {
            val pad = 6.dp.toPx()
            val usableH = size.height - pad * 2
            val stepX = size.width / (values.size - 1)
            val points = values.mapIndexed { i, v ->
                Offset(pad + stepX * i, pad + usableH - (v - minValue) / range * usableH)
            }
            repeat(4) { i ->
                val y = pad + usableH * i / 3f
                drawLine(c.border.copy(alpha = 0.45f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
            }
            if (showArea) {
                val path = Path().apply {
                    moveTo(points.first().x, size.height)
                    points.forEach { lineTo(it.x, it.y) }
                    lineTo(points.last().x, size.height)
                    close()
                }
                drawPath(
                    path,
                    brush = Brush.verticalGradient(listOf(color.copy(alpha = 0.35f), Color.Transparent))
                )
            }
            val line = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 0 until points.size - 1) {
                    val current = points[i]
                    val next = points[i + 1]
                    val midX = (current.x + next.x) / 2
                    cubicTo(midX, current.y, midX, next.y, next.x, next.y)
                }
            }
            drawPath(line, Color.White.copy(alpha = 0.25f), style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round))
            drawPath(line, color, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))
            drawCircle(color = Color.White, radius = 3.5.dp.toPx(), center = points.last())
            drawCircle(color = color.copy(alpha = 0.35f), radius = 8.dp.toPx(), center = points.last())
        }
        if (labels.isNotEmpty()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween) {
                labels.forEach {
                    Text(it, style = MaterialTheme.typography.labelSmall, color = c.textMuted, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun DonutChart(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 120.dp,
    stroke: Dp = 12.dp,
    color: Color = LocalNexoraColors.current.primary,
    centerLabel: String? = null,
    centerSub: String? = null,
) {
    val c = LocalNexoraColors.current
    Box(modifier = Modifier.width(size).height(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val strokePx = stroke.toPx()
            val inset = strokePx / 2
            drawArc(
                color = c.surfaceHigh,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(strokePx, cap = StrokeCap.Round),
                topLeft = Offset(inset, inset),
                size = Size(this.size.width - strokePx, this.size.height - strokePx)
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(c.primaryDeep, color, c.glow, color)),
                startAngle = -90f,
                sweepAngle = 359f * progress.coerceIn(0f, 1f),
                useCenter = false,
                style = Stroke(strokePx, cap = StrokeCap.Round),
                topLeft = Offset(inset, inset),
                size = Size(this.size.width - strokePx, this.size.height - strokePx)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(centerLabel ?: "${(progress * 100).toInt()}%", style = MaterialTheme.typography.titleLarge, color = c.textPrimary)
            if (centerSub != null) {
                Text(centerSub, style = MaterialTheme.typography.labelSmall, color = c.textMuted)
            }
        }
    }
}

/** 7-column completion heatmap for a habit week/month view. */
@Composable
fun HeatmapRow(days: List<Boolean?>, modifier: Modifier = Modifier, cellSize: Dp = 22.dp, color: Color = LocalNexoraColors.current.success) {
    val c = LocalNexoraColors.current
    Row(modifier, horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(5.dp)) {
        days.forEach { state ->
            Box(
                Modifier
                    .width(cellSize)
                    .height(cellSize)
                    .clip(RoundedCornerShape(7.dp))
                    .background(
                        when (state) {
                            true -> color.copy(alpha = 0.85f)
                            false -> c.surfaceHigh
                            null -> Color.Transparent
                        }
                    )
            )
        }
    }
}

@Composable
fun MiniSparkline(values: List<Float>, modifier: Modifier = Modifier, color: Color = LocalNexoraColors.current.primary) {
    if (values.size < 2) {
        Spacer(Modifier.height(24.dp))
        return
    }
    val maxV = max(values.max(), 1f)
    val minV = values.min()
    val r = max(maxV - minV, 0.0001f)
    Canvas(modifier.fillMaxWidth().height(38.dp)) {
        val step = size.width / (values.size - 1)
        val pts = values.mapIndexed { i, v ->
            Offset(step * i, size.height - ((v - minV) / r) * (size.height - 4.dp.toPx()) - 2.dp.toPx())
        }
        val p = Path().apply {
            moveTo(pts.first().x, pts.first().y)
            pts.drop(1).forEach { lineTo(it.x, it.y) }
        }
        drawPath(p, color, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
    }
}

/** Horizontal stacked bar for category breakdowns. */
@Composable
fun BreakdownBar(segments: List<Pair<Float, Color>>, modifier: Modifier = Modifier, height: Dp = 10.dp) {
    val total = segments.sumOf { it.first.toDouble() }.toFloat().coerceAtLeast(0.0001f)
    Row(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(LocalNexoraColors.current.surfaceHigh)
    ) {
        segments.forEach { (value, color) ->
            if (value > 0f) {
                Box(
                    Modifier
                        .fillMaxWidth(value / total)
                        .height(height)
                        .padding(end = 1.dp)
                        .clip(RoundedCornerShape(50))
                        .background(color)
                )
            }
        }
    }
}

@Composable
fun ChartLegend(items: List<Pair<String, Color>>, modifier: Modifier = Modifier) {
    val c = LocalNexoraColors.current
    Row(modifier, horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)) {
        items.forEach { (label, color) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.width(8.dp).height(8.dp).clip(RoundedCornerShape(50)).background(color))
                Spacer(Modifier.width(5.dp))
                Text(label, style = MaterialTheme.typography.labelSmall, color = c.textMuted)
            }
        }
    }
}

fun formatAxisValue(value: Float, fa: Boolean = false): String = Fmt.number(value.toDouble().toInt(), fa)
