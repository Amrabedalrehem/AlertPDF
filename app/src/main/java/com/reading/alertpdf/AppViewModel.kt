package com.reading.alertpdf

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reading.alertpdf.feature.onboarding.domain.usecase.ObserveOnboardingSeenUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

internal data class AppState(val hasSeenOnboarding: Boolean? = null)

@HiltViewModel
internal class AppViewModel @Inject constructor(
    observeOnboardingSeen: ObserveOnboardingSeenUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(AppState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            observeOnboardingSeen().collect { seen ->
                _state.update { it.copy(hasSeenOnboarding = seen) }
            }
        }
    }
}