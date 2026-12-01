package com.budgetflow.app

import android.app.Application
import com.budgetflow.app.data.AppDatabase
import com.budgetflow.app.data.ExpenseRepository
import com.budgetflow.app.data.GoalRepository
import com.budgetflow.app.data.SettingsRepository
import com.budgetflow.app.notifications.BudgetAlertManager

/** Conteneur de dépendances minimal (pas besoin de Hilt pour une app de cette taille). */
class BudgetFlowApp : Application() {
    lateinit var settings: SettingsRepository; private set
    lateinit var expenses: ExpenseRepository; private set
    lateinit var goals: GoalRepository; private set

    override fun onCreate() {
        super.onCreate()
        settings = SettingsRepository(this)
        val alerts = BudgetAlertManager(this, settings).also { it.createChannel() }
        val db = AppDatabase.create(this)
        expenses = ExpenseRepository(db.expenseDao(), alerts)
        goals = GoalRepository(db.goalDao())
    }
}
