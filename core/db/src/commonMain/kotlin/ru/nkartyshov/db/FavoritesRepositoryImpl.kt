package ru.nkartyshov.db

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import ru.nkartyshov.domain.FavoritesRepository
import ru.nkartyshov.domain.Film

internal class FavoritesRepositoryImpl(
    private val filmDao: FilmDao,
) : FavoritesRepository {

    override suspend fun setFavorite(film: Film, favorite: Boolean) {
        if (favorite) {
            filmDao.upsert(film.toEntity(favorite = true))
        } else {
            filmDao.setFavorite(film.id, favorite = false)
        }
    }

    override fun observeFavorites(): Flow<List<Film>> =
        filmDao.observeFavorites()
            .map { films -> films.map { it.toFilm() } }
            .distinctUntilChanged()
}
