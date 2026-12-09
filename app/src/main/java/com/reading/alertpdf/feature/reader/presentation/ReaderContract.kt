package com.reading.alertpdf.feature.reader.presentation

import com.reading.alertpdf.feature.library.domain.model.Book



internal const val EXTRA_BOOK_ID = "book_id"

internal data class ReaderState(
    val isLoading: Boolean = true,
    val book: Book? = null,
    val notFound: Boolean = false,
    val currentPage: Int = 0
)

internal sealed interface ReaderIntent {
    data class PageChanged(val page: Int) : ReaderIntent
    data object ConfirmClicked : ReaderIntent
    data object Stopped : ReaderIntent
}

internal sealed interface ReaderEffect {
    data class PageConfirmed(val page: Int) : ReaderEffect
}