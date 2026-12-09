package com.nexora.app.design

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.sp
import com.nexora.app.R

data class NexoraColors(val background:Color,val backgroundAlt:Color,val surface:Color,val surfaceHigh:Color,val border:Color,val primary:Color,val primaryDeep:Color,val secondary:Color,val glow:Color,val textPrimary:Color,val textSecondary:Color,val textMuted:Color,val success:Color,val warning:Color,val danger:Color,val info:Color,val glassTop:Color,val glassBottom:Color,val isDark:Boolean)
val DarkNexoraColors=NexoraColors(Color(0xFF08031A),Color(0xFF160A37),Color(0xFF191036),Color(0xFF281957),Color(0x42D9C2FF),Color(0xFFA86BFF),Color(0xFF6330C7),Color(0xFF668DFF),Color(0xFFE0C6FF),Color(0xFFFCFAFF),Color(0xFFDDD5F2),Color(0xFFACA2C8),Color(0xFF36E3A6),Color(0xFFFFB84D),Color(0xFFFF7088),Color(0xFF57C7FF),Color(0x38FFFFFF),Color(0x14FFFFFF),true)
val LightNexoraColors=NexoraColors(Color(0xFFF7F4FC),Color(0xFFEDE7F8),Color.White,Color(0xFFF2ECFA),Color(0x263B145F),Color(0xFF7840DE),Color(0xFF5920B3),Color(0xFF4266E8),Color(0xFFA855F7),Color(0xFF181021),Color(0xFF4A4159),Color(0xFF766D83),Color(0xFF0F9561),Color(0xFFC96A06),Color(0xFFD3263A),Color(0xFF1764D8),Color(0xF5FFFFFF),Color(0xE8FFFFFF),false)
val LocalNexoraColors=staticCompositionLocalOf{DarkNexoraColors}
val NexoraFontFamily=FontFamily(Font(R.font.vazirmatn_regular,FontWeight.Normal),Font(R.font.vazirmatn_medium,FontWeight.Medium),Font(R.font.vazirmatn_semibold,FontWeight.SemiBold),Font(R.font.vazirmatn_bold,FontWeight.Bold),Font(R.font.vazirmatn_extrabold,FontWeight.ExtraBold))
val NexoraTypography=Typography(displayLarge=TextStyle(fontFamily=NexoraFontFamily,fontWeight=FontWeight.ExtraBold,fontSize=40.sp,lineHeight=48.sp),displayMedium=TextStyle(fontFamily=NexoraFontFamily,fontWeight=FontWeight.ExtraBold,fontSize=32.sp,lineHeight=40.sp),displaySmall=TextStyle(fontFamily=NexoraFontFamily,fontWeight=FontWeight.Bold,fontSize=28.sp,lineHeight=36.sp),headlineLarge=TextStyle(fontFamily=NexoraFontFamily,fontWeight=FontWeight.Bold,fontSize=27.sp,lineHeight=35.sp),headlineMedium=TextStyle(fontFamily=NexoraFontFamily,fontWeight=FontWeight.Bold,fontSize=23.sp,lineHeight=31.sp),headlineSmall=TextStyle(fontFamily=NexoraFontFamily,fontWeight=FontWeight.SemiBold,fontSize=21.sp,lineHeight=29.sp),titleLarge=TextStyle(fontFamily=NexoraFontFamily,fontWeight=FontWeight.SemiBold,fontSize=19.sp,lineHeight=27.sp),titleMedium=TextStyle(fontFamily=NexoraFontFamily,fontWeight=FontWeight.SemiBold,fontSize=16.sp,lineHeight=24.sp),titleSmall=TextStyle(fontFamily=NexoraFontFamily,fontWeight=FontWeight.Medium,fontSize=14.sp,lineHeight=22.sp),bodyLarge=TextStyle(fontFamily=NexoraFontFamily,fontSize=16.sp,lineHeight=25.sp),bodyMedium=TextStyle(fontFamily=NexoraFontFamily,fontSize=14.sp,lineHeight=22.sp),bodySmall=TextStyle(fontFamily=NexoraFontFamily,fontSize=12.sp,lineHeight=19.sp),labelLarge=TextStyle(fontFamily=NexoraFontFamily,fontWeight=FontWeight.Medium,fontSize=14.sp),labelMedium=TextStyle(fontFamily=NexoraFontFamily,fontWeight=FontWeight.Medium,fontSize=12.sp),labelSmall=TextStyle(fontFamily=NexoraFontFamily,fontWeight=FontWeight.Medium,fontSize=11.sp))
val NexoraShapes=Shapes(extraSmall=NexoraRadii.control,small=NexoraRadii.control,medium=NexoraRadii.card,large=NexoraRadii.hero,extraLarge=NexoraRadii.floating)
@Composable
fun NexoraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkNexoraColors else LightNexoraColors
    val scheme = if (darkTheme) {
        darkColorScheme(primary=colors.primary,onPrimary=Color.White,primaryContainer=colors.primaryDeep,secondary=colors.secondary,background=colors.background,onBackground=colors.textPrimary,surface=colors.surface,onSurface=colors.textPrimary,surfaceVariant=colors.surfaceHigh,onSurfaceVariant=colors.textSecondary,outline=colors.border,error=colors.danger)
    } else {
        lightColorScheme(primary=colors.primary,onPrimary=Color.White,primaryContainer=colors.primaryDeep,secondary=colors.secondary,background=colors.background,onBackground=colors.textPrimary,surface=colors.surface,onSurface=colors.textPrimary,surfaceVariant=colors.surfaceHigh,onSurfaceVariant=colors.textSecondary,outline=colors.border,error=colors.danger)
    }
    CompositionLocalProvider(LocalNexoraColors provides colors) {
        MaterialTheme(colorScheme = scheme, typography = NexoraTypography, shapes = NexoraShapes, content = content)
    }
}
