package com.reading.alertpdf.feature.reader.presentation

import com.reading.alertpdf.feature.highlight.domain.model.AddHighlightError
import com.reading.alertpdf.feature.highlight.domain.model.BookHighlight
import com.reading.alertpdf.feature.highlight.domain.model.HighlightColor
import com.reading.alertpdf.feature.highlight.domain.model.HighlightRect
import com.reading.alertpdf.feature.library.domain.model.Book

internal const val EXTRA_BOOK_ID = "book_id"
internal const val EXTRA_HIGHLIGHT_ID = "highlight_id"
internal data class PendingHighlight(val text: String, val rects: List<HighlightRect>)

internal data class ReaderState(
    val isLoading: Boolean = true,
    val book: Book? = null,
    val notFound: Boolean = false,
    val currentPage: Int = 0,
    val highlights: List<BookHighlight> = emptyList(),
    val pendingHighlight: PendingHighlight? = null,
    val selectedHighlightId: Long? = null,
    val isChangingColor: Boolean = false,
    val isConfirmingDelete: Boolean = false
)

internal sealed interface ReaderIntent {
    data class PageChanged(val page: Int) : ReaderIntent
    data object ConfirmClicked : ReaderIntent
    data object Stopped : ReaderIntent

    data class HighlightRequested(val text: String, val rects: List<HighlightRect>) : ReaderIntent
    data class ColorPicked(val color: HighlightColor) : ReaderIntent
    data object ColorPickerDismissed : ReaderIntent

    data class HighlightTapped(val id: Long) : ReaderIntent
    data object HighlightMenuDismissed : ReaderIntent
    data object HighlightChangeColorClicked : ReaderIntent
    data object HighlightChangeColorDismissed : ReaderIntent
    data class HighlightColorSelected(val color: HighlightColor) : ReaderIntent
    data object HighlightDeleteClicked : ReaderIntent
    data object HighlightDeleteDismissed : ReaderIntent
    data object HighlightDeleteConfirmed : ReaderIntent
}

internal sealed interface ReaderEffect {
    data class PageConfirmed(val page: Int) : ReaderEffect
    data class HighlightRejected(val error: AddHighlightError) : ReaderEffect
}