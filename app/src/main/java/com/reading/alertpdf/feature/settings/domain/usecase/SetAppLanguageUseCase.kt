package com.reading.alertpdf.feature.settings.domain.usecase

import com.reading.alertpdf.feature.settings.domain.model.AppLanguage
import com.reading.alertpdf.feature.settings.domain.repository.SettingsRepository
import javax.inject.Inject

internal class SetAppLanguageUseCase @Inject constructor(
    private val repository: SettingsRepository
) {
    suspend operator fun invoke(language: AppLanguage) {
        repository.setAppLanguage(language)
    }
}
