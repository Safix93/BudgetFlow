package com.budgetflow.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.budgetflow.app.data.ThemeMode
import com.budgetflow.app.i18n.I18n
import com.budgetflow.app.ui.BudgetFlowRoot
import com.budgetflow.app.ui.MainViewModel
import com.budgetflow.app.ui.theme.BudgetFlowTheme

class MainActivity : ComponentActivity() {
    private val vm: MainViewModel by viewModels { MainViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        // Garde le splash tant que les préférences (thème) ne sont pas chargées
        splash.setKeepOnScreenCondition { vm.settings.value == null }
        enableEdgeToEdge()

        // Langue choisie dans les Réglages : appliquée dès le chargement des préférences
        lifecycleScope.launch {
            vm.settings.collect { s -> s?.let { I18n.apply(it.language) } }
        }

        setContent {
            val settings by vm.settings.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val dark = when (settings?.themeMode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                else -> systemDark
            }
            BudgetFlowTheme(darkTheme = dark) { BudgetFlowRoot(vm) }
        }
    }
}
