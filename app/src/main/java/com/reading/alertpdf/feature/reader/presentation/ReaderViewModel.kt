package com.reading.alertpdf.feature.reader.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reading.alertpdf.core.common.result.AppResult
import com.reading.alertpdf.feature.highlight.domain.model.HighlightColor
import com.reading.alertpdf.feature.highlight.domain.usecase.AddHighlightUseCase
import com.reading.alertpdf.feature.highlight.domain.usecase.ChangeHighlightColorUseCase
import com.reading.alertpdf.feature.highlight.domain.usecase.DeleteHighlightUseCase
import com.reading.alertpdf.feature.highlight.domain.usecase.ObserveHighlightsUseCase
import com.reading.alertpdf.feature.library.domain.usecase.ConfirmReadingPageUseCase
import com.reading.alertpdf.feature.library.domain.usecase.GetBookUseCase
import com.reading.alertpdf.feature.library.domain.usecase.SaveLastOpenedPageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@OptIn(FlowPreview::class)
@HiltViewModel
internal class ReaderViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getBook: GetBookUseCase,
    private val saveLastOpenedPage: SaveLastOpenedPageUseCase,
    private val confirmReadingPage: ConfirmReadingPageUseCase,
    private val observeHighlights: ObserveHighlightsUseCase,
    private val addHighlight: AddHighlightUseCase,
    private val changeHighlightColor: ChangeHighlightColorUseCase,
    private val deleteHighlight: DeleteHighlightUseCase
) : ViewModel() {

    private val bookId: Long = savedStateHandle[EXTRA_BOOK_ID] ?: -1L

    private val _state = MutableStateFlow(ReaderState())
    val state = _state.asStateFlow()

    private val _effect = Channel<ReaderEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private val pageChanges = MutableSharedFlow<Int>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    private var savedPage: Int? = null

    init {
        load()
        observeBookHighlights()
        viewModelScope.launch {
            pageChanges.debounce(PAGE_SAVE_DELAY_MS.milliseconds).distinctUntilChanged().collect { save(it) }
        }
    }

    fun onIntent(intent: ReaderIntent) {
        when (intent) {
            is ReaderIntent.PageChanged -> {
                _state.update { it.copy(currentPage = intent.page) }
                pageChanges.tryEmit(intent.page)
            }
            ReaderIntent.ConfirmClicked -> confirm()
            ReaderIntent.Stopped -> save(_state.value.currentPage)

            is ReaderIntent.HighlightRequested ->
                _state.update { it.copy(pendingHighlight = PendingHighlight(intent.text, intent.rects)) }
            is ReaderIntent.ColorPicked -> saveHighlight(intent.color)
            ReaderIntent.ColorPickerDismissed -> _state.update { it.copy(pendingHighlight = null) }

            is ReaderIntent.HighlightTapped -> _state.update {
                it.copy(selectedHighlightId = intent.id, isChangingColor = false, isConfirmingDelete = false)
            }
            ReaderIntent.HighlightMenuDismissed -> closeHighlightMenu()
            ReaderIntent.HighlightChangeColorClicked -> _state.update { it.copy(isChangingColor = true) }
            ReaderIntent.HighlightChangeColorDismissed -> _state.update { it.copy(isChangingColor = false) }
            is ReaderIntent.HighlightColorSelected -> recolorSelected(intent.color)
            ReaderIntent.HighlightDeleteClicked -> _state.update { it.copy(isConfirmingDelete = true) }
            ReaderIntent.HighlightDeleteDismissed -> _state.update { it.copy(isConfirmingDelete = false) }
            ReaderIntent.HighlightDeleteConfirmed -> deleteSelected()
        }
    }

    private fun load() {
        viewModelScope.launch {
            val book = getBook(bookId)
            savedPage = book?.lastOpenedPage
            if (book != null) {
                saveLastOpenedPage(bookId, book.lastOpenedPage)
            }
            _state.update {
                it.copy(
                    isLoading = false,
                    book = book,
                    notFound = book == null,
                    currentPage = book?.lastOpenedPage ?: 0
                )
            }
        }
    }

    private fun observeBookHighlights() {
        viewModelScope.launch {
            observeHighlights(bookId).collect { list ->
                _state.update { it.copy(highlights = list) }
            }
        }
    }

    private fun saveHighlight(color: HighlightColor) {
        val pending = _state.value.pendingHighlight ?: return
        _state.update { it.copy(pendingHighlight = null) }
        viewModelScope.launch {
            val result = addHighlight(bookId, pending.rects, pending.text, color)
            if (result is AppResult.Failure) _effect.send(ReaderEffect.HighlightRejected(result.error))
        }
    }

    private fun recolorSelected(color: HighlightColor) {
        val id = _state.value.selectedHighlightId ?: return
        closeHighlightMenu()
        viewModelScope.launch { changeHighlightColor(id, color) }
    }

    private fun deleteSelected() {
        val id = _state.value.selectedHighlightId ?: return
        closeHighlightMenu()
        viewModelScope.launch { deleteHighlight(id) }
    }

    private fun closeHighlightMenu() {
        _state.update {
            it.copy(selectedHighlightId = null, isChangingColor = false, isConfirmingDelete = false)
        }
    }

    private fun confirm() {
        val page = _state.value.currentPage + 1
        viewModelScope.launch {
            val confirmed = confirmReadingPage(bookId, page) ?: return@launch
            _state.update { it.copy(book = it.book?.copy(confirmedPage = confirmed)) }
            _effect.send(ReaderEffect.PageConfirmed(confirmed))
        }
    }

    private fun save(page: Int) {
        if (_state.value.book == null || page == savedPage) return
        savedPage = page
        viewModelScope.launch { saveLastOpenedPage(bookId, page) }
    }

    private companion object {
        const val PAGE_SAVE_DELAY_MS = 500L
    }
}