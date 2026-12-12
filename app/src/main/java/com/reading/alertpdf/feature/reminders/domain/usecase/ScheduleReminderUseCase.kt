package com.reading.alertpdf.feature.reminders.domain.usecase

import com.reading.alertpdf.core.common.result.AppResult
import com.reading.alertpdf.feature.reminders.domain.model.Reminder
import com.reading.alertpdf.feature.reminders.domain.model.ReminderStatus
import com.reading.alertpdf.feature.reminders.domain.model.ScheduleReminderError
import com.reading.alertpdf.feature.reminders.domain.repository.ReminderRepository
import com.reading.alertpdf.feature.reminders.domain.scheduler.ReminderScheduler
import javax.inject.Inject

internal class ScheduleReminderUseCase @Inject constructor(
    private val repository: ReminderRepository,
    private val scheduler: ReminderScheduler
) {
    suspend operator fun invoke(
        highlightId: Long,
        triggerAt: Long,
        nowMillis: Long
    ): AppResult<Long, ScheduleReminderError> {
        if (triggerAt <= nowMillis) return AppResult.Failure(ScheduleReminderError.TimeInPast)

        val existing = repository.getByHighlightId(highlightId)
        val reminder = Reminder(
            id = existing?.id ?: 0L,
            highlightId = highlightId,
            triggerAt = triggerAt,
            status = ReminderStatus.PENDING,
            createdAt = existing?.createdAt ?: nowMillis
        )
        val savedId = repository.upsert(reminder)
        val effectiveId = if (savedId > 0L) savedId else reminder.id
        scheduler.schedule(reminderId = effectiveId, triggerAt = triggerAt)
        return AppResult.Success(effectiveId)
    }
}