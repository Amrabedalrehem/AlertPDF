package com.reading.alertpdf.feature.settings.presentation.settings

import com.reading.alertpdf.feature.settings.domain.model.AppBackground
import com.reading.alertpdf.feature.settings.domain.model.AppLanguage
import com.reading.alertpdf.feature.settings.domain.model.BackgroundPreset

internal data class SettingsState(
    val currentLanguage: AppLanguage = AppLanguage.SYSTEM,
    val isLanguageSheetVisible: Boolean = false,
    val currentBackground: AppBackground = AppBackground.PresetColor(BackgroundPreset.WHITE)
)

internal sealed interface SettingsIntent {
    data object LanguageRowClicked : SettingsIntent
    data object LanguageSheetDismissed : SettingsIntent
    data class LanguageSelected(val language: AppLanguage) : SettingsIntent
    data class BackgroundPresetSelected(val preset: BackgroundPreset) : SettingsIntent
    data object AddBackgroundImageClicked : SettingsIntent
    data class BackgroundImagePicked(val uriString: String) : SettingsIntent
}

internal sealed interface SettingsEffect {
    data object RecreateActivity : SettingsEffect
    data object LaunchImagePicker : SettingsEffect
    data object BackgroundImageSaveFailed : SettingsEffect
}
