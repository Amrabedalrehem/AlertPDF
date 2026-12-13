package com.reading.alertpdf.feature.reminders.domain.usecase

import com.reading.alertpdf.feature.reminders.domain.model.ReminderStatus
import com.reading.alertpdf.feature.reminders.domain.repository.ReminderRepository
import com.reading.alertpdf.feature.reminders.domain.scheduler.ReminderScheduler
import javax.inject.Inject

internal class SnoozeReminderUseCase @Inject constructor(
    private val repository: ReminderRepository,
    private val scheduler: ReminderScheduler
) {
    suspend operator fun invoke(
        reminderId: Long,
        nowMillis: Long,
        durationMinutes: Long = DEFAULT_SNOOZE_MINUTES
    ): Long? {
        val current = repository.getById(reminderId) ?: return null
        val nextTriggerAt = nowMillis + durationMinutes * 60_000L
        repository.updateTriggerAndStatus(
            id = current.id,
            triggerAt = nextTriggerAt,
            status = ReminderStatus.PENDING
        )
        scheduler.schedule(reminderId = current.id, triggerAt = nextTriggerAt)
        return nextTriggerAt
    }

    companion object {
        const val DEFAULT_SNOOZE_MINUTES = 15L
    }
}