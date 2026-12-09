package com.nexora.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.TrendingDown
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.app.core.Dates
import com.nexora.app.core.Fmt
import com.nexora.app.data.db.FinanceType
import com.nexora.app.data.db.TransactionEntity
import com.nexora.app.data.prefs.AppSettings
import com.nexora.app.design.CircleIconButton
import com.nexora.app.design.EmptyCard
import com.nexora.app.design.GlassCard
import com.nexora.app.design.LocalNexoraColors
import com.nexora.app.design.NexoraTextField
import com.nexora.app.design.PremiumHeroCard
import com.nexora.app.design.PremiumMetric
import com.nexora.app.design.SectionHeader
import com.nexora.app.domain.Analytics
import kotlinx.coroutines.launch

@Composable
fun SimpleFinanceScreen(container: AppContainer, settings: AppSettings, onBack: () -> Unit) {
    val c = LocalNexoraColors.current
    val fa = settings.persian
    val scope = rememberCoroutineScope()
    val transactions by container.transactionDao.observeAll().collectAsStateWithLifecycle(emptyList())
    var editorType by remember { mutableStateOf<String?>(null) }
    val now = Dates.now()
    val monthStart = Dates.startOfMonth(now)
    val summary = remember(transactions, monthStart, settings.currency) {
        Analytics.financeSummary(transactions, monthStart, Dates.addMonths(monthStart, 1) - 1, settings.currency)
    }
    val recent = remember(transactions, settings.currency) {
        transactions.filter { it.currency == settings.currency }.sortedByDescending { it.date }.take(8)
    }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        PageHeader(
            title = if (fa) "پول من" else "My money",
            subtitle = if (fa) "درآمد و خرج، ساده و روشن" else "Income and spending, kept simple",
            onBack = onBack,
        ) {
            CircleIconButton(Icons.Outlined.Add, { editorType = FinanceType.EXPENSE.name }, size = 42.dp, tint = c.primary)
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PageBottomPadding,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item("summary") {
                PremiumHeroCard(
                    eyebrow = if (fa) "مانده این ماه" else "This month balance",
                    value = Fmt.money(summary.balance, settings.currency, fa),
                    supporting = if (fa) "همه عددها به تومان هستند" else "A clear view of your money",
                    icon = if (summary.balance >= 0) Icons.Outlined.TrendingUp else Icons.Outlined.TrendingDown,
                    footer = {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PremiumMetric(if (fa) "درآمد" else "Income", Fmt.money(summary.income, settings.currency, fa), c.success, Modifier.weight(1f))
                            PremiumMetric(if (fa) "خرج" else "Spent", Fmt.money(summary.expense, settings.currency, fa), c.danger, Modifier.weight(1f))
                        }
                    },
                )
            }
            item("quick") {
                GlassCard(Modifier.fillMaxWidth(), glow = c.primary) {
                    Text(if (fa) "ثبت سریع" else "Quick add", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GlassCard(Modifier.weight(1f), padding = 14.dp, glow = c.success, onClick = { editorType = FinanceType.INCOME.name }) {
                            Text(if (fa) "+ درآمد" else "+ Income", color = c.success, style = MaterialTheme.typography.titleSmall)
                        }
                        GlassCard(Modifier.weight(1f), padding = 14.dp, glow = c.danger, onClick = { editorType = FinanceType.EXPENSE.name }) {
                            Text(if (fa) "− خرج" else "− Expense", color = c.danger, style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
            }
            item("hint") {
                GlassCard(Modifier.fillMaxWidth(), glow = c.info) {
                    Text(
                        if (fa) "می‌توانی به دستیار هم بگویی: «۵۰ هزار تومان خرج غذا کردم»." else "You can also tell the assistant: “I spent 50 on food.”",
                        color = c.textSecondary,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            item("recent-title") {
                SectionHeader(if (fa) "آخرین فعالیت‌ها" else "Recent activity")
            }
            if (recent.isEmpty()) {
                item("recent-empty") {
                    EmptyCard(
                        icon = Icons.Outlined.ReceiptLong,
                        title = if (fa) "هنوز چیزی ثبت نشده" else "Nothing recorded yet",
                        message = if (fa) "اولین درآمد یا خرج را با دکمه‌های بالا ثبت کن." else "Add your first income or expense with the buttons above.",
                        actionLabel = if (fa) "ثبت خرج" else "Add expense",
                        onAction = { editorType = FinanceType.EXPENSE.name },
                    )
                }
            } else {
                items(recent, key = { "simple-transaction-${it.id}" }) { transaction ->
                    val income = transaction.type == FinanceType.INCOME.name
                    GlassCard(Modifier.fillMaxWidth(), padding = 13.dp, glow = if (income) c.success else c.danger) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    transaction.note.ifBlank { transaction.category.ifBlank { if (income) { if (fa) "درآمد" else "Income" } else { if (fa) "خرج" else "Expense" } } },
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = c.textPrimary,
                                    maxLines = 1,
                                )
                                Text(Fmt.date(transaction.date, fa, includeYear = false), style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                            }
                            Text(
                                (if (income) "+ " else "− ") + Fmt.money(transaction.amount, transaction.currency, fa),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (income) c.success else c.danger,
                            )
                        }
                    }
                }
            }
        }
    }

    editorType?.let { type ->
        SimpleMoneyEditor(
            income = type == FinanceType.INCOME.name,
            settings = settings,
            onDismiss = { editorType = null },
            onSave = { amount, note ->
                scope.launch {
                    container.finance.saveTransaction(
                        TransactionEntity(
                            type = type,
                            amount = amount,
                            currency = settings.currency,
                            category = if (type == FinanceType.INCOME.name) { if (fa) "درآمد" else "Income" } else { if (fa) "متفرقه" else "General" },
                            note = note,
                            date = System.currentTimeMillis(),
                        ),
                    )
                    editorType = null
                }
            },
        )
    }
}

@Composable
private fun SimpleMoneyEditor(
    income: Boolean,
    settings: AppSettings,
    onDismiss: () -> Unit,
    onSave: (Double, String) -> Unit,
) {
    val fa = settings.persian
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    val parsed = amount.toDoubleOrNull()
    EditorSheet(if (income) { if (fa) "ثبت درآمد" else "Add income" } else { if (fa) "ثبت خرج" else "Add expense" }, onDismiss) {
        NexoraTextField(amount, { amount = it.filter { ch -> ch.isDigit() || ch == '.' }.take(14) }, if (fa) "مبلغ به تومان" else "Amount")
        Spacer(Modifier.height(12.dp))
        NexoraTextField(note, { note = it.take(100) }, if (fa) "برای چه بود؟ (اختیاری)" else "What was it for? (optional)")
        Spacer(Modifier.height(18.dp))
        FormActions(
            saveLabel = if (fa) "ثبت" else "Save",
            cancelLabel = if (fa) "لغو" else "Cancel",
            enabled = parsed != null && parsed > 0,
            onSave = { parsed?.takeIf { it > 0 }?.let { onSave(it, note.trim()) } },
            onCancel = onDismiss,
        )
    }
}
