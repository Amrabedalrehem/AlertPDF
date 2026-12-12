package com.reading.alertpdf.feature.reminders.domain.usecase

import com.reading.alertpdf.feature.reminders.domain.model.Reminder
import com.reading.alertpdf.feature.reminders.domain.repository.ReminderRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

internal class GetHighlightReminderUseCase @Inject constructor(
    private val repository: ReminderRepository
) {
    operator fun invoke(highlightId: Long): Flow<Reminder?> =
        repository.observeByHighlightId(highlightId)

    suspend fun getOnce(highlightId: Long): Reminder? =
        repository.getByHighlightId(highlightId)
}