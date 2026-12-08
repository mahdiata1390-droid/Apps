package com.nexora.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nexora.app.data.prefs.AppSettings
import com.nexora.app.design.CircleIconButton
import com.nexora.app.design.GlassCard
import com.nexora.app.design.LocalNexoraColors
import com.nexora.app.design.PremiumHeroCard
import com.nexora.app.design.PremiumNavCard
import com.nexora.app.design.PremiumPageTitle
import com.nexora.app.i18n.LocalStrings

private val SimpleRoutes = setOf(Route.FITNESS, Route.HABITS, Route.FINANCE, Route.NOTES, Route.JOURNAL)

@Composable
fun MoreScreen(settings: AppSettings, onNavigate: (String) -> Unit) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val base = allModules(s)
    val fitness = remember(settings.persian, c) {
        ModuleEntry(
            title = if (settings.persian) "ورزش" else "Fitness",
            subtitle = if (settings.persian) "برنامه و سابقه تمرین" else "Plans and workout log",
            icon = Icons.Outlined.DirectionsRun,
            tint = c.info,
            route = Route.FITNESS,
        )
    }
    val modules = remember(base, fitness, settings.simpleMode) {
        val all = listOf(fitness) + base.filter { it.route != Route.ASSISTANT }
        if (settings.simpleMode) all.filter { it.route in SimpleRoutes } else all
    }
    val moduleRows = remember(modules) { modules.chunked(2) }
    val profileName = settings.profileName.ifBlank { if (settings.persian) "کاربر NEXORA" else "NEXORA user" }
    val profileSubtitle = settings.profileBio.ifBlank { if (settings.persian) "پروفایل شخصی خود را تنظیم کنید" else "Set up your personal profile" }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PageBottomPadding, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item(key = "title") {
                PremiumPageTitle(
                    if (settings.simpleMode && settings.persian) "ابزارهای اصلی" else if (settings.simpleMode) "Essentials" else s.appTagline,
                    if (settings.simpleMode && settings.persian) "ساده و سریع" else if (settings.simpleMode) "Simple and quick" else s.allModules,
                ) { CircleIconButton(Icons.Outlined.Settings, onClick = { onNavigate(Route.SETTINGS) }, size = 44.dp) }
            }
            item(key = "profile") {
                GlassCard(modifier = Modifier.fillMaxWidth(), glow = c.glow, onClick = { onNavigate(Route.PROFILE) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircleIconButton(Icons.Outlined.Person, onClick = { onNavigate(Route.PROFILE) }, size = 48.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(profileName, style = MaterialTheme.typography.titleMedium, color = c.textPrimary, maxLines = 1)
                            Spacer(Modifier.height(2.dp))
                            Text(profileSubtitle, style = MaterialTheme.typography.bodySmall, color = c.textMuted, maxLines = 2)
                        }
                    }
                }
            }
            item(key = "search") {
                GlassCard(Modifier.fillMaxWidth(), onClick = { onNavigate(Route.SEARCH) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Search, null, tint = c.textMuted, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(s.searchEverything, style = MaterialTheme.typography.bodyMedium, color = c.textMuted)
                    }
                }
            }
            item(key = "assistant") {
                PremiumHeroCard(
                    eyebrow = s.aiTitle,
                    value = "NEXORA AI",
                    supporting = if (settings.simpleMode && settings.persian) "حرف بزنید؛ من کار را انجام می‌دهم" else if (settings.simpleMode) "Ask plainly; I will help" else s.aiSubtitle,
                    icon = Icons.Outlined.AutoAwesome,
                    onClick = { onNavigate(Route.ASSISTANT) },
                )
            }
            items(moduleRows, key = { row -> row.joinToString("|") { it.route } }) { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { module -> PremiumNavCard(module.icon, module.title, module.subtitle, module.tint, { onNavigate(module.route) }, Modifier.weight(1f)) }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            item(key = "end") { Spacer(Modifier.height(6.dp)) }
        }
    }
}
