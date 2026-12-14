package com.reading.alertpdf.feature.library.presentation.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.reading.alertpdf.R
import com.reading.alertpdf.core.designsystem.component.AppButton
import com.reading.alertpdf.core.designsystem.component.ReadingProgress
import com.reading.alertpdf.core.designsystem.theme.AlertPDFTheme
import com.reading.alertpdf.feature.highlight.domain.model.HighlightColor
import com.reading.alertpdf.feature.library.domain.model.Book
import com.reading.alertpdf.feature.library.domain.model.ReadingPlan
import com.reading.alertpdf.feature.library.presentation.details.components.ReadingPlanCard
import com.reading.alertpdf.feature.library.presentation.library.components.LibraryStateMessage
import com.reading.alertpdf.feature.reminders.domain.model.ReminderListItem
import com.reading.alertpdf.feature.reminders.domain.model.ReminderStatus
import com.reading.alertpdf.feature.reminders.presentation.components.ReminderCard
import com.reading.alertpdf.ui.theme.Dimens
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
internal fun BookDetailsRoute(
    bookId: Long,
    onBack: () -> Unit,
    onOpenReader: (Long, Long?) -> Unit,
    onSeeAllReminders: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BookDetailsViewModel = hiltViewModel<BookDetailsViewModel, BookDetailsViewModel.Factory>(
        creationCallback = { factory -> factory.create(bookId) }
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val currentOnBack by rememberUpdatedState(onBack)
    val currentOnOpenReader by rememberUpdatedState(onOpenReader)
    val currentOnSeeAllReminders by rememberUpdatedState(onSeeAllReminders)
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.effect.collect { effect ->
                when (effect) {
                    BookDetailsEffect.NavigateBack -> currentOnBack()
                    is BookDetailsEffect.OpenReader ->
                        currentOnOpenReader(effect.bookId, effect.highlightId)
                    is BookDetailsEffect.NavigateToBookReminders ->
                        currentOnSeeAllReminders(effect.bookId)
                    BookDetailsEffect.ShowDateError ->
                        snackbarHostState.showSnackbar(context.getString(R.string.details_date_in_past))
                }
            }
        }
    }

    BookDetailsScreen(state, viewModel::onIntent, modifier, snackbarHostState)
}

@Composable
internal fun BookDetailsScreen(
    state: BookDetailsState,
    onIntent: (BookDetailsIntent) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    Scaffold(
        modifier = modifier,
         contentWindowInsets = WindowInsets(0.dp),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onIntent(BookDetailsIntent.BackClicked) }) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.details_back)
                    )
                }
                Text(
                    stringResource(R.string.library_book_details),
                    style = MaterialTheme.typography.titleLarge
                )
            }

            val book = state.book
            val plan = state.plan
            when {
                state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                state.notFound || book == null || plan == null -> LibraryStateMessage(
                    icon = rememberVectorPainter(Icons.Default.Warning),
                    title = stringResource(R.string.details_not_found),
                    actionLabel = stringResource(R.string.details_back),
                    onActionClick = { onIntent(BookDetailsIntent.BackClicked) }
                )
                else -> BookDetailsContent(book, plan, state.reminders, onIntent)
            }
        }
    }

    if (state.isDatePickerVisible) {
        TargetDatePickerDialog(
            today = state.today,
            initial = state.book?.targetDate,
            onConfirm = { onIntent(BookDetailsIntent.DatePicked(it)) },
            onDismiss = { onIntent(BookDetailsIntent.DatePickerDismissed) }
        )
    }
}

@Composable
private fun BookDetailsContent(
    book: Book,
    plan: ReadingPlan,
    reminders: List<ReminderListItem>,
    onIntent: (BookDetailsIntent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Dimens.SpaceMd),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpaceMd)
    ) {
        Card(Modifier.fillMaxWidth()) {
            Column(
                Modifier.padding(Dimens.SpaceMd),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)
            ) {
                Text(book.title, style = MaterialTheme.typography.titleLarge)
                Text(
                    pluralStringResource(R.plurals.details_page_count, book.pageCount, book.pageCount),
                    style = MaterialTheme.typography.bodyMedium
                )
                ReadingProgress(book.progress, book.remainingPages)
            }
        }

        ReadingPlanCard(
            targetDate = book.targetDate,
            plan = plan,
            onEditClick = { onIntent(BookDetailsIntent.EditTargetClicked) },
            onClearClick = { onIntent(BookDetailsIntent.ClearTargetClicked) }
        )

        AppButton(
            text = stringResource(R.string.continue_reading),
            onClick = { onIntent(BookDetailsIntent.ContinueClicked) },
            modifier = Modifier.fillMaxWidth()
        )

        BookRemindersSection(
            reminders = reminders,
            onReminderClick = { onIntent(BookDetailsIntent.ReminderClicked(it)) },
            onSeeAllClick = { onIntent(BookDetailsIntent.SeeAllRemindersClicked) }
        )
    }
}

@Composable
private fun BookRemindersSection(
    reminders: List<ReminderListItem>,
    onReminderClick: (ReminderListItem) -> Unit,
    onSeeAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.details_book_reminders, reminders.size),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = onSeeAllClick) {
                Text(stringResource(R.string.details_see_all))
            }
        }

        if (reminders.isEmpty()) {
            Text(
                text = stringResource(R.string.details_reminders_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            reminders.take(2).forEach { item ->
                key(item.reminderId) {
                    ReminderCard(
                        item = item,
                        onClick = { onReminderClick(item) },
                        showBookTitle = false
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TargetDatePickerDialog(
    today: LocalDate,
    initial: LocalDate?,
    onConfirm: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    val todayMillis = today.toUtcMillis()
    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = (initial?.takeIf { !it.isBefore(today) } ?: today).toUtcMillis(),
        selectableDates = object : SelectableDates {
             override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis >= todayMillis
        }
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                enabled = pickerState.selectedDateMillis != null,
                onClick = {
                    pickerState.selectedDateMillis?.let { onConfirm(it.toUtcLocalDate()) }
                }
            ) { Text(stringResource(R.string.details_date_confirm)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.library_cancel)) }
        }
    ) {
        DatePicker(state = pickerState)
    }
}

 private fun LocalDate.toUtcMillis(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

private fun Long.toUtcLocalDate(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

private val previewBook = Book(
    id = 1,
    title = "مبادئ الذكاء الاصطناعي",
    filePath = "",
    pageCount = 300,
    addedAt = Instant.EPOCH,
    confirmedPage = 120,
    targetDate = LocalDate.of(2026, 12, 31)
)

private val previewReminders = listOf(
    ReminderListItem(
        reminderId = 1,
        highlightId = 10,
        bookId = 1,
        bookTitle = "مبادئ الذكاء الاصطناعي",
        page = 112,
        text = "تُستخدم خوارزمية البحث A* لإيجاد أقصر مسار بكفاءة عند توفر دالة إرشادية مقبولة.",
        color = HighlightColor.YELLOW,
        triggerAt = Instant.now().plusSeconds(86_400).toEpochMilli(),
        status = ReminderStatus.PENDING
    ),
    ReminderListItem(
        reminderId = 2,
        highlightId = 11,
        bookId = 1,
        bookTitle = "مبادئ الذكاء الاصطناعي",
        page = 98,
        text = "مراجعة مقارنة الأداء بين خوارزمية التراجع الخلفي والبحث المحدود بالعمق.",
        color = HighlightColor.YELLOW,
        triggerAt = Instant.now().plusSeconds(172_800).toEpochMilli(),
        status = ReminderStatus.PENDING
    )
)

@Preview(locale = "ar", showBackground = true)
@Composable
private fun BookDetailsOnTrackPreview() {
    AlertPDFTheme {
        BookDetailsScreen(
            BookDetailsState(
                isLoading = false,
                book = previewBook,
                plan = ReadingPlan.OnTrack(pagesPerDay = 9, daysLeft = 20),
                reminders = previewReminders
            ),
            onIntent = {}
        )
    }
}

@Preview(locale = "ar", showBackground = true)
@Composable
private fun BookDetailsNoTargetPreview() {
    AlertPDFTheme {
        BookDetailsScreen(
            BookDetailsState(
                isLoading = false,
                book = previewBook.copy(targetDate = null),
                plan = ReadingPlan.NoTarget
            ),
            onIntent = {}
        )
    }
}

@Preview(locale = "ar", showBackground = true)
@Composable
private fun BookDetailsLoadingPreview() {
    AlertPDFTheme { BookDetailsScreen(BookDetailsState(), onIntent = {}) }
}