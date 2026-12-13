package com.reading.alertpdf.feature.highlight.data.mapper

import com.reading.alertpdf.feature.highlight.data.local.HighlightEntity
import com.reading.alertpdf.feature.highlight.domain.model.BookHighlight
import com.reading.alertpdf.feature.highlight.domain.model.HighlightColor
import com.reading.alertpdf.feature.highlight.domain.model.HighlightRect
import java.time.Instant
import kotlinx.serialization.SerializationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

@Serializable
private data class RectDto(val p: Int, val l: Float, val t: Float, val r: Float, val b: Float)

private val json = Json { ignoreUnknownKeys = true }
private val rectsSerializer = ListSerializer(RectDto.serializer())

internal fun HighlightEntity.toDomain(): BookHighlight = BookHighlight(
    id = id,
    bookId = bookId,
    rects = decodeRects(rectsJson),
    text = text,
    color = HighlightColor.fromKey(color),
    createdAt = Instant.ofEpochMilli(createdAt)
)

internal fun newHighlightEntity(
    bookId: Long,
    rects: List<HighlightRect>,
    text: String,
    color: HighlightColor,
    createdAtMillis: Long
): HighlightEntity = HighlightEntity(
    bookId = bookId,
    startPage = rects.minOfOrNull { it.page } ?: 0,
    rectsJson = json.encodeToString(rectsSerializer, rects.map { RectDto(it.page, it.left, it.top, it.right, it.bottom) }),
    text = text,
    color = color.toStorageKey(),
    createdAt = createdAtMillis
)

 private fun decodeRects(raw: String): List<HighlightRect> = try {
    json.decodeFromString(rectsSerializer, raw).map { HighlightRect(it.p, it.l, it.t, it.r, it.b) }
} catch (_: SerializationException) {
    emptyList()
} catch (_: IllegalArgumentException) {
    emptyList()
}