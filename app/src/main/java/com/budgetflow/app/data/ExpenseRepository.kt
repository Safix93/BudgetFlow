package com.budgetflow.app.data

import com.budgetflow.app.notifications.BudgetAlertManager
import kotlinx.coroutines.flow.Flow
import java.time.YearMonth

class ExpenseRepository(
    private val dao: ExpenseDao,
    private val alerts: BudgetAlertManager,
) {
    val expenses: Flow<List<Expense>> = dao.observeAll()

    suspend fun getById(id: Long) = dao.getById(id)
    suspend fun getAll() = dao.getAll()

    suspend fun add(expense: Expense) {
        dao.insert(expense)
        checkAlerts(YearMonth.from(expense.date))
    }

    suspend fun update(expense: Expense) {
        dao.update(expense)
        checkAlerts(YearMonth.from(expense.date))
    }

    suspend fun delete(expense: Expense) = dao.delete(expense)

    suspend fun restore(expense: Expense) = dao.insert(expense)

    /** À appeler quand le budget change : le palier d'alerte peut avoir été franchi. */
    suspend fun recheckCurrentMonth() = checkAlerts(YearMonth.now())

    private suspend fun checkAlerts(month: YearMonth) {
        if (month != YearMonth.now()) return
        val spent = dao.sumBetween(month.atDay(1), month.atEndOfMonth())
        alerts.onMonthlyTotalChanged(month, spent)
    }
}
