package com.reading.alertpdf.feature.reader.presentation.components

import android.graphics.RectF
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Comment
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.reading.alertpdf.R
import com.reading.alertpdf.feature.comment.domain.model.BookComment
import com.reading.alertpdf.ui.theme.Amber
import kotlin.math.roundToInt

@Composable
internal fun CommentBubbleOverlay(
    comments: List<BookComment>,
    pageLocations: Map<Int, RectF>,
    zoomLevel: Float,
    onCommentClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    if (comments.isEmpty() || pageLocations.isEmpty()) return

    val density = LocalDensity.current
    val touchSizePx = with(density) { 28.dp.toPx() }
    val gapPx = with(density) { 2.dp.toPx() }

    Box(modifier = modifier.fillMaxSize()) {
        comments.forEach { comment ->
            val anchorX = comment.anchorX ?: return@forEach
            val anchorY = comment.anchorY ?: return@forEach
            val pageRect = pageLocations[comment.page - 1] ?: return@forEach

            val x = (pageRect.left + anchorX * zoomLevel - touchSizePx / 2f)
                .coerceIn(pageRect.left, (pageRect.right - touchSizePx).coerceAtLeast(pageRect.left))
            val y = (pageRect.top + anchorY * zoomLevel - touchSizePx - gapPx)
                .coerceIn(pageRect.top, (pageRect.bottom - touchSizePx).coerceAtLeast(pageRect.top))

            Box(
                modifier = Modifier
                    .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
                    .size(28.dp)
                    .clip(CircleShape)
                    .clickable { onCommentClick(comment.id) }
                    .padding(4.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Comment,
                    contentDescription = stringResource(R.string.reader_comments),
                    tint = Amber,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
