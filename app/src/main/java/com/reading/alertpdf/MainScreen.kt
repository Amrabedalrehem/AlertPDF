package com.reading.alertpdf
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.reading.alertpdf.feature.library.presentation.details.BookDetailsRoute
import com.reading.alertpdf.feature.library.presentation.details.BookDetailsScreen
import com.reading.alertpdf.feature.library.presentation.library.LibraryRoute
import com.reading.alertpdf.feature.reader.presentation.ReaderActivity
import com.reading.alertpdf.feature.reminders.presentation.reminders.RemindersScreen
import com.reading.alertpdf.feature.settings.presentation.settings.SettingsScreen
import com.reading.alertpdf.navigation.AppRoute
import com.reading.alertpdf.navigation.TopLevelTab
import com.reading.alertpdf.navigation.rememberNavigationState

@Composable
internal fun MainScreen(modifier: Modifier = Modifier) {

    val navigation = rememberNavigationState()

    val entries = navigation.toEntries(
        entryProvider<NavKey> {
            entry<AppRoute.Library> {
                val context = LocalContext.current
                LibraryRoute(
                    onBookClick = { navigation.navigate(AppRoute.BookDetails(it)) },
                    onContinueClick = { context.startActivity(ReaderActivity.intent(context, it)) },
                )
            }
            entry<AppRoute.BookDetails> { key ->
                val context = LocalContext.current
                BookDetailsRoute(
                    bookId = key.bookId,
                    onBack = { navigation.goBack() },
                    onOpenReader = { context.startActivity(ReaderActivity.intent(context, it)) }
                )
            }

            entry<AppRoute.Reminders> {
                RemindersScreen()
            }

            entry<AppRoute.Settings> {
                SettingsScreen()
            }
        }
    )

    Scaffold(
        modifier = modifier,
        bottomBar = {
            NavigationBar {
                TopLevelTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = navigation.selectedTab == tab,
                        onClick = { navigation.selectTab(tab) },
                        icon = {
                            Icon(
                                painterResource(tab.icon),
                                contentDescription = null
                            )
                        },
                        label = {
                            Text(stringResource(tab.title))
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavDisplay(
            entries = entries,
            onBack = navigation::goBack,
            modifier = Modifier.padding(innerPadding)
        )
    }
}
