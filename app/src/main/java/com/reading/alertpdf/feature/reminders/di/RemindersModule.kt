package com.reading.alertpdf.feature.reminders.di

import com.reading.alertpdf.feature.reminders.data.notification.AndroidReminderNotifier
import com.reading.alertpdf.feature.reminders.data.repository.ReminderContentRepositoryImpl
import com.reading.alertpdf.feature.reminders.data.repository.ReminderRepositoryImpl
import com.reading.alertpdf.feature.reminders.data.scheduler.AlarmReminderScheduler
import com.reading.alertpdf.feature.reminders.domain.notification.ReminderNotifier
import com.reading.alertpdf.feature.reminders.domain.repository.ReminderContentRepository
import com.reading.alertpdf.feature.reminders.domain.repository.ReminderRepository
import com.reading.alertpdf.feature.reminders.domain.scheduler.ReminderScheduler
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class RemindersModule {

    @Binds
    @Singleton
    abstract fun bindReminderRepository(impl: ReminderRepositoryImpl): ReminderRepository

    @Binds
    @Singleton
    abstract fun bindReminderScheduler(impl: AlarmReminderScheduler): ReminderScheduler

    @Binds
    abstract fun bindReminderContentRepository(impl: ReminderContentRepositoryImpl): ReminderContentRepository

    @Binds
    @Singleton
    abstract fun bindReminderNotifier(impl: AndroidReminderNotifier): ReminderNotifier
}