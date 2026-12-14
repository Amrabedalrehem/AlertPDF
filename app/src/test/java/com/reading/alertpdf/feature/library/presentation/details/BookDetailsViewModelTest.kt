package com.reading.alertpdf.feature.library.presentation.details

import com.reading.alertpdf.feature.highlight.domain.model.HighlightColor
import com.reading.alertpdf.feature.reminders.domain.model.ReminderListItem
import com.reading.alertpdf.feature.reminders.domain.model.ReminderStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class BookDetailsViewModelTest {

    @Test
    fun `forBook filters by bookId and sorts pending ascending then finished descending`() {
        val items = listOf(
            reminder(id = 1L, bookId = 2L, triggerAt = 100L, status = ReminderStatus.PENDING),
            reminder(id = 2L, bookId = 1L, triggerAt = 200L, status = ReminderStatus.DONE),
            reminder(id = 3L, bookId = 1L, triggerAt = 500L, status = ReminderStatus.PENDING),
            reminder(id = 4L, bookId = 1L, triggerAt = 300L, status = ReminderStatus.PENDING),
            reminder(id = 5L, bookId = 1L, triggerAt = 400L, status = ReminderStatus.FIRED)
        )

        val result = items.forBook(bookId = 1L)

        assertEquals(listOf(4L, 3L, 5L, 2L), result.map { it.reminderId })
    }

    @Test
    fun `forBook returns empty list when no reminders match bookId`() {
        val items = listOf(
            reminder(id = 1L, bookId = 2L, triggerAt = 100L, status = ReminderStatus.PENDING)
        )

        val result = items.forBook(bookId = 1L)

        assertEquals(emptyList<ReminderListItem>(), result)
    }

    private fun reminder(
        id: Long,
        bookId: Long,
        triggerAt: Long,
        status: ReminderStatus
    ) = ReminderListItem(
        reminderId = id,
        highlightId = id * 10,
        bookId = bookId,
        bookTitle = "Book $bookId",
        page = 10,
        text = "Highlight $id",
        color = HighlightColor.YELLOW,
        triggerAt = triggerAt,
        status = status
    )
}
