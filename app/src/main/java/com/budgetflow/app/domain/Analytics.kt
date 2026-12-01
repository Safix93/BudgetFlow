package com.budgetflow.app.domain

import com.budgetflow.app.data.Category
import com.budgetflow.app.data.Expense
import com.budgetflow.app.i18n.I18n
import com.budgetflow.app.i18n.tr
import com.budgetflow.app.util.formatMoney
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToLong

data class MonthSummary(
    val month: YearMonth,
    val budgetCents: Long,
    val spentCents: Long,
    val transactionCount: Int,
) {
    val remainingCents get() = budgetCents - spentCents
    val progress: Float get() = if (budgetCents <= 0) 0f else (spentCents.toFloat() / budgetCents)
}

data class CategoryShare(val category: Category, val cents: Long, val share: Float)
data class MonthTotal(val month: YearMonth, val cents: Long)

data class StatsData(
    val byCategory: List<CategoryShare>,
    val lastMonths: List<MonthTotal>,
    val currentMonthCents: Long,
    val previousMonthCents: Long,
) {
    /** Évolution en % par rapport au mois précédent (null si pas de référence). */
    val evolutionPercent: Double?
        get() = if (previousMonthCents == 0L) null
        else (currentMonthCents - previousMonthCents) * 100.0 / previousMonthCents
}

enum class TipSeverity { INFO, WARNING, POSITIVE }
data class Tip(val emoji: String, val title: String, val text: String, val severity: TipSeverity)

data class Insights(
    /** null tant qu'il n'y a pas assez de recul (début de mois sans historique). */
    val forecastCents: Long?,
    val forecastVsBudget: Long?,
    val dailyAllowanceCents: Long,
    val topCategories: List<CategoryShare>,
    val busiestDay: String?,
    val weekendShare: Float,
    val averageTicketCents: Long,
    val tips: List<Tip>,
)

object Analytics {
    private val FR: Locale get() = I18n.locale

    fun inMonth(expenses: List<Expense>, month: YearMonth) =
        expenses.filter { YearMonth.from(it.date) == month }

    fun summary(expenses: List<Expense>, budget: Long, month: YearMonth = YearMonth.now()): MonthSummary {
        val list = inMonth(expenses, month)
        return MonthSummary(month, budget, list.sumOf { it.amountCents }, list.size)
    }

    fun byCategory(list: List<Expense>): List<CategoryShare> {
        val total = list.sumOf { it.amountCents }.coerceAtLeast(1)
        return list.groupBy { it.category }
            .map { (cat, items) ->
                val sum = items.sumOf { it.amountCents }
                CategoryShare(cat, sum, sum.toFloat() / total)
            }
            .sortedByDescending { it.cents }
    }

    fun stats(expenses: List<Expense>, month: YearMonth = YearMonth.now(), months: Int = 6): StatsData {
        val totals = (months - 1 downTo 0).map { offset ->
            val m = month.minusMonths(offset.toLong())
            MonthTotal(m, inMonth(expenses, m).sumOf { it.amountCents })
        }
        return StatsData(
            byCategory = byCategory(inMonth(expenses, month)),
            lastMonths = totals,
            currentMonthCents = totals.last().cents,
            previousMonthCents = totals[totals.size - 2].cents,
        )
    }

    /** Nombre minimal de jours du mois écoulés pour extrapoler sans historique. */
    const val MIN_DAYS_WITHOUT_HISTORY = 7

    /**
     * Catégories de charges fixes, payées une fois par mois (loyer…) : elles comptent
     * pour leur montant réel et ne sont jamais extrapolées au reste du mois.
     */
    private val FIXED = setOf(Category.HOUSING)

    private fun variableCents(list: List<Expense>) = list.filter { it.category !in FIXED }.sumOf { it.amountCents }

    /**
     * Prévision de fin de mois = déjà dépensé + rythme quotidien estimé × jours restants.
     *
     * - Les charges fixes (logement) ne sont pas extrapolées.
     * - Le rythme quotidien mélange le rythme du mois en cours et celui des 3 mois précédents ;
     *   le mois en cours ne compte pas les 3 premiers jours, puis pèse au plus 70 % (dès le 14e jour).
     * - Sans historique, il faut au moins [MIN_DAYS_WITHOUT_HISTORY] jours écoulés :
     *   avant, la fonction renvoie null (pas assez de recul pour une prévision fiable).
     */
    fun forecast(expenses: List<Expense>, today: LocalDate = LocalDate.now()): Long? {
        val month = YearMonth.from(today)
        val current = inMonth(expenses, month).filter { !it.date.isAfter(today) }
        val spent = current.sumOf { it.amountCents }
        val elapsed = today.dayOfMonth
        val remaining = month.lengthOfMonth() - elapsed
        val currentDaily = variableCents(current).toDouble() / elapsed

        val historyDaily = (1..3).mapNotNull { back ->
            val m = month.minusMonths(back.toLong())
            val list = inMonth(expenses, m)
            if (list.isEmpty()) null else variableCents(list).toDouble() / m.lengthOfMonth()
        }

        val daily = if (historyDaily.isNotEmpty()) {
            // Poids du mois en cours : 0 les 3 premiers jours, puis jusqu'à 70 % au 14e jour
            val w = 0.7 * ((elapsed - 3) / 11.0).coerceIn(0.0, 1.0)
            w * currentDaily + (1 - w) * historyDaily.average()
        } else {
            if (elapsed < MIN_DAYS_WITHOUT_HISTORY) return null
            currentDaily
        }
        return spent + (daily * remaining).roundToLong()
    }

    fun insights(expenses: List<Expense>, budget: Long, today: LocalDate = LocalDate.now()): Insights {
        val month = YearMonth.from(today)
        val current = inMonth(expenses, month)
        val previous = inMonth(expenses, month.minusMonths(1))
        val spent = current.sumOf { it.amountCents }
        val forecast = forecast(expenses, today)
        val daysLeft = (month.lengthOfMonth() - today.dayOfMonth + 1).coerceAtLeast(1)
        val allowance = ((budget - spent) / daysLeft).coerceAtLeast(0)

        // Habitudes sur les 90 derniers jours
        val recent = expenses.filter { !it.date.isBefore(today.minusDays(90)) && !it.date.isAfter(today) }
        val byDay = recent.groupBy { it.date.dayOfWeek }.mapValues { (_, v) -> v.sumOf { it.amountCents } }
        val busiest = byDay.maxByOrNull { it.value }?.key
            ?.getDisplayName(TextStyle.FULL, FR)
        val recentTotal = recent.sumOf { it.amountCents }
        val weekend = recent.filter { it.date.dayOfWeek == DayOfWeek.SATURDAY || it.date.dayOfWeek == DayOfWeek.SUNDAY }
            .sumOf { it.amountCents }
        val weekendShare = if (recentTotal == 0L) 0f else weekend.toFloat() / recentTotal
        val avgTicket = if (recent.isEmpty()) 0L else recentTotal / recent.size

        val top = byCategory(current)

        return Insights(
            forecastCents = forecast,
            forecastVsBudget = forecast?.let { it - budget },
            dailyAllowanceCents = allowance,
            topCategories = top.take(3),
            busiestDay = busiest,
            weekendShare = weekendShare,
            averageTicketCents = avgTicket,
            tips = tips(current, previous, top, spent, budget, forecast, allowance, weekendShare),
        )
    }

    private fun tips(
        current: List<Expense>,
        previous: List<Expense>,
        top: List<CategoryShare>,
        spent: Long,
        budget: Long,
        forecast: Long?,
        allowance: Long,
        weekendShare: Float,
    ): List<Tip> {
        val tips = mutableListOf<Tip>()

        if (current.isEmpty()) {
            tips += Tip(
                "👋", tr("Commencez à suivre", "Start tracking"),
                tr("Ajoutez vos premières dépenses pour recevoir des conseils personnalisés.", "Add your first expenses to get personalised tips."),
                TipSeverity.INFO,
            )
            return tips
        }

        if (forecast == null) {
            tips += Tip(
                "⏳", tr("Prévision bientôt disponible", "Forecast coming soon"),
                tr(
                    "La prévision de fin de mois apparaîtra après ${MIN_DAYS_WITHOUT_HISTORY} jours de suivi. " +
                        "D'ici là, gardez un œil sur votre dépense quotidienne conseillée : ${formatMoney(allowance)}.",
                    "Your end-of-month forecast will appear after ${MIN_DAYS_WITHOUT_HISTORY} days of tracking. " +
                        "Until then, keep an eye on your recommended daily spending: ${formatMoney(allowance)}.",
                ),
                TipSeverity.INFO,
            )
        } else if (forecast > budget) {
            tips += Tip(
                "📉", tr("Risque de dépassement", "Risk of overspending"),
                tr(
                    "À ce rythme vous dépenserez ${formatMoney(forecast)} ce mois-ci, soit ${formatMoney(forecast - budget)} au-delà du budget. " +
                        "Limitez-vous à ${formatMoney(allowance)} par jour pour rester dans les clous.",
                    "At this pace you will spend ${formatMoney(forecast)} this month, ${formatMoney(forecast - budget)} over budget. " +
                        "Keep to ${formatMoney(allowance)} a day to stay on track.",
                ),
                TipSeverity.WARNING,
            )
        } else {
            tips += Tip(
                "✅", tr("Sur la bonne voie", "On track"),
                tr(
                    "Votre prévision (${formatMoney(forecast)}) reste sous le budget. Vous pourriez épargner environ ${formatMoney(budget - forecast)}.",
                    "Your forecast (${formatMoney(forecast)}) stays under budget. You could save about ${formatMoney(budget - forecast)}.",
                ),
                TipSeverity.POSITIVE,
            )
        }

        // Catégories en forte hausse vs mois précédent
        val prevByCat = previous.groupBy { it.category }.mapValues { (_, v) -> v.sumOf { it.amountCents } }
        top.forEach { share ->
            val before = prevByCat[share.category] ?: 0L
            if (before > 0 && share.cents > before * 13 / 10 && share.cents - before > 2_000) {
                val pct = ((share.cents - before) * 100 / before)
                tips += Tip(
                    share.category.emoji, "${share.category.label} : +$pct %",
                    tr(
                        "Ce poste a augmenté de ${formatMoney(share.cents - before)} par rapport au mois dernier.",
                        "This category is up ${formatMoney(share.cents - before)} on last month.",
                    ),
                    TipSeverity.WARNING,
                )
            }
        }

        top.firstOrNull()?.takeIf { it.share > 0.35f && it.category != Category.HOUSING }?.let {
            val saving = (it.cents * 0.15).roundToLong()
            tips += Tip(
                "🎯", tr("Catégorie la plus coûteuse", "Most expensive category"),
                tr(
                    "${it.category.label} représente ${(it.share * 100).toInt()} % de vos dépenses. Réduire ce poste de 15 % libérerait ${formatMoney(saving)}.",
                    "${it.category.label} makes up ${(it.share * 100).toInt()}% of your spending. Cutting it by 15% would free up ${formatMoney(saving)}.",
                ),
                TipSeverity.INFO,
            )
        }

        current.filter { it.category == Category.FOOD }.let { food ->
            if (food.size >= 8 && food.sumOf { it.amountCents } / food.size < 1_500) {
                tips += Tip(
                    "🥡", tr("Petits achats fréquents", "Frequent small purchases"),
                    tr(
                        "${food.size} petites dépenses alimentaires ce mois-ci. Préparer vos repas 2 jours par semaine peut faire une vraie différence.",
                        "${food.size} small food purchases this month. Preparing your meals 2 days a week can make a real difference.",
                    ),
                    TipSeverity.INFO,
                )
            }
        }

        if (weekendShare > 0.45f) {
            tips += Tip(
                "🗓️", tr("Effet week-end", "Weekend effect"),
                tr(
                    "${(weekendShare * 100).toInt()} % de vos dépenses ont lieu le week-end. Fixez-vous une enveloppe dédiée.",
                    "${(weekendShare * 100).toInt()}% of your spending happens at the weekend. Set yourself a dedicated budget.",
                ),
                TipSeverity.INFO,
            )
        }

        if (spent > budget) {
            tips += Tip(
                "🚨", tr("Budget dépassé", "Budget exceeded"),
                tr("Reportez les achats non essentiels au mois prochain.", "Postpone non-essential purchases to next month."),
                TipSeverity.WARNING,
            )
        }
        return tips
    }
}
