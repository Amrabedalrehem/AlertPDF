package com.reading.alertpdf.feature.reader.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.reading.alertpdf.R
import com.reading.alertpdf.core.designsystem.theme.AlertPDFTheme
import com.reading.alertpdf.ui.theme.Brown
import com.reading.alertpdf.ui.theme.Dimens
import com.reading.alertpdf.ui.theme.HighlightBorder
import com.reading.alertpdf.ui.theme.HighlightSurface
import com.reading.alertpdf.ui.theme.OutlineSubtle

@Composable
internal fun ReaderBottomBar(
    currentPage: Int,
    pageCount: Int,
    confirmedPage: Int,
    onConfirmClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isConfirmEnabled = currentPage != confirmedPage
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column {
            HorizontalDivider(color = OutlineSubtle, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.SpaceMd, vertical = Dimens.SpaceSm),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.reader_page_of, currentPage, pageCount),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                FilledTonalButton(
                    onClick = onConfirmClick,
                    enabled = isConfirmEnabled,
                    shape = CircleShape,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = HighlightSurface,
                        contentColor = Brown,
                        disabledContainerColor = HighlightSurface.copy(alpha = 0.5f),
                        disabledContentColor = Brown.copy(alpha = 0.5f)
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isConfirmEnabled) {
                            HighlightBorder
                        } else {
                            HighlightBorder.copy(alpha = 0.5f)
                        }
                    ),
                    contentPadding = PaddingValues(horizontal = Dimens.SpaceMd, vertical = Dimens.SpaceSm)
                ) {
                    Icon(
                        imageVector = Icons.Default.Bookmark,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(Dimens.SpaceXs))
                    Text(
                        text = stringResource(R.string.reader_confirm),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Preview(locale = "ar", showBackground = true)
@Composable
private fun ReaderBottomBarPreview() {
    AlertPDFTheme {
        ReaderBottomBar(
            currentPage = 4,
            pageCount = 43,
            confirmedPage = 1,
            onConfirmClick = {}
        )
    }
}
