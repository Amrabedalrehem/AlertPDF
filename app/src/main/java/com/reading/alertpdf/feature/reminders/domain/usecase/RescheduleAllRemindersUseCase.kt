package com.reading.alertpdf.feature.reminders.domain.usecase

import com.reading.alertpdf.feature.reminders.domain.model.ReminderStatus
import com.reading.alertpdf.feature.reminders.domain.repository.ReminderRepository
import com.reading.alertpdf.feature.reminders.domain.scheduler.ReminderScheduler
import javax.inject.Inject

internal class RescheduleAllRemindersUseCase @Inject constructor(
    private val repository: ReminderRepository,
    private val scheduler: ReminderScheduler
) {
    suspend operator fun invoke() {
        val pendingReminders = repository.getByStatus(ReminderStatus.PENDING)
        pendingReminders.forEach { reminder ->
            scheduler.schedule(
                reminderId = reminder.id,
                triggerAt = reminder.triggerAt
            )
        }
    }
}