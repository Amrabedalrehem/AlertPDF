package com.reading.alertpdf.feature.reminders.presentation.reminders

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.reading.alertpdf.R
import com.reading.alertpdf.core.designsystem.theme.AlertPDFTheme

@Composable
internal fun  RemindersScreen(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(stringResource(R.string.tab_reminders))
    }
}

@Preview(locale = "ar", showBackground = true)
@Composable
private fun LibraryScreenPreview() {
    AlertPDFTheme { RemindersScreen() }
}