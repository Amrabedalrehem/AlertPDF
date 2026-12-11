package com.reading.alertpdf.feature.reminders.data.local

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import com.reading.alertpdf.feature.highlight.data.local.HighlightEntity

@Entity(
    tableName = "reminders",
    foreignKeys = [
        ForeignKey(
            entity = HighlightEntity::class,
            parentColumns = ["id"],
            childColumns = ["highlightId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["highlightId"], unique = true)
    ]
)
internal data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val highlightId: Long,
    val triggerAt: Long,
    val status: String,
    val createdAt: Long
)