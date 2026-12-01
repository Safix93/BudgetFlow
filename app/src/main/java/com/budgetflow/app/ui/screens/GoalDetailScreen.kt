package com.budgetflow.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.budgetflow.app.data.GoalMovement
import com.budgetflow.app.ui.theme.Danger
import com.budgetflow.app.ui.theme.Success
import com.budgetflow.app.ui.MainViewModel
import com.budgetflow.app.util.formatDay
import com.budgetflow.app.util.formatLong
import com.budgetflow.app.util.formatMoney
import kotlinx.coroutines.launch

/** Détail d'un objectif : anneau de progression, boutons + / −, historique des versements. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalDetailScreen(
    vm: MainViewModel,
    goalId: Long,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    onEdit: () -> Unit,
) {
    val flow = remember(goalId) { vm.goal(goalId) }
    val goalItem by flow.collectAsStateWithLifecycle(initialValue = null)
    val movementsFlow = remember(goalId) { vm.movements(goalId) }
    val movements by movementsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    var dialog by remember { mutableStateOf<Boolean?>(null) } // true = +, false = −
    var confirmDelete by remember { mutableStateOf(false) }
    var movementToDelete by remember { mutableStateOf<GoalMovement?>(null) }
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(goalItem?.goal?.name ?: "") },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Retour") } },
            actions = {
                IconButton(onClick = onEdit) { Icon(Icons.Outlined.Edit, "Modifier") }
                IconButton(onClick = { confirmDelete = true }) { Icon(Icons.Outlined.Delete, "Supprimer") }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            windowInsets = WindowInsets(0, 0, 0, 0),
        )

        val current = goalItem ?: return@Column
        val g = current.goal
        val p = current.plan

        LazyColumn(
            Modifier.align(Alignment.CenterHorizontally).widthIn(max = 720.dp).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(1.dp),
                ) {
                    Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        ProgressRing(p.progress, p.reached, g.emoji)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Vous êtes à ${(p.progress * 100).toInt()} % de votre objectif",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            "${formatMoney(p.savedCents)} sur ${formatMoney(p.targetCents)}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(16.dp))
                        PlusMinusButtons(onAdd = { dialog = true }, onRemove = { dialog = false }, canRemove = p.savedCents > 0)
                    }
                }
            }

            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(planSentence(p, g.frequency), style = MaterialTheme.typography.titleMedium, color = planColor(p))
                        Spacer(Modifier.height(10.dp))
                        InfoLine("Reste à épargner", formatMoney(p.remainingCents))
                        InfoLine("Rythme choisi", g.frequency.label)
                        InfoLine("Échéance", g.deadline.formatLong())
                        if (!p.reached && !p.overdue) {
                            val ahead = p.aheadCents
                            InfoLine(
                                "Par rapport au plan",
                                if (ahead >= 0) "En avance de ${formatMoney(ahead)}" else "En retard de ${formatMoney(-ahead)}",
                                if (ahead >= 0) Success else Danger,
                            )
                        }
                    }
                }
            }

            item {
                Text("Historique", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
            }
            if (movements.isEmpty()) {
                item {
                    Text(
                        "Aucun mouvement pour l'instant. Touchez « Ajouter » quand vous mettez de l'argent de côté.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Column {
                            movements.forEachIndexed { i, m ->
                                if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                MovementRow(m, onDelete = { movementToDelete = m })
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }

        dialog?.let { isAdd ->
            MoneyDialog(
                item = current,
                isAdd = isAdd,
                onDismiss = { dialog = null },
                onConfirm = { cents ->
                    dialog = null
                    val delta = if (isAdd) cents else -cents
                    vm.moveMoney(g.id, delta)
                    scope.launch { snackbar.showSnackbar(moveMessage(current, delta)) }
                },
            )
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Supprimer l'objectif ?") },
            text = { Text("L'objectif et tout son historique seront supprimés.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    vm.deleteGoal(goalId)
                    onBack()
                }) { Text("Supprimer", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Annuler") } },
        )
    }

    movementToDelete?.let { m ->
        AlertDialog(
            onDismissRequest = { movementToDelete = null },
            title = { Text("Annuler ce mouvement ?") },
            text = { Text("${if (m.amountCents >= 0) "+" else "−"}${formatMoney(kotlin.math.abs(m.amountCents))} du ${m.date.formatDay()} sera retiré de l'historique.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.deleteMovement(m)
                    movementToDelete = null
                }) { Text("Supprimer", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { movementToDelete = null }) { Text("Garder") } },
        )
    }
}

@Composable
private fun ProgressRing(progress: Float, reached: Boolean, emoji: String) {
    val animated by animateFloatAsState(progress, tween(900), label = "ring")
    val color = if (reached) Success else MaterialTheme.colorScheme.primary
    val track = color.copy(alpha = 0.15f)
    Box(Modifier.size(180.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(180.dp)) {
            val stroke = 18.dp.toPx()
            val inset = stroke / 2
            val arc = Size(size.width - stroke, size.height - stroke)
            drawArc(track, -90f, 360f, false, Offset(inset, inset), arc, style = Stroke(stroke))
            drawArc(color, -90f, 360f * animated, false, Offset(inset, inset), arc, style = Stroke(stroke, cap = StrokeCap.Round))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(emoji, style = MaterialTheme.typography.headlineMedium)
            Text("${(progress * 100).toInt()} %", style = MaterialTheme.typography.headlineMedium, color = color)
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String, valueColor: androidx.compose.ui.graphics.Color = androidx.compose.ui.graphics.Color.Unspecified) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(label, Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.SemiBold, color = valueColor)
    }
}

@Composable
private fun MovementRow(m: GoalMovement, onDelete: () -> Unit) {
    val positive = m.amountCents >= 0
    Row(Modifier.fillMaxWidth().padding(start = 16.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(if (positive) "Argent ajouté" else "Argent retiré", style = MaterialTheme.typography.bodyLarge)
            Text(m.date.formatDay(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(
            (if (positive) "+" else "−") + formatMoney(kotlin.math.abs(m.amountCents)),
            style = MaterialTheme.typography.titleMedium,
            color = if (positive) Success else Danger,
        )
        IconButton(onClick = onDelete) { Icon(Icons.Outlined.Delete, "Supprimer le mouvement", tint = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}
