package com.reading.alertpdf.feature.onboarding.presentation.onboarding

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reading.alertpdf.feature.onboarding.domain.usecase.CompleteOnboardingUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

private const val KEY_PAGE = "page"

@HiltViewModel
internal class OnboardingViewModel @Inject constructor(
    private val completeOnboarding: CompleteOnboardingUseCase,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow(
        OnboardingState(currentPage = savedStateHandle[KEY_PAGE] ?: 0)
    )
    val state = _state.asStateFlow()

    private val _effect = Channel<OnboardingEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun onIntent(intent: OnboardingIntent) {
        when (intent) {
            is OnboardingIntent.PageChanged -> goTo(intent.page)
            OnboardingIntent.NextClicked ->
                if (_state.value.isLastPage) finish()
                else goTo(_state.value.currentPage + 1)

            OnboardingIntent.SkipClicked -> finish()
            OnboardingIntent.BackPressed -> goTo(_state.value.currentPage - 1)
        }
    }

    private fun goTo(page: Int) {
        val target = page.coerceIn(0, ONBOARDING_PAGE_COUNT - 1)
        savedStateHandle[KEY_PAGE] = target
        _state.update { it.copy(currentPage = target) }
    }

    private fun finish() {
        if (_state.value.isSaving) return
        _state.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            if (completeOnboarding()) {
                _effect.send(OnboardingEffect.Finished)
            } else {
                _state.update { it.copy(isSaving = false) }
                _effect.send(OnboardingEffect.ShowSaveError)
            }
        }
    }
}