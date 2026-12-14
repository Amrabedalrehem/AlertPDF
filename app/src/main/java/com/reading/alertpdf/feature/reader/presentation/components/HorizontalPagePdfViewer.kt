package com.reading.alertpdf.feature.reader.presentation.components

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import androidx.core.graphics.createBitmap

@Composable
internal fun HorizontalPagePdfViewer(
    filePath: String,
    pageCount: Int,
    currentPage: Int,
    onPageChanged: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val safePageCount = pageCount.coerceAtLeast(1)
    val pagerState = rememberPagerState(
        initialPage = currentPage.coerceIn(0, safePageCount - 1),
        pageCount = { safePageCount }
    )

    val rendererHolder = remember(filePath) { PdfRendererHolder(filePath) }
    DisposableEffect(rendererHolder) {
        onDispose { rendererHolder.close() }
    }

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
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) { pageIndex ->
        PdfPageBitmap(
            rendererHolder = rendererHolder,
            pageIndex = pageIndex
        )
    }
}

@Composable
private fun PdfPageBitmap(
    rendererHolder: PdfRendererHolder,
    pageIndex: Int
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val targetWidthPx = with(LocalDensity.current) { maxWidth.roundToPx().coerceAtLeast(1) }
        var bitmap by remember(pageIndex, targetWidthPx) { mutableStateOf<Bitmap?>(null) }
        var zoomed by remember(pageIndex) { mutableStateOf(false) }
        var scale by remember(pageIndex) { mutableFloatStateOf(1f) }

        LaunchedEffect(rendererHolder, pageIndex, targetWidthPx) {
            bitmap = rendererHolder.renderPage(pageIndex, targetWidthPx)
        }

        val currentBitmap = bitmap
        if (currentBitmap == null) {
            CircularProgressIndicator()
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(pageIndex) {
                        detectTapGestures(
                            onDoubleTap = {
                                zoomed = !zoomed
                                scale = if (zoomed) 2f else 1f
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    bitmap = currentBitmap.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                )
            }
        }
    }
}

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

    suspend fun renderPage(pageIndex: Int, targetWidthPx: Int): Bitmap? = withContext(Dispatchers.IO) {
        val pdf = renderer ?: return@withContext null
        mutex.withLock {
            if (pageIndex < 0 || pageIndex >= pdf.pageCount) return@withLock null
            runCatching {
                pdf.openPage(pageIndex).use { page ->
                    val ratio = page.height.toFloat() / page.width.toFloat().coerceAtLeast(1f)
                    val width = targetWidthPx.coerceAtMost(2048)
                    val height = (width * ratio).toInt().coerceAtLeast(1)
                    createBitmap(width, height).apply {
                        eraseColor(Color.WHITE)
                        page.render(this, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    }
                }
            }.getOrNull()
        }
    }

    fun close() {
        runCatching { renderer?.close() }
        runCatching { descriptor?.close() }
    }
}
