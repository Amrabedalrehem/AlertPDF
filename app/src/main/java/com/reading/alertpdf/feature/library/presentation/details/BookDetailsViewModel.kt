package com.reading.alertpdf.feature.library.presentation.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reading.alertpdf.R
import com.reading.alertpdf.core.common.result.AppResult
import com.reading.alertpdf.feature.library.domain.model.readingPlan
import com.reading.alertpdf.feature.library.domain.usecase.ObserveBookUseCase
import com.reading.alertpdf.feature.library.domain.usecase.ProtectBookResult
import com.reading.alertpdf.feature.library.domain.usecase.ProtectBookUseCase
import com.reading.alertpdf.feature.library.domain.usecase.RemoveBookProtectionUseCase
import com.reading.alertpdf.feature.library.domain.usecase.SetTargetDateUseCase
import com.reading.alertpdf.feature.reminders.domain.model.ReminderListItem
import com.reading.alertpdf.feature.reminders.domain.model.ReminderStatus
import com.reading.alertpdf.feature.reminders.domain.usecase.ObserveReminderListUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = BookDetailsViewModel.Factory::class)
internal class BookDetailsViewModel @AssistedInject constructor(
    @Assisted private val bookId: Long,
    private val observeBook: ObserveBookUseCase,
    private val setTargetDate: SetTargetDateUseCase,
    private val observeReminderList: ObserveReminderListUseCase,
    private val protectBook: ProtectBookUseCase,
    private val removeBookProtection: RemoveBookProtectionUseCase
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
        observeReminders()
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
            is BookDetailsIntent.ReminderClicked ->
                send(BookDetailsEffect.OpenReader(bookId, intent.item.highlightId))
            BookDetailsIntent.SeeAllRemindersClicked ->
                send(BookDetailsEffect.NavigateToBookReminders(bookId))
            BookDetailsIntent.ProtectClicked -> _state.update {
                it.copy(isProtectDialogVisible = true, protectionErrorRes = null)
            }
            is BookDetailsIntent.ProtectSubmitted -> submitProtect(intent.password, intent.confirmPassword)
            BookDetailsIntent.ProtectDismissed -> _state.update {
                it.copy(isProtectDialogVisible = false, protectionErrorRes = null)
            }
            BookDetailsIntent.RemovePasswordClicked -> _state.update {
                it.copy(isRemovePasswordDialogVisible = true, protectionErrorRes = null)
            }
            is BookDetailsIntent.RemovePasswordSubmitted -> submitRemovePassword(intent.currentPassword)
            BookDetailsIntent.RemovePasswordDismissed -> _state.update {
                it.copy(isRemovePasswordDialogVisible = false, protectionErrorRes = null)
            }
        }
    }

    private fun submitProtect(password: String, confirmPassword: String) {
        viewModelScope.launch {
            when (protectBook(bookId, password, confirmPassword)) {
                ProtectBookResult.Success -> {
                    _state.update { it.copy(isProtectDialogVisible = false, protectionErrorRes = null) }
                    _effect.send(BookDetailsEffect.ShowMessage(R.string.book_protected_success))
                }
                ProtectBookResult.EmptyPassword ->
                    _state.update { it.copy(protectionErrorRes = R.string.book_password_empty_error) }
                ProtectBookResult.PasswordMismatch ->
                    _state.update { it.copy(protectionErrorRes = R.string.book_password_mismatch_error) }
            }
        }
    }

    private fun submitRemovePassword(currentPassword: String) {
        viewModelScope.launch {
            if (removeBookProtection(bookId, currentPassword)) {
                _state.update { it.copy(isRemovePasswordDialogVisible = false, protectionErrorRes = null) }
                _effect.send(BookDetailsEffect.ShowMessage(R.string.book_unprotected_success))
            } else {
                _state.update { it.copy(protectionErrorRes = R.string.book_password_incorrect_error) }
            }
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

    private fun observeReminders() {
        viewModelScope.launch {
            observeReminderList()
                .catch { emit(emptyList()) }
                .collect { items ->
                    _state.update { it.copy(reminders = items.forBook(bookId)) }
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

internal fun List<ReminderListItem>.forBook(bookId: Long): List<ReminderListItem> =
    filter { it.bookId == bookId }
        .sortedWith(
            compareBy<ReminderListItem> { it.status != ReminderStatus.PENDING }
                .thenBy { if (it.status == ReminderStatus.PENDING) it.triggerAt else -it.triggerAt }
        )