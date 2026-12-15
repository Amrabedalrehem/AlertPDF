package com.reading.alertpdf

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.reading.alertpdf.core.designsystem.component.AppSnackbarHost
import com.reading.alertpdf.core.designsystem.theme.AlertPDFTheme
import com.reading.alertpdf.feature.reader.presentation.ReaderActivity
import com.reading.alertpdf.navigation.AppNavHost
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val appViewModel: AppViewModel by viewModels()
    private val snackbarHostState = SnackbarHostState()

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
            AlertPDFTheme {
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

