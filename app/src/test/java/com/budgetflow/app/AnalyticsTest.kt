package com.budgetflow.app

import com.budgetflow.app.data.Category
import com.budgetflow.app.data.Expense
import com.budgetflow.app.domain.Analytics
import com.budgetflow.app.util.parseAmountToCents
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class AnalyticsTest {

    @Test fun parsesFrenchAndDotAmounts() {
        assertEquals(1250L, parseAmountToCents("12,50"))
        assertEquals(1250L, parseAmountToCents("12.5"))
        assertEquals(120000L, parseAmountToCents("1 200"))
        assertNull(parseAmountToCents("12,345"))
        assertNull(parseAmountToCents("abc"))
        assertNull(parseAmountToCents(""))
    }

    @Test fun summaryCountsOnlyCurrentMonth() {
        val today = LocalDate.now()
        val list = listOf(
            Expense(1, 1000, Category.FOOD, today, "a"),
            Expense(2, 2000, Category.TRANSPORT, today, "b"),
            Expense(3, 5000, Category.HOUSING, today.minusMonths(1), "c"),
        )
        val s = Analytics.summary(list, budget = 10_000)
        assertEquals(3000L, s.spentCents)
        assertEquals(2, s.transactionCount)
        assertEquals(7000L, s.remainingCents)
    }

    @Test fun forecastIsLinearWithoutHistory() {
        val day15 = LocalDate.of(2026, 4, 15) // avril = 30 jours
        val list = listOf(Expense(1, 15_000, Category.FOOD, day15, "x"))
        assertEquals(30_000L, Analytics.forecast(list, day15))
    }

    @Test fun forecastNeverBelowSpent() {
        val day = LocalDate.of(2026, 4, 28)
        val list = listOf(
            Expense(1, 90_000, Category.FOOD, day, "x"),
            Expense(2, 1_000, Category.FOOD, day.minusMonths(1), "y"),
        )
        assertTrue(Analytics.forecast(list, day) >= 90_000)
    }

    @Test fun evolutionPercent() {
        val today = LocalDate.now().withDayOfMonth(1)
        val list = listOf(
            Expense(1, 15_000, Category.FOOD, today, "now"),
            Expense(2, 10_000, Category.FOOD, today.minusMonths(1), "before"),
        )
        assertEquals(50.0, Analytics.stats(list).evolutionPercent!!, 0.001)
    }
}
