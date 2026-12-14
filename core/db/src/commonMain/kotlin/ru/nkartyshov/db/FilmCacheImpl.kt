package ru.nkartyshov.db

import ru.nkartyshov.domain.Film
import ru.nkartyshov.domain.FilmCache

internal class FilmCacheImpl(
    private val filmDao: FilmDao,
) : FilmCache {

    override suspend fun getPage(page: Int): List<Film>? =
        filmDao.readPage(page)?.map { it.toFilm() }

    override suspend fun savePage(page: Int, films: List<Film>) {
        filmDao.savePage(page, films.map { it.toEntity(favorite = false) })
    }

    override suspend fun getFilm(id: String): Film? =
        filmDao.getFilm(id)?.toFilm()

    override suspend fun saveFilm(film: Film) {
        filmDao.saveFilm(film.toEntity(favorite = false))
    }
}
