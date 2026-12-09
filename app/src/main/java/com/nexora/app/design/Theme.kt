package com.nexora.app.design

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.nexora.app.R

data class NexoraColors(
    val background: Color,
    val backgroundAlt: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val border: Color,
    val primary: Color,
    val primaryDeep: Color,
    val secondary: Color,
    val glow: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val info: Color,
    val glassTop: Color,
    val glassBottom: Color,
    val isDark: Boolean,
)

val DarkNexoraColors = NexoraColors(
    background = Color(0xFF08031A),
    backgroundAlt = Color(0xFF160A37),
    surface = Color(0xFF191036),
    surfaceHigh = Color(0xFF281957),
    border = Color(0x42D9C2FF),
    primary = Color(0xFFA86BFF),
    primaryDeep = Color(0xFF6330C7),
    secondary = Color(0xFF668DFF),
    glow = Color(0xFFE0C6FF),
    textPrimary = Color(0xFFFCFAFF),
    textSecondary = Color(0xFFDDD5F2),
    textMuted = Color(0xFFACA2C8),
    success = Color(0xFF36E3A6),
    warning = Color(0xFFFFB84D),
    danger = Color(0xFFFF7088),
    info = Color(0xFF57C7FF),
    glassTop = Color(0x38FFFFFF),
    glassBottom = Color(0x14FFFFFF),
    isDark = true,
)

val LightNexoraColors = NexoraColors(
    background = Color(0xFFF7F4FC),
    backgroundAlt = Color(0xFFEDE7F8),
    surface = Color(0xFFFFFFFF),
    surfaceHigh = Color(0xFFF2ECFA),
    border = Color(0x263B145F),
    primary = Color(0xFF7840DE),
    primaryDeep = Color(0xFF5920B3),
    secondary = Color(0xFF4266E8),
    glow = Color(0xFFA855F7),
    textPrimary = Color(0xFF181021),
    textSecondary = Color(0xFF4A4159),
    textMuted = Color(0xFF766D83),
    success = Color(0xFF0F9561),
    warning = Color(0xFFC96A06),
    danger = Color(0xFFD3263A),
    info = Color(0xFF1764D8),
    glassTop = Color(0xF5FFFFFF),
    glassBottom = Color(0xE8FFFFFF),
    isDark = false,
)

val LocalNexoraColors = staticCompositionLocalOf { DarkNexoraColors }

val NexoraFontFamily = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_semibold, FontWeight.SemiBold),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
    Font(R.font.vazirmatn_extrabold, FontWeight.ExtraBold),
)

val NexoraTypography = Typography(
    displayLarge = TextStyle(fontFamily = NexoraFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 40.sp, lineHeight = 48.sp, letterSpacing = (-1.0).sp),
    displayMedium = TextStyle(fontFamily = NexoraFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 32.sp, lineHeight = 40.sp, letterSpacing = (-0.6).sp),
    displaySmall = TextStyle(fontFamily = NexoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 36.sp),
    headlineLarge = TextStyle(fontFamily = NexoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 27.sp, lineHeight = 35.sp),
    headlineMedium = TextStyle(fontFamily = NexoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 23.sp, lineHeight = 31.sp),
    headlineSmall = TextStyle(fontFamily = NexoraFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 21.sp, lineHeight = 29.sp),
    titleLarge = TextStyle(fontFamily = NexoraFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 19.sp, lineHeight = 27.sp),
    titleMedium = TextStyle(fontFamily = NexoraFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 24.sp),
    titleSmall = TextStyle(fontFamily = NexoraFontFamily, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontFamily = NexoraFontFamily, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 25.sp),
    bodyMedium = TextStyle(fontFamily = NexoraFontFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 22.sp),
    bodySmall = TextStyle(fontFamily = NexoraFontFamily, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 19.sp),
    labelLarge = TextStyle(fontFamily = NexoraFontFamily, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = NexoraFontFamily, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 18.sp),
    labelSmall = TextStyle(fontFamily = NexoraFontFamily, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 16.sp),
)

val NexoraShapes = Shapes(
    extraSmall = NexoraRadii.control,
    small = NexoraRadii.control,
    medium = NexoraRadii.card,
    large = NexoraRadii.hero,
    extraLarge = NexoraRadii.floating,
)

@Composable
fun NexoraTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colors = if (darkTheme) DarkNexoraColors else LightNexoraColors
    val scheme = if (darkTheme) {
        darkColorScheme(
            primary = colors.primary, onPrimary = Color.White, primaryContainer = colors.primaryDeep,
            secondary = colors.secondary, background = colors.background, onBackground = colors.textPrimary,
            surface = colors.surface, onSurface = colors.textPrimary, surfaceVariant = colors.surfaceHigh,
            onSurfaceVariant = colors.textSecondary, outline = colors.border, error = colors.danger,
        )
    } else {
        lightColorScheme(
            primary = colors.primary, onPrimary = Color.White, primaryContainer = Color(0xFFEDE4FF),
            secondary = colors.secondary, background = colors.background, onBackground = colors.textPrimary,
            surface = colors.surface, onSurface = colors.textPrimary, surfaceVariant = colors.surfaceHigh,
            onSurfaceVariant = colors.textSecondary, outline = colors.border, error = colors.danger,
        )
    }
    CompositionLocalProvider(LocalNexoraColors provides colors) {
        MaterialTheme(colorScheme = scheme, typography = NexoraTypography, shapes = NexoraShapes, content = content)
    }
}
