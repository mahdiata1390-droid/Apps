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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.LocalFireDepartment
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.app.core.Dates
import com.nexora.app.core.Fmt
import com.nexora.app.data.db.WorkoutEntity
import com.nexora.app.data.db.WorkoutMath
import com.nexora.app.data.db.WorkoutType
import com.nexora.app.data.prefs.AppSettings
import com.nexora.app.design.ChoiceChips
import com.nexora.app.design.CircleIconButton
import com.nexora.app.design.GlassCard
import com.nexora.app.design.IconAction
import com.nexora.app.design.LocalNexoraColors
import com.nexora.app.design.NexoraTextField
import com.nexora.app.design.Pill
import com.nexora.app.design.PremiumHeroCard
import com.nexora.app.design.PremiumMetric
import com.nexora.app.design.staggeredReveal
import kotlinx.coroutines.launch

@Composable
fun FitnessScreen(container: AppContainer, settings: AppSettings, onBack: () -> Unit) {
    val c = LocalNexoraColors.current
    val workouts by container.workouts.workouts.collectAsStateWithLifecycle(emptyList())
    val scope = rememberCoroutineScope()
    var editor by remember { mutableStateOf(false) }
    val weekStart = remember { Dates.addDays(Dates.todayStart(), -6) }
    val week = remember(workouts, weekStart) { workouts.filter { it.date >= weekStart } }
    val minutes = week.sumOf { it.minutes }
    val calories = week.sumOf { it.calories }
    val fa = settings.persian

    fun quickWorkout(title: String, type: WorkoutType, duration: Int) {
        scope.launch {
            container.workouts.save(
                WorkoutEntity(
                    title = title,
                    type = type.name,
                    minutes = duration,
                    calories = WorkoutMath.estimateCalories(type.name, duration),
                    note = if (fa) "ثبت سریع در حالت ساده" else "Quick log from simple mode",
                ),
            )
        }
    }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        PageHeader(
            title = if (fa) "ورزش" else "Fitness",
            subtitle = if (settings.simpleMode) {
                if (fa) "تمرین را با یک لمس ثبت کن" else "Log a workout with one tap"
            } else if (fa) "برنامه و سابقه تمرین" else "Plan and track workouts",
            onBack = onBack,
        ) {
            CircleIconButton(Icons.Outlined.Add, { editor = true }, size = 42.dp, tint = c.primary)
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PageBottomPadding,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "hero") {
                PremiumHeroCard(
                    eyebrow = if (fa) "۷ روز اخیر" else "Last 7 days",
                    value = if (fa) "$minutes دقیقه" else "$minutes min",
                    supporting = if (fa) "${week.size} جلسه تمرین" else "${week.size} workout sessions",
                    icon = Icons.Outlined.DirectionsRun,
                    modifier = Modifier.staggeredReveal(0),
                    footer = {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PremiumMetric(if (fa) "جلسه" else "Sessions", week.size.toString(), c.info, Modifier.weight(1f))
                            PremiumMetric(if (fa) "کالری تقریبی" else "Est. calories", calories.toString(), c.warning, Modifier.weight(1f))
                        }
                    },
                )
            }
            if (settings.simpleMode) {
                item(key = "quick-workouts") {
                    GlassCard(Modifier.fillMaxWidth().staggeredReveal(1), glow = c.primary) {
                        Text(if (fa) "ثبت سریع" else "Quick workout", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                        Spacer(Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            GlassCard(Modifier.fillMaxWidth(), padding = 12.dp, onClick = { quickWorkout(if (fa) "پیاده‌روی" else "Walk", WorkoutType.WALK, 10) }) {
                                Text(if (fa) "پیاده‌روی سبک · ۱۰ دقیقه" else "Easy walk · 10 minutes", color = c.textPrimary)
                            }
                            GlassCard(Modifier.fillMaxWidth(), padding = 12.dp, onClick = { quickWorkout(if (fa) "دویدن" else "Run", WorkoutType.CARDIO, 20) }) {
                                Text(if (fa) "دویدن · ۲۰ دقیقه" else "Run · 20 minutes", color = c.textPrimary)
                            }
                            GlassCard(Modifier.fillMaxWidth(), padding = 12.dp, onClick = { quickWorkout(if (fa) "تمرین قدرتی" else "Strength", WorkoutType.STRENGTH, 30) }) {
                                Text(if (fa) "تمرین قدرتی · ۳۰ دقیقه" else "Strength · 30 minutes", color = c.textPrimary)
                            }
                        }
                    }
                }
            }
            if (workouts.isEmpty()) {
                item(key = "empty") {
                    GlassCard(Modifier.fillMaxWidth().staggeredReveal(if (settings.simpleMode) 2 else 1), glow = c.info) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Outlined.DirectionsRun, null, tint = c.info, modifier = Modifier.size(40.dp))
                            Spacer(Modifier.height(12.dp))
                            Text(if (fa) "هنوز تمرینی ثبت نشده" else "No workouts yet", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                            Spacer(Modifier.height(6.dp))
                            Text(if (fa) "از ثبت سریع استفاده کن یا دکمه افزودن را بزن." else "Use quick workout or tap the add button.", style = MaterialTheme.typography.bodyMedium, color = c.textMuted)
                        }
                    }
                }
            } else {
                itemsIndexed(workouts, key = { _, workout -> workout.id }) { index, workout ->
                    GlassCard(Modifier.fillMaxWidth().staggeredReveal(index + if (settings.simpleMode) 2 else 1), glow = c.info) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.DirectionsRun, null, tint = c.info, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.size(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(workout.title, style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                                Spacer(Modifier.height(5.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Pill(if (fa) "${workout.minutes} دقیقه" else "${workout.minutes} min", c.info)
                                    Pill(if (fa) "${workout.calories} کالری" else "${workout.calories} kcal", c.warning)
                                }
                                Spacer(Modifier.height(5.dp))
                                Text(Fmt.date(workout.date, fa), style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                            }
                            IconAction(Icons.Outlined.Delete, { scope.launch { container.workouts.delete(workout.id) } }, c.textMuted)
                        }
                    }
                }
            }
        }
    }

    if (editor) WorkoutEditor(settings, onDismiss = { editor = false })
}

@Composable
private fun WorkoutEditor(settings: AppSettings, onDismiss: () -> Unit) {
    val container = LocalAppContainer.current
    val scope = rememberCoroutineScope()
    val fa = settings.persian
    val types = WorkoutType.entries
    var title by remember { mutableStateOf("") }
    var minutesText by remember { mutableStateOf("30") }
    var typeIndex by remember { mutableStateOf(0) }
    var note by remember { mutableStateOf("") }
    val minutes = minutesText.toIntOrNull()?.coerceIn(1, 1440)
    val estimate = minutes?.let { WorkoutMath.estimateCalories(types[typeIndex].name, it) } ?: 0

    EditorSheet(if (fa) "ثبت تمرین" else "Add workout", onDismiss) {
        NexoraTextField(title, { title = it }, if (fa) "نام تمرین" else "Workout name", isError = title.isBlank())
        Spacer(Modifier.height(12.dp))
        ChoiceChips(
            if (fa) listOf("هوازی", "قدرتی", "پیاده‌روی", "یوگا", "ورزش", "سایر") else listOf("Cardio", "Strength", "Walk", "Yoga", "Sport", "Other"),
            typeIndex,
            { typeIndex = it },
        )
        Spacer(Modifier.height(12.dp))
        NexoraTextField(minutesText, { minutesText = it.filter(Char::isDigit).take(4) }, if (fa) "مدت به دقیقه" else "Minutes")
        Spacer(Modifier.height(10.dp))
        NexoraTextField(note, { note = it }, if (fa) "یادداشت" else "Note", singleLine = false, minLines = 2)
        Spacer(Modifier.height(10.dp))
        GlassCard(Modifier.fillMaxWidth(), padding = 12.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.LocalFireDepartment, null, tint = LocalNexoraColors.current.warning)
                Spacer(Modifier.size(8.dp))
                Text(if (fa) "کالری تقریبی: $estimate" else "Estimated calories: $estimate", color = LocalNexoraColors.current.textSecondary)
            }
        }
        Spacer(Modifier.height(18.dp))
        FormActions(
            saveLabel = if (fa) "ذخیره" else "Save",
            cancelLabel = if (fa) "لغو" else "Cancel",
            enabled = title.isNotBlank() && minutes != null,
            onSave = {
                val safeMinutes = minutes ?: return@FormActions
                scope.launch {
                    container.workouts.save(WorkoutEntity(title = title, type = types[typeIndex].name, minutes = safeMinutes, calories = estimate, note = note))
                    onDismiss()
                }
            },
            onCancel = onDismiss,
        )
    }
}
