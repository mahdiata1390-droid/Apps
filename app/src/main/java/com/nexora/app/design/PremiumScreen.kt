package com.nexora.app.design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

private val PremiumHeroShape = RoundedCornerShape(28.dp)

/**
 * Back action inherited by inner screens. AppNav provides it for every destination that is not a
 * main tab, so shared headers can show a working back button without each screen taking a parameter.
 */
val LocalPageBack = staticCompositionLocalOf<(() -> Unit)?> { null }

/** Shared large title treatment used by top-level NEXORA screens. */
@Composable
fun PremiumPageTitle(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    val c = LocalNexoraColors.current
    val effectiveBack = onBack ?: LocalPageBack.current
    Row(
        modifier.fillMaxWidth().padding(top = 10.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (effectiveBack != null) {
            CircleIconButton(Icons.AutoMirrored.Filled.ArrowBack, effectiveBack, size = 42.dp)
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.headlineMedium,
                color = c.textPrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Spacer(Modifier.height(3.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.textMuted, maxLines = 1)
            }
        }
        trailing()
    }
}

/** Gradient hero used for balances, progress, and the primary summary on each screen. */
@Composable
fun PremiumHeroCard(
    eyebrow: String,
    value: String,
    supporting: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    onClick: (() -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
) {
    val c = LocalNexoraColors.current
    val fill = remember(c) {
        Brush.linearGradient(
            listOf(c.primary.copy(alpha = .64f), c.primaryDeep.copy(alpha = .62f), c.secondary.copy(alpha = .34f))
        )
    }
    val rim = remember(c) {
        Brush.linearGradient(listOf(Color.White.copy(alpha = .42f), c.glow.copy(alpha = .24f), Color.White.copy(alpha = .06f)))
    }
    var card = modifier.fillMaxWidth().clip(PremiumHeroShape).background(fill).border(1.dp, rim, PremiumHeroShape)
    if (onClick != null) card = card.clickable(onClick = onClick)
    Column(card.padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(eyebrow, style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = .78f))
                Spacer(Modifier.height(5.dp))
                Text(value, style = MaterialTheme.typography.displaySmall, color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(3.dp))
                Text(supporting, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = .72f))
            }
            if (icon != null) {
                Box(
                    Modifier.size(58.dp).clip(CircleShape).background(Color.White.copy(alpha = .14f)).border(1.dp, Color.White.copy(alpha = .24f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(27.dp))
                }
            }
        }
        if (footer != null) {
            Spacer(Modifier.height(14.dp))
            footer()
        }
    }
}

/** Compact navigation card matching the rounded icon tiles in the reference design. */
@Composable
fun PremiumNavCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalNexoraColors.current
    GlassCard(modifier = modifier, padding = 14.dp, onClick = onClick) {
        Box(
            Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(
                Brush.radialGradient(listOf(tint.copy(alpha = .42f), tint.copy(alpha = .13f)))
            ).border(1.dp, tint.copy(alpha = .28f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(21.dp))
        }
        Spacer(Modifier.height(11.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(2.dp))
        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = c.textMuted, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun PremiumMetric(
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    val c = LocalNexoraColors.current
    Column(
        modifier.clip(RoundedCornerShape(16.dp)).background(tint.copy(alpha = .12f)).border(1.dp, tint.copy(alpha = .20f), RoundedCornerShape(16.dp)).padding(12.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = c.textMuted)
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, color = tint, fontWeight = FontWeight.Bold)
    }
}
