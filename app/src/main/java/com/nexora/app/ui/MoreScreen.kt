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
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.nexora.app.data.prefs.AppSettings
import com.nexora.app.design.CircleIconButton
import com.nexora.app.design.GlassCard
import com.nexora.app.design.LocalNexoraColors
import com.nexora.app.design.ModuleLaunchCard
import com.nexora.app.design.NexoraScreenPadding
import com.nexora.app.design.NexoraSpacing
import com.nexora.app.design.PremiumHeroCard
import com.nexora.app.design.PremiumPageTitle
import com.nexora.app.i18n.LocalStrings

private data class MoreModule(val route: String, val icon: ImageVector, val title: String, val subtitle: String, val tint: Color)
private val SimpleRoutes = setOf(Route.FITNESS, Route.HABITS, Route.FINANCE, Route.NOTES, Route.JOURNAL)

@Composable
fun MoreScreen(settings: AppSettings, onNavigate: (String) -> Unit) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    fun text(fa: String, en: String) = if (settings.persian) fa else en

    val modules = remember(settings.persian, settings.simpleMode, c) {
        val all = listOf(
            MoreModule(Route.FITNESS, Icons.Outlined.DirectionsRun, text("ورزش", "Fitness"), text("برنامه و سابقه تمرین", "Plans and workout log"), c.info),
            MoreModule(Route.HABITS, Icons.Outlined.LocalFireDepartment, text("عادت‌ها", "Habits"), text("روتین‌های روزانه", "Daily routines"), c.warning),
            MoreModule(Route.FINANCE, Icons.Outlined.AccountBalanceWallet, text("مالی", "Finance"), text("درآمد، هزینه و بودجه", "Income, expenses and budgets"), c.success),
            MoreModule(Route.NOTES, Icons.Outlined.EditNote, text("یادداشت‌ها", "Notes"), text("ثبت سریع فکرها", "Capture ideas quickly"), c.info),
            MoreModule(Route.JOURNAL, Icons.Outlined.MenuBook, text("روزنگار", "Journal"), text("روزها و خاطرات", "Days and memories"), c.secondary),
            MoreModule(Route.GOALS, Icons.Outlined.Flag, text("اهداف", "Goals"), text("هدف‌ها و نقاط عطف", "Goals and milestones"), c.primary),
            MoreModule(Route.PROJECTS, Icons.Outlined.FolderOpen, text("پروژه‌ها", "Projects"), text("کارهای چندمرحله‌ای", "Multi-step work"), c.warning),
            MoreModule(Route.LEARNING, Icons.Outlined.School, text("یادگیری", "Learning"), text("کتاب، دوره و مطالعه", "Books, courses and study"), c.info),
            MoreModule(Route.LIFE, Icons.Outlined.FavoriteBorder, text("زندگی", "Life"), text("خرید و فعالیت‌ها", "Shopping and activities"), c.secondary),
            MoreModule(Route.ANALYTICS, Icons.Outlined.Analytics, text("تحلیل‌ها", "Analytics"), text("روند و پیشرفت", "Trends and progress"), c.glow),
        )
        if (settings.simpleMode) all.filter { it.route in SimpleRoutes } else all
    }
    val moduleRows = remember(modules) { modules.chunked(2) }
    val profileName = settings.profileName.ifBlank { text("کاربر NEXORA", "NEXORA user") }
    val profileSubtitle = settings.profileBio.ifBlank { text("پروفایل و ترجیحات شخصی", "Profile and personal preferences") }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = NexoraScreenPadding,
            verticalArrangement = Arrangement.spacedBy(NexoraSpacing.cardGap),
        ) {
            item(key = "title") {
                PremiumPageTitle(
                    title = if (settings.simpleMode) text("ابزارهای اصلی", "Essentials") else text("فضای شما", "Your space"),
                    subtitle = if (settings.simpleMode) text("همه‌چیز ساده و در دسترس", "Everything simple and close") else s.allModules,
                ) {
                    CircleIconButton(Icons.Outlined.Settings, onClick = { onNavigate(Route.SETTINGS) }, size = 44.dp)
                }
            }
            item(key = "profile") {
                GlassCard(modifier = Modifier.fillMaxWidth(), glow = c.glow, onClick = { onNavigate(Route.PROFILE) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircleIconButton(Icons.Outlined.Person, onClick = { onNavigate(Route.PROFILE) }, size = 52.dp)
                        Spacer(Modifier.width(NexoraSpacing.sm))
                        Column(Modifier.weight(1f)) {
                            Text(profileName, style = MaterialTheme.typography.titleMedium, color = c.textPrimary, maxLines = 1)
                            Spacer(Modifier.height(3.dp))
                            Text(profileSubtitle, style = MaterialTheme.typography.bodySmall, color = c.textMuted, maxLines = 2)
                        }
                    }
                }
            }
            item(key = "search") {
                GlassCard(Modifier.fillMaxWidth(), onClick = { onNavigate(Route.SEARCH) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Search, contentDescription = null, tint = c.textMuted, modifier = Modifier.size(21.dp))
                        Spacer(Modifier.width(NexoraSpacing.sm))
                        Text(s.searchEverything, style = MaterialTheme.typography.bodyMedium, color = c.textMuted)
                    }
                }
            }
            item(key = "assistant") {
                PremiumHeroCard(
                    eyebrow = if (settings.simpleMode) text("کمک سریع", "Quick help") else s.aiTitle,
                    value = "NEXORA AI",
                    supporting = if (settings.simpleMode) text("حرف بزنید؛ من کار را انجام می‌دهم", "Ask plainly; I will help") else s.aiSubtitle,
                    icon = Icons.Outlined.AutoAwesome,
                    onClick = { onNavigate(Route.ASSISTANT) },
                )
            }
            items(moduleRows, key = { row -> row.joinToString("|") { it.route } }) { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(NexoraSpacing.sm)) {
                    row.forEach { module ->
                        ModuleLaunchCard(
                            icon = module.icon,
                            title = module.title,
                            subtitle = module.subtitle,
                            tint = module.tint,
                            onClick = { onNavigate(module.route) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            item(key = "end") { Spacer(Modifier.height(NexoraSpacing.xs)) }
        }
    }
}
