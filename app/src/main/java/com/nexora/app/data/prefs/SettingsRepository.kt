package com.nexora.app.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "nexora_settings")

data class AppSettings(
    val language: String = "en",
    val themeMode: String = "dark",
    val currency: String = "USD",
    val persianCalendar: Boolean = false,
    val notificationsTask: Boolean = true,
    val notificationsEvent: Boolean = true,
    val notificationsHabit: Boolean = true,
    val notificationsGoal: Boolean = true,
    val notificationsBudget: Boolean = true,
    val notificationsDailyPlan: Boolean = true,
    val dailyPlanHour: Int = 8,
    val aiEnabled: Boolean = true,
    val aiUseCloud: Boolean = false,
    val aiProvider: String = "",
    val aiBaseUrl: String = "https://api.openai.com/v1",
    val aiApiKey: String = "",
    val aiModel: String = "gpt-4o-mini",
    val aiAllowFinance: Boolean = false,
    val dashboardOrder: String = "PROGRESS,TASKS,REMINDERS,GOALS,HABITS,CALENDAR,FINANCE,WEEKLY,AI",
    val dashboardHidden: String = "",
    val onboardingDone: Boolean = false,
) {
    val persian: Boolean get() = language == "fa"
    val usePersianCalendar: Boolean get() = persianCalendar
    val cloudAiConfigured: Boolean get() = aiBaseUrl.isNotBlank() && aiApiKey.isNotBlank() && aiModel.isNotBlank()
    val dashboardOrderList: List<String> get() = dashboardOrder.split(",").filter { it.isNotBlank() }
    val dashboardHiddenSet: Set<String> get() = dashboardHidden.split(",").filter { it.isNotBlank() }.toSet()
}

class SettingsRepository(private val context: Context) {
    private object Keys {
        val language = stringPreferencesKey("language")
        val themeMode = stringPreferencesKey("theme_mode")
        val currency = stringPreferencesKey("currency")
        val persianCalendar = booleanPreferencesKey("persian_calendar")
        val notifyTask = booleanPreferencesKey("notify_task")
        val notifyEvent = booleanPreferencesKey("notify_event")
        val notifyHabit = booleanPreferencesKey("notify_habit")
        val notifyGoal = booleanPreferencesKey("notify_goal")
        val notifyBudget = booleanPreferencesKey("notify_budget")
        val notifyDaily = booleanPreferencesKey("notify_daily")
        val dailyHour = intPreferencesKey("daily_hour")
        val aiEnabled = booleanPreferencesKey("ai_enabled")
        val aiUseCloud = booleanPreferencesKey("ai_use_cloud")
        val aiProvider = stringPreferencesKey("ai_provider")
        val aiBaseUrl = stringPreferencesKey("ai_base_url")
        val aiApiKey = stringPreferencesKey("ai_api_key")
        val aiModel = stringPreferencesKey("ai_model")
        val aiAllowFinance = booleanPreferencesKey("ai_allow_finance")
        val dashboardOrder = stringPreferencesKey("dashboard_order")
        val dashboardHidden = stringPreferencesKey("dashboard_hidden")
        val onboarding = booleanPreferencesKey("onboarding_done")
    }

    val settings: Flow<AppSettings> = context.dataStore.data.map { p ->
        AppSettings(
            language = p[Keys.language] ?: "en",
            themeMode = p[Keys.themeMode] ?: "dark",
            currency = p[Keys.currency] ?: "USD",
            persianCalendar = p[Keys.persianCalendar] ?: ((p[Keys.language] ?: "en") == "fa"),
            notificationsTask = p[Keys.notifyTask] ?: true,
            notificationsEvent = p[Keys.notifyEvent] ?: true,
            notificationsHabit = p[Keys.notifyHabit] ?: true,
            notificationsGoal = p[Keys.notifyGoal] ?: true,
            notificationsBudget = p[Keys.notifyBudget] ?: true,
            notificationsDailyPlan = p[Keys.notifyDaily] ?: true,
            dailyPlanHour = p[Keys.dailyHour] ?: 8,
            aiEnabled = p[Keys.aiEnabled] ?: true,
            aiUseCloud = p[Keys.aiUseCloud] ?: false,
            aiProvider = p[Keys.aiProvider] ?: "",
            aiBaseUrl = p[Keys.aiBaseUrl] ?: "https://api.openai.com/v1",
            aiApiKey = p[Keys.aiApiKey] ?: "",
            aiModel = p[Keys.aiModel] ?: "gpt-4o-mini",
            aiAllowFinance = p[Keys.aiAllowFinance] ?: false,
            dashboardOrder = p[Keys.dashboardOrder]
                ?: "PROGRESS,TASKS,REMINDERS,GOALS,HABITS,CALENDAR,FINANCE,WEEKLY,AI",
            dashboardHidden = p[Keys.dashboardHidden] ?: "",
            onboardingDone = p[Keys.onboarding] ?: false,
        )
    }

    suspend fun current(): AppSettings = settings.first()

    suspend fun setLanguage(code: String) = context.dataStore.edit { p ->
        p[Keys.language] = code
        p[Keys.persianCalendar] = code == "fa"
    }

    suspend fun setThemeMode(mode: String) = context.dataStore.edit { it[Keys.themeMode] = mode }
    suspend fun setCurrency(code: String) = context.dataStore.edit { it[Keys.currency] = code.uppercase() }
    suspend fun setPersianCalendar(value: Boolean) = context.dataStore.edit { it[Keys.persianCalendar] = value }
    suspend fun setNotifyTask(value: Boolean) = context.dataStore.edit { it[Keys.notifyTask] = value }
    suspend fun setNotifyEvent(value: Boolean) = context.dataStore.edit { it[Keys.notifyEvent] = value }
    suspend fun setNotifyHabit(value: Boolean) = context.dataStore.edit { it[Keys.notifyHabit] = value }
    suspend fun setNotifyGoal(value: Boolean) = context.dataStore.edit { it[Keys.notifyGoal] = value }
    suspend fun setNotifyBudget(value: Boolean) = context.dataStore.edit { it[Keys.notifyBudget] = value }
    suspend fun setNotifyDaily(value: Boolean) = context.dataStore.edit { it[Keys.notifyDaily] = value }
    suspend fun setDailyHour(hour: Int) = context.dataStore.edit { it[Keys.dailyHour] = hour.coerceIn(0, 23) }
    suspend fun setAiEnabled(value: Boolean) = context.dataStore.edit { it[Keys.aiEnabled] = value }
    suspend fun setAiUseCloud(value: Boolean) = context.dataStore.edit { it[Keys.aiUseCloud] = value }
    suspend fun setAiProvider(value: String) = context.dataStore.edit { it[Keys.aiProvider] = value }
    suspend fun setAiBaseUrl(value: String) = context.dataStore.edit { it[Keys.aiBaseUrl] = value.trim() }
    suspend fun setAiApiKey(value: String) = context.dataStore.edit { it[Keys.aiApiKey] = value.trim() }
    suspend fun setAiModel(value: String) = context.dataStore.edit { it[Keys.aiModel] = value.trim() }
    suspend fun setAiAllowFinance(value: Boolean) = context.dataStore.edit { it[Keys.aiAllowFinance] = value }
    suspend fun setDashboardOrder(value: String) = context.dataStore.edit { it[Keys.dashboardOrder] = value }
    suspend fun setDashboardHidden(value: String) = context.dataStore.edit { it[Keys.dashboardHidden] = value }
    suspend fun setOnboardingDone(value: Boolean = true) = context.dataStore.edit { it[Keys.onboarding] = value }
}
