package com.reading.alertpdf.feature.highlight.presentation

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.reading.alertpdf.R
import com.reading.alertpdf.feature.highlight.domain.model.HighlightColor

internal fun HighlightColor.swatchColor(): Color = when (this) {
    HighlightColor.YELLOW -> Color(0xFFEFC700)
    HighlightColor.GREEN  -> Color(0xFF4CAF50)
    HighlightColor.BLUE   -> Color(0xFF2196F3)
    HighlightColor.PINK   -> Color(0xFFE91E63)
    HighlightColor.ORANGE -> Color(0xFFFF9800)
    HighlightColor.PURPLE -> Color(0xFF9C27B0)
}

internal fun HighlightColor.overlayArgb(): Int = swatchColor().copy(alpha = 0.4f).toArgb()

@StringRes
internal fun HighlightColor.nameRes(): Int = when (this) {
    HighlightColor.YELLOW -> R.string.highlight_color_yellow
    HighlightColor.GREEN -> R.string.highlight_color_green
    HighlightColor.BLUE -> R.string.highlight_color_blue
    HighlightColor.PINK -> R.string.highlight_color_pink
    HighlightColor.ORANGE -> R.string.highlight_color_orange
    HighlightColor.PURPLE -> R.string.highlight_color_purple
}