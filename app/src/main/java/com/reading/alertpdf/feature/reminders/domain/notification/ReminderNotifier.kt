package com.reading.alertpdf.feature.reminders.domain.notification

internal interface ReminderNotifier {
    suspend fun show(reminderId: Long)
    fun cancel(reminderId: Long)
}
