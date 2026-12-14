package com.reading.alertpdf.feature.highlight.domain.usecase

import com.reading.alertpdf.core.common.result.AppResult
import com.reading.alertpdf.feature.highlight.domain.model.AddHighlightError
import com.reading.alertpdf.feature.highlight.domain.model.BookHighlight
import com.reading.alertpdf.feature.highlight.domain.model.HighlightColor
import com.reading.alertpdf.feature.highlight.domain.model.HighlightRect
import com.reading.alertpdf.feature.highlight.domain.repository.HighlightRepository
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class AddHighlightUseCaseTest {

    @Test
    fun `invoke returns EmptySelection when rects is empty`() = runBlocking {
        val repository = FakeHighlightRepository()
        val useCase = AddHighlightUseCase(repository)

        val actual = useCase(1L, emptyList(), "", HighlightColor.YELLOW)

        assertEquals(AppResult.Failure(AddHighlightError.EmptySelection), actual)
    }

    @Test
    fun `invoke returns Duplicate when overlapping highlight has same color`() = runBlocking {
        val existing = BookHighlight(
            id = 10L,
            bookId = 1L,
            rects = listOf(HighlightRect(page = 0, left = 10f, top = 20f, right = 100f, bottom = 40f)),
            text = "Hello world",
            color = HighlightColor.YELLOW,
            createdAt = Instant.EPOCH,
        )
        val repository = FakeHighlightRepository(listOf(existing))
        val useCase = AddHighlightUseCase(repository)

        val actual = useCase(
            bookId = 1L,
            rects = listOf(HighlightRect(page = 0, left = 20f, top = 25f, right = 60f, bottom = 35f)),
            text = "Hello",
            color = HighlightColor.YELLOW,
        )

        assertEquals(AppResult.Failure(AddHighlightError.Duplicate), actual)
        assertEquals(0, repository.addedCount)
    }

    @Test
    fun `invoke changes color when overlapping highlight has different color`() = runBlocking {
        val existing = BookHighlight(
            id = 10L,
            bookId = 1L,
            rects = listOf(HighlightRect(page = 0, left = 10f, top = 20f, right = 100f, bottom = 40f)),
            text = "Hello world",
            color = HighlightColor.YELLOW,
            createdAt = Instant.EPOCH,
        )
        val repository = FakeHighlightRepository(listOf(existing))
        val useCase = AddHighlightUseCase(repository)

        val actual = useCase(
            bookId = 1L,
            rects = listOf(HighlightRect(page = 0, left = 20f, top = 25f, right = 60f, bottom = 35f)),
            text = "Hello",
            color = HighlightColor.BLUE,
        )

        assertEquals(AppResult.Success(Unit), actual)
        assertEquals(listOf(10L to HighlightColor.BLUE), repository.changedColors)
        assertEquals(0, repository.addedCount)
    }

    @Test
    fun `HighlightColor roundtrips custom ARGB and legacy keys`() {
        val custom = HighlightColor(0x4DFF3B30)

        assertEquals(custom, HighlightColor.fromKey(custom.toStorageKey()))
        assertEquals(HighlightColor.YELLOW, HighlightColor.fromKey("YELLOW"))
        assertEquals(HighlightColor.BLUE, HighlightColor.fromKey("BLUE"))
    }

    private class FakeHighlightRepository(
        initial: List<BookHighlight> = emptyList(),
    ) : HighlightRepository {
        private val items = initial.toMutableList()
        var addedCount = 0
        val changedColors = mutableListOf<Pair<Long, HighlightColor>>()

        override fun observeHighlights(bookId: Long): Flow<List<BookHighlight>> =
            flowOf(items.filter { it.bookId == bookId })

        override suspend fun addHighlight(
            bookId: Long,
            rects: List<HighlightRect>,
            text: String,
            color: HighlightColor,
        ) {
            addedCount++
        }

        override suspend fun deleteHighlight(highlightId: Long) = Unit

        override suspend fun changeColor(highlightId: Long, color: HighlightColor) {
            changedColors += highlightId to color
        }
    }
}
