package com.reading.alertpdf.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
internal sealed interface AppRoute : NavKey {
    @Serializable data object Library : AppRoute
    @Serializable data object Reminders : AppRoute
    @Serializable data object Settings : AppRoute
    @Serializable data class BookDetails(val bookId: Long) : AppRoute
}