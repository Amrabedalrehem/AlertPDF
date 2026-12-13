package com.reading.alertpdf.feature.library.domain.usecase

import com.reading.alertpdf.feature.library.domain.model.Book
import java.time.Instant
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GetBookUseCaseTest {

    @Test
    fun `invoke returns matching book when present`() = runBlocking {
        val expected = Book(
            id = 42L,
            title = "Sample PDF",
            filePath = "/books/sample.pdf",
            pageCount = 120,
            addedAt = Instant.EPOCH,
            lastOpenedPage = 5,
        )
        val useCase = GetBookUseCase(FakeBookRepository(listOf(expected)))

        val actual = useCase(42L)

        assertEquals(expected, actual)
    }

    @Test
    fun `invoke returns null when book does not exist`() = runBlocking {
        val useCase = GetBookUseCase(FakeBookRepository())

        val actual = useCase(99L)

        assertNull(actual)
    }
}
