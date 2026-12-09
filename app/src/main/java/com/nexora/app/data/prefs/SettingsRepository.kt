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

object UiMode { const val SIMPLE = "simple"; const val ADVANCED = "advanced" }
object AccentMode { const val PURPLE = "purple"; const val BLUE = "blue"; const val GREEN = "green"; const val GOLD = "gold" }
object GlassLevel { const val LOW = "low"; const val MEDIUM = "medium"; const val HIGH = "high" }
object TextScale { const val NORMAL = "normal"; const val LARGE = "large" }

data class AppSettings(
    val language: String = "fa", val themeMode: String = "dark", val currency: String = "IRT", val persianCalendar: Boolean = true,
    val notificationsTask: Boolean = true, val notificationsEvent: Boolean = true, val notificationsHabit: Boolean = true,
    val notificationsGoal: Boolean = true, val notificationsBudget: Boolean = true, val notificationsDailyPlan: Boolean = true,
    val dailyPlanHour: Int = 8, val aiEnabled: Boolean = true, val aiUseCloud: Boolean = false, val aiProvider: String = "",
    val aiBaseUrl: String = "https://api.openai.com/v1", val aiApiKey: String = "", val aiModel: String = "gpt-4o-mini",
    val aiAllowFinance: Boolean = false,
    val dashboardOrder: String = "PROGRESS,TASKS,REMINDERS,GOALS,HABITS,CALENDAR,FINANCE,WEEKLY,AI", val dashboardHidden: String = "",
    val onboardingDone: Boolean = false, val tutorialDone: Boolean = false, val tutorialNeverShow: Boolean = false,
    val profileName: String = "", val profileBio: String = "", val hapticsEnabled: Boolean = true, val soundEnabled: Boolean = true,
    val reduceMotion: Boolean = false, val uiMode: String = UiMode.ADVANCED,
    val accentMode: String = AccentMode.PURPLE, val glassLevel: String = GlassLevel.MEDIUM,
    val batterySaver: Boolean = false, val textScale: String = TextScale.NORMAL,
) {
    val persian get() = language == "fa"; val usePersianCalendar get() = persianCalendar
    val cloudAiConfigured get() = aiBaseUrl.isNotBlank() && aiApiKey.isNotBlank() && aiModel.isNotBlank()
    val dashboardOrderList get() = dashboardOrder.split(",").filter { it.isNotBlank() }
    val dashboardHiddenSet get() = dashboardHidden.split(",").filter { it.isNotBlank() }.toSet()
    val currencyLabel get() = if (currency == "IRT") "تومان" else currency
    val simpleMode get() = uiMode == UiMode.SIMPLE
    val shouldShowTutorial get() = onboardingDone && !tutorialDone && !tutorialNeverShow
    val largeText get() = textScale == TextScale.LARGE
}

class SettingsRepository(private val context: Context) {
    private object Keys {
        val language=stringPreferencesKey("language"); val themeMode=stringPreferencesKey("theme_mode"); val currency=stringPreferencesKey("currency"); val persianCalendar=booleanPreferencesKey("persian_calendar")
        val notifyTask=booleanPreferencesKey("notify_task"); val notifyEvent=booleanPreferencesKey("notify_event"); val notifyHabit=booleanPreferencesKey("notify_habit"); val notifyGoal=booleanPreferencesKey("notify_goal"); val notifyBudget=booleanPreferencesKey("notify_budget"); val notifyDaily=booleanPreferencesKey("notify_daily"); val dailyHour=intPreferencesKey("daily_hour")
        val aiEnabled=booleanPreferencesKey("ai_enabled"); val aiUseCloud=booleanPreferencesKey("ai_use_cloud"); val aiProvider=stringPreferencesKey("ai_provider"); val aiBaseUrl=stringPreferencesKey("ai_base_url"); val aiApiKey=stringPreferencesKey("ai_api_key"); val aiModel=stringPreferencesKey("ai_model"); val aiAllowFinance=booleanPreferencesKey("ai_allow_finance")
        val dashboardOrder=stringPreferencesKey("dashboard_order"); val dashboardHidden=stringPreferencesKey("dashboard_hidden"); val onboarding=booleanPreferencesKey("onboarding_done"); val tutorialDone=booleanPreferencesKey("tutorial_done"); val tutorialNever=booleanPreferencesKey("tutorial_never_show")
        val profileName=stringPreferencesKey("profile_name"); val profileBio=stringPreferencesKey("profile_bio"); val haptics=booleanPreferencesKey("feedback_haptics"); val sound=booleanPreferencesKey("feedback_sound"); val reduceMotion=booleanPreferencesKey("reduce_motion"); val uiMode=stringPreferencesKey("ui_mode")
        val accentMode=stringPreferencesKey("accent_mode"); val glassLevel=stringPreferencesKey("glass_level"); val batterySaver=booleanPreferencesKey("battery_saver"); val textScale=stringPreferencesKey("text_scale")
    }
    val settings: Flow<AppSettings> = context.dataStore.data.map { p ->
        val language=p[Keys.language]?:"fa"; val savedCurrency=p[Keys.currency]
        AppSettings(language=language, themeMode=p[Keys.themeMode]?:"dark", currency=if(savedCurrency==null||savedCurrency=="IRR")"IRT" else savedCurrency,
            persianCalendar=p[Keys.persianCalendar]?:(language=="fa"), notificationsTask=p[Keys.notifyTask]?:true, notificationsEvent=p[Keys.notifyEvent]?:true,
            notificationsHabit=p[Keys.notifyHabit]?:true, notificationsGoal=p[Keys.notifyGoal]?:true, notificationsBudget=p[Keys.notifyBudget]?:true,
            notificationsDailyPlan=p[Keys.notifyDaily]?:true, dailyPlanHour=p[Keys.dailyHour]?:8, aiEnabled=p[Keys.aiEnabled]?:true,
            aiUseCloud=p[Keys.aiUseCloud]?:false, aiProvider=p[Keys.aiProvider]?:"", aiBaseUrl=p[Keys.aiBaseUrl]?:"https://api.openai.com/v1",
            aiApiKey=p[Keys.aiApiKey]?:"", aiModel=p[Keys.aiModel]?:"gpt-4o-mini", aiAllowFinance=p[Keys.aiAllowFinance]?:false,
            dashboardOrder=p[Keys.dashboardOrder]?:"PROGRESS,TASKS,REMINDERS,GOALS,HABITS,CALENDAR,FINANCE,WEEKLY,AI", dashboardHidden=p[Keys.dashboardHidden]?:"",
            onboardingDone=p[Keys.onboarding]?:false, tutorialDone=p[Keys.tutorialDone]?:false, tutorialNeverShow=p[Keys.tutorialNever]?:false,
            profileName=p[Keys.profileName]?:"", profileBio=p[Keys.profileBio]?:"", hapticsEnabled=p[Keys.haptics]?:true,
            soundEnabled=p[Keys.sound]?:true, reduceMotion=p[Keys.reduceMotion]?:false, uiMode=p[Keys.uiMode]?:UiMode.ADVANCED,
            accentMode=p[Keys.accentMode]?:AccentMode.PURPLE, glassLevel=p[Keys.glassLevel]?:GlassLevel.MEDIUM,
            batterySaver=p[Keys.batterySaver]?:false, textScale=p[Keys.textScale]?:TextScale.NORMAL)
    }
    suspend fun current()=settings.first()
    suspend fun setLanguage(v:String)=context.dataStore.edit{it[Keys.language]=v;it[Keys.persianCalendar]=v=="fa"}; suspend fun setThemeMode(v:String)=context.dataStore.edit{it[Keys.themeMode]=v}; suspend fun setCurrency(v:String)=context.dataStore.edit{it[Keys.currency]=if(v.uppercase()=="IRR")"IRT" else v.uppercase()}; suspend fun setPersianCalendar(v:Boolean)=context.dataStore.edit{it[Keys.persianCalendar]=v}
    suspend fun setNotifyTask(v:Boolean)=context.dataStore.edit{it[Keys.notifyTask]=v}; suspend fun setNotifyEvent(v:Boolean)=context.dataStore.edit{it[Keys.notifyEvent]=v}; suspend fun setNotifyHabit(v:Boolean)=context.dataStore.edit{it[Keys.notifyHabit]=v}; suspend fun setNotifyGoal(v:Boolean)=context.dataStore.edit{it[Keys.notifyGoal]=v}; suspend fun setNotifyBudget(v:Boolean)=context.dataStore.edit{it[Keys.notifyBudget]=v}; suspend fun setNotifyDaily(v:Boolean)=context.dataStore.edit{it[Keys.notifyDaily]=v}; suspend fun setDailyHour(v:Int)=context.dataStore.edit{it[Keys.dailyHour]=v.coerceIn(0,23)}
    suspend fun setAiEnabled(v:Boolean)=context.dataStore.edit{it[Keys.aiEnabled]=v}; suspend fun setAiUseCloud(v:Boolean)=context.dataStore.edit{it[Keys.aiUseCloud]=v}; suspend fun setAiProvider(v:String)=context.dataStore.edit{it[Keys.aiProvider]=v}; suspend fun setAiBaseUrl(v:String)=context.dataStore.edit{it[Keys.aiBaseUrl]=v.trim()}; suspend fun setAiApiKey(v:String)=context.dataStore.edit{it[Keys.aiApiKey]=v.trim()}; suspend fun setAiModel(v:String)=context.dataStore.edit{it[Keys.aiModel]=v.trim()}; suspend fun setAiAllowFinance(v:Boolean)=context.dataStore.edit{it[Keys.aiAllowFinance]=v}
    suspend fun setDashboardOrder(v:String)=context.dataStore.edit{it[Keys.dashboardOrder]=v}; suspend fun setDashboardHidden(v:String)=context.dataStore.edit{it[Keys.dashboardHidden]=v}; suspend fun setOnboardingDone(v:Boolean=true)=context.dataStore.edit{it[Keys.onboarding]=v}; suspend fun setTutorialDone(v:Boolean=true)=context.dataStore.edit{it[Keys.tutorialDone]=v}; suspend fun skipTutorialForever()=context.dataStore.edit{it[Keys.tutorialDone]=true;it[Keys.tutorialNever]=true}; suspend fun replayTutorial()=context.dataStore.edit{it[Keys.tutorialDone]=false;it[Keys.tutorialNever]=false}
    suspend fun setProfile(n:String,b:String)=context.dataStore.edit{it[Keys.profileName]=n.trim();it[Keys.profileBio]=b.trim()}; suspend fun setHaptics(v:Boolean)=context.dataStore.edit{it[Keys.haptics]=v}; suspend fun setSound(v:Boolean)=context.dataStore.edit{it[Keys.sound]=v}; suspend fun setReduceMotion(v:Boolean)=context.dataStore.edit{it[Keys.reduceMotion]=v}
    suspend fun changeUiMode(v:String)=context.dataStore.edit{it[Keys.uiMode]=if(v==UiMode.SIMPLE)UiMode.SIMPLE else UiMode.ADVANCED}
    suspend fun setUiMode(v:String)=context.dataStore.edit{it[Keys.uiMode]=if(v==UiMode.SIMPLE)UiMode.SIMPLE else UiMode.ADVANCED;it[Keys.onboarding]=true;it[Keys.tutorialDone]=false;it[Keys.tutorialNever]=false}
    suspend fun setAccentMode(v:String)=context.dataStore.edit{it[Keys.accentMode]=if(v in setOf(AccentMode.PURPLE,AccentMode.BLUE,AccentMode.GREEN,AccentMode.GOLD))v else AccentMode.PURPLE}
    suspend fun setGlassLevel(v:String)=context.dataStore.edit{it[Keys.glassLevel]=if(v in setOf(GlassLevel.LOW,GlassLevel.MEDIUM,GlassLevel.HIGH))v else GlassLevel.MEDIUM}
    suspend fun setBatterySaver(v:Boolean)=context.dataStore.edit{it[Keys.batterySaver]=v}
    suspend fun setTextScale(v:String)=context.dataStore.edit{it[Keys.textScale]=if(v==TextScale.LARGE)TextScale.LARGE else TextScale.NORMAL}
}
