package com.reading.alertpdf.feature.reminders.data.local

 internal data class ReminderItemRow(
    val reminderId: Long,
    val highlightId: Long,
    val triggerAt: Long,
    val status: String,
    val text: String,
    val color: String,
    val startPage: Int,
    val bookId: Long,
    val bookTitle: String
)