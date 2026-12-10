package com.reading.alertpdf.feature.highlight.di

import com.reading.alertpdf.feature.highlight.data.repository.HighlightRepositoryImpl
import com.reading.alertpdf.feature.highlight.domain.repository.HighlightRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal abstract class HighlightModule {
    @Binds
    abstract fun bindHighlightRepository(impl: HighlightRepositoryImpl): HighlightRepository
}