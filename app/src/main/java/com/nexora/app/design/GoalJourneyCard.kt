package com.nexora.app.design

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun GoalJourneyCard(
    title: String,
    description: String,
    completedMilestones: Int,
    totalMilestones: Int,
    targetLabel: String?,
    completed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalNexoraColors.current
    val safeTotal = totalMilestones.coerceAtLeast(1)
    val progress = if (completed) 1f else (completedMilestones.toFloat() / safeTotal).coerceIn(0f, 1f)
    val accent = if (completed) c.success else c.primary
    val surface = remember(c, accent) {
        Brush.linearGradient(
            listOf(
                c.surfaceHigh,
                accent.copy(alpha = .13f),
                c.surface,
            )
        )
    }

    Box(
        modifier
            .fillMaxWidth()
            .clip(NexoraRadii.card)
            .background(surface)
            .border(1.dp, accent.copy(alpha = .32f), NexoraRadii.card)
            .pressScale(onClick)
            .padding(NexoraSpacing.md)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(46.dp)
                        .clip(NexoraRadii.control)
                        .background(accent.copy(alpha = .16f))
                        .border(1.dp, accent.copy(alpha = .34f), NexoraRadii.control),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (completed) Icons.Outlined.Check else Icons.Outlined.Flag,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(23.dp),
                    )
                }
                Column(Modifier.weight(1f).padding(horizontal = NexoraSpacing.sm)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = c.textPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (description.isNotBlank()) {
                        Spacer(Modifier.height(NexoraSpacing.xxs))
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Text(
                    text = "${(progress * 100).roundToInt()}%",
                    style = MaterialTheme.typography.titleMedium,
                    color = accent,
                    fontWeight = FontWeight.ExtraBold,
                )
            }

            Spacer(Modifier.height(NexoraSpacing.md))
            GoalJourneyTrack(progress = progress, accent = accent)
            Spacer(Modifier.height(NexoraSpacing.sm))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "$completedMilestones/$totalMilestones",
                    style = MaterialTheme.typography.labelMedium,
                    color = c.textMuted,
                )
                if (!targetLabel.isNullOrBlank()) {
                    Text(
                        text = targetLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun GoalJourneyTrack(progress: Float, accent: Color) {
    val c = LocalNexoraColors.current
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(34.dp)
    ) {
        val start = Offset(12.dp.toPx(), size.height / 2f)
        val end = Offset(size.width - 12.dp.toPx(), size.height / 2f)
        val current = Offset(start.x + (end.x - start.x) * progress, start.y)
        val radius = 6.dp.toPx()

        drawLine(
            color = c.border.copy(alpha = .55f),
            start = start,
            end = end,
            strokeWidth = 5.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawLine(
            brush = Brush.horizontalGradient(listOf(accent.copy(alpha = .66f), accent)),
            start = start,
            end = current,
            strokeWidth = 5.dp.toPx(),
            cap = StrokeCap.Round,
        )

        repeat(5) { index ->
            val fraction = index / 4f
            val center = Offset(start.x + (end.x - start.x) * fraction, start.y)
            val reached = fraction <= progress + .001f
            drawCircle(
                color = if (reached) accent else c.surfaceHigh,
                radius = radius,
                center = center,
            )
            drawCircle(
                color = if (reached) Color.White.copy(alpha = .70f) else c.border,
                radius = radius,
                center = center,
                style = Stroke(width = 1.3.dp.toPx()),
            )
        }
    }
}
