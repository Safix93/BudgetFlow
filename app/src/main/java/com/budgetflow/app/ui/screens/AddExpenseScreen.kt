package com.budgetflow.app.ui.screens

import com.budgetflow.app.i18n.tr
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.budgetflow.app.data.Category
import com.budgetflow.app.data.Expense
import com.budgetflow.app.ui.MainViewModel
import com.budgetflow.app.util.centsToInput
import com.budgetflow.app.util.formatDay
import com.budgetflow.app.util.parseAmountToCents
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

private const val MAX_DESCRIPTION = 60
private const val MAX_AMOUNT_CENTS = 100_000_000L // 1 000 000 €

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddExpenseScreen(vm: MainViewModel, expenseId: Long?, onDone: (saved: Boolean, edited: Boolean) -> Unit) {
    var amount by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf<Category?>(null) }
    var dateEpoch by rememberSaveable { mutableStateOf(LocalDate.now().toEpochDay()) }
    var description by rememberSaveable { mutableStateOf("") }
    var submitted by rememberSaveable { mutableStateOf(false) }
    var showPicker by rememberSaveable { mutableStateOf(false) }
    var original by remember { mutableStateOf<Expense?>(null) }
    var loaded by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(expenseId) {
        if (expenseId != null) {
            val e = vm.load(expenseId)
            original = e
            // Pré-remplissage une seule fois (pas après une rotation d'écran)
            if (!loaded && e != null) {
                amount = centsToInput(e.amountCents)
                category = e.category
                dateEpoch = e.date.toEpochDay()
                description = e.description
            }
            loaded = true
        }
    }

    val date = LocalDate.ofEpochDay(dateEpoch)
    val cents = parseAmountToCents(amount)
    val amountError = when {
        amount.isBlank() -> tr("Le montant est obligatoire", "Amount is required")
        cents == null -> tr("Montant invalide (ex : 12,50)", "Invalid amount (e.g. 12.50)")
        cents <= 0 -> tr("Le montant doit être supérieur à 0", "Amount must be greater than 0")
        cents > MAX_AMOUNT_CENTS -> tr("Montant trop élevé", "Amount too high")
        else -> null
    }
    val categoryError = if (category == null) tr("Choisissez une catégorie", "Choose a category") else null
    val dateError = if (date.isAfter(LocalDate.now())) tr("La date ne peut pas être dans le futur", "The date can't be in the future") else null
    val descriptionError = when {
        description.isBlank() -> tr("La description est obligatoire", "Description is required")
        description.length > MAX_DESCRIPTION -> tr("$MAX_DESCRIPTION caractères maximum", "$MAX_DESCRIPTION characters maximum")
        else -> null
    }
    val valid = listOf(amountError, categoryError, dateError, descriptionError).all { it == null }

    Column(Modifier.fillMaxWidth()) {
        TopAppBar(
            title = { Text(if (expenseId == null) tr("Nouvelle dépense", "New expense") else tr("Modifier la dépense", "Edit expense")) },
            navigationIcon = {
                IconButton(onClick = { onDone(false, false) }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, tr("Retour", "Back")) }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            windowInsets = WindowInsets(0, 0, 0, 0), // les insets sont déjà gérés par le Scaffold
        )

        Column(
            Modifier
                .align(Alignment.CenterHorizontally)
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OutlinedTextField(
                value = amount,
                onValueChange = { new -> if (new.length <= 12 && new.all { it.isDigit() || it == ',' || it == '.' || it == ' ' }) amount = new },
                label = { Text(tr("Montant", "Amount")) },
                suffix = { Text("€") },
                textStyle = MaterialTheme.typography.headlineMedium,
                singleLine = true,
                isError = submitted && amountError != null,
                supportingText = { if (submitted && amountError != null) Text(amountError) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )

            Text(tr("Catégorie", "Category"), style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Category.entries.forEach { c ->
                    CategoryChip(c, selected = category == c) { category = c }
                }
            }
            AnimatedVisibility(submitted && categoryError != null) {
                Text(categoryError.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelMedium)
            }

            OutlinedTextField(
                value = date.formatDay(),
                onValueChange = {},
                readOnly = true,
                label = { Text("Date") },
                trailingIcon = { IconButton(onClick = { showPicker = true }) { Icon(Icons.Outlined.CalendarMonth, tr("Choisir la date", "Pick a date")) } },
                isError = submitted && dateError != null,
                supportingText = { if (submitted && dateError != null) Text(dateError) },
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = description,
                onValueChange = { if (it.length <= MAX_DESCRIPTION) description = it },
                label = { Text("Description") },
                placeholder = { Text(tr("Ex : Courses Carrefour", "E.g. Weekly groceries")) },
                singleLine = true,
                isError = submitted && descriptionError != null,
                supportingText = {
                    if (submitted && descriptionError != null) Text(descriptionError)
                    else Text("${description.length}/$MAX_DESCRIPTION")
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth(),
            )

            Button(
                onClick = {
                    submitted = true
                    if (valid) {
                        val e = Expense(
                            id = original?.id ?: 0,
                            amountCents = cents!!,
                            category = category!!,
                            date = date,
                            description = description.trim(),
                            createdAt = original?.createdAt ?: System.currentTimeMillis(),
                        )
                        vm.save(e)
                        val edited = expenseId != null
                        amount = ""; category = null; description = ""; submitted = false
                        dateEpoch = LocalDate.now().toEpochDay()
                        onDone(true, edited)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = MaterialTheme.shapes.medium,
            ) { Text(if (expenseId == null) tr("Ajouter", "Add") else tr("Enregistrer", "Save"), style = MaterialTheme.typography.titleMedium) }

            Spacer(Modifier.height(24.dp))
        }
    }

    if (showPicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        dateEpoch = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toEpochDay()
                    }
                    showPicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text(tr("Annuler", "Cancel")) } },
        ) { DatePicker(state) }
    }
}

@Composable
private fun CategoryChip(category: Category, selected: Boolean, onClick: () -> Unit) {
    val scale by animateFloatAsState(if (selected) 1.06f else 1f, spring(dampingRatio = 0.5f), label = "chip")
    val bg by animateColorAsState(
        if (selected) category.color.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surface, label = "chipBg",
    )
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = bg,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) category.color else MaterialTheme.colorScheme.outline),
        modifier = Modifier.scale(scale),
    ) {
        Text("${category.emoji}  ${category.label}", Modifier.padding(horizontal = 14.dp, vertical = 10.dp), style = MaterialTheme.typography.labelLarge)
    }
}
