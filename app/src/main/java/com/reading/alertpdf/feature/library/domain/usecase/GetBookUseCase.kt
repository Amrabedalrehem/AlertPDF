package com.reading.alertpdf.feature.library.domain.usecase

import com.reading.alertpdf.feature.library.domain.model.Book
import com.reading.alertpdf.feature.library.domain.repository.BookRepository
import javax.inject.Inject

internal class GetBookUseCase @Inject constructor(
    private val repository: BookRepository,
) {
    suspend operator fun invoke(bookId: Long): Book? = repository.getBook(bookId)
}
