package com.reading.alertpdf.feature.onboarding.di

import com.reading.alertpdf.feature.onboarding.data.repository.OnboardingRepositoryImpl
import com.reading.alertpdf.feature.onboarding.domain.repository.OnboardingRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface OnboardingModule {
    @Binds
    fun bindRepository(impl: OnboardingRepositoryImpl): OnboardingRepository
}