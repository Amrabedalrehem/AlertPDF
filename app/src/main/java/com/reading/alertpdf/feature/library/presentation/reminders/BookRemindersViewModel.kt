package com.reading.alertpdf.feature.library.presentation.reminders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reading.alertpdf.feature.library.domain.usecase.ObserveBookUseCase
import com.reading.alertpdf.feature.library.presentation.details.forBook
import com.reading.alertpdf.feature.reminders.domain.usecase.ObserveReminderListUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = BookRemindersViewModel.Factory::class)
internal class BookRemindersViewModel @AssistedInject constructor(
    @Assisted private val bookId: Long,
    private val observeBook: ObserveBookUseCase,
    private val observeReminderList: ObserveReminderListUseCase
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(bookId: Long): BookRemindersViewModel
    }

    private val _state = MutableStateFlow(BookRemindersState())
    val state = _state.asStateFlow()

    private val _effect = Channel<BookRemindersEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        observeBookTitle()
        observeReminders()
    }

    fun onIntent(intent: BookRemindersIntent) {
        when (intent) {
            BookRemindersIntent.BackClicked -> send(BookRemindersEffect.NavigateBack)
            is BookRemindersIntent.ReminderClicked ->
                send(BookRemindersEffect.OpenReader(bookId, intent.item.highlightId))
        }
    }

    private fun observeBookTitle() {
        viewModelScope.launch {
            observeBook(bookId)
                .catch { emit(null) }
                .collect { book ->
                    _state.update { it.copy(bookTitle = book?.title) }
                }
        }
    }

    private fun observeReminders() {
        viewModelScope.launch {
            observeReminderList()
                .catch { emit(emptyList()) }
                .collect { items ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            reminders = items.forBook(bookId)
                        )
                    }
                }
        }
    }

    private fun send(effect: BookRemindersEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}
