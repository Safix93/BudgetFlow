package com.budgetflow.app.data

import java.time.LocalDate

class GoalRepository(private val dao: GoalDao) {
    val goals = dao.observeGoals()

    fun goal(id: Long) = dao.observeGoal(id)
    fun movements(goalId: Long) = dao.observeMovements(goalId)
    suspend fun getGoal(id: Long) = dao.getGoal(id)

    /** Crée l'objectif ; [alreadySavedCents] > 0 enregistre un premier versement. */
    suspend fun create(goal: Goal, alreadySavedCents: Long): Long {
        val id = dao.insertGoal(goal)
        if (alreadySavedCents > 0) dao.insertMovement(GoalMovement(goalId = id, amountCents = alreadySavedCents, date = LocalDate.now()))
        return id
    }

    suspend fun update(goal: Goal) = dao.updateGoal(goal)
    suspend fun delete(goalId: Long) = dao.deleteGoal(goalId)

    /** Montant positif = argent ajouté (+), négatif = argent retiré (−). */
    suspend fun move(goalId: Long, amountCents: Long) =
        dao.insertMovement(GoalMovement(goalId = goalId, amountCents = amountCents, date = LocalDate.now()))

    suspend fun deleteMovement(movement: GoalMovement) = dao.deleteMovement(movement)
}
