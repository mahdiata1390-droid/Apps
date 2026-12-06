package com.nexora.app.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.navArgument
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nexora.app.data.prefs.AppSettings
import com.nexora.app.design.CapsuleShape
import com.nexora.app.design.LocalNexoraColors
import com.nexora.app.design.NexoraBackground
import com.nexora.app.design.liquidGlass
import com.nexora.app.i18n.LocalStrings

private data class Tab(val route: String, val icon: ImageVector, val label: String)

@Composable
fun NexoraRoot(container: AppContainer, settings: AppSettings) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val mainRoutes = setOf(Route.DASHBOARD, Route.TASKS, Route.CALENDAR, Route.ASSISTANT, Route.MORE)

    CompositionLocalProvider(LocalAppContainer provides container) {
        NexoraBackground {
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f)) {
                    NavHost(navController = nav, startDestination = Route.DASHBOARD, modifier = Modifier.fillMaxSize()) {
                        composable(Route.DASHBOARD) {
                            DashboardScreen(container, settings) { target -> nav.navigate(target) }
                        }
                        composable(Route.TASKS) {
                            TasksScreen(container, settings)
                        }
                        composable(Route.MORE) {
                            MoreScreen(settings) { target -> nav.navigate(target) }
                        }
                        composable(Route.CALENDAR) {
                            CalendarScreen(container, settings)
                        }
                        composable(Route.ASSISTANT) {
                            AssistantScreen(container, settings)
                        }
                        composable(Route.GOALS) {
                            GoalsScreen(container, settings) { id -> nav.navigate(Route.goal(id)) }
                        }
                        composable(
                            Route.GOAL_DETAIL,
                            arguments = listOf(navArgument("id") { type = NavType.LongType })
                        ) { entry ->
                            GoalDetailScreen(
                                container = container,
                                settings = settings,
                                goalId = entry.arguments?.getLong("id") ?: 0L,
                                onBack = { nav.popBackStack() }
                            )
                        }
                        composable(Route.HABITS) {
                            HabitsScreen(container, settings)
                        }
                        composable(Route.FINANCE) {
                            FinanceScreen(container, settings)
                        }
                        composable(Route.NOTES) {
                            NotesScreen(container, settings) { id -> nav.navigate(Route.note(id)) }
                        }
                        composable(
                            Route.NOTE_EDITOR,
                            arguments = listOf(navArgument("id") { type = NavType.LongType })
                        ) { entry ->
                            NoteEditorScreen(
                                container = container,
                                settings = settings,
                                noteId = entry.arguments?.getLong("id") ?: -1L,
                                journal = false,
                                onBack = { nav.popBackStack() }
                            )
                        }
                        composable(Route.JOURNAL) {
                            JournalScreen(container, settings) { id -> nav.navigate(Route.journal(id)) }
                        }
                        composable(
                            Route.JOURNAL_EDITOR,
                            arguments = listOf(navArgument("id") { type = NavType.LongType })
                        ) { entry ->
                            NoteEditorScreen(
                                container = container,
                                settings = settings,
                                noteId = entry.arguments?.getLong("id") ?: -1L,
                                journal = true,
                                onBack = { nav.popBackStack() }
                            )
                        }
                        composable(Route.PROJECTS) {
                            ProjectsScreen(container, settings) { id -> nav.navigate(Route.project(id)) }
                        }
                        composable(
                            Route.PROJECT_DETAIL,
                            arguments = listOf(navArgument("id") { type = NavType.LongType })
                        ) { entry ->
                            ProjectDetailScreen(
                                container = container,
                                settings = settings,
                                projectId = entry.arguments?.getLong("id") ?: 0L,
                                onBack = { nav.popBackStack() }
                            )
                        }
                        composable(Route.LEARNING) {
                            LearningScreen(container, settings)
                        }
                        composable(Route.LIFE) {
                            LifeScreen(container, settings)
                        }
                        composable(Route.ANALYTICS) {
                            AnalyticsScreen(container, settings)
                        }
                        composable(Route.NOTIFICATIONS) {
                            NotificationsScreen(container, settings) { nav.popBackStack() }
                        }
                        composable(Route.SETTINGS) {
                            SettingsScreen(container, settings) { nav.popBackStack() }
                        }
                        composable(Route.SEARCH) {
                            SearchScreen(
                                container = container,
                                settings = settings,
                                onOpen = { target -> nav.navigate(target) },
                                onBack = { nav.popBackStack() }
                            )
                        }
                    }
                }
                if (route != null && route in mainRoutes) {
                    NexoraBottomBar(route, nav)
                }
            }
        }
    }
}

/**
 * Floating Liquid Glass tab bar inspired by Glisse's TabBar: one capsule of glass with a lit
 * glass thumb behind the selected tab. Layout direction is inherited, so Persian is mirrored.
 */
@Composable
private fun NexoraBottomBar(currentRoute: String, nav: NavHostController) {
    val c = LocalNexoraColors.current
    val s = LocalStrings.current
    val tabs = listOf(
        Tab(Route.DASHBOARD, Icons.Outlined.Home, s.dashboard),
        Tab(Route.TASKS, Icons.Outlined.TaskAlt, s.tasks),
        Tab(Route.CALENDAR, Icons.Outlined.CalendarMonth, s.calendar),
        Tab(Route.ASSISTANT, Icons.Outlined.AutoAwesome, s.assistant),
        Tab(Route.MORE, Icons.Outlined.Apps, s.more),
    )
    Box(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 10.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .liquidGlass(shape = CapsuleShape, elevation = 18.dp)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val selected = currentRoute == tab.route
                val thumbAlpha by animateFloatAsState(if (selected) 1f else 0f, label = "tabThumb")
                val tint by animateColorAsState(if (selected) c.glow else c.textMuted, label = "tabTint")
                val labelColor by animateColorAsState(if (selected) c.textPrimary else c.textMuted, label = "tabLabel")
                Column(
                    Modifier
                        .weight(1f)
                        .clip(CapsuleShape)
                        .graphicsLayer { }
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    c.primary.copy(alpha = 0.26f * thumbAlpha),
                                    c.primaryDeep.copy(alpha = 0.12f * thumbAlpha),
                                )
                            )
                        )
                        .border(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.38f * thumbAlpha),
                                    Color.White.copy(alpha = 0.04f * thumbAlpha),
                                )
                            ),
                            CapsuleShape
                        )
                        .semantics { this.selected = selected }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Tab
                        ) {
                            if (!selected) {
                                nav.navigate(tab.route) {
                                    popUpTo(Route.DASHBOARD) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                        .padding(vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        tab.icon,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = labelColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
