package ru.nkartyshov.kinopoiskapp

import kotlin.test.Test
import kotlin.test.assertEquals

class AppRouteTest {
    @Test
    fun restoresEveryRoute() {
        val routes = listOf(AppRoute.Main, AppRoute.Favorites, AppRoute.Profile, AppRoute.Detail("123"))
        routes.forEach { route ->
            assertEquals(route, restoreAppRoute(route.toSavedRoute()))
        }
    }

    @Test
    fun invalidSavedRouteReturnsToMain() {
        assertEquals(AppRoute.Main, restoreAppRoute("detail:"))
        assertEquals(AppRoute.Main, restoreAppRoute("unknown"))
    }
}
