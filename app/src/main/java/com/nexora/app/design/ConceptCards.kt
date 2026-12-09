package com.nexora.app.design

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.min

@Composable
fun ActivityRingsCard(
    minutes: Int,
    calories: Int,
    sessions: Int,
    persian: Boolean,
    modifier: Modifier = Modifier,
) {
    val c = LocalNexoraColors.current
    val minuteProgress = (minutes / 150f).coerceIn(0f, 1f)
    val calorieProgress = (calories / 1200f).coerceIn(0f, 1f)
    val sessionProgress = (sessions / 4f).coerceIn(0f, 1f)

    GlassCard(modifier = modifier.fillMaxWidth(), glow = c.secondary, padding = 18.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(132.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(126.dp)) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val tracks = listOf(
                        Triple(52.dp.toPx(), c.primary, minuteProgress),
                        Triple(39.dp.toPx(), c.secondary, calorieProgress),
                        Triple(26.dp.toPx(), c.success, sessionProgress),
                    )
                    tracks.forEach { (radius, color, progress) ->
                        drawCircle(color.copy(alpha = 0.14f), radius, center, style = Stroke(8.dp.toPx(), cap = StrokeCap.Round))
                        drawArc(
                            color = color,
                            startAngle = -90f,
                            sweepAngle = 360f * progress,
                            useCenter = false,
                            topLeft = Offset(center.x - radius, center.y - radius),
                            size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                            style = Stroke(8.dp.toPx(), cap = StrokeCap.Round),
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${(minuteProgress * 100).toInt()}%", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = c.textPrimary)
                    Text(if (persian) "هدف هفتگی" else "weekly goal", style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                }
            }
            Spacer(Modifier.size(18.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(if (persian) "فعالیت این هفته" else "This week's activity", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                ActivityLegend(c.primary, if (persian) "زمان تمرین" else "Training", if (persian) "$minutes دقیقه" else "$minutes min")
                ActivityLegend(c.secondary, if (persian) "انرژی" else "Energy", if (persian) "$calories کالری" else "$calories kcal")
                ActivityLegend(c.success, if (persian) "جلسه" else "Sessions", sessions.toString())
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(
            Modifier.fillMaxWidth().background(c.primary.copy(alpha = 0.09f), RoundedCornerShape(14.dp)).padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(if (persian) "هدف پیشنهادی" else "Suggested target", style = MaterialTheme.typography.labelMedium, color = c.textMuted)
            Text(if (persian) "۱۵۰ دقیقه · ۴ جلسه" else "150 min · 4 sessions", style = MaterialTheme.typography.labelMedium, color = c.primary)
        }
    }
}

@Composable
private fun ActivityLegend(color: Color, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(9.dp).background(color, CircleShape))
        Spacer(Modifier.size(8.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = LocalNexoraColors.current.textMuted, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.labelLarge, color = LocalNexoraColors.current.textPrimary)
    }
}
