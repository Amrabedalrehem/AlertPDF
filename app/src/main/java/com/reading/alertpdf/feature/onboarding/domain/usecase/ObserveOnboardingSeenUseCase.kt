package com.reading.alertpdf.feature.onboarding.domain.usecase

import com.reading.alertpdf.feature.onboarding.domain.repository.OnboardingRepository
import javax.inject.Inject

internal class ObserveOnboardingSeenUseCase @Inject constructor(
    private val repository: OnboardingRepository
) {
    operator fun invoke() = repository.hasSeenOnboarding
}