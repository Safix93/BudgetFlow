package com.budgetflow.app.ui

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import com.budgetflow.app.BudgetFlowApp
import com.budgetflow.app.data.Expense
import com.budgetflow.app.data.Goal
import com.budgetflow.app.data.GoalMovement
import com.budgetflow.app.data.Settings
import com.budgetflow.app.data.ThemeMode
import com.budgetflow.app.domain.Analytics
import com.budgetflow.app.domain.GoalItem
import com.budgetflow.app.domain.Savings
import com.budgetflow.app.domain.MonthSummary
import com.budgetflow.app.domain.Insights
import com.budgetflow.app.domain.StatsData
import com.budgetflow.app.export.ExportFormat
import com.budgetflow.app.export.Exporter
import com.budgetflow.app.i18n.AppLanguage
import com.budgetflow.app.i18n.I18n
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.Normalizer
import java.time.YearMonth

class MainViewModel(private val app: BudgetFlowApp) : ViewModel() {
    private val repo = app.expenses
    private val settingsRepo = app.settings

    val settings: StateFlow<Settings?> = settingsRepo.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val expenses: StateFlow<List<Expense>> = repo.expenses
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // ---------- Accueil ----------
    val summary: StateFlow<MonthSummary> = combine(expenses, settingsRepo.settings) { list, s ->
        Analytics.summary(list, s.monthlyBudgetCents)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MonthSummary(YearMonth.now(), 0, 0, 0))

    // ---------- Historique + recherche instantanée ----------
    val query = MutableStateFlow("")

    val filtered: StateFlow<List<Expense>> = combine(expenses, query) { list, q ->
        if (q.isBlank()) list
        else {
            val needle = q.normalized()
            list.filter {
                it.description.normalized().contains(needle) ||
                    it.category.label.normalized().contains(needle)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // ---------- Statistiques ----------
    val stats: StateFlow<StatsData?> = expenses.map { Analytics.stats(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // Recalculé aussi au changement de langue (les conseils sont du texte)
    val insights: StateFlow<Insights?> = combine(expenses, settingsRepo.settings, I18n.langFlow) { list, s, _ ->
        Analytics.insights(list, s.monthlyBudgetCents)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // ---------- Objectifs d'épargne ----------
    private val goalRepo = app.goals

    val goals: StateFlow<List<GoalItem>?> = goalRepo.goals
        .map { list -> list.map { GoalItem(it.goal, Savings.plan(it.goal, it.savedCents)) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun goal(id: Long): Flow<GoalItem?> =
        goalRepo.goal(id).map { it?.let { g -> GoalItem(g.goal, Savings.plan(g.goal, g.savedCents)) } }

    fun movements(goalId: Long): Flow<List<GoalMovement>> = goalRepo.movements(goalId)

    suspend fun loadGoal(id: Long): Goal? = goalRepo.getGoal(id)

    fun saveGoal(goal: Goal, alreadySavedCents: Long) = viewModelScope.launch {
        if (goal.id == 0L) goalRepo.create(goal, alreadySavedCents) else goalRepo.update(goal)
    }

    fun deleteGoal(id: Long) = viewModelScope.launch { goalRepo.delete(id) }

    /** + (montant positif) ou − (montant négatif). */
    fun moveMoney(goalId: Long, amountCents: Long) = viewModelScope.launch { goalRepo.move(goalId, amountCents) }

    fun deleteMovement(movement: GoalMovement) = viewModelScope.launch { goalRepo.deleteMovement(movement) }

    // ---------- Actions ----------
    suspend fun load(id: Long): Expense? = repo.getById(id)

    fun save(expense: Expense) = viewModelScope.launch {
        if (expense.id == 0L) repo.add(expense) else repo.update(expense)
    }

    fun delete(expense: Expense) = viewModelScope.launch { repo.delete(expense) }
    fun undoDelete(expense: Expense) = viewModelScope.launch { repo.restore(expense) }

    fun setBudget(cents: Long) = viewModelScope.launch {
        settingsRepo.setBudget(cents)
        repo.recheckCurrentMonth()
    }
    fun setTheme(mode: ThemeMode) = viewModelScope.launch { settingsRepo.setTheme(mode) }
    fun setNotifications(enabled: Boolean) = viewModelScope.launch { settingsRepo.setNotifications(enabled) }
    fun setLanguage(language: AppLanguage) = viewModelScope.launch { settingsRepo.setLanguage(language) }

    fun export(format: ExportFormat, onReady: (Intent) -> Unit) = viewModelScope.launch {
        val intent = withContext(Dispatchers.IO) { Exporter.export(app, repo.getAll(), format) }
        onReady(intent)
    }

    private fun String.normalized(): String =
        Normalizer.normalize(lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { MainViewModel(this[APPLICATION_KEY] as BudgetFlowApp) }
        }
    }
}
