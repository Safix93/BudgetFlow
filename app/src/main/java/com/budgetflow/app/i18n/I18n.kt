package com.budgetflow.app.i18n

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale

/** Langue choisie dans les Réglages. SYSTEM suit la langue du téléphone. */
enum class AppLanguage { SYSTEM, FR, EN }

/** Langue réellement affichée. */
enum class Lang { FR, EN }

/**
 * Traduction de l'application (français / anglais).
 *
 * Les textes s'écrivent directement dans le code avec [tr] : `tr("Ajouter", "Add")`.
 * La langue est un état Compose : changer de langue recompose immédiatement l'interface.
 */
object I18n {
    private val _lang = MutableStateFlow(systemLang())
    /** Flux de la langue, pour recalculer les textes produits hors de l'interface (conseils…). */
    val langFlow: StateFlow<Lang> = _lang

    var lang by mutableStateOf(_lang.value)
        private set

    fun apply(choice: AppLanguage) {
        val l = when (choice) {
            AppLanguage.FR -> Lang.FR
            AppLanguage.EN -> Lang.EN
            AppLanguage.SYSTEM -> systemLang()
        }
        lang = l
        _lang.value = l
    }

    /** Format des nombres, montants et dates : 1 234,50 € (FR) ou €1,234.50 (EN). */
    val locale: Locale get() = if (lang == Lang.EN) Locale.UK else Locale.FRANCE

    private fun systemLang(): Lang =
        if (Locale.getDefault().language == "fr") Lang.FR else Lang.EN
}

/** Texte traduit : français puis anglais. */
fun tr(fr: String, en: String): String = if (I18n.lang == Lang.EN) en else fr
