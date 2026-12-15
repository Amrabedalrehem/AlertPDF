package com.reading.alertpdf.feature.reader.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.SpaceMd)
                .widthIn(max = 420.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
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
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .defaultMinSize(minWidth = 1.dp, minHeight = 36.dp),
                        contentPadding = PaddingValues(horizontal = Dimens.SpaceXs, vertical = Dimens.SpaceXs)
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
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceXs)
                    ) {
                        TextButton(
                            onClick = { if (isEditing) isEditing = false else onDismiss() },
                            modifier = Modifier.defaultMinSize(minWidth = 1.dp, minHeight = 36.dp),
                            contentPadding = PaddingValues(horizontal = Dimens.SpaceSm, vertical = Dimens.SpaceXs)
                        ) {
                            Text(
                                text = stringResource(R.string.reader_close),
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        if (isEditing) {
                            Button(
                                enabled = editedText.isNotBlank(),
                                onClick = {
                                    onSaveEdit(editedText)
                                    isEditing = false
                                },
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 1.dp, minHeight = 36.dp)
                                    .height(36.dp),
                                shape = CircleShape,
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.reader_comment_save),
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        } else {
                            Button(
                                onClick = { isEditing = true },
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 1.dp, minHeight = 36.dp)
                                    .height(36.dp),
                                shape = CircleShape,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = stringResource(R.string.reader_comment_edit),
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    softWrap = false
                                )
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
