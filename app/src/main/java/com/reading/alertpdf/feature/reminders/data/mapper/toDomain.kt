package com.reading.alertpdf.feature.reminders.data.mapper

import com.reading.alertpdf.feature.reminders.data.local.ReminderEntity
import com.reading.alertpdf.feature.reminders.domain.model.Reminder
import com.reading.alertpdf.feature.reminders.domain.model.ReminderStatus

internal fun ReminderEntity.toDomain(): Reminder = Reminder(
    id = id,
    highlightId = highlightId,
    triggerAt = triggerAt,
    status = runCatching { ReminderStatus.valueOf(status) }.getOrDefault(ReminderStatus.PENDING),
    createdAt = createdAt
)

internal fun Reminder.toEntity(): ReminderEntity = ReminderEntity(
    id = id,
    highlightId = highlightId,
    triggerAt = triggerAt,
    status = status.name,
    createdAt = createdAt
)