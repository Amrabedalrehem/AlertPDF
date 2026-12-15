package com.reading.alertpdf.feature.library.domain.model


import java.time.Instant
import java.time.LocalDate

internal data class Book(
    val id: Long,
    val title: String,
    val filePath: String,
    val pageCount: Int,
    val addedAt: Instant,
    val lastOpenedPage: Int = 0,
    val confirmedPage: Int = 0,
    val targetDate: LocalDate? = null,
    val lastReadAt: Instant? = null,
    val isProtected: Boolean = false
) {
    val progress: Float
        get() = if (pageCount > 0) (confirmedPage.toFloat() / pageCount).coerceIn(0f, 1f) else 0f

    val remainingPages: Int
        get() = (pageCount - confirmedPage).coerceAtLeast(0)
}