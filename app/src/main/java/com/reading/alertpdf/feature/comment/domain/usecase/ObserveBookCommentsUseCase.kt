package com.reading.alertpdf.feature.comment.domain.usecase

import com.reading.alertpdf.feature.comment.domain.model.BookComment
import com.reading.alertpdf.feature.comment.domain.repository.CommentRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

internal class ObserveBookCommentsUseCase @Inject constructor(
    private val repository: CommentRepository
) {
    operator fun invoke(bookId: Long): Flow<List<BookComment>> = repository.observeByBook(bookId)
}
