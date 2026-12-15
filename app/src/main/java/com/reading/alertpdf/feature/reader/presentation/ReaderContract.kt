package com.reading.alertpdf.feature.reader.presentation

import com.reading.alertpdf.feature.comment.domain.model.BookComment
import com.reading.alertpdf.feature.highlight.domain.model.AddHighlightError
import com.reading.alertpdf.feature.highlight.domain.model.BookHighlight
import com.reading.alertpdf.feature.highlight.domain.model.HighlightColor
import com.reading.alertpdf.feature.highlight.domain.model.HighlightRect
import com.reading.alertpdf.feature.library.domain.model.Book
import com.reading.alertpdf.feature.reminders.domain.model.Reminder

internal const val EXTRA_BOOK_ID = "book_id"
internal const val EXTRA_HIGHLIGHT_ID = "highlight_id"

internal enum class ReaderViewMode {
    VERTICAL,
    HORIZONTAL_PAGE
}

internal data class PendingHighlight(val text: String, val rects: List<HighlightRect>)

internal data class CommentAnchor(val page: Int, val x: Float, val y: Float)

internal data class ReaderState(
    val isLoading: Boolean = true,
    val book: Book? = null,
    val notFound: Boolean = false,
    val isLocked: Boolean = false,
    val unlockErrorRes: Int? = null,
    val currentPage: Int = 0,
    val viewMode: ReaderViewMode = ReaderViewMode.VERTICAL,
    val highlights: List<BookHighlight> = emptyList(),
    val pendingHighlight: PendingHighlight? = null,
    val selectedHighlightId: Long? = null,
    val isChangingColor: Boolean = false,
    val isConfirmingDelete: Boolean = false,
    val isAddingReminder: Boolean = false,
    val focusTarget: HighlightRect? = null,
    val selectedReminder: Reminder? = null,
    val comments: List<BookComment> = emptyList(),
    val isCommentsSheetVisible: Boolean = false,
    val isAddingComment: Boolean = false,
    val commentHighlightId: Long? = null,
    val pendingCommentAnchor: CommentAnchor? = null,
    val selectedCommentId: Long? = null
)

internal sealed interface ReaderIntent {
    data class PageChanged(val page: Int) : ReaderIntent
    data object ToggleViewMode : ReaderIntent
    data object ConfirmClicked : ReaderIntent
    data object Stopped : ReaderIntent

    data class HighlightRequested(val text: String, val rects: List<HighlightRect>) : ReaderIntent
    data class ColorPicked(val color: HighlightColor) : ReaderIntent
    data class ColorPickedWithReminder(val color: HighlightColor) : ReaderIntent
    data object ColorPickerDismissed : ReaderIntent

    data class HighlightTapped(val id: Long) : ReaderIntent
    data object HighlightMenuDismissed : ReaderIntent
    data object HighlightChangeColorClicked : ReaderIntent
    data object HighlightChangeColorDismissed : ReaderIntent
    data class HighlightColorSelected(val color: HighlightColor) : ReaderIntent
    data object HighlightDeleteClicked : ReaderIntent
    data object HighlightDeleteDismissed : ReaderIntent
    data object HighlightDeleteConfirmed : ReaderIntent

    data object HighlightAddReminderClicked : ReaderIntent
    data object ReminderSheetDismissed : ReaderIntent
    data class ReminderSaveClicked(val triggerAtMillis: Long) : ReaderIntent

    data class OpenHighlight(val highlightId: Long) : ReaderIntent
    data object FocusHandled : ReaderIntent
    data object ReminderDeleteClicked : ReaderIntent

    data class CommentsClicked(val highlightId: Long? = null) : ReaderIntent
    data class CommentRequestedAt(val page: Int, val x: Float, val y: Float) : ReaderIntent
    data object CommentsDismissed : ReaderIntent
    data class AddTextComment(val text: String) : ReaderIntent
    data class AddVoiceComment(val filePath: String, val durationMs: Long) : ReaderIntent
    data class UpdateComment(val commentId: Long, val text: String) : ReaderIntent
    data class UpdateVoiceComment(
        val commentId: Long,
        val filePath: String,
        val durationMs: Long
    ) : ReaderIntent
    data class DeleteComment(val commentId: Long) : ReaderIntent
    data class CommentTapped(val commentId: Long) : ReaderIntent
    data class CommentNavigateClicked(val commentId: Long) : ReaderIntent
    data object CommentDialogDismissed : ReaderIntent

    data class UnlockWithPassword(val password: String) : ReaderIntent
    data object BiometricUnlockSucceeded : ReaderIntent
}

internal sealed interface ReaderEffect {
    data class PageConfirmed(val page: Int) : ReaderEffect
    data class HighlightRejected(val error: AddHighlightError) : ReaderEffect
    data class ReminderSaved(val triggerAtMillis: Long) : ReaderEffect
    data object ReminderTimeInPast : ReaderEffect
    data object ReminderDeleted : ReaderEffect
    data class ScrollToComment(val page: Int, val x: Float?, val y: Float?) : ReaderEffect
}