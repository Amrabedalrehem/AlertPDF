package com.reading.alertpdf.feature.comment.domain.usecase

import com.reading.alertpdf.feature.comment.domain.repository.CommentRepository
import javax.inject.Inject

internal class UpdateCommentUseCase @Inject constructor(
    private val repository: CommentRepository
) {
    suspend operator fun invoke(commentId: Long, textNote: String): Boolean {
        val cleaned = textNote.trim()
        if (cleaned.isEmpty()) return false
        repository.updateText(commentId, cleaned)
        return true
    }
}
