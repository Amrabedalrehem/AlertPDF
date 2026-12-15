package com.reading.alertpdf.feature.comment.data.repository

import com.reading.alertpdf.core.common.di.IoDispatcher
import com.reading.alertpdf.feature.comment.data.local.CommentDao
import com.reading.alertpdf.feature.comment.data.local.CommentEntity
import com.reading.alertpdf.feature.comment.data.mapper.toDomain
import com.reading.alertpdf.feature.comment.domain.model.BookComment
import com.reading.alertpdf.feature.comment.domain.repository.CommentRepository
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

internal class CommentRepositoryImpl @Inject constructor(
    private val dao: CommentDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : CommentRepository {

    override fun observeByBook(bookId: Long): Flow<List<BookComment>> =
        dao.observeByBook(bookId).map { list -> list.map { it.toDomain() } }

    override suspend fun addComment(
        bookId: Long,
        page: Int,
        highlightId: Long?,
        anchorX: Float?,
        anchorY: Float?,
        textNote: String?,
        voiceFilePath: String?,
        voiceDurationMs: Long
    ): Long = dao.insert(
        CommentEntity(
            bookId = bookId,
            page = page,
            highlightId = highlightId,
            anchorX = anchorX,
            anchorY = anchorY,
            textNote = textNote,
            voiceFilePath = voiceFilePath,
            voiceDurationMs = voiceDurationMs,
            createdAt = System.currentTimeMillis()
        )
    )

    override suspend fun updateText(commentId: Long, textNote: String) {
        dao.updateText(id = commentId, textNote = textNote)
    }

    override suspend fun updateVoice(
        commentId: Long,
        voiceFilePath: String,
        voiceDurationMs: Long
    ) {
        val oldPath = dao.getById(commentId)?.voiceFilePath
        dao.updateVoice(id = commentId, voiceFilePath = voiceFilePath, voiceDurationMs = voiceDurationMs)
        if (!oldPath.isNullOrBlank() && oldPath != voiceFilePath) {
            withContext(ioDispatcher) {
                runCatching { File(oldPath).delete() }
            }
        }
    }

    override suspend fun deleteComment(commentId: Long) {
        val voicePath = dao.getById(commentId)?.voiceFilePath
        dao.deleteById(commentId)
        if (!voicePath.isNullOrBlank()) {
            withContext(ioDispatcher) {
                runCatching { File(voicePath).delete() }
            }
        }
    }
}
