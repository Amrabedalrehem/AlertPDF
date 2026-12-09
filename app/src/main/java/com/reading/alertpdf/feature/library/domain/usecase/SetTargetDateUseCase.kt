package com.reading.alertpdf.feature.library.domain.usecase

import com.reading.alertpdf.core.common.result.AppResult
import com.reading.alertpdf.feature.library.domain.model.SetTargetDateError
import com.reading.alertpdf.feature.library.domain.repository.BookRepository
import java.time.LocalDate
import javax.inject.Inject

internal class SetTargetDateUseCase @Inject constructor(private val repository: BookRepository) {
    suspend operator fun invoke(
        bookId: Long,
        date: LocalDate?,
        today: LocalDate
    ): AppResult<Unit, SetTargetDateError> {
        if (date != null && date.isBefore(today)) {
            return AppResult.Failure(SetTargetDateError.DateInPast)
        }
        repository.setTargetDate(bookId, date)
        return AppResult.Success(Unit)
    }
}