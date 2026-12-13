package com.reading.alertpdf.feature.highlight.domain.model

import java.time.Instant

 internal data class HighlightRect(
    val page: Int,
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
)

internal data class BookHighlight(
    val id: Long,
    val bookId: Long,
    val rects: List<HighlightRect>,
    val text: String,
    val color: HighlightColor,
    val createdAt: Instant
) {
    val startPage: Int get() = rects.minOfOrNull { it.page } ?: 0
}