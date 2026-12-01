package com.budgetflow.app.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.budgetflow.app.MainActivity
import com.budgetflow.app.R
import com.budgetflow.app.data.SettingsRepository
import com.budgetflow.app.i18n.tr
import com.budgetflow.app.util.formatMoney
import java.time.YearMonth

/**
 * Envoie une notification quand les dépenses du mois franchissent 50 %, 75 % puis 100 % du budget.
 * Chaque palier n'est notifié qu'une fois par mois.
 */
class BudgetAlertManager(
    private val context: Context,
    private val settings: SettingsRepository,
) {
    companion object {
        const val CHANNEL_ID = "budget_alerts"
        private val LEVELS = listOf(50, 75, 100)
    }

    fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.channel_budget_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply { description = context.getString(R.string.channel_budget_desc) }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    suspend fun onMonthlyTotalChanged(month: YearMonth, spentCents: Long) {
        val s = settings.current()
        if (s.monthlyBudgetCents <= 0) return
        val percent = (spentCents * 100 / s.monthlyBudgetCents).toInt()
        val reached = LEVELS.lastOrNull { percent >= it } ?: 0
        val key = month.toString()
        val last = settings.lastAlertLevel(key)

        when {
            reached > last -> {
                settings.setAlertLevel(key, reached)
                if (s.notificationsEnabled) notify(reached, spentCents, s.monthlyBudgetCents)
            }
            // Budget augmenté ou dépense supprimée : on redescend le palier pour pouvoir re-alerter
            reached < last -> settings.setAlertLevel(key, reached)
        }
    }

    private fun notify(level: Int, spent: Long, budget: Long) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return

        val (title, text) = when (level) {
            100 -> tr("Budget dépassé 🚨", "Budget exceeded 🚨") to
                tr(
                    "Vous avez dépensé ${formatMoney(spent)} sur ${formatMoney(budget)} ce mois-ci.",
                    "You have spent ${formatMoney(spent)} of ${formatMoney(budget)} this month.",
                )
            75 -> tr("75 % du budget atteint ⚠️", "75% of your budget used ⚠️") to
                tr(
                    "Il vous reste ${formatMoney(budget - spent)} jusqu'à la fin du mois.",
                    "You have ${formatMoney(budget - spent)} left until the end of the month.",
                )
            else -> tr("La moitié du budget est utilisée", "Half of your budget is used") to
                tr(
                    "${formatMoney(spent)} dépensés sur ${formatMoney(budget)}. Gardez le cap !",
                    "${formatMoney(spent)} spent of ${formatMoney(budget)}. Keep it up!",
                )
        }

        val intent = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFF2563EB.toInt())
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(intent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(1000 + level, notification)
    }
}
