package com.reading.alertpdf.feature.library.presentation.library


import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.reading.alertpdf.R
import com.reading.alertpdf.core.designsystem.theme.AlertPDFTheme
import com.reading.alertpdf.ui.theme.Dimens

@Composable
internal fun LibraryScreen(onBookClick: (Long) -> Unit, modifier: Modifier = Modifier) {
    LazyColumn(modifier.fillMaxSize()) {
        items(items = (1L..50L).toList(), key = { it }) { id ->
            Text(
                stringResource(R.string.test_book, id),
                Modifier
                    .fillMaxWidth()
                    .clickable { onBookClick(id) }
                    .padding(Dimens.SpaceMd)
            )
        }
    }
}

@Preview(locale = "ar", showBackground = true)
@Composable
private fun LibraryScreenPreview() {
    AlertPDFTheme { LibraryScreen(onBookClick = {}) }
}