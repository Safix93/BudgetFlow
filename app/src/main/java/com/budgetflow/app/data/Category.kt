package com.budgetflow.app.data

import androidx.compose.ui.graphics.Color

/** Catégories de dépenses. L'identifiant `key` est stocké en base : ne jamais le renommer. */
enum class Category(
    val key: String,
    val emoji: String,
    val label: String,
    val color: Color,
) {
    FOOD("food", "🍔", "Alimentation", Color(0xFFF59E0B)),
    TRANSPORT("transport", "🚗", "Transport", Color(0xFF3B82F6)),
    HOUSING("housing", "🏠", "Logement", Color(0xFF8B5CF6)),
    LEISURE("leisure", "🎮", "Loisirs", Color(0xFFEC4899)),
    SHOPPING("shopping", "🛒", "Shopping", Color(0xFF10B981)),
    HEALTH("health", "❤️", "Santé", Color(0xFFEF4444)),
    EDUCATION("education", "🎓", "Éducation", Color(0xFF06B6D4)),
    OTHER("other", "📦", "Autres", Color(0xFF64748B));

    companion object {
        fun fromKey(key: String): Category = entries.firstOrNull { it.key == key } ?: OTHER
    }
}
