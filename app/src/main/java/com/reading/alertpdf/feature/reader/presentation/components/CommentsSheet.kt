package com.reading.alertpdf.feature.reader.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.reading.alertpdf.R
import com.reading.alertpdf.core.designsystem.theme.AlertPDFTheme
import com.reading.alertpdf.feature.comment.domain.model.BookComment
import com.reading.alertpdf.ui.theme.Dimens
import com.reading.alertpdf.ui.theme.OutlineSubtle
import com.reading.alertpdf.ui.theme.SurfaceCard
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CommentsSheet(
    comments: List<BookComment>,
    currentPage: Int,
    isRecording: Boolean,
    recordingCommentId: Long?,
    playingCommentId: Long?,
    onSendText: (String) -> Unit,
    onEditComment: (Long, String) -> Unit,
    onEditVoiceComment: (Long) -> Unit,
    onToggleRecord: () -> Unit,
    onTogglePlay: (BookComment) -> Unit,
    onDeleteComment: (Long) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var draft by rememberSaveable { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.SpaceMd)
                .padding(bottom = Dimens.SpaceLg),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceMd)
        ) {
            Text(
                text = stringResource(R.string.reader_comments_title, comments.size),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            if (comments.isEmpty()) {
                Text(
                    text = stringResource(R.string.reader_comments_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = Dimens.SpaceMd)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)
                ) {
                    items(comments, key = { it.id }) { comment ->
                        CommentCard(
                            comment = comment,
                            isPlaying = playingCommentId == comment.id,
                            isRecordingThisComment = recordingCommentId == comment.id,
                            onEdit = { text -> onEditComment(comment.id, text) },
                            onEditVoice = { onEditVoiceComment(comment.id) },
                            onTogglePlay = { onTogglePlay(comment) },
                            onDelete = { onDeleteComment(comment.id) }
                        )
                    }
                }
            }

            if (isRecording) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.reader_comment_recording),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                    FilledTonalButton(onClick = onToggleRecord) {
                        Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.reader_comment_stop_record))
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceXs)
                ) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = {
                            Text(stringResource(R.string.reader_comment_hint, currentPage))
                        },
                        modifier = Modifier.weight(1f),
                        maxLines = 3
                    )
                    FilledTonalIconButton(
                        onClick = onToggleRecord,
                        colors = IconButtonDefaults.filledTonalIconButtonColors()
                    ) {
                        Icon(
                            Icons.Default.Mic,
                            contentDescription = stringResource(R.string.reader_comment_record)
                        )
                    }
                    FilledTonalIconButton(
                        enabled = draft.isNotBlank(),
                        onClick = {
                            onSendText(draft)
                            draft = ""
                        }
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Send,
                            contentDescription = stringResource(R.string.reader_comment_send)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CommentCard(
    comment: BookComment,
    isPlaying: Boolean,
    isRecordingThisComment: Boolean,
    onEdit: (String) -> Unit,
    onEditVoice: () -> Unit,
    onTogglePlay: () -> Unit,
    onDelete: () -> Unit
) {
    var isEditing by rememberSaveable(comment.id) { mutableStateOf(false) }
    var editedText by rememberSaveable(comment.id, comment.textNote) {
        mutableStateOf(comment.textNote.orEmpty())
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, OutlineSubtle)
    ) {
        Column(
            modifier = Modifier.padding(Dimens.SpaceSm),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceXs)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.reminder_sheet_page, comment.page),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (!isEditing) {
                        IconButton(onClick = { isEditing = true }, modifier = Modifier.size(28.dp)) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = stringResource(R.string.reader_comment_edit),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = stringResource(R.string.reader_comment_delete),
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            if (isEditing) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceXs)
                ) {
                    OutlinedTextField(
                        value = editedText,
                        onValueChange = { editedText = it },
                        placeholder = {
                            Text(stringResource(R.string.reader_comment_hint, comment.page))
                        },
                        modifier = Modifier.weight(1f),
                        maxLines = 4
                    )
                    FilledTonalIconButton(onClick = onEditVoice) {
                        Icon(
                            imageVector = if (isRecordingThisComment) Icons.Default.Stop else Icons.Default.Mic,
                            contentDescription = stringResource(
                                if (isRecordingThisComment) {
                                    R.string.reader_comment_stop_record
                                } else {
                                    R.string.reader_comment_rerecord
                                }
                            )
                        )
                    }
                    FilledTonalButton(
                        enabled = editedText.isNotBlank(),
                        onClick = {
                            onEdit(editedText)
                            isEditing = false
                        }
                    ) {
                        Text(stringResource(R.string.reader_comment_save))
                    }
                }
            } else {
                comment.textNote?.let { text ->
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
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
                            "${stringResource(R.string.reader_comment_play)} (${formatDuration(comment.voiceDurationMs)})"
                        }
                    )
                }
            }
        }
    }
}

private fun formatDuration(durationMs: Long): String {
    val totalSeconds = (durationMs / 1000L).coerceAtLeast(1L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return String.format(Locale.US, "%d:%02d", minutes, seconds)
}

@Preview(locale = "ar", showBackground = true)
@Composable
private fun CommentsSheetPreview() {
    AlertPDFTheme {
        CommentsSheet(
            comments = listOf(
                BookComment(
                    id = 1L,
                    bookId = 1L,
                    page = 12,
                    highlightId = null,
                    anchorX = null,
                    anchorY = null,
                    textNote = "نقطة مهمة للمراجعة قبل الامتحان.",
                    voiceFilePath = null,
                    voiceDurationMs = 0L,
                    createdAt = 0L
                ),
                BookComment(
                    id = 2L,
                    bookId = 1L,
                    page = 14,
                    highlightId = null,
                    anchorX = null,
                    anchorY = null,
                    textNote = null,
                    voiceFilePath = "/tmp/voice.m4a",
                    voiceDurationMs = 15_000L,
                    createdAt = 0L
                )
            ),
            currentPage = 12,
            isRecording = false,
            recordingCommentId = null,
            playingCommentId = null,
            onSendText = {},
            onEditComment = { _, _ -> },
            onEditVoiceComment = {},
            onToggleRecord = {},
            onTogglePlay = {},
            onDeleteComment = {},
            onDismiss = {}
        )
    }
}
