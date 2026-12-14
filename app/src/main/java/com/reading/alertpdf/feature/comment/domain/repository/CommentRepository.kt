package com.reading.alertpdf.feature.comment.domain.repository

import com.reading.alertpdf.feature.comment.domain.model.BookComment
import kotlinx.coroutines.flow.Flow

internal interface CommentRepository {
    fun observeByBook(bookId: Long): Flow<List<BookComment>>
    suspend fun addComment(
        bookId: Long,
        page: Int,
        highlightId: Long?,
        anchorX: Float?,
        anchorY: Float?,
        textNote: String?,
        voiceFilePath: String?,
        voiceDurationMs: Long
    ): Long
    suspend fun updateText(commentId: Long, textNote: String)
    suspend fun updateVoice(commentId: Long, voiceFilePath: String, voiceDurationMs: Long)
    suspend fun deleteComment(commentId: Long)
}
