package com.nexora.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.nexora.app.data.db.GoalEntity
import com.nexora.app.data.db.TaskEntity
import com.nexora.app.data.db.TransactionEntity
import com.nexora.app.data.db.WorkoutEntity
import com.nexora.app.design.GlassCard
import com.nexora.app.design.LocalNexoraColors

data class AchievementBadge(
    val titleFa: String,
    val titleEn: String,
    val descriptionFa: String,
    val descriptionEn: String,
    val icon: ImageVector,
    val color: Color,
    val unlocked: Boolean,
)

fun calculateAchievements(
    tasks: List<TaskEntity>,
    transactions: List<TransactionEntity>,
    workouts: List<WorkoutEntity>,
    goals: List<GoalEntity>,
): List<AchievementBadge> {
    val completedTasks = tasks.count { it.completed }
    return listOf(
        AchievementBadge("شروع قدرتمند", "Strong start", "اولین کار انجام شد", "Complete your first task", Icons.Outlined.CheckCircle, Color(0xFF38BDF8), completedTasks >= 1),
        AchievementBadge("ده‌تایی", "Task ten", "۱۰ کار را کامل کن", "Complete 10 tasks", Icons.Outlined.EmojiEvents, Color(0xFFFBBF24), completedTasks >= 10),
        AchievementBadge("اولین ثبت مالی", "Money tracker", "اولین درآمد یا هزینه را ثبت کن", "Log your first transaction", Icons.Outlined.Payments, Color(0xFF34D399), transactions.isNotEmpty()),
        AchievementBadge("شروع حرکت", "Get moving", "اولین تمرین را ثبت کن", "Log your first workout", Icons.Outlined.FitnessCenter, Color(0xFFFB7185), workouts.isNotEmpty()),
        AchievementBadge("هدف‌گذار", "Goal setter", "اولین هدف را بساز", "Create your first goal", Icons.Outlined.Flag, Color(0xFFA78BFA), goals.isNotEmpty()),
        AchievementBadge("پیگیر", "Consistent", "۵ جلسه تمرین ثبت کن", "Log 5 workouts", Icons.Outlined.EmojiEvents, Color(0xFF2DD4BF), workouts.size >= 5),
    )
}

@Composable
fun AchievementSection(badges: List<AchievementBadge>, persian: Boolean) {
    val c = LocalNexoraColors.current
    val unlocked = badges.count { it.unlocked }
    GlassCard(Modifier.fillMaxWidth(), glow = c.glow) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(if (persian) "نشان‌های من" else "My achievements", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                    Text(if (persian) "$unlocked از ${badges.size} نشان باز شده" else "$unlocked of ${badges.size} unlocked", style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                }
                Icon(Icons.Outlined.EmojiEvents, null, tint = Color(0xFFFBBF24), modifier = Modifier.size(30.dp))
            }
            badges.forEach { badge ->
                val activeColor = if (badge.unlocked) badge.color else c.textMuted.copy(alpha = 0.45f)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(42.dp).background(activeColor.copy(alpha = if (badge.unlocked) 0.20f else 0.08f), CircleShape), contentAlignment = Alignment.Center) {
                        Icon(badge.icon, null, tint = activeColor, modifier = Modifier.size(22.dp))
                    }
                    Column(Modifier.weight(1f)) {
                        Text(if (persian) badge.titleFa else badge.titleEn, style = MaterialTheme.typography.bodyLarge, color = if (badge.unlocked) c.textPrimary else c.textMuted)
                        Text(if (persian) badge.descriptionFa else badge.descriptionEn, style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                    }
                    Text(if (badge.unlocked) "✓" else "○", color = activeColor, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}
