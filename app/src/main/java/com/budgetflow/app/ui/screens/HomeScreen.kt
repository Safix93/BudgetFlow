package com.budgetflow.app.ui.screens

import com.budgetflow.app.i18n.tr
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.budgetflow.app.domain.Analytics
import com.budgetflow.app.ui.MainViewModel
import com.budgetflow.app.ui.components.AnimatedMoney
import com.budgetflow.app.ui.components.BudgetProgress
import com.budgetflow.app.ui.components.EmptyState
import com.budgetflow.app.ui.components.ExpenseRow
import com.budgetflow.app.ui.components.SectionTitle
import com.budgetflow.app.ui.components.StatCard
import com.budgetflow.app.ui.theme.Blue600
import com.budgetflow.app.ui.theme.Blue700
import com.budgetflow.app.ui.theme.Danger
import com.budgetflow.app.ui.theme.Success
import com.budgetflow.app.ui.theme.Warning
import com.budgetflow.app.util.formatMoney
import com.budgetflow.app.util.labelLong

@Composable
fun HomeScreen(vm: MainViewModel, columns: Int, onSeeAll: () -> Unit, onEdit: (Long) -> Unit) {
    val summary by vm.summary.collectAsStateWithLifecycle()
    val expenses by vm.expenses.collectAsStateWithLifecycle()
    val recent = expenses.take(5)
    val forecast = Analytics.forecast(expenses)
    val full = GridItemSpan(columns * 2)

    LazyVerticalGrid(
        columns = GridCells.Fixed(columns * 2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { full }) {
            Column {
                Text(tr("Bonjour 👋", "Hello 👋"), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(summary.month.labelLong(), style = MaterialTheme.typography.headlineMedium)
            }
        }

        // Carte principale : solde restant
        item(span = { full }) {
            Card(shape = MaterialTheme.shapes.extraLarge, colors = CardDefaults.cardColors(containerColor = Color.Transparent)) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(Blue600, Blue700, Color(0xFF312E81))))
                        .padding(24.dp)
                ) {
                    Text(tr("Solde mensuel restant", "Remaining this month"), color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    AnimatedMoney(summary.remainingCents, MaterialTheme.typography.displaySmall, Color.White)
                    Spacer(Modifier.height(18.dp))
                    BudgetProgress(summary.progress)
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(tr("${(summary.progress * 100).toInt()} % utilisé", "${(summary.progress * 100).toInt()}% used"), color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelMedium)
                        Text(tr("Budget ${formatMoney(summary.budgetCents)}", "Budget ${formatMoney(summary.budgetCents)}"), color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        val cards = listOf(
            Triple(tr("Dépenses du mois", "Spent this month"), Icons.Outlined.ShoppingBag, Danger) to summary.spentCents,
            Triple(tr("Budget total", "Total budget"), Icons.Outlined.AccountBalanceWallet, Blue600) to summary.budgetCents,
            Triple("Transactions", Icons.AutoMirrored.Outlined.ReceiptLong, Success) to -1L,
            Triple(tr("Prévision fin de mois", "Month-end forecast"), Icons.AutoMirrored.Outlined.TrendingUp, Warning) to (forecast ?: -2L),
        )
        items(cards, span = { GridItemSpan(1) }) { (meta, value) ->
            StatCard(meta.second, meta.third, meta.first, value = {
                when (value) {
                    -1L -> Text("${summary.transactionCount}", style = MaterialTheme.typography.titleLarge)
                    // Pas encore assez de recul pour prévoir (début de mois, aucun historique)
                    -2L -> Text(tr("Après ${Analytics.MIN_DAYS_WITHOUT_HISTORY} jours", "After ${Analytics.MIN_DAYS_WITHOUT_HISTORY} days"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    else -> AnimatedMoney(value, MaterialTheme.typography.titleLarge)
                }
            })
        }

        item(span = { full }) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                SectionTitle(tr("Dernières dépenses", "Recent expenses"), Modifier.weight(1f))
                TextButton(onClick = onSeeAll) { Text(tr("Tout voir", "See all")) }
            }
        }

        if (recent.isEmpty()) {
            item(span = { full }) {
                EmptyState("💸", tr("Aucune dépense", "No expenses"), tr("Touchez « + Dépense » pour enregistrer votre première dépense.", "Tap “+ Expense” to record your first expense."))
            }
        } else {
            item(span = { full }) {
                Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(vertical = 6.dp)) {
                        recent.forEach { e -> ExpenseRow(e, onEdit = { onEdit(e.id) }) }
                    }
                }
            }
        }
        item(span = { full }) { Spacer(Modifier.height(72.dp)) }
    }
}
