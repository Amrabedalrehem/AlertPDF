package com.reading.alertpdf.feature.highlight.data.local

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
internal interface HighlightDao {
    @Query("SELECT * FROM highlights WHERE bookId = :bookId ORDER BY createdAt ASC")
    fun observeByBook(bookId: Long): Flow<List<HighlightEntity>>

    @Insert
    suspend fun insert(entity: HighlightEntity): Long

    @Query("DELETE FROM highlights WHERE id = :highlightId")
    suspend fun deleteById(highlightId: Long)

    @Query("UPDATE highlights SET color = :color WHERE id = :highlightId")
    suspend fun updateColor(highlightId: Long, color: String)
}