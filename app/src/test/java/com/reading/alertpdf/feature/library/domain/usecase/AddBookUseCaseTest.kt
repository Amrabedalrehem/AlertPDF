package com.reading.alertpdf.feature.library.domain.usecase

import com.reading.alertpdf.core.common.result.AppResult
import com.reading.alertpdf.feature.library.domain.model.AddBookError
import com.reading.alertpdf.feature.library.domain.model.AddBookResult
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class AddBookUseCaseTest {

    @Test
    fun `invoke returns Added when repository adds a new book`() = runBlocking {
        val useCase = AddBookUseCase(FakeBookRepository())

        val actual = useCase("content://docs/new.pdf")

        assertEquals(AppResult.Success(AddBookResult.Added(bookId = 1L)), actual)
    }

    @Test
    fun `invoke returns AlreadyExists with existing bookId when book is duplicate`() = runBlocking {
        val expected = AppResult.Success(AddBookResult.AlreadyExists(bookId = 7L))
        val useCase = AddBookUseCase(FakeBookRepository(addBookResult = expected))

        val actual = useCase("content://docs/existing.pdf")

        assertEquals(expected, actual)
    }

    @Test
    fun `invoke returns Failure when repository fails`() = runBlocking {
        val expected = AppResult.Failure(AddBookError.UnreadableFile)
        val useCase = AddBookUseCase(FakeBookRepository(addBookResult = expected))

        val actual = useCase("content://docs/broken.pdf")

        assertEquals(expected, actual)
    }
}
