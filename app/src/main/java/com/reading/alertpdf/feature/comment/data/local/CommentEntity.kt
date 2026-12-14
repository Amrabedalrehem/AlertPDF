package com.reading.alertpdf.feature.comment.data.local

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import com.reading.alertpdf.feature.library.data.local.BookEntity

@Entity(
    tableName = "book_comments",
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("bookId")]
)
internal data class CommentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bookId: Long,
    val page: Int,
    val highlightId: Long? = null,
    val anchorX: Float? = null,
    val anchorY: Float? = null,
    val textNote: String? = null,
    val voiceFilePath: String? = null,
    val voiceDurationMs: Long = 0L,
    val createdAt: Long
)
