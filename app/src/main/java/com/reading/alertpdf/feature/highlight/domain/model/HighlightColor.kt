package com.reading.alertpdf.feature.highlight.domain.model

internal data class HighlightColor(val argb: Int) {

    fun toStorageKey(): String = "#%08X".format(argb)

    companion object {
        val YELLOW = HighlightColor(0x47FFEB3B)
        val GREEN = HighlightColor(0x4769F0AE)
        val BLUE = HighlightColor(0x4764B5F6)
        val PINK = HighlightColor(0x47F48FB1)
        val ORANGE = HighlightColor(0x47FFB74D)
        val PURPLE = HighlightColor(0x47CE93D8)

        private val legacyMap = mapOf(
            "YELLOW" to YELLOW,
            "GREEN" to GREEN,
            "BLUE" to BLUE,
            "PINK" to PINK,
            "ORANGE" to ORANGE,
            "PURPLE" to PURPLE
        )

        fun fromKey(key: String): HighlightColor {
            legacyMap[key]?.let { return it }
            if (key.startsWith("#")) {
                val parsed = key.removePrefix("#").toLongOrNull(16)
                if (parsed != null) return HighlightColor(parsed.toInt())
            }
            return YELLOW
        }
    }
}
