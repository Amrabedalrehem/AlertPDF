package com.reading.alertpdf

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reading.alertpdf.core.common.result.AppResult
import com.reading.alertpdf.feature.library.domain.usecase.AddBookUseCase
import com.reading.alertpdf.feature.onboarding.domain.usecase.ObserveOnboardingSeenUseCase
import com.reading.alertpdf.feature.settings.domain.model.AppLanguage
import com.reading.alertpdf.feature.settings.domain.usecase.ObserveAppLanguageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

internal data class AppState(
    val hasSeenOnboarding: Boolean? = null,
    val appLanguage: AppLanguage = AppLanguage.SYSTEM
)

internal sealed interface AppEffect {
    data class OpenBook(val bookId: Long) : AppEffect
    data object ExternalOpenFailed : AppEffect
}

@HiltViewModel
internal class AppViewModel @Inject constructor(
    observeOnboardingSeen: ObserveOnboardingSeenUseCase,
    observeAppLanguage: ObserveAppLanguageUseCase,
    private val addBook: AddBookUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(AppState())
    val state = _state.asStateFlow()

    private val _effect = Channel<AppEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        viewModelScope.launch {
            observeOnboardingSeen().collect { seen ->
                _state.update { it.copy(hasSeenOnboarding = seen) }
            }
        }
        viewModelScope.launch {
            observeAppLanguage().collect { language ->
                _state.update { it.copy(appLanguage = language) }
            }
        }
    }

    fun openExternalPdf(uriString: String) {
        viewModelScope.launch {
            when (val result = addBook(uriString)) {
                is AppResult.Success -> _effect.send(AppEffect.OpenBook(result.value.bookId))
                is AppResult.Failure -> _effect.send(AppEffect.ExternalOpenFailed)
            }
        }
    }
}