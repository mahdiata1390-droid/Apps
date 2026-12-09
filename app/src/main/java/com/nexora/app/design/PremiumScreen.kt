package com.nexora.app.design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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

val LocalPageBack = staticCompositionLocalOf<(() -> Unit)?> { null }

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
        modifier.fillMaxWidth().padding(top = NexoraSpacing.sm, bottom = NexoraSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (effectiveBack != null) {
            CircleIconButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                onClick = effectiveBack,
                size = NexoraSizes.iconButton,
            )
            Spacer(Modifier.width(NexoraSpacing.sm))
        }
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.headlineMedium,
                color = c.textPrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(NexoraSpacing.xxs))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(NexoraSpacing.xs))
        trailing()
    }
}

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
            colorStops = arrayOf(
                0f to c.primary.copy(alpha = .82f),
                .42f to c.primaryDeep.copy(alpha = .72f),
                .78f to c.secondary.copy(alpha = .48f),
                1f to c.info.copy(alpha = .20f),
            )
        )
    }
    val rim = remember(c) {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = .68f),
                c.glow.copy(alpha = .34f),
                c.secondary.copy(alpha = .18f),
                Color.White.copy(alpha = .08f),
            )
        )
    }
    var card = modifier
        .fillMaxWidth()
        .clip(NexoraRadii.hero)
        .background(fill)
        .border(1.dp, rim, NexoraRadii.hero)
    if (onClick != null) card = card.clickable(onClick = onClick)

    Box(card) {
        Box(
            Modifier
                .size(190.dp)
                .align(Alignment.TopEnd)
                .offset(x = 54.dp, y = (-74).dp)
                .background(
                    Brush.radialGradient(
                        listOf(Color.White.copy(alpha = .26f), c.glow.copy(alpha = .12f), Color.Transparent)
                    ),
                    CircleShape,
                )
        )
        Box(
            Modifier
                .size(150.dp)
                .align(Alignment.BottomStart)
                .offset(x = (-62).dp, y = 52.dp)
                .background(
                    Brush.radialGradient(listOf(c.secondary.copy(alpha = .22f), Color.Transparent)),
                    CircleShape,
                )
        )
        Column(Modifier.padding(NexoraSpacing.lg)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(eyebrow, style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = .86f))
                    Spacer(Modifier.height(NexoraSpacing.xs))
                    Text(value, style = MaterialTheme.typography.displayMedium, color = Color.White, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(NexoraSpacing.xxs))
                    Text(supporting, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = .80f), maxLines = 3)
                }
                if (icon != null) {
                    Box(
                        Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = .16f))
                            .border(1.dp, Color.White.copy(alpha = .34f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(29.dp))
                    }
                }
            }
            if (footer != null) {
                Spacer(Modifier.height(NexoraSpacing.md))
                footer()
            }
        }
    }
}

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
    GlassCard(modifier = modifier, padding = 0.dp, glow = tint, onClick = onClick) {
        Box(Modifier.fillMaxSize()) {
            Box(
                Modifier
                    .size(112.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = 44.dp, y = (-44).dp)
                    .background(Brush.radialGradient(listOf(tint.copy(alpha = .22f), Color.Transparent)), CircleShape)
            )
            Column(Modifier.padding(NexoraSpacing.md)) {
                Box(
                    Modifier
                        .size(NexoraSizes.compactIconTile)
                        .clip(NexoraRadii.control)
                        .background(Brush.radialGradient(listOf(tint.copy(alpha = .54f), tint.copy(alpha = .14f))))
                        .border(1.dp, tint.copy(alpha = .38f), NexoraRadii.control),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.height(NexoraSpacing.sm))
                Text(title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(NexoraSpacing.xxs))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.textMuted, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
fun PremiumMetric(label: String, value: String, tint: Color, modifier: Modifier = Modifier) {
    val c = LocalNexoraColors.current
    Column(
        modifier
            .clip(NexoraRadii.control)
            .background(tint.copy(alpha = .14f))
            .border(1.dp, tint.copy(alpha = .30f), NexoraRadii.control)
            .padding(NexoraSpacing.sm)
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = c.textMuted, maxLines = 1)
        Spacer(Modifier.height(NexoraSpacing.xxs))
        Text(value, style = MaterialTheme.typography.titleMedium, color = tint, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}
