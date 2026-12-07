package com.reading.alertpdf.feature.library.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.reading.alertpdf.R
import com.reading.alertpdf.core.designsystem.component.AppButton
import com.reading.alertpdf.core.designsystem.component.ReadingProgress
  import com.reading.alertpdf.feature.library.domain.model.Book
import com.reading.alertpdf.core.designsystem.theme.AlertPDFTheme
import com.reading.alertpdf.ui.theme.Dimens

@Composable
internal fun BookCard(book: Book, onContinueClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(Dimens.SpaceMd),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)
        ) {
            Text(book.title, style = MaterialTheme.typography.titleMedium)
            ReadingProgress(book.progress, book.remainingPages)
            AppButton(stringResource(R.string.continue_reading), onContinueClick)
        }
    }
}

@Preview(locale = "ar", showBackground = true)
@Composable
private fun BookCardPreview() {
    AlertPDFTheme {
        BookCard(Book(1, "مبادئ الذكاء الاصطناعي", 300, 120), onContinueClick = {})
    }
}