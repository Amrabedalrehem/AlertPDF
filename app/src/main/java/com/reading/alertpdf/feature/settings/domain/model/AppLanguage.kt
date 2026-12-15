package com.reading.alertpdf.feature.settings.domain.model

enum class AppLanguage(val tag: String?) {
    SYSTEM(tag = null),
    ARABIC(tag = "ar"),
    ENGLISH(tag = "en");

    companion object {
        fun fromTag(tag: String?): AppLanguage =
            when {
                tag.isNullOrBlank() -> SYSTEM
                tag.startsWith("ar", ignoreCase = true) -> ARABIC
                tag.startsWith("en", ignoreCase = true) -> ENGLISH
                else -> SYSTEM
            }
    }
}
