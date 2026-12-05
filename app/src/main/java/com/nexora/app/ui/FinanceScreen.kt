package com.nexora.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.TrendingDown
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.app.core.Dates
import com.nexora.app.core.Fmt
import com.nexora.app.data.db.BudgetEntity
import com.nexora.app.data.db.DebtDirection
import com.nexora.app.data.db.DebtEntity
import com.nexora.app.data.db.FinanceType
import com.nexora.app.data.db.Recurrence
import com.nexora.app.data.db.SavingsGoalEntity
import com.nexora.app.data.db.TransactionEntity
import com.nexora.app.data.prefs.AppSettings
import com.nexora.app.design.BarChart
import com.nexora.app.design.BreakdownBar
import com.nexora.app.design.ChoiceChips
import com.nexora.app.design.CircleIconButton
import com.nexora.app.design.ConfirmDialog
import com.nexora.app.design.GlassCard
import com.nexora.app.design.IconAction
import com.nexora.app.design.LocalNexoraColors
import com.nexora.app.design.NexoraButton
import com.nexora.app.design.NexoraProgressBar
import com.nexora.app.design.NexoraTextField
import com.nexora.app.design.Pill
import com.nexora.app.design.SegmentedControl
import com.nexora.app.design.StatTile
import com.nexora.app.domain.Analytics
import com.nexora.app.domain.BudgetProgress
import com.nexora.app.i18n.LocalStrings
import kotlinx.coroutines.launch

private const val TAB_OVERVIEW = 0
private const val TAB_TRANSACTIONS = 1
private const val TAB_BUDGETS = 2
private const val TAB_SAVINGS = 3
private const val TAB_DEBTS = 4

@Composable
fun FinanceScreen(container: AppContainer, settings: AppSettings) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val persian = settings.persian
    val scope = rememberCoroutineScope()

    val transactions by container.transactionDao.observeAll().collectAsStateWithLifecycle(emptyList())
    val budgets by container.budgetDao.observeAll().collectAsStateWithLifecycle(emptyList())
    val savings by container.savingsGoalDao.observeAll().collectAsStateWithLifecycle(emptyList())
    val debts by container.debtDao.observeAll().collectAsStateWithLifecycle(emptyList())

    var tab by remember { mutableStateOf(TAB_OVERVIEW) }
    var transactionEditor by remember { mutableStateOf<TransactionEntity?>(null) }
    var showTransactionEditor by remember { mutableStateOf(false) }
    var budgetEditor by remember { mutableStateOf<BudgetEntity?>(null) }
    var showBudgetEditor by remember { mutableStateOf(false) }
    var savingsEditor by remember { mutableStateOf<SavingsGoalEntity?>(null) }
    var showSavingsEditor by remember { mutableStateOf(false) }
    var debtEditor by remember { mutableStateOf<DebtEntity?>(null) }
    var showDebtEditor by remember { mutableStateOf(false) }
    var fundTarget by remember { mutableStateOf<SavingsGoalEntity?>(null) }
    var deletingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var deletingBudget by remember { mutableStateOf<BudgetEntity?>(null) }
    var deletingSavings by remember { mutableStateOf<SavingsGoalEntity?>(null) }
    var deletingDebt by remember { mutableStateOf<DebtEntity?>(null) }

    val now = Dates.now()
    val monthStart = Dates.startOfMonth(now)
    val monthEnd = Dates.addMonths(monthStart, 1) - 1
    val monthKey = Dates.monthKey(now)
    val summary = Analytics.financeSummary(transactions, monthStart, monthEnd, settings.currency)
    val budgetProgress = Analytics.budgetProgress(budgets, transactions, monthKey)
    val (owedByMe, owedToMe) = Analytics.debtsBalance(debts)
    val tabs = listOf(s.overview, s.transactions, s.budgets, s.savings, s.debts)

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        PageHeader(s.finance, Fmt.monthYear(now, persian)) {
            CircleIconButton(Icons.Outlined.Add, {
                when (tab) {
                    TAB_BUDGETS -> { budgetEditor = null; showBudgetEditor = true }
                    TAB_SAVINGS -> { savingsEditor = null; showSavingsEditor = true }
                    TAB_DEBTS -> { debtEditor = null; showDebtEditor = true }
                    else -> { transactionEditor = null; showTransactionEditor = true }
                }
            }, size = 40.dp, tint = c.primary)
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            ChoiceChips(tabs, tab, { tab = it })
        }
        Spacer(Modifier.height(10.dp))

        when (tab) {
            TAB_OVERVIEW -> LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PageBottomPadding,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    GlassCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp), glow = c.success) {
                        Text(s.totalBalance, style = MaterialTheme.typography.labelMedium, color = c.textMuted)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            Fmt.money(summary.balance, settings.currency, persian),
                            style = MaterialTheme.typography.displayMedium,
                            color = if (summary.balance >= 0) c.textPrimary else c.danger
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatTile(
                                s.income,
                                Fmt.money(summary.income, settings.currency, persian),
                                Modifier.weight(1f),
                                Icons.Outlined.TrendingUp,
                                c.success
                            )
                            StatTile(
                                s.expense,
                                Fmt.money(summary.expense, settings.currency, persian),
                                Modifier.weight(1f),
                                Icons.Outlined.TrendingDown,
                                c.danger
                            )
                        }
                    }
                }
                item {
                    GlassCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                        Text(s.spendingByCategory, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                        Spacer(Modifier.height(10.dp))
                        if (summary.byCategory.isEmpty()) {
                            Text(s.noData, style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                        } else {
                            val palette = listOf(c.primary, c.secondary, c.success, c.warning, c.info, c.danger, c.glow)
                            BreakdownBar(summary.byCategory.entries.mapIndexed { index, entry ->
                                entry.value.toFloat() to palette[index % palette.size]
                            })
                            Spacer(Modifier.height(12.dp))
                            summary.byCategory.entries.take(6).forEachIndexed { index, entry ->
                                Row(
                                    Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(palette[index % palette.size])
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(entry.key, style = MaterialTheme.typography.bodySmall, color = c.textSecondary, modifier = Modifier.weight(1f))
                                    Text(
                                        Fmt.money(entry.value, settings.currency, persian),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = c.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
                item {
                    GlassCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                        Text(s.incomeVsExpense, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                        Spacer(Modifier.height(10.dp))
                        val months = (5 downTo 0).map { offset -> Dates.addMonths(monthStart, -offset.toLong()) }
                        val monthSummaries = months.map { start ->
                            Analytics.financeSummary(transactions, start, Dates.addMonths(start, 1) - 1, settings.currency)
                        }
                        BarChart(
                            values = monthSummaries.map { it.income.toFloat() },
                            labels = months.map { Fmt.monthYear(it, persian).take(4) },
                            height = 120.dp,
                            color = c.success
                        )
                        Spacer(Modifier.height(8.dp))
                        BarChart(
                            values = monthSummaries.map { it.expense.toFloat() },
                            labels = months.map { Fmt.monthYear(it, persian).take(4) },
                            height = 100.dp,
                            color = c.danger
                        )
                    }
                }
                if (budgetProgress.isNotEmpty()) {
                    item {
                        GlassCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                            Text(s.monthlyBudget, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                            Spacer(Modifier.height(8.dp))
                            budgetProgress.take(3).forEach { progress -> BudgetRow(progress, settings.currency, persian) }
                        }
                    }
                }
                item {
                    GlassCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatTile(s.owedByMe, Fmt.money(owedByMe, settings.currency, persian), Modifier.weight(1f), Icons.Outlined.Payments, c.danger)
                            StatTile(s.owedToMe, Fmt.money(owedToMe, settings.currency, persian), Modifier.weight(1f), Icons.Outlined.Payments, c.success)
                        }
                    }
                }
            }

            TAB_TRANSACTIONS -> {
                if (transactions.isEmpty()) {
                    Column(Modifier.padding(horizontal = 16.dp)) {
                        EmptyCard(Icons.Outlined.Receipt, s.noTransactions, s.noTransactionsDesc, s.addTransaction) {
                            transactionEditor = null; showTransactionEditor = true
                        }
                    }
                } else {
                    LazyColumn(
                        Modifier.fillMaxSize(),
                        contentPadding = PageBottomPadding,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(transactions, key = { it.id }) { transaction ->
                            val income = transaction.type == FinanceType.INCOME.name
                            GlassCard(
                                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                padding = 12.dp,
                                onClick = { transactionEditor = transaction; showTransactionEditor = true }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background((if (income) c.success else c.danger).copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            if (income) Icons.Outlined.TrendingUp else Icons.Outlined.TrendingDown,
                                            contentDescription = null,
                                            tint = if (income) c.success else c.danger,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(transaction.category.ifBlank { s.transactions }, style = MaterialTheme.typography.titleSmall, color = c.textPrimary, maxLines = 1)
                                        Text(
                                            "${Fmt.date(transaction.date, persian, false)}${if (transaction.note.isNotBlank()) " · ${transaction.note}" else ""}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = c.textMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        (if (income) "+" else "−") + Fmt.money(transaction.amount, transaction.currency, persian),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (income) c.success else c.danger
                                    )
                                    IconAction(Icons.Outlined.Delete, { deletingTransaction = transaction }, c.textMuted)
                                }
                            }
                        }
                    }
                }
            }

            TAB_BUDGETS -> {
                if (budgetProgress.isEmpty()) {
                    Column(Modifier.padding(horizontal = 16.dp)) {
                        EmptyCard(Icons.Outlined.AccountBalanceWallet, s.noBudgets, s.noBudgetsDesc, s.addBudget) {
                            budgetEditor = null; showBudgetEditor = true
                        }
                    }
                } else {
                    LazyColumn(
                        Modifier.fillMaxSize(),
                        contentPadding = PageBottomPadding,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(budgetProgress, key = { it.budget.id }) { progress ->
                            GlassCard(
                                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                padding = 13.dp,
                                onClick = { budgetEditor = progress.budget; showBudgetEditor = true }
                            ) {
                                BudgetRow(progress, settings.currency, persian)
                                Spacer(Modifier.height(4.dp))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    IconAction(Icons.Outlined.Delete, { deletingBudget = progress.budget }, c.textMuted)
                                }
                            }
                        }
                    }
                }
            }

            TAB_SAVINGS -> {
                if (savings.isEmpty()) {
                    Column(Modifier.padding(horizontal = 16.dp)) {
                        EmptyCard(Icons.Outlined.Savings, s.noSavings, s.noSavingsDesc, s.addSavingsGoal) {
                            savingsEditor = null; showSavingsEditor = true
                        }
                    }
                } else {
                    LazyColumn(
                        Modifier.fillMaxSize(),
                        contentPadding = PageBottomPadding,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(savings, key = { it.id }) { goal ->
                            val ratio = if (goal.targetAmount <= 0) 0f else (goal.currentAmount / goal.targetAmount).toFloat()
                            GlassCard(
                                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                glow = if (goal.completed) c.success else c.info
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(goal.name, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                                        Text(
                                            "${Fmt.money(goal.currentAmount, goal.currency, persian)} / ${Fmt.money(goal.targetAmount, goal.currency, persian)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = c.textMuted
                                        )
                                    }
                                    IconAction(Icons.Outlined.Delete, { deletingSavings = goal }, c.textMuted)
                                }
                                Spacer(Modifier.height(8.dp))
                                NexoraProgressBar(ratio, color = if (goal.completed) c.success else c.info)
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (!goal.completed) {
                                        Box(Modifier.weight(1f)) {
                                            NexoraButton(s.addFunds, { fundTarget = goal })
                                        }
                                    }
                                    Box(Modifier.weight(1f)) {
                                        com.nexora.app.design.GhostButton(s.edit, { savingsEditor = goal; showSavingsEditor = true })
                                    }
                                }
                            }
                        }
                    }
                }
            }

            TAB_DEBTS -> {
                if (debts.isEmpty()) {
                    Column(Modifier.padding(horizontal = 16.dp)) {
                        EmptyCard(Icons.Outlined.Payments, s.noDebts, s.noDebtsDesc, s.addDebt) {
                            debtEditor = null; showDebtEditor = true
                        }
                    }
                } else {
                    LazyColumn(
                        Modifier.fillMaxSize(),
                        contentPadding = PageBottomPadding,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(debts, key = { it.id }) { debt ->
                            val iOwe = debt.direction == DebtDirection.OWED_BY_ME.name
                            GlassCard(
                                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                glow = if (debt.settled) c.success else if (iOwe) c.danger else c.info,
                                padding = 12.dp,
                                onClick = { debtEditor = debt; showDebtEditor = true }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(debt.person, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                                        Text(
                                            if (iOwe) s.owedByMe else s.owedToMe,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = c.textMuted
                                        )
                                    }
                                    Text(
                                        Fmt.money(debt.amount, debt.currency, persian),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (debt.settled) c.textMuted else if (iOwe) c.danger else c.success
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    IconAction(Icons.Outlined.Delete, { deletingDebt = debt }, c.textMuted)
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Pill(if (debt.settled) s.settled else s.settle, if (debt.settled) c.success else c.warning)
                                    com.nexora.app.design.IconTextButton(
                                        icon = Icons.Outlined.Payments,
                                        text = if (debt.settled) s.markIncomplete else s.settle,
                                        onClick = { scope.launch { container.finance.settleDebt(debt) } },
                                        tint = c.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showTransactionEditor) {
        TransactionEditorSheet(transactionEditor, settings, { showTransactionEditor = false })
    }
    if (showBudgetEditor) {
        BudgetEditorSheet(budgetEditor, settings, monthKey, { showBudgetEditor = false })
    }
    if (showSavingsEditor) {
        SavingsEditorSheet(savingsEditor, settings, { showSavingsEditor = false })
    }
    if (showDebtEditor) {
        DebtEditorSheet(debtEditor, settings, { showDebtEditor = false })
    }
    fundTarget?.let { goal ->
        AddFundsDialog(goal, settings) { fundTarget = null }
    }

    deletingTransaction?.let { transaction ->
        ConfirmDialog(
            title = s.deleteTransaction,
            message = s.deleteTransactionMessage,
            confirmLabel = s.delete,
            dismissLabel = s.cancel,
            onConfirm = { scope.launch { container.finance.deleteTransaction(transaction.id) } },
            onDismiss = { deletingTransaction = null }
        )
    }
    deletingBudget?.let { budget ->
        ConfirmDialog(
            title = s.deleteBudget,
            message = s.deleteBudgetMessage,
            confirmLabel = s.delete,
            dismissLabel = s.cancel,
            onConfirm = { scope.launch { container.finance.deleteBudget(budget.id) } },
            onDismiss = { deletingBudget = null }
        )
    }
    deletingSavings?.let { goal ->
        ConfirmDialog(
            title = s.deleteSavings,
            message = s.deleteSavingsMessage,
            confirmLabel = s.delete,
            dismissLabel = s.cancel,
            onConfirm = { scope.launch { container.finance.deleteSavingsGoal(goal.id) } },
            onDismiss = { deletingSavings = null }
        )
    }
    deletingDebt?.let { debt ->
        ConfirmDialog(
            title = s.delete,
            message = debt.person,
            confirmLabel = s.delete,
            dismissLabel = s.cancel,
            onConfirm = { scope.launch { container.finance.deleteDebt(debt.id) } },
            onDismiss = { deletingDebt = null }
        )
    }
}

@Composable
private fun BudgetRow(progress: BudgetProgress, currency: String, persian: Boolean) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val ratio = progress.ratio
    val color = when {
        ratio >= 1f -> c.danger
        ratio >= 0.8f -> c.warning
        else -> c.success
    }
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                progress.budget.category.ifBlank { s.allCategories },
                style = MaterialTheme.typography.bodySmall,
                color = c.textPrimary
            )
            Text(
                "${Fmt.money(progress.spent, currency, persian)} / ${Fmt.money(progress.budget.limitAmount, currency, persian)}",
                style = MaterialTheme.typography.labelSmall,
                color = c.textMuted
            )
        }
        Spacer(Modifier.height(5.dp))
        NexoraProgressBar(ratio, color = color)
        if (ratio >= 0.8f) {
            Spacer(Modifier.height(3.dp))
            Text(
                if (ratio >= 1f) s.budgetExceeded else s.budgetNearLimit,
                style = MaterialTheme.typography.labelSmall,
                color = color
            )
        }
    }
}

@Composable
private fun TransactionEditorSheet(transaction: TransactionEntity?, settings: AppSettings, onDismiss: () -> Unit) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val scope = rememberCoroutineScope()
    val container = LocalAppContainer.current
    val persian = settings.persian

    var type by remember(transaction?.id) { mutableStateOf(transaction?.type ?: FinanceType.EXPENSE.name) }
    var amount by remember(transaction?.id) { mutableStateOf(transaction?.amount?.let { if (it == it.toLong().toDouble()) it.toLong().toString() else it.toString() } ?: "") }
    var category by remember(transaction?.id) { mutableStateOf(transaction?.category ?: "") }
    var note by remember(transaction?.id) { mutableStateOf(transaction?.note ?: "") }
    var date by remember(transaction?.id) { mutableStateOf(transaction?.date ?: Dates.now()) }
    var recurrence by remember(transaction?.id) { mutableStateOf(transaction?.recurrence ?: Recurrence.NONE.name) }
    var pickDate by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    val expenseCategories = if (persian) {
        listOf("خوراک", "حمل‌ونقل", "مسکن", "سلامت", "خرید", "قبض‌ها", "آموزش", "سرگرمی", "سایر")
    } else {
        listOf("Food", "Transport", "Housing", "Health", "Shopping", "Bills", "Education", "Entertainment", "Other")
    }
    val incomeCategories = if (persian) {
        listOf("حقوق", "پروژه آزاد", "هدیه", "سرمایه‌گذاری", "سایر")
    } else {
        listOf("Salary", "Freelance", "Gift", "Investment", "Other")
    }
    val categories = if (type == FinanceType.INCOME.name) incomeCategories else expenseCategories
    val recurrences = listOf(Recurrence.NONE.name, Recurrence.DAILY.name, Recurrence.WEEKLY.name, Recurrence.MONTHLY.name)

    EditorSheet(if (transaction == null) s.addTransaction else s.edit, onDismiss) {
        SegmentedControl(listOf(s.expense, s.income), if (type == FinanceType.EXPENSE.name) 0 else 1, {
            type = if (it == 0) FinanceType.EXPENSE.name else FinanceType.INCOME.name
        }, Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        NexoraTextField(amount, { amount = it }, "${s.amount} (${settings.currency})", keyboardType = KeyboardType.Decimal, isError = amount.toDoubleOrNull() == null)
        Spacer(Modifier.height(10.dp))
        ChoiceChips(categories, categories.indexOf(category).coerceAtLeast(0), { category = categories[it] })
        Spacer(Modifier.height(8.dp))
        NexoraTextField(category, { category = it }, s.category)
        Spacer(Modifier.height(10.dp))
        NexoraTextField(note, { note = it }, s.transactionNote)
        Spacer(Modifier.height(10.dp))
        GlassCard(Modifier.fillMaxWidth(), padding = 12.dp, onClick = { pickDate = true }) {
            Text(s.date, style = MaterialTheme.typography.labelSmall, color = c.textMuted)
            Spacer(Modifier.height(4.dp))
            Text(Fmt.date(date, persian), style = MaterialTheme.typography.bodyMedium, color = c.textPrimary)
        }
        Spacer(Modifier.height(12.dp))
        Text(s.repeat, style = MaterialTheme.typography.labelLarge, color = c.textMuted)
        Spacer(Modifier.height(8.dp))
        ChoiceChips(recurrences.map { recurrenceLabel(it, s) }, recurrences.indexOf(recurrence), { recurrence = recurrences[it] })
        Spacer(Modifier.height(18.dp))
        FormActions(
            saveLabel = s.save,
            cancelLabel = s.cancel,
            enabled = (amount.toDoubleOrNull() ?: 0.0) > 0 && category.isNotBlank(),
            onSave = {
                val base = transaction ?: TransactionEntity(
                    type = type,
                    amount = 0.0,
                    currency = settings.currency,
                    category = "",
                    date = date
                )
                scope.launch {
                    container.finance.saveTransaction(
                        base.copy(
                            type = type,
                            amount = amount.toDoubleOrNull() ?: 0.0,
                            currency = settings.currency,
                            category = category.trim(),
                            note = note.trim(),
                            date = date,
                            recurrence = recurrence,
                        )
                    )
                    onDismiss()
                }
            },
            onCancel = onDismiss
        )
        if (transaction != null) {
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.danger.copy(alpha = 0.12f))
                    .clickable { confirmDelete = true }
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Delete, contentDescription = null, tint = c.danger, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(s.delete, style = MaterialTheme.typography.labelLarge, color = c.danger)
            }
        }
    }

    if (pickDate) {
        DateTimePickerDialog(date, persian, includeTime = false, onDismiss = { pickDate = false }) {
            date = it; pickDate = false
        }
    }
    if (confirmDelete && transaction != null) {
        ConfirmDialog(
            title = s.deleteTransaction,
            message = s.deleteTransactionMessage,
            confirmLabel = s.delete,
            dismissLabel = s.cancel,
            onConfirm = {
                scope.launch { container.finance.deleteTransaction(transaction.id) }
                onDismiss()
            },
            onDismiss = { confirmDelete = false }
        )
    }
}

@Composable
private fun BudgetEditorSheet(budget: BudgetEntity?, settings: AppSettings, monthKey: String, onDismiss: () -> Unit) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val scope = rememberCoroutineScope()
    val container = LocalAppContainer.current
    val context = androidx.compose.ui.platform.LocalContext.current

    var category by remember(budget?.id) { mutableStateOf(budget?.category ?: "") }
    var limit by remember(budget?.id) { mutableStateOf(budget?.limitAmount?.toLong()?.toString() ?: "") }

    val persian = settings.persian
    val presets = if (persian) {
        listOf("", "خوراک", "حمل‌ونقل", "مسکن", "سلامت", "خرید", "قبض‌ها", "آموزش", "سرگرمی", "سایر")
    } else {
        listOf("", "Food", "Transport", "Housing", "Health", "Shopping", "Bills", "Education", "Entertainment", "Other")
    }

    EditorSheet(if (budget == null) s.addBudget else s.edit, onDismiss) {
        Text(s.categoryBudget, style = MaterialTheme.typography.labelLarge, color = c.textMuted)
        Spacer(Modifier.height(8.dp))
        ChoiceChips(presets.map { if (it.isBlank()) s.allCategories else it }, presets.indexOf(category).coerceAtLeast(0), { category = presets[it] })
        Spacer(Modifier.height(10.dp))
        NexoraTextField(category, { category = it }, s.category)
        Spacer(Modifier.height(10.dp))
        NexoraTextField(limit, { limit = it }, "${s.budgetLimit} (${settings.currency})", keyboardType = KeyboardType.Decimal)
        Spacer(Modifier.height(18.dp))
        FormActions(
            saveLabel = s.save,
            cancelLabel = s.cancel,
            enabled = (limit.toDoubleOrNull() ?: 0.0) > 0,
            onSave = {
                val base = budget ?: BudgetEntity(month = monthKey, limitAmount = 0.0, currency = settings.currency)
                scope.launch {
                    container.finance.saveBudget(
                        base.copy(
                            month = monthKey,
                            category = category.trim(),
                            limitAmount = limit.toDoubleOrNull() ?: 0.0,
                            currency = settings.currency,
                        )
                    )
                    toast(context, s.savedSuccessfully)
                    onDismiss()
                }
            },
            onCancel = onDismiss
        )
    }
}

@Composable
private fun SavingsEditorSheet(goal: SavingsGoalEntity?, settings: AppSettings, onDismiss: () -> Unit) {
    val s = LocalStrings.current
    val scope = rememberCoroutineScope()
    val container = LocalAppContainer.current
    val context = androidx.compose.ui.platform.LocalContext.current
    val persian = settings.persian

    var name by remember(goal?.id) { mutableStateOf(goal?.name ?: "") }
    var target by remember(goal?.id) { mutableStateOf(goal?.targetAmount?.toLong()?.toString() ?: "") }
    var current by remember(goal?.id) { mutableStateOf(goal?.currentAmount?.toLong()?.toString() ?: "0") }
    var targetDate by remember(goal?.id) { mutableStateOf(goal?.targetDate) }
    var pickDate by remember { mutableStateOf(false) }

    EditorSheet(if (goal == null) s.addSavingsGoal else s.edit, onDismiss) {
        NexoraTextField(name, { name = it }, s.title, isError = name.isBlank())
        Spacer(Modifier.height(10.dp))
        NexoraTextField(target, { target = it }, "${s.savingsTarget} (${settings.currency})", keyboardType = KeyboardType.Decimal)
        Spacer(Modifier.height(10.dp))
        NexoraTextField(current, { current = it }, "${s.savedAmount} (${settings.currency})", keyboardType = KeyboardType.Decimal)
        Spacer(Modifier.height(10.dp))
        GlassCard(Modifier.fillMaxWidth(), padding = 12.dp, onClick = { pickDate = true }) {
            Text(s.targetDate, style = MaterialTheme.typography.labelSmall, color = com.nexora.app.design.LocalNexoraColors.current.textMuted)
            Text(targetDate?.let { Fmt.date(it, persian) } ?: s.optional, style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(18.dp))
        FormActions(
            saveLabel = s.save,
            cancelLabel = s.cancel,
            enabled = name.isNotBlank() && (target.toDoubleOrNull() ?: 0.0) > 0,
            onSave = {
                val base = goal ?: SavingsGoalEntity(name = "", targetAmount = 0.0, currency = settings.currency)
                scope.launch {
                    container.finance.saveSavingsGoal(
                        base.copy(
                            name = name.trim(),
                            targetAmount = target.toDoubleOrNull() ?: 0.0,
                            currentAmount = current.toDoubleOrNull() ?: 0.0,
                            currency = settings.currency,
                            targetDate = targetDate,
                        )
                    )
                    toast(context, s.savedSuccessfully)
                    onDismiss()
                }
            },
            onCancel = onDismiss
        )
    }
    if (pickDate) {
        DateTimePickerDialog(targetDate ?: Dates.now(), persian, includeTime = false, onDismiss = { pickDate = false }) {
            targetDate = it; pickDate = false
        }
    }
}

@Composable
private fun DebtEditorSheet(debt: DebtEntity?, settings: AppSettings, onDismiss: () -> Unit) {
    val s = LocalStrings.current
    val scope = rememberCoroutineScope()
    val container = LocalAppContainer.current
    val context = androidx.compose.ui.platform.LocalContext.current

    var person by remember(debt?.id) { mutableStateOf(debt?.person ?: "") }
    var direction by remember(debt?.id) { mutableStateOf(debt?.direction ?: DebtDirection.OWED_BY_ME.name) }
    var amount by remember(debt?.id) { mutableStateOf(debt?.amount?.toLong()?.toString() ?: "") }
    var note by remember(debt?.id) { mutableStateOf(debt?.note ?: "") }

    EditorSheet(if (debt == null) s.addDebt else s.edit, onDismiss) {
        SegmentedControl(listOf(s.owedByMe, s.owedToMe), if (direction == DebtDirection.OWED_BY_ME.name) 0 else 1, {
            direction = if (it == 0) DebtDirection.OWED_BY_ME.name else DebtDirection.OWED_TO_ME.name
        }, Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        NexoraTextField(person, { person = it }, s.personName, isError = person.isBlank())
        Spacer(Modifier.height(10.dp))
        NexoraTextField(amount, { amount = it }, "${s.amount} (${settings.currency})", keyboardType = KeyboardType.Decimal)
        Spacer(Modifier.height(10.dp))
        NexoraTextField(note, { note = it }, s.transactionNote)
        Spacer(Modifier.height(18.dp))
        FormActions(
            saveLabel = s.save,
            cancelLabel = s.cancel,
            enabled = person.isNotBlank() && (amount.toDoubleOrNull() ?: 0.0) > 0,
            onSave = {
                val base = debt ?: DebtEntity(person = "", direction = direction, amount = 0.0, currency = settings.currency)
                scope.launch {
                    container.finance.saveDebt(
                        base.copy(
                            person = person.trim(),
                            direction = direction,
                            amount = amount.toDoubleOrNull() ?: 0.0,
                            currency = settings.currency,
                            note = note.trim(),
                        )
                    )
                    toast(context, s.savedSuccessfully)
                    onDismiss()
                }
            },
            onCancel = onDismiss
        )
    }
}

@Composable
private fun AddFundsDialog(goal: SavingsGoalEntity, settings: AppSettings, onDismiss: () -> Unit) {
    val s = LocalStrings.current
    val scope = rememberCoroutineScope()
    val container = LocalAppContainer.current
    var amount by remember { mutableStateOf("") }

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        androidx.compose.material3.Surface(
            shape = RoundedCornerShape(22.dp),
            color = LocalNexoraColors.current.surfaceHigh,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(18.dp)) {
                Text(goal.name, style = MaterialTheme.typography.titleMedium, color = LocalNexoraColors.current.textPrimary)
                Spacer(Modifier.height(12.dp))
                NexoraTextField(amount, { amount = it }, "${s.addFunds} (${settings.currency})", keyboardType = KeyboardType.Decimal)
                Spacer(Modifier.height(14.dp))
                FormActions(
                    saveLabel = s.save,
                    cancelLabel = s.cancel,
                    enabled = (amount.toDoubleOrNull() ?: 0.0) > 0,
                    onSave = {
                        scope.launch {
                            container.finance.addToSavings(goal, amount.toDoubleOrNull() ?: 0.0)
                            onDismiss()
                        }
                    },
                    onCancel = onDismiss
                )
            }
        }
    }
}
