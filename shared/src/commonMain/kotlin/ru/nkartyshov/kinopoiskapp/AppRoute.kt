package ru.nkartyshov.kinopoiskapp

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
internal sealed interface AppRoute : NavKey {
    @Serializable
    data object Main : AppRoute

    @Serializable
    data class Detail(val id: String) : AppRoute

    @Serializable
    data object Favorites : AppRoute
}
