package com.reading.alertpdf.feature.reminders.presentation.components

import androidx.annotation.StringRes
import com.reading.alertpdf.R
import java.time.ZonedDateTime

internal enum class QuickReminderOption(@StringRes val labelRes: Int) {
    InOneHour(R.string.reminder_quick_hour),
    Tonight(R.string.reminder_quick_tonight),
    Tomorrow(R.string.reminder_quick_tomorrow),
    NextWeek(R.string.reminder_quick_next_week);

    fun resolve(now: ZonedDateTime): ZonedDateTime = when (this) {
        InOneHour -> now.plusHours(1).withSecond(0).withNano(0)
        Tonight -> now.toLocalDate().atTime(TONIGHT_HOUR, 0).atZone(now.zone)
        Tomorrow -> now.toLocalDate().plusDays(1).atTime(MORNING_HOUR, 0).atZone(now.zone)
        NextWeek -> now.toLocalDate().plusDays(7).atTime(MORNING_HOUR, 0).atZone(now.zone)
    }

     fun isAvailable(now: ZonedDateTime): Boolean = resolve(now).isAfter(now.plusMinutes(1))

    private companion object {
        const val TONIGHT_HOUR = 21
        const val MORNING_HOUR = 9
    }
}