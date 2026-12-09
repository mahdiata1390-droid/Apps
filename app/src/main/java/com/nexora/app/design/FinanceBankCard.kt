package com.nexora.app.design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Contactless
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Signature finance visual used instead of a generic rectangular metric panel. */
@Composable
fun FinanceBankCard(
    balance: String,
    income: String,
    expense: String,
    persian: Boolean,
    modifier: Modifier = Modifier,
) {
    val c = LocalNexoraColors.current
    val shape = RoundedCornerShape(30.dp)
    Box(
        modifier
            .fillMaxWidth()
            .aspectRatio(1.62f)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF40227A), Color(0xFF17162E), Color(0xFF123D54)),
                    start = Offset.Zero,
                    end = Offset(1100f, 700f),
                )
            )
            .border(1.dp, Brush.linearGradient(listOf(Color(0xFFBDA8FF), Color.White.copy(.12f), Color(0xFF55D6BE))), shape)
            .drawWithCache {
                val upperGlow = Brush.radialGradient(listOf(c.primary.copy(.38f), Color.Transparent), Offset(size.width * .05f, 0f), size.maxDimension * .7f)
                val lowerGlow = Brush.radialGradient(listOf(c.success.copy(.22f), Color.Transparent), Offset(size.width, size.height), size.maxDimension * .65f)
                onDrawWithContent { drawRect(upperGlow); drawRect(lowerGlow); drawContent() }
            }
            .padding(22.dp)
    ) {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("NEXORA", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(.72f), letterSpacing = androidx.compose.ui.unit.TextUnit.Unspecified)
                    Text(if (persian) "کارت مالی هوشمند" else "Smart money card", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(.48f))
                }
                Icon(Icons.Outlined.Contactless, null, tint = Color.White.copy(.86f), modifier = Modifier.size(30.dp))
            }
            Column {
                Text(if (persian) "موجودی این ماه" else "This month balance", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(.62f))
                Spacer(Modifier.height(4.dp))
                Text(balance, style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    MiniCardStat(if (persian) "ورودی" else "Income", income, c.success)
                    MiniCardStat(if (persian) "خروجی" else "Spent", expense, c.danger)
                }
                Box(Modifier.size(38.dp).clip(CircleShape).background(Color.White.copy(.10f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.CreditCard, null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
private fun MiniCardStat(label: String, value: String, color: Color) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(.48f))
        Text(value, style = MaterialTheme.typography.labelLarge, color = color, maxLines = 1)
    }
}
