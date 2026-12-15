package com.reading.alertpdf.feature.settings.domain.usecase

import com.reading.alertpdf.feature.settings.domain.model.AppBackground
import com.reading.alertpdf.feature.settings.domain.repository.SettingsRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

internal class ObserveAppBackgroundUseCase @Inject constructor(
    private val repository: SettingsRepository
) {
    operator fun invoke(): Flow<AppBackground> = repository.observeAppBackground()
}
