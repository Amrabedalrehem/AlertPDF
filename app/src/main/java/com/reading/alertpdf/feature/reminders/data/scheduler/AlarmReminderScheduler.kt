package com.reading.alertpdf.feature.reminders.data.scheduler

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.net.toUri
import com.reading.alertpdf.MainActivity
import com.reading.alertpdf.feature.reminders.data.receiver.ReminderAlarmReceiver
import com.reading.alertpdf.feature.reminders.domain.scheduler.ReminderScheduler
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class AlarmReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) : ReminderScheduler {

    private val alarmManager: AlarmManager by lazy {
        context.getSystemService(AlarmManager::class.java)
    }

    override fun schedule(reminderId: Long, triggerAt: Long) {
        val pendingIntent = createAlarmPendingIntent(
            reminderId = reminderId,
            flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        ) ?: return

        val canScheduleExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                alarmManager.canScheduleExactAlarms()

        try {
            if (canScheduleExact) {
                 val showIntent = createShowPendingIntent(reminderId)
                alarmManager.setAlarmClock(
                    AlarmManager.AlarmClockInfo(triggerAt, showIntent),
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
            }
        } catch (_: SecurityException) {
             alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        }
    }

    override fun cancel(reminderId: Long) {
        val existing = createAlarmPendingIntent(
            reminderId = reminderId,
            flags = PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        alarmManager.cancel(existing)
        existing.cancel()
    }

    private fun createShowPendingIntent(reminderId: Long): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            toRequestCode(reminderId),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun createAlarmPendingIntent(reminderId: Long, flags: Int): PendingIntent? {
         val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            action = ACTION_REMINDER_ALARM
            data = "alertpdf://reminder/$reminderId".toUri()
            putExtra(EXTRA_REMINDER_ID, reminderId)
        }
        return PendingIntent.getBroadcast(context, toRequestCode(reminderId), intent, flags)
    }

    internal companion object {
        const val ACTION_REMINDER_ALARM = "com.reading.alertpdf.action.REMINDER_ALARM"
        const val EXTRA_REMINDER_ID = "extra_reminder_id"

        internal fun toRequestCode(reminderId: Long): Int {
            val mixed = reminderId xor (reminderId ushr 32)
            val positive = mixed and 0x7FFF_FFFFL
            return if (positive == 0L) 1 else positive.toInt()
        }
    }
}