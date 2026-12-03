package com.nexora.app.data.repo

import com.nexora.app.data.db.BudgetDao
import com.nexora.app.data.db.BudgetEntity
import com.nexora.app.data.db.DebtDao
import com.nexora.app.data.db.DebtEntity
import com.nexora.app.data.db.SavingsGoalDao
import com.nexora.app.data.db.SavingsGoalEntity
import com.nexora.app.data.db.TransactionDao
import com.nexora.app.data.db.TransactionEntity
import kotlinx.coroutines.flow.Flow

class FinanceRepository(
    private val transactionDao: TransactionDao,
    private val budgetDao: BudgetDao,
    private val savingsDao: SavingsGoalDao,
    private val debtDao: DebtDao,
) {
    val transactions: Flow<List<TransactionEntity>> = transactionDao.observeAll()
    val budgets: Flow<List<BudgetEntity>> = budgetDao.observeAll()
    val savings: Flow<List<SavingsGoalEntity>> = savingsDao.observeAll()
    val debts: Flow<List<DebtEntity>> = debtDao.observeAll()

    suspend fun saveTransaction(transaction: TransactionEntity): Long {
        require(transaction.amount > 0)
        require(transaction.category.isNotBlank())
        return if (transaction.id == 0L) {
            transactionDao.insert(transaction)
        } else {
            transactionDao.update(transaction)
            transaction.id
        }
    }

    suspend fun deleteTransaction(id: Long) = transactionDao.deleteById(id)

    suspend fun saveBudget(budget: BudgetEntity): Long {
        require(budget.limitAmount > 0)
        return if (budget.id == 0L) budgetDao.insert(budget) else {
            budgetDao.update(budget)
            budget.id
        }
    }

    suspend fun deleteBudget(id: Long) = budgetDao.deleteById(id)

    suspend fun saveSavingsGoal(goal: SavingsGoalEntity): Long {
        require(goal.targetAmount > 0)
        return if (goal.id == 0L) savingsDao.insert(goal) else {
            savingsDao.update(goal)
            goal.id
        }
    }

    suspend fun addToSavings(goal: SavingsGoalEntity, amount: Double) {
        val updated = goal.copy(
            currentAmount = (goal.currentAmount + amount).coerceAtLeast(0.0),
            completed = goal.currentAmount + amount >= goal.targetAmount
        )
        savingsDao.update(updated)
    }

    suspend fun deleteSavingsGoal(id: Long) = savingsDao.deleteById(id)

    suspend fun saveDebt(debt: DebtEntity): Long {
        require(debt.amount > 0)
        return if (debt.id == 0L) debtDao.insert(debt) else {
            debtDao.update(debt)
            debt.id
        }
    }

    suspend fun settleDebt(debt: DebtEntity) {
        debtDao.update(debt.copy(settled = !debt.settled))
    }

    suspend fun deleteDebt(id: Long) = debtDao.deleteById(id)
}
