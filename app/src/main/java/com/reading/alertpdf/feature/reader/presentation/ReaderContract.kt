package com.reading.alertpdf.feature.reader.presentation

import com.reading.alertpdf.feature.highlight.domain.model.AddHighlightError
import com.reading.alertpdf.feature.highlight.domain.model.BookHighlight
import com.reading.alertpdf.feature.highlight.domain.model.HighlightColor
import com.reading.alertpdf.feature.highlight.domain.model.HighlightRect
import com.reading.alertpdf.feature.library.domain.model.Book

internal const val EXTRA_BOOK_ID = "book_id"

 internal data class PendingHighlight(val text: String, val rects: List<HighlightRect>)

internal data class ReaderState(
    val isLoading: Boolean = true,
    val book: Book? = null,
    val notFound: Boolean = false,
    val currentPage: Int = 0,
    val highlights: List<BookHighlight> = emptyList(),
    val pendingHighlight: PendingHighlight? = null
)

internal sealed interface ReaderIntent {
    data class PageChanged(val page: Int) : ReaderIntent
    data object ConfirmClicked : ReaderIntent
    data object Stopped : ReaderIntent
    data class HighlightRequested(val text: String, val rects: List<HighlightRect>) : ReaderIntent
    data class ColorPicked(val color: HighlightColor) : ReaderIntent
    data object ColorPickerDismissed : ReaderIntent
}

internal sealed interface ReaderEffect {
    data class PageConfirmed(val page: Int) : ReaderEffect
    data class HighlightRejected(val error: AddHighlightError) : ReaderEffect
}