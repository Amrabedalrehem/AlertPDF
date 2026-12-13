package com.reading.alertpdf.feature.library.presentation.library.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.reading.alertpdf.R
import com.reading.alertpdf.core.designsystem.component.AppButton
import com.reading.alertpdf.core.designsystem.component.ReadingProgress
import com.reading.alertpdf.core.designsystem.theme.AlertPDFTheme
import com.reading.alertpdf.feature.library.domain.model.Book
import com.reading.alertpdf.ui.theme.Dimens
import java.time.Instant
@Composable
internal fun BookCard(
    book: Book,
    onClick: () -> Unit,
    onContinueClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(Dimens.SpaceMd),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    book.title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_more_vert),
                            contentDescription = stringResource(R.string.library_book_menu)
                        )
                    }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.library_delete)) },
                            onClick = {
                                menuExpanded = false
                                onDeleteClick()
                            }
                        )
                    }
                }
            }
            ReadingProgress(book.progress, book.remainingPages)
            Row(
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppButton(stringResource(R.string.continue_reading), onContinueClick)
                TextButton(onClick = onClick) { Text(stringResource(R.string.library_book_details)) }
            }
        }
    }
}

@Preview(locale = "ar", showBackground = true)
@Composable
private fun BookCardPreview() {
    AlertPDFTheme {
        BookCard(
            book = Book(
                id = 1,
                title = "مبادئ الذكاء الاصطناعي",
                filePath = "",
                pageCount = 300,
                addedAt = Instant.EPOCH,
                confirmedPage = 120
            ),
            onClick = {},
            onContinueClick = {},
            onDeleteClick = {}
        )
    }
}