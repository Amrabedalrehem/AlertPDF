package com.reading.alertpdf.feature.library.domain.usecase

import com.reading.alertpdf.core.common.result.AppResult
import com.reading.alertpdf.feature.library.domain.model.AddBookError
import com.reading.alertpdf.feature.library.domain.model.AddBookResult
import com.reading.alertpdf.feature.library.domain.repository.BookRepository
import javax.inject.Inject

internal class AddBookUseCase @Inject constructor(
    private val repository: BookRepository
) {
    suspend operator fun invoke(sourceUri: String): AppResult<AddBookResult, AddBookError> =
        repository.addBook(sourceUri)
}