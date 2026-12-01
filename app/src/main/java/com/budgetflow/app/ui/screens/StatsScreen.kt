package com.budgetflow.app.ui.screens

import com.budgetflow.app.i18n.tr
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.budgetflow.app.domain.Analytics
import com.budgetflow.app.domain.Insights
import com.budgetflow.app.domain.TipSeverity
import com.budgetflow.app.ui.MainViewModel
import com.budgetflow.app.ui.components.DonutChart
import com.budgetflow.app.ui.components.EmptyState
import com.budgetflow.app.ui.components.MonthlyBarChart
import com.budgetflow.app.ui.components.SectionTitle
import com.budgetflow.app.ui.theme.Danger
import com.budgetflow.app.ui.theme.Success
import com.budgetflow.app.ui.theme.Warning
import com.budgetflow.app.util.formatMoney
import com.budgetflow.app.util.formatPercent

@Composable
fun StatsScreen(vm: MainViewModel, columns: Int) {
    val stats by vm.stats.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val insights by vm.insights.collectAsStateWithLifecycle()
    val s = stats ?: return
    val budget = settings?.monthlyBudgetCents ?: 0L
    val full = GridItemSpan(columns)

    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { full }) { Text(tr("Statistiques", "Statistics"), style = MaterialTheme.typography.headlineMedium) }

        // Comparaison avec le mois précédent
        item(span = { full }) {
            PanelCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("Ce mois-ci", "This month"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(formatMoney(s.currentMonthCents), style = MaterialTheme.typography.titleLarge)
                    }
                    Column(Modifier.weight(1f)) {
                        Text(tr("Mois précédent", "Last month"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(formatMoney(s.previousMonthCents), style = MaterialTheme.typography.titleLarge)
                    }
                    val evo = s.evolutionPercent
                    val color = when {
                        evo == null -> MaterialTheme.colorScheme.onSurfaceVariant
                        evo > 0 -> Danger
                        else -> Success
                    }
                    Box(
                        Modifier.clip(RoundedCornerShape(50)).background(color.copy(alpha = 0.14f)).padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            evo?.let { (if (it > 0) "▲ " else "▼ ") + formatPercent(it) } ?: "—",
                            color = color, style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }

        item {
            PanelCard {
                SectionTitle(tr("Répartition par catégorie", "Spending by category"))
                if (s.byCategory.isEmpty()) EmptyState("📊", tr("Pas encore de données", "No data yet"), tr("Ajoutez des dépenses ce mois-ci.", "Add expenses this month."))
                else DonutChart(s.byCategory)
            }
        }
        item {
            PanelCard {
                SectionTitle(tr("Évolution sur 6 mois", "Last 6 months"))
                MonthlyBarChart(s.lastMonths, budget)
            }
        }

        // ---------- Analyse intelligente ----------
        item(span = { full }) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                Icon(Icons.Outlined.AutoAwesome, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text(tr("Analyse intelligente", "Smart insights"), style = MaterialTheme.typography.titleLarge)
            }
        }
        item(span = { full }) {
            val ins = insights
            if (ins == null) return@item
            InsightsPanel(ins, budget)
        }
        item(span = { full }) { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun PanelCard(content: @Composable () -> Unit) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.dp),
    ) { Column(Modifier.padding(16.dp)) { content() } }
}

@Composable
private fun InsightsPanel(ins: Insights, budget: Long) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PanelCard {
            Text(tr("Prévision de fin de mois", "Month-end forecast"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            val forecast = ins.forecastCents
            val gap = ins.forecastVsBudget
            if (forecast == null || gap == null) {
                Text(tr("Disponible après ${Analytics.MIN_DAYS_WITHOUT_HISTORY} jours", "Available after ${Analytics.MIN_DAYS_WITHOUT_HISTORY} days"), style = MaterialTheme.typography.titleLarge)
                Text(
                    tr("Il faut quelques jours de dépenses pour estimer votre fin de mois de façon fiable.", "A few days of spending are needed for a reliable month-end estimate."),
                    color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                Text(formatMoney(forecast), style = MaterialTheme.typography.headlineMedium)
                val over = gap > 0
                Text(
                    if (over) tr("Dépassement estimé : ${formatMoney(gap)}", "Estimated overspend: ${formatMoney(gap)}")
                    else tr("Marge estimée : ${formatMoney(-gap)} sous le budget de ${formatMoney(budget)}", "Estimated margin: ${formatMoney(-gap)} under your ${formatMoney(budget)} budget"),
                    color = if (over) Danger else Success, style = MaterialTheme.typography.bodyMedium,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(tr("Dépense quotidienne conseillée : ${formatMoney(ins.dailyAllowanceCents)}", "Recommended daily spending: ${formatMoney(ins.dailyAllowanceCents)}"), style = MaterialTheme.typography.bodyMedium)
        }

        PanelCard {
            Text(tr("Catégories les plus coûteuses", "Most expensive categories"), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            if (ins.topCategories.isEmpty()) Text(tr("Pas encore de données ce mois-ci.", "No data yet this month."), color = MaterialTheme.colorScheme.onSurfaceVariant)
            ins.topCategories.forEachIndexed { i, c ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${i + 1}.", Modifier.width(24.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${c.category.emoji} ${c.category.label}", Modifier.weight(1f))
                    Text("${formatMoney(c.cents)} · ${(c.share * 100).toInt()} %", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        PanelCard {
            Text(tr("Vos habitudes (90 jours)", "Your habits (90 days)"), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            HabitLine("📅", tr("Jour le plus dépensier", "Biggest spending day"), ins.busiestDay?.replaceFirstChar { it.uppercase() } ?: "—")
            HabitLine("🧾", tr("Ticket moyen", "Average purchase"), formatMoney(ins.averageTicketCents))
            HabitLine("🎉", tr("Part du week-end", "Weekend share"), "${(ins.weekendShare * 100).toInt()} %")
        }

        Text(tr("Conseils d'économie", "Saving tips"), style = MaterialTheme.typography.titleMedium)
        ins.tips.forEach { tip ->
            val accent = when (tip.severity) {
                TipSeverity.WARNING -> Warning
                TipSeverity.POSITIVE -> Success
                TipSeverity.INFO -> MaterialTheme.colorScheme.primary
            }
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.10f)),
            ) {
                Row(Modifier.padding(14.dp)) {
                    Text(tip.emoji, fontSize = 22.sp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(tip.title, style = MaterialTheme.typography.titleMedium)
                        Text(tip.text, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun HabitLine(emoji: String, label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text("$emoji  $label", Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.SemiBold)
    }
}
