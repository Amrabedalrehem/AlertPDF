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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Comment
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.reading.alertpdf.R
import com.reading.alertpdf.core.designsystem.theme.AlertPDFTheme
import com.reading.alertpdf.feature.comment.domain.model.BookComment
import com.reading.alertpdf.ui.theme.Dimens
import com.reading.alertpdf.ui.theme.Outline
import com.reading.alertpdf.ui.theme.OutlineSubtle
import com.reading.alertpdf.ui.theme.SurfaceCard

@Composable
internal fun CommentDetailDialog(
    comment: BookComment,
    isPlaying: Boolean,
    isRecordingThisComment: Boolean,
    onTogglePlay: () -> Unit,
    onToggleRecordVoice: () -> Unit,
    onSaveEdit: (String) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isEditing by rememberSaveable(comment.id) { mutableStateOf(false) }
    var editedText by rememberSaveable(comment.id, comment.textNote) {
        mutableStateOf(comment.textNote.orEmpty())
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimens.SpaceLg),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpaceMd)
            ) {
                CommentHeader(
                    page = comment.page,
                    icon = if (isEditing) {
                        Icons.Default.EditNote
                    } else {
                        Icons.AutoMirrored.Outlined.Comment
                    }
                )

                if (isEditing) {
                    OutlinedTextField(
                        value = editedText,
                        onValueChange = { editedText = it },
                        placeholder = {
                            Text(stringResource(R.string.reader_comment_hint, comment.page))
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SurfaceCard,
                            unfocusedContainerColor = SurfaceCard,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Outline
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 5
                    )

                    FilledTonalButton(
                        onClick = onToggleRecordVoice,
                        shape = CircleShape,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    ) {
                        Icon(
                            imageVector = if (isRecordingThisComment) Icons.Default.Stop else Icons.Default.Mic,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(Dimens.SpaceSm))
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
                    if (!comment.textNote.isNullOrBlank()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = SurfaceCard,
                            border = BorderStroke(1.dp, OutlineSubtle)
                        ) {
                            Text(
                                text = comment.textNote,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = Dimens.SpaceMd, vertical = 14.dp)
                            )
                        }
                    }

                    if (!comment.voiceFilePath.isNullOrBlank()) {
                        FilledTonalButton(
                            onClick = onTogglePlay,
                            shape = CircleShape,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(Dimens.SpaceSm))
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDelete,
                        contentPadding = PaddingValues(horizontal = Dimens.SpaceXs, vertical = Dimens.SpaceSm)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(Dimens.SpaceXs))
                        Text(
                            text = stringResource(R.string.reader_comment_delete),
                            color = MaterialTheme.colorScheme.error,
                            maxLines = 1
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceXs)
                    ) {
                        TextButton(
                            onClick = { if (isEditing) isEditing = false else onDismiss() },
                            contentPadding = PaddingValues(horizontal = Dimens.SpaceSm, vertical = Dimens.SpaceSm)
                        ) {
                            Text(
                                text = stringResource(R.string.reader_close),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        if (isEditing) {
                            Button(
                                enabled = editedText.isNotBlank(),
                                onClick = {
                                    onSaveEdit(editedText)
                                    isEditing = false
                                },
                                shape = CircleShape,
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
                            ) {
                                Text(stringResource(R.string.reader_comment_save))
                            }
                        } else {
                            Button(
                                onClick = { isEditing = true },
                                shape = CircleShape,
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.reader_comment_edit))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CommentDetailDialogPreview() {
    AlertPDFTheme {
        CommentDetailDialog(
            comment = BookComment(
                id = 1L,
                bookId = 1L,
                page = 1,
                highlightId = null,
                anchorX = null,
                anchorY = null,
                textNote = "سلل",
                voiceFilePath = null,
                voiceDurationMs = 0L,
                createdAt = 0L
            ),
            isPlaying = false,
            isRecordingThisComment = false,
            onTogglePlay = {},
            onToggleRecordVoice = {},
            onSaveEdit = {},
            onDelete = {},
            onDismiss = {}
        )
    }
}
