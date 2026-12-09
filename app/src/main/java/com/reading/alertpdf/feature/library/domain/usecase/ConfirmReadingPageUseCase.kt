package com.reading.alertpdf.feature.library.domain.usecase

import com.reading.alertpdf.feature.library.domain.repository.BookRepository
import javax.inject.Inject

internal class ConfirmReadingPageUseCase @Inject constructor(
    private val repository: BookRepository
) {
      suspend operator fun invoke(bookId: Long, page: Int): Int? {
        val book = repository.getBook(bookId) ?: return null
        val confirmed = page.coerceIn(0, book.pageCount)
        repository.updateConfirmedPage(bookId, confirmed)
        return confirmed
    }
}