package com.reading.alertpdf.feature.settings.presentation.settings

import com.reading.alertpdf.feature.settings.domain.model.AppLanguage

internal data class SettingsState(
    val currentLanguage: AppLanguage = AppLanguage.SYSTEM,
    val isLanguageSheetVisible: Boolean = false
)

internal sealed interface SettingsIntent {
    data object LanguageRowClicked : SettingsIntent
    data object LanguageSheetDismissed : SettingsIntent
    data class LanguageSelected(val language: AppLanguage) : SettingsIntent
}

internal sealed interface SettingsEffect {
    data object RecreateActivity : SettingsEffect
}
