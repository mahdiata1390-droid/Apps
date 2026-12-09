package com.nexora.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.nexora.app.data.prefs.AppSettings
import com.nexora.app.data.prefs.UiMode
import com.nexora.app.design.GlassCard
import com.nexora.app.design.LocalNexoraColors
import com.nexora.app.design.NexoraButton
import com.nexora.app.design.NexoraSwitchRow
import com.nexora.app.design.NexoraTextField
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(container: AppContainer, settings: AppSettings, onBack: () -> Unit) {
    val c = LocalNexoraColors.current
    val scope = rememberCoroutineScope()
    var name by remember(settings.profileName) { mutableStateOf(settings.profileName) }
    var bio by remember(settings.profileBio) { mutableStateOf(settings.profileBio) }
    val tasks by container.taskDao.observeMain().collectAsState(initial = emptyList())
    val transactions by container.transactionDao.observeAll().collectAsState(initial = emptyList())
    val workouts by container.workoutDao.observeAll().collectAsState(initial = emptyList())
    val goals by container.goalDao.observeAll().collectAsState(initial = emptyList())
    val achievements = remember(tasks, transactions, workouts, goals) { calculateAchievements(tasks, transactions, workouts, goals) }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        PageHeader(if (settings.persian) "پروفایل من" else "My profile", if (settings.persian) "اطلاعات، ترجیحات و دستاوردهای شما" else "Your information, preferences and achievements", onBack)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassCard(Modifier.fillMaxWidth(), glow = c.glow) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(92.dp).clip(CircleShape).background(Brush.radialGradient(listOf(c.glow, c.primary, c.primaryDeep))), contentAlignment = Alignment.Center) { Icon(Icons.Outlined.Person, null, tint = Color.White, modifier = Modifier.size(46.dp)) }
                    Spacer(Modifier.height(12.dp))
                    Text(name.ifBlank { if (settings.persian) "کاربر NEXORA" else "NEXORA user" }, style = MaterialTheme.typography.titleLarge, color = c.textPrimary)
                }
            }
            AchievementSection(achievements, settings.persian)
            GlassCard(Modifier.fillMaxWidth()) {
                NexoraTextField(name, { name = it }, if (settings.persian) "نام شما" else "Your name")
                Spacer(Modifier.height(12.dp))
                NexoraTextField(bio, { bio = it }, if (settings.persian) "درباره من" else "About me", singleLine = false)
                Spacer(Modifier.height(16.dp))
                NexoraButton(if (settings.persian) "ذخیره پروفایل" else "Save profile", { scope.launch { container.settings.setProfile(name, bio); onBack() } }, Modifier.fillMaxWidth(), enabled = name.isNotBlank())
            }
            GlassCard(Modifier.fillMaxWidth()) {
                Text(if (settings.persian) "تجربه کاربری" else "App experience", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                Spacer(Modifier.height(8.dp))
                NexoraSwitchRow(if (settings.persian) "حالت ساده" else "Simple mode", settings.simpleMode, { enabled -> scope.launch { container.settings.changeUiMode(if (enabled) UiMode.SIMPLE else UiMode.ADVANCED) } }, subtitle = if (settings.persian) "رابط خلوت‌تر بدون پاک‌شدن اطلاعات" else "A clearer interface without deleting data")
                NexoraSwitchRow(if (settings.persian) "کاهش حرکت" else "Reduce motion", settings.reduceMotion, { enabled -> scope.launch { container.settings.setReduceMotion(enabled) } }, subtitle = if (settings.persian) "انیمیشن‌ها کمتر می‌شوند؛ افکت شیشه‌ای حفظ می‌شود" else "Uses fewer animations while keeping glass effects")
                Spacer(Modifier.height(12.dp))
                NexoraButton(if (settings.persian) "نمایش دوباره آموزش" else "Replay tutorial", { scope.launch { container.settings.replayTutorial() } }, Modifier.fillMaxWidth())
            }
            GlassCard(Modifier.fillMaxWidth()) {
                Text(if (settings.persian) "بازخورد برنامه" else "App feedback", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                Spacer(Modifier.height(8.dp))
                NexoraSwitchRow(if (settings.persian) "لرزش بازخورد" else "Haptic feedback", settings.hapticsEnabled, { enabled -> scope.launch { container.settings.setHaptics(enabled) } }, subtitle = if (settings.persian) "برای تب‌ها، عادت‌ها و تکمیل کارها" else "For tabs, habits and completed tasks")
                NexoraSwitchRow(if (settings.persian) "صدای بازخورد" else "Sound feedback", settings.soundEnabled, { enabled -> scope.launch { container.settings.setSound(enabled) } }, subtitle = if (settings.persian) "صدای کوتاه هنگام ثبت و تکمیل" else "Short tones for logging and completion")
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}
