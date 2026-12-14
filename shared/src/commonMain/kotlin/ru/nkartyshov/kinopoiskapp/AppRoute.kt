package ru.nkartyshov.kinopoiskapp

internal sealed interface AppRoute {
    data object Main : AppRoute
    data class Detail(val id: String) : AppRoute
    data object Favorites : AppRoute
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
