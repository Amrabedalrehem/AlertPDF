package com.reading.alertpdf.feature.library.domain.usecase

import com.reading.alertpdf.feature.library.domain.repository.BookRepository
import javax.inject.Inject

internal class RemoveBookProtectionUseCase @Inject constructor(
    private val repository: BookRepository
) {
    suspend operator fun invoke(bookId: Long, currentPassword: String): Boolean {
        if (currentPassword.isBlank()) return false
        return repository.removeBookProtection(bookId, currentPassword)
    }
}
