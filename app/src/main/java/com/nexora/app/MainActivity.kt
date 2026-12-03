package com.nexora.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.app.core.Dates
import com.nexora.app.core.Fmt
import com.nexora.app.data.db.TaskEntity
import com.nexora.app.data.prefs.AppSettings
import com.nexora.app.design.EmptyState
import com.nexora.app.design.GlassCard
import com.nexora.app.design.LocalNexoraColors
import com.nexora.app.design.NexoraBackground
import com.nexora.app.design.NexoraTheme
import com.nexora.app.design.ScreenTitle
import com.nexora.app.design.SectionHeader
import com.nexora.app.design.StatTile
import com.nexora.app.i18n.AppStrings
import com.nexora.app.i18n.EnStrings
import com.nexora.app.i18n.FaStrings
import com.nexora.app.i18n.LocalStrings

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as NexoraApp
        setContent {
            val settings by app.settings.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
            val strings: AppStrings = if (settings.persian) FaStrings else EnStrings
            val darkTheme = when (settings.themeMode) {
                "light" -> false
                "system" -> isSystemInDarkTheme()
                else -> true
            }
            NexoraTheme(darkTheme = darkTheme) {
                CompositionLocalProvider(LocalStrings provides strings) {
                    HomeScreen(app = app, settings = settings, strings = strings)
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(app: NexoraApp, settings: AppSettings, strings: AppStrings) {
    val tasks by app.database.taskDao().observeMain().collectAsStateWithLifecycle(initialValue = emptyList())
    val today = tasks.filter { it.dueAt?.let(Dates::isToday) == true }
    val hour = Dates.toLocalDateTime(Dates.now()).hour
    val greeting = when {
        hour < 12 -> strings.greetingMorning
        hour < 17 -> strings.greetingAfternoon
        hour < 22 -> strings.greetingEvening
        else -> strings.greetingNight
    }
    val c = LocalNexoraColors.current

    NexoraBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 20.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { ScreenTitle(greeting, strings.appTagline) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatTile(
                        label = strings.dashboard,
                        value = "${today.count { it.completed }}/${today.size}",
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.CheckCircle,
                        tint = c.success
                    )
                    StatTile(
                        label = strings.tasks,
                        value = tasks.count { !it.completed }.toString(),
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.TaskAlt,
                        tint = c.primary
                    )
                }
            }
            item { SectionHeader(strings.todaysTasks) }
            if (today.isEmpty()) {
                item { EmptyState(Icons.Outlined.TaskAlt, strings.todaysTasks, strings.noTasksToday) }
            } else {
                items(today, key = { it.id }) { task -> TaskRow(task, settings.persian) }
            }
        }
    }
}

@Composable
private fun TaskRow(task: TaskEntity, persian: Boolean) {
    val c = LocalNexoraColors.current
    GlassCard(modifier = Modifier.fillMaxWidth(), glow = if (task.completed) c.success else null) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(
                imageVector = if (task.completed) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (task.completed) c.success else c.textMuted
            )
            Column(Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = c.textPrimary,
                    textDecoration = if (task.completed) TextDecoration.LineThrough else null
                )
                task.dueAt?.let { due ->
                    Text(Fmt.time(due, persian), style = MaterialTheme.typography.labelMedium, color = c.textMuted)
                }
            }
        }
    }
}
