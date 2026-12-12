package com.reading.alertpdf.feature.reminders.domain.model

internal data class Reminder(
    val id: Long,
    val highlightId: Long,
    val triggerAt: Long,
    val status: ReminderStatus,
    val createdAt: Long
)