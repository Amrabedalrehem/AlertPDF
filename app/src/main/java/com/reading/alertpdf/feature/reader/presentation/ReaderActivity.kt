package com.reading.alertpdf.feature.reader.presentation

import android.Manifest
import android.app.ActivityManager
import android.app.ActivityOptions
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.RectF
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.GestureDetector
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.FragmentContainerView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.pdf.PdfDocument
import com.reading.alertpdf.MainActivity
import com.reading.alertpdf.R
import com.reading.alertpdf.core.designsystem.component.AppSnackbarHost
import com.reading.alertpdf.core.designsystem.theme.AlertPDFTheme
import com.reading.alertpdf.feature.highlight.domain.model.AddHighlightError
import com.reading.alertpdf.feature.highlight.presentation.components.HighlightColorDialog
import com.reading.alertpdf.feature.highlight.presentation.composeColor
import com.reading.alertpdf.feature.reader.presentation.audio.VoiceNoteHelper
import com.reading.alertpdf.feature.reader.presentation.components.AddCommentSheet
import com.reading.alertpdf.feature.reader.presentation.components.BookLockScreen
import com.reading.alertpdf.feature.reader.presentation.components.CommentBubbleOverlay
import com.reading.alertpdf.feature.reader.presentation.components.CommentDetailDialog
import com.reading.alertpdf.feature.reader.presentation.components.CommentsSheet
import com.reading.alertpdf.feature.reader.presentation.components.DeleteHighlightDialog
import com.reading.alertpdf.feature.reader.presentation.components.HighlightActionsDialog
import com.reading.alertpdf.feature.reader.presentation.components.HorizontalPagePdfViewer
import com.reading.alertpdf.feature.reader.presentation.components.ReaderBottomBar
import com.reading.alertpdf.feature.reader.presentation.components.ReaderTopBar
import com.reading.alertpdf.feature.reminders.presentation.components.AddReminderSheet
import com.reading.alertpdf.feature.settings.data.local.LocaleHelper
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ReaderActivity : AppCompatActivity() {

    private val viewModel: ReaderViewModel by viewModels()
    private var leftReaderTask = false
    private var taskDescriptionSet = false
    private var exactAlarmAllowed by mutableStateOf(true)
    private var isRecordingVoice by mutableStateOf(false)
    private var recordingCommentId by mutableStateOf<Long?>(null)
    private var playingCommentId by mutableStateOf<Long?>(null)
    private var visiblePageLocations by mutableStateOf<Map<Int, RectF>>(emptyMap())
    private var currentZoomLevel by mutableStateOf(1f)
    private var loadedPdfDocument by mutableStateOf<PdfDocument?>(null)
    private var lastViewMode: ReaderViewMode? = null
    private lateinit var pdfContainerView: FragmentContainerView
    private lateinit var commentOverlayView: ComposeView
    private lateinit var horizontalViewerView: ComposeView
    private val voiceNoteHelper by lazy { VoiceNoteHelper(this) }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrapContext(newBase))
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) showNotificationsOffDialog()
    }

    private val snackbarHostState = SnackbarHostState()
    private val audioPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            beginVoiceRecording()
        } else {
            showToastBanner(getString(R.string.reader_comment_mic_denied))
        }
    }

    private fun updateTaskDescription(title: String) {
        if (taskDescriptionSet) return

        taskDescriptionSet = true

        setTaskDescription(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ActivityManager.TaskDescription.Builder()
                    .setLabel(title)
                    .build()
            } else {
                @Suppress("DEPRECATION")
                ActivityManager.TaskDescription(title)
            }
        )
    }

    private val tapDetector by lazy {
        GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
                if (viewModel.state.value.viewMode != ReaderViewMode.VERTICAL) return false
                val fragment = supportFragmentManager
                    .findFragmentById(R.id.reader_container) as? ReaderPdfFragment

                fragment?.highlightIdAt(e.rawX, e.rawY)?.let {
                    viewModel.onIntent(ReaderIntent.HighlightTapped(it))
                }

                return false
            }
        })
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        if (!viewModel.state.value.isLocked) {
            tapDetector.onTouchEvent(ev)
        }
        return super.dispatchTouchEvent(ev)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    closeReader()
                }
            }
        )

        val topBar = ComposeView(this).apply {
            setContent {
                AlertPDFTheme {
                    val state by viewModel.state.collectAsStateWithLifecycle()

                    state.book?.let { book ->
                        ReaderTopBar(
                            title = book.title,
                            viewMode = state.viewMode,
                            onBackClick = ::closeReader,
                            onSearchClick = ::toggleSearch,
                            onToggleViewMode = {
                                val nextLabel = if (state.viewMode == ReaderViewMode.VERTICAL) {
                                    R.string.reader_view_mode_horizontal
                                } else {
                                    R.string.reader_view_mode_vertical
                                }
                                viewModel.onIntent(ReaderIntent.ToggleViewMode)
                                showToastBanner(getString(nextLabel))
                            },
                            onCommentsClick = {
                                viewModel.onIntent(ReaderIntent.CommentsClicked())
                            },
                            onShareClick = { shareBook(book.filePath, book.title) }
                        )
                    }

                    state.pendingHighlight?.let {
                        HighlightColorDialog(
                            onColorPicked = { color ->
                                viewModel.onIntent(ReaderIntent.ColorPicked(color))
                            },
                            onColorPickedWithReminder = { color ->
                                viewModel.onIntent(ReaderIntent.ColorPickedWithReminder(color))
                            },
                            onDismiss = {
                                viewModel.onIntent(ReaderIntent.ColorPickerDismissed)
                            }
                        )
                    }

                    val selected = state.highlights
                        .firstOrNull { it.id == state.selectedHighlightId }

                    if (selected != null) {
                        when {
                            state.isConfirmingDelete -> DeleteHighlightDialog(
                                onConfirm = {
                                    viewModel.onIntent(
                                        ReaderIntent.HighlightDeleteConfirmed
                                    )
                                },
                                onDismiss = {
                                    viewModel.onIntent(
                                        ReaderIntent.HighlightDeleteDismissed
                                    )
                                }
                            )

                            state.isChangingColor -> HighlightColorDialog(
                                onColorPicked = { color ->
                                    viewModel.onIntent(
                                        ReaderIntent.HighlightColorSelected(color)
                                    )
                                },
                                onDismiss = {
                                    viewModel.onIntent(
                                        ReaderIntent.HighlightChangeColorDismissed
                                    )
                                }
                            )

                            state.isAddingReminder -> AddReminderSheet(
                                quote = selected.text,
                                page = selected.startPage + 1,
                                quoteColor = selected.color.composeColor(),
                                initialTriggerAt = state.selectedReminder?.triggerAt,
                                isEditing = state.selectedReminder != null,
                                showExactAlarmHint = !exactAlarmAllowed,
                                onOpenExactAlarmSettings = ::openExactAlarmSettings,
                                onSave = { triggerAt ->
                                    viewModel.onIntent(
                                        ReaderIntent.ReminderSaveClicked(triggerAt)
                                    )
                                },
                                onDismiss = {
                                    viewModel.onIntent(
                                        ReaderIntent.ReminderSheetDismissed
                                    )
                                }
                            )

                            else -> HighlightActionsDialog(
                                reminderLabel = state.selectedReminder?.let {
                                    formatReminderTime(it.triggerAt)
                                },
                                onAddReminderClick = {
                                    viewModel.onIntent(
                                        ReaderIntent.HighlightAddReminderClicked
                                    )
                                },
                                onDeleteReminderClick = {
                                    viewModel.onIntent(
                                        ReaderIntent.ReminderDeleteClicked
                                    )
                                },
                                onAddCommentClick = {
                                    viewModel.onIntent(
                                        ReaderIntent.CommentsClicked(selected.id)
                                    )
                                },
                                onChangeColorClick = {
                                    viewModel.onIntent(
                                        ReaderIntent.HighlightChangeColorClicked
                                    )
                                },
                                onDeleteClick = {
                                    viewModel.onIntent(
                                        ReaderIntent.HighlightDeleteClicked
                                    )
                                },
                                onDismiss = {
                                    viewModel.onIntent(
                                        ReaderIntent.HighlightMenuDismissed
                                    )
                                }
                            )
                        }
                    }

                    if (state.isAddingComment) {
                        AddCommentSheet(
                            page = state.pendingCommentAnchor?.page ?: (state.currentPage + 1),
                            isRecording = isRecordingVoice,
                            onSendText = { text ->
                                viewModel.onIntent(ReaderIntent.AddTextComment(text))
                            },
                            onToggleRecord = ::toggleVoiceRecording,
                            onDismiss = {
                                if (isRecordingVoice) {
                                    voiceNoteHelper.stopRecording(discard = true)
                                    isRecordingVoice = false
                                }
                                viewModel.onIntent(ReaderIntent.CommentsDismissed)
                            }
                        )
                    }

                    if (state.isCommentsSheetVisible) {
                        CommentsSheet(
                            comments = state.comments,
                            playingCommentId = playingCommentId,
                            onCommentClick = { comment ->
                                voiceNoteHelper.stopPlayback()
                                playingCommentId = null
                                viewModel.onIntent(ReaderIntent.CommentNavigateClicked(comment.id))
                            },
                            onTogglePlay = { comment ->
                                val path = comment.voiceFilePath ?: return@CommentsSheet
                                voiceNoteHelper.togglePlayback(comment.id, path) { activeId ->
                                    playingCommentId = activeId
                                }
                            },
                            onDismiss = {
                                voiceNoteHelper.stopPlayback()
                                playingCommentId = null
                                viewModel.onIntent(ReaderIntent.CommentsDismissed)
                            }
                        )
                    }

                    val selectedComment = state.comments
                        .firstOrNull { it.id == state.selectedCommentId }
                    if (selectedComment != null) {
                        CommentDetailDialog(
                            comment = selectedComment,
                            isPlaying = playingCommentId == selectedComment.id,
                            isRecordingThisComment = isRecordingVoice && recordingCommentId == selectedComment.id,
                            onTogglePlay = {
                                val path = selectedComment.voiceFilePath ?: return@CommentDetailDialog
                                voiceNoteHelper.togglePlayback(selectedComment.id, path) { activeId ->
                                    playingCommentId = activeId
                                }
                            },
                            onToggleRecordVoice = {
                                toggleVoiceRecording(targetCommentId = selectedComment.id)
                            },
                            onSaveEdit = { newText ->
                                viewModel.onIntent(
                                    ReaderIntent.UpdateComment(selectedComment.id, newText)
                                )
                            },
                            onDelete = {
                                if (playingCommentId == selectedComment.id) {
                                    voiceNoteHelper.stopPlayback()
                                    playingCommentId = null
                                }
                                viewModel.onIntent(ReaderIntent.DeleteComment(selectedComment.id))
                            },
                            onDismiss = {
                                if (isRecordingVoice) {
                                    voiceNoteHelper.stopRecording(discard = true)
                                    isRecordingVoice = false
                                    recordingCommentId = null
                                }
                                voiceNoteHelper.stopPlayback()
                                playingCommentId = null
                                viewModel.onIntent(ReaderIntent.CommentDialogDismissed)
                            }
                        )
                    }
                }
            }
        }

        val container = FragmentContainerView(this).apply {
            id = R.id.reader_container
        }.also { pdfContainerView = it }

        val commentOverlay = ComposeView(this).apply {
            setContent {
                AlertPDFTheme {
                    val state by viewModel.state.collectAsStateWithLifecycle()
                    CommentBubbleOverlay(
                        comments = state.comments,
                        pageLocations = visiblePageLocations,
                        zoomLevel = currentZoomLevel,
                        onCommentClick = { commentId ->
                            viewModel.onIntent(ReaderIntent.CommentTapped(commentId))
                        }
                    )
                }
            }
        }.also { commentOverlayView = it }

        val horizontalViewer = ComposeView(this).apply {
            visibility = View.GONE
            setContent {
                AlertPDFTheme {
                    val state by viewModel.state.collectAsStateWithLifecycle()
                    val book = state.book
                    if (book != null && state.viewMode == ReaderViewMode.HORIZONTAL_PAGE) {
                        HorizontalPagePdfViewer(
                            filePath = book.filePath,
                            pageCount = book.pageCount,
                            currentPage = state.currentPage,
                            pdfDocument = loadedPdfDocument,
                            highlights = state.highlights,
                            comments = state.comments,
                            onPageChanged = { page ->
                                viewModel.onIntent(ReaderIntent.PageChanged(page))
                            },
                            onHighlightRequested = { text, rects ->
                                viewModel.onIntent(ReaderIntent.HighlightRequested(text, rects))
                            },
                            onHighlightClick = { highlightId ->
                                viewModel.onIntent(ReaderIntent.HighlightTapped(highlightId))
                            },
                            onCommentClick = { commentId ->
                                viewModel.onIntent(ReaderIntent.CommentTapped(commentId))
                            },
                            onCommentRequested = { page, x, y ->
                                viewModel.onIntent(ReaderIntent.CommentRequestedAt(page, x, y))
                            }
                        )
                    }
                }
            }
        }.also { horizontalViewerView = it }

        val readerContent = FrameLayout(this).apply {
            addView(
                container,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            )
            addView(
                commentOverlay,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            )
            addView(
                horizontalViewer,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            )
        }

        val bottomBar = ComposeView(this).apply {
            setContent {
                AlertPDFTheme {
                    val state by viewModel.state.collectAsStateWithLifecycle()

                    state.book?.let { book ->
                        ReaderBottomBar(
                            currentPage = state.currentPage + 1,
                            pageCount = book.pageCount,
                            confirmedPage = book.confirmedPage,
                            onConfirmClick = {
                                viewModel.onIntent(ReaderIntent.ConfirmClicked)
                            }
                        )
                    }
                }
            }
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL

            addView(
                topBar,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )

            addView(
                readerContent,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    0,
                    1f
                )
            )

            addView(
                bottomBar,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )
        }

        val snackbarOverlay = ComposeView(this).apply {
            setContent {
                AlertPDFTheme {
                    val state by viewModel.state.collectAsStateWithLifecycle()
                    val lockedBook = state.book
                    var promptedBiometrics by rememberSaveable { mutableStateOf(false) }
                    val biometricsAvailable = canUseBiometrics()

                    LaunchedEffect(state.isLocked, lockedBook?.id) {
                        if (state.isLocked && lockedBook != null && biometricsAvailable && !promptedBiometrics) {
                            promptedBiometrics = true
                            launchBiometricPrompt()
                        }
                    }

                    Box(modifier = Modifier.fillMaxSize()) {
                        if (state.isLocked && lockedBook != null) {
                            BookLockScreen(
                                bookTitle = lockedBook.title,
                                errorMessage = state.unlockErrorRes?.let { stringResource(it) },
                                biometricAvailable = biometricsAvailable,
                                onUnlockWithPassword = { password ->
                                    viewModel.onIntent(ReaderIntent.UnlockWithPassword(password))
                                },
                                onBiometricClick = ::launchBiometricPrompt,
                                onBackClick = ::closeReader
                            )
                        }
                        AppSnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 76.dp)
                        )
                    }
                }
            }
        }

        val rootWithOverlay = FrameLayout(this).apply {
            addView(
                root,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            )
            addView(
                snackbarOverlay,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    Gravity.BOTTOM
                )
            )
        }

        ViewCompat.setOnApplyWindowInsetsListener(rootWithOverlay) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        setContentView(rootWithOverlay)

        if (savedInstanceState == null) handleHighlightIntent(intent)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.state.collect(::render)
                }

                launch {
                    viewModel.effect.collect { effect ->
                        when (effect) {
                            is ReaderEffect.PageConfirmed -> showToastBanner(
                                getString(R.string.reader_confirmed, effect.page)
                            )

                            is ReaderEffect.HighlightRejected -> showToastBanner(
                                getString(
                                    when (effect.error) {
                                        AddHighlightError.Duplicate ->
                                            R.string.reader_highlight_duplicate

                                        AddHighlightError.EmptySelection ->
                                            R.string.reader_highlight_empty
                                    }
                                )
                            )

                            is ReaderEffect.ReminderSaved -> {
                                showToastBanner(
                                    getString(
                                        R.string.reminder_saved,
                                        formatReminderTime(effect.triggerAtMillis)
                                    )
                                )
                                ensureNotificationsAllowed()
                            }

                            ReaderEffect.ReminderDeleted -> showToastBanner(
                                getString(R.string.reminder_deleted)
                            )

                            ReaderEffect.ReminderTimeInPast -> showToastBanner(
                                getString(R.string.reminder_time_in_past)
                            )

                            is ReaderEffect.ScrollToComment -> {
                                if (viewModel.state.value.viewMode == ReaderViewMode.VERTICAL) {
                                    val fragment = supportFragmentManager
                                        .findFragmentById(R.id.reader_container) as? ReaderPdfFragment
                                    fragment?.scrollToComment(effect.page, effect.x, effect.y)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun formatReminderTime(millis: Long): String =
        DateTimeFormatter
            .ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
            .withZone(ZoneId.systemDefault())
            .format(Instant.ofEpochMilli(millis))



    private fun toggleSearch() {
        val fragment = supportFragmentManager
            .findFragmentById(R.id.reader_container) as? ReaderPdfFragment
        fragment?.toggleSearch()
    }

    private fun shareBook(filePath: String, title: String) {
        val file = File(filePath)
        if (!file.exists()) {
            showToastBanner(getString(R.string.reader_share_error))
            return
        }
        val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(shareIntent, getString(R.string.reader_share)))
    }

    private fun closeReader() {
        val sourceTaskId = intent.getIntExtra(EXTRA_SOURCE_TASK_ID, INVALID_TASK_ID)
        val activityManager = getSystemService(ActivityManager::class.java)

        val tasks = activityManager.appTasks.filter { task ->
            runCatching { task.taskInfo }.getOrNull() != null
        }

        val targetTask = tasks.firstOrNull { task ->
            sourceTaskId != INVALID_TASK_ID && task.taskInfo?.idCompat() == sourceTaskId
        } ?: tasks.firstOrNull { task ->
            task.taskInfo?.baseActivity?.className == MainActivity::class.java.name
        }

        val targetTaskId = targetTask?.taskInfo?.idCompat()

        val sourceIsBehind = !leftReaderTask && targetTaskId == sourceTaskId

        val backAnimation = ActivityOptions.makeCustomAnimation(
            this,
            R.anim.reader_back_enter,
            R.anim.reader_back_exit
        ).toBundle()

        when {
            sourceIsBehind -> Unit

            targetTaskId != null ->
                activityManager.moveTaskToFront(targetTaskId, 0, backAnimation)

            else -> startActivity(
                Intent(this, MainActivity::class.java).addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK
                ),
                backAnimation
            )
        }

        finishAndRemoveTask()
    }

    private fun ActivityManager.RecentTaskInfo.idCompat(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            taskId
        } else {
            @Suppress("DEPRECATION")
            persistentId
        }

    private fun render(state: ReaderState) {
        if (state.notFound) {
            fail(R.string.reader_error_not_found)
            return
        }

        val book = state.book ?: return

        updateTaskDescription(book.title)

        val isVertical = state.viewMode == ReaderViewMode.VERTICAL
        pdfContainerView.visibility = if (isVertical) View.VISIBLE else View.GONE
        commentOverlayView.visibility = if (isVertical) View.VISIBLE else View.GONE
        horizontalViewerView.visibility = if (isVertical) View.GONE else View.VISIBLE

        if (!isVertical) {
            supportFragmentManager.findFragmentById(R.id.reader_container)?.let { existing ->
                loadedPdfDocument = null
                visiblePageLocations = emptyMap()
                supportFragmentManager.beginTransaction()
                    .remove(existing)
                    .commitNow()
            }
            lastViewMode = state.viewMode
            return
        }

        val existingFragment = supportFragmentManager
            .findFragmentById(R.id.reader_container) as? ReaderPdfFragment
        val fragment = existingFragment ?: ReaderPdfFragment().also { created ->
            supportFragmentManager.beginTransaction()
                .replace(R.id.reader_container, created)
                .commitNow()

            created.open(
                Uri.fromFile(File(book.filePath)),
                state.currentPage
            )
        }

        fragment.onPageChanged = {
            viewModel.onIntent(ReaderIntent.PageChanged(it))
        }

        fragment.onViewportChanged = { locations, zoom ->
            visiblePageLocations = locations
            currentZoomLevel = zoom
        }

        fragment.onDocumentLoaded = { doc ->
            loadedPdfDocument = doc
        }

        fragment.onCommentRequested = { page, x, y ->
            viewModel.onIntent(ReaderIntent.CommentRequestedAt(page, x, y))
        }

        fragment.onLoadFailed = {
            fail(R.string.reader_error_load)
        }

        fragment.onHighlightRequested = { text, rects ->
            viewModel.onIntent(
                ReaderIntent.HighlightRequested(text, rects)
            )
        }

        fragment.showHighlights(state.highlights)

        if (existingFragment != null) {
            fragment.restorePageIfNotLoaded(state.currentPage)
        }
        if (lastViewMode == ReaderViewMode.HORIZONTAL_PAGE && existingFragment != null) {
            fragment.scrollToPage(state.currentPage)
        }
        lastViewMode = state.viewMode

        state.focusTarget?.let { target ->
            fragment.scrollToHighlight(target)
            viewModel.onIntent(ReaderIntent.FocusHandled)
        }
    }

     private fun handleHighlightIntent(source: Intent) {
        val highlightId = source.getLongExtra(EXTRA_HIGHLIGHT_ID, NO_HIGHLIGHT)
        if (highlightId == NO_HIGHLIGHT) return
         source.removeExtra(EXTRA_HIGHLIGHT_ID)
        viewModel.onIntent(ReaderIntent.OpenHighlight(highlightId))
    }

    private fun canUseBiometrics(): Boolean {
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.BIOMETRIC_WEAK
        return BiometricManager.from(this).canAuthenticate(authenticators) ==
            BiometricManager.BIOMETRIC_SUCCESS
    }

    private fun launchBiometricPrompt() {
        val executor = ContextCompat.getMainExecutor(this)
        val prompt = BiometricPrompt(
            this,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    viewModel.onIntent(ReaderIntent.BiometricUnlockSucceeded)
                }
            }
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(getString(R.string.book_biometric_title))
            .setSubtitle(getString(R.string.book_biometric_subtitle))
            .setNegativeButtonText(getString(R.string.book_biometric_negative))
            .build()
        prompt.authenticate(info)
    }

    private fun showToastBanner(message: String) {
        lifecycleScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    private fun fail(messageRes: Int) {
        Toast.makeText(this, messageRes, Toast.LENGTH_LONG).show()
        closeReader()
    }

    override fun onResume() {
        super.onResume()
        exactAlarmAllowed = canScheduleExact()
    }

    private fun canScheduleExact(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                getSystemService(AlarmManager::class.java).canScheduleExactAlarms()

    private fun openExactAlarmSettings() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        runCatching {
            startActivity(
                Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, "package:$packageName".toUri())
            )
        }
    }

     private fun ensureNotificationsAllowed() {
        if (NotificationManagerCompat.from(this).areNotificationsEnabled()) return
        val needsRuntimePermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
        if (needsRuntimePermission) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            showNotificationsOffDialog()
        }
    }

    private fun showNotificationsOffDialog() {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle(R.string.reminder_notifications_off_title)
            .setMessage(R.string.reminder_notifications_off_message)
            .setPositiveButton(R.string.reminder_open_settings) { _, _ ->
                startActivity(
                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
                )
            }
            .setNegativeButton(R.string.reminder_later, null)
            .show()
    }

    private fun toggleVoiceRecording(targetCommentId: Long? = null) {
        if (isRecordingVoice) {
            val recorded = voiceNoteHelper.stopRecording(discard = false)
            val editingId = recordingCommentId
            isRecordingVoice = false
            recordingCommentId = null
            if (recorded != null) {
                if (editingId != null) {
                    viewModel.onIntent(
                        ReaderIntent.UpdateVoiceComment(editingId, recorded.filePath, recorded.durationMs)
                    )
                } else {
                    viewModel.onIntent(
                        ReaderIntent.AddVoiceComment(recorded.filePath, recorded.durationMs)
                    )
                }
            }
            return
        }
        recordingCommentId = targetCommentId
        val hasPermission = checkSelfPermission(Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        if (hasPermission) {
            beginVoiceRecording()
        } else {
            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    private fun beginVoiceRecording() {
        voiceNoteHelper.stopPlayback()
        playingCommentId = null
        isRecordingVoice = voiceNoteHelper.startRecording()
    }

    override fun onStop() {
        if (isRecordingVoice) {
            voiceNoteHelper.stopRecording(discard = true)
            isRecordingVoice = false
        }
        voiceNoteHelper.stopPlayback()
        playingCommentId = null
        viewModel.onIntent(ReaderIntent.Stopped)
        if (!isFinishing && !isChangingConfigurations) {
            leftReaderTask = true
        }
        super.onStop()
    }

    override fun onDestroy() {
        voiceNoteHelper.release()
        super.onDestroy()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        leftReaderTask = false
        handleHighlightIntent(intent)
    }
    companion object {
        private const val EXTRA_SOURCE_TASK_ID = "extra_source_task_id"
        private const val INVALID_TASK_ID = -1
        private const val NO_HIGHLIGHT = -1L

        fun intent(
            context: Context,
            bookId: Long,
            sourceTaskId: Int = INVALID_TASK_ID,
            highlightId: Long? = null
        ): Intent =
            Intent(context, ReaderActivity::class.java).apply {
                putExtra(EXTRA_BOOK_ID, bookId)
                putExtra(EXTRA_SOURCE_TASK_ID, sourceTaskId)
                highlightId?.let { putExtra(EXTRA_HIGHLIGHT_ID, it) }

                data = "alertpdf://reader/$bookId".toUri()

                addFlags(Intent.FLAG_ACTIVITY_NEW_DOCUMENT)
            }
    }
}