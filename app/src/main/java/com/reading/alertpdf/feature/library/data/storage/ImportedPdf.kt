package com.reading.alertpdf.feature.library.data.storage

import android.content.Context
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import com.reading.alertpdf.core.common.di.IoDispatcher
import com.reading.alertpdf.core.common.result.AppResult
import com.reading.alertpdf.feature.library.domain.model.AddBookError
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.IOException
import java.util.UUID
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

internal data class ImportedPdf(
    val file: File,
    val title: String,
    val pageCount: Int
)

internal class PdfStorage @Inject constructor(
    @ApplicationContext private val context: Context,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {
    private val booksDir: File
        get() = File(context.filesDir, BOOKS_DIR).apply { mkdirs() }

     suspend fun import(uri: Uri): AppResult<ImportedPdf, AddBookError> = withContext(dispatcher) {
        val id = UUID.randomUUID().toString()
        val tempFile = File(booksDir, "$id.tmp")
        val finalFile = File(booksDir, "$id.pdf")
        try {
            val (name, size) = querySourceInfo(uri)
            if (size != null && size > booksDir.usableSpace) {
                return@withContext AppResult.Failure(AddBookError.StorageFull)
            }
            copy(uri, tempFile)
            val pageCount = readPageCount(tempFile)
            if (pageCount <= 0) return@withContext AppResult.Failure(AddBookError.UnreadableFile)
            if (!tempFile.renameTo(finalFile)) throw IOException("Could not rename imported file")
            AppResult.Success(ImportedPdf(finalFile, titleFrom(name), pageCount))
        } catch (e: SecurityException) {
            AppResult.Failure(AddBookError.PasswordProtected)
        } catch (e: IOException) {
            val noSpace = e.message?.contains("ENOSPC") == true
            AppResult.Failure(if (noSpace) AddBookError.StorageFull else AddBookError.UnreadableFile)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            AppResult.Failure(AddBookError.Unknown)
        } finally {
            tempFile.delete()
        }
    }

    suspend fun delete(path: String) {
        withContext(dispatcher) { File(path).delete() }
    }

    private suspend fun copy(uri: Uri, target: File) {
        val input = context.contentResolver.openInputStream(uri)
            ?: throw IOException("Could not open the selected file")
        input.use { source ->
            target.outputStream().use { output ->
                val buffer = ByteArray(BUFFER_SIZE)
                while (true) {
                    currentCoroutineContext().ensureActive()
                    val read = source.read(buffer)
                    if (read < 0) break
                    output.write(buffer, 0, read)
                }
            }
        }
    }

    private fun readPageCount(file: File): Int =
        ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { descriptor ->
            PdfRenderer(descriptor).use { it.pageCount }
        }

    private fun querySourceInfo(uri: Uri): Pair<String?, Long?> =
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (!cursor.moveToFirst()) return@use null to null
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            val name = if (nameIndex >= 0) cursor.getString(nameIndex) else null
            val size = if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) cursor.getLong(sizeIndex) else null
            name to size
        } ?: (null to null)

    private fun titleFrom(displayName: String?): String =
        displayName?.substringBeforeLast('.')?.takeIf { it.isNotBlank() } ?: FALLBACK_TITLE

    private companion object {
        const val BOOKS_DIR = "books"
        const val BUFFER_SIZE = 64 * 1024
        const val FALLBACK_TITLE = "PDF"
    }
}