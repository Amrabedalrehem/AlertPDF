package com.reading.alertpdf.feature.comment.data.mapper

import com.reading.alertpdf.feature.comment.data.local.CommentEntity
import com.reading.alertpdf.feature.comment.domain.model.BookComment

internal fun CommentEntity.toDomain(): BookComment = BookComment(
    id = id,
    bookId = bookId,
    page = page,
    highlightId = highlightId,
    anchorX = anchorX,
    anchorY = anchorY,
    textNote = textNote,
    voiceFilePath = voiceFilePath,
    voiceDurationMs = voiceDurationMs,
    createdAt = createdAt
)
