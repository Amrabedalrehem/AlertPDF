package com.reading.alertpdf.feature.library.presentation.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reading.alertpdf.core.common.result.AppResult
import com.reading.alertpdf.feature.library.domain.model.AddBookResult
import com.reading.alertpdf.feature.library.domain.usecase.AddBookUseCase
import com.reading.alertpdf.feature.library.domain.usecase.DeleteBookUseCase
import com.reading.alertpdf.feature.library.domain.usecase.ObserveBooksUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@HiltViewModel
internal class LibraryViewModel @Inject constructor(
    private val observeBooks: ObserveBooksUseCase,
    private val addBook: AddBookUseCase,
    private val deleteBook: DeleteBookUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(LibraryState())
    val state = _state.asStateFlow()

    private val _effect = Channel<LibraryEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private var observeJob: Job? = null

    init {
        observe()
    }

    fun onIntent(intent: LibraryIntent) {
        when (intent) {
            LibraryIntent.AddPdfClicked ->
                if (!_state.value.isAdding) send(LibraryEffect.OpenPdfPicker)
            is LibraryIntent.PdfPicked -> intent.uri?.let(::add)
            is LibraryIntent.BookClicked -> send(LibraryEffect.NavigateToDetails(intent.bookId))
            is LibraryIntent.ContinueClicked -> send(LibraryEffect.OpenReader(intent.bookId))
            is LibraryIntent.DeleteClicked -> _state.update { it.copy(pendingDeleteId = intent.bookId) }
            LibraryIntent.DeleteConfirmed -> confirmDelete()
            LibraryIntent.DeleteDismissed -> _state.update { it.copy(pendingDeleteId = null) }
            LibraryIntent.RetryClicked -> observe()
        }
    }

    private fun observe() {
        observeJob?.cancel()
        _state.update { it.copy(isLoading = true, loadFailed = false) }
        observeJob = viewModelScope.launch {
            observeBooks()
                .catch { _state.update { state -> state.copy(isLoading = false, loadFailed = true) } }
                .collect { books ->
                    _state.update { it.copy(books = books, isLoading = false, loadFailed = false) }
                }
        }
    }

    private fun add(uri: String) {
        if (_state.value.isAdding) return
        _state.update { it.copy(isAdding = true) }
        viewModelScope.launch {
            val result = addBook(uri)
            _state.update { it.copy(isAdding = false) }
            when (result) {
                is AppResult.Success -> when (val added = result.value) {
                    is AddBookResult.Added -> Unit
                    is AddBookResult.AlreadyExists -> _effect.send(LibraryEffect.OpenReader(added.bookId))
                }
                is AppResult.Failure -> _effect.send(LibraryEffect.ShowAddError(result.error))
            }
        }
    }

    private fun confirmDelete() {
        val bookId = _state.value.pendingDeleteId ?: return
        _state.update { it.copy(pendingDeleteId = null) }
        viewModelScope.launch { deleteBook(bookId) }
    }

    private fun send(effect: LibraryEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}