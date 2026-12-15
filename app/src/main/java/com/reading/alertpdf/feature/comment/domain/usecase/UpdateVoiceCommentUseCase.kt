package com.reading.alertpdf.feature.comment.domain.usecase

import com.reading.alertpdf.feature.comment.domain.repository.CommentRepository
import javax.inject.Inject

internal class UpdateVoiceCommentUseCase @Inject constructor(
    private val repository: CommentRepository
) {
    suspend operator fun invoke(
        commentId: Long,
        voiceFilePath: String,
        voiceDurationMs: Long
    ): Boolean {
        if (voiceFilePath.isBlank()) return false
        repository.updateVoice(commentId, voiceFilePath, voiceDurationMs)
        return true
    }
}
