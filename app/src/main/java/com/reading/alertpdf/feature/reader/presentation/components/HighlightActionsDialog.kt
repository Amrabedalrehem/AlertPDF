package com.reading.alertpdf.feature.reader.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.reading.alertpdf.R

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
        title = { Text(stringResource(R.string.reader_highlight_manage_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (reminderLabel != null) {
                    Text(
                        text = stringResource(R.string.reminder_scheduled_for, reminderLabel),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    TextButton(onClick = onAddReminderClick) {
                        Text(stringResource(R.string.reminder_edit))
                    }
                    TextButton(onClick = onDeleteReminderClick) {
                        Text(
                            stringResource(R.string.reminder_delete),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                } else {
                    TextButton(onClick = onAddReminderClick) {
                        Text(stringResource(R.string.reminder_add))
                    }
                }
                TextButton(onClick = onAddCommentClick) {
                    Text(stringResource(R.string.reader_comment_add_action))
                }
                TextButton(onClick = onChangeColorClick) {
                    Text(stringResource(R.string.reader_highlight_change_color))
                }
                TextButton(onClick = onDeleteClick) {
                    Text(
                        stringResource(R.string.reader_highlight_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.reader_close)) }
        }
    )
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