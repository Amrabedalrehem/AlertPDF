package com.reading.alertpdf.feature.comment.domain.model

internal data class BookComment(
    val id: Long,
    val bookId: Long,
    val page: Int,
    val highlightId: Long?,
    val anchorX: Float?,
    val anchorY: Float?,
    val textNote: String?,
    val voiceFilePath: String?,
    val voiceDurationMs: Long,
    val createdAt: Long
)
