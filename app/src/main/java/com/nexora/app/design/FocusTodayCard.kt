package com.nexora.app.design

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
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * A task-specific command card for the new NEXORA visual language.
 * It intentionally accepts display values instead of entities so it can be reused
 * by the full and simple task experiences without coupling to the database layer.
 */
@Composable
fun FocusTodayCard(
    title: String,
    focusTask: String?,
    completed: Int,
    total: Int,
    overdue: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalNexoraColors.current
    val safeTotal = total.coerceAtLeast(1)
    val progress = (completed.toFloat() / safeTotal).coerceIn(0f, 1f)
    val accent = if (total > 0 && completed >= total) c.success else c.primary

    Box(
        modifier
            .fillMaxWidth()
            .clip(NexoraRadii.hero)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        c.surfaceHigh,
                        accent.copy(alpha = .18f),
                        c.surface,
                    )
                )
            )
            .border(1.dp, accent.copy(alpha = .34f), NexoraRadii.hero)
            .pressScale(onClick)
            .padding(NexoraSpacing.lg)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(50.dp)
                        .clip(NexoraRadii.control)
                        .background(accent.copy(alpha = .18f))
                        .border(1.dp, accent.copy(alpha = .35f), NexoraRadii.control),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (progress >= 1f) Icons.Outlined.CheckCircle else Icons.Outlined.Bolt,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(25.dp),
                    )
                }
                Column(Modifier.weight(1f).padding(horizontal = NexoraSpacing.sm)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        color = c.textMuted,
                    )
                    Text(
                        text = focusTask?.takeIf { it.isNotBlank() } ?: if (total == 0) "روز خلوتی پیش رو داری" else "همه کارهای مهم انجام شده",
                        style = MaterialTheme.typography.titleMedium,
                        color = c.textPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.titleLarge,
                    color = accent,
                    fontWeight = FontWeight.ExtraBold,
                )
            }

            Spacer(Modifier.height(NexoraSpacing.md))
            NexoraProgressBar(progress = progress, color = accent)
            Spacer(Modifier.height(NexoraSpacing.md))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(NexoraSpacing.sm),
            ) {
                FocusMetric(
                    iconTint = c.success,
                    value = completed.toString(),
                    label = "انجام‌شده",
                    modifier = Modifier.weight(1f),
                )
                FocusMetric(
                    iconTint = c.secondary,
                    value = (total - completed).coerceAtLeast(0).toString(),
                    label = "باقی‌مانده",
                    modifier = Modifier.weight(1f),
                )
                FocusMetric(
                    iconTint = if (overdue > 0) c.danger else c.textMuted,
                    value = overdue.toString(),
                    label = "عقب‌افتاده",
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun FocusMetric(
    iconTint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    val c = LocalNexoraColors.current
    Row(
        modifier
            .clip(NexoraRadii.control)
            .background(c.surface.copy(alpha = .58f))
            .padding(horizontal = NexoraSpacing.sm, vertical = NexoraSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(25.dp)
                .clip(CircleShape)
                .background(iconTint.copy(alpha = .15f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Schedule,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(14.dp),
            )
        }
        Column(Modifier.padding(start = NexoraSpacing.xs)) {
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = c.textPrimary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = c.textMuted,
                maxLines = 1,
            )
        }
    }
}
