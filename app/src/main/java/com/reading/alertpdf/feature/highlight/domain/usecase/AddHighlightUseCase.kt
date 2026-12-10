package com.reading.alertpdf.feature.highlight.domain.usecase

import com.reading.alertpdf.core.common.result.AppResult
import com.reading.alertpdf.feature.highlight.domain.model.AddHighlightError
import com.reading.alertpdf.feature.highlight.domain.model.HighlightColor
import com.reading.alertpdf.feature.highlight.domain.model.HighlightRect
import com.reading.alertpdf.feature.highlight.domain.repository.HighlightRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.first

internal class AddHighlightUseCase @Inject constructor(private val repository: HighlightRepository) {
    suspend operator fun invoke(
        bookId: Long,
        rects: List<HighlightRect>,
        text: String,
        color: HighlightColor
    ): AppResult<Unit, AddHighlightError> {

        if (rects.isEmpty()) return AppResult.Failure(AddHighlightError.EmptySelection)

        val existing = repository.observeHighlights(bookId).first()

        if (existing.any { it.rects == rects }) return AppResult.Failure(AddHighlightError.Duplicate)

        repository.addHighlight(bookId, rects, text, color)

        return AppResult.Success(Unit)
    }
}