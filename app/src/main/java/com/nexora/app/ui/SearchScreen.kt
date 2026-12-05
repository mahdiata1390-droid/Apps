package com.nexora.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.app.core.Fmt
import com.nexora.app.data.prefs.AppSettings
import com.nexora.app.data.repo.SearchResult
import com.nexora.app.design.GlassCard
import com.nexora.app.design.LocalNexoraColors
import com.nexora.app.design.SearchField
import com.nexora.app.i18n.LocalStrings
import java.util.Locale

@Composable
fun SearchScreen(container: AppContainer, settings: AppSettings, onOpen: (String) -> Unit, onBack: () -> Unit) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val persian = settings.persian
    var query by remember { mutableStateOf("") }

    val results by remember(query) { container.search.search(query) }.collectAsStateWithLifecycle(initialValue = emptyList())

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        PageHeader(s.searchEverything, "${results.size} ${s.itemCount}", onBack = onBack)
        Column(Modifier.padding(horizontal = 16.dp)) {
            SearchField(query, { query = it }, s.searchHint)
        }
        Spacer(Modifier.height(10.dp))
        if (query.isBlank()) {
            Box(Modifier.padding(horizontal = 16.dp)) {
                EmptyCard(Icons.Outlined.Search, s.searchEverything, s.searchHint)
            }
        } else if (results.isEmpty()) {
            Box(Modifier.padding(horizontal = 16.dp)) {
                EmptyCard(Icons.Outlined.Search, s.noResults, s.noResultsDesc)
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PageBottomPadding,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(results, key = { "${it.type}-${it.id}" }) { result ->
                    GlassCard(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        padding = 12.dp,
                        onClick = { onOpen(routeFor(result)) }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(tintFor(result.type).copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(iconFor(result.type), contentDescription = null, tint = tintFor(result.type), modifier = Modifier.size(17.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(result.title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (result.subtitle.isNotBlank()) {
                                    Text(result.subtitle, style = MaterialTheme.typography.labelSmall, color = c.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            Text(
                                typeLabel(result.type, s),
                                style = MaterialTheme.typography.labelSmall,
                                color = c.textMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun routeFor(result: SearchResult): String = when (result.type) {
    "goal" -> Route.goal(result.id)
    "habit" -> Route.HABITS
    "note" -> Route.note(result.id)
    "journal" -> Route.journal(result.id)
    "project" -> Route.project(result.id)
    "event" -> Route.CALENDAR
    "transaction" -> Route.FINANCE
    "learning" -> Route.LEARNING
    else -> Route.TASKS
}

private fun iconFor(type: String): ImageVector = when (type) {
    "goal" -> Icons.Outlined.Flag
    "habit" -> Icons.Outlined.LocalFireDepartment
    "note", "journal" -> Icons.Outlined.EditNote
    "project" -> Icons.Outlined.FolderOpen
    "event" -> Icons.Outlined.CalendarMonth
    "transaction" -> Icons.Outlined.AccountBalanceWallet
    "learning" -> Icons.Outlined.MenuBook
    else -> Icons.Outlined.TaskAlt
}

@Composable
private fun tintFor(type: String) = when (type) {
    "goal" -> LocalNexoraColors.current.warning
    "habit" -> LocalNexoraColors.current.success
    "note", "journal" -> LocalNexoraColors.current.info
    "project" -> LocalNexoraColors.current.primary
    "event" -> LocalNexoraColors.current.secondary
    "transaction" -> LocalNexoraColors.current.success
    "learning" -> LocalNexoraColors.current.info
    else -> LocalNexoraColors.current.primary
}

@Composable
private fun typeLabel(type: String, s: com.nexora.app.i18n.AppStrings): String = when (type) {
    "goal" -> s.typeGoal
    "habit" -> s.typeHabit
    "note", "journal" -> s.typeNote
    "project" -> s.typeProject
    "event" -> s.typeEvent
    "transaction" -> s.typeTransaction
    "learning" -> s.typeLearning
    else -> s.typeTask
}
