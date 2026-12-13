package com.reading.alertpdf.feature.reader.presentation

import android.app.ActivityManager
import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.FragmentContainerView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.reading.alertpdf.MainActivity
import com.reading.alertpdf.R
import com.reading.alertpdf.core.designsystem.theme.AlertPDFTheme
import com.reading.alertpdf.feature.highlight.domain.model.AddHighlightError
import com.reading.alertpdf.feature.highlight.presentation.components.HighlightColorDialog
import com.reading.alertpdf.feature.reader.presentation.components.DeleteHighlightDialog
import com.reading.alertpdf.feature.reader.presentation.components.HighlightActionsDialog
import com.reading.alertpdf.feature.reader.presentation.components.ReaderTopBar
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ReaderActivity : AppCompatActivity() {

    private val viewModel: ReaderViewModel by viewModels()
    private var leftReaderTask = false
    private var taskDescriptionSet = false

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
        tapDetector.onTouchEvent(ev)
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
                            currentPage = state.currentPage + 1,
                            pageCount = book.pageCount,
                            confirmedPage = book.confirmedPage,
                            onBackClick = ::closeReader,
                            onConfirmClick = {
                                viewModel.onIntent(ReaderIntent.ConfirmClicked)
                            }
                        )
                    }

                    state.pendingHighlight?.let {
                        HighlightColorDialog(
                            onColorPicked = { color ->
                                viewModel.onIntent(ReaderIntent.ColorPicked(color))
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

                            else -> HighlightActionsDialog(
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
                }
            }
        }

        val container = FragmentContainerView(this).apply {
            id = R.id.reader_container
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
                container,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    0,
                    1f
                )
            )
        }

        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        setContentView(root)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.state.collect(::render)
                }

                launch {
                    viewModel.effect.collect { effect ->
                        when (effect) {
                            is ReaderEffect.PageConfirmed -> Toast.makeText(
                                this@ReaderActivity,
                                getString(R.string.reader_confirmed, effect.page),
                                Toast.LENGTH_SHORT
                            ).show()

                            is ReaderEffect.HighlightRejected -> Toast.makeText(
                                this@ReaderActivity,
                                when (effect.error) {
                                    AddHighlightError.Duplicate ->
                                        R.string.reader_highlight_duplicate

                                    AddHighlightError.EmptySelection ->
                                        R.string.reader_highlight_empty
                                },
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }
        }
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

        val fragment = supportFragmentManager
            .findFragmentById(R.id.reader_container) as? ReaderPdfFragment
            ?: ReaderPdfFragment().also { created ->
                supportFragmentManager.beginTransaction()
                    .replace(R.id.reader_container, created)
                    .commitNow()

                created.open(
                    Uri.fromFile(File(book.filePath)),
                    book.lastOpenedPage
                )
            }

        fragment.onPageChanged = {
            viewModel.onIntent(ReaderIntent.PageChanged(it))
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
    }

    private fun fail(messageRes: Int) {
        Toast.makeText(this, messageRes, Toast.LENGTH_LONG).show()
        closeReader()
    }

    override fun onStop() {
        viewModel.onIntent(ReaderIntent.Stopped)
        if (!isFinishing && !isChangingConfigurations) {
            leftReaderTask = true
        }
        super.onStop()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        leftReaderTask = false
    }
    companion object {
        private const val EXTRA_SOURCE_TASK_ID = "extra_source_task_id"
        private const val INVALID_TASK_ID = -1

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