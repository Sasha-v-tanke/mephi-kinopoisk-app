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
    @Serializable
    data object Profile : AppRoute
}

internal fun AppRoute.toSavedRoute(): String = when (this) {
    AppRoute.Main -> "main"
    AppRoute.Favorites -> "favorites"
    AppRoute.Profile -> "profile"
    is AppRoute.Detail -> "detail:$id"
}

internal fun restoreAppRoute(value: String): AppRoute = when {
    value == "favorites" -> AppRoute.Favorites
    value == "profile" -> AppRoute.Profile
    value.startsWith("detail:") && value.length > 7 -> AppRoute.Detail(value.removePrefix("detail:"))
    else -> AppRoute.Main
}
