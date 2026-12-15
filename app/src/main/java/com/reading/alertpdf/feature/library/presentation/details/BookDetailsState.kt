package com.reading.alertpdf.feature.library.presentation.details

import com.reading.alertpdf.feature.library.domain.model.Book
import com.reading.alertpdf.feature.library.domain.model.ReadingPlan
import com.reading.alertpdf.feature.reminders.domain.model.ReminderListItem
import java.time.LocalDate

internal data class BookDetailsState(
    val isLoading: Boolean = true,
    val book: Book? = null,
    val plan: ReadingPlan? = null,
    val reminders: List<ReminderListItem> = emptyList(),
    val today: LocalDate = LocalDate.now(),
    val isDatePickerVisible: Boolean = false,
    val isProtectDialogVisible: Boolean = false,
    val isRemovePasswordDialogVisible: Boolean = false,
    val protectionErrorRes: Int? = null,
    val notFound: Boolean = false
)

internal sealed interface BookDetailsIntent {
    data object BackClicked : BookDetailsIntent
    data object ContinueClicked : BookDetailsIntent
    data object EditTargetClicked : BookDetailsIntent
    data object DatePickerDismissed : BookDetailsIntent
    data class DatePicked(val date: LocalDate) : BookDetailsIntent
    data object ClearTargetClicked : BookDetailsIntent
    data class ReminderClicked(val item: ReminderListItem) : BookDetailsIntent
    data object SeeAllRemindersClicked : BookDetailsIntent
    data object ProtectClicked : BookDetailsIntent
    data class ProtectSubmitted(val password: String, val confirmPassword: String) : BookDetailsIntent
    data object ProtectDismissed : BookDetailsIntent
    data object RemovePasswordClicked : BookDetailsIntent
    data class RemovePasswordSubmitted(val currentPassword: String) : BookDetailsIntent
    data object RemovePasswordDismissed : BookDetailsIntent
}

internal sealed interface BookDetailsEffect {
    data object NavigateBack : BookDetailsEffect
    data class OpenReader(val bookId: Long, val highlightId: Long? = null) : BookDetailsEffect
    data class NavigateToBookReminders(val bookId: Long) : BookDetailsEffect
    data object ShowDateError : BookDetailsEffect
    data class ShowMessage(val messageRes: Int) : BookDetailsEffect
}