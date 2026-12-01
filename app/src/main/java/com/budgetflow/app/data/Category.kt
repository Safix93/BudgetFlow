package com.budgetflow.app.data

import androidx.compose.ui.graphics.Color
import com.budgetflow.app.i18n.tr

/** Catégories de dépenses. L'identifiant `key` est stocké en base : ne jamais le renommer. */
enum class Category(
    val key: String,
    val emoji: String,
    private val fr: String,
    private val en: String,
    val color: Color,
) {
    FOOD("food", "🍔", "Alimentation", "Food", Color(0xFFF59E0B)),
    TRANSPORT("transport", "🚗", "Transport", "Transport", Color(0xFF3B82F6)),
    HOUSING("housing", "🏠", "Logement", "Housing", Color(0xFF8B5CF6)),
    LEISURE("leisure", "🎮", "Loisirs", "Leisure", Color(0xFFEC4899)),
    SHOPPING("shopping", "🛒", "Shopping", "Shopping", Color(0xFF10B981)),
    HEALTH("health", "❤️", "Santé", "Health", Color(0xFFEF4444)),
    EDUCATION("education", "🎓", "Éducation", "Education", Color(0xFF06B6D4)),
    OTHER("other", "📦", "Autres", "Other", Color(0xFF64748B));

    /** Nom affiché, dans la langue de l'application. */
    val label: String get() = tr(fr, en)

    companion object {
        fun fromKey(key: String): Category = entries.firstOrNull { it.key == key } ?: OTHER
    }
}
