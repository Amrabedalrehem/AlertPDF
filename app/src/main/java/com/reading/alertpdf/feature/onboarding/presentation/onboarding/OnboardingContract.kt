package com.reading.alertpdf.feature.onboarding.presentation.onboarding


internal const val ONBOARDING_PAGE_COUNT = 3

internal data class OnboardingState(
    val currentPage: Int = 0,
    val isSaving: Boolean = false
) {
    val isLastPage: Boolean get() = currentPage == ONBOARDING_PAGE_COUNT - 1
}

internal sealed interface OnboardingIntent {
    data class PageChanged(val page: Int) : OnboardingIntent
    data object NextClicked : OnboardingIntent
    data object SkipClicked : OnboardingIntent
    data object BackPressed : OnboardingIntent
}

internal sealed interface OnboardingEffect {
    data object Finished : OnboardingEffect
    data object ShowSaveError : OnboardingEffect
}