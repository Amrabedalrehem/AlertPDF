package com.reading.alertpdf.feature.library.domain.model

internal sealed interface AddBookResult {
    val bookId: Long

    data class Added(override val bookId: Long) : AddBookResult
    data class AlreadyExists(override val bookId: Long) : AddBookResult
}
