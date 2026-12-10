package com.reading.alertpdf.feature.highlight.domain.repository

import com.reading.alertpdf.feature.highlight.domain.model.BookHighlight
import com.reading.alertpdf.feature.highlight.domain.model.HighlightColor
import com.reading.alertpdf.feature.highlight.domain.model.HighlightRect
import kotlinx.coroutines.flow.Flow

internal interface HighlightRepository {
    fun observeHighlights(bookId: Long): Flow<List<BookHighlight>>
    suspend fun addHighlight(bookId: Long, rects: List<HighlightRect>, text: String, color: HighlightColor)
    suspend fun deleteHighlight(highlightId: Long)
    suspend fun changeColor(highlightId: Long, color: HighlightColor)
}