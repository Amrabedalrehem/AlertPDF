package com.reading.alertpdf.feature.reminders.presentation.reminders

import com.reading.alertpdf.feature.reminders.domain.model.ReminderListItem

internal enum class RemindersTab { Upcoming, Finished }

internal data class RemindersState(
    val isLoading: Boolean = true,
    val selectedTab: RemindersTab = RemindersTab.Upcoming,
    val upcoming: List<ReminderListItem> = emptyList(),
    val finished: List<ReminderListItem> = emptyList()
)

internal sealed interface RemindersIntent {
    data class TabSelected(val tab: RemindersTab) : RemindersIntent
    data class ReminderClicked(val item: ReminderListItem) : RemindersIntent
}

internal sealed interface RemindersEffect {
    data class OpenReader(val bookId: Long, val highlightId: Long) : RemindersEffect
}