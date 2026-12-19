package ru.nkartyshov.domain.use_case

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import ru.nkartyshov.domain.FavoritesRepository
import ru.nkartyshov.domain.Film
import kotlin.test.Test
import kotlin.test.assertEquals

class FavoritesUseCaseTest {

    @Test
    fun delegatesReadingAndWriting() = runTest {
        val state = MutableStateFlow<List<Film>>(emptyList())
        val repository = object : FavoritesRepository {
            override suspend fun setFavorite(film: Film, favorite: Boolean) {
                state.value = if (favorite) listOf(film) else emptyList()
            }

            override fun observeFavorites() = state

            override suspend fun getFavoritesPage(offset: Int, limit: Int) =
                state.value.drop(offset).take(limit)
        }
        val setFavorite = SetFavoriteUseCaseImpl(repository)
        val getFavorites = GetFavoritesUseCaseImpl(repository)
        val getFavoritesPage = GetFavoritesPageUseCaseImpl(repository)
        val film = Film("42", "Film", emptyList(), emptyList())

        assertEquals(emptyList(), getFavorites().first())
        setFavorite(film, true)
        assertEquals(listOf(film), getFavorites().first())
        assertEquals(listOf(film), getFavoritesPage(0, 1))
        setFavorite(film, false)
        assertEquals(emptyList(), getFavorites().first())
    }
}
