package com.nexora.app.domain

import com.nexora.app.core.Dates
import com.nexora.app.data.db.BudgetEntity
import com.nexora.app.data.db.DebtDirection
import com.nexora.app.data.db.DebtEntity
import com.nexora.app.data.db.FinanceType
import com.nexora.app.data.db.HabitEntity
import com.nexora.app.data.db.HabitLogEntity
import com.nexora.app.data.db.TaskEntity
import com.nexora.app.data.db.TransactionEntity
import java.time.LocalDate

data class TaskPeriodStats(
    val created: Int,
    val completed: Int,
    val overdue: Int,
    val completionRate: Float,
    val dailyCompleted: List<Int>,
)

data class FinanceSummary(
    val income: Double,
    val expense: Double,
    val balance: Double,
    val byCategory: Map<String, Double>,
    val transactionCount: Int,
)

data class BudgetProgress(
    val budget: BudgetEntity,
    val spent: Double,
) {
    val ratio: Float get() = if (budget.limitAmount <= 0) 0f else (spent / budget.limitAmount).toFloat()
    val remaining: Double get() = budget.limitAmount - spent
}

object Analytics {
    fun taskStats(tasks: List<TaskEntity>, from: Long, to: Long): TaskPeriodStats {
        val completedInRange = tasks.filter { it.completed && (it.completedAt ?: 0L) in from..to }
        val createdInRange = tasks.filter { it.createdAt in from..to }
        val openOverdue = tasks.count { !it.completed && it.dueAt != null && it.dueAt < System.currentTimeMillis() }
        val denominator = maxOf(createdInRange.size, completedInRange.size)
        val rate = if (denominator == 0) 0f else completedInRange.size.toFloat() / denominator
        val days = Dates.weekDays(Dates.startOfDay(from), 7)
        val daily = days.map { day ->
            completedInRange.count { Dates.isSameDay(it.completedAt ?: 0L, day) || (it.completedAt ?: 0L) in Dates.startOfDay(day)..Dates.endOfDay(day) }
        }
        return TaskPeriodStats(
            created = createdInRange.size,
            completed = completedInRange.size,
            overdue = openOverdue,
            completionRate = rate.coerceIn(0f, 1f),
            dailyCompleted = daily,
        )
    }

    fun financeSummary(transactions: List<TransactionEntity>, from: Long, to: Long, currency: String? = null): FinanceSummary {
        val inRange = transactions.filter {
            it.date in from..to && (currency == null || it.currency.equals(currency, true))
        }
        val income = inRange.filter { it.type == FinanceType.INCOME.name }.sumOf { it.amount }
        val expense = inRange.filter { it.type == FinanceType.EXPENSE.name }.sumOf { it.amount }
        val categories = inRange.filter { it.type == FinanceType.EXPENSE.name }
            .groupBy { it.category.ifBlank { "Other" } }
            .mapValues { entry -> entry.value.sumOf { it.amount } }
            .toList().sortedByDescending { it.second }.toMap()
        return FinanceSummary(
            income = income,
            expense = expense,
            balance = income - expense,
            byCategory = categories,
            transactionCount = inRange.size,
        )
    }

    fun budgetProgress(budgets: List<BudgetEntity>, transactions: List<TransactionEntity>, monthKey: String): List<BudgetProgress> =
        budgets.filter { it.month == monthKey }.map { budget ->
            val spent = transactions.filter {
                it.type == FinanceType.EXPENSE.name && Dates.monthKey(it.date) == monthKey &&
                    (budget.category.isBlank() || it.category.equals(budget.category, true))
            }.sumOf { it.amount }
            BudgetProgress(budget, spent)
        }

    fun habitConsistency(habits: List<HabitEntity>, logs: List<HabitLogEntity>): Float {
        if (habits.isEmpty()) return 0f
        val rates = habits.map { Habits.stats(it, logs).completionRate }
        return rates.average().toFloat().coerceIn(0f, 1f)
    }

    fun debtsBalance(debts: List<DebtEntity>): Pair<Double, Double> {
        val owedByMe = debts.filter { it.direction == DebtDirection.OWED_BY_ME.name && !it.settled }.sumOf { it.amount }
        val owedToMe = debts.filter { it.direction == DebtDirection.OWED_TO_ME.name && !it.settled }.sumOf { it.amount }
        return owedByMe to owedToMe
    }

    /** Average completion hour is a real productivity signal derived from completion timestamps. */
    fun averageCompletionHour(tasks: List<TaskEntity>): Float? {
        val hours = tasks.mapNotNull { it.completedAt }.map { millis ->
            Dates.toLocalDateTime(millis).hour.toFloat()
        }
        if (hours.isEmpty()) return null
        return hours.average().toFloat()
    }

    fun mostProductiveWeekday(tasks: List<TaskEntity>): Int? {
        val completed = tasks.filter { it.completed && it.completedAt != null }
        if (completed.isEmpty()) return null
        val counts = completed.groupingBy { Dates.toLocalDate(it.completedAt!!).dayOfWeek.value }.eachCount()
        return counts.maxByOrNull { it.value }?.key
    }

    fun last7DayLabels(persian: Boolean, formatter: (Long, Boolean) -> String): Pair<List<Long>, List<String>> {
        val today = Dates.todayStart()
        val days = (6 downTo 0).map { Dates.addDays(today, -it.toLong()) }
        return days to days.map { formatter(it, persian) }
    }

    fun weekOverWeekCompletionChange(tasks: List<TaskEntity>): Int? {
        val now = System.currentTimeMillis()
        val weekStart = Dates.todayStart() - 6L * 86_400_000
        val prevStart = weekStart - 7L * 86_400_000
        val thisWeek = tasks.count { it.completed && (it.completedAt ?: 0L) >= weekStart }
        val lastWeek = tasks.count { it.completed && (it.completedAt ?: 0L) in prevStart until weekStart }
        if (lastWeek == 0 && thisWeek == 0) return null
        if (lastWeek == 0) return 100
        return ((thisWeek - lastWeek) * 100.0 / lastWeek).toInt()
    }

    fun daysWithData(tasks: List<TaskEntity>, notes: Int, transactions: Int): Int {
        val days = HashSet<LocalDate>()
        tasks.forEach { days.add(Dates.toLocalDate(it.createdAt)) }
        transactions.takeIf { it > 0 }
        return days.size
    }
}
