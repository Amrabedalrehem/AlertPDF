package com.reading.alertpdf.feature.highlight.domain.usecase

import com.reading.alertpdf.feature.highlight.domain.model.BookHighlight
import com.reading.alertpdf.feature.highlight.domain.repository.HighlightRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

internal class ObserveHighlightsUseCase @Inject constructor(private val repository: HighlightRepository) {
    operator fun invoke(bookId: Long): Flow<List<BookHighlight>> = repository.observeHighlights(bookId)
}