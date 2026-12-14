package com.reading.alertpdf.feature.reader.presentation.audio

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import java.io.File

internal data class RecordedVoice(
    val filePath: String,
    val durationMs: Long
)

internal class VoiceNoteHelper(private val context: Context) {

    private var recorder: MediaRecorder? = null
    private var recordingFile: File? = null
    private var recordingStartedAt: Long = 0L

    private var player: MediaPlayer? = null
    var playingCommentId: Long? = null
        private set

    fun startRecording(): Boolean {
        stopRecording(discard = true)
        val dir = File(context.filesDir, "voice_notes").apply { mkdirs() }
        val file = File(dir, "voice_${System.currentTimeMillis()}.m4a")
        val mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }
        return runCatching {
            mediaRecorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(96_000)
                setAudioSamplingRate(44_100)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            recorder = mediaRecorder
            recordingFile = file
            recordingStartedAt = System.currentTimeMillis()
            true
        }.getOrElse {
            runCatching { mediaRecorder.release() }
            runCatching { file.delete() }
            false
        }
    }

    fun stopRecording(discard: Boolean = false): RecordedVoice? {
        val currentRecorder = recorder ?: return null
        val file = recordingFile
        val durationMs = (System.currentTimeMillis() - recordingStartedAt).coerceAtLeast(0L)
        recorder = null
        recordingFile = null
        recordingStartedAt = 0L

        runCatching { currentRecorder.stop() }
        runCatching { currentRecorder.release() }

        if (discard || file == null || !file.exists()) {
            runCatching { file?.delete() }
            return null
        }
        return RecordedVoice(filePath = file.absolutePath, durationMs = durationMs)
    }

    fun togglePlayback(
        commentId: Long,
        filePath: String,
        onStateChanged: (Long?) -> Unit
    ) {
        if (playingCommentId == commentId) {
            stopPlayback()
            onStateChanged(null)
            return
        }
        stopPlayback()
        val file = File(filePath)
        if (!file.exists()) {
            onStateChanged(null)
            return
        }
        val mediaPlayer = MediaPlayer()
        runCatching {
            mediaPlayer.setDataSource(filePath)
            mediaPlayer.prepare()
            mediaPlayer.setOnCompletionListener {
                stopPlayback()
                onStateChanged(null)
            }
            mediaPlayer.start()
            player = mediaPlayer
            playingCommentId = commentId
            onStateChanged(commentId)
        }.onFailure {
            runCatching { mediaPlayer.release() }
            playingCommentId = null
            onStateChanged(null)
        }
    }

    fun stopPlayback() {
        val currentPlayer = player ?: return
        player = null
        playingCommentId = null
        runCatching { currentPlayer.stop() }
        runCatching { currentPlayer.release() }
    }

    fun release() {
        stopRecording(discard = true)
        stopPlayback()
    }
}
