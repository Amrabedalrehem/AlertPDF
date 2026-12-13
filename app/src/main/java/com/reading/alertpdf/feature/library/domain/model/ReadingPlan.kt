package com.reading.alertpdf.feature.library.domain.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit

internal sealed interface ReadingPlan {
     data object Finished : ReadingPlan

     data object NoTarget : ReadingPlan

     data class Overdue(val daysOverdue: Int) : ReadingPlan

    data class OnTrack(val pagesPerDay: Int, val daysLeft: Int) : ReadingPlan
}

internal fun Book.readingPlan(today: LocalDate): ReadingPlan {
    if (remainingPages <= 0) return ReadingPlan.Finished
    val target = targetDate ?: return ReadingPlan.NoTarget

    val daysLeft = ChronoUnit.DAYS.between(today, target).toInt() + 1
    if (daysLeft <= 0) {
        return ReadingPlan.Overdue(daysOverdue = ChronoUnit.DAYS.between(target, today).toInt())
    }
    val pagesPerDay = (remainingPages + daysLeft - 1) / daysLeft
    return ReadingPlan.OnTrack(pagesPerDay = pagesPerDay, daysLeft = daysLeft)
}