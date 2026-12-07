package com.reading.alertpdf.feature.library.domain.repository

import com.reading.alertpdf.feature.library.domain.model.Book
import kotlinx.coroutines.flow.Flow

internal interface BookRepository {
    fun observeBooks(): Flow<List<Book>>
}