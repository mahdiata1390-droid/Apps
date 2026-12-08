package com.nexora.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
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
import com.nexora.app.design.*
import com.nexora.app.i18n.LocalStrings

private data class MoreModule(
    val route: String,
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val tint: Color,
)

private val SimpleRoutes = setOf(Route.FITNESS, Route.HABITS, Route.FINANCE, Route.NOTES, Route.JOURNAL)

@Composable
fun MoreScreen(settings: AppSettings, onNavigate: (String) -> Unit) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    fun text(fa: String, en: String) = if (settings.persian) fa else en

    val modules = remember(settings.persian, settings.simpleMode, c) {
        val all = listOf(
            MoreModule(Route.FITNESS, Icons.Outlined.DirectionsRun, text("ورزش", "Fitness"), text("برنامه و سابقه تمرین", "Plans and workout log"), c.info),
            MoreModule(Route.HABITS, Icons.Outlined.LocalFireDepartment, text("عادت‌ها", "Habits"), text("پیگیری عادت‌های روزانه", "Track daily habits"), c.warning),
            MoreModule(Route.FINANCE, Icons.Outlined.AccountBalanceWallet, text("مالی", "Finance"), text("درآمد، هزینه و بودجه", "Income, expenses and budgets"), c.success),
            MoreModule(Route.NOTES, Icons.Outlined.EditNote, text("یادداشت‌ها", "Notes"), text("یادداشت‌های شخصی", "Personal notes"), c.info),
            MoreModule(Route.JOURNAL, Icons.Outlined.MenuBook, text("روزنگار", "Journal"), text("ثبت روزها و خاطرات", "Daily journal"), c.secondary),
            MoreModule(Route.GOALS, Icons.Outlined.Flag, text("اهداف", "Goals"), text("هدف‌ها و نقاط عطف", "Goals and milestones"), c.primary),
            MoreModule(Route.PROJECTS, Icons.Outlined.FolderOpen, text("پروژه‌ها", "Projects"), text("مدیریت پروژه‌ها", "Manage projects"), c.warning),
            MoreModule(Route.LEARNING, Icons.Outlined.School, text("یادگیری", "Learning"), text("کتاب، دوره و مطالعه", "Books, courses and study"), c.info),
            MoreModule(Route.LIFE, Icons.Outlined.FavoriteBorder, text("زندگی", "Life"), text("خرید، کارها و فعالیت‌ها", "Shopping, errands and activities"), c.secondary),
            MoreModule(Route.ANALYTICS, Icons.Outlined.Analytics, text("تحلیل‌ها", "Analytics"), text("آمار و روند پیشرفت", "Progress and trends"), c.glow),
        )
        if (settings.simpleMode) all.filter { it.route in SimpleRoutes } else all
    }
    val moduleRows = remember(modules) { modules.chunked(2) }
    val profileName = settings.profileName.ifBlank { text("کاربر NEXORA", "NEXORA user") }
    val profileSubtitle = settings.profileBio.ifBlank { text("پروفایل شخصی خود را تنظیم کنید", "Set up your personal profile") }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PageBottomPadding, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item(key = "title") {
                PremiumPageTitle(
                    if (settings.simpleMode) text("ابزارهای اصلی", "Essentials") else s.appTagline,
                    if (settings.simpleMode) text("ساده و سریع", "Simple and quick") else s.allModules,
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
                    supporting = if (settings.simpleMode) text("حرف بزنید؛ من کار را انجام می‌دهم", "Ask plainly; I will help") else s.aiSubtitle,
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
