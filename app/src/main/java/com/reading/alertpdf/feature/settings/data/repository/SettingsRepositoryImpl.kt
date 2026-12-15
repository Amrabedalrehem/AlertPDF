package com.reading.alertpdf.feature.settings.data.repository

import android.content.Context
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.reading.alertpdf.core.common.di.MainDispatcher
import com.reading.alertpdf.feature.settings.data.local.LocaleHelper
import com.reading.alertpdf.feature.settings.domain.model.AppLanguage
import com.reading.alertpdf.feature.settings.domain.repository.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.withContext

@Singleton
internal class SettingsRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    @MainDispatcher private val mainDispatcher: CoroutineDispatcher
) : SettingsRepository {

    private val languageFlow = MutableStateFlow(readCurrentLanguage())

    override fun observeAppLanguage(): Flow<AppLanguage> =
        languageFlow.asStateFlow().onStart {
            val current = withContext(mainDispatcher) { readCurrentLanguage() }
            if (languageFlow.value != current) {
                languageFlow.value = current
            }
        }

    override suspend fun setAppLanguage(language: AppLanguage) {
        withContext(mainDispatcher) {
            LocaleHelper.saveLanguageTag(context, language.tag)
            val locales = language.tag
                ?.let { LocaleListCompat.forLanguageTags(it) }
                ?: LocaleListCompat.getEmptyLocaleList()
            AppCompatDelegate.setApplicationLocales(locales)
            languageFlow.value = language
        }
    }

    private fun readCurrentLanguage(): AppLanguage =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val locales = AppCompatDelegate.getApplicationLocales()
            if (locales.isEmpty) AppLanguage.SYSTEM
            else AppLanguage.fromTag(locales[0]?.toLanguageTag())
        } else {
            AppLanguage.fromTag(LocaleHelper.getSavedLanguageTag(context))
        }
}
