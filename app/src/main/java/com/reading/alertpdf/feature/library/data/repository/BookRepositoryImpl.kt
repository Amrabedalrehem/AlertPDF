package com.reading.alertpdf.feature.library.data.repository

import com.reading.alertpdf.feature.library.data.local.BookDao
import com.reading.alertpdf.feature.library.data.mapper.toDomain
import com.reading.alertpdf.feature.library.domain.model.Book
import com.reading.alertpdf.feature.library.domain.repository.BookRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class BookRepositoryImpl @Inject constructor(
    private val bookDao: BookDao
) : BookRepository {

    override fun observeBooks(): Flow<List<Book>> =
        bookDao.observeAll().map { entities -> entities.map { it.toDomain() } }
}