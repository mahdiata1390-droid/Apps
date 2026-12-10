package com.nexora.app.design

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.min

/** A visual object that makes each module recognizable before its label is read. */
enum class CreativeMetaphor {
    FITNESS_TRACK,
    HABIT_GARDEN,
    FINANCE_VAULT,
    NOTES_PAPER,
    JOURNAL_BOOK,
    GOAL_MOUNTAIN,
    PROJECT_BLUEPRINT,
    LEARNING_LIBRARY,
    LIFE_ORBIT,
    ANALYTICS_RADAR,
}

@Composable
fun VisualMetaphorCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    metaphor: CreativeMetaphor,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalNexoraColors.current
    val shape = RoundedCornerShape(26.dp)
    Box(
        modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(tint.copy(alpha = 0.24f), c.surfaceHigh.copy(alpha = 0.96f), c.surface.copy(alpha = 0.98f))
                )
            )
            .border(
                1.dp,
                Brush.linearGradient(listOf(tint.copy(alpha = 0.70f), Color.White.copy(alpha = 0.13f), Color.Transparent)),
                shape,
            )
            .pressScale(onClick = onClick)
            .padding(15.dp)
    ) {
        Column {
            Box(
                Modifier.fillMaxWidth().height(88.dp).clip(RoundedCornerShape(19.dp))
                    .background(Brush.linearGradient(listOf(tint.copy(alpha = 0.15f), Color.Transparent))),
            ) {
                MetaphorArtwork(metaphor, tint, Modifier.matchParentSize())
                Box(
                    Modifier.padding(11.dp).size(38.dp).clip(CircleShape)
                        .background(c.background.copy(alpha = 0.68f))
                        .border(1.dp, tint.copy(alpha = 0.55f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(Modifier.height(13.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    color = c.textPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Box(Modifier.size(7.dp).clip(CircleShape).background(tint))
            }
            Spacer(Modifier.height(4.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = c.textMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MetaphorArtwork(metaphor: CreativeMetaphor, tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val thin = 1.4.dp.toPx()
        val medium = 2.4.dp.toPx()
        val soft = tint.copy(alpha = 0.22f)
        val bright = tint.copy(alpha = 0.82f)

        when (metaphor) {
            CreativeMetaphor.FITNESS_TRACK -> {
                val center = Offset(w * .70f, h * .53f)
                listOf(30f, 22f, 14f).forEachIndexed { index, radius ->
                    drawArc(
                        color = if (index == 0) bright else tint.copy(alpha = .48f),
                        startAngle = -90f,
                        sweepAngle = 245f - index * 28f,
                        useCenter = false,
                        topLeft = Offset(center.x - radius.dp.toPx(), center.y - radius.dp.toPx()),
                        size = Size(radius.dp.toPx() * 2, radius.dp.toPx() * 2),
                        style = Stroke(medium, cap = StrokeCap.Round),
                    )
                }
            }
            CreativeMetaphor.HABIT_GARDEN -> {
                val stem = Path().apply {
                    moveTo(w * .72f, h * .82f)
                    cubicTo(w * .66f, h * .60f, w * .77f, h * .43f, w * .70f, h * .20f)
                }
                drawPath(stem, bright, style = Stroke(medium, cap = StrokeCap.Round))
                drawOval(soft, Offset(w * .51f, h * .38f), Size(w * .18f, h * .20f))
                drawOval(tint.copy(alpha = .42f), Offset(w * .70f, h * .48f), Size(w * .19f, h * .18f))
                drawCircle(bright, 4.dp.toPx(), Offset(w * .70f, h * .18f))
            }
            CreativeMetaphor.FINANCE_VAULT -> {
                drawRoundRect(soft, Offset(w * .50f, h * .18f), Size(w * .42f, h * .66f), 12.dp.toPx(), style = Stroke(medium))
                val center = Offset(w * .71f, h * .51f)
                drawCircle(bright, 16.dp.toPx(), center, style = Stroke(medium))
                drawLine(bright, center, Offset(center.x + 12.dp.toPx(), center.y), medium, StrokeCap.Round)
                drawCircle(bright, 3.dp.toPx(), center)
            }
            CreativeMetaphor.NOTES_PAPER -> {
                drawRoundRect(soft, Offset(w * .55f, h * .14f), Size(w * .34f, h * .70f), 8.dp.toPx())
                repeat(4) { i ->
                    drawLine(tint.copy(alpha = .55f), Offset(w * .61f, h * (.31f + i * .12f)), Offset(w * .83f, h * (.31f + i * .12f)), thin, StrokeCap.Round)
                }
                drawLine(bright, Offset(w * .50f, h * .78f), Offset(w * .80f, h * .28f), medium, StrokeCap.Round)
            }
            CreativeMetaphor.JOURNAL_BOOK -> {
                val y = h * .22f
                drawRoundRect(soft, Offset(w * .49f, y), Size(w * .42f, h * .58f), 9.dp.toPx())
                drawLine(bright, Offset(w * .70f, y), Offset(w * .70f, h * .80f), medium)
                drawLine(tint.copy(alpha = .5f), Offset(w * .55f, h * .38f), Offset(w * .66f, h * .38f), thin)
                drawLine(tint.copy(alpha = .5f), Offset(w * .74f, h * .38f), Offset(w * .85f, h * .38f), thin)
            }
            CreativeMetaphor.GOAL_MOUNTAIN -> {
                val mountain = Path().apply {
                    moveTo(w * .44f, h * .79f)
                    lineTo(w * .66f, h * .24f)
                    lineTo(w * .91f, h * .79f)
                    close()
                }
                drawPath(mountain, soft)
                drawPath(mountain, bright, style = Stroke(medium, cap = StrokeCap.Round))
                drawLine(bright, Offset(w * .66f, h * .25f), Offset(w * .66f, h * .10f), thin)
                drawRect(bright, Offset(w * .66f, h * .10f), Size(w * .13f, h * .10f))
            }
            CreativeMetaphor.PROJECT_BLUEPRINT -> {
                repeat(3) { i ->
                    repeat(2) { j ->
                        drawRoundRect(
                            if (i == 2 && j == 1) bright else soft,
                            Offset(w * (.50f + i * .13f), h * (.25f + j * .30f)),
                            Size(w * .09f, h * .18f),
                            4.dp.toPx(),
                            style = if (i == 2 && j == 1) Stroke(medium) else Stroke(thin),
                        )
                    }
                }
                drawLine(tint.copy(alpha = .5f), Offset(w * .55f, h * .48f), Offset(w * .82f, h * .48f), thin)
            }
            CreativeMetaphor.LEARNING_LIBRARY -> {
                val baseX = w * .49f
                listOf(.16f, .22f, .18f, .27f).forEachIndexed { i, bookWidth ->
                    drawRoundRect(
                        if (i == 2) tint.copy(alpha = .52f) else soft,
                        Offset(baseX + i * w * .10f, h * (if (i % 2 == 0) .27f else .20f)),
                        Size(w * .075f, h * (if (i % 2 == 0) .51f else .58f)),
                        3.dp.toPx(),
                    )
                }
                drawLine(bright, Offset(w * .46f, h * .80f), Offset(w * .91f, h * .80f), medium, StrokeCap.Round)
            }
            CreativeMetaphor.LIFE_ORBIT -> {
                val center = Offset(w * .70f, h * .50f)
                drawCircle(soft, min(w, h) * .29f, center, style = Stroke(thin))
                drawCircle(tint.copy(alpha = .35f), min(w, h) * .19f, center, style = Stroke(thin))
                drawCircle(bright, 8.dp.toPx(), center)
                drawCircle(bright, 4.dp.toPx(), Offset(w * .88f, h * .34f))
                drawCircle(tint.copy(alpha = .62f), 3.dp.toPx(), Offset(w * .53f, h * .68f))
            }
            CreativeMetaphor.ANALYTICS_RADAR -> {
                val center = Offset(w * .70f, h * .52f)
                repeat(3) { i -> drawCircle(tint.copy(alpha = .18f + i * .08f), (12 + i * 10).dp.toPx(), center, style = Stroke(thin)) }
                repeat(6) { i ->
                    val angle = Math.toRadians((i * 60.0) - 90.0)
                    val end = Offset(center.x + kotlin.math.cos(angle).toFloat() * 32.dp.toPx(), center.y + kotlin.math.sin(angle).toFloat() * 32.dp.toPx())
                    drawLine(tint.copy(alpha = .25f), center, end, thin)
                }
                drawCircle(bright, 4.dp.toPx(), Offset(w * .78f, h * .34f))
                drawCircle(bright, 3.dp.toPx(), Offset(w * .59f, h * .58f))
            }
        }
    }
}
