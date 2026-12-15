package com.reading.alertpdf.core.common.di

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.reading.alertpdf.core.database.AppDatabase
import com.reading.alertpdf.core.database.MIGRATION_4_5
import com.reading.alertpdf.core.database.MIGRATION_5_6
import com.reading.alertpdf.feature.comment.data.local.CommentDao
import com.reading.alertpdf.feature.highlight.data.local.HighlightDao
import com.reading.alertpdf.feature.library.data.local.BookDao
import com.reading.alertpdf.feature.reminders.data.local.ReminderDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        @IoDispatcher dispatcher: CoroutineDispatcher
    ): AppDatabase = Room.databaseBuilder<AppDatabase>(
        context = context,
        name = context.getDatabasePath("alertpdf.db").absolutePath
    )
        .setDriver(BundledSQLiteDriver())
        .addMigrations(MIGRATION_4_5, MIGRATION_5_6)
        .setQueryCoroutineContext(dispatcher)
        .build()

    @Provides
    fun provideBookDao(database: AppDatabase): BookDao = database.bookDao()
    @Provides
    fun provideHighlightDao(database: AppDatabase): HighlightDao = database.highlightDao()

    @Provides
    fun provideReminderDao(database: AppDatabase): ReminderDao = database.reminderDao()

    @Provides
    fun provideCommentDao(database: AppDatabase): CommentDao = database.commentDao()
}