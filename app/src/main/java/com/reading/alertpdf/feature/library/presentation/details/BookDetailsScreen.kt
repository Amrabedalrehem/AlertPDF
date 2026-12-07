package com.reading.alertpdf.feature.library.presentation.details

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.reading.alertpdf.R
import com.reading.alertpdf.core.designsystem.theme.AlertPDFTheme
import com.reading.alertpdf.ui.theme.Dimens

@Composable
internal fun BookDetailsScreen(bookId: Long, modifier: Modifier = Modifier) {
    var count by rememberSaveable { mutableIntStateOf(0) }

    Column(modifier.fillMaxSize().padding(Dimens.SpaceMd)) {
        Text(stringResource(R.string.test_details, bookId))
        Button(onClick = { count++ }) {
            Text(stringResource(R.string.test_counter, count))
        }
    }
}

@Preview(locale = "ar", showBackground = true)
@Composable
private fun BookDetailsScreenPreview() {
    AlertPDFTheme { BookDetailsScreen(bookId = 1) }
}