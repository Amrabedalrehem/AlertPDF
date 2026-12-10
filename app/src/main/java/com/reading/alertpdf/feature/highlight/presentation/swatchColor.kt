package com.reading.alertpdf.feature.highlight.presentation

import androidx.compose.ui.graphics.Color
import com.reading.alertpdf.feature.highlight.domain.model.HighlightColor

internal fun HighlightColor.overlayArgb(): Int = argb

internal fun HighlightColor.composeColor(): Color = Color(argb)
