package com.reading.alertpdf.feature.library.domain.usecase

import com.reading.alertpdf.feature.library.domain.model.Book
import java.time.Instant
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class SaveLastOpenedPageUseCaseTest {

    @Test
    fun `invoke delegates bookId and zero-indexed page to repository`() = runBlocking {
        val book = Book(
            id = 7L,
            title = "Algorithms",
            filePath = "/books/algo.pdf",
            pageCount = 200,
            addedAt = Instant.EPOCH,
        )
        val repository = FakeBookRepository(listOf(book))
        val useCase = SaveLastOpenedPageUseCase(repository)

        useCase(bookId = 7L, page = 14)

        assertEquals(listOf(7L to 14), repository.savedPages)
        assertEquals(14, repository.getBook(7L)?.lastOpenedPage)
    }
}
