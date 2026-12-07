package com.reading.alertpdf.feature.library.domain.model

internal data class Book(
    val id: Long,
    val title: String,
    val pageCount: Int,
    val confirmedPage: Int
) {
    val progress: Float
        get() = if (pageCount > 0) (confirmedPage.toFloat() / pageCount).coerceIn(0f, 1f) else 0f

    val remainingPages: Int
        get() = (pageCount - confirmedPage).coerceAtLeast(0)
}