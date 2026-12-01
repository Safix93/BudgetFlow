package com.budgetflow.app.ui.screens

import com.budgetflow.app.i18n.tr
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Euro
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.budgetflow.app.BuildConfig
import com.budgetflow.app.data.ThemeMode
import com.budgetflow.app.i18n.AppLanguage
import com.budgetflow.app.export.ExportFormat
import com.budgetflow.app.ui.MainViewModel
import com.budgetflow.app.util.centsToInput
import com.budgetflow.app.util.formatMoney
import com.budgetflow.app.util.parseAmountToCents
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(vm: MainViewModel, snackbar: SnackbarHostState) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val s = settings ?: return
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var editBudget by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        vm.setNotifications(granted)
        if (!granted) scope.launch { snackbar.showSnackbar(tr("Autorisez les notifications dans les paramètres Android.", "Allow notifications in Android settings.")) }
    }

    fun onNotificationsToggle(enabled: Boolean) {
        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        else vm.setNotifications(enabled)
    }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
        Modifier
            .widthIn(max = 720.dp)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(tr("Paramètres", "Settings"), style = MaterialTheme.typography.headlineMedium)

        Group("Budget") {
            SettingRow(Icons.Outlined.AccountBalanceWallet, tr("Budget mensuel", "Monthly budget"), formatMoney(s.monthlyBudgetCents), onClick = { editBudget = true })
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SettingRow(Icons.Outlined.Euro, tr("Devise", "Currency"), tr("Euro (€)", "Euro (€)"))
        }

        Group(tr("Apparence", "Appearance")) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                IconBox(Icons.Outlined.DarkMode)
                Spacer(Modifier.width(14.dp))
                Text(tr("Thème", "Theme"), Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            }
            val modes = listOf(ThemeMode.SYSTEM to tr("Système", "System"), ThemeMode.LIGHT to tr("Clair", "Light"), ThemeMode.DARK to tr("Sombre", "Dark"))
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
                modes.forEachIndexed { i, (mode, label) ->
                    SegmentedButton(
                        selected = s.themeMode == mode,
                        onClick = { vm.setTheme(mode) },
                        shape = SegmentedButtonDefaults.itemShape(i, modes.size),
                    ) { Text(label) }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                IconBox(Icons.Outlined.Language)
                Spacer(Modifier.width(14.dp))
                Text(tr("Langue", "Language"), Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            }
            val languages = listOf(
                AppLanguage.SYSTEM to tr("Système", "System"),
                AppLanguage.FR to "Français",
                AppLanguage.EN to "English",
            )
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
                languages.forEachIndexed { i, (language, label) ->
                    SegmentedButton(
                        selected = s.language == language,
                        onClick = { vm.setLanguage(language) },
                        shape = SegmentedButtonDefaults.itemShape(i, languages.size),
                    ) { Text(label) }
                }
            }
        }

        Group(tr("Notifications", "Notifications")) {
            SettingRow(
                Icons.Outlined.Notifications, tr("Alertes budget", "Budget alerts"), tr("À 50 %, 75 % et 100 % du budget", "At 50%, 75% and 100% of your budget"),
                trailing = { Switch(checked = s.notificationsEnabled, onCheckedChange = ::onNotificationsToggle) },
            )
        }

        Group(tr("Export des données", "Data export")) {
            SettingRow(Icons.Outlined.PictureAsPdf, tr("Exporter en PDF", "Export as PDF"), tr("Relevé imprimable", "Printable statement"), onClick = {
                vm.export(ExportFormat.PDF) { context.startActivity(it) }
            })
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SettingRow(Icons.Outlined.TableChart, tr("Exporter en Excel", "Export as Excel"), tr("Fichier .xlsx", ".xlsx file"), onClick = {
                vm.export(ExportFormat.EXCEL) { context.startActivity(it) }
            })
        }

        Group(tr("À propos", "About")) {
            SettingRow(Icons.Outlined.Policy, tr("Confidentialité", "Privacy"), tr("Aucune donnée ne quitte votre téléphone : pas de compte, pas de publicité, pas de connexion Internet.", "No data ever leaves your phone: no account, no ads, no internet connection."))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SettingRow(Icons.Outlined.Code, tr("Code source et mises à jour", "Source code and updates"), tr("Nouvelles versions sur GitHub", "New versions on GitHub"), onClick = {
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.REPO_URL))) }
            })
        }

        Text(
            tr("BudgetFlow ${BuildConfig.VERSION_NAME} · Gratuit et sans publicité", "BudgetFlow ${BuildConfig.VERSION_NAME} · Free and ad-free"),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        Spacer(Modifier.height(72.dp))
    }
    }

    if (editBudget) {
        var text by remember { mutableStateOf(centsToInput(s.monthlyBudgetCents)) }
        val cents = parseAmountToCents(text)
        val error = when {
            cents == null -> tr("Montant invalide", "Invalid amount")
            cents <= 0 -> tr("Le budget doit être supérieur à 0", "Budget must be greater than 0")
            cents > 100_000_000 -> tr("Montant trop élevé", "Amount too high")
            else -> null
        }
        AlertDialog(
            onDismissRequest = { editBudget = false },
            title = { Text(tr("Budget mensuel", "Monthly budget")) },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    suffix = { Text("€") },
                    singleLine = true,
                    isError = error != null,
                    supportingText = { error?.let { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
            },
            confirmButton = {
                TextButton(enabled = error == null, onClick = {
                    vm.setBudget(cents!!)
                    editBudget = false
                }) { Text(tr("Enregistrer", "Save")) }
            },
            dismissButton = { TextButton(onClick = { editBudget = false }) { Text(tr("Annuler", "Cancel")) } },
        )
    }
}

@Composable
private fun Group(title: String, content: @Composable () -> Unit) {
    Column {
        Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
        Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column { content() }
        }
    }
}

@Composable
private fun IconBox(icon: ImageVector) {
    Box(
        Modifier.size(38.dp).clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, tint = MaterialTheme.colorScheme.primary) }
}

@Composable
private fun SettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val base = Modifier.fillMaxWidth()
    Row(
        (if (onClick != null) base.clickable(onClick = onClick) else base).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBox(icon)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            subtitle?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        trailing?.invoke()
    }
}
