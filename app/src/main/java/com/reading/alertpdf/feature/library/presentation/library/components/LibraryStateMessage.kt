package com.reading.alertpdf.feature.library.presentation.library.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.reading.alertpdf.core.designsystem.component.AppButton
import com.reading.alertpdf.ui.theme.Dimens

@Composable
internal fun LibraryStateMessage(
    icon: Painter,
    title: String,
    actionLabel: String,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
    body: String? = null,
    actionEnabled: Boolean = true
) {
    Column(
        modifier = modifier.fillMaxSize().padding(Dimens.SpaceLg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.SpaceMd, Alignment.CenterVertically)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = MaterialTheme.shapes.large
        ) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.padding(Dimens.SpaceLg).size(64.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }
        Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        if (body != null) {
            Text(body, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
        }
        AppButton(actionLabel, onActionClick, enabled = actionEnabled)
    }
}