package com.budgetflow.app

import com.budgetflow.app.data.Goal
import com.budgetflow.app.data.SavingFrequency
import com.budgetflow.app.domain.Savings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class SavingsTest {
    private val today = LocalDate.of(2026, 12, 1)
    private fun created(d: LocalDate) = d.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    private fun goal(target: Long, deadline: LocalDate, f: SavingFrequency, start: LocalDate = today) =
        Goal(name = "Voyage", emoji = "✈️", targetCents = target, deadline = deadline, frequency = f, createdAt = created(start))

    @Test fun periodsPerFrequency() {
        val oneYear = LocalDate.of(2027, 12, 1)
        assertEquals(12, Savings.periodsLeft(today, oneYear, SavingFrequency.MONTHLY))
        assertEquals(53, Savings.periodsLeft(today, oneYear, SavingFrequency.WEEKLY))
        assertEquals(365, Savings.periodsLeft(today, oneYear, SavingFrequency.DAILY))
        // Échéance en cours de mois : le mois entamé compte
        assertEquals(13, Savings.periodsLeft(today, LocalDate.of(2027, 12, 15), SavingFrequency.MONTHLY))
        assertEquals(0, Savings.periodsLeft(today, today, SavingFrequency.MONTHLY))
    }

    @Test fun monthlyAmountToSave() {
        // 1 200 € en 12 mois, rien d'épargné → 100 € / mois
        val p = Savings.plan(goal(120_000, LocalDate.of(2027, 12, 1), SavingFrequency.MONTHLY), 0, today)
        assertEquals(10_000L, p.perPeriodCents)
        assertEquals(0f, p.progress, 0.0001f)
    }

    @Test fun progressAndRemainingAfterDeposits() {
        val p = Savings.plan(goal(120_000, LocalDate.of(2027, 12, 1), SavingFrequency.MONTHLY), 30_000, today)
        assertEquals(0.25f, p.progress, 0.0001f)
        assertEquals(90_000L, p.remainingCents)
        assertEquals(7_500L, p.perPeriodCents) // 900 € / 12 mois
    }

    @Test fun roundsUpToTheCent() {
        // 100 € en 3 semaines → 33,34 € (et non 33,33 €, qui ne suffirait pas)
        val p = Savings.plan(goal(10_000, today.plusWeeks(3), SavingFrequency.WEEKLY), 0, today)
        assertEquals(3_334L, p.perPeriodCents)
    }

    @Test fun reachedGoal() {
        val p = Savings.plan(goal(50_000, LocalDate.of(2027, 6, 1), SavingFrequency.MONTHLY), 60_000, today)
        assertTrue(p.reached)
        assertEquals(1f, p.progress, 0.0001f)
        assertEquals(0L, p.perPeriodCents)
    }

    @Test fun overdueGoalAsksForTheRest() {
        val g = goal(50_000, LocalDate.of(2026, 11, 1), SavingFrequency.MONTHLY, start = LocalDate.of(2026, 1, 1))
        val p = Savings.plan(g, 20_000, today)
        assertTrue(p.overdue)
        assertEquals(30_000L, p.perPeriodCents)
    }

    @Test fun aheadOrBehindSchedule() {
        // Objectif créé il y a 6 mois sur 12 : on devrait être à 50 %
        val g = goal(120_000, LocalDate.of(2027, 6, 1), SavingFrequency.MONTHLY, start = LocalDate.of(2026, 6, 1))
        assertTrue(Savings.plan(g, 80_000, today).aheadCents > 0)
        assertFalse(Savings.plan(g, 20_000, today).aheadCents > 0)
    }
}
