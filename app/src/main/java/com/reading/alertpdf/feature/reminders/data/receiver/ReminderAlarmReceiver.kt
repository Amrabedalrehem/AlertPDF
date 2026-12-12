package com.reading.alertpdf.feature.reminders.data.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.reading.alertpdf.feature.reminders.data.scheduler.AlarmReminderScheduler
import com.reading.alertpdf.feature.reminders.domain.model.ReminderStatus
import com.reading.alertpdf.feature.reminders.domain.repository.ReminderRepository
import com.reading.alertpdf.feature.reminders.domain.usecase.MarkReminderFiredUseCase
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

@AndroidEntryPoint
internal class ReminderAlarmReceiver : BroadcastReceiver() {

    @Inject
    lateinit var reminderRepository: ReminderRepository

    @Inject
    lateinit var markReminderFired: MarkReminderFiredUseCase

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent == null || intent.action != AlarmReminderScheduler.ACTION_REMINDER_ALARM) {
            return
        }
        if (intent.`package` != null && intent.`package` != context.packageName) {
            return
        }

        val reminderId = intent.getLongExtra(AlarmReminderScheduler.EXTRA_REMINDER_ID, INVALID_ID)
        if (reminderId <= 0L) return

        if (!inFlightIds.add(reminderId)) return

        val pendingResult = goAsync()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

        scope.launch {
            try {
                val reminder = reminderRepository.getById(reminderId) ?: return@launch
                if (reminder.status != ReminderStatus.PENDING) return@launch

                val transitioned = markReminderFired(reminderId)
                if (!transitioned) return@launch

             } catch (e: CancellationException) {
                throw e
            } finally {
                inFlightIds.remove(reminderId)
                pendingResult.finish()
            }
        }
    }

    private companion object {
        const val INVALID_ID = -1L
        val inFlightIds: MutableSet<Long> = ConcurrentHashMap.newKeySet()
    }
}