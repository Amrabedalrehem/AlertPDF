package com.reading.alertpdf.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.reading.alertpdf.MainScreen
import com.reading.alertpdf.feature.onboarding.presentation.onboarding.OnboardingRoute

@Composable
 internal fun AppNavHost(hasSeenOnboarding: Boolean, modifier: Modifier = Modifier) {
     val startRoute = remember { if (hasSeenOnboarding) RootRoute.Main else RootRoute.Onboarding }
     val rootStack = rememberNavBackStack(startRoute)

    NavDisplay(
        backStack = rootStack,
        modifier = modifier,
       onBack = {
            if (rootStack.size > 1) {
                rootStack.removeLastOrNull()
            }
        },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator<NavKey>(),
            rememberViewModelStoreNavEntryDecorator<NavKey>()
        ),
        entryProvider = entryProvider<NavKey> {
            entry<RootRoute.Onboarding> {
                OnboardingRoute(
                    onFinished = {
                         rootStack.add(RootRoute.Main)
                         rootStack.remove(RootRoute.Onboarding)
                    }
                )
            }
            entry<RootRoute.Main> { MainScreen() }

        }
    )
}