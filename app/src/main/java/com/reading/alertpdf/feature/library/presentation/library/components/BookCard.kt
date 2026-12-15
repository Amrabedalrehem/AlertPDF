package com.reading.alertpdf.feature.library.presentation.library.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.reading.alertpdf.R
import com.reading.alertpdf.core.designsystem.component.AppButton
import com.reading.alertpdf.core.designsystem.component.ReadingProgress
import com.reading.alertpdf.core.designsystem.theme.AlertPDFTheme
import com.reading.alertpdf.feature.library.domain.model.Book
import com.reading.alertpdf.ui.theme.Dimens
import com.reading.alertpdf.ui.theme.IndigoContainer
import com.reading.alertpdf.ui.theme.OutlineSubtle
import java.time.Instant

@Composable
internal fun BookCard(
    book: Book,
    onClick: () -> Unit,
    onContinueClick: () -> Unit,
    onProtectClick: () -> Unit,
    onRemovePasswordClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, OutlineSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            Modifier.padding(Dimens.SpaceMd),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceMd)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceXs)
            ) {
                if (book.isProtected) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = stringResource(R.string.book_protected_badge),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    book.title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_more_vert),
                            contentDescription = stringResource(R.string.library_book_menu),
                            tint = MaterialTheme.colorScheme.outline
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        shape = RoundedCornerShape(16.dp),
                        containerColor = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, OutlineSubtle),
                        shadowElevation = 2.dp
                    ) {
                        DropdownMenuItem(
                            leadingIcon = {
                                Icon(
                                    imageVector = if (book.isProtected) Icons.Outlined.LockOpen else Icons.Outlined.Lock,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            text = {
                                Text(
                                    text = stringResource(
                                        if (book.isProtected) R.string.book_remove_password else R.string.book_protect
                                    ),
                                    fontWeight = FontWeight.Medium
                                )
                            },
                            contentPadding = PaddingValues(horizontal = Dimens.SpaceMd, vertical = Dimens.SpaceXs),
                            onClick = {
                                menuExpanded = false
                                if (book.isProtected) onRemovePasswordClick() else onProtectClick()
                            }
                        )
                        DropdownMenuItem(
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                            },
                            text = {
                                Text(
                                    text = stringResource(R.string.library_delete),
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Medium
                                )
                            },
                            contentPadding = PaddingValues(horizontal = Dimens.SpaceMd, vertical = Dimens.SpaceXs),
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
                FilledTonalButton(
                    onClick = onClick,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = IndigoContainer.copy(alpha = 0.55f),
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    contentPadding = PaddingValues(horizontal = Dimens.SpaceLg, vertical = 12.dp)
                ) {
                    Text(stringResource(R.string.library_book_details))
                }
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
            onProtectClick = {},
            onRemovePasswordClick = {},
            onDeleteClick = {}
        )
    }
}