package com.reading.alertpdf.feature.reminders.data.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.reading.alertpdf.feature.reminders.domain.notification.ReminderNotifier
import com.reading.alertpdf.feature.reminders.domain.usecase.SnoozeReminderUseCase
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@AndroidEntryPoint
internal class ReminderActionReceiver : BroadcastReceiver() {

    @Inject
    lateinit var snoozeReminder: SnoozeReminderUseCase

    @Inject
    lateinit var notifier: ReminderNotifier

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != ACTION_SNOOZE) return
        val reminderId = intent.getLongExtra(EXTRA_REMINDER_ID, -1L)
        if (reminderId <= 0L) return

        notifier.cancel(reminderId)

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                snoozeReminder(reminderId, nowMillis = System.currentTimeMillis())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to snooze reminder $reminderId", e)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private const val TAG = "ReminderAction"
        const val ACTION_SNOOZE = "com.reading.alertpdf.action.REMINDER_SNOOZE"
        const val EXTRA_REMINDER_ID = "extra_reminder_id"
    }
}