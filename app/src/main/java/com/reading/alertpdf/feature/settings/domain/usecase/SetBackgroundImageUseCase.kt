package com.reading.alertpdf.feature.settings.domain.usecase

import com.reading.alertpdf.feature.settings.domain.repository.SettingsRepository
import javax.inject.Inject

internal class SetBackgroundImageUseCase @Inject constructor(
    private val repository: SettingsRepository
) {
    suspend operator fun invoke(uriString: String): Boolean =
        repository.setBackgroundImage(uriString)
}
