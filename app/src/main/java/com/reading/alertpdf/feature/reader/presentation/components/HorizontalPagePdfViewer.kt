package com.reading.alertpdf.feature.reader.presentation.components

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.PointF
import android.graphics.RectF
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.graphics.createBitmap
import androidx.pdf.PdfDocument
import androidx.pdf.SandboxedPdfLoader
import androidx.pdf.content.PdfPageTextContent
import com.reading.alertpdf.R
import com.reading.alertpdf.feature.comment.domain.model.BookComment
import com.reading.alertpdf.feature.highlight.domain.model.BookHighlight
import com.reading.alertpdf.feature.highlight.domain.model.HighlightRect
import com.reading.alertpdf.feature.highlight.presentation.composeColor
import com.reading.alertpdf.ui.theme.Dimens
import com.reading.alertpdf.ui.theme.OutlineSubtle
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private const val HIGHLIGHT_HIT_SLOP_POINTS = 3f

private data class ActiveTextSelection(
    val text: String,
    val rects: List<HighlightRect>
)

@Composable
internal fun HorizontalPagePdfViewer(
    filePath: String,
    pageCount: Int,
    currentPage: Int,
    pdfDocument: PdfDocument?,
    highlights: List<BookHighlight>,
    comments: List<BookComment>,
    onPageChanged: (Int) -> Unit,
    onHighlightRequested: (String, List<HighlightRect>) -> Unit,
    onHighlightClick: (Long) -> Unit,
    onCommentClick: (Long) -> Unit,
    onCommentRequested: (page: Int, x: Float, y: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val safePageCount = pageCount.coerceAtLeast(1)
    val pagerState = rememberPagerState(
        initialPage = currentPage.coerceIn(0, safePageCount - 1),
        pageCount = { safePageCount }
    )

    val context = LocalContext.current
    val rendererHolder = remember(filePath) { PdfRendererHolder(filePath) }
    var localPdfDocument by remember(filePath) { mutableStateOf<PdfDocument?>(null) }

    LaunchedEffect(filePath, pdfDocument) {
        if (pdfDocument == null && localPdfDocument == null) {
            val file = File(filePath)
            if (file.exists()) {
                localPdfDocument = runCatching {
                    SandboxedPdfLoader(context).openDocument(Uri.fromFile(file), null)
                }.getOrNull()
            }
        }
    }

    DisposableEffect(rendererHolder) {
        onDispose {
            rendererHolder.close()
            runCatching { localPdfDocument?.close() }
            localPdfDocument = null
        }
    }

    val effectivePdfDocument = pdfDocument ?: localPdfDocument

    LaunchedEffect(pagerState.currentPage) {
        onPageChanged(pagerState.currentPage)
    }

    LaunchedEffect(currentPage) {
        val target = currentPage.coerceIn(0, safePageCount - 1)
        if (pagerState.currentPage != target) {
            pagerState.scrollToPage(target)
        }
    }

    HorizontalPager(
        state = pagerState,
        beyondViewportPageCount = 1,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) { pageIndex ->
        PdfPageBitmap(
            rendererHolder = rendererHolder,
            pageIndex = pageIndex,
            pdfDocument = effectivePdfDocument,
            highlights = highlights,
            comments = comments,
            onHighlightRequested = onHighlightRequested,
            onHighlightClick = onHighlightClick,
            onCommentClick = onCommentClick,
            onCommentRequested = onCommentRequested
        )
    }
}

@Composable
private fun PdfPageBitmap(
    rendererHolder: PdfRendererHolder,
    pageIndex: Int,
    pdfDocument: PdfDocument?,
    highlights: List<BookHighlight>,
    comments: List<BookComment>,
    onHighlightRequested: (String, List<HighlightRect>) -> Unit,
    onHighlightClick: (Long) -> Unit,
    onCommentClick: (Long) -> Unit,
    onCommentRequested: (page: Int, x: Float, y: Float) -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(Dimens.SpaceMd),
        contentAlignment = Alignment.Center
    ) {
        val density = LocalDensity.current
        val coroutineScope = rememberCoroutineScope()
        val targetWidthPx = with(density) { maxWidth.roundToPx().coerceAtLeast(1) }
        val maxWidthPx = with(density) { maxWidth.toPx().coerceAtLeast(1f) }
        val maxHeightPx = with(density) { maxHeight.toPx().coerceAtLeast(1f) }

        var renderedPage by remember(pageIndex, targetWidthPx) {
            mutableStateOf<RenderedPdfPage?>(null)
        }
        var renderFailed by remember(pageIndex, targetWidthPx) { mutableStateOf(false) }
        var retryKey by remember(pageIndex, targetWidthPx) { mutableIntStateOf(0) }
        var zoomed by remember(pageIndex) { mutableStateOf(false) }
        var scale by remember(pageIndex) { mutableFloatStateOf(1f) }
        var activeSelection by remember(pageIndex) { mutableStateOf<ActiveTextSelection?>(null) }
        var selectionJob by remember(pageIndex) { mutableStateOf<Job?>(null) }

        val latestPdfDocument by rememberUpdatedState(pdfDocument)
        val latestHighlights by rememberUpdatedState(highlights)
        val latestOnHighlightClick by rememberUpdatedState(onHighlightClick)
        val latestOnCommentRequested by rememberUpdatedState(onCommentRequested)

        LaunchedEffect(rendererHolder, pageIndex, targetWidthPx, retryKey) {
            renderFailed = false
            val page = rendererHolder.renderPage(pageIndex, targetWidthPx)
            renderedPage = page
            renderFailed = page == null
        }

        val currentPage = renderedPage
        if (renderFailed) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.reader_error_load),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(Dimens.SpaceSm))
                TextButton(onClick = { retryKey++ }) {
                    Text(stringResource(R.string.library_retry))
                }
            }
        } else if (currentPage == null) {
            CircularProgressIndicator()
        } else {
            val pdfWidth = currentPage.pageWidthPoints.toFloat().coerceAtLeast(1f)
            val pdfHeight = currentPage.pageHeightPoints.toFloat().coerceAtLeast(1f)
            val pdfAspect = pdfWidth / pdfHeight
            val containerAspect = maxWidthPx / maxHeightPx
            val (fittedWidthPx, fittedHeightPx) = if (pdfAspect > containerAspect) {
                maxWidthPx to (maxWidthPx / pdfAspect)
            } else {
                (maxHeightPx * pdfAspect) to maxHeightPx
            }
            val pageScaleX = fittedWidthPx / pdfWidth
            val pageScaleY = fittedHeightPx / pdfHeight
            val fittedWidthDp = with(density) { fittedWidthPx.toDp() }
            val fittedHeightDp = with(density) { fittedHeightPx.toDp() }
            val pageLocations = remember(pageIndex, fittedWidthPx, fittedHeightPx) {
                mapOf(pageIndex to RectF(0f, 0f, fittedWidthPx, fittedHeightPx))
            }

            val selectionColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)

            val pageShape = RoundedCornerShape(16.dp)
            Box(
                modifier = Modifier
                    .size(fittedWidthDp, fittedHeightDp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        compositingStrategy = CompositingStrategy.Offscreen
                    }
                    .shadow(elevation = 2.dp, shape = pageShape)
                    .clip(pageShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, OutlineSubtle, pageShape)
                    .pointerInput(pageIndex, pageScaleX, pageScaleY) {
                        detectTapGestures(
                            onDoubleTap = {
                                zoomed = !zoomed
                                scale = if (zoomed) 2f else 1f
                            },
                            onTap = { offset ->
                                if (activeSelection != null) {
                                    activeSelection = null
                                    return@detectTapGestures
                                }
                                val pdfX = offset.x / pageScaleX
                                val pdfY = offset.y / pageScaleY
                                val hit = latestHighlights
                                    .filter { item ->
                                        item.rects.any { r ->
                                            r.page == pageIndex &&
                                                pdfX in (r.left - HIGHLIGHT_HIT_SLOP_POINTS)..(r.right + HIGHLIGHT_HIT_SLOP_POINTS) &&
                                                pdfY in (r.top - HIGHLIGHT_HIT_SLOP_POINTS)..(r.bottom + HIGHLIGHT_HIT_SLOP_POINTS)
                                        }
                                    }
                                    .maxByOrNull { it.createdAt }
                                hit?.let { latestOnHighlightClick(it.id) }
                            }
                        )
                    }
                    .pointerInput(pageIndex, pageScaleX, pageScaleY) {
                        var startPoint: PointF? = null
                        fun updateSelection(start: PointF, stop: PointF) {
                            val doc = latestPdfDocument ?: return
                            selectionJob?.cancel()
                            selectionJob = coroutineScope.launch {
                                val result = runCatching {
                                    doc.getSelectionBounds(pageIndex, start, stop)
                                }.getOrNull()
                                val textParts = result?.selectedContents
                                    ?.filterIsInstance<PdfPageTextContent>()
                                    .orEmpty()
                                val text = textParts.joinToString(" ") { it.text }.trim()
                                val rects = textParts.flatMap { content ->
                                    content.bounds.map { r ->
                                        HighlightRect(pageIndex, r.left, r.top, r.right, r.bottom)
                                    }
                                }
                                activeSelection = if (text.isNotEmpty() && rects.isNotEmpty()) {
                                    ActiveTextSelection(text, rects)
                                } else {
                                    null
                                }
                            }
                        }

                        detectDragGesturesAfterLongPress(
                            onDragStart = { offset ->
                                val point = PointF(offset.x / pageScaleX, offset.y / pageScaleY)
                                startPoint = point
                                updateSelection(point, point)
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                val start = startPoint ?: return@detectDragGesturesAfterLongPress
                                val stop = PointF(
                                    change.position.x / pageScaleX,
                                    change.position.y / pageScaleY
                                )
                                updateSelection(start, stop)
                            },
                            onDragEnd = {
                                val start = startPoint
                                startPoint = null
                                coroutineScope.launch {
                                    selectionJob?.join()
                                    if (activeSelection == null && start != null) {
                                        latestOnCommentRequested(pageIndex, start.x, start.y)
                                    }
                                }
                            },
                            onDragCancel = {
                                startPoint = null
                            }
                        )
                    }
            ) {
                Image(
                    bitmap = currentPage.bitmap.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )

                Canvas(modifier = Modifier.fillMaxSize()) {
                    highlights.forEach { item ->
                        val color = item.color.composeColor()
                        item.rects.forEach { rect ->
                            if (rect.page == pageIndex) {
                                drawRect(
                                    color = color,
                                    topLeft = Offset(
                                        rect.left * pageScaleX,
                                        rect.top * pageScaleY
                                    ),
                                    size = Size(
                                        (rect.right - rect.left) * pageScaleX,
                                        (rect.bottom - rect.top) * pageScaleY
                                    ),
                                    blendMode = BlendMode.Multiply
                                )
                            }
                        }
                    }

                    activeSelection?.rects?.forEach { rect ->
                        drawRect(
                            color = selectionColor,
                            topLeft = Offset(
                                rect.left * pageScaleX,
                                rect.top * pageScaleY
                            ),
                            size = Size(
                                (rect.right - rect.left) * pageScaleX,
                                (rect.bottom - rect.top) * pageScaleY
                            )
                        )
                    }
                }

                CommentBubbleOverlay(
                    comments = comments,
                    pageLocations = pageLocations,
                    zoomLevel = pageScaleX,
                    onCommentClick = onCommentClick
                )
            }

            val selection = activeSelection
            if (selection != null) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    tonalElevation = 6.dp,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        TextButton(
                            onClick = {
                                onHighlightRequested(selection.text, selection.rects)
                                activeSelection = null
                            }
                        ) {
                            Text(stringResource(R.string.reader_highlight_menu))
                        }
                        TextButton(
                            onClick = {
                                val first = selection.rects.firstOrNull()
                                if (first != null) {
                                    onCommentRequested(
                                        first.page,
                                        (first.left + first.right) / 2f,
                                        first.top
                                    )
                                }
                                activeSelection = null
                            }
                        ) {
                            Text(stringResource(R.string.reader_comment_add_action))
                        }
                        IconButton(onClick = { activeSelection = null }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.library_cancel)
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class RenderedPdfPage(
    val bitmap: Bitmap,
    val pageWidthPoints: Int,
    val pageHeightPoints: Int
)

private class PdfRendererHolder(filePath: String) {
    private val mutex = Mutex()
    private val descriptor: ParcelFileDescriptor?
    private val renderer: PdfRenderer?

    init {
        val file = File(filePath)
        val pfd = if (file.exists()) {
            runCatching { ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY) }.getOrNull()
        } else {
            null
        }
        descriptor = pfd
        renderer = pfd?.let { runCatching { PdfRenderer(it) }.getOrNull() }
    }

    suspend fun renderPage(pageIndex: Int, targetWidthPx: Int): RenderedPdfPage? =
        withContext(Dispatchers.IO) {
            val pdf = renderer ?: return@withContext null
            mutex.withLock {
                if (pageIndex < 0 || pageIndex >= pdf.pageCount) return@withLock null
                runCatching {
                    pdf.openPage(pageIndex).use { page ->
                        val pageWidth = page.width.coerceAtLeast(1)
                        val pageHeight = page.height.coerceAtLeast(1)
                        val ratio = pageHeight.toFloat() / pageWidth.toFloat()
                        val width = targetWidthPx.coerceAtMost(2048)
                        val height = (width * ratio).toInt().coerceAtLeast(1)
                        val bitmap = createBitmap(width, height).apply {
                            eraseColor(Color.WHITE)
                            page.render(this, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        }
                        RenderedPdfPage(bitmap, pageWidth, pageHeight)
                    }
                }.getOrNull()
            }
        }

    fun close() {
        runCatching { renderer?.close() }
        runCatching { descriptor?.close() }
    }
}
