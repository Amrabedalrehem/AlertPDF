package com.reading.alertpdf.feature.library.domain.usecase

import com.reading.alertpdf.feature.library.domain.model.Book
import java.time.Instant
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ConfirmReadingPageUseCaseTest {

    @Test
    fun `invoke clamps page to book bounds and persists confirmed page`() = runBlocking {
        val book = Book(
            id = 3L,
            title = "Clean Architecture",
            filePath = "/books/clean.pdf",
            pageCount = 250,
            addedAt = Instant.EPOCH,
        )
        val repository = FakeBookRepository(listOf(book))
        val useCase = ConfirmReadingPageUseCase(repository)

        val result = useCase(bookId = 3L, page = 300)

        assertEquals(250, result)
        assertEquals(listOf(3L to 250), repository.confirmedPages)
        assertEquals(250, repository.getBook(3L)?.confirmedPage)
    }

    @Test
    fun `invoke clamps negative page to zero`() = runBlocking {
        val book = Book(
            id = 4L,
            title = "Kotlin",
            filePath = "/books/kotlin.pdf",
            pageCount = 100,
            addedAt = Instant.EPOCH,
        )
        val repository = FakeBookRepository(listOf(book))
        val useCase = ConfirmReadingPageUseCase(repository)

        val result = useCase(bookId = 4L, page = -5)

        assertEquals(0, result)
        assertEquals(0, repository.getBook(4L)?.confirmedPage)
    }

    @Test
    fun `invoke returns null when book does not exist`() = runBlocking {
        val repository = FakeBookRepository()
        val useCase = ConfirmReadingPageUseCase(repository)

        val result = useCase(bookId = 99L, page = 10)

        assertNull(result)
        assertEquals(emptyList<Pair<Long, Int>>(), repository.confirmedPages)
    }
}
