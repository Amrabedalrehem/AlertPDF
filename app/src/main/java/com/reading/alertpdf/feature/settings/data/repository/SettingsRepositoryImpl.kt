package com.reading.alertpdf.feature.settings.data.repository

import android.app.LocaleManager
import android.content.Context
import android.os.Build
import android.os.LocaleList
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.net.toUri
import androidx.core.os.LocaleListCompat
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.reading.alertpdf.core.common.di.IoDispatcher
import com.reading.alertpdf.core.common.di.MainDispatcher
import com.reading.alertpdf.feature.settings.data.local.LocaleHelper
import com.reading.alertpdf.feature.settings.domain.model.AppBackground
import com.reading.alertpdf.feature.settings.domain.model.AppLanguage
import com.reading.alertpdf.feature.settings.domain.model.BackgroundPreset
import com.reading.alertpdf.feature.settings.domain.repository.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.withContext

@Singleton
internal class SettingsRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val dataStore: DataStore<Preferences>,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    @param:MainDispatcher private val mainDispatcher: CoroutineDispatcher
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
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val localeManager = context.getSystemService(LocaleManager::class.java)
                val locales = language.tag
                    ?.let { LocaleList.forLanguageTags(it) }
                    ?: LocaleList.getEmptyLocaleList()
                localeManager?.applicationLocales = locales
            } else {
                val locales = language.tag
                    ?.let { LocaleListCompat.forLanguageTags(it) }
                    ?: LocaleListCompat.getEmptyLocaleList()
                AppCompatDelegate.setApplicationLocales(locales)
            }
            languageFlow.value = language
        }
    }

    override fun observeAppBackground(): Flow<AppBackground> = dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { prefs ->
            val imagePath = prefs[KEY_BG_IMAGE_PATH]
            if (!imagePath.isNullOrBlank() && File(imagePath).exists()) {
                AppBackground.CustomImage(imagePath)
            } else {
                AppBackground.PresetColor(BackgroundPreset.fromKey(prefs[KEY_BG_PRESET]))
            }
        }

    override suspend fun setBackgroundPreset(preset: BackgroundPreset) {
        withContext(ioDispatcher) {
            clearOldBackgroundImages()
            dataStore.edit { prefs ->
                prefs.remove(KEY_BG_IMAGE_PATH)
                prefs[KEY_BG_PRESET] = preset.key
            }
        }
    }

    override suspend fun setBackgroundImage(uriString: String): Boolean =
        withContext(ioDispatcher) {
            try {
                val bgDir = File(context.filesDir, BG_DIR_NAME).apply { mkdirs() }
                val destFile = File(bgDir, "bg_${System.currentTimeMillis()}.jpg")
                val copied = context.contentResolver.openInputStream(uriString.toUri())?.use { input ->
                    destFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                    true
                } ?: false

                if (!copied) return@withContext false

                // Remove older background files after the new copy succeeds
                bgDir.listFiles()?.forEach { file ->
                    if (file.absolutePath != destFile.absolutePath) {
                        file.delete()
                    }
                }

                dataStore.edit { prefs ->
                    prefs[KEY_BG_IMAGE_PATH] = destFile.absolutePath
                }
                true
            } catch (_: Exception) {
                false
            }
        }

    private fun clearOldBackgroundImages() {
        val bgDir = File(context.filesDir, BG_DIR_NAME)
        if (bgDir.exists()) {
            bgDir.listFiles()?.forEach { it.delete() }
        }
    }

    private fun readCurrentLanguage(): AppLanguage =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val localeManager = context.getSystemService(LocaleManager::class.java)
            val locales = localeManager?.applicationLocales
            if (locales == null || locales.isEmpty) AppLanguage.SYSTEM
            else AppLanguage.fromTag(locales[0]?.toLanguageTag())
        } else {
            AppLanguage.fromTag(LocaleHelper.getSavedLanguageTag(context))
        }

    private companion object {
        const val BG_DIR_NAME = "backgrounds"
        val KEY_BG_PRESET = stringPreferencesKey("app_bg_preset")
        val KEY_BG_IMAGE_PATH = stringPreferencesKey("app_bg_image_path")
    }
}
