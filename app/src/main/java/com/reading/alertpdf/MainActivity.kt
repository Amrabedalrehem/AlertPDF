package com.reading.alertpdf

import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.os.Bundle
import android.text.TextUtils
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.reading.alertpdf.core.designsystem.component.AppBackgroundContainer
import com.reading.alertpdf.core.designsystem.component.AppSnackbarHost
import com.reading.alertpdf.core.designsystem.theme.AlertPDFTheme
import com.reading.alertpdf.feature.reader.presentation.ReaderActivity
import com.reading.alertpdf.feature.settings.data.local.LocaleHelper
import com.reading.alertpdf.feature.settings.domain.model.AppLanguage
import com.reading.alertpdf.navigation.AppNavHost
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val appViewModel: AppViewModel by viewModels()
    private val snackbarHostState = SnackbarHostState()

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrapContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        splashScreen.setKeepOnScreenCondition {
            appViewModel.state.value.hasSeenOnboarding == null
        }
        enableEdgeToEdge()

        if (savedInstanceState == null) {
            handleExternalPdfIntent(intent)
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                appViewModel.effect.collect { effect ->
                    when (effect) {
                        is AppEffect.OpenBook -> startActivity(
                            ReaderActivity.intent(
                                context = this@MainActivity,
                                bookId = effect.bookId,
                                sourceTaskId = taskId
                            )
                        )
                        AppEffect.ExternalOpenFailed -> launch {
                            snackbarHostState.showSnackbar(getString(R.string.reader_error_load))
                        }
                    }
                }
            }
        }

        setContent {
            val state by appViewModel.state.collectAsStateWithLifecycle()
            val isRtl = when (state.appLanguage) {
                AppLanguage.ARABIC -> true
                AppLanguage.ENGLISH -> false
                AppLanguage.SYSTEM -> {
                    val systemLocale = Resources.getSystem().configuration.locales[0]
                    TextUtils.getLayoutDirectionFromLocale(systemLocale) == View.LAYOUT_DIRECTION_RTL
                }
            }
            val layoutDirection = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

            LaunchedEffect(isRtl) {
                window.decorView.layoutDirection =
                    if (isRtl) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
            }

            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                AlertPDFTheme {
                    AppBackgroundContainer(background = state.appBackground) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            state.hasSeenOnboarding?.let { AppNavHost(hasSeenOnboarding = it) }
                            AppSnackbarHost(
                                hostState = snackbarHostState,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .navigationBarsPadding()
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleExternalPdfIntent(intent)
    }

    private fun handleExternalPdfIntent(intent: Intent?) {
        if (intent?.action != Intent.ACTION_VIEW) return
        val uri = intent.data ?: return
        appViewModel.openExternalPdf(uri.toString())
    }
}

