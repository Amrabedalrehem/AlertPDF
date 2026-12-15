package com.reading.alertpdf.feature.settings.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reading.alertpdf.feature.settings.domain.model.AppLanguage
import com.reading.alertpdf.feature.settings.domain.model.BackgroundPreset
import com.reading.alertpdf.feature.settings.domain.usecase.ObserveAppBackgroundUseCase
import com.reading.alertpdf.feature.settings.domain.usecase.ObserveAppLanguageUseCase
import com.reading.alertpdf.feature.settings.domain.usecase.SetAppLanguageUseCase
import com.reading.alertpdf.feature.settings.domain.usecase.SetBackgroundImageUseCase
import com.reading.alertpdf.feature.settings.domain.usecase.SetBackgroundPresetUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
internal class SettingsViewModel @Inject constructor(
    observeAppLanguage: ObserveAppLanguageUseCase,
    observeAppBackground: ObserveAppBackgroundUseCase,
    private val setAppLanguage: SetAppLanguageUseCase,
    private val setBackgroundPreset: SetBackgroundPresetUseCase,
    private val setBackgroundImage: SetBackgroundImageUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state = _state.asStateFlow()

    private val _effect = Channel<SettingsEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        viewModelScope.launch {
            observeAppLanguage().collect { language ->
                _state.update { it.copy(currentLanguage = language) }
            }
        }
        viewModelScope.launch {
            observeAppBackground().collect { background ->
                _state.update { it.copy(currentBackground = background) }
            }
        }
    }

    fun onIntent(intent: SettingsIntent) {
        when (intent) {
            SettingsIntent.LanguageRowClicked -> {
                _state.update { it.copy(isLanguageSheetVisible = true) }
            }
            SettingsIntent.LanguageSheetDismissed -> {
                _state.update { it.copy(isLanguageSheetVisible = false) }
            }
            is SettingsIntent.LanguageSelected -> onLanguageSelected(intent.language)
            is SettingsIntent.BackgroundPresetSelected -> onBackgroundPresetSelected(intent.preset)
            SettingsIntent.AddBackgroundImageClicked -> {
                viewModelScope.launch {
                    _effect.send(SettingsEffect.LaunchImagePicker)
                }
            }
            is SettingsIntent.BackgroundImagePicked -> onBackgroundImagePicked(intent.uriString)
        }
    }

    private fun onLanguageSelected(language: AppLanguage) {
        _state.update { it.copy(isLanguageSheetVisible = false) }
        if (language == _state.value.currentLanguage) return
        viewModelScope.launch {
            setAppLanguage(language)
            _effect.send(SettingsEffect.RecreateActivity)
        }
    }

    private fun onBackgroundPresetSelected(preset: BackgroundPreset) {
        viewModelScope.launch {
            setBackgroundPreset(preset)
        }
    }

    private fun onBackgroundImagePicked(uriString: String) {
        viewModelScope.launch {
            val saved = setBackgroundImage(uriString)
            if (!saved) {
                _effect.send(SettingsEffect.BackgroundImageSaveFailed)
            }
        }
    }
}
