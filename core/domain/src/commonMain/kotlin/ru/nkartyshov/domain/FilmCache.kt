package ru.nkartyshov.domain

interface FilmCache {

    suspend fun getPage(page: Int): FilmPage?

    suspend fun savePage(page: Int, films: FilmPage)

    suspend fun getFilm(id: String): Film?

    suspend fun saveFilm(film: Film)
}
