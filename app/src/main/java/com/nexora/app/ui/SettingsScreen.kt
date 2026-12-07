package com.nexora.app.ui

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Tune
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.nexora.app.BuildConfig
import com.nexora.app.data.prefs.AppSettings
import com.nexora.app.design.ChoiceChips
import com.nexora.app.design.CircleIconButton
import com.nexora.app.design.ConfirmDialog
import com.nexora.app.design.GlassCard
import com.nexora.app.design.InfoBanner
import com.nexora.app.design.LocalNexoraColors
import com.nexora.app.design.NexoraButton
import com.nexora.app.design.NexoraDropdown
import com.nexora.app.design.NexoraSwitchRow
import com.nexora.app.design.NexoraTextField
import com.nexora.app.design.PremiumHeroCard
import com.nexora.app.design.SectionHeader
import com.nexora.app.design.SegmentedControl
import com.nexora.app.i18n.LocalStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SettingsScreen(container: AppContainer, settings: AppSettings, onBack: () -> Unit) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val currencies = listOf("IRT", "USD", "EUR", "GBP", "AED", "TRY", "JPY", "INR", "CAD", "AUD")
    val currencyLabels = currencies.map { code ->
        if (code == "IRT") (if (settings.persian) "تومان" else "Toman") else code
    }
    val selectedCurrency = if (settings.currency == "IRR") "IRT" else settings.currency
    var pendingImport by remember { mutableStateOf<String?>(null) }
    var confirmDeleteAll by remember { mutableStateOf(false) }

    var aiBaseUrl by remember { mutableStateOf(settings.aiBaseUrl) }
    var aiModel by remember { mutableStateOf(settings.aiModel) }
    var aiKey by remember { mutableStateOf(settings.aiApiKey) }
    var aiProvider by remember { mutableStateOf(settings.aiProvider) }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = container.backup.exportJson()
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { stream ->
                            stream.write(json.toByteArray(Charsets.UTF_8))
                        }
                    }
                }.onSuccess { toast(context, s.backupCreated) }
                    .onFailure { toast(context, s.backupFailed) }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                val raw = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    }.getOrNull()
                }
                if (raw.isNullOrBlank()) toast(context, s.restoreFailed) else pendingImport = raw
            }
        }
    }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PageBottomPadding,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "title") {
                Row(
                    Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircleIconButton(Icons.AutoMirrored.Filled.ArrowBack, onBack, size = 42.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            s.settings,
                            style = MaterialTheme.typography.headlineMedium,
                            color = c.textPrimary,
                            maxLines = 1
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(s.appTagline, style = MaterialTheme.typography.bodySmall, color = c.textMuted, maxLines = 1)
                    }
                }
            }

            item(key = "hero") {
                PremiumHeroCard(
                    eyebrow = s.about,
                    value = "NEXORA",
                    supporting = "${s.version} ${BuildConfig.VERSION_NAME}",
                    icon = Icons.Outlined.Tune
                )
            }

            item(key = "h-language") { SectionHeader(s.language) }
            item(key = "language") {
                GlassCard(Modifier.fillMaxWidth()) {
                    SegmentedControl(
                        listOf(s.english, s.persianLanguage),
                        if (settings.persian) 1 else 0,
                        { index -> scope.launch { container.settings.setLanguage(if (index == 1) "fa" else "en") } },
                        Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(s.theme, style = MaterialTheme.typography.labelLarge, color = c.textMuted)
                    Spacer(Modifier.height(8.dp))
                    SegmentedControl(
                        listOf(s.darkTheme, s.lightTheme, s.systemTheme),
                        when (settings.themeMode) {
                            "light" -> 1
                            "system" -> 2
                            else -> 0
                        },
                        { index ->
                            scope.launch {
                                container.settings.setThemeMode(when (index) { 1 -> "light"; 2 -> "system"; else -> "dark" })
                            }
                        },
                        Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    NexoraDropdown(
                        s.currencyLabel,
                        currencyLabels,
                        currencies.indexOf(selectedCurrency).coerceAtLeast(0),
                        { index -> scope.launch { container.settings.setCurrency(currencies[index]) } }
                    )
                    Spacer(Modifier.height(8.dp))
                    NexoraSwitchRow(
                        s.calendarType,
                        settings.persianCalendar,
                        { scope.launch { container.settings.setPersianCalendar(it) } },
                        subtitle = if (settings.persianCalendar) "Solar Hijri (Jalaali)" else s.gregorian
                    )
                }
            }

            item(key = "h-notifications") { SectionHeader(s.notifications) }
            item(key = "notifications") {
                GlassCard(Modifier.fillMaxWidth()) {
                    NexoraSwitchRow(s.taskReminders, settings.notificationsTask, { scope.launch { container.settings.setNotifyTask(it) } })
                    NexoraSwitchRow(s.eventReminders, settings.notificationsEvent, { scope.launch { container.settings.setNotifyEvent(it) } })
                    NexoraSwitchRow(s.habitReminders, settings.notificationsHabit, { scope.launch { container.settings.setNotifyHabit(it) } })
                    NexoraSwitchRow(s.goalReminders, settings.notificationsGoal, { scope.launch { container.settings.setNotifyGoal(it) } })
                    NexoraSwitchRow(s.budgetWarnings, settings.notificationsBudget, { scope.launch { container.settings.setNotifyBudget(it) } })
                    NexoraSwitchRow(
                        s.dailyPlanning,
                        settings.notificationsDailyPlan,
                        { scope.launch { container.settings.setNotifyDaily(it) } },
                        subtitle = s.dailyPlanningDesc
                    )
                    if (settings.notificationsDailyPlan) {
                        Spacer(Modifier.height(6.dp))
                        ChoiceChips(
                            listOf(6, 7, 8, 9, 10).map { com.nexora.app.core.Fmt.time(it, 0, settings.persian) },
                            (settings.dailyPlanHour - 6).coerceIn(0, 4),
                            { scope.launch { container.settings.setDailyHour(6 + it) } }
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    InfoBanner(
                        icon = Icons.Outlined.Info,
                        text = s.exactAlarmHint,
                        tint = c.warning
                    )
                    Spacer(Modifier.height(8.dp))
                    Box(
                        Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        com.nexora.app.design.IconTextButton(
                            icon = Icons.Outlined.ChevronRight,
                            text = s.openSettings,
                            onClick = {
                                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                runCatching { context.startActivity(intent) }
                            },
                            tint = c.primary
                        )
                    }
                }
            }

            item(key = "h-ai") { SectionHeader(s.aiConfiguration) }
            item(key = "ai") {
                GlassCard(Modifier.fillMaxWidth(), glow = c.glow) {
                    NexoraSwitchRow(s.aiEnable, settings.aiEnabled, { scope.launch { container.settings.setAiEnabled(it) } })
                    NexoraSwitchRow(s.aiUseCloud, settings.aiUseCloud, { scope.launch { container.settings.setAiUseCloud(it) } })
                    if (settings.aiUseCloud) {
                        Spacer(Modifier.height(8.dp))
                        if (!settings.cloudAiConfigured) {
                            InfoBanner(Icons.Outlined.Info, s.aiNotConfiguredDesc, tint = c.warning)
                            Spacer(Modifier.height(8.dp))
                        }
                        NexoraTextField(aiProvider, { aiProvider = it }, s.aiProvider)
                        Spacer(Modifier.height(8.dp))
                        NexoraTextField(aiBaseUrl, { aiBaseUrl = it }, s.aiBaseUrl)
                        Spacer(Modifier.height(8.dp))
                        NexoraTextField(aiModel, { aiModel = it }, s.aiModel)
                        Spacer(Modifier.height(8.dp))
                        NexoraTextField(aiKey, { aiKey = it }, s.aiApiKey, keyboardType = KeyboardType.Password)
                        Spacer(Modifier.height(8.dp))
                        NexoraSwitchRow(s.aiAllowFinance, settings.aiAllowFinance, {
                            scope.launch { container.settings.setAiAllowFinance(it) }
                        }, subtitle = s.aiAllowFinanceDesc)
                        Spacer(Modifier.height(8.dp))
                        NexoraButton(s.save, {
                            scope.launch {
                                container.settings.setAiProvider(aiProvider)
                                container.settings.setAiBaseUrl(aiBaseUrl)
                                container.settings.setAiModel(aiModel)
                                container.settings.setAiApiKey(aiKey)
                                toast(context, s.aiSaved)
                            }
                        }, Modifier.fillMaxWidth())
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(s.aiDataNotice, style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                }
            }

            item(key = "h-data") { SectionHeader(s.dataManagement) }
            item(key = "data") {
                GlassCard(Modifier.fillMaxWidth()) {
                    com.nexora.app.design.IconTextButton(
                        icon = Icons.Outlined.Backup,
                        text = s.exportBackup,
                        onClick = { exportLauncher.launch("nexora-backup.json") }
                    )
                    com.nexora.app.design.IconTextButton(
                        icon = Icons.Outlined.Restore,
                        text = s.importBackup,
                        onClick = { importLauncher.launch(arrayOf("application/json")) }
                    )
                    Spacer(Modifier.height(8.dp))
                    com.nexora.app.design.IconTextButton(
                        icon = Icons.Outlined.Delete,
                        text = s.deleteAllData,
                        onClick = { confirmDeleteAll = true },
                        tint = c.danger
                    )
                }
            }

            item(key = "h-about") { SectionHeader(s.about) }
            item(key = "about") {
                GlassCard(Modifier.fillMaxWidth()) {
                    Text(s.aboutDesc, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(s.version, style = MaterialTheme.typography.labelMedium, color = c.textMuted)
                        Text(BuildConfig.VERSION_NAME, style = MaterialTheme.typography.labelMedium, color = c.textPrimary)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(s.privacyDesc, style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                }
            }
            item(key = "end") { Spacer(Modifier.height(10.dp)) }
        }
    }

    pendingImport?.let { raw ->
        ConfirmDialog(
            title = s.restoreConfirm,
            message = s.restoreConfirmDesc,
            confirmLabel = s.restore,
            dismissLabel = s.cancel,
            destructive = true,
            onConfirm = {
                scope.launch {
                    container.backup.importJson(raw).fold(
                        onSuccess = { count ->
                            toast(context, "${s.restoreDone} ($count)")
                            container.reminders.scheduleAll(
                                tasks = container.taskDao.getWithReminders(),
                                events = container.eventDao.getUpcomingWithReminders(com.nexora.app.core.Dates.now()),
                                habits = container.habitDao.getWithReminders(),
                                persistDailyHour = null,
                                persian = settings.persian
                            )
                        },
                        onFailure = { toast(context, s.restoreFailed) }
                    )
                }
                pendingImport = null
            },
            onDismiss = { pendingImport = null }
        )
    }

    if (confirmDeleteAll) {
        ConfirmDialog(
            title = s.deleteAllDataConfirm,
            message = s.deleteAllDataMessage,
            confirmLabel = s.delete,
            dismissLabel = s.cancel,
            onConfirm = {
                scope.launch {
                    container.backup.deleteAllData()
                    toast(context, s.dataDeleted)
                }
            },
            onDismiss = { confirmDeleteAll = false }
        )
    }
}
