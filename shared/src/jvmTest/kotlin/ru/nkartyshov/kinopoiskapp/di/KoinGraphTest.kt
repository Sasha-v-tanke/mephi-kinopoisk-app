package ru.nkartyshov.kinopoiskapp.di

import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.core.parameter.parametersOf
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.koin.test.verify.verify
import ru.nkartyshov.detail.DetailState
import ru.nkartyshov.detail.DetailVewModel
import ru.nkartyshov.db.di.FILM_DATABASE_PATH_PROPERTY
import ru.nkartyshov.domain.FavoritesRepository
import ru.nkartyshov.domain.Film
import ru.nkartyshov.domain.FilmPage
import ru.nkartyshov.domain.FilmRepository
import ru.nkartyshov.domain.use_case.GetFavoritesUseCase
import ru.nkartyshov.domain.use_case.SetFavoriteUseCase
import ru.nkartyshov.favorites.FavoritesState
import ru.nkartyshov.favorites.FavoritesViewModel
import ru.nkartyshov.main.MainState
import ru.nkartyshov.main.MainViewModel
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class KoinGraphTest {

    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun verify() {
        sharedModule.verify(
            extraTypes = listOf(
                String::class,
                HttpClientEngine::class,
                HttpClientConfig::class,
            ),
        )
    }

    @Test
    fun resolvesCachedRepository() {
        val directory = Files.createTempDirectory("kinopoisk-catalog-koin").toFile()
        val application = koinApplication {
            properties(mapOf(FILM_DATABASE_PATH_PROPERTY to directory.resolve("films.db").absolutePath))
            modules(sharedModule)
        }
        try {
            val repository = application.koin.get<FilmRepository>()
            assertSame(repository, application.koin.get<FilmRepository>())
        } finally {
            application.close()
            directory.deleteRecursively()
        }
    }

    @Test
    fun resolvesFavoritesDependencies() {
        val directory = Files.createTempDirectory("kinopoisk-koin").toFile()
        val application = koinApplication {
            properties(mapOf(FILM_DATABASE_PATH_PROPERTY to directory.resolve("films.db").absolutePath))
            modules(sharedModule)
        }
        try {
            val repository = application.koin.get<FavoritesRepository>()
            assertSame(repository, application.koin.get<FavoritesRepository>())
            application.koin.get<SetFavoriteUseCase>()
            application.koin.get<GetFavoritesUseCase>()
        } finally {
            application.close()
            directory.deleteRecursively()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun resolvesAllFeatureViewModels() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))

        val film = Film("123", "Film", emptyList(), emptyList(), description = "Description")
        val testModule = module {
            single<FavoritesRepository> {
                object : FavoritesRepository {
                    override suspend fun setFavorite(film: Film, favorite: Boolean) = Unit
                    override fun observeFavorites() = flowOf(emptyList<Film>())
                    override suspend fun getFavoritesPage(offset: Int, limit: Int) = emptyList<Film>()
                }
            }
            single<FilmRepository> {
                object : FilmRepository {
                    override suspend fun getFilms(page: Int): FilmPage = FilmPage(listOf(film), 1)

                    override suspend fun getFilm(id: String): Film? = film.takeIf { it.id == id }
                }
            }
        }

        val application = koinApplication { modules(sharedModule, testModule) }
        try {
            val main = application.koin.get<MainViewModel>()
            val detail = application.koin.get<DetailVewModel> { parametersOf("123") }
            val favorites = application.koin.get<FavoritesViewModel>()

            assertEquals(MainState.Loading, main.state.value)
            assertEquals(DetailState.Loading, detail.state.value)
            assertEquals(FavoritesState.Loading, favorites.state.value)

            runCurrent()
            assertEquals(MainState.Data(listOf(film), totalPages = 1, endReached = true), main.state.value)
            assertEquals(DetailState.Data(film), detail.state.value)
            assertEquals(FavoritesState.Data(emptyList(), endReached = true), favorites.state.value)
        } finally {
            application.close()
            Dispatchers.resetMain()
        }
    }
}
