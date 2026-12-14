package com.reading.alertpdf.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
internal sealed interface AppRoute : NavKey {
    @Serializable data object Library : AppRoute
    @Serializable data object Reminders : AppRoute
    @Serializable data object Settings : AppRoute
    @Serializable data class BookDetails(val bookId: Long) : AppRoute
    @Serializable data class BookReminders(val bookId: Long) : AppRoute

}
@Serializable
internal sealed interface RootRoute : NavKey {

    @Serializable
    data object Main : RootRoute
    @Serializable data object Onboarding : RootRoute
}