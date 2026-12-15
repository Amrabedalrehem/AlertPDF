package com.reading.alertpdf.feature.onboarding.presentation.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.reading.alertpdf.R
import com.reading.alertpdf.core.designsystem.component.AppButton
import com.reading.alertpdf.core.designsystem.component.AppSnackbarHost
import com.reading.alertpdf.core.designsystem.theme.AlertPDFTheme
import com.reading.alertpdf.feature.onboarding.presentation.components.HighlightReminderIllustration
import com.reading.alertpdf.feature.onboarding.presentation.components.NotificationJumpIllustration
import com.reading.alertpdf.feature.onboarding.presentation.components.NotificationNoteBanner
import com.reading.alertpdf.feature.onboarding.presentation.components.OnboardingPage
import com.reading.alertpdf.feature.onboarding.presentation.components.PageDots
import com.reading.alertpdf.feature.onboarding.presentation.components.ReadingProgressIllustration
import com.reading.alertpdf.ui.theme.Dimens

@Composable
internal fun OnboardingRoute(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val errorMessage = stringResource(R.string.onboarding_save_error)
    val currentOnFinished by rememberUpdatedState(onFinished)
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.effect.collect { effect ->
                when (effect) {
                    OnboardingEffect.Finished -> currentOnFinished()
                    OnboardingEffect.ShowSaveError -> snackbarHostState.showSnackbar(errorMessage)
                }
            }
        }
    }

    BackHandler(enabled = state.currentPage > 0) {
        viewModel.onIntent(OnboardingIntent.BackPressed)
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { AppSnackbarHost(snackbarHostState) }
    ) { padding ->
        OnboardingScreen(state, viewModel::onIntent, Modifier.padding(padding))
    }
}

@Composable
internal fun OnboardingScreen(
    state: OnboardingState,
    onIntent: (OnboardingIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(initialPage = state.currentPage) { ONBOARDING_PAGE_COUNT }
    val currentOnIntent by rememberUpdatedState(onIntent)

    LaunchedEffect(state.currentPage) {
        pagerState.animateScrollToPage(state.currentPage)
    }
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .collect { currentOnIntent(OnboardingIntent.PageChanged(it)) }
    }

    Column(modifier.fillMaxSize().padding(Dimens.SpaceMd)) {
        TextButton(
            onClick = { onIntent(OnboardingIntent.SkipClicked) },
            enabled = !state.isSaving,
            colors = ButtonDefaults.textButtonColors(
                contentColor = MaterialTheme.colorScheme.outline
            ),
            modifier = Modifier.align(Alignment.End)
        ) {
            Text(stringResource(R.string.onboarding_skip))
        }

        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { page ->
            when (page) {
                0 -> OnboardingPage(
                    title = R.string.onboarding_title_1,
                    body = R.string.onboarding_body_1,
                    illustration = { HighlightReminderIllustration() }
                )
                1 -> OnboardingPage(
                    title = R.string.onboarding_title_2,
                    body = R.string.onboarding_body_2,
                    illustration = { NotificationJumpIllustration() }
                )
                else -> OnboardingPage(
                    title = R.string.onboarding_title_3,
                    body = R.string.onboarding_body_3,
                    illustration = { ReadingProgressIllustration() },
                    footer = { NotificationNoteBanner() }
                )
            }
        }

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PageDots(ONBOARDING_PAGE_COUNT, state.currentPage)
            AppButton(
                text = stringResource(
                    if (state.isLastPage) R.string.onboarding_start else R.string.onboarding_next
                ),
                onClick = { onIntent(OnboardingIntent.NextClicked) },
                enabled = !state.isSaving,
                trailingIcon = if (state.isLastPage) R.drawable.ic_check else R.drawable.ic_arrow_forward
            )
        }
    }
}

@Preview(locale = "ar", showBackground = true)
@Preview(locale = "en", showBackground = true)
@Composable
private fun OnboardingScreenPage1Preview() {
    AlertPDFTheme { OnboardingScreen(OnboardingState(currentPage = 0), onIntent = {}) }
}

@Preview(locale = "ar", showBackground = true)
@Composable
private fun OnboardingScreenPage2Preview() {
    AlertPDFTheme { OnboardingScreen(OnboardingState(currentPage = 1), onIntent = {}) }
}

@Preview(locale = "ar", showBackground = true)
@Composable
private fun OnboardingScreenPage3Preview() {
    AlertPDFTheme { OnboardingScreen(OnboardingState(currentPage = 2), onIntent = {}) }
}