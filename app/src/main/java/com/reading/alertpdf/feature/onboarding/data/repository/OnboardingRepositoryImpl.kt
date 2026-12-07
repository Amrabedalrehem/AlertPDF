package com.reading.alertpdf.feature.onboarding.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.reading.alertpdf.feature.onboarding.domain.repository.OnboardingRepository
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

internal class OnboardingRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : OnboardingRepository {

    override val hasSeenOnboarding: Flow<Boolean> = dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it[HAS_SEEN] ?: false }

    override suspend fun markOnboardingSeen(): Boolean =
        try {
            dataStore.edit { it[HAS_SEEN] = true }
            true
        } catch (_: IOException) {
            false
        }

    private companion object {
        val HAS_SEEN = booleanPreferencesKey("hasSeenOnboarding")
    }
}