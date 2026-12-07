package com.reading.alertpdf.feature.library.di

import com.reading.alertpdf.feature.library.data.repository.BookRepositoryImpl
import com.reading.alertpdf.feature.library.domain.repository.BookRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface LibraryModule {
    @Binds
    fun bindBookRepository(impl: BookRepositoryImpl): BookRepository
}