package com.reading.alertpdf.feature.library.data.mapper

import com.reading.alertpdf.feature.library.data.local.BookEntity
import com.reading.alertpdf.feature.library.domain.model.Book
import java.time.Instant
import java.time.LocalDate

internal fun BookEntity.toDomain(): Book = Book(
    id = id,
    title = title,
    filePath = filePath,
    pageCount = pageCount,
    addedAt = Instant.ofEpochMilli(addedAt),
    lastOpenedPage = lastOpenedPage,
    confirmedPage = confirmedPage,
    targetDate = targetEpochDay?.let(LocalDate::ofEpochDay),
    lastReadAt = lastReadAt?.let(Instant::ofEpochMilli),
    isProtected = !passwordHash.isNullOrBlank() && !passwordSalt.isNullOrBlank()
)