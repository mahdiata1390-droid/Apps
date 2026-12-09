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
    val fa = settings.persian
    var name by remember(settings.profileName) { mutableStateOf(settings.profileName) }
    var bio by remember(settings.profileBio) { mutableStateOf(settings.profileBio) }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        PageHeader(if (fa) "پروفایل من" else "My profile", if (fa) "اطلاعات و ترجیحات شخصی شما" else "Your personal information and preferences", onBack)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassCard(Modifier.fillMaxWidth(), glow = c.glow) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(92.dp).clip(CircleShape).background(Brush.radialGradient(listOf(c.glow, c.primary, c.primaryDeep))), contentAlignment = Alignment.Center) { Icon(Icons.Outlined.Person, null, tint = Color.White, modifier = Modifier.size(46.dp)) }
                    Spacer(Modifier.height(12.dp))
                    Text(name.ifBlank { if (fa) "کاربر NEXORA" else "NEXORA user" }, style = MaterialTheme.typography.titleLarge, color = c.textPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (settings.simpleMode) (if (fa) "حالت ساده" else "Simple mode") else (if (fa) "حالت پیشرفته" else "Advanced mode"),
                        style = MaterialTheme.typography.labelLarge,
                        color = c.glow,
                    )
                }
            }
            GlassCard(Modifier.fillMaxWidth()) {
                NexoraTextField(name, { name = it }, if (fa) "نام شما" else "Your name")
                Spacer(Modifier.height(12.dp))
                NexoraTextField(bio, { bio = it }, if (fa) "درباره من" else "About me", singleLine = false)
                Spacer(Modifier.height(16.dp))
                NexoraButton(if (fa) "ذخیره پروفایل" else "Save profile", { scope.launch { container.settings.setProfile(name, bio); onBack() } }, Modifier.fillMaxWidth(), enabled = name.isNotBlank())
            }
            GlassCard(Modifier.fillMaxWidth()) {
                Text(if (fa) "تجربه برنامه" else "App experience", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                Spacer(Modifier.height(8.dp))
                NexoraSwitchRow(
                    if (fa) "حالت ساده" else "Simple mode",
                    settings.simpleMode,
                    { simple -> scope.launch { container.settings.switchUiMode(if (simple) UiMode.SIMPLE else UiMode.ADVANCED) } },
                    subtitle = if (fa) "صفحه‌های خلوت‌تر و دکمه‌های بزرگ‌تر؛ اطلاعاتت حفظ می‌شود" else "Calmer screens and bigger buttons; your data stays"
                )
                NexoraSwitchRow(
                    if (fa) "کاهش حرکت" else "Reduce motion",
                    settings.reduceMotion,
                    { enabled -> scope.launch { container.settings.setReduceMotion(enabled) } },
                    subtitle = if (fa) "انیمیشن‌های ورود و تایپ خاموش؛ شیشه و نورها می‌مانند" else "Entrance and typing motion off; glass and glow stay"
                )
                Spacer(Modifier.height(12.dp))
                NexoraButton(
                    if (fa) "نمایش دوباره آموزش" else "Replay the tour",
                    { scope.launch { container.settings.replayTutorial() } },
                    Modifier.fillMaxWidth(),
                )
            }
            GlassCard(Modifier.fillMaxWidth()) {
                Text(if (fa) "بازخورد برنامه" else "App feedback", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                Spacer(Modifier.height(8.dp))
                NexoraSwitchRow(
                    if (fa) "لرزش بازخورد" else "Haptic feedback",
                    settings.hapticsEnabled,
                    { enabled -> scope.launch { container.settings.setHaptics(enabled) } },
                    subtitle = if (fa) "برای تب‌ها، عادت‌ها و تکمیل کارها" else "For tabs, habits and completed tasks"
                )
                NexoraSwitchRow(
                    if (fa) "صدای بازخورد" else "Sound feedback",
                    settings.soundEnabled,
                    { enabled -> scope.launch { container.settings.setSound(enabled) } },
                    subtitle = if (fa) "صدای کوتاه هنگام ثبت و تکمیل" else "Short tones for logging and completion"
                )
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}
