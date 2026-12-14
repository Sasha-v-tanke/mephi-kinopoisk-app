package ru.nkartyshov.main

import androidx.lifecycle.viewModelScope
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
import ru.nkartyshov.domain.use_case.GetFavoritesUseCase
import ru.nkartyshov.domain.use_case.GetFilmsUseCase
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    @Test
    fun observesFavoritesAndRefreshesCatalog() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val film = Film("1", "Film", emptyList(), emptyList())
        var films = listOf(film)
        val favorites = MutableStateFlow<List<Film>>(emptyList())
        val viewModel = MainViewModel(
            object : GetFilmsUseCase {
                override suspend fun invoke(page: Int) = films
            },
            object : GetFavoritesUseCase {
                override fun invoke() = favorites
            },
        )
        try {
            runCurrent()
            assertEquals(MainState.Data(listOf(film)), viewModel.state.value)
            favorites.value = listOf(film)
            runCurrent()
            assertEquals(MainState.Data(listOf(film), setOf("1")), viewModel.state.value)
            films = listOf(film.copy(name = "Updated"))
            viewModel.refresh()
            runCurrent()
            assertEquals(MainState.Data(films, setOf("1")), viewModel.state.value)
            favorites.value = emptyList()
            runCurrent()
            assertEquals(MainState.Data(films), viewModel.state.value)
        } finally {
            viewModel.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }
}
