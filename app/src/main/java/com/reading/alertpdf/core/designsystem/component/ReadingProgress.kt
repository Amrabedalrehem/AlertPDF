package com.reading.alertpdf.core.designsystem.component

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.reading.alertpdf.R
import com.reading.alertpdf.ui.theme.Dimens

@Composable
internal fun ReadingProgress(progress: Float, remainingPages: Int, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Dimens.SpaceXs)) {
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
        Text(
            stringResource(R.string.reading_progress, (progress * 100).toInt(), remainingPages),
            style = MaterialTheme.typography.bodySmall
        )
    }
}