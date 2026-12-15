package com.reading.alertpdf.feature.reader.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reading.alertpdf.R
import com.reading.alertpdf.core.common.result.AppResult
import com.reading.alertpdf.feature.comment.domain.usecase.AddCommentUseCase
import com.reading.alertpdf.feature.comment.domain.usecase.DeleteCommentUseCase
import com.reading.alertpdf.feature.comment.domain.usecase.ObserveBookCommentsUseCase
import com.reading.alertpdf.feature.comment.domain.usecase.UpdateCommentUseCase
import com.reading.alertpdf.feature.comment.domain.usecase.UpdateVoiceCommentUseCase
import com.reading.alertpdf.feature.highlight.domain.model.HighlightColor
import com.reading.alertpdf.feature.highlight.domain.model.HighlightRect
import com.reading.alertpdf.feature.highlight.domain.usecase.AddHighlightUseCase
import com.reading.alertpdf.feature.highlight.domain.usecase.ChangeHighlightColorUseCase
import com.reading.alertpdf.feature.highlight.domain.usecase.DeleteHighlightUseCase
import com.reading.alertpdf.feature.highlight.domain.usecase.ObserveHighlightsUseCase
import com.reading.alertpdf.feature.library.domain.usecase.ConfirmReadingPageUseCase
import com.reading.alertpdf.feature.library.domain.usecase.GetBookUseCase
import com.reading.alertpdf.feature.library.domain.usecase.SaveLastOpenedPageUseCase
import com.reading.alertpdf.feature.library.domain.usecase.VerifyBookPasswordUseCase
import com.reading.alertpdf.feature.reminders.domain.model.ReminderStatus
import com.reading.alertpdf.feature.reminders.domain.notification.ReminderNotifier
import com.reading.alertpdf.feature.reminders.domain.usecase.CancelReminderUseCase
import com.reading.alertpdf.feature.reminders.domain.usecase.GetHighlightReminderUseCase
import com.reading.alertpdf.feature.reminders.domain.usecase.MarkReminderDoneUseCase
import com.reading.alertpdf.feature.reminders.domain.usecase.ScheduleReminderUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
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
    private val verifyBookPassword: VerifyBookPasswordUseCase,
    private val observeHighlights: ObserveHighlightsUseCase,
    private val addHighlight: AddHighlightUseCase,
    private val changeHighlightColor: ChangeHighlightColorUseCase,
    private val deleteHighlight: DeleteHighlightUseCase,
    private val scheduleReminder: ScheduleReminderUseCase,
    private val getHighlightReminder: GetHighlightReminderUseCase,
    private val markReminderDone: MarkReminderDoneUseCase,
    private val reminderNotifier: ReminderNotifier,
    private val cancelReminder: CancelReminderUseCase,
    private val observeBookComments: ObserveBookCommentsUseCase,
    private val addComment: AddCommentUseCase,
    private val updateComment: UpdateCommentUseCase,
    private val updateVoiceComment: UpdateVoiceCommentUseCase,
    private val deleteComment: DeleteCommentUseCase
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
    private var pendingFocusId: Long? = null
    private var reminderJob: Job? = null

    init {
        load()
        observeBookHighlights()
        observeComments()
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
            ReaderIntent.ToggleViewMode -> _state.update {
                val nextMode = if (it.viewMode == ReaderViewMode.VERTICAL) {
                    ReaderViewMode.HORIZONTAL_PAGE
                } else {
                    ReaderViewMode.VERTICAL
                }
                it.copy(viewMode = nextMode)
            }
            ReaderIntent.ConfirmClicked -> confirm()
            ReaderIntent.Stopped -> save(_state.value.currentPage)

            is ReaderIntent.HighlightRequested ->
                _state.update { it.copy(pendingHighlight = PendingHighlight(intent.text, intent.rects)) }
            is ReaderIntent.ColorPicked -> saveHighlight(intent.color)
            is ReaderIntent.ColorPickedWithReminder -> saveHighlight(intent.color, thenRemind = true)
            ReaderIntent.ColorPickerDismissed -> _state.update { it.copy(pendingHighlight = null) }

            is ReaderIntent.HighlightTapped -> {
                _state.update {
                    it.copy(
                        selectedHighlightId = intent.id,
                        isChangingColor = false,
                        isConfirmingDelete = false,
                        selectedReminder = null
                    )
                }
                observeSelectedReminder(intent.id)
            }
            ReaderIntent.HighlightMenuDismissed -> closeHighlightMenu()
            ReaderIntent.HighlightChangeColorClicked -> _state.update { it.copy(isChangingColor = true) }
            ReaderIntent.HighlightChangeColorDismissed -> _state.update { it.copy(isChangingColor = false) }
            is ReaderIntent.HighlightColorSelected -> recolorSelected(intent.color)
            ReaderIntent.HighlightDeleteClicked -> _state.update { it.copy(isConfirmingDelete = true) }
            ReaderIntent.HighlightDeleteDismissed -> _state.update { it.copy(isConfirmingDelete = false) }
            ReaderIntent.HighlightDeleteConfirmed -> deleteSelected()

            ReaderIntent.HighlightAddReminderClicked -> _state.update { it.copy(isAddingReminder = true) }
            ReaderIntent.ReminderSheetDismissed -> closeHighlightMenu()
            is ReaderIntent.ReminderSaveClicked -> saveReminder(intent.triggerAtMillis)

            is ReaderIntent.OpenHighlight -> openHighlight(intent.highlightId)
            ReaderIntent.FocusHandled -> _state.update { it.copy(focusTarget = null) }
            ReaderIntent.ReminderDeleteClicked -> deleteReminder()

            is ReaderIntent.CommentsClicked -> _state.update { state ->
                if (intent.highlightId == null) {
                    state.copy(
                        isCommentsSheetVisible = true,
                        isAddingComment = false,
                        commentHighlightId = null,
                        pendingCommentAnchor = null,
                        selectedHighlightId = null
                    )
                } else {
                    val highlightAnchor = state.highlights
                        .firstOrNull { it.id == intent.highlightId }
                        ?.rects
                        ?.firstOrNull()
                        ?.let { r ->
                            CommentAnchor(page = r.page + 1, x = (r.left + r.right) / 2f, y = r.top)
                        }
                    state.copy(
                        isCommentsSheetVisible = false,
                        isAddingComment = true,
                        commentHighlightId = intent.highlightId,
                        pendingCommentAnchor = highlightAnchor,
                        selectedHighlightId = null
                    )
                }
            }
            is ReaderIntent.CommentRequestedAt -> _state.update {
                it.copy(
                    isCommentsSheetVisible = false,
                    isAddingComment = true,
                    commentHighlightId = null,
                    pendingCommentAnchor = CommentAnchor(
                        page = intent.page + 1,
                        x = intent.x,
                        y = intent.y
                    ),
                    selectedHighlightId = null
                )
            }
            ReaderIntent.CommentsDismissed -> _state.update {
                it.copy(
                    isCommentsSheetVisible = false,
                    isAddingComment = false,
                    commentHighlightId = null,
                    pendingCommentAnchor = null
                )
            }
            is ReaderIntent.AddTextComment -> addTextComment(intent.text)
            is ReaderIntent.AddVoiceComment -> addVoiceComment(intent.filePath, intent.durationMs)
            is ReaderIntent.UpdateComment -> updateBookComment(intent.commentId, intent.text)
            is ReaderIntent.UpdateVoiceComment -> updateBookVoiceComment(
                intent.commentId,
                intent.filePath,
                intent.durationMs
            )
            is ReaderIntent.DeleteComment -> deleteBookComment(intent.commentId)
            is ReaderIntent.CommentTapped -> _state.update { it.copy(selectedCommentId = intent.commentId) }
            is ReaderIntent.CommentNavigateClicked -> navigateToComment(intent.commentId)
            ReaderIntent.CommentDialogDismissed -> _state.update { it.copy(selectedCommentId = null) }
            is ReaderIntent.UnlockWithPassword -> unlockWithPassword(intent.password)
            ReaderIntent.BiometricUnlockSucceeded -> _state.update {
                it.copy(isLocked = false, unlockErrorRes = null)
            }
        }
    }

    private fun unlockWithPassword(password: String) {
        viewModelScope.launch {
            if (verifyBookPassword(bookId, password)) {
                _state.update { it.copy(isLocked = false, unlockErrorRes = null) }
            } else {
                _state.update { it.copy(unlockErrorRes = R.string.book_password_incorrect_error) }
            }
        }
    }

    private fun observeComments() {
        viewModelScope.launch {
            observeBookComments(bookId).collect { items ->
                _state.update { it.copy(comments = items) }
            }
        }
    }

    private fun addTextComment(text: String) {
        val currentState = _state.value
        val anchor = currentState.pendingCommentAnchor
        viewModelScope.launch {
            addComment(
                bookId = bookId,
                page = anchor?.page ?: (currentState.currentPage + 1),
                highlightId = currentState.commentHighlightId,
                anchorX = anchor?.x,
                anchorY = anchor?.y,
                textNote = text
            )
            _state.update {
                it.copy(
                    isAddingComment = false,
                    commentHighlightId = null,
                    pendingCommentAnchor = null
                )
            }
        }
    }

    private fun addVoiceComment(filePath: String, durationMs: Long) {
        val currentState = _state.value
        val anchor = currentState.pendingCommentAnchor
        viewModelScope.launch {
            addComment(
                bookId = bookId,
                page = anchor?.page ?: (currentState.currentPage + 1),
                highlightId = currentState.commentHighlightId,
                anchorX = anchor?.x,
                anchorY = anchor?.y,
                voiceFilePath = filePath,
                voiceDurationMs = durationMs
            )
            _state.update {
                it.copy(
                    isAddingComment = false,
                    commentHighlightId = null,
                    pendingCommentAnchor = null
                )
            }
        }
    }

    private fun updateBookComment(commentId: Long, text: String) {
        viewModelScope.launch {
            updateComment(commentId, text)
        }
    }

    private fun updateBookVoiceComment(commentId: Long, filePath: String, durationMs: Long) {
        viewModelScope.launch {
            updateVoiceComment(commentId, filePath, durationMs)
        }
    }

    private fun deleteBookComment(commentId: Long) {
        viewModelScope.launch {
            deleteComment(commentId)
            _state.update {
                if (it.selectedCommentId == commentId) it.copy(selectedCommentId = null) else it
            }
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
                    isLocked = book?.isProtected == true,
                    currentPage = book?.lastOpenedPage ?: 0
                )
            }
        }
    }

    private fun observeBookHighlights() {
        viewModelScope.launch {
            observeHighlights(bookId).collect { list ->
                val pending = pendingFocusId
                var target: HighlightRect? = null
                if (pending != null) {
                    pendingFocusId = null
                    target = list.firstOrNull { it.id == pending }?.rects?.firstRect()
                }
                _state.update {
                    it.copy(highlights = list, focusTarget = target ?: it.focusTarget)
                }
            }
        }
    }

    private fun saveHighlight(color: HighlightColor, thenRemind: Boolean = false) {
        val pending = _state.value.pendingHighlight ?: return
        val knownIds = _state.value.highlights.map { it.id }.toSet()
        _state.update { it.copy(pendingHighlight = null) }
        viewModelScope.launch {
            val result = addHighlight(bookId, pending.rects, pending.text, color)
            if (result is AppResult.Failure) {
                _effect.send(ReaderEffect.HighlightRejected(result.error))
                return@launch
            }
            if (!thenRemind) return@launch

               val newId = observeHighlights(bookId).first().firstOrNull { it.id !in knownIds }?.id
                ?: return@launch
            _state.update {
                it.copy(
                    selectedHighlightId = newId,
                    isChangingColor = false,
                    isConfirmingDelete = false,
                    isAddingReminder = true,
                    selectedReminder = null
                )
            }
            observeSelectedReminder(newId)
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
        viewModelScope.launch {
            // نلغي المنبّه والإشعار الأول، وإلا المنبّه يفضل مسجّل لحد ميعاده
            getHighlightReminder.getOnce(id)?.let { reminder ->
                reminderNotifier.cancel(reminder.id)
                cancelReminder(reminder.id)
            }
            deleteHighlight(id)
        }
    }

    private fun observeSelectedReminder(highlightId: Long) {
        reminderJob?.cancel()
        reminderJob = viewModelScope.launch {
            getHighlightReminder(highlightId).collect { reminder ->
                 val upcoming = reminder?.takeIf { it.status == ReminderStatus.PENDING }
                _state.update { it.copy(selectedReminder = upcoming) }
            }
        }
    }

    private fun deleteReminder() {
        val reminder = _state.value.selectedReminder ?: return
        closeHighlightMenu()
        viewModelScope.launch {
            reminderNotifier.cancel(reminder.id)
            cancelReminder(reminder.id)
            _effect.send(ReaderEffect.ReminderDeleted)
        }
    }

    private fun navigateToComment(commentId: Long) {
        val currentState = _state.value
        val comment = currentState.comments.firstOrNull { it.id == commentId } ?: return
        val maxPage = ((currentState.book?.pageCount ?: 1) - 1).coerceAtLeast(0)
        val targetPage = (comment.page - 1).coerceIn(0, maxPage)
        val fallbackRect = comment.highlightId?.let { highlightId ->
            currentState.highlights.firstOrNull { it.id == highlightId }?.rects?.firstRect()
        }
        val targetX = comment.anchorX ?: fallbackRect?.left
        val targetY = comment.anchorY ?: fallbackRect?.top

        _state.update {
            it.copy(
                isCommentsSheetVisible = false,
                currentPage = targetPage
            )
        }
        viewModelScope.launch {
            _effect.send(ReaderEffect.ScrollToComment(page = targetPage, x = targetX, y = targetY))
        }
    }

    private fun openHighlight(highlightId: Long) {
        val loaded = _state.value.highlights.firstOrNull { it.id == highlightId }
        if (loaded != null) {
            _state.update { it.copy(focusTarget = loaded.rects.firstRect()) }
        } else {
             pendingFocusId = highlightId
        }
        viewModelScope.launch {
            val reminder = getHighlightReminder.getOnce(highlightId) ?: return@launch
            reminderNotifier.cancel(reminder.id)
            if (reminder.status == ReminderStatus.FIRED) markReminderDone(reminder.id)
        }
    }

    private fun List<HighlightRect>.firstRect(): HighlightRect? =
        minWithOrNull(compareBy({ it.page }, { it.top }))

    private fun saveReminder(triggerAtMillis: Long) {
        val highlightId = _state.value.selectedHighlightId ?: return
        viewModelScope.launch {
            val result = scheduleReminder(highlightId, triggerAtMillis, System.currentTimeMillis())
            if (result is AppResult.Success) {
                closeHighlightMenu()
                _effect.send(ReaderEffect.ReminderSaved(triggerAtMillis))
            } else {
                _effect.send(ReaderEffect.ReminderTimeInPast)
            }
        }
    }

    private fun closeHighlightMenu() {
        reminderJob?.cancel()
        reminderJob = null
        _state.update {
            it.copy(
                selectedHighlightId = null,
                isChangingColor = false,
                isConfirmingDelete = false,
                isAddingReminder = false,
                selectedReminder = null
            )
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