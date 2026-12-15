package com.reading.alertpdf.feature.library.domain.repository

import com.reading.alertpdf.core.common.result.AppResult
import com.reading.alertpdf.feature.library.domain.model.AddBookError
import com.reading.alertpdf.feature.library.domain.model.AddBookResult
import com.reading.alertpdf.feature.library.domain.model.Book
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

internal interface BookRepository {

    fun observeBook(bookId: Long): Flow<Book?>
    suspend fun setTargetDate(bookId: Long, date: LocalDate?)
    fun observeBooks(): Flow<List<Book>>

    suspend fun getBook(bookId: Long): Book?

    suspend fun addBook(sourceUri: String): AppResult<AddBookResult, AddBookError>

    suspend fun saveLastOpenedPage(bookId: Long, page: Int)

    suspend fun deleteBook(bookId: Long)
    suspend fun updateConfirmedPage(bookId: Long, page: Int)
    suspend fun protectBook(bookId: Long, password: String)
    suspend fun verifyBookPassword(bookId: Long, password: String): Boolean
    suspend fun removeBookProtection(bookId: Long, currentPassword: String): Boolean
}