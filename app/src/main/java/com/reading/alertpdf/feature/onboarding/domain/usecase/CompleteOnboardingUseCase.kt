package com.reading.alertpdf.feature.onboarding.domain.usecase

import com.reading.alertpdf.feature.onboarding.domain.repository.OnboardingRepository
import javax.inject.Inject

internal class CompleteOnboardingUseCase @Inject constructor(
    private val repository: OnboardingRepository
) {
    suspend operator fun invoke(): Boolean = repository.markOnboardingSeen()
}