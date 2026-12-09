package com.reading.alertpdf.feature.library.presentation.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reading.alertpdf.core.common.result.AppResult
import com.reading.alertpdf.feature.library.domain.model.readingPlan
import com.reading.alertpdf.feature.library.domain.usecase.ObserveBookUseCase
import com.reading.alertpdf.feature.library.domain.usecase.SetTargetDateUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = BookDetailsViewModel.Factory::class)
internal class BookDetailsViewModel @AssistedInject constructor(
    @Assisted private val bookId: Long,
    private val observeBook: ObserveBookUseCase,
    private val setTargetDate: SetTargetDateUseCase
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(bookId: Long): BookDetailsViewModel
    }

    private val _state = MutableStateFlow(BookDetailsState())
    val state = _state.asStateFlow()

    private val _effect = Channel<BookDetailsEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        observe()
    }

    fun onIntent(intent: BookDetailsIntent) {
        when (intent) {
            BookDetailsIntent.BackClicked -> send(BookDetailsEffect.NavigateBack)
            BookDetailsIntent.ContinueClicked -> send(BookDetailsEffect.OpenReader(bookId))
            BookDetailsIntent.EditTargetClicked -> _state.update { it.copy(isDatePickerVisible = true) }
            BookDetailsIntent.DatePickerDismissed -> _state.update { it.copy(isDatePickerVisible = false) }
            is BookDetailsIntent.DatePicked -> {
                _state.update { it.copy(isDatePickerVisible = false) }
                setTarget(intent.date)
            }
            BookDetailsIntent.ClearTargetClicked -> setTarget(null)
        }
    }

    private fun observe() {
        viewModelScope.launch {
            observeBook(bookId).collect { book ->
                val today = LocalDate.now()
                _state.update {
                    it.copy(
                        isLoading = false,
                        book = book,
                        notFound = book == null,
                        today = today,
                        plan = book?.readingPlan(today)
                    )
                }
            }
        }
    }

    private fun setTarget(date: LocalDate?) {
        viewModelScope.launch {
            val result = setTargetDate(bookId, date, LocalDate.now())
            if (result is AppResult.Failure) _effect.send(BookDetailsEffect.ShowDateError)
        }
    }

    private fun send(effect: BookDetailsEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}