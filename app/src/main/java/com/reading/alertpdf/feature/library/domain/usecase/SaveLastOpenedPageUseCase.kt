package com.reading.alertpdf.feature.library.domain.usecase

import com.reading.alertpdf.feature.library.domain.repository.BookRepository
import javax.inject.Inject

internal class SaveLastOpenedPageUseCase @Inject constructor(
    private val repository: BookRepository,
) {
    suspend operator fun invoke(bookId: Long, page: Int) =
        repository.saveLastOpenedPage(bookId, page)
}
