package com.reading.alertpdf.feature.library.domain.model

internal sealed interface AddBookResult {
    data object Added : AddBookResult
    data class AlreadyExists(val bookId: Long) : AddBookResult
}
