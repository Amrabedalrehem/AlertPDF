package com.reading.alertpdf

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reading.alertpdf.core.common.result.AppResult
import com.reading.alertpdf.feature.library.domain.model.AddBookResult
import com.reading.alertpdf.feature.library.domain.usecase.AddBookUseCase
import com.reading.alertpdf.feature.library.domain.usecase.ObserveBooksUseCase
import com.reading.alertpdf.feature.onboarding.domain.usecase.ObserveOnboardingSeenUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

internal data class AppState(val hasSeenOnboarding: Boolean? = null)

internal sealed interface AppEffect {
    data class OpenBook(val bookId: Long) : AppEffect
    data object ExternalOpenFailed : AppEffect
}

@HiltViewModel
internal class AppViewModel @Inject constructor(
    observeOnboardingSeen: ObserveOnboardingSeenUseCase,
    private val addBook: AddBookUseCase,
    private val observeBooks: ObserveBooksUseCase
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
    }

    fun openExternalPdf(uriString: String) {
        viewModelScope.launch {
            when (val result = addBook(uriString)) {
                is AppResult.Success -> {
                    val bookId = when (val value = result.value) {
                        is AddBookResult.AlreadyExists -> value.bookId
                        AddBookResult.Added -> observeBooks().first().maxByOrNull { it.id }?.id
                    }
                    if (bookId != null) {
                        _effect.send(AppEffect.OpenBook(bookId))
                    } else {
                        _effect.send(AppEffect.ExternalOpenFailed)
                    }
                }
                is AppResult.Failure -> _effect.send(AppEffect.ExternalOpenFailed)
            }
        }
    }
}