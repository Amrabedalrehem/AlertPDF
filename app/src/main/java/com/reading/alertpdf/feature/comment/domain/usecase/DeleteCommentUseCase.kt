package com.reading.alertpdf.feature.comment.domain.usecase

import com.reading.alertpdf.feature.comment.domain.repository.CommentRepository
import javax.inject.Inject

internal class DeleteCommentUseCase @Inject constructor(
    private val repository: CommentRepository
) {
    suspend operator fun invoke(commentId: Long) {
        repository.deleteComment(commentId)
    }
}
