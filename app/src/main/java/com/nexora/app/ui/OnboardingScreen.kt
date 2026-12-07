package com.nexora.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nexora.app.data.prefs.AppSettings
import com.nexora.app.data.prefs.UiMode
import com.nexora.app.design.LocalNexoraColors
import com.nexora.app.design.NexoraButton
import com.nexora.app.design.PremiumNebulaBackground
import com.nexora.app.design.liquidGlass
import kotlinx.coroutines.launch

/**
 * First-launch screen. Lets the user choose between a stripped-down "simple"
 * experience and the full "advanced" one. Nothing else is asked here on purpose:
 * one decision, then straight into the app.
 */
@Composable
fun OnboardingScreen(container: AppContainer, settings: AppSettings) {
    val c = LocalNexoraColors.current
    val scope = rememberCoroutineScope()
    val persian = settings.persian

    var selected by remember { mutableStateOf(UiMode.SIMPLE) }

    Box(Modifier.fillMaxSize()) {
        PremiumNebulaBackground()
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
        ) {
            Spacer(Modifier.height(34.dp))

            Box(
                Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(c.primary, c.glow.copy(alpha = 0.85f))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(34.dp)
                )
            }

            Spacer(Modifier.height(22.dp))
            Text(
                if (persian) "به NEXORA خوش آمدید" else "Welcome to NEXORA",
                style = MaterialTheme.typography.headlineMedium,
                color = c.textPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                if (persian) {
                    "برنامه را چطور می‌خواهید؟ هر وقت بخواهید می‌توانید از تنظیمات عوضش کنید."
                } else {
                    "How would you like the app? You can change this any time in settings."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = c.textMuted
            )

            Spacer(Modifier.height(26.dp))

            ModeCard(
                icon = Icons.Outlined.TaskAlt,
                title = if (persian) "ساده" else "Simple",
                subtitle = if (persian) "پیشنهاد ما برای شروع" else "Recommended to start",
                bullets = if (persian) {
                    listOf(
                        "فقط کارها، تقویم و دستیار",
                        "صفحه اصلی خلوت و بدون شلوغی",
                        "دکمه‌های بزرگ‌تر و خواناتر",
                    )
                } else {
                    listOf(
                        "Only tasks, calendar and assistant",
                        "A calm, uncluttered home screen",
                        "Bigger, easier to read controls",
                    )
                },
                tint = c.success,
                selected = selected == UiMode.SIMPLE,
                onClick = { selected = UiMode.SIMPLE }
            )

            Spacer(Modifier.height(14.dp))

            ModeCard(
                icon = Icons.Outlined.Dashboard,
                title = if (persian) "پیشرفته" else "Advanced",
                subtitle = if (persian) "همه امکانات NEXORA" else "Everything NEXORA offers",
                bullets = if (persian) {
                    listOf(
                        "مالی، اهداف، عادت‌ها، پروژه‌ها و یادگیری",
                        "گزارش‌ها و نمودارهای کامل",
                        "تنظیمات دقیق هر بخش",
                    )
                } else {
                    listOf(
                        "Finance, goals, habits, projects and learning",
                        "Full reports and charts",
                        "Fine-grained settings for every module",
                    )
                },
                tint = c.primary,
                selected = selected == UiMode.ADVANCED,
                onClick = { selected = UiMode.ADVANCED }
            )

            Spacer(Modifier.height(24.dp))

            NexoraButton(
                if (persian) "شروع کنیم" else "Let's start",
                {
                    scope.launch { container.settings.setUiMode(selected) }
                },
                Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Outlined.Tune,
                    contentDescription = null,
                    tint = c.textMuted,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    if (persian) "قابل تغییر از تنظیمات" else "Changeable from settings",
                    style = MaterialTheme.typography.labelSmall,
                    color = c.textMuted
                )
            }
            Spacer(Modifier.height(26.dp))
        }
    }
}

@Composable
private fun ModeCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    bullets: List<String>,
    tint: Color,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val c = LocalNexoraColors.current
    val shape = RoundedCornerShape(24.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .liquidGlass(shape = shape, tint = if (selected) tint else c.surface)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) tint.copy(alpha = 0.75f) else c.border,
                shape = shape
            )
            .clickable { onClick() }
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(tint.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    color = c.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = c.textMuted)
            }
            Box(
                Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(if (selected) tint else Color.Transparent)
                    .border(1.dp, if (selected) tint else c.border, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(
                        Icons.Outlined.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        bullets.forEach { line ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(tint.copy(alpha = 0.8f))
                )
                Spacer(Modifier.width(9.dp))
                Text(line, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
            }
        }
    }
}
