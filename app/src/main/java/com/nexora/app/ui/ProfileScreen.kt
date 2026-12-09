package com.nexora.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.nexora.app.data.prefs.AppSettings
import com.nexora.app.data.prefs.UiMode
import com.nexora.app.design.*
import kotlinx.coroutines.launch

@Composable fun ProfileScreen(container:AppContainer,settings:AppSettings,onBack:()->Unit){val c=LocalNexoraColors.current;val scope=rememberCoroutineScope();var name by remember(settings.profileName){mutableStateOf(settings.profileName)};var bio by remember(settings.profileBio){mutableStateOf(settings.profileBio)};val tasks by container.taskDao.observeMain().collectAsState(initial=emptyList());val transactions by container.transactionDao.observeAll().collectAsState(initial=emptyList());val workouts by container.workoutDao.observeAll().collectAsState(initial=emptyList());val goals by container.goalDao.observeAll().collectAsState(initial=emptyList());val achievements=remember(tasks,transactions,workouts,goals){calculateAchievements(tasks,transactions,workouts,goals)}
Column(Modifier.fillMaxSize().statusBarsPadding()){PageHeader(if(settings.persian)"پروفایل من" else "My profile",if(settings.persian)"اطلاعات، ترجیحات و دستاوردهای شما" else "Your information, preferences and achievements",onBack);Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal=16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
GlassCard(Modifier.fillMaxWidth(),glow=c.glow){Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally){Box(Modifier.size(92.dp).clip(CircleShape).background(Brush.radialGradient(listOf(c.glow,c.primary,c.primaryDeep))),contentAlignment=Alignment.Center){Icon(Icons.Outlined.Person,null,tint=Color.White,modifier=Modifier.size(46.dp))};Spacer(Modifier.height(12.dp));Text(name.ifBlank{if(settings.persian)"کاربر NEXORA" else "NEXORA user"},style=MaterialTheme.typography.titleLarge,color=c.textPrimary)}}
AchievementSection(achievements,settings.persian)
GlassCard(Modifier.fillMaxWidth()){NexoraTextField(name,{name=it},if(settings.persian)"نام شما" else "Your name");Spacer(Modifier.height(12.dp));NexoraTextField(bio,{bio=it},if(settings.persian)"درباره من" else "About me",singleLine=false);Spacer(Modifier.height(16.dp));NexoraButton(if(settings.persian)"ذخیره پروفایل" else "Save profile",{scope.launch{container.settings.setProfile(name,bio);onBack()}},Modifier.fillMaxWidth(),enabled=name.isNotBlank())}
GlassCard(Modifier.fillMaxWidth()){Text(if(settings.persian)"ظاهر برنامه" else "Appearance",style=MaterialTheme.typography.titleMedium,color=c.textPrimary);Spacer(Modifier.height(8.dp));NexoraSwitchRow(if(settings.persian)"فعال‌کردن Liquid Glass" else "Enable Liquid Glass",settings.liquidGlassEnabled,{scope.launch{container.settings.setLiquidGlass(it)}},subtitle=if(settings.persian)"پیش‌فرض، طراحی جدید و پرجزئیات است؛ شیشه را در صورت تمایل روشن کن" else "The new detailed design is default; turn glass on only if you prefer it")}
GlassCard(Modifier.fillMaxWidth()){Text(if(settings.persian)"تجربه کاربری" else "App experience",style=MaterialTheme.typography.titleMedium,color=c.textPrimary);Spacer(Modifier.height(8.dp));NexoraSwitchRow(if(settings.persian)"حالت ساده" else "Simple mode",settings.simpleMode,{scope.launch{container.settings.changeUiMode(if(it)UiMode.SIMPLE else UiMode.ADVANCED)}},subtitle=if(settings.persian)"رابط خلوت‌تر بدون پاک‌شدن اطلاعات" else "A clearer interface without deleting data");NexoraSwitchRow(if(settings.persian)"کاهش حرکت" else "Reduce motion",settings.reduceMotion,{scope.launch{container.settings.setReduceMotion(it)}},subtitle=if(settings.persian)"انیمیشن‌ها کمتر می‌شوند" else "Uses fewer animations");Spacer(Modifier.height(12.dp));NexoraButton(if(settings.persian)"نمایش دوباره آموزش" else "Replay tutorial",{scope.launch{container.settings.replayTutorial()}},Modifier.fillMaxWidth())}
GlassCard(Modifier.fillMaxWidth()){Text(if(settings.persian)"بازخورد برنامه" else "App feedback",style=MaterialTheme.typography.titleMedium,color=c.textPrimary);Spacer(Modifier.height(8.dp));NexoraSwitchRow(if(settings.persian)"لرزش بازخورد" else "Haptic feedback",settings.hapticsEnabled,{scope.launch{container.settings.setHaptics(it)}});NexoraSwitchRow(if(settings.persian)"صدای بازخورد" else "Sound feedback",settings.soundEnabled,{scope.launch{container.settings.setSound(it)}})};Spacer(Modifier.height(28.dp))}}}
