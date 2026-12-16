package com.reading.alertpdf.feature.reader.presentation

import android.graphics.RectF
import android.net.Uri
import android.util.Log
import android.util.SparseArray
import androidx.core.util.size
import androidx.pdf.ExperimentalPdfApi
import androidx.pdf.Highlight
import androidx.pdf.PdfDocument
import androidx.pdf.PdfPoint
import androidx.pdf.PdfRect
import androidx.pdf.selection.SelectionMenuComponent
import androidx.pdf.selection.model.TextSelection
import androidx.pdf.view.PdfView
import androidx.pdf.viewer.fragment.PdfViewerFragment
import com.reading.alertpdf.R
import com.reading.alertpdf.feature.highlight.domain.model.BookHighlight
import com.reading.alertpdf.feature.highlight.domain.model.HighlightRect
import com.reading.alertpdf.feature.highlight.presentation.overlayArgb

@OptIn(ExperimentalPdfApi::class)
class ReaderPdfFragment : PdfViewerFragment() {

    var onPageChanged: ((Int) -> Unit)? = null
    var onViewportChanged: ((Map<Int, RectF>, Float) -> Unit)? = null
    var onDocumentLoaded: ((PdfDocument) -> Unit)? = null
    var onLoadFailed: (() -> Unit)? = null
    internal var onHighlightRequested: ((String, List<HighlightRect>) -> Unit)? = null
    internal var onCommentRequested: ((Int, Float, Float) -> Unit)? = null

    private var readerPdfView: PdfView? = null
    private var pageToRestore: Int? = null
    private var restored = false
    private var contentLoaded = false
    private var lastZoomLevel: Float? = null
    private var highlights: List<BookHighlight> = emptyList()
    private var pendingTarget: HighlightRect? = null

    fun open(uri: Uri, startPage: Int) {
        pageToRestore = startPage
        restored = startPage <= 0
        documentUri = uri
    }

    internal fun toggleSearch() {
        isTextSearchActive = !isTextSearchActive
    }

    internal fun restorePageIfNotLoaded(page: Int) {
        if (contentLoaded) return
        if (pageToRestore == null) {
            pageToRestore = page
            restored = page <= 0
        }
    }

    internal fun scrollToPage(page: Int) {
        val view = readerPdfView
        if (view == null || !contentLoaded) {
            pageToRestore = page
            restored = page <= 0
            return
        }
        view.scrollToPage(page)
    }

    internal fun scrollToComment(page: Int, x: Float?, y: Float?) {
        val view = readerPdfView ?: return
        if (!contentLoaded) return
        if (x != null && y != null) {
            view.scrollToPosition(
                PdfPoint(
                    page,
                    maxOf(0f, x),
                    maxOf(0f, y - TARGET_TOP_MARGIN)
                )
            )
        } else {
            view.scrollToPage(page)
        }
    }

     internal fun scrollToHighlight(target: HighlightRect) {
        pendingTarget = target
        applyPendingTarget()
    }

    private fun applyPendingTarget() {
        val view = readerPdfView ?: return
        if (!contentLoaded) return
        val target = pendingTarget ?: return
        pendingTarget = null
        view.scrollToPosition(
            PdfPoint(
                target.page,
                maxOf(0f, target.left),
                maxOf(0f, target.top - TARGET_TOP_MARGIN)
            )
        )
    }

    internal fun showHighlights(items: List<BookHighlight>) {
        if (items == highlights) return
        highlights = items
        applyHighlights()
    }


    internal fun highlightIdAt(screenX: Float, screenY: Float): Long? {
        val view = readerPdfView ?: return null
        val location = IntArray(2)
        view.getLocationOnScreen(location)
        val x = screenX - location[0]
        val y = screenY - location[1]
        if (x < 0f || y < 0f || x > view.width || y > view.height) return null

        val point = view.viewToPdfPoint(x, y) ?: return null
        val hit = highlights
            .filter { item ->
                item.rects.any { r ->
                    r.page == point.pageNum &&
                            point.x in (r.left - HIT_SLOP)..(r.right + HIT_SLOP) &&
                            point.y in (r.top - HIT_SLOP)..(r.bottom + HIT_SLOP)
                }
            }
            .maxByOrNull { it.createdAt }
        Log.d(TAG, "TAP page=${point.pageNum} x=${point.x} y=${point.y} hit=${hit?.id}")
        return hit?.id
    }

    override fun onPdfViewCreated(pdfView: PdfView) {
        super.onPdfViewCreated(pdfView)
        this.readerPdfView = pdfView
        isToolboxVisible = false

        pdfView.addOnFirstContentLoadListener(PdfView.OnFirstContentLoadListener {
            pageToRestore?.takeIf { it > 0 }?.let { pdfView.scrollToPage(it) }
            pageToRestore = null
            restored = true
            contentLoaded = true
            applyHighlights()
            applyPendingTarget()
        })

        pdfView.addOnViewportChangedListener(object : PdfView.OnViewportChangedListener {
            override fun onViewportChanged(
                firstVisiblePage: Int,
                visiblePagesCount: Int,
                pageLocations: SparseArray<RectF>,
                zoomLevel: Float
            ) {
                if (lastZoomLevel != null && zoomLevel != lastZoomLevel && highlights.isNotEmpty()) {
                    applyHighlights()
                }
                lastZoomLevel = zoomLevel
                val locationsMap = HashMap<Int, RectF>(pageLocations.size)
                for (i in 0 until pageLocations.size) {
                    locationsMap[pageLocations.keyAt(i)] = RectF(pageLocations.valueAt(i))
                }
                onViewportChanged?.invoke(locationsMap, zoomLevel)
                if (!restored) return
                onPageChanged?.invoke(dominantPage(pdfView, firstVisiblePage, pageLocations))
            }
        })

        pdfView.addSelectionMenuItemPreparer(object : PdfView.SelectionMenuItemPreparer {
            override fun onPrepareSelectionMenuItems(
                components: MutableList<androidx.pdf.selection.ContextMenuComponent>
            ) {
                val ctx = context ?: return
                val highlightLabel = ctx.getString(R.string.reader_highlight_menu)
                val commentLabel = ctx.getString(R.string.reader_comment_add_action)
                components.addAll(
                    0,
                    listOf(
                        SelectionMenuComponent("reader_highlight", highlightLabel, highlightLabel) {
                            requestHighlight()
                            close()
                        },
                        SelectionMenuComponent("reader_comment", commentLabel, commentLabel) {
                            requestComment()
                            close()
                        }
                    )
                )
            }
        })
    }

    override fun onResume() {
        super.onResume()
        applyHighlights()
    }

    override fun onDestroyView() {
        readerPdfView = null
        contentLoaded = false
        restored = false
        lastZoomLevel = null
        super.onDestroyView()
    }

    private fun requestHighlight() {
        val view = readerPdfView ?: return
        val selection = view.currentSelection as? TextSelection ?: return
        val rects = selection.bounds.map {
            HighlightRect(it.pageNum, it.left, it.top, it.right, it.bottom)
        }
        onHighlightRequested?.invoke(selection.text.toString(), rects)
        view.clearCurrentSelection()
    }

    private fun requestComment() {
        val view = readerPdfView ?: return
        val selection = view.currentSelection as? TextSelection ?: return
        val first = selection.bounds.firstOrNull() ?: return
        val centerX = (first.left + first.right) / 2f
        onCommentRequested?.invoke(first.pageNum, centerX, first.top)
        view.clearCurrentSelection()
    }

    private fun applyHighlights() {
        val view = readerPdfView ?: return
        if (!contentLoaded) return
        view.setHighlights(
            highlights.flatMap { item ->
                val color = item.color.overlayArgb()
                item.rects.map { Highlight(PdfRect(it.page, it.left, it.top, it.right, it.bottom), color) }
            }
        )
    }

    private fun dominantPage(view: PdfView, fallback: Int, locations: SparseArray<RectF>): Int {
        val readingLine = view.height * READING_LINE_FRACTION
        for (i in 0 until locations.size) {
            val rect = locations.valueAt(i)
            if (readingLine >= rect.top && readingLine <= rect.bottom) return locations.keyAt(i)
        }
        return fallback
    }

    override fun onLoadDocumentSuccess(document: PdfDocument) {
        Log.d(TAG, "loaded pages=${document.pageCount}")
        onDocumentLoaded?.invoke(document)
    }

    override fun onLoadDocumentError(error: Throwable) {
        Log.e(TAG, "load error", error)
        onLoadFailed?.invoke()
    }

    private companion object {
        const val TAG = "Reader"
        const val READING_LINE_FRACTION = 0.25f

        const val HIT_SLOP = 3f
        const val TARGET_TOP_MARGIN = 60f
    }
}