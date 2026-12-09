package com.reading.alertpdf.feature.library.presentation.library

import com.reading.alertpdf.feature.library.domain.model.AddBookError
import com.reading.alertpdf.feature.library.domain.model.Book

internal data class LibraryState(
    val books: List<Book> = emptyList(),
    val isLoading: Boolean = true,
    val loadFailed: Boolean = false,
    val isAdding: Boolean = false,
    val pendingDeleteId: Long? = null
)

internal sealed interface LibraryIntent {
    data object AddPdfClicked : LibraryIntent
    data class PdfPicked(val uri: String?) : LibraryIntent
    data class BookClicked(val bookId: Long) : LibraryIntent
    data class ContinueClicked(val bookId: Long) : LibraryIntent
    data class DeleteClicked(val bookId: Long) : LibraryIntent
    data object DeleteConfirmed : LibraryIntent
    data object DeleteDismissed : LibraryIntent
    data object RetryClicked : LibraryIntent
}

internal sealed interface LibraryEffect {
    data object OpenPdfPicker : LibraryEffect
    data class NavigateToDetails(val bookId: Long) : LibraryEffect
    data class OpenReader(val bookId: Long) : LibraryEffect
    data class ShowAddError(val error: AddBookError) : LibraryEffect
}