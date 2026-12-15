package com.reading.alertpdf.feature.settings.domain.repository

import com.reading.alertpdf.feature.settings.domain.model.AppBackground
import com.reading.alertpdf.feature.settings.domain.model.AppLanguage
import com.reading.alertpdf.feature.settings.domain.model.BackgroundPreset
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeAppLanguage(): Flow<AppLanguage>
    suspend fun setAppLanguage(language: AppLanguage)
    fun observeAppBackground(): Flow<AppBackground>
    suspend fun setBackgroundPreset(preset: BackgroundPreset)
    suspend fun setBackgroundImage(uriString: String): Boolean
}
