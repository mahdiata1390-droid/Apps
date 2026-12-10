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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nexora.app.core.Fmt
import com.nexora.app.data.db.EventEntity

/** A calendar-specific visual language: time rail + event cards instead of generic list cards. */
@Composable
fun DailyAgendaTimeline(
    events: List<EventEntity>,
    persian: Boolean,
    modifier: Modifier = Modifier,
    onEventClick: (EventEntity) -> Unit,
) {
    val c = LocalNexoraColors.current
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        events.forEachIndexed { index, event ->
            val tint = remember(event.colorHex, c.primary) {
                runCatching { Color(android.graphics.Color.parseColor(event.colorHex)) }
                    .getOrDefault(c.primary)
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Column(
                    Modifier.width(58.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        if (event.allDay) "•" else Fmt.time(event.startAt, persian),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (index == 0) tint else c.textMuted,
                        fontWeight = if (index == 0) FontWeight.Bold else FontWeight.Medium,
                    )
                    Spacer(Modifier.height(7.dp))
                    Box(
                        Modifier
                            .size(11.dp)
                            .clip(CircleShape)
                            .background(tint)
                            .border(2.dp, c.background, CircleShape)
                    )
                    if (index != events.lastIndex) {
                        Box(
                            Modifier
                                .width(2.dp)
                                .height(66.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(tint.copy(alpha = .55f), c.border.copy(alpha = .18f))
                                    )
                                )
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                AgendaEventCard(
                    event = event,
                    persian = persian,
                    tint = tint,
                    modifier = Modifier.weight(1f),
                    onClick = { onEventClick(event) },
                )
            }
        }
    }
}

@Composable
private fun AgendaEventCard(
    event: EventEntity,
    persian: Boolean,
    tint: Color,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val c = LocalNexoraColors.current
    val shape = RoundedCornerShape(22.dp)
    GlassCard(
        modifier = modifier,
        glow = tint,
        onClick = onClick,
        padding = 0.dp,
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            tint.copy(alpha = .20f),
                            c.surface.copy(alpha = .94f),
                            c.surfaceHigh.copy(alpha = .86f),
                        )
                    ),
                    shape,
                )
        ) {
            Box(
                Modifier
                    .width(5.dp)
                    .height(94.dp)
                    .align(Alignment.CenterStart)
                    .background(tint)
            )
            Column(Modifier.padding(horizontal = 17.dp, vertical = 14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        event.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = c.textPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .background(tint.copy(alpha = .16f))
                            .padding(horizontal = 9.dp, vertical = 5.dp)
                    ) {
                        Text(
                            if (event.allDay) "روز کامل" else Fmt.time(event.endAt, persian),
                            style = MaterialTheme.typography.labelSmall,
                            color = tint,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Schedule, null, tint = c.textMuted, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(
                        if (event.allDay) Fmt.date(event.startAt, persian, false)
                        else "${Fmt.time(event.startAt, persian)} – ${Fmt.time(event.endAt, persian)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textMuted,
                    )
                    if (event.location.isNotBlank()) {
                        Spacer(Modifier.width(12.dp))
                        Icon(Icons.Outlined.LocationOn, null, tint = tint, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            event.location,
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
