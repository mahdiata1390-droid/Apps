package com.nexora.app.design

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexora.app.R

/** Premium NEXORA palette. Dark is the flagship identity; light keeps the neon accent. */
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

/**
 * Dark identity, matched to the NEXORA reference mockups: a deep indigo-violet
 * nebula canvas with electric violet accents, not a neutral black UI.
 */
val DarkNexoraColors = NexoraColors(
    background = Color(0xFF09031E),
    backgroundAlt = Color(0xFF170A3D),
    surface = Color(0xFF1B0F3D),
    surfaceHigh = Color(0xFF2A175D),
    border = Color(0x38C9A3FF),
    primary = Color(0xFFA260FF),
    primaryDeep = Color(0xFF5B21B6),
    secondary = Color(0xFF6E8BFF),
    glow = Color(0xFFD8B7FF),
    textPrimary = Color(0xFFF9F6FF),
    textSecondary = Color(0xFFD4CBF1),
    textMuted = Color(0xFFA99FC8),
    success = Color(0xFF2EE6A8),
    warning = Color(0xFFFFB13D),
    danger = Color(0xFFFF6B81),
    info = Color(0xFF4FC3FF),
    glassTop = Color(0x30FFFFFF),
    glassBottom = Color(0x12FFFFFF),
    isDark = true,
)

val LightNexoraColors = NexoraColors(
    background = Color(0xFFF5F2FB),
    backgroundAlt = Color(0xFFEDE7F8),
    surface = Color(0xFFFFFFFF),
    surfaceHigh = Color(0xFFF3EEFB),
    border = Color(0x1F3B145F),
    primary = Color(0xFF7C3AED),
    primaryDeep = Color(0xFF5B21B6),
    secondary = Color(0xFF4F6DF5),
    glow = Color(0xFFA855F7),
    textPrimary = Color(0xFF191223),
    textSecondary = Color(0xFF4A4159),
    textMuted = Color(0xFF7C7389),
    success = Color(0xFF0F9D63),
    warning = Color(0xFFD97706),
    danger = Color(0xFFDC2626),
    info = Color(0xFF2563EB),
    glassTop = Color(0xF2FFFFFF),
    glassBottom = Color(0xE6FFFFFF),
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
    displayLarge = TextStyle(fontFamily = NexoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 40.sp, lineHeight = 46.sp, letterSpacing = (-1.2).sp),
    displayMedium = TextStyle(fontFamily = NexoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 38.sp, letterSpacing = (-0.8).sp),
    headlineLarge = TextStyle(fontFamily = NexoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 27.sp, lineHeight = 34.sp, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontFamily = NexoraFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 23.sp, lineHeight = 30.sp),
    titleLarge = TextStyle(fontFamily = NexoraFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 19.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontFamily = NexoraFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    titleSmall = TextStyle(fontFamily = NexoraFontFamily, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontFamily = NexoraFontFamily, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 23.sp),
    bodyMedium = TextStyle(fontFamily = NexoraFontFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontFamily = NexoraFontFamily, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 17.sp),
    labelLarge = TextStyle(fontFamily = NexoraFontFamily, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 18.sp, letterSpacing = 0.2.sp),
    labelMedium = TextStyle(fontFamily = NexoraFontFamily, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 15.sp, letterSpacing = 0.4.sp),
    labelSmall = TextStyle(fontFamily = NexoraFontFamily, fontWeight = FontWeight.Medium, fontSize = 10.sp, lineHeight = 14.sp, letterSpacing = 0.5.sp),
)

val NexoraShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun NexoraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkNexoraColors else LightNexoraColors
    val scheme = if (darkTheme) {
        darkColorScheme(
            primary = colors.primary,
            onPrimary = Color.White,
            primaryContainer = colors.primaryDeep,
            secondary = colors.secondary,
            background = colors.background,
            onBackground = colors.textPrimary,
            surface = colors.surface,
            onSurface = colors.textPrimary,
            surfaceVariant = colors.surfaceHigh,
            onSurfaceVariant = colors.textSecondary,
            outline = colors.border,
            error = colors.danger,
        )
    } else {
        lightColorScheme(
            primary = colors.primary,
            onPrimary = Color.White,
            primaryContainer = Color(0xFFEDE4FF),
            secondary = colors.secondary,
            background = colors.background,
            onBackground = colors.textPrimary,
            surface = colors.surface,
            onSurface = colors.textPrimary,
            surfaceVariant = colors.surfaceHigh,
            onSurfaceVariant = colors.textSecondary,
            outline = colors.border,
            error = colors.danger,
        )
    }
    CompositionLocalProvider(LocalNexoraColors provides colors) {
        MaterialTheme(colorScheme = scheme, typography = NexoraTypography, shapes = NexoraShapes, content = content)
    }
}
