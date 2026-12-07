package com.reading.alertpdf.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import com.reading.alertpdf.R

internal enum class TopLevelTab(
    val route: AppRoute,
    @StringRes val title: Int,
    @DrawableRes val icon: Int
) {
    LIBRARY(AppRoute.Library, R.string.tab_library, R.drawable.ic_library),
    REMINDERS(AppRoute.Reminders, R.string.tab_reminders, R.drawable.ic_notifications),
    SETTINGS(AppRoute.Settings, R.string.tab_settings, R.drawable.ic_settings)
}

internal class NavigationState(
    selectedTab: MutableState<TopLevelTab>,
    private val backStacks: Map<TopLevelTab, NavBackStack<NavKey>>
) {
    var selectedTab by selectedTab
        private set

    private val currentStack: NavBackStack<NavKey>
        get() = backStacks.getValue(selectedTab)

    fun selectTab(tab: TopLevelTab) {
        if (tab == selectedTab) popToRoot() else selectedTab = tab
    }

    fun navigate(route: AppRoute) {
        if (currentStack.lastOrNull() != route) currentStack.add(route)
    }

    fun goBack() {
        if (currentStack.size > 1) {
            currentStack.removeAt(currentStack.lastIndex)
        } else {
            selectedTab = TopLevelTab.LIBRARY
        }
    }

    private fun popToRoot() {
        while (currentStack.size > 1) currentStack.removeAt(currentStack.lastIndex)
    }

    @Composable
    fun toEntries(entryProvider: (NavKey) -> NavEntry<NavKey>): List<NavEntry<NavKey>> {
         val entries = backStacks.mapValues { (_, stack) ->
            rememberDecoratedNavEntries(
                backStack = stack,
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator<NavKey>(),
                    rememberViewModelStoreNavEntryDecorator<NavKey>()
                ),
                entryProvider = entryProvider
            )
        }
         return listOf(TopLevelTab.LIBRARY, selectedTab)
            .distinct()
            .flatMap { entries.getValue(it) }
    }
}

@Composable
internal fun rememberNavigationState(): NavigationState {
    val selectedTab = rememberSaveable { mutableStateOf(TopLevelTab.LIBRARY) }
    val backStacks = TopLevelTab.entries.associateWith { rememberNavBackStack(it.route) }
    return remember(selectedTab, backStacks) { NavigationState(selectedTab, backStacks) }
}