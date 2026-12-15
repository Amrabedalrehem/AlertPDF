package com.reading.alertpdf.feature.settings.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reading.alertpdf.feature.settings.domain.model.AppLanguage
import com.reading.alertpdf.feature.settings.domain.usecase.ObserveAppLanguageUseCase
import com.reading.alertpdf.feature.settings.domain.usecase.SetAppLanguageUseCase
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
    private val setAppLanguage: SetAppLanguageUseCase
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
}
