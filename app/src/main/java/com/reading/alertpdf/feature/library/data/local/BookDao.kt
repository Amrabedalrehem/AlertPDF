package com.reading.alertpdf.feature.library.data.local

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow



@Dao
internal interface BookDao {

    @Query("SELECT * FROM books ORDER BY COALESCE(lastReadAt, addedAt) DESC")
    fun observeAll(): Flow<List<BookEntity>>

    @Query("SELECT * FROM books WHERE id = :id")
    suspend fun getById(id: Long): BookEntity?

    @Query("SELECT * FROM books WHERE title = :title AND pageCount = :pageCount LIMIT 1")
    suspend fun findByTitleAndPageCount(title: String, pageCount: Int): BookEntity?

    @Insert
    suspend fun insert(book: BookEntity): Long

    @Query("DELETE FROM books WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE books SET lastOpenedPage = :page, lastReadAt = :readAt WHERE id = :bookId")
    suspend fun updateLastOpened(bookId: Long, page: Int, readAt: Long)

    @Query("UPDATE books SET confirmedPage = :page, lastReadAt = :readAt WHERE id = :bookId")
    suspend fun updateConfirmedPage(bookId: Long, page: Int, readAt: Long)

    @Query("UPDATE books SET lastReadAt = :readAt WHERE id = :bookId")
    suspend fun updateLastReadAt(bookId: Long, readAt: Long)

    @Query("SELECT * FROM books WHERE id = :bookId")
    fun observeById(bookId: Long): Flow<BookEntity?>

    @Query("UPDATE books SET targetEpochDay = :epochDay WHERE id = :bookId")
    suspend fun updateTargetDate(bookId: Long, epochDay: Long?)

    @Query("UPDATE books SET passwordHash = :passwordHash, passwordSalt = :passwordSalt WHERE id = :bookId")
    suspend fun updateProtection(bookId: Long, passwordHash: String?, passwordSalt: String?)

}