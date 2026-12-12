package com.reading.alertpdf.feature.reminders.domain.usecase

import com.reading.alertpdf.feature.reminders.domain.model.ReminderStatus
import com.reading.alertpdf.feature.reminders.domain.repository.ReminderRepository
import javax.inject.Inject

internal class MarkReminderFiredUseCase @Inject constructor(
    private val repository: ReminderRepository
) {
    suspend operator fun invoke(reminderId: Long): Boolean =
        repository.updateStatusIfMatches(
            id = reminderId,
            expectedStatus = ReminderStatus.PENDING,
            newStatus = ReminderStatus.FIRED
        )
}