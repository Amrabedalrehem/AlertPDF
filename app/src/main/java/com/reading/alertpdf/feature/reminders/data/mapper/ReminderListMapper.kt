package com.reading.alertpdf.feature.reminders.data.mapper


import com.reading.alertpdf.feature.highlight.domain.model.HighlightColor
import com.reading.alertpdf.feature.reminders.data.local.ReminderItemRow
import com.reading.alertpdf.feature.reminders.domain.model.ReminderListItem
import com.reading.alertpdf.feature.reminders.domain.model.ReminderStatus

internal fun ReminderItemRow.toDomain(): ReminderListItem = ReminderListItem(
    reminderId = reminderId,
    highlightId = highlightId,
    bookId = bookId,
    bookTitle = bookTitle,
    page = startPage + 1,
    text = text,
    color = HighlightColor.fromKey(color),
    triggerAt = triggerAt,
    status = runCatching { ReminderStatus.valueOf(status) }.getOrDefault(ReminderStatus.PENDING)
)