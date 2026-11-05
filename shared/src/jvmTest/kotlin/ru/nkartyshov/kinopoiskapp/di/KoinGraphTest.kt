package ru.nkartyshov.kinopoiskapp.di

import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.test.verify.verifyAll
import org.koin.core.parameter.parametersOf
import org.koin.dsl.koinApplication
import ru.nkartyshov.detail.DetailState
import ru.nkartyshov.detail.DetailVewModel
import ru.nkartyshov.favorites.FavoritesState
import ru.nkartyshov.favorites.FavoritesViewModel
import ru.nkartyshov.main.MainState
import ru.nkartyshov.main.MainViewModel
import kotlin.test.Test
import kotlin.test.assertEquals

class KoinGraphTest {

    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun verify() {
        listOf(sharedModule)
            .verifyAll()
    }

    @Test
    fun resolvesAllFeatureViewModels() {
        val application = koinApplication { modules(sharedModule) }
        try {
            val main = application.koin.get<MainViewModel>()
            val detail = application.koin.get<DetailVewModel> { parametersOf("123") }
            val favorites = application.koin.get<FavoritesViewModel>()

            assertEquals(MainState.Loading, main.state.value)
            assertEquals(DetailState.Loading, detail.state.value)
            assertEquals(FavoritesState.Empty, favorites.state.value)
        } finally {
            application.close()
        }
    }
}
