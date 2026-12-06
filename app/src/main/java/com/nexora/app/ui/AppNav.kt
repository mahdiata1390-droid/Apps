package com.nexora.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nexora.app.data.prefs.AppSettings
import com.nexora.app.design.LocalNexoraColors
import com.nexora.app.design.NexoraBackground
import com.nexora.app.design.floatingGlass
import com.nexora.app.i18n.LocalStrings

private data class Tab(val route: String, val icon: ImageVector, val label: String)

private val MainRoutes = setOf(Route.DASHBOARD, Route.TASKS, Route.CALENDAR, Route.ASSISTANT, Route.MORE)

@Composable
fun NexoraRoot(container: AppContainer, settings: AppSettings) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route

    CompositionLocalProvider(LocalAppContainer provides container) {
        NexoraBackground {
            Box(Modifier.fillMaxSize()) {
                NavHost(
                    navController = nav,
                    startDestination = Route.DASHBOARD,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    composable(Route.DASHBOARD) { DashboardScreen(container, settings) { target -> nav.navigate(target) } }
                    composable(Route.TASKS) { TasksScreen(container, settings) }
                    composable(Route.MORE) { MoreScreen(settings) { target -> nav.navigate(target) } }
                    composable(Route.CALENDAR) { CalendarScreen(container, settings) }
                    composable(Route.ASSISTANT) { AssistantScreen(container, settings) }
                    composable(Route.GOALS) { GoalsScreen(container, settings) { id -> nav.navigate(Route.goal(id)) } }
                    composable(Route.GOAL_DETAIL, arguments = listOf(navArgument("id") { type = NavType.LongType })) { backStackEntry ->
                        GoalDetailScreen(container, settings, backStackEntry.arguments?.getLong("id") ?: 0L) { nav.popBackStack() }
                    }
                    composable(Route.HABITS) { HabitsScreen(container, settings) }
                    composable(Route.FINANCE) { FinanceScreen(container, settings) }
                    composable(Route.NOTES) { NotesScreen(container, settings) { id -> nav.navigate(Route.note(id)) } }
                    composable(Route.NOTE_EDITOR, arguments = listOf(navArgument("id") { type = NavType.LongType })) { backStackEntry ->
                        NoteEditorScreen(container, settings, backStackEntry.arguments?.getLong("id") ?: -1L, false) { nav.popBackStack() }
                    }
                    composable(Route.JOURNAL) { JournalScreen(container, settings) { id -> nav.navigate(Route.journal(id)) } }
                    composable(Route.JOURNAL_EDITOR, arguments = listOf(navArgument("id") { type = NavType.LongType })) { backStackEntry ->
                        NoteEditorScreen(container, settings, backStackEntry.arguments?.getLong("id") ?: -1L, true) { nav.popBackStack() }
                    }
                    composable(Route.PROJECTS) { ProjectsScreen(container, settings) { id -> nav.navigate(Route.project(id)) } }
                    composable(Route.PROJECT_DETAIL, arguments = listOf(navArgument("id") { type = NavType.LongType })) { backStackEntry ->
                        ProjectDetailScreen(container, settings, backStackEntry.arguments?.getLong("id") ?: 0L) { nav.popBackStack() }
                    }
                    composable(Route.LEARNING) { LearningScreen(container, settings) }
                    composable(Route.LIFE) { LifeScreen(container, settings) }
                    composable(Route.ANALYTICS) { AnalyticsScreen(container, settings) }
                    composable(Route.NOTIFICATIONS) { NotificationsScreen(container, settings) { nav.popBackStack() } }
                    composable(Route.SETTINGS) { SettingsScreen(container, settings) { nav.popBackStack() } }
                    composable(Route.SEARCH) {
                        SearchScreen(container, settings, onOpen = { target -> nav.navigate(target) }, onBack = { nav.popBackStack() })
                    }
                }
                if (route != null && route in MainRoutes) {
                    NexoraBottomBar(route, nav, Modifier.align(Alignment.BottomCenter))
                }
            }
        }
    }
}

private fun NavHostController.goTab(route: String) {
    navigate(route) {
        popUpTo(Route.DASHBOARD) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
private fun NexoraBottomBar(currentRoute: String, nav: NavHostController, modifier: Modifier = Modifier) {
    val c = LocalNexoraColors.current
    val s = LocalStrings.current
    val left = remember(s) {
        listOf(
            Tab(Route.DASHBOARD, Icons.Outlined.Home, s.dashboard),
            Tab(Route.CALENDAR, Icons.Outlined.CalendarMonth, s.calendar),
        )
    }
    val right = remember(s) {
        listOf(
            Tab(Route.TASKS, Icons.Outlined.TaskAlt, s.tasks),
            Tab(Route.MORE, Icons.Outlined.Apps, s.more),
        )
    }
    val barShape = RoundedCornerShape(30.dp)

    Row(
        modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .floatingGlass(shape = barShape, tint = c.primary, elevation = 18.dp)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        left.forEach { tab -> BarTab(tab, currentRoute == tab.route, Modifier.weight(1f)) { nav.goTab(tab.route) } }
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            AiOrb(selected = currentRoute == Route.ASSISTANT, label = s.assistant) {
                if (currentRoute != Route.ASSISTANT) nav.goTab(Route.ASSISTANT)
            }
        }
        right.forEach { tab -> BarTab(tab, currentRoute == tab.route, Modifier.weight(1f)) { nav.goTab(tab.route) } }
    }
}

@Composable
private fun BarTab(tab: Tab, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val c = LocalNexoraColors.current
    val tint = if (selected) c.glow else c.textMuted
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(enabled = !selected) { onClick() }
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(tab.icon, contentDescription = tab.label, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(3.dp))
        Text(tab.label, style = MaterialTheme.typography.labelSmall, color = if (selected) c.textPrimary else c.textMuted, maxLines = 1)
        Spacer(Modifier.height(3.dp))
        Box(
            Modifier
                .size(4.dp)
                .clip(CircleShape)
                .background(if (selected) c.glow else Color.Transparent)
        )
    }
}

/** Raised glowing centre button for the AI assistant, as in the reference design. */
@Composable
private fun AiOrb(selected: Boolean, label: String, onClick: () -> Unit) {
    val c = LocalNexoraColors.current
    Box(
        Modifier
            .size(54.dp)
            .shadow(16.dp, CircleShape, ambientColor = c.primary, spotColor = c.primary)
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(c.glow, c.primary, c.primaryDeep)))
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = Color.White.copy(alpha = if (selected) 0.85f else 0.45f),
                shape = CircleShape,
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Outlined.AutoAwesome, contentDescription = label, tint = Color.White, modifier = Modifier.size(26.dp))
    }
}
