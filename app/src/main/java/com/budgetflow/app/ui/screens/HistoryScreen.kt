package com.budgetflow.app.ui.screens

import com.budgetflow.app.i18n.tr
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.budgetflow.app.data.Expense
import com.budgetflow.app.ui.MainViewModel
import com.budgetflow.app.ui.components.EmptyState
import com.budgetflow.app.ui.components.ExpenseRow
import com.budgetflow.app.util.formatMoney
import com.budgetflow.app.util.labelLong
import kotlinx.coroutines.launch
import java.time.YearMonth

@Composable
fun HistoryScreen(vm: MainViewModel, snackbar: SnackbarHostState, onEdit: (Long) -> Unit) {
    val query by vm.query.collectAsStateWithLifecycle()
    val list by vm.filtered.collectAsStateWithLifecycle()
    var toDelete by remember { mutableStateOf<Expense?>(null) }
    val scope = rememberCoroutineScope()

    // Regroupement par mois
    val groups = remember(list) { list.groupBy { YearMonth.from(it.date) } }

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.align(Alignment.CenterHorizontally).widthIn(max = 840.dp).fillMaxWidth().padding(16.dp)) {
            Text(tr("Historique", "History"), style = MaterialTheme.typography.headlineMedium)
            OutlinedTextField(
                value = query,
                onValueChange = { vm.query.value = it },
                placeholder = { Text(tr("Rechercher une dépense ou catégorie", "Search an expense or category")) },
                leadingIcon = { Icon(Icons.Outlined.Search, null) },
                trailingIcon = {
                    if (query.isNotEmpty()) IconButton(onClick = { vm.query.value = "" }) { Icon(Icons.Outlined.Close, tr("Effacer", "Clear")) }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.extraLarge,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                ),
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            )
        }

        if (list.isEmpty()) {
            EmptyState(
                if (query.isBlank()) "🧾" else "🔍",
                if (query.isBlank()) tr("Aucune dépense", "No expenses") else tr("Aucun résultat", "No results"),
                if (query.isBlank()) tr("Vos dépenses apparaîtront ici.", "Your expenses will appear here.") else tr("Essayez un autre mot-clé.", "Try another keyword."),
            )
        } else {
            LazyColumn(
                Modifier.align(Alignment.CenterHorizontally).widthIn(max = 840.dp).fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                groups.forEach { (month, monthItems) ->
                    item(key = "h-$month") {
                        Text(
                            "${month.labelLong()} · ${formatMoney(monthItems.sumOf { it.amountCents })}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 12.dp, bottom = 4.dp).animateItem(),
                        )
                    }
                    items(monthItems, key = { it.id }) { e ->
                        Card(
                            modifier = Modifier.animateItem(),
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        ) {
                            ExpenseRow(e, onEdit = { onEdit(e.id) }, onDelete = { toDelete = e })
                        }
                    }
                }
            }
        }
    }

    toDelete?.let { e ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text(tr("Supprimer la dépense ?", "Delete this expense?")) },
            text = { Text(tr("« ${e.description} » (${formatMoney(e.amountCents)}) sera supprimée.", "“${e.description}” (${formatMoney(e.amountCents)}) will be deleted.")) },
            confirmButton = {
                TextButton(onClick = {
                    vm.delete(e)
                    toDelete = null
                    scope.launch {
                        val r = snackbar.showSnackbar(tr("Dépense supprimée", "Expense deleted"), tr("Annuler", "Cancel"), duration = SnackbarDuration.Short)
                        if (r == SnackbarResult.ActionPerformed) vm.undoDelete(e)
                    }
                }) { Text(tr("Supprimer", "Delete"), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text(tr("Annuler", "Cancel")) } },
        )
    }
}
