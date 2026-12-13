package com.reading.alertpdf.feature.reminders.domain.model

internal data class ReminderNotificationContent(
    val reminderId: Long,
    val bookId: Long,
    val highlightId: Long,
    val bookTitle: String,
    val page: Int,
    val highlightNumber: Int,
    val text: String
)