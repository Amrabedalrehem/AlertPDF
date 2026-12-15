package com.reading.alertpdf.feature.settings.domain.model

enum class BackgroundPreset(val key: String) {
    WHITE(key = "white"),
    LAVENDER(key = "lavender"),
    WARM(key = "warm"),
    INDIGO(key = "indigo");

    companion object {
        fun fromKey(key: String?): BackgroundPreset =
            entries.firstOrNull { it.key == key } ?: WHITE
    }
}

sealed interface AppBackground {
    data class PresetColor(val preset: BackgroundPreset) : AppBackground
    data class CustomImage(val imagePath: String) : AppBackground
}
