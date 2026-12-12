package com.reading.alertpdf.feature.reminders.domain.usecase

import com.reading.alertpdf.feature.reminders.domain.repository.ReminderRepository
import com.reading.alertpdf.feature.reminders.domain.scheduler.ReminderScheduler
import javax.inject.Inject

internal class CancelReminderUseCase @Inject constructor(
    private val repository: ReminderRepository,
    private val scheduler: ReminderScheduler
) {
    suspend operator fun invoke(reminderId: Long) {
        scheduler.cancel(reminderId)
        repository.deleteById(reminderId)
    }
}