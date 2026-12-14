package com.reading.alertpdf.feature.reader.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.reading.alertpdf.R
import com.reading.alertpdf.core.designsystem.theme.AlertPDFTheme
import com.reading.alertpdf.feature.reader.presentation.ReaderViewMode
import com.reading.alertpdf.ui.theme.Dimens

@Composable
internal fun ReaderTopBar(
    title: String,
    currentPage: Int,
    pageCount: Int,
    confirmedPage: Int,
    viewMode: ReaderViewMode,
    onBackClick: () -> Unit,
    onSearchClick: () -> Unit,
    onToggleViewMode: () -> Unit,
    onCommentsClick: () -> Unit,
    onShareClick: () -> Unit,
    onConfirmClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(vertical = Dimens.SpaceXs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.reader_back)
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    stringResource(R.string.reader_page_of, currentPage, pageCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (viewMode == ReaderViewMode.VERTICAL) {
                IconButton(onClick = onSearchClick) {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = stringResource(R.string.reader_search)
                    )
                }
            }
            IconButton(onClick = onToggleViewMode) {
                Icon(
                    imageVector = if (viewMode == ReaderViewMode.VERTICAL) {
                        Icons.AutoMirrored.Filled.MenuBook
                    } else {
                        Icons.Default.ViewAgenda
                    },
                    contentDescription = stringResource(R.string.reader_view_mode_toggle)
                )
            }
            IconButton(onClick = onCommentsClick) {
                Icon(
                    Icons.AutoMirrored.Filled.Comment,
                    contentDescription = stringResource(R.string.reader_comments)
                )
            }
            IconButton(onClick = onShareClick) {
                Icon(
                    Icons.Default.Share,
                    contentDescription = stringResource(R.string.reader_share)
                )
            }
            FilledTonalButton(onClick = onConfirmClick, enabled = currentPage != confirmedPage) {
                Text(stringResource(R.string.reader_confirm))
            }
            Spacer(Modifier.width(Dimens.SpaceSm))
        }
    }
}

@Preview(locale = "ar", showBackground = true)
@Composable
private fun ReaderTopBarPreview() {
    AlertPDFTheme {
        ReaderTopBar(
            title = "مبادئ الذكاء الاصطناعي",
            currentPage = 12,
            pageCount = 300,
            confirmedPage = 10,
            viewMode = ReaderViewMode.VERTICAL,
            onBackClick = {},
            onSearchClick = {},
            onToggleViewMode = {},
            onCommentsClick = {},
            onShareClick = {},
            onConfirmClick = {}
        )
    }
}