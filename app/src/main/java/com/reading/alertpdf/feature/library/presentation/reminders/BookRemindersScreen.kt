package com.reading.alertpdf.feature.library.presentation.reminders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.reading.alertpdf.R
import com.reading.alertpdf.core.designsystem.theme.AlertPDFTheme
import com.reading.alertpdf.feature.highlight.domain.model.HighlightColor
import com.reading.alertpdf.feature.reminders.domain.model.ReminderListItem
import com.reading.alertpdf.feature.reminders.domain.model.ReminderStatus
import com.reading.alertpdf.feature.reminders.presentation.components.ReminderCard
import com.reading.alertpdf.ui.theme.Dimens
import java.time.Instant

@Composable
internal fun BookRemindersRoute(
    bookId: Long,
    onBack: () -> Unit,
    onOpenReader: (Long, Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BookRemindersViewModel = hiltViewModel<BookRemindersViewModel, BookRemindersViewModel.Factory>(
        creationCallback = { factory -> factory.create(bookId) }
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.effect.collect { effect ->
                when (effect) {
                    BookRemindersEffect.NavigateBack -> onBack()
                    is BookRemindersEffect.OpenReader ->
                        onOpenReader(effect.bookId, effect.highlightId)
                }
            }
        }
    }

    BookRemindersScreen(
        state = state,
        onIntent = viewModel::onIntent,
        modifier = modifier
    )
}

@Composable
internal fun BookRemindersScreen(
    state: BookRemindersState,
    onIntent: (BookRemindersIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0.dp)
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = Dimens.SpaceMd)
            ) {
                IconButton(onClick = { onIntent(BookRemindersIntent.BackClicked) }) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.details_back)
                    )
                }
                Text(
                    text = state.bookTitle ?: stringResource(R.string.book_reminders_title),
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            when {
                state.isLoading -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }

                state.reminders.isEmpty() -> Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(Dimens.SpaceLg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.details_reminders_empty),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(Dimens.SpaceMd),
                    verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)
                ) {
                    items(state.reminders, key = { it.reminderId }) { item ->
                        ReminderCard(
                            item = item,
                            onClick = { onIntent(BookRemindersIntent.ReminderClicked(item)) },
                            showBookTitle = false
                        )
                    }
                }
            }
        }
    }
}

@Preview(locale = "ar", showBackground = true)
@Composable
private fun BookRemindersScreenPreview() {
    AlertPDFTheme {
        BookRemindersScreen(
            state = BookRemindersState(
                isLoading = false,
                bookTitle = "مبادئ الذكاء الاصطناعي",
                reminders = listOf(
                    ReminderListItem(
                        reminderId = 1,
                        highlightId = 10,
                        bookId = 1,
                        bookTitle = "مبادئ الذكاء الاصطناعي",
                        page = 112,
                        text = "تُستخدم خوارزمية البحث A* لإيجاد أقصر مسار بكفاءة.",
                        color = HighlightColor.YELLOW,
                        triggerAt = Instant.now().plusSeconds(86_400).toEpochMilli(),
                        status = ReminderStatus.PENDING
                    )
                )
            ),
            onIntent = {}
        )
    }
}
