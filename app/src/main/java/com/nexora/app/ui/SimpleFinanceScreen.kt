package com.nexora.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ReceiptLong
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
import com.nexora.app.design.FinanceBankCard
import com.nexora.app.design.GlassCard
import com.nexora.app.design.LocalNexoraColors
import com.nexora.app.design.NexoraTextField
import com.nexora.app.design.SectionHeader
import com.nexora.app.domain.Analytics
import kotlinx.coroutines.launch

@Composable
fun SimpleFinanceScreen(
    container: AppContainer,
    settings: AppSettings,
    onBack: () -> Unit,
) {
    val colors = LocalNexoraColors.current
    val persian = settings.persian
    val scope = rememberCoroutineScope()
    val transactions by container.transactionDao
        .observeAll()
        .collectAsStateWithLifecycle(emptyList())
    var editorType by remember { mutableStateOf<String?>(null) }

    val now = Dates.now()
    val monthStart = Dates.startOfMonth(now)
    val summary = remember(transactions, monthStart, settings.currency) {
        Analytics.financeSummary(
            transactions,
            monthStart,
            Dates.addMonths(monthStart, 1) - 1,
            settings.currency,
        )
    }
    val recent = remember(transactions, settings.currency) {
        transactions
            .filter { it.currency == settings.currency }
            .sortedByDescending { it.date }
            .take(8)
    }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        PageHeader(
            if (persian) "پول من" else "My money",
            if (persian) "درآمد و خرج، ساده و روشن" else "Income and spending, kept simple",
            onBack,
        ) {
            CircleIconButton(
                icon = Icons.Outlined.Add,
                onClick = { editorType = FinanceType.EXPENSE.name },
                size = 42.dp,
                tint = colors.primary,
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PageBottomPadding,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item("bank-card") {
                FinanceBankCard(
                    balance = Fmt.money(summary.balance, settings.currency, persian),
                    income = Fmt.money(summary.income, settings.currency, persian),
                    expense = Fmt.money(summary.expense, settings.currency, persian),
                    persian = persian,
                )
            }

            item("quick") {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    glow = colors.primary,
                ) {
                    Text(
                        text = if (persian) "ثبت سریع" else "Quick add",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GlassCard(
                            modifier = Modifier.weight(1f),
                            padding = 14.dp,
                            glow = colors.success,
                            onClick = { editorType = FinanceType.INCOME.name },
                        ) {
                            Text(
                                text = if (persian) "+ درآمد" else "+ Income",
                                color = colors.success,
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
                        GlassCard(
                            modifier = Modifier.weight(1f),
                            padding = 14.dp,
                            glow = colors.danger,
                            onClick = { editorType = FinanceType.EXPENSE.name },
                        ) {
                            Text(
                                text = if (persian) "− خرج" else "− Expense",
                                color = colors.danger,
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
                    }
                }
            }

            item("hint") {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    glow = colors.info,
                ) {
                    Text(
                        text = if (persian) {
                            "می‌توانی به دستیار هم بگویی: «۵۰ هزار تومان خرج غذا کردم»."
                        } else {
                            "You can also tell the assistant: “I spent 50 on food.”"
                        },
                        color = colors.textSecondary,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            item("recent-title") {
                SectionHeader(if (persian) "آخرین فعالیت‌ها" else "Recent activity")
            }

            if (recent.isEmpty()) {
                item("recent-empty") {
                    EmptyCard(
                        icon = Icons.Outlined.ReceiptLong,
                        title = if (persian) "هنوز چیزی ثبت نشده" else "Nothing recorded yet",
                        message = if (persian) {
                            "اولین درآمد یا خرج را با دکمه‌های بالا ثبت کن."
                        } else {
                            "Add your first income or expense with the buttons above."
                        },
                        actionLabel = if (persian) "ثبت خرج" else "Add expense",
                        onAction = { editorType = FinanceType.EXPENSE.name },
                    )
                }
            } else {
                items(
                    items = recent,
                    key = { "simple-transaction-${it.id}" },
                ) { transaction ->
                    val income = transaction.type == FinanceType.INCOME.name
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        padding = 13.dp,
                        glow = if (income) colors.success else colors.danger,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = transaction.note.ifBlank {
                                        transaction.category.ifBlank {
                                            if (income) {
                                                if (persian) "درآمد" else "Income"
                                            } else {
                                                if (persian) "خرج" else "Expense"
                                            }
                                        }
                                    },
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                )
                                Text(
                                    text = Fmt.date(transaction.date, persian, false),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textMuted,
                                )
                            }
                            Text(
                                text = (if (income) "+ " else "− ") + Fmt.money(
                                    transaction.amount,
                                    transaction.currency,
                                    persian,
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (income) colors.success else colors.danger,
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
                            category = if (type == FinanceType.INCOME.name) {
                                if (persian) "درآمد" else "Income"
                            } else {
                                if (persian) "متفرقه" else "General"
                            },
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
    val persian = settings.persian
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    val parsed = amount.toDoubleOrNull()

    EditorSheet(
        title = if (income) {
            if (persian) "ثبت درآمد" else "Add income"
        } else {
            if (persian) "ثبت خرج" else "Add expense"
        },
        onDismiss = onDismiss,
    ) {
        NexoraTextField(
            value = amount,
            onValueChange = { value ->
                amount = value.filter { char -> char.isDigit() || char == '.' }.take(14)
            },
            label = if (persian) "مبلغ به تومان" else "Amount",
        )
        Spacer(Modifier.height(12.dp))
        NexoraTextField(
            value = note,
            onValueChange = { value -> note = value.take(100) },
            label = if (persian) "برای چه بود؟ (اختیاری)" else "What was it for? (optional)",
        )
        Spacer(Modifier.height(18.dp))
        FormActions(
            saveLabel = if (persian) "ثبت" else "Save",
            cancelLabel = if (persian) "لغو" else "Cancel",
            enabled = parsed != null && parsed > 0,
            onSave = {
                parsed?.takeIf { value -> value > 0 }?.let { value ->
                    onSave(value, note.trim())
                }
            },
            onCancel = onDismiss,
        )
    }
}
