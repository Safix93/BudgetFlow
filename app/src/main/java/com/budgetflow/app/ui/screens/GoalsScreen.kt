package com.budgetflow.app.ui.screens

import com.budgetflow.app.i18n.tr
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.budgetflow.app.domain.GoalItem
import com.budgetflow.app.domain.SavingPlan
import com.budgetflow.app.data.SavingFrequency
import com.budgetflow.app.ui.MainViewModel
import com.budgetflow.app.ui.components.EmptyState
import com.budgetflow.app.ui.theme.Danger
import com.budgetflow.app.ui.theme.Success
import com.budgetflow.app.util.centsToInput
import com.budgetflow.app.util.formatLong
import com.budgetflow.app.util.formatMoney
import com.budgetflow.app.util.parseAmountToCents
import kotlinx.coroutines.launch

/** Liste des objectifs d'épargne. */
@Composable
fun GoalsScreen(
    vm: MainViewModel,
    columns: Int,
    snackbar: SnackbarHostState,
    onOpen: (Long) -> Unit,
    onCreate: () -> Unit,
) {
    val goals by vm.goals.collectAsStateWithLifecycle()
    val list = goals ?: return
    val full = GridItemSpan(columns)
    var dialog by remember { mutableStateOf<Pair<GoalItem, Boolean>?>(null) } // (objectif, true = +)
    val scope = rememberCoroutineScope()

    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { full }) {
            Column {
                Text(tr("Objectifs", "Goals"), style = MaterialTheme.typography.headlineMedium)
                if (list.isNotEmpty()) {
                    val saved = list.sumOf { it.plan.savedCents }
                    Text(
                        tr("${formatMoney(saved)} mis de côté au total", "${formatMoney(saved)} saved in total"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        if (list.isEmpty()) {
            item(span = { full }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    EmptyState(
                        "🎯", tr("Aucun objectif", "No goals yet"),
                        tr("Fixez un montant et une date : BudgetFlow calcule combien mettre de côté chaque jour, semaine ou mois.", "Set an amount and a date: BudgetFlow works out how much to put aside every day, week or month."),
                    )
                    Button(onClick = onCreate) { Text(tr("Créer mon premier objectif", "Create my first goal")) }
                }
            }
        }

        items(list, key = { it.goal.id }) { item ->
            GoalCard(
                item = item,
                onClick = { onOpen(item.goal.id) },
                onAdd = { dialog = item to true },
                onRemove = { dialog = item to false },
            )
        }
        item(span = { full }) { Spacer(Modifier.height(80.dp)) }
    }

    dialog?.let { (item, isAdd) ->
        MoneyDialog(
            item = item,
            isAdd = isAdd,
            onDismiss = { dialog = null },
            onConfirm = { cents ->
                dialog = null
                vm.moveMoney(item.goal.id, if (isAdd) cents else -cents)
                scope.launch { snackbar.showSnackbar(moveMessage(item, if (isAdd) cents else -cents)) }
            },
        )
    }
}

@Composable
private fun GoalCard(item: GoalItem, onClick: () -> Unit, onAdd: () -> Unit, onRemove: () -> Unit) {
    val g = item.goal
    val p = item.plan
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.dp),
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                GoalBadge(g.emoji)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(g.name, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                    Text(
                        tr("Avant le ${g.deadline.formatLong()}", "By ${g.deadline.formatLong()}"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    "${(p.progress * 100).toInt()} %",
                    style = MaterialTheme.typography.titleLarge,
                    color = if (p.reached) Success else MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(Modifier.height(14.dp))
            GoalProgressBar(p.progress, reached = p.reached)
            Spacer(Modifier.height(8.dp))
            Row {
                Text(formatMoney(p.savedCents), fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Text(tr("sur ${formatMoney(p.targetCents)}", "of ${formatMoney(p.targetCents)}"), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(10.dp))
            Text(planSentence(p, g.frequency), style = MaterialTheme.typography.bodyMedium, color = planColor(p))
            Spacer(Modifier.height(14.dp))
            PlusMinusButtons(onAdd = onAdd, onRemove = onRemove, canRemove = p.savedCents > 0)
        }
    }
}

// ---------------------------------------------------------------- composants partagés

@Composable
internal fun GoalBadge(emoji: String, size: Int = 44) {
    Box(
        Modifier.size(size.dp).clip(RoundedCornerShape((size / 3).dp)).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center,
    ) { Text(emoji, fontSize = (size / 2.1).sp) }
}

@Composable
internal fun GoalProgressBar(progress: Float, reached: Boolean, height: Int = 12) {
    val animated by animateFloatAsState(progress, tween(800), label = "goal")
    val color = if (reached) Success else MaterialTheme.colorScheme.primary
    Box(Modifier.fillMaxWidth().height(height.dp).clip(CircleShape).background(color.copy(alpha = 0.15f))) {
        Box(Modifier.fillMaxWidth(animated).height(height.dp).clip(CircleShape).background(color))
    }
}

@Composable
internal fun PlusMinusButtons(onAdd: () -> Unit, onRemove: () -> Unit, canRemove: Boolean) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        FilledTonalButton(onClick = onRemove, enabled = canRemove, modifier = Modifier.weight(1f).height(48.dp)) {
            Icon(Icons.Filled.Remove, null)
            Spacer(Modifier.width(6.dp))
            Text(tr("Retirer", "Withdraw"))
        }
        Button(onClick = onAdd, modifier = Modifier.weight(1f).height(48.dp)) {
            Icon(Icons.Filled.Add, null)
            Spacer(Modifier.width(6.dp))
            Text(tr("Ajouter", "Add"))
        }
    }
}

/** Phrase de conseil : combien mettre de côté et à quel rythme. */
internal fun planSentence(p: SavingPlan, f: SavingFrequency): String = when {
    p.reached -> tr("🎉 Objectif atteint, bravo !", "🎉 Goal reached, well done!")
    p.overdue -> tr("Échéance dépassée : il manque ${formatMoney(p.remainingCents)}", "Deadline passed: ${formatMoney(p.remainingCents)} still missing")
    else -> {
        val n = p.periodsLeft
        val units = if (n > 1) f.unitPlural else f.unit
        tr(
            "À mettre de côté : ${formatMoney(p.perPeriodCents)} par ${f.unit} ($n $units restant${if (n > 1) "s" else ""})",
            "Put aside ${formatMoney(p.perPeriodCents)} per ${f.unit} ($n $units left)",
        )
    }
}

@Composable
internal fun planColor(p: SavingPlan): Color = when {
    p.reached -> Success
    p.overdue -> Danger
    else -> MaterialTheme.colorScheme.onSurface
}

internal fun moveMessage(item: GoalItem, deltaCents: Long): String {
    val newSaved = (item.plan.savedCents + deltaCents).coerceAtLeast(0)
    val pct = (newSaved * 100 / item.plan.targetCents.coerceAtLeast(1)).coerceAtMost(100)
    val amount = formatMoney(kotlin.math.abs(deltaCents))
    return if (deltaCents >= 0) tr(
        "$amount ajoutés · vous êtes à $pct % de « ${item.goal.name} »",
        "$amount added · you're at $pct% of “${item.goal.name}”",
    ) else tr(
        "$amount retirés · vous êtes à $pct % de « ${item.goal.name} »",
        "$amount withdrawn · you're at $pct% of “${item.goal.name}”",
    )
}

/** Dialogue du bouton + (ajouter de l'argent) ou − (retirer). */
@Composable
internal fun MoneyDialog(item: GoalItem, isAdd: Boolean, onDismiss: () -> Unit, onConfirm: (Long) -> Unit) {
    val suggestion = if (isAdd && item.plan.perPeriodCents > 0) centsToInput(item.plan.perPeriodCents) else ""
    var text by remember { mutableStateOf(suggestion) }
    val cents = parseAmountToCents(text)
    val error = when {
        text.isBlank() -> null
        cents == null || cents <= 0 -> tr("Montant invalide", "Invalid amount")
        !isAdd && cents > item.plan.savedCents -> tr("Maximum : ${formatMoney(item.plan.savedCents)}", "Maximum: ${formatMoney(item.plan.savedCents)}")
        cents > 100_000_000 -> tr("Montant trop élevé", "Amount too high")
        else -> null
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Text(item.goal.emoji, fontSize = 28.sp) },
        title = { Text(if (isAdd) tr("Ajouter à « ${item.goal.name} »", "Add to “${item.goal.name}”") else tr("Retirer de « ${item.goal.name} »", "Withdraw from “${item.goal.name}”")) },
        text = {
            Column {
                OutlinedTextField(
                    value = text,
                    onValueChange = { new -> if (new.length <= 12 && new.all { it.isDigit() || it == ',' || it == '.' || it == ' ' }) text = new },
                    label = { Text(tr("Montant", "Amount")) },
                    suffix = { Text("€") },
                    singleLine = true,
                    isError = error != null,
                    supportingText = {
                        when {
                            error != null -> Text(error)
                            isAdd && item.plan.perPeriodCents > 0 ->
                                Text(tr("Conseillé : ${formatMoney(item.plan.perPeriodCents)} par ${item.goal.frequency.unit}", "Suggested: ${formatMoney(item.plan.perPeriodCents)} per ${item.goal.frequency.unit}"))
                            !isAdd -> Text(tr("Mis de côté : ${formatMoney(item.plan.savedCents)}", "Saved: ${formatMoney(item.plan.savedCents)}"))
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
            }
        },
        confirmButton = {
            TextButton(enabled = cents != null && cents > 0 && error == null, onClick = { onConfirm(cents!!) }) {
                Text(if (isAdd) tr("Ajouter", "Add") else tr("Retirer", "Withdraw"))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Annuler", "Cancel")) } },
    )
}
