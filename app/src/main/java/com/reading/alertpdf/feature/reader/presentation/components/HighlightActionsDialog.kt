package com.reading.alertpdf.feature.reader.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.AddComment
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.reading.alertpdf.R
import com.reading.alertpdf.core.designsystem.theme.AlertPDFTheme
import com.reading.alertpdf.ui.theme.Brown
import com.reading.alertpdf.ui.theme.Dimens
import com.reading.alertpdf.ui.theme.HighlightSurface
import com.reading.alertpdf.ui.theme.OutlineSubtle

@Composable
internal fun HighlightActionsDialog(
    reminderLabel: String?,
    onAddReminderClick: () -> Unit,
    onDeleteReminderClick: () -> Unit,
    onAddCommentClick: () -> Unit,
    onChangeColorClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceMd)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(HighlightSurface),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = Brown,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = stringResource(R.string.reader_highlight_manage_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.SpaceXs)) {
                if (reminderLabel != null) {
                    Text(
                        text = stringResource(R.string.reminder_scheduled_for, reminderLabel),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(horizontal = Dimens.SpaceXs, vertical = Dimens.SpaceXs)
                    )
                    HighlightActionRow(
                        label = stringResource(R.string.reminder_edit),
                        icon = Icons.Outlined.NotificationsActive,
                        onClick = onAddReminderClick
                    )
                    HighlightActionRow(
                        label = stringResource(R.string.reminder_delete),
                        icon = Icons.Outlined.Delete,
                        tint = MaterialTheme.colorScheme.error,
                        showChevron = false,
                        onClick = onDeleteReminderClick
                    )
                } else {
                    HighlightActionRow(
                        label = stringResource(R.string.reminder_add),
                        painter = painterResource(R.drawable.ic_notification_add),
                        onClick = onAddReminderClick
                    )
                }
                HighlightActionRow(
                    label = stringResource(R.string.reader_comment_add_action),
                    icon = Icons.Outlined.AddComment,
                    onClick = onAddCommentClick
                )
                HighlightActionRow(
                    label = stringResource(R.string.reader_highlight_change_color),
                    icon = Icons.Outlined.Palette,
                    onClick = onChangeColorClick
                )
                HorizontalDivider(
                    color = OutlineSubtle,
                    modifier = Modifier.padding(vertical = Dimens.SpaceXs)
                )
                HighlightActionRow(
                    label = stringResource(R.string.reader_highlight_delete),
                    icon = Icons.Outlined.Delete,
                    tint = MaterialTheme.colorScheme.error,
                    showChevron = false,
                    onClick = onDeleteClick
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.reader_close),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    )
}

@Composable
private fun HighlightActionRow(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    painter: Painter? = null,
    tint: Color = MaterialTheme.colorScheme.primary,
    showChevron: Boolean = true
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = Dimens.SpaceXs, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when {
            painter != null -> Icon(
                painter = painter,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
            icon != null -> Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.width(Dimens.SpaceMd))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = tint,
            modifier = Modifier.weight(1f)
        )
        if (showChevron) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
internal fun DeleteHighlightDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.reader_highlight_delete_title)) },
        text = { Text(stringResource(R.string.reader_highlight_delete_message)) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(R.string.library_delete)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.library_cancel)) }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun HighlightActionsDialogPreview() {
    AlertPDFTheme {
        HighlightActionsDialog(
            reminderLabel = null,
            onAddReminderClick = {},
            onDeleteReminderClick = {},
            onAddCommentClick = {},
            onChangeColorClick = {},
            onDeleteClick = {},
            onDismiss = {}
        )
    }
}