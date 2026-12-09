package com.reading.alertpdf.feature.reader.presentation

import android.graphics.RectF
import android.net.Uri
import android.util.Log
import android.util.SparseArray
import androidx.pdf.ExperimentalPdfApi
import androidx.pdf.PdfDocument
import androidx.pdf.view.PdfView
import androidx.pdf.viewer.fragment.PdfViewerFragment

 class ReaderPdfFragment : PdfViewerFragment() {

    var onPageChanged: ((Int) -> Unit)? = null
    var onLoadFailed: (() -> Unit)? = null

    private var pageToRestore: Int? = null
    private var restored = false

    fun open(uri: Uri, startPage: Int) {
        pageToRestore = startPage
        restored = startPage <= 0
        documentUri = uri
    }

    @OptIn(ExperimentalPdfApi::class)
    override fun onPdfViewCreated(pdfView: PdfView) {
        super.onPdfViewCreated(pdfView)

        pdfView.addOnFirstContentLoadListener(PdfView.OnFirstContentLoadListener {
            pageToRestore?.takeIf { it > 0 }?.let { pdfView.scrollToPage(it) }
            pageToRestore = null
            restored = true
        })

        pdfView.addOnViewportChangedListener(object : PdfView.OnViewportChangedListener {
            override fun onViewportChanged(
                firstVisiblePage: Int,
                visiblePagesCount: Int,
                pageLocations: SparseArray<RectF>,
                zoomLevel: Float
            ) {
                 if (!restored) return
                val page = dominantPage(pdfView, firstVisiblePage, pageLocations)
                Log.d(TAG, "page=$page first=$firstVisiblePage")
                onPageChanged?.invoke(page)
            }
        })
    }

      private fun dominantPage(view: PdfView, fallback: Int, locations: SparseArray<RectF>): Int {
         val readingLine = view.height * READING_LINE_FRACTION
         for (i in 0 until locations.size()) {
             val rect = locations.valueAt(i)
             if (readingLine >= rect.top && readingLine <= rect.bottom) return locations.keyAt(i)
         }
         return fallback
     }

    override fun onLoadDocumentSuccess(document: PdfDocument) {
        Log.d(TAG, "loaded pages=${document.pageCount}")
    }

    override fun onLoadDocumentError(error: Throwable) {
        Log.e(TAG, "load error", error)
        onLoadFailed?.invoke()
    }

    private companion object {
        const val TAG = "Reader"
        const val READING_LINE_FRACTION = 0.25f
    }
}