package com.reading.alertpdf.feature.library.data.mapper

import com.reading.alertpdf.feature.library.data.local.BookEntity
import com.reading.alertpdf.feature.library.data.storage.ImportedPdf

internal fun ImportedPdf.toEntity(addedAtMillis: Long): BookEntity = BookEntity(
    title = title,
    filePath = file.absolutePath,
    pageCount = pageCount,
    addedAt = addedAtMillis
)