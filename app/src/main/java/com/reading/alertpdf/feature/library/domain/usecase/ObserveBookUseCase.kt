package com.reading.alertpdf.feature.library.domain.usecase

import com.reading.alertpdf.feature.library.domain.model.Book
import com.reading.alertpdf.feature.library.domain.repository.BookRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

internal class ObserveBookUseCase @Inject constructor(private val repository: BookRepository) {
    operator fun invoke(bookId: Long): Flow<Book?> = repository.observeBook(bookId)
}