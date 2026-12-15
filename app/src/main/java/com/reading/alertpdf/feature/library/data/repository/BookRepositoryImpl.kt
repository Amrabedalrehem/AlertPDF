package com.reading.alertpdf.feature.library.data.repository

import android.net.Uri
import com.reading.alertpdf.core.common.result.AppResult
import com.reading.alertpdf.feature.library.data.local.BookDao
import com.reading.alertpdf.feature.library.data.mapper.toDomain
import com.reading.alertpdf.feature.library.data.mapper.toEntity
import com.reading.alertpdf.feature.library.data.security.PasswordHasher
import com.reading.alertpdf.feature.library.data.storage.ImportedPdf
import com.reading.alertpdf.feature.library.data.storage.PdfStorage
import com.reading.alertpdf.feature.library.domain.model.AddBookError
import com.reading.alertpdf.feature.library.domain.model.AddBookResult
import com.reading.alertpdf.feature.library.domain.model.Book
import com.reading.alertpdf.feature.library.domain.repository.BookRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import androidx.core.net.toUri
import java.time.LocalDate


internal class BookRepositoryImpl @Inject constructor(
    private val bookDao: BookDao,
    private val pdfStorage: PdfStorage
) : BookRepository {

    override fun observeBooks(): Flow<List<Book>> =
        bookDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getBook(bookId: Long): Book? =
        bookDao.getById(bookId)?.toDomain()

    override suspend fun addBook(sourceUri: String): AppResult<AddBookResult, AddBookError> =
        when (val imported = pdfStorage.import(sourceUri.toUri())) {
            is AppResult.Failure -> imported
            is AppResult.Success -> save(imported.value)
        }

    override suspend fun saveLastOpenedPage(bookId: Long, page: Int) {
        bookDao.updateLastOpened(bookId, page, System.currentTimeMillis())
    }

    override suspend fun deleteBook(bookId: Long) {
        val book = bookDao.getById(bookId) ?: return
        bookDao.deleteById(bookId)
        pdfStorage.delete(book.filePath)
    }

    private suspend fun save(pdf: ImportedPdf): AppResult<AddBookResult, AddBookError> =
        try {
            val existing = bookDao.findByTitleAndPageCount(pdf.title, pdf.pageCount)
            if (existing != null) {
                pdfStorage.delete(pdf.file.absolutePath)
                bookDao.updateLastReadAt(existing.id, System.currentTimeMillis())
                AppResult.Success(AddBookResult.AlreadyExists(existing.id))
            } else {
                val id = bookDao.insert(pdf.toEntity(addedAtMillis = System.currentTimeMillis()))
                AppResult.Success(AddBookResult.Added(id))
            }
        } catch (e: Exception) {
            pdfStorage.delete(pdf.file.absolutePath)
            if (e is CancellationException) throw e
            AppResult.Failure(AddBookError.Unknown)
        }
    override suspend fun updateConfirmedPage(bookId: Long, page: Int) {
        bookDao.updateConfirmedPage(bookId, page, System.currentTimeMillis())
    }
    override fun observeBook(bookId: Long): Flow<Book?> =
        bookDao.observeById(bookId).map { it?.toDomain() }

    override suspend fun setTargetDate(bookId: Long, date: LocalDate?) {
        bookDao.updateTargetDate(bookId, date?.toEpochDay())
    }

    override suspend fun protectBook(bookId: Long, password: String) {
        val hashed = PasswordHasher.hash(password)
        bookDao.updateProtection(bookId, hashed.hash, hashed.salt)
    }

    override suspend fun verifyBookPassword(bookId: Long, password: String): Boolean {
        val entity = bookDao.getById(bookId) ?: return false
        val hash = entity.passwordHash ?: return false
        val salt = entity.passwordSalt ?: return false
        return PasswordHasher.verify(password, hash, salt)
    }

    override suspend fun removeBookProtection(bookId: Long, currentPassword: String): Boolean {
        if (!verifyBookPassword(bookId, currentPassword)) return false
        bookDao.updateProtection(bookId, null, null)
        return true
    }
}