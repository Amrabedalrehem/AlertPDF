package com.reading.alertpdf.feature.library.presentation.reminders

import com.reading.alertpdf.feature.reminders.domain.model.ReminderListItem

internal data class BookRemindersState(
    val isLoading: Boolean = true,
    val bookTitle: String? = null,
    val reminders: List<ReminderListItem> = emptyList()
)

internal sealed interface BookRemindersIntent {
    data object BackClicked : BookRemindersIntent
    data class ReminderClicked(val item: ReminderListItem) : BookRemindersIntent
}

internal sealed interface BookRemindersEffect {
    data object NavigateBack : BookRemindersEffect
    data class OpenReader(val bookId: Long, val highlightId: Long) : BookRemindersEffect
}
