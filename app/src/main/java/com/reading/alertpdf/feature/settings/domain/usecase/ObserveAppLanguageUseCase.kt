package com.reading.alertpdf.feature.settings.domain.usecase

import com.reading.alertpdf.feature.settings.domain.model.AppLanguage
import com.reading.alertpdf.feature.settings.domain.repository.SettingsRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

internal class ObserveAppLanguageUseCase @Inject constructor(
    private val repository: SettingsRepository
) {
    operator fun invoke(): Flow<AppLanguage> = repository.observeAppLanguage()
}
