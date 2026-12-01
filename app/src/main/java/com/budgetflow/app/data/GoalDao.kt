package com.budgetflow.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
abstract class GoalDao {
    @Query(
        """SELECT goals.*, COALESCE((SELECT SUM(m.amount_cents) FROM goal_movements m WHERE m.goal_id = goals.id), 0) AS saved_cents
           FROM goals ORDER BY deadline ASC, id ASC"""
    )
    abstract fun observeGoals(): Flow<List<GoalWithProgress>>

    @Query(
        """SELECT goals.*, COALESCE((SELECT SUM(m.amount_cents) FROM goal_movements m WHERE m.goal_id = goals.id), 0) AS saved_cents
           FROM goals WHERE id = :id"""
    )
    abstract fun observeGoal(id: Long): Flow<GoalWithProgress?>

    @Query("SELECT * FROM goals WHERE id = :id")
    abstract suspend fun getGoal(id: Long): Goal?

    @Query("SELECT * FROM goal_movements WHERE goal_id = :goalId ORDER BY date DESC, created_at DESC")
    abstract fun observeMovements(goalId: Long): Flow<List<GoalMovement>>

    @Insert
    abstract suspend fun insertGoal(goal: Goal): Long

    @Update
    abstract suspend fun updateGoal(goal: Goal)

    @Insert
    abstract suspend fun insertMovement(movement: GoalMovement): Long

    @Delete
    abstract suspend fun deleteMovement(movement: GoalMovement)

    @Query("DELETE FROM goal_movements WHERE goal_id = :goalId")
    protected abstract suspend fun deleteMovementsOf(goalId: Long)

    @Query("DELETE FROM goals WHERE id = :goalId")
    protected abstract suspend fun deleteGoalRow(goalId: Long)

    /** Supprime l'objectif et tout son historique. */
    @Transaction
    open suspend fun deleteGoal(goalId: Long) {
        deleteMovementsOf(goalId)
        deleteGoalRow(goalId)
    }
}
