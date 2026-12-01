package com.budgetflow.app.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import java.time.LocalDate

/**
 * Une dépense. Le montant est stocké en centimes (Long) pour éviter
 * toute erreur d'arrondi liée aux nombres à virgule flottante.
 */
@Entity(tableName = "expenses", indices = [Index("date")])
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "amount_cents") val amountCents: Long,
    val category: Category,
    val date: LocalDate,
    val description: String,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
)

class Converters {
    @TypeConverter fun fromDate(value: LocalDate): Long = value.toEpochDay()
    @TypeConverter fun toDate(value: Long): LocalDate = LocalDate.ofEpochDay(value)
    @TypeConverter fun fromCategory(value: Category): String = value.key
    @TypeConverter fun toCategory(value: String): Category = Category.fromKey(value)
    @TypeConverter fun fromFrequency(value: SavingFrequency): String = value.key
    @TypeConverter fun toFrequency(value: String): SavingFrequency = SavingFrequency.fromKey(value)
}
