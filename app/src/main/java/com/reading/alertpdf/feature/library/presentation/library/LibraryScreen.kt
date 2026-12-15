package com.reading.alertpdf.feature.library.presentation.library

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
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
import com.reading.alertpdf.core.designsystem.component.AppSnackbarHost
import com.reading.alertpdf.core.designsystem.component.DeleteConfirmationDialog
import com.reading.alertpdf.core.designsystem.component.ProtectBookDialog
import com.reading.alertpdf.core.designsystem.component.RemovePasswordDialog
import com.reading.alertpdf.core.designsystem.theme.AlertPDFTheme
import com.reading.alertpdf.feature.library.domain.model.Book
import com.reading.alertpdf.feature.library.presentation.library.components.BookCard
import com.reading.alertpdf.feature.library.presentation.library.components.LibraryStateMessage
import com.reading.alertpdf.ui.theme.Dimens
import com.reading.alertpdf.ui.theme.OutlineSubtle
import java.time.Instant

@Composable
internal fun LibraryRoute(
    onBookClick: (Long) -> Unit,
    onContinueClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LibraryViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val currentOnBookClick by rememberUpdatedState(onBookClick)
    val currentOnContinueClick by rememberUpdatedState(onContinueClick)
    val lifecycleOwner = LocalLifecycleOwner.current

    val pdfPicker =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            viewModel.onIntent(LibraryIntent.PdfPicked(uri?.toString()))
        }

    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.effect.collect { effect ->
                when (effect) {
                    LibraryEffect.OpenPdfPicker -> pdfPicker.launch(arrayOf("application/pdf"))
                    is LibraryEffect.NavigateToDetails -> currentOnBookClick(effect.bookId)
                    is LibraryEffect.OpenReader -> currentOnContinueClick(effect.bookId)
                    is LibraryEffect.ShowAddError ->
                        snackbarHostState.showSnackbar(context.getString(effect.error.toMessageRes()))
                    is LibraryEffect.ShowMessage ->
                        snackbarHostState.showSnackbar(context.getString(effect.messageRes))
                }
            }
        }
    }

    LibraryScreen(state, viewModel::onIntent, modifier, snackbarHostState)
}

@Composable
internal fun LibraryScreen(
    state: LibraryState,
    onIntent: (LibraryIntent) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0.dp),
        snackbarHost = { AppSnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (!state.isLoading && !state.loadFailed && state.books.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = { onIntent(LibraryIntent.AddPdfClicked) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    icon = {
                        if (state.isAdding) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Icon(painterResource(R.drawable.ic_add), contentDescription = null)
                        }
                    },
                    text = { Text(stringResource(R.string.library_add_pdf)) }
                )
            }
        }
    ) { padding ->
        Column(Modifier
            .padding(padding)
            .fillMaxSize()) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    stringResource(R.string.tab_library),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = Dimens.SpaceMd, vertical = Dimens.SpaceMd)
                )
            }
            HorizontalDivider(color = OutlineSubtle, thickness = 1.dp)
            Box(Modifier
                .weight(1f)
                .fillMaxWidth()) {
                when {
                    state.isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                    state.loadFailed -> LibraryStateMessage(
                        icon = painterResource(R.drawable.ic_warning),
                        title = stringResource(R.string.library_error_title),
                        actionLabel = stringResource(R.string.library_retry),
                        onActionClick = { onIntent(LibraryIntent.RetryClicked) }
                    )

                    state.books.isEmpty() -> LibraryStateMessage(
                        icon = painterResource(R.drawable.ic_library),
                        title = stringResource(R.string.library_empty_title),
                        body = stringResource(R.string.library_empty_body),
                        actionLabel = stringResource(R.string.library_empty_action),
                        onActionClick = { onIntent(LibraryIntent.AddPdfClicked) },
                        actionEnabled = !state.isAdding
                    )

                    else -> LazyColumn(
                        contentPadding = PaddingValues(
                            start = Dimens.SpaceMd,
                            end = Dimens.SpaceMd,
                            top = Dimens.SpaceSm,
                            bottom = Dimens.SpaceXl * 3
                        ),
                        verticalArrangement = Arrangement.spacedBy(Dimens.SpaceMd)
                    ) {
                        items(items = state.books, key = { it.id }) { book ->
                            BookCard(
                                book = book,
                                onClick = { onIntent(LibraryIntent.BookClicked(book.id)) },
                                onContinueClick = { onIntent(LibraryIntent.ContinueClicked(book.id)) },
                                onProtectClick = { onIntent(LibraryIntent.ProtectClicked(book.id)) },
                                onRemovePasswordClick = { onIntent(LibraryIntent.RemovePasswordClicked(book.id)) },
                                onDeleteClick = { onIntent(LibraryIntent.DeleteClicked(book.id)) }
                            )
                        }
                    }
                }
            }
        }
    }

    val pendingBook = state.books.firstOrNull { it.id == state.pendingDeleteId }
    if (pendingBook != null) {
        DeleteConfirmationDialog(
            title = stringResource(R.string.library_delete_title),
            message = stringResource(R.string.library_delete_message, pendingBook.title),
            onConfirm = { onIntent(LibraryIntent.DeleteConfirmed) },
            onDismiss = { onIntent(LibraryIntent.DeleteDismissed) }
        )
    }

    val pendingProtectBook = state.books.firstOrNull { it.id == state.pendingProtectBookId }
    if (pendingProtectBook != null) {
        ProtectBookDialog(
            bookTitle = pendingProtectBook.title,
            errorMessage = state.protectionErrorRes?.let { stringResource(it) },
            onConfirm = { password, confirmPassword ->
                onIntent(LibraryIntent.ProtectSubmitted(password, confirmPassword))
            },
            onDismiss = { onIntent(LibraryIntent.ProtectDismissed) }
        )
    }

    val pendingRemoveBook = state.books.firstOrNull { it.id == state.pendingRemovePasswordBookId }
    if (pendingRemoveBook != null) {
        RemovePasswordDialog(
            bookTitle = pendingRemoveBook.title,
            errorMessage = state.protectionErrorRes?.let { stringResource(it) },
            onConfirm = { currentPassword ->
                onIntent(LibraryIntent.RemovePasswordSubmitted(currentPassword))
            },
            onDismiss = { onIntent(LibraryIntent.RemovePasswordDismissed) }
        )
    }
}

private val previewBooks = listOf(
    Book(1, "مبادئ الذكاء الاصطناعي", "", 300, Instant.EPOCH, confirmedPage = 120),
    Book(2, "Introduction to Statistics", "", 150, Instant.EPOCH, confirmedPage = 45)
)

@Preview(locale = "ar", showBackground = true)
@Composable
private fun LibraryContentPreview() {
    AlertPDFTheme { LibraryScreen(LibraryState(books = previewBooks, isLoading = false), {}) }
}

@Preview(locale = "ar", showBackground = true)
@Composable
private fun LibraryEmptyPreview() {
    AlertPDFTheme { LibraryScreen(LibraryState(isLoading = false), {}) }
}

@Preview(locale = "ar", showBackground = true)
@Composable
private fun LibraryLoadingPreview() {
    AlertPDFTheme { LibraryScreen(LibraryState(), {}) }
}

@Preview(locale = "ar", showBackground = true)
@Composable
private fun LibraryErrorPreview() {
    AlertPDFTheme { LibraryScreen(LibraryState(isLoading = false, loadFailed = true), {}) }
}