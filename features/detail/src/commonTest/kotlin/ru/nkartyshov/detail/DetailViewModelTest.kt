package ru.nkartyshov.detail

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import ru.nkartyshov.domain.Film
import ru.nkartyshov.domain.FilmRequestException
import ru.nkartyshov.domain.FilmRequestFailure
import ru.nkartyshov.domain.use_case.GetFilmUseCase
import ru.nkartyshov.domain.use_case.GetFavoritesUseCase
import ru.nkartyshov.domain.use_case.SetFavoriteUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {

    @Test
    fun loadsDescription() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val film = Film("123", "Film", emptyList(), emptyList(), description = "Description")
            val viewModel = viewModel(useCase {
                assertEquals("123", it)
                film
            })
            assertEquals(DetailState.Loading, viewModel.state.value)
            runCurrent()
            assertEquals(DetailState.Data(film), viewModel.state.value)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun handlesNotFoundAndError() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val notFound = viewModel(useCase { null })
            val error = viewModel(useCase { throw FilmRequestException("Ошибка сервера", failure = FilmRequestFailure.SERVER) })
            runCurrent()
            assertEquals(DetailState.NotFound, notFound.state.value)
            assertEquals(DetailState.Error(DetailError.Request(FilmRequestFailure.SERVER)), error.state.value)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun cancelsRequestWithoutErrorState() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            var cancelled = false
            val viewModel = viewModel(useCase {
                try {
                    awaitCancellation()
                } finally {
                    cancelled = true
                }
            })
            runCurrent()
            viewModel.viewModelScope.cancel()
            runCurrent()
            assertTrue(cancelled)
            assertEquals(DetailState.Loading, viewModel.state.value)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun togglesFavoriteFromRepositoryFlow() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val film = Film("123", "Film", emptyList(), emptyList())
        val favorites = MutableStateFlow<List<Film>>(emptyList())
        val viewModel = DetailVewModel("123", useCase { film },
            object : GetFavoritesUseCase {
                override fun invoke() = favorites
            },
            object : SetFavoriteUseCase {
                override suspend fun invoke(film: Film, favorite: Boolean) {
                    favorites.value = if (favorite) listOf(film) else emptyList()
                }
            },
        )
        try {
            runCurrent()
            assertEquals(DetailState.Data(film), viewModel.state.value)
            viewModel.toggleFavorite()
            viewModel.toggleFavorite()
            runCurrent()
            assertEquals(DetailState.Data(film, favorite = true), viewModel.state.value)
            viewModel.toggleFavorite()
            runCurrent()
            assertEquals(DetailState.Data(film), viewModel.state.value)
        } finally {
            viewModel.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    private fun viewModel(getFilm: GetFilmUseCase) = DetailVewModel(
        "123", getFilm,
        object : GetFavoritesUseCase {
            override fun invoke() = flowOf(emptyList<Film>())
        },
        object : SetFavoriteUseCase {
            override suspend fun invoke(film: Film, favorite: Boolean) = Unit
        },
    )

    private fun useCase(get: suspend (String) -> Film?): GetFilmUseCase =
        object : GetFilmUseCase {
            override suspend fun invoke(id: String): Film? = get(id)
        }
}
