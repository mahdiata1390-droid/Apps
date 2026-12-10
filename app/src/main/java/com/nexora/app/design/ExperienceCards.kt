package com.nexora.app.design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

private val ExperienceShape = RoundedCornerShape(26.dp)

@Composable
fun AssistantCommandDeck(
    title: String,
    subtitle: String,
    listening: Boolean,
    cloud: Boolean,
    modifier: Modifier = Modifier,
) {
    val c = LocalNexoraColors.current
    val tint = if (listening) c.danger else if (cloud) c.info else c.primary
    Box(
        modifier
            .fillMaxWidth()
            .clip(ExperienceShape)
            .background(Brush.linearGradient(listOf(c.primaryDeep.copy(.88f), tint.copy(.30f), c.surfaceHigh.copy(.92f))))
            .border(1.dp, Brush.linearGradient(listOf(Color.White.copy(.30f), tint.copy(.45f), Color.Transparent)), ExperienceShape)
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(58.dp).clip(CircleShape)
                    .background(Brush.radialGradient(listOf(tint.copy(.85f), tint.copy(.18f))))
                    .border(1.dp, Color.White.copy(.30f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(27.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(.72f), maxLines = 2)
            }
            StatusDot(tint)
        }
    }
}

@Composable
fun HabitMomentumCard(
    title: String,
    streak: Int,
    weekDone: Int,
    weekTarget: Int,
    completion: Float,
    completedToday: Boolean,
    tint: Color,
    onToggle: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalNexoraColors.current
    val active = if (completedToday) c.success else tint
    GlassCard(modifier.fillMaxWidth(), glow = active, onClick = onClick, shape = RoundedCornerShape(24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(56.dp).clip(CircleShape)
                    .background(Brush.radialGradient(listOf(active.copy(.38f), active.copy(.08f))))
                    .border(1.dp, active.copy(.50f), CircleShape)
                    .pressScale(onClick = onToggle),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.LocalFireDepartment, null, tint = active, modifier = Modifier.size(27.dp))
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(5.dp))
                Text("$streak × streak  ·  $weekDone/$weekTarget", style = MaterialTheme.typography.labelMedium, color = c.textMuted)
            }
            Text("${(completion.coerceIn(0f, 1f) * 100).toInt()}%", style = MaterialTheme.typography.titleMedium, color = active, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(13.dp))
        NexoraProgressBar(completion.coerceIn(0f, 1f), color = active)
    }
}

@Composable
fun ModuleLaunchCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalNexoraColors.current
    Box(
        modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(tint.copy(.20f), c.surface.copy(.92f), c.surfaceHigh.copy(.85f))))
            .border(1.dp, Brush.linearGradient(listOf(tint.copy(.55f), Color.White.copy(.12f), Color.Transparent)), RoundedCornerShape(24.dp))
            .pressScale(onClick = onClick)
            .padding(15.dp)
    ) {
        Column {
            Box(Modifier.size(44.dp).clip(CircleShape).background(tint.copy(.20f)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = tint, modifier = Modifier.size(23.dp))
            }
            Spacer(Modifier.height(15.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = c.textMuted, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun StatusDot(color: Color) {
    Box(Modifier.size(12.dp).clip(CircleShape).background(color).border(2.dp, Color.White.copy(.50f), CircleShape))
}
