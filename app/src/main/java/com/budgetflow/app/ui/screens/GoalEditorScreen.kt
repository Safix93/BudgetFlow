package com.budgetflow.app.ui.screens

import com.budgetflow.app.i18n.tr
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.budgetflow.app.data.Goal
import com.budgetflow.app.data.SavingFrequency
import com.budgetflow.app.domain.Savings
import com.budgetflow.app.ui.MainViewModel
import com.budgetflow.app.util.centsToInput
import com.budgetflow.app.util.formatLong
import com.budgetflow.app.util.formatMoney
import com.budgetflow.app.util.parseAmountToCents
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

private val GOAL_EMOJIS = listOf("🎯", "✈️", "🏖️", "🚗", "🏠", "💻", "📱", "🎁", "💍", "🎓", "🛟", "🐷")
private const val MAX_NAME = 40

/** Création (goalId = null) ou modification d'un objectif d'épargne. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GoalEditorScreen(vm: MainViewModel, goalId: Long?, onDone: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var emoji by rememberSaveable { mutableStateOf(GOAL_EMOJIS.first()) }
    var target by rememberSaveable { mutableStateOf("") }
    var already by rememberSaveable { mutableStateOf("") }
    var deadlineEpoch by rememberSaveable { mutableStateOf(LocalDate.now().plusMonths(12).toEpochDay()) }
    var frequency by rememberSaveable { mutableStateOf(SavingFrequency.MONTHLY) }
    var submitted by rememberSaveable { mutableStateOf(false) }
    var showPicker by rememberSaveable { mutableStateOf(false) }
    var loaded by rememberSaveable { mutableStateOf(false) }
    var original by remember { mutableStateOf<Goal?>(null) }

    LaunchedEffect(goalId) {
        if (goalId != null) {
            val g = vm.loadGoal(goalId)
            original = g
            if (!loaded && g != null) {
                name = g.name; emoji = g.emoji; target = centsToInput(g.targetCents)
                deadlineEpoch = g.deadline.toEpochDay(); frequency = g.frequency
            }
            loaded = true
        }
    }

    val today = LocalDate.now()
    val deadline = LocalDate.ofEpochDay(deadlineEpoch)
    val targetCents = parseAmountToCents(target)
    val alreadyCents = if (already.isBlank()) 0L else parseAmountToCents(already)

    val nameError = when {
        name.isBlank() -> tr("Donnez un nom à votre objectif", "Give your goal a name")
        else -> null
    }
    val targetError = when {
        target.isBlank() -> tr("Le montant est obligatoire", "Amount is required")
        targetCents == null || targetCents <= 0 -> tr("Montant invalide (ex : 1 500)", "Invalid amount (e.g. 1500)")
        targetCents > 10_000_000_000 -> tr("Montant trop élevé", "Amount too high")
        else -> null
    }
    val alreadyError = when {
        alreadyCents == null || alreadyCents < 0 -> tr("Montant invalide", "Invalid amount")
        targetCents != null && alreadyCents > targetCents -> tr("Supérieur à l'objectif", "More than the goal")
        else -> null
    }
    val deadlineError = if (!deadline.isAfter(today)) tr("Choisissez une date dans le futur", "Choose a future date") else null
    val valid = listOf(nameError, targetError, alreadyError, deadlineError).all { it == null }

    Column(Modifier.fillMaxWidth()) {
        TopAppBar(
            title = { Text(if (goalId == null) tr("Nouvel objectif", "New goal") else tr("Modifier l'objectif", "Edit goal")) },
            navigationIcon = { IconButton(onClick = onDone) { Icon(Icons.AutoMirrored.Filled.ArrowBack, tr("Retour", "Back")) } },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            windowInsets = WindowInsets(0, 0, 0, 0),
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
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GOAL_EMOJIS.forEach { e ->
                    Surface(
                        onClick = { emoji = e },
                        shape = MaterialTheme.shapes.medium,
                        color = if (emoji == e) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(if (emoji == e) 2.dp else 1.dp, if (emoji == e) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                        modifier = Modifier.size(48.dp),
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(e, fontSize = 22.sp)
                        }
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= MAX_NAME) name = it },
                label = { Text(tr("Nom de l'objectif", "Goal name")) },
                placeholder = { Text(tr("Ex : Vacances au Japon", "E.g. Holiday in Japan")) },
                singleLine = true,
                isError = submitted && nameError != null,
                supportingText = { if (submitted && nameError != null) Text(nameError) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = target,
                onValueChange = { new -> if (new.length <= 14 && new.all { it.isDigit() || it == ',' || it == '.' || it == ' ' }) target = new },
                label = { Text(tr("Montant à atteindre", "Target amount")) },
                suffix = { Text("€") },
                textStyle = MaterialTheme.typography.headlineMedium,
                singleLine = true,
                isError = submitted && targetError != null,
                supportingText = { if (submitted && targetError != null) Text(targetError) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )

            if (goalId == null) {
                OutlinedTextField(
                    value = already,
                    onValueChange = { new -> if (new.length <= 14 && new.all { it.isDigit() || it == ',' || it == '.' || it == ' ' }) already = new },
                    label = { Text(tr("Déjà mis de côté (facultatif)", "Already saved (optional)")) },
                    suffix = { Text("€") },
                    singleLine = true,
                    isError = alreadyError != null,
                    supportingText = { alreadyError?.let { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Text(tr("Échéance", "Deadline"), style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(3L to tr("3 mois", "3 months"), 6L to tr("6 mois", "6 months"), 12L to tr("1 an", "1 year"), 24L to tr("2 ans", "2 years")).forEach { (months, label) ->
                    val d = today.plusMonths(months)
                    FilterChip(
                        selected = deadline == d,
                        onClick = { deadlineEpoch = d.toEpochDay() },
                        label = { Text(label) },
                    )
                }
            }
            OutlinedTextField(
                value = deadline.formatLong(),
                onValueChange = {},
                readOnly = true,
                label = { Text(tr("Date limite", "Deadline")) },
                trailingIcon = { IconButton(onClick = { showPicker = true }) { Icon(Icons.Outlined.CalendarMonth, tr("Choisir la date", "Pick a date")) } },
                isError = submitted && deadlineError != null,
                supportingText = { if (submitted && deadlineError != null) Text(deadlineError) },
                modifier = Modifier.fillMaxWidth(),
            )

            Text(tr("Je mets de l'argent de côté chaque…", "I put money aside every…"), style = MaterialTheme.typography.titleMedium)
            val options = listOf(SavingFrequency.DAILY to tr("Jour", "Day"), SavingFrequency.WEEKLY to tr("Semaine", "Week"), SavingFrequency.MONTHLY to tr("Mois", "Month"))
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                options.forEachIndexed { i, (f, label) ->
                    SegmentedButton(
                        selected = frequency == f,
                        onClick = { frequency = f },
                        shape = SegmentedButtonDefaults.itemShape(i, options.size),
                    ) { Text(label, maxLines = 1) }
                }
            }

            // Aperçu en direct du plan d'épargne
            if (targetCents != null && targetCents > 0 && deadline.isAfter(today) && alreadyCents != null) {
                val preview = Goal(
                    name = name, emoji = emoji, targetCents = targetCents, deadline = deadline, frequency = frequency,
                    createdAt = original?.createdAt ?: System.currentTimeMillis(),
                )
                val saved = if (goalId == null) alreadyCents
                else vm.goals.value?.firstOrNull { it.goal.id == goalId }?.plan?.savedCents ?: 0L
                val plan = Savings.plan(preview, saved, today)
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(Modifier.padding(16.dp)) {
                        Text(tr("$emoji Votre plan", "$emoji Your plan"), style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            tr("${formatMoney(plan.perPeriodCents)} par ${frequency.unit}", "${formatMoney(plan.perPeriodCents)} per ${frequency.unit}"),
                            style = MaterialTheme.typography.headlineMedium,
                        )
                        val n = plan.periodsLeft
                        Text(
                            tr("pendant $n ${if (n > 1) frequency.unitPlural else frequency.unit} pour atteindre ${formatMoney(targetCents)} le ${deadline.formatLong()}", "for $n ${if (n > 1) frequency.unitPlural else frequency.unit} to reach ${formatMoney(targetCents)} by ${deadline.formatLong()}"),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        if (saved > 0) {
                            Text(
                                tr("Compte tenu des ${formatMoney(saved)} déjà mis de côté.", "Taking into account the ${formatMoney(saved)} already saved."),
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    submitted = true
                    if (valid) {
                        val g = Goal(
                            id = original?.id ?: 0,
                            name = name.trim(),
                            emoji = emoji,
                            targetCents = targetCents!!,
                            deadline = deadline,
                            frequency = frequency,
                            createdAt = original?.createdAt ?: System.currentTimeMillis(),
                        )
                        vm.saveGoal(g, if (goalId == null) alreadyCents ?: 0L else 0L)
                        onDone()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = MaterialTheme.shapes.medium,
            ) { Text(if (goalId == null) tr("Créer l'objectif", "Create goal") else tr("Enregistrer", "Save"), style = MaterialTheme.typography.titleMedium) }

            Spacer(Modifier.height(24.dp))
        }
    }

    if (showPicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = deadline.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        deadlineEpoch = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toEpochDay()
                    }
                    showPicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text(tr("Annuler", "Cancel")) } },
        ) { DatePicker(state) }
    }
}
