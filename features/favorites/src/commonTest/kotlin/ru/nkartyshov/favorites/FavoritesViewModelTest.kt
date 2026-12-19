package ru.nkartyshov.favorites

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import ru.nkartyshov.domain.Film
import ru.nkartyshov.domain.use_case.GetFavoritesPageUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesViewModelTest {
    @Test
    fun loadsOnlyRequestedPagesAndStopsAtEnd() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val films = (1..23).map { Film(it.toString(), "Film $it", emptyList(), emptyList()) }
        val requests = mutableListOf<Pair<Int, Int>>()
        val viewModel = FavoritesViewModel(object : GetFavoritesPageUseCase {
            override suspend fun invoke(offset: Int, limit: Int): List<Film> {
                requests += offset to limit
                return films.drop(offset).take(limit)
            }
        })
        try {
            runCurrent()
            assertEquals(films.take(20), (viewModel.state.value as FavoritesState.Data).films)
            viewModel.loadNextPage()
            runCurrent()
            val state = viewModel.state.value as FavoritesState.Data
            assertEquals(films, state.films)
            assertTrue(state.endReached)
            viewModel.loadNextPage()
            runCurrent()
            assertEquals(listOf(0 to 20, 20 to 20), requests)
        } finally {
            viewModel.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }
}
