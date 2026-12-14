package com.reading.alertpdf.feature.reminders.data.repository

import com.reading.alertpdf.feature.reminders.data.local.ReminderDao
import com.reading.alertpdf.feature.reminders.data.mapper.toDomain
import com.reading.alertpdf.feature.reminders.data.mapper.toEntity
import com.reading.alertpdf.feature.reminders.domain.model.Reminder
import com.reading.alertpdf.feature.reminders.domain.model.ReminderListItem
import com.reading.alertpdf.feature.reminders.domain.model.ReminderStatus
import com.reading.alertpdf.feature.reminders.domain.repository.ReminderRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class ReminderRepositoryImpl @Inject constructor(
    private val dao: ReminderDao
) : ReminderRepository {

    override suspend fun getById(id: Long): Reminder? =
        dao.getById(id)?.toDomain()

    override suspend fun getByHighlightId(highlightId: Long): Reminder? =
        dao.getByHighlightId(highlightId)?.toDomain()

    override fun observeByHighlightId(highlightId: Long): Flow<Reminder?> =
        dao.observeByHighlightId(highlightId).map { entity -> entity?.toDomain() }

    override suspend fun getByStatus(status: ReminderStatus): List<Reminder> =
        dao.getByStatus(status.name).map { it.toDomain() }

    override fun observeAll(): Flow<List<Reminder>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun upsert(reminder: Reminder): Long =
        dao.upsert(reminder.toEntity())

    override suspend fun updateStatus(id: Long, status: ReminderStatus) {
        dao.updateStatus(id = id, status = status.name)
    }

    override suspend fun updateStatusIfMatches(
        id: Long,
        expectedStatus: ReminderStatus,
        newStatus: ReminderStatus
    ): Boolean =
        dao.updateStatusIfMatches(
            id = id,
            expectedStatus = expectedStatus.name,
            newStatus = newStatus.name
        ) > 0

    override suspend fun updateTriggerAndStatus(
        id: Long,
        triggerAt: Long,
        status: ReminderStatus
    ) {
        dao.updateTriggerAndStatus(
            id = id,
            triggerAt = triggerAt,
            status = status.name
        )
    }

    override suspend fun deleteById(id: Long) {
        dao.deleteById(id)
    }

    override suspend fun deleteByHighlightId(highlightId: Long) {
        dao.deleteByHighlightId(highlightId)
    }

    override fun observeItems(): Flow<List<ReminderListItem>> =
        dao.observeItems().map { rows -> rows.map { it.toDomain() } }

}