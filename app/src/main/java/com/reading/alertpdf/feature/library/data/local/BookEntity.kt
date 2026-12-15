package com.reading.alertpdf.feature.library.data.local

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "books")
internal data class BookEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val filePath: String,
    val pageCount: Int,
    val addedAt: Long,
    val lastOpenedPage: Int = 0,
    val confirmedPage: Int = 0,
    val targetEpochDay: Long? = null,
    val lastReadAt: Long? = null,
    val passwordHash: String? = null,
    val passwordSalt: String? = null
)