package com.budgetflow.app.domain

import com.budgetflow.app.data.Goal
import com.budgetflow.app.data.SavingFrequency
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/** Où en est un objectif d'épargne et combien mettre de côté à chaque période. */
data class SavingPlan(
    val savedCents: Long,
    val targetCents: Long,
    val remainingCents: Long,
    /** 0 → 1 (plafonné à 1 une fois l'objectif atteint). */
    val progress: Float,
    /** Nombre de versements encore possibles avant l'échéance (0 si l'échéance est passée). */
    val periodsLeft: Int,
    /** Montant à mettre de côté à chaque période pour finir à temps. */
    val perPeriodCents: Long,
    val reached: Boolean,
    val overdue: Boolean,
    /** Positif : en avance sur le rythme prévu ; négatif : en retard. */
    val aheadCents: Long,
)

/** Un objectif accompagné de son plan d'épargne calculé. */
data class GoalItem(val goal: Goal, val plan: SavingPlan)

object Savings {

    /**
     * Nombre de versements possibles entre aujourd'hui (inclus) et l'échéance (exclue),
     * un versement par période : du 1er décembre au 1er décembre suivant = 12 mois.
     */
    fun periodsLeft(today: LocalDate, deadline: LocalDate, frequency: SavingFrequency): Int {
        if (!deadline.isAfter(today)) return 0
        val unit = when (frequency) {
            SavingFrequency.DAILY -> ChronoUnit.DAYS
            SavingFrequency.WEEKLY -> ChronoUnit.WEEKS
            SavingFrequency.MONTHLY -> ChronoUnit.MONTHS
        }
        val n = unit.between(today, deadline)
        return (if (today.plus(n, unit).isBefore(deadline)) n + 1 else n).toInt().coerceAtLeast(1)
    }

    fun plan(goal: Goal, savedCents: Long, today: LocalDate = LocalDate.now()): SavingPlan {
        val target = goal.targetCents.coerceAtLeast(1)
        val saved = savedCents.coerceAtLeast(0)
        val remaining = (target - saved).coerceAtLeast(0)
        val periods = periodsLeft(today, goal.deadline, goal.frequency)
        val perPeriod = when {
            remaining == 0L -> 0L
            periods == 0 -> remaining
            else -> (remaining + periods - 1) / periods // arrondi au centime supérieur
        }

        // Rythme prévu : progression linéaire entre la création de l'objectif et l'échéance
        val start = Instant.ofEpochMilli(goal.createdAt).atZone(ZoneId.systemDefault()).toLocalDate()
        val total = ChronoUnit.DAYS.between(start, goal.deadline).coerceAtLeast(1)
        val elapsed = ChronoUnit.DAYS.between(start, today).coerceIn(0, total)
        val expected = target * elapsed / total

        return SavingPlan(
            savedCents = saved,
            targetCents = target,
            remainingCents = remaining,
            progress = (saved.toFloat() / target).coerceIn(0f, 1f),
            periodsLeft = periods,
            perPeriodCents = perPeriod,
            reached = remaining == 0L,
            overdue = periods == 0 && remaining > 0,
            aheadCents = saved - expected,
        )
    }
}
