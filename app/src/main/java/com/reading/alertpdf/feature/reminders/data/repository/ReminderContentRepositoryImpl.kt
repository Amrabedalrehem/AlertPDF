package com.reading.alertpdf.feature.reminders.data.repository

import com.reading.alertpdf.feature.highlight.data.local.HighlightDao
import com.reading.alertpdf.feature.library.data.local.BookDao
import com.reading.alertpdf.feature.reminders.data.local.ReminderDao
import com.reading.alertpdf.feature.reminders.domain.model.ReminderNotificationContent
import com.reading.alertpdf.feature.reminders.domain.repository.ReminderContentRepository
import javax.inject.Inject

internal class ReminderContentRepositoryImpl @Inject constructor(
    private val reminderDao: ReminderDao,
    private val highlightDao: HighlightDao,
    private val bookDao: BookDao
) : ReminderContentRepository {

    override suspend fun getContent(reminderId: Long): ReminderNotificationContent? {
        val reminder = reminderDao.getById(reminderId) ?: return null
        val highlight = highlightDao.getById(reminder.highlightId) ?: return null
        val book = bookDao.getById(highlight.bookId) ?: return null
        val number = highlightDao.rankInBook(book.id, highlight.createdAt, highlight.id)

        return ReminderNotificationContent(
            reminderId = reminder.id,
            bookId = book.id,
            highlightId = highlight.id,
            bookTitle = book.title,
            page = highlight.startPage + 1,
            highlightNumber = number,
            text = highlight.text
        )
    }
}