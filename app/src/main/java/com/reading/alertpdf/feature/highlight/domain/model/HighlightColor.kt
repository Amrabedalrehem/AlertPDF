package com.reading.alertpdf.feature.highlight.domain.model



internal enum class HighlightColor {
    YELLOW, GREEN, BLUE, PINK, ORANGE, PURPLE;

    companion object {
         fun fromKey(key: String): HighlightColor =
            entries.firstOrNull { it.name == key } ?: YELLOW
    }
}
