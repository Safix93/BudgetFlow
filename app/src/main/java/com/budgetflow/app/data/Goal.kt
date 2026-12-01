package com.budgetflow.app.data

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

/** Rythme auquel l'utilisateur met de l'argent de côté. `key` est stocké en base : ne pas renommer. */
enum class SavingFrequency(val key: String, val label: String, val unit: String, val unitPlural: String) {
    DAILY("daily", "Chaque jour", "jour", "jours"),
    WEEKLY("weekly", "Chaque semaine", "semaine", "semaines"),
    MONTHLY("monthly", "Chaque mois", "mois", "mois");

    companion object {
        fun fromKey(key: String) = entries.firstOrNull { it.key == key } ?: MONTHLY
    }
}

/** Un objectif d'épargne : atteindre [targetCents] avant [deadline]. */
@Entity(tableName = "goals")
data class Goal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val emoji: String,
    @ColumnInfo(name = "target_cents") val targetCents: Long,
    val deadline: LocalDate,
    val frequency: SavingFrequency,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
)

/** Un versement (montant positif, bouton +) ou un retrait (montant négatif, bouton −). */
@Entity(
    tableName = "goal_movements",
    foreignKeys = [ForeignKey(entity = Goal::class, parentColumns = ["id"], childColumns = ["goal_id"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("goal_id")],
)
data class GoalMovement(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "goal_id") val goalId: Long,
    @ColumnInfo(name = "amount_cents") val amountCents: Long,
    val date: LocalDate,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
)

/** Objectif + somme déjà mise de côté (calculée par la base). */
data class GoalWithProgress(
    @Embedded val goal: Goal,
    @ColumnInfo(name = "saved_cents") val savedCents: Long,
)
