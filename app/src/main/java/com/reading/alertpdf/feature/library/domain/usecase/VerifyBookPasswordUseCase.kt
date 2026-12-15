package com.reading.alertpdf.feature.library.domain.usecase

import com.reading.alertpdf.feature.library.domain.repository.BookRepository
import javax.inject.Inject

internal class VerifyBookPasswordUseCase @Inject constructor(
    private val repository: BookRepository
) {
    suspend operator fun invoke(bookId: Long, password: String): Boolean {
        if (password.isBlank()) return false
        return repository.verifyBookPassword(bookId, password)
    }
}
