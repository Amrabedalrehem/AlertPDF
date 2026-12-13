package com.reading.alertpdf.feature.reminders.domain.repository

import com.reading.alertpdf.feature.reminders.domain.model.ReminderNotificationContent

internal interface ReminderContentRepository {
      suspend fun getContent(reminderId: Long): ReminderNotificationContent?
}