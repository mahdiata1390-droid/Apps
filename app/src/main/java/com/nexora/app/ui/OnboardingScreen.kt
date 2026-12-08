package com.nexora.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nexora.app.data.prefs.AppSettings
import com.nexora.app.data.prefs.UiMode
import com.nexora.app.design.GlassCard
import com.nexora.app.design.LocalNexoraColors
import com.nexora.app.design.NexoraButton
import com.nexora.app.design.PremiumNebulaBackground
import kotlinx.coroutines.launch

private data class TourPage(val icon: ImageVector, val titleFa: String, val titleEn: String, val bodyFa: String, val bodyEn: String)

@Composable
fun OnboardingScreen(container: AppContainer, settings: AppSettings) {
    val c = LocalNexoraColors.current
    val scope = rememberCoroutineScope()
    var stage by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf(UiMode.SIMPLE) }
    val pages = remember(settings.persian, selected) {
        if (selected == UiMode.SIMPLE) listOf(
            TourPage(Icons.Outlined.TaskAlt, "کارهای امروز، بدون شلوغی", "Today without clutter", "کارها، تقویم و عادت‌های مهم جلوی چشم شما هستند. دکمه‌های درشت و متن روشن کمک می‌کنند سریع به نتیجه برسید.", "Tasks, calendar and key habits stay in front. Large controls and plain language keep everything easy."),
            TourPage(Icons.Outlined.SmartToy, "فقط بگویید چه می‌خواهید", "Just say what you need", "به دستیار بگویید «۵۰ هزار تومان خرج کردم» یا «برای فردا یک کار بساز». دستیار پیشنهاد را نشان می‌دهد و با تأیید شما اجرا می‌کند.", "Say “I spent 50” or “make a task for tomorrow”. The assistant shows the action and runs it after your confirmation."),
            TourPage(Icons.Outlined.FitnessCenter, "برنامه روزانه متعادل", "A balanced day", "کار، ورزش و استراحت را ساده ثبت کنید. بخش‌های پیچیده تا وقتی لازم نباشند پنهان می‌مانند.", "Track work, exercise and rest simply. Advanced tools stay out of the way until you need them."),
        ) else listOf(
            TourPage(Icons.Outlined.Dashboard, "مرکز فرمان شخصی", "Your personal command centre", "داشبورد، اهداف، پروژه‌ها، مالی، یادگیری و تحلیل‌ها یکجا هستند و می‌توانید جریان کاری کامل بسازید.", "Dashboard, goals, projects, money, learning and analytics work together in one command centre."),
            TourPage(Icons.Outlined.SmartToy, "دستیار اجرایی", "An assistant that acts", "دستیار فقط جواب نمی‌دهد؛ کار، رویداد و تراکنش را از زبان طبیعی تشخیص می‌دهد و قبل از ثبت برای تأیید نشان می‌دهد.", "The assistant does more than answer: it understands tasks, events and transactions, then asks before saving."),
            TourPage(Icons.Outlined.Tune, "کنترل کامل", "Full control", "اعلان‌ها، ترتیب داشبورد، حالت نمایش، صدا، لرزش و امکانات پیشرفته قابل تنظیم‌اند. هر زمان بخواهید می‌توانید حالت ساده را انتخاب کنید.", "Tune notifications, dashboard order, appearance, sound, haptics and advanced tools. You can switch to simple mode at any time."),
        )
    }
    var page by remember(selected) { mutableIntStateOf(0) }

    PremiumNebulaBackground(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(20.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("NEXORA", style = MaterialTheme.typography.titleLarge, color = c.textPrimary, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.weight(1f))
                if (stage > 0) Text(if (settings.persian) "رد کردن آموزش" else "Skip tour", color = c.textMuted, modifier = Modifier.clip(RoundedCornerShape(14.dp)).clickable { scope.launch { container.settings.skipTutorialForever() } }.padding(10.dp))
            }
            Spacer(Modifier.height(12.dp))
            AnimatedContent(
                targetState = stage,
                transitionSpec = { (fadeIn(tween(260)) + slideInHorizontally { it / 4 }) togetherWith (fadeOut(tween(180)) + slideOutHorizontally { -it / 4 }) },
                modifier = Modifier.weight(1f),
                label = "onboarding-stage",
            ) { current ->
                when (current) {
                    0 -> WelcomePage(settings)
                    1 -> ModePage(settings, selected) { selected = it }
                    else -> TourPageContent(settings, pages[page], page, pages.size)
                }
            }
            Spacer(Modifier.height(14.dp))
            NexoraButton(
                text = when {
                    stage == 0 -> if (settings.persian) "شروع معرفی" else "Meet NEXORA"
                    stage == 1 -> if (settings.persian) "ادامه با این حالت" else "Continue with this mode"
                    page == pages.lastIndex -> if (settings.persian) "ورود به برنامه" else "Enter NEXORA"
                    else -> if (settings.persian) "بعدی" else "Next"
                },
                onClick = {
                    when {
                        stage == 0 -> stage = 1
                        stage == 1 -> { stage = 2; scope.launch { container.settings.setUiMode(selected) } }
                        page < pages.lastIndex -> page += 1
                        else -> scope.launch { container.settings.setTutorialDone() }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
            if (stage == 0) {
                Spacer(Modifier.height(8.dp))
                Text(
                    if (settings.persian) "بدون آموزش وارد برنامه شو" else "Enter without the tutorial",
                    color = c.textMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable { scope.launch { container.settings.setUiMode(UiMode.SIMPLE); container.settings.skipTutorialForever() } }.padding(10.dp),
                )
            }
        }
    }
}

@Composable
private fun WelcomePage(settings: AppSettings) {
    val c = LocalNexoraColors.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(116.dp).clip(CircleShape).background(Brush.radialGradient(listOf(c.glow, c.primary, c.primaryDeep))).border(2.dp, Color.White.copy(.64f), CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(54.dp))
        }
        Spacer(Modifier.height(28.dp))
        Text(if (settings.persian) "زندگی‌تان را یکجا مدیریت کنید" else "Run your life from one place", style = MaterialTheme.typography.headlineMedium, color = c.textPrimary, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Text(if (settings.persian) "NEXORA کارها، زمان، پول، عادت‌ها، ورزش و یادگیری را کنار یک دستیار اجرایی جمع می‌کند؛ بدون فرستادن اطلاعات شخصی شما به جایی." else "NEXORA brings tasks, time, money, habits, fitness and learning together with an action-oriented assistant, while keeping personal data on your device.", style = MaterialTheme.typography.bodyLarge, color = c.textSecondary, textAlign = TextAlign.Center)
        Spacer(Modifier.height(24.dp))
        GlassCard(Modifier.fillMaxWidth()) {
            listOf(
                Icons.Outlined.Check to (if (settings.persian) "شروع سریع و قابل رد کردن" else "Fast, skippable setup"),
                Icons.Outlined.SmartToy to (if (settings.persian) "دستیار برای جواب و انجام کار" else "An assistant that answers and acts"),
                Icons.Outlined.Tune to (if (settings.persian) "دو رابط ساده و پیشرفته" else "Simple and advanced experiences"),
            ).forEach { (icon, text) -> Row(verticalAlignment = Alignment.CenterVertically) { Icon(icon, null, tint = c.glow); Spacer(Modifier.width(10.dp)); Text(text, color = c.textPrimary) }; Spacer(Modifier.height(10.dp)) }
        }
    }
}

@Composable
private fun ModePage(settings: AppSettings, selected: String, onSelect: (String) -> Unit) {
    val c = LocalNexoraColors.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text(if (settings.persian) "کدام تجربه برای شما بهتر است؟" else "Which experience fits you?", style = MaterialTheme.typography.headlineMedium, color = c.textPrimary, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(if (settings.persian) "بعداً از پروفایل قابل تغییر است." else "You can change this later from your profile.", color = c.textMuted)
        Spacer(Modifier.height(18.dp))
        ModeCard(Icons.Outlined.TaskAlt, if (settings.persian) "ساده" else "Simple", if (settings.persian) "برای شروع سریع، متن واضح و امکانات اصلی. مناسب کسانی که رابط خلوت می‌خواهند." else "A quick start, plain language and the essentials. Best for a calm, uncluttered interface.", selected == UiMode.SIMPLE) { onSelect(UiMode.SIMPLE) }
        Spacer(Modifier.height(12.dp))
        ModeCard(Icons.Outlined.Dashboard, if (settings.persian) "پیشرفته" else "Advanced", if (settings.persian) "همه ماژول‌ها، تحلیل‌ها، اهداف، پروژه‌ها و کنترل کامل برای کاربران حرفه‌ای." else "Every module, analytics, goals, projects and full control for power users.", selected == UiMode.ADVANCED) { onSelect(UiMode.ADVANCED) }
    }
}

@Composable
private fun ModeCard(icon: ImageVector, title: String, body: String, selected: Boolean, onClick: () -> Unit) {
    val c = LocalNexoraColors.current
    val scale by animateFloatAsState(if (selected) 1f else .97f, tween(180), label = "mode-scale")
    GlassCard(Modifier.fillMaxWidth().scale(scale), glow = if (selected) c.glow else null, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(54.dp).clip(RoundedCornerShape(18.dp)).background(c.primary.copy(.18f)), contentAlignment = Alignment.Center) { Icon(icon, null, tint = c.glow, modifier = Modifier.size(27.dp)) }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) { Text(title, style = MaterialTheme.typography.titleLarge, color = c.textPrimary, fontWeight = FontWeight.Bold); Spacer(Modifier.height(4.dp)); Text(body, color = c.textSecondary, style = MaterialTheme.typography.bodyMedium) }
            if (selected) Icon(Icons.Outlined.Check, null, tint = c.success)
        }
    }
}

@Composable
private fun TourPageContent(settings: AppSettings, item: TourPage, page: Int, count: Int) {
    val c = LocalNexoraColors.current
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) { repeat(count) { index -> Box(Modifier.height(6.dp).width(if (index == page) 34.dp else 10.dp).clip(CircleShape).background(if (index == page) c.glow else c.textMuted.copy(.28f))) } }
        Spacer(Modifier.height(36.dp))
        Box(Modifier.size(132.dp).clip(RoundedCornerShape(38.dp)).background(Brush.radialGradient(listOf(c.primary.copy(.52f), c.primaryDeep.copy(.2f)))).border(1.dp, Color.White.copy(.28f), RoundedCornerShape(38.dp)), contentAlignment = Alignment.Center) { Icon(item.icon, null, tint = Color.White, modifier = Modifier.size(62.dp)) }
        Spacer(Modifier.height(30.dp))
        Text(if (settings.persian) item.titleFa else item.titleEn, style = MaterialTheme.typography.headlineMedium, color = c.textPrimary, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Text(if (settings.persian) item.bodyFa else item.bodyEn, style = MaterialTheme.typography.bodyLarge, color = c.textSecondary, textAlign = TextAlign.Center)
    }
}
