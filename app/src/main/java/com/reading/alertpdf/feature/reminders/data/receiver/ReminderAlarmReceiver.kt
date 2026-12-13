package com.reading.alertpdf.feature.reminders.data.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.reading.alertpdf.feature.reminders.data.scheduler.AlarmReminderScheduler
import com.reading.alertpdf.feature.reminders.domain.notification.ReminderNotifier
import com.reading.alertpdf.feature.reminders.domain.usecase.MarkReminderFiredUseCase
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@AndroidEntryPoint
internal class ReminderAlarmReceiver : BroadcastReceiver() {

    @Inject
    lateinit var markReminderFired: MarkReminderFiredUseCase

    @Inject
    lateinit var notifier: ReminderNotifier

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != AlarmReminderScheduler.ACTION_REMINDER_ALARM) return

        val reminderId = intent.getLongExtra(AlarmReminderScheduler.EXTRA_REMINDER_ID, INVALID_ID)
        if (reminderId <= 0L) return

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                if (!markReminderFired(reminderId)) return@launch
                notifier.show(reminderId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to handle reminder $reminderId", e)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private companion object {
        const val TAG = "ReminderAlarm"
        const val INVALID_ID = -1L
    }
}