package ru.nkartyshov.main

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import ru.nkartyshov.domain.Film
import ru.nkartyshov.domain.FilmPage
import ru.nkartyshov.domain.FilmRequestException
import ru.nkartyshov.domain.FilmRequestFailure
import ru.nkartyshov.domain.use_case.GetFavoritesUseCase
import ru.nkartyshov.domain.use_case.GetFilmsUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    @Test
    fun appendsPagesOnceInOrderAndStopsAtTotalPages() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val first = film("1")
        val second = film("2")
        val third = film("3")
        val requests = mutableListOf<Int>()
        val pending = CompletableDeferred<FilmPage>()
        val favorites = MutableStateFlow<List<Film>>(emptyList())
        val viewModel = viewModel(favorites) { page ->
            requests.add(page)
            when (page) {
                1 -> FilmPage(listOf(first, first), 3)
                2 -> pending.await()
                3 -> FilmPage(listOf(second, third), 3)
                else -> error("Unexpected page")
            }
        }
        try {
            runCurrent()
            assertEquals(listOf(first), data(viewModel).films)
            repeat(5) { viewModel.loadNextPage() }
            viewModel.refresh()
            runCurrent()
            assertEquals(listOf(1, 2), requests)
            assertTrue(data(viewModel).loadingNextPage)
            assertEquals(1, data(viewModel).page)

            favorites.value = listOf(first)
            pending.complete(FilmPage(listOf(first, second, second), 3))
            runCurrent()
            assertEquals(listOf(first, second), data(viewModel).films)
            assertEquals(setOf("1"), data(viewModel).favoriteIds)
            assertEquals(2, data(viewModel).page)

            repeat(5) { viewModel.loadNextPage() }
            runCurrent()
            assertEquals(listOf(first, second, third), data(viewModel).films)
            assertTrue(data(viewModel).endReached)
            assertFalse(data(viewModel).loadingNextPage)
            repeat(5) { viewModel.loadNextPage() }
            runCurrent()
            assertEquals(listOf(1, 2, 3), requests)
        } finally {
            viewModel.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun refreshesAndPreservesFavorites() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val first = film("1")
        val updated = first.copy(name = "Updated")
        val favorites = MutableStateFlow(listOf(first))
        val requests = mutableListOf<Int>()
        var refreshing = false
        var fail = false
        val viewModel = viewModel(favorites) { page ->
            requests.add(page)
            if (fail) throw FilmRequestException("Offline", failure = FilmRequestFailure.NETWORK)
            when (page) {
                1 -> FilmPage(listOf(if (refreshing) updated else first), 2)
                2 -> FilmPage(listOf(film("2")), 2)
                else -> error("Unexpected page")
            }
        }
        try {
            runCurrent()
            viewModel.loadNextPage()
            runCurrent()
            assertTrue(data(viewModel).endReached)

            fail = true
            viewModel.refresh()
            runCurrent()
            assertEquals(2, data(viewModel).page)
            assertEquals(listOf(first, film("2")), data(viewModel).films)
            assertEquals(MainError.Request(FilmRequestFailure.NETWORK), data(viewModel).error)

            fail = false
            refreshing = true
            viewModel.refresh()
            viewModel.loadNextPage()
            runCurrent()
            assertEquals(listOf(updated), data(viewModel).films)
            assertEquals(1, data(viewModel).page)
            assertFalse(data(viewModel).endReached)
            assertEquals(setOf("1"), data(viewModel).favoriteIds)
            favorites.value = emptyList()
            runCurrent()
            assertEquals(emptySet(), data(viewModel).favoriteIds)
            assertEquals(listOf(1, 2, 1, 1), requests)
        } finally {
            viewModel.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun retriesFailedPageAndHandlesLegacyCacheWithoutTotalPages() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val first = film("1")
        val requests = mutableListOf<Int>()
        var fail = true
        val viewModel = viewModel(MutableStateFlow(emptyList())) { page ->
            requests.add(page)
            when (page) {
                1 -> FilmPage(listOf(first), null)
                2 -> if (fail) throw FilmRequestException("Offline", failure = FilmRequestFailure.NETWORK) else FilmPage(listOf(first), null)
                3 -> FilmPage(emptyList(), null)
                else -> error("Unexpected page")
            }
        }
        try {
            runCurrent()
            viewModel.loadNextPage()
            runCurrent()
            assertEquals(1, data(viewModel).page)
            assertEquals(listOf(first), data(viewModel).films)
            assertEquals(MainError.Request(FilmRequestFailure.NETWORK), data(viewModel).nextPageError)
            assertFalse(data(viewModel).loadingNextPage)

            fail = false
            viewModel.loadNextPage()
            runCurrent()
            assertEquals(2, data(viewModel).page)
            assertEquals(listOf(first), data(viewModel).films)
            assertEquals(null, data(viewModel).nextPageError)
            viewModel.loadNextPage()
            runCurrent()
            assertTrue(data(viewModel).endReached)
            viewModel.loadNextPage()
            runCurrent()
            assertEquals(listOf(1, 2, 2, 3), requests)
        } finally {
            viewModel.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    private fun film(id: String) = Film(id, "Film", emptyList(), emptyList())

    private fun data(viewModel: MainViewModel) = viewModel.state.value as MainState.Data

    private fun viewModel(favorites: MutableStateFlow<List<Film>>, get: suspend (Int) -> FilmPage) =
        MainViewModel(
            object : GetFilmsUseCase {
                override suspend fun invoke(page: Int) = get(page)
            },
            object : GetFavoritesUseCase {
                override fun invoke() = favorites
            },
        )
}
