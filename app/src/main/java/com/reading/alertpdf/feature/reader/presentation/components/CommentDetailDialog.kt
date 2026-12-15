package com.reading.alertpdf.feature.reader.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.reading.alertpdf.R
import com.reading.alertpdf.feature.comment.domain.model.BookComment

@Composable
internal fun CommentDetailDialog(
    comment: BookComment,
    isPlaying: Boolean,
    isRecordingThisComment: Boolean,
    onTogglePlay: () -> Unit,
    onToggleRecordVoice: () -> Unit,
    onSaveEdit: (String) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    var isEditing by rememberSaveable(comment.id) { mutableStateOf(false) }
    var editedText by rememberSaveable(comment.id, comment.textNote) {
        mutableStateOf(comment.textNote.orEmpty())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(stringResource(R.string.reader_comment_detail_title, comment.page))
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (isEditing) {
                    OutlinedTextField(
                        value = editedText,
                        onValueChange = { editedText = it },
                        placeholder = {
                            Text(stringResource(R.string.reader_comment_hint, comment.page))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 5
                    )

                    FilledTonalButton(onClick = onToggleRecordVoice) {
                        Icon(
                            imageVector = if (isRecordingThisComment) Icons.Default.Stop else Icons.Default.Mic,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(
                                if (isRecordingThisComment) {
                                    R.string.reader_comment_stop_record
                                } else {
                                    R.string.reader_comment_rerecord
                                }
                            )
                        )
                    }
                } else {
                    comment.textNote?.let { text ->
                        Text(
                            text = text,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    if (!comment.voiceFilePath.isNullOrBlank()) {
                        FilledTonalButton(onClick = onTogglePlay) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isPlaying) {
                                    stringResource(R.string.reader_comment_stop)
                                } else {
                                    stringResource(R.string.reader_comment_play)
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (isEditing) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (editedText.isNotBlank()) {
                        TextButton(
                            onClick = {
                                onSaveEdit(editedText)
                                isEditing = false
                            }
                        ) {
                            Text(stringResource(R.string.reader_comment_save))
                        }
                    }
                    TextButton(onClick = { isEditing = false }) {
                        Text(stringResource(R.string.reader_close))
                    }
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = { isEditing = true }) {
                        Text(stringResource(R.string.reader_comment_edit))
                    }
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.reader_close))
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDelete) {
                Text(
                    text = stringResource(R.string.reader_comment_delete),
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    )
}
