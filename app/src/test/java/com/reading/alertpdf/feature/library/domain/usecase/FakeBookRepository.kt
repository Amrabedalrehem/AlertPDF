package com.reading.alertpdf.feature.library.domain.usecase

import com.reading.alertpdf.core.common.result.AppResult
import com.reading.alertpdf.feature.library.domain.model.AddBookError
import com.reading.alertpdf.feature.library.domain.model.Book
import com.reading.alertpdf.feature.library.domain.repository.BookRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

internal class FakeBookRepository(
    books: List<Book> = emptyList(),
) : BookRepository {

    private val storedBooks = books.associateBy { it.id }.toMutableMap()
    val savedPages = mutableListOf<Pair<Long, Int>>()
    val confirmedPages = mutableListOf<Pair<Long, Int>>()

    override fun observeBooks(): Flow<List<Book>> = flowOf(storedBooks.values.toList())

    override suspend fun getBook(bookId: Long): Book? = storedBooks[bookId]

    override suspend fun addBook(sourceUri: String): AppResult<Unit, AddBookError> =
        AppResult.Success(Unit)

    override suspend fun saveLastOpenedPage(bookId: Long, page: Int) {
        savedPages += bookId to page
        storedBooks[bookId]?.let { book ->
            storedBooks[bookId] = book.copy(lastOpenedPage = page)
        }
    }

    override suspend fun updateConfirmedPage(bookId: Long, page: Int) {
        confirmedPages += bookId to page
        storedBooks[bookId]?.let { book ->
            storedBooks[bookId] = book.copy(confirmedPage = page)
        }
    }

    override suspend fun deleteBook(bookId: Long) {
        storedBooks.remove(bookId)
    }
}
