package com.reading.alertpdf.feature.reminders.domain.repository

import com.reading.alertpdf.feature.reminders.domain.model.Reminder
import com.reading.alertpdf.feature.reminders.domain.model.ReminderListItem
import com.reading.alertpdf.feature.reminders.domain.model.ReminderStatus
import kotlinx.coroutines.flow.Flow

internal interface ReminderRepository {
    suspend fun getById(id: Long): Reminder?
    suspend fun getByHighlightId(highlightId: Long): Reminder?
    fun observeByHighlightId(highlightId: Long): Flow<Reminder?>
    suspend fun getByStatus(status: ReminderStatus): List<Reminder>
    fun observeAll(): Flow<List<Reminder>>
    suspend fun upsert(reminder: Reminder): Long
    suspend fun updateStatus(id: Long, status: ReminderStatus)
    suspend fun updateStatusIfMatches(
        id: Long,
        expectedStatus: ReminderStatus,
        newStatus: ReminderStatus
    ): Boolean
    suspend fun updateTriggerAndStatus(id: Long, triggerAt: Long, status: ReminderStatus)
    suspend fun deleteById(id: Long)
    suspend fun deleteByHighlightId(highlightId: Long)
    fun observeItems(): Flow<List<ReminderListItem>>

}