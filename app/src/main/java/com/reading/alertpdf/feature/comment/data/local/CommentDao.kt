package com.reading.alertpdf.feature.comment.data.local

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
internal interface CommentDao {

    @Query("SELECT * FROM book_comments WHERE bookId = :bookId ORDER BY createdAt DESC")
    fun observeByBook(bookId: Long): Flow<List<CommentEntity>>

    @Query("SELECT * FROM book_comments WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): CommentEntity?

    @Insert
    suspend fun insert(entity: CommentEntity): Long

    @Query("UPDATE book_comments SET textNote = :textNote WHERE id = :id")
    suspend fun updateText(id: Long, textNote: String)

    @Query(
        "UPDATE book_comments SET voiceFilePath = :voiceFilePath, voiceDurationMs = :voiceDurationMs WHERE id = :id"
    )
    suspend fun updateVoice(id: Long, voiceFilePath: String, voiceDurationMs: Long)

    @Query("DELETE FROM book_comments WHERE id = :id")
    suspend fun deleteById(id: Long)
}
