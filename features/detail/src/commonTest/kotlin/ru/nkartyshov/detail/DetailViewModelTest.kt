package ru.nkartyshov.detail

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import ru.nkartyshov.domain.Film
import ru.nkartyshov.domain.FilmRequestException
import ru.nkartyshov.domain.use_case.GetFilmUseCase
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
            val viewModel = DetailVewModel("123", useCase {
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
            val notFound = DetailVewModel("123", useCase { null })
            val error = DetailVewModel("123", useCase { throw FilmRequestException("Ошибка сервера") })
            runCurrent()
            assertEquals(DetailState.NotFound, notFound.state.value)
            assertEquals(DetailState.Error("Ошибка сервера"), error.state.value)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun cancelsRequestWithoutErrorState() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            var cancelled = false
            val viewModel = DetailVewModel("123", useCase {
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

    private fun useCase(get: suspend (String) -> Film?): GetFilmUseCase =
        object : GetFilmUseCase {
            override suspend fun invoke(id: String): Film? = get(id)
        }
}
