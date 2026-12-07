package com.reading.alertpdf.feature.onboarding.domain.repository

import kotlinx.coroutines.flow.Flow

internal interface OnboardingRepository {

    val hasSeenOnboarding: Flow<Boolean>
    suspend fun markOnboardingSeen(): Boolean
}