package com.reading.alertpdf.feature.reader.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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

@OptIn(FlowPreview::class)
@HiltViewModel
internal class ReaderViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getBook: GetBookUseCase,
    private val saveLastOpenedPage: SaveLastOpenedPageUseCase,
    private val confirmReadingPage: ConfirmReadingPageUseCase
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
        viewModelScope.launch {
            pageChanges.debounce(PAGE_SAVE_DELAY_MS).distinctUntilChanged().collect { save(it) }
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
        }
    }

    private fun load() {
        viewModelScope.launch {
            val book = getBook(bookId)
            savedPage = book?.lastOpenedPage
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