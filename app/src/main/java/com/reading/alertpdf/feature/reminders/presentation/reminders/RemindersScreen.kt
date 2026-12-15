package com.reading.alertpdf.feature.reminders.presentation.reminders

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.reading.alertpdf.R
import com.reading.alertpdf.core.designsystem.theme.AlertPDFTheme
import com.reading.alertpdf.feature.highlight.domain.model.HighlightColor
import com.reading.alertpdf.feature.reader.presentation.ReaderActivity
import com.reading.alertpdf.feature.reminders.domain.model.ReminderListItem
import com.reading.alertpdf.feature.reminders.domain.model.ReminderStatus
import com.reading.alertpdf.feature.reminders.presentation.components.ReminderCard
import com.reading.alertpdf.ui.theme.Dimens
import com.reading.alertpdf.ui.theme.OutlineSubtle


private tailrec fun Context.findActivity(): Activity? =
    when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }

@Composable
internal fun RemindersRoute(
    modifier: Modifier = Modifier,
    viewModel: RemindersViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is RemindersEffect.OpenReader -> {
                    val sourceTaskId = context.findActivity()?.taskId ?: -1
                    context.startActivity(
                        ReaderActivity.intent(
                            context = context,
                            bookId = effect.bookId,
                            sourceTaskId = sourceTaskId,
                            highlightId = effect.highlightId
                        )
                    )
                }
            }
        }
    }

    RemindersScreen(
        state = state,
        onIntent = viewModel::onIntent,
        modifier = modifier
    )
}

@Composable
internal fun RemindersScreen(
    state: RemindersState,
    onIntent: (RemindersIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(R.string.tab_reminders),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = Dimens.SpaceMd, vertical = Dimens.SpaceMd)
            )
        }
        HorizontalDivider(color = OutlineSubtle, thickness = 1.dp)

        TabRow(
            selectedTabIndex = state.selectedTab.ordinal,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            divider = { HorizontalDivider(color = OutlineSubtle, thickness = 1.dp) }
        ) {
            Tab(
                selected = state.selectedTab == RemindersTab.Upcoming,
                onClick = { onIntent(RemindersIntent.TabSelected(RemindersTab.Upcoming)) },
                selectedContentColor = MaterialTheme.colorScheme.primary,
                unselectedContentColor = MaterialTheme.colorScheme.outline,
                text = {
                    Text(
                        text = stringResource(R.string.reminders_tab_upcoming, state.upcoming.size),
                        fontWeight = if (state.selectedTab == RemindersTab.Upcoming) {
                            FontWeight.SemiBold
                        } else {
                            FontWeight.Normal
                        }
                    )
                }
            )
            Tab(
                selected = state.selectedTab == RemindersTab.Finished,
                onClick = { onIntent(RemindersIntent.TabSelected(RemindersTab.Finished)) },
                selectedContentColor = MaterialTheme.colorScheme.primary,
                unselectedContentColor = MaterialTheme.colorScheme.outline,
                text = {
                    Text(
                        text = stringResource(R.string.reminders_tab_finished, state.finished.size),
                        fontWeight = if (state.selectedTab == RemindersTab.Finished) {
                            FontWeight.SemiBold
                        } else {
                            FontWeight.Normal
                        }
                    )
                }
            )
        }

        val items = if (state.selectedTab == RemindersTab.Upcoming) state.upcoming else state.finished

        when {
            state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            items.isEmpty() -> EmptyState(
                titleRes = if (state.selectedTab == RemindersTab.Upcoming) {
                    R.string.reminders_empty_upcoming_title
                } else {
                    R.string.reminders_empty_finished_title
                },
                bodyRes = if (state.selectedTab == RemindersTab.Upcoming) {
                    R.string.reminders_empty_upcoming_body
                } else {
                    R.string.reminders_empty_finished_body
                }
            )

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items, key = { it.reminderId }) { item ->
                    ReminderCard(
                        item = item,
                        onClick = { onIntent(RemindersIntent.ReminderClicked(item)) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyState(titleRes: Int, bodyRes: Int) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(titleRes),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(bodyRes),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(locale = "ar", showBackground = true)
@Composable
private fun RemindersScreenPreview() {
    val now = System.currentTimeMillis()
    val sample = ReminderListItem(
        reminderId = 1,
        highlightId = 1,
        bookId = 1,
        bookTitle = "مبادئ الذكاء الاصطناعي",
        page = 112,
        text = "تستخدم خوارزمية البحث A* لإيجاد أقصر مسار بكفاءة عند توفر دالة إرشادية مقبولة.",
        color = HighlightColor.YELLOW,
        triggerAt = now + 24 * 60 * 60 * 1000L,
        status = ReminderStatus.PENDING
    )
    AlertPDFTheme {
        RemindersScreen(
            state = RemindersState(isLoading = false, upcoming = listOf(sample, sample.copy(reminderId = 2))),
            onIntent = {}
        )
    }
}