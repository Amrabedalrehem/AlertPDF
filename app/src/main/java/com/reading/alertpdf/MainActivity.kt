package com.reading.alertpdf

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.reading.alertpdf.core.designsystem.theme.AlertPDFTheme
import com.reading.alertpdf.feature.reader.presentation.ReaderActivity
import com.reading.alertpdf.navigation.AppNavHost
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val appViewModel: AppViewModel by viewModels()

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
                        AppEffect.ExternalOpenFailed -> Toast.makeText(
                            this@MainActivity,
                            R.string.reader_error_load,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }

        setContent {
            val state by appViewModel.state.collectAsStateWithLifecycle()
            AlertPDFTheme {
                state.hasSeenOnboarding?.let { AppNavHost(hasSeenOnboarding = it) }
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

