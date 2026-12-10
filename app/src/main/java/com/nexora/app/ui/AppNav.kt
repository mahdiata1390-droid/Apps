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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.nexora.app.R
import com.nexora.app.core.NexoraFeedback
import com.nexora.app.core.rememberNexoraFeedback
import com.nexora.app.data.prefs.AppSettings
import com.nexora.app.design.LocalNexoraColors
import com.nexora.app.design.LocalPageBack
import com.nexora.app.design.LocalReduceMotion
import com.nexora.app.design.NexoraRadii
import com.nexora.app.design.NexoraSizes
import com.nexora.app.design.NexoraSpacing
import com.nexora.app.design.PremiumNebulaBackground
import com.nexora.app.design.floatingGlass
import com.nexora.app.i18n.LocalStrings

private data class Tab(val route: String, val icon: ImageVector, val label: String)
private val MainRoutes = setOf(Route.DASHBOARD, Route.TASKS, Route.CALENDAR, Route.MORE)

@Composable
private fun WithBack(onBack: () -> Unit, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalPageBack provides onBack) { content() }
}

@Composable
fun NexoraRoot(
    container: AppContainer,
    settings: AppSettings,
    requestedRoute: String? = null,
    onRouteConsumed: () -> Unit = {},
) {
    if (!settings.onboardingDone || settings.shouldShowTutorial) {
        CompositionLocalProvider(LocalAppContainer provides container, LocalReduceMotion provides settings.reduceMotion) { OnboardingScreen(container, settings) }
        return
    }

    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val feedback = rememberNexoraFeedback(settings.hapticsEnabled, settings.soundEnabled)
    var burstKey by remember { mutableIntStateOf(0) }
    val goBack: () -> Unit = remember(nav) { { nav.popBackStack(); Unit } }

    LaunchedEffect(requestedRoute, settings.onboardingDone) {
        val destination = requestedRoute ?: return@LaunchedEffect
        if (destination in setOf(Route.ASSISTANT, Route.TASKS, Route.FINANCE, Route.FITNESS)) {
            nav.navigate(destination) {
                launchSingleTop = true
                if (destination in MainRoutes) popUpTo(Route.DASHBOARD) { saveState = true }
            }
        }
        onRouteConsumed()
    }

    LaunchedEffect(container) {
        var lastDone = -1
        container.taskDao.observeMain().collect { list ->
            val done = list.count { it.completed }
            if (lastDone in 0 until done) { feedback.success(); burstKey += 1 }
            lastDone = done
        }
    }
    LaunchedEffect(container) {
        var lastLogs = -1
        container.habitLogDao.observeAll().collect { list ->
            if (lastLogs in 0 until list.size) feedback.selection()
            lastLogs = list.size
        }
    }

    CompositionLocalProvider(LocalAppContainer provides container, LocalReduceMotion provides settings.reduceMotion) {
        PremiumNebulaBackground(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize()) {
                NavHost(navController = nav, startDestination = Route.DASHBOARD, modifier = Modifier.fillMaxSize()) {
                    composable(Route.DASHBOARD) { DashboardScreen(container, settings) { nav.navigate(it) } }
                    composable(Route.TASKS) { TasksScreen(container, settings) }
                    composable(Route.MORE) { MoreScreen(settings) { nav.navigate(it) } }
                    composable(Route.CALENDAR) { CalendarScreen(container, settings) }
                    composable(Route.ASSISTANT) { AssistantScreen(container, settings) { nav.popBackStack() } }
                    composable(Route.GOALS) { WithBack(goBack) { GoalsScreen(container, settings) { id -> nav.navigate(Route.goal(id)) } } }
                    composable(Route.GOAL_DETAIL, arguments = listOf(navArgument("id") { type = NavType.LongType })) { b -> GoalDetailScreen(container, settings, b.arguments?.getLong("id") ?: 0L) { nav.popBackStack() } }
                    composable(Route.HABITS) { WithBack(goBack) { HabitsScreen(container, settings) } }
                    composable(Route.FINANCE) { if (settings.simpleMode) SimpleFinanceScreen(container, settings, goBack) else WithBack(goBack) { FinanceScreen(container, settings) } }
                    composable(Route.FITNESS) { FitnessScreen(container, settings) { nav.popBackStack() } }
                    composable(Route.NOTES) { WithBack(goBack) { NotesScreen(container, settings) { id -> nav.navigate(Route.note(id)) } } }
                    composable(Route.NOTE_EDITOR, arguments = listOf(navArgument("id") { type = NavType.LongType })) { b -> NoteEditorScreen(container, settings, b.arguments?.getLong("id") ?: -1L, false) { nav.popBackStack() } }
                    composable(Route.JOURNAL) { WithBack(goBack) { JournalScreen(container, settings) { id -> nav.navigate(Route.journal(id)) } } }
                    composable(Route.JOURNAL_EDITOR, arguments = listOf(navArgument("id") { type = NavType.LongType })) { b -> NoteEditorScreen(container, settings, b.arguments?.getLong("id") ?: -1L, true) { nav.popBackStack() } }
                    composable(Route.PROJECTS) { WithBack(goBack) { ProjectsScreen(container, settings) { id -> nav.navigate(Route.project(id)) } } }
                    composable(Route.PROJECT_DETAIL, arguments = listOf(navArgument("id") { type = NavType.LongType })) { b -> ProjectDetailScreen(container, settings, b.arguments?.getLong("id") ?: 0L) { nav.popBackStack() } }
                    composable(Route.LEARNING) { WithBack(goBack) { LearningScreen(container, settings) } }
                    composable(Route.LIFE) { WithBack(goBack) { LifeScreen(container, settings) } }
                    composable(Route.ANALYTICS) { WithBack(goBack) { AnalyticsScreen(container, settings) } }
                    composable(Route.NOTIFICATIONS) { NotificationsScreen(container, settings) { nav.popBackStack() } }
                    composable(Route.SETTINGS) { SettingsScreen(container, settings) { nav.popBackStack() } }
                    composable(Route.PROFILE) { ProfileScreen(container, settings) { nav.popBackStack() } }
                    composable(Route.SEARCH) { SearchScreen(container, settings, onOpen = { nav.navigate(it) }, onBack = { nav.popBackStack() }) }
                }
                if (route != null && route in MainRoutes) NexoraBottomBar(route, nav, feedback, Modifier.align(Alignment.BottomCenter))
                if (burstKey > 0 && !settings.reduceMotion) key(burstKey) { CelebrationBurst(Modifier.align(Alignment.Center).size(240.dp)) }
            }
        }
    }
}

private fun NavHostController.goTab(route: String) {
    if (route == Route.DASHBOARD) {
        // Dashboard is the graph root. Always pop back to the existing root entry
        // instead of trying to restore a second dashboard destination.
        if (!popBackStack(Route.DASHBOARD, inclusive = false)) {
            navigate(Route.DASHBOARD) {
                popUpTo(Route.DASHBOARD) { inclusive = true }
                launchSingleTop = true
            }
        }
        return
    }

    navigate(route) {
        popUpTo(Route.DASHBOARD) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
private fun CelebrationBurst(modifier: Modifier = Modifier) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.nexora_celebrate))
    val progress by animateLottieCompositionAsState(composition, iterations = 1)
    LottieAnimation(composition = composition, progress = { progress }, modifier = modifier)
}

@Composable
private fun NexoraBottomBar(currentRoute: String, nav: NavHostController, feedback: NexoraFeedback, modifier: Modifier = Modifier) {
    val c = LocalNexoraColors.current
    val s = LocalStrings.current
    val left = remember(s) { listOf(Tab(Route.DASHBOARD, Icons.Outlined.Home, s.dashboard), Tab(Route.CALENDAR, Icons.Outlined.CalendarMonth, s.calendar)) }
    val right = remember(s) { listOf(Tab(Route.TASKS, Icons.Outlined.TaskAlt, s.tasks), Tab(Route.MORE, Icons.Outlined.Apps, s.more)) }
    Row(
        modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = NexoraSpacing.sm, vertical = NexoraSpacing.xs)
            .floatingGlass(NexoraRadii.floating, c.primary, 16.dp)
            .padding(horizontal = NexoraSpacing.xxs, vertical = NexoraSpacing.xs),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        left.forEach { BarTab(it, currentRoute == it.route, Modifier.weight(1f)) { feedback.tick(); nav.goTab(it.route) } }
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            AiOrb(s.assistant, currentRoute) { feedback.tick(); nav.navigate(Route.ASSISTANT) { launchSingleTop = true } }
        }
        right.forEach { BarTab(it, currentRoute == it.route, Modifier.weight(1f)) { feedback.tick(); nav.goTab(it.route) } }
    }
}

@Composable
private fun BarTab(tab: Tab, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val c = LocalNexoraColors.current
    val tint = if (selected) c.glow else c.textMuted
    val selectedFill = if (selected) c.primary.copy(alpha = .14f) else Color.Transparent
    Column(
        modifier
            .clip(NexoraRadii.control)
            .background(selectedFill)
            .clickable(enabled = !selected) { onClick() }
            .padding(vertical = NexoraSpacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(tab.icon, tab.label, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(NexoraSpacing.xxs))
        Text(tab.label, style = MaterialTheme.typography.labelSmall, color = if (selected) c.textPrimary else c.textMuted, maxLines = 1)
        Spacer(Modifier.height(3.dp))
        Box(Modifier.size(width = 14.dp, height = 3.dp).clip(CircleShape).background(if (selected) c.glow else Color.Transparent))
    }
}

@Composable
private fun AiOrb(label: String, playKey: String, onClick: () -> Unit) {
    val c = LocalNexoraColors.current
    val reduceMotion = LocalReduceMotion.current
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.nexora_orb))
    Box(
        Modifier
            .size(NexoraSizes.assistantOrb)
            .shadow(15.dp, CircleShape, ambientColor = c.primary, spotColor = c.primary)
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(c.glow, c.primary, c.primaryDeep)))
            .border(2.dp, Color.White.copy(alpha = .72f), CircleShape)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        if (!reduceMotion) key(playKey) {
            val progress by animateLottieCompositionAsState(composition, iterations = 1)
            LottieAnimation(composition = composition, progress = { progress }, modifier = Modifier.size(NexoraSizes.assistantOrb).alpha(.45f))
        }
        Icon(Icons.Outlined.AutoAwesome, label, tint = Color.White, modifier = Modifier.size(26.dp))
    }
}
