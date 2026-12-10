package com.reading.alertpdf.feature.highlight.data.repository

import com.reading.alertpdf.feature.highlight.data.local.HighlightDao
import com.reading.alertpdf.feature.highlight.data.mapper.newHighlightEntity
import com.reading.alertpdf.feature.highlight.data.mapper.toDomain
import com.reading.alertpdf.feature.highlight.domain.model.BookHighlight
import com.reading.alertpdf.feature.highlight.domain.model.HighlightColor
import com.reading.alertpdf.feature.highlight.domain.model.HighlightRect
import com.reading.alertpdf.feature.highlight.domain.repository.HighlightRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class HighlightRepositoryImpl @Inject constructor(
    private val dao: HighlightDao
) : HighlightRepository {

    override fun observeHighlights(bookId: Long): Flow<List<BookHighlight>> =
        dao.observeByBook(bookId).map { list -> list.map { it.toDomain() } }

    override suspend fun addHighlight(
        bookId: Long,
        rects: List<HighlightRect>,
        text: String,
        color: HighlightColor
    ) {
        dao.insert(newHighlightEntity(bookId, rects, text, color, System.currentTimeMillis()))
    }

    override suspend fun deleteHighlight(highlightId: Long) = dao.deleteById(highlightId)

    override suspend fun changeColor(highlightId: Long, color: HighlightColor) =
        dao.updateColor(highlightId, color.toStorageKey())
}