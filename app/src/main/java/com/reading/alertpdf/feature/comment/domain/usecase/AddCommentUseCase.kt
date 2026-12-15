package com.reading.alertpdf.feature.comment.domain.usecase

import com.reading.alertpdf.feature.comment.domain.repository.CommentRepository
import javax.inject.Inject

internal class AddCommentUseCase @Inject constructor(
    private val repository: CommentRepository
) {
    suspend operator fun invoke(
        bookId: Long,
        page: Int,
        highlightId: Long? = null,
        anchorX: Float? = null,
        anchorY: Float? = null,
        textNote: String? = null,
        voiceFilePath: String? = null,
        voiceDurationMs: Long = 0L
    ): Long? {
        val cleanedText = textNote?.trim()?.takeIf { it.isNotEmpty() }
        val cleanedVoice = voiceFilePath?.takeIf { it.isNotBlank() }
        if (cleanedText == null && cleanedVoice == null) return null
        return repository.addComment(
            bookId = bookId,
            page = page,
            highlightId = highlightId,
            anchorX = anchorX,
            anchorY = anchorY,
            textNote = cleanedText,
            voiceFilePath = cleanedVoice,
            voiceDurationMs = voiceDurationMs
        )
    }
}
