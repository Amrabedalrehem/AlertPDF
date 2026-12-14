package com.reading.alertpdf.feature.reminders.data.local

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

@Dao
internal interface ReminderDao {

    @Query("SELECT * FROM reminders WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ReminderEntity?

    @Query("SELECT * FROM reminders WHERE highlightId = :highlightId LIMIT 1")
    suspend fun getByHighlightId(highlightId: Long): ReminderEntity?

    @Query("SELECT * FROM reminders WHERE highlightId = :highlightId LIMIT 1")
    fun observeByHighlightId(highlightId: Long): Flow<ReminderEntity?>

    @Query("SELECT * FROM reminders WHERE status = :status ORDER BY triggerAt ASC")
    suspend fun getByStatus(status: String): List<ReminderEntity>

    @Query("SELECT * FROM reminders ORDER BY triggerAt ASC")
    fun observeAll(): Flow<List<ReminderEntity>>

    @Query(
        "SELECT r.id AS reminderId, r.highlightId AS highlightId, r.triggerAt AS triggerAt, " +
                "r.status AS status, h.text AS text, h.color AS color, h.startPage AS startPage, " +
                "h.bookId AS bookId, b.title AS bookTitle " +
                "FROM reminders r " +
                "INNER JOIN highlights h ON h.id = r.highlightId " +
                "INNER JOIN books b ON b.id = h.bookId " +
                "ORDER BY r.triggerAt ASC"
    )
    fun observeItems(): Flow<List<ReminderItemRow>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ReminderEntity): Long

    @Update
    suspend fun update(entity: ReminderEntity)

    @Query("UPDATE reminders SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)

    @Query(
        "UPDATE reminders SET status = :newStatus WHERE id = :id AND status = :expectedStatus"
    )
    suspend fun updateStatusIfMatches(
        id: Long,
        expectedStatus: String,
        newStatus: String
    ): Int

    @Query("UPDATE reminders SET triggerAt = :triggerAt, status = :status WHERE id = :id")
    suspend fun updateTriggerAndStatus(id: Long, triggerAt: Long, status: String)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM reminders WHERE highlightId = :highlightId")
    suspend fun deleteByHighlightId(highlightId: Long)
}