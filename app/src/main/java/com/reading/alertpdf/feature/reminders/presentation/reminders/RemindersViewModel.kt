package com.reading.alertpdf.feature.reminders.presentation.reminders

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reading.alertpdf.feature.reminders.domain.model.ReminderListItem
import com.reading.alertpdf.feature.reminders.domain.model.ReminderStatus
import com.reading.alertpdf.feature.reminders.domain.usecase.ObserveReminderListUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
internal class RemindersViewModel @Inject constructor(
    private val observeReminders: ObserveReminderListUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(RemindersState())
    val state = _state.asStateFlow()

    private val _effect = Channel<RemindersEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        viewModelScope.launch {
            observeReminders()
                .catch { e ->
                     emit(emptyList())
                }
                .collect { items -> publish(items) }
        }
    }

    fun onIntent(intent: RemindersIntent) {
        when (intent) {
            is RemindersIntent.TabSelected ->
                _state.update { it.copy(selectedTab = intent.tab) }

            is RemindersIntent.ReminderClicked -> viewModelScope.launch {
                _effect.send(RemindersEffect.OpenReader(intent.item.bookId, intent.item.highlightId))
            }
        }
    }

    private fun publish(items: List<ReminderListItem>) {
        val upcoming = items
            .filter { it.status == ReminderStatus.PENDING }
            .sortedBy { it.triggerAt }
        val finished = items
            .filter { it.status != ReminderStatus.PENDING }
            .sortedByDescending { it.triggerAt }
        _state.update { it.copy(isLoading = false, upcoming = upcoming, finished = finished) }
    }

    private companion object {
        const val TAG = "Reminders"
    }
}