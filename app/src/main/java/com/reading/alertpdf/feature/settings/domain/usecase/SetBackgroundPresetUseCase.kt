package com.reading.alertpdf.feature.settings.domain.usecase

import com.reading.alertpdf.feature.settings.domain.model.BackgroundPreset
import com.reading.alertpdf.feature.settings.domain.repository.SettingsRepository
import javax.inject.Inject

internal class SetBackgroundPresetUseCase @Inject constructor(
    private val repository: SettingsRepository
) {
    suspend operator fun invoke(preset: BackgroundPreset) {
        repository.setBackgroundPreset(preset)
    }
}
