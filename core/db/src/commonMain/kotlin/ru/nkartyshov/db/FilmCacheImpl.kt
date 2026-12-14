package ru.nkartyshov.db

import ru.nkartyshov.domain.Film
import ru.nkartyshov.domain.FilmCache
import ru.nkartyshov.domain.FilmPage

internal class FilmCacheImpl(
    private val filmDao: FilmDao,
) : FilmCache {

    override suspend fun getPage(page: Int): FilmPage? =
        filmDao.readPage(page)?.let { FilmPage(it.films.map { film -> film.toFilm() }, it.totalPages) }

    override suspend fun savePage(page: Int, films: FilmPage) {
        filmDao.savePage(page, films.films.map { it.toEntity(favorite = false) }, films.totalPages)
    }

    override suspend fun getFilm(id: String): Film? =
        filmDao.getFilm(id)?.toFilm()

    override suspend fun saveFilm(film: Film) {
        filmDao.saveFilm(film.toEntity(favorite = false))
    }
}
