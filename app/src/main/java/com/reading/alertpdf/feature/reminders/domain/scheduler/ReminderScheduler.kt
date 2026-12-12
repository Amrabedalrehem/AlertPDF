package com.reading.alertpdf.feature.reminders.domain.scheduler

internal interface ReminderScheduler {
    fun schedule(reminderId: Long, triggerAt: Long)
    fun cancel(reminderId: Long)
}