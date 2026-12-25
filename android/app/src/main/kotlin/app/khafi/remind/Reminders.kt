package app.khafi.remind

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import app.khafi.MainActivity
import app.khafi.R
import app.khafi.data.Settings
import app.khafi.khafi
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.ZonedDateTime

/** One gentle nudge a day. It only needs to be near the time, so no exact alarm. */
object Reminders {
    private const val CHANNEL = "daily"
    private const val WINDOW_MS = 10 * 60_000L

    fun schedule(context: Context, settings: Settings) {
        val alarms = context.getSystemService(AlarmManager::class.java)
        val intent = PendingIntent.getBroadcast(
            context, 0, Intent(context, ReminderReceiver::class.java).setAction(ReminderReceiver.ACTION),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        alarms.cancel(intent)
        if (settings.reminder) {
            alarms.setWindow(AlarmManager.RTC_WAKEUP, next(ZonedDateTime.now(), settings.reminderMinute), WINDOW_MS, intent)
        }
    }

    internal fun next(now: ZonedDateTime, minute: Int): Long {
        val today = now.with(LocalTime.of(minute / 60, minute % 60))
        return (if (today.isAfter(now)) today else today.plusDays(1)).toInstant().toEpochMilli()
    }

    fun show(context: Context) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED &&
            android.os.Build.VERSION.SDK_INT >= 33
        ) return
        val manager = NotificationManagerCompat.from(context)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL, context.getString(R.string.reminder_channel), NotificationManager.IMPORTANCE_DEFAULT),
        )
        val open = PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        manager.notify(
            1,
            NotificationCompat.Builder(context, CHANNEL)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(context.getString(R.string.reminder_title))
                .setContentText(context.getString(R.string.reminder_text))
                .setContentIntent(open)
                .setAutoCancel(true)
                .build(),
        )
    }
}

/** Fires the reminder, and sets it again after a restart or a clock change. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.khafi
        val done = goAsync()
        app.scope.launch {
            try {
                val settings = app.settings.settings.filterNotNull().first()
                if (intent.action == ACTION && settings.reminder) Reminders.show(context)
                Reminders.schedule(context, settings)
            } finally {
                done.finish()
            }
        }
    }

    companion object {
        const val ACTION = "app.khafi.REMIND"
    }
}
