package com.nexora.app.ui

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.nexora.app.core.Dates
import com.nexora.app.core.Fmt
import com.nexora.app.data.db.Priority
import com.nexora.app.data.db.Recurrence
import com.nexora.app.data.db.TaskEntity
import com.nexora.app.design.CircleIconButton
import com.nexora.app.design.DateTimeSheetContent
import com.nexora.app.design.GhostButton
import com.nexora.app.design.GlassCard
import com.nexora.app.design.IconAction
import com.nexora.app.design.LocalNexoraColors
import com.nexora.app.design.LocalPageBack
import com.nexora.app.design.NexoraButton
import com.nexora.app.design.NexoraRadii
import com.nexora.app.design.NexoraSpacing
import com.nexora.app.design.Pill
import com.nexora.app.design.SheetHandle
import com.nexora.app.i18n.AppStrings
import com.nexora.app.i18n.LocalStrings

val PageBottomPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 118.dp)

fun toast(context: Context, message: String) {
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
}

@Composable
fun PageHeader(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    val c = LocalNexoraColors.current
    // Inner screens that do not pass onBack inherit the one AppNav provides for their destination.
    val effectiveBack = onBack ?: LocalPageBack.current
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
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
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Spacer(Modifier.height(3.dp))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        trailing()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorSheet(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = LocalNexoraColors.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = c.surface,
        contentColor = c.textPrimary,
        dragHandle = { SheetHandle() },
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = c.textPrimary)
            Spacer(Modifier.height(14.dp))
            content()
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
fun DateTimePickerDialog(
    initialMillis: Long?,
    persian: Boolean,
    includeTime: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = LocalNexoraColors.current.surfaceHigh,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(top = 10.dp)) {
                DateTimeSheetContent(
                    initialMillis = initialMillis,
                    persian = persian,
                    includeTime = includeTime,
                    onCancel = onDismiss,
                    onConfirm = onConfirm
                )
            }
        }
    }
}

@Composable
fun FormActions(
    saveLabel: String,
    cancelLabel: String,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    enabled: Boolean = true,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        GhostButton(cancelLabel, onCancel, Modifier.weight(1f))
        NexoraButton(saveLabel, onSave, Modifier.weight(1f), enabled = enabled)
    }
}

@Composable
fun EmptyCard(icon: ImageVector, title: String, message: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
    val c = LocalNexoraColors.current
    GlassCard(Modifier.fillMaxWidth(), padding = 0.dp, glow = c.secondary) {
        Box(Modifier.fillMaxWidth()) {
            Box(
                Modifier
                    .size(170.dp)
                    .align(Alignment.TopEnd)
                    .padding(top = 0.dp)
                    .background(Brush.radialGradient(listOf(c.primary.copy(alpha = .20f), Color.Transparent)), CircleShape)
            )
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = NexoraSpacing.lg, vertical = NexoraSpacing.xl),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(c.primary.copy(alpha = 0.30f), c.secondary.copy(alpha = .12f), Color.Transparent)))
                        .border(1.dp, c.glow.copy(alpha = .24f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = c.glow, modifier = Modifier.size(30.dp))
                }
                Spacer(Modifier.height(14.dp))
                Text(title, style = MaterialTheme.typography.titleMedium, color = c.textPrimary, textAlign = TextAlign.Center)
                Spacer(Modifier.height(6.dp))
                Text(
                    message,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = NexoraSpacing.sm),
                )
                if (actionLabel != null && onAction != null) {
                    Spacer(Modifier.height(16.dp))
                    GhostButton(actionLabel, onAction)
                }
            }
        }
    }
}

@Composable
fun ModuleCard(icon: ImageVector, title: String, subtitle: String, tint: Color, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = LocalNexoraColors.current
    GlassCard(modifier = modifier, padding = 12.dp, glow = tint, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(tint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = c.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
fun priorityLabel(priority: String, s: AppStrings = LocalStrings.current): String = when (priority) {
    Priority.LOW.name -> s.low
    Priority.HIGH.name -> s.high
    Priority.URGENT.name -> s.urgent
    else -> s.medium
}

@Composable
fun priorityColor(priority: String): Color {
    val c = LocalNexoraColors.current
    return when (priority) {
        Priority.LOW.name -> c.info
        Priority.HIGH.name -> c.warning
        Priority.URGENT.name -> c.danger
        else -> c.primary
    }
}

@Composable
fun recurrenceLabel(recurrence: String, s: AppStrings = LocalStrings.current): String = when (recurrence) {
    Recurrence.DAILY.name -> s.daily
    Recurrence.WEEKLY.name -> s.weekly
    Recurrence.MONTHLY.name -> s.monthly
    else -> s.repeatNone
}

/** Shared task row used by dashboard, tasks and project/goal detail screens. */
@Composable
fun TaskCard(
    task: TaskEntity,
    persian: Boolean,
    onToggle: () -> Unit,
    onClick: () -> Unit,
    onDelete: (() -> Unit)? = null,
    showDelete: Boolean = true,
) {
    val c = LocalNexoraColors.current
    val s = LocalStrings.current
    val overdue = !task.completed && task.dueAt != null && task.dueAt!! < Dates.now() && !Dates.isToday(task.dueAt!!)
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        glow = if (task.completed) c.success else if (overdue) c.danger else null,
        onClick = onClick,
        padding = 13.dp
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .clickable { onToggle() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (task.completed) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (task.completed) c.success else c.textMuted,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (task.completed) c.textMuted else c.textPrimary,
                    textDecoration = if (task.completed) TextDecoration.LineThrough else null,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(5.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (task.dueAt != null) {
                        Pill(
                            text = when {
                                Dates.isToday(task.dueAt!!) -> "${s.today} · ${Fmt.time(task.dueAt!!, persian)}"
                                else -> Fmt.date(task.dueAt!!, persian, includeYear = false)
                            },
                            color = if (overdue) c.danger else c.textMuted,
                            filled = false
                        )
                    }
                    Pill(priorityLabel(task.priority), priorityColor(task.priority))
                    if (task.checklist.isNotEmpty()) {
                        Pill("${task.checklist.count { it.done }}/${task.checklist.size}", c.info)
                    }
                }
            }
            if (showDelete && onDelete != null) {
                IconAction(Icons.Outlined.Delete, onDelete, c.textMuted)
            }
        }
    }
}

/** Small section header with an optional action. */
@Composable
fun SectionRow(title: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
    val c = LocalNexoraColors.current
    Row(
        Modifier.fillMaxWidth().padding(top = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = c.textPrimary, fontWeight = FontWeight.SemiBold)
        if (actionLabel != null && onAction != null) {
            Text(
                actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = c.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onAction() }
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun MetaRow(label: String, value: String, valueColor: Color = LocalNexoraColors.current.textPrimary) {
    val c = LocalNexoraColors.current
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = c.textMuted)
        Text(value, style = MaterialTheme.typography.bodySmall, color = valueColor, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun HairlineSpacer() {
    Spacer(Modifier.height(8.dp))
    Box(
        Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(LocalNexoraColors.current.border)
    )
    Spacer(Modifier.height(8.dp))
}

@Composable
fun FillScreen(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize()) { content() }
}
