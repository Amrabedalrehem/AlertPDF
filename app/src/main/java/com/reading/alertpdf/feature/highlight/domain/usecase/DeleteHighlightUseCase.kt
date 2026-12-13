package com.reading.alertpdf.feature.highlight.domain.usecase

import com.reading.alertpdf.feature.highlight.domain.repository.HighlightRepository
import javax.inject.Inject

internal class DeleteHighlightUseCase @Inject constructor(private val repository: HighlightRepository) {
    suspend operator fun invoke(highlightId: Long) = repository.deleteHighlight(highlightId)
}