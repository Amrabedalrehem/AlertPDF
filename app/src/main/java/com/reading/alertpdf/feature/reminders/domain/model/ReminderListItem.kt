package com.reading.alertpdf.feature.reminders.domain.model

import com.reading.alertpdf.feature.highlight.domain.model.HighlightColor

internal data class ReminderListItem(
    val reminderId: Long,
    val highlightId: Long,
    val bookId: Long,
    val bookTitle: String,
    val page: Int,
    val text: String,
    val color: HighlightColor,
    val triggerAt: Long,
    val status: ReminderStatus
)