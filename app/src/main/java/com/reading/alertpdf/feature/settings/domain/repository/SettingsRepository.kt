package com.reading.alertpdf.feature.settings.domain.repository

import com.reading.alertpdf.feature.settings.domain.model.AppLanguage
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeAppLanguage(): Flow<AppLanguage>
    suspend fun setAppLanguage(language: AppLanguage)
}
