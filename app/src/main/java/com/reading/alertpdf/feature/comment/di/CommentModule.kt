package com.reading.alertpdf.feature.comment.di

import com.reading.alertpdf.feature.comment.data.repository.CommentRepositoryImpl
import com.reading.alertpdf.feature.comment.domain.repository.CommentRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal abstract class CommentModule {

    @Binds
    abstract fun bindCommentRepository(impl: CommentRepositoryImpl): CommentRepository
}
