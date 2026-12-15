package com.reading.alertpdf.feature.library.domain.usecase

import com.reading.alertpdf.feature.library.domain.repository.BookRepository
import javax.inject.Inject

internal sealed interface ProtectBookResult {
    data object Success : ProtectBookResult
    data object EmptyPassword : ProtectBookResult
    data object PasswordMismatch : ProtectBookResult
}

internal class ProtectBookUseCase @Inject constructor(
    private val repository: BookRepository
) {
    suspend operator fun invoke(
        bookId: Long,
        password: String,
        confirmPassword: String
    ): ProtectBookResult {
        if (password.isBlank()) return ProtectBookResult.EmptyPassword
        if (password != confirmPassword) return ProtectBookResult.PasswordMismatch
        repository.protectBook(bookId, password)
        return ProtectBookResult.Success
    }
}
