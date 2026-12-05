package com.nexora.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nexora.app.data.prefs.AppSettings
import com.nexora.app.design.GlassCard
import com.nexora.app.design.LocalNexoraColors
import com.nexora.app.i18n.LocalStrings

@Composable
fun MoreScreen(settings: AppSettings, onNavigate: (String) -> Unit) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val moduleRows = allModules(s).chunked(2)
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        PageHeader(s.appTagline, s.allModules)
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 118.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                GlassCard(
                    Modifier.fillMaxWidth(),
                    glow = c.primary,
                    onClick = { onNavigate(Route.SEARCH) }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Search, contentDescription = null, tint = c.primary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(s.searchEverything, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                    }
                }
            }
            item {
                GlassCard(
                    Modifier.fillMaxWidth(),
                    glow = c.glow,
                    onClick = { onNavigate(Route.ASSISTANT) }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = c.glow, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(s.aiTitle, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                            Text(s.aiSubtitle, style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = c.textMuted)
                    }
                }
            }
            items(moduleRows) { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { module ->
                        ModuleCard(
                            icon = module.icon,
                            title = module.title,
                            subtitle = module.subtitle,
                            tint = module.tint,
                            onClick = { onNavigate(module.route) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            item { Spacer(Modifier.height(6.dp)) }
        }
    }
}
