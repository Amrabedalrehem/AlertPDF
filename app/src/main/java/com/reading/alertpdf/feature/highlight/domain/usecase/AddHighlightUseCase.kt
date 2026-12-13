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
        val overlapping = existing.firstOrNull { overlaps(it.rects, rects) }
        if (overlapping != null) {
            if (overlapping.color == color) {
                return AppResult.Failure(AddHighlightError.Duplicate)
            }
            repository.changeColor(overlapping.id, color)
            return AppResult.Success(Unit)
        }

        repository.addHighlight(bookId, rects, text, color)

        return AppResult.Success(Unit)
    }

    private fun overlaps(first: List<HighlightRect>, second: List<HighlightRect>): Boolean =
        first.any { a -> second.any { b -> rectsOverlap(a, b) } }

    private fun rectsOverlap(a: HighlightRect, b: HighlightRect): Boolean {
        if (a.page != b.page) return false
        val horizontalOverlap = minOf(a.left, a.right) < maxOf(b.left, b.right) &&
            minOf(b.left, b.right) < maxOf(a.left, a.right)
        val verticalOverlap = minOf(a.top, a.bottom) < maxOf(b.top, b.bottom) &&
            minOf(b.top, b.bottom) < maxOf(a.top, a.bottom)
        return horizontalOverlap && verticalOverlap
    }
}