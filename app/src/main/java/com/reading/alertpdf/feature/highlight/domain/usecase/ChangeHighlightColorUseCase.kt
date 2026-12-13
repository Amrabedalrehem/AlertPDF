package com.reading.alertpdf.feature.highlight.domain.usecase

import com.reading.alertpdf.feature.highlight.domain.model.HighlightColor
import com.reading.alertpdf.feature.highlight.domain.repository.HighlightRepository
import javax.inject.Inject

internal class ChangeHighlightColorUseCase @Inject constructor(private val repository: HighlightRepository) {
    suspend operator fun invoke(highlightId: Long, color: HighlightColor) =
        repository.changeColor(highlightId, color)
}