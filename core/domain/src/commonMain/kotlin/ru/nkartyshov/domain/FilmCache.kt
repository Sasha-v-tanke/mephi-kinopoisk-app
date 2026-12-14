package ru.nkartyshov.domain

interface FilmCache {

    suspend fun getPage(page: Int): List<Film>?

    suspend fun savePage(page: Int, films: List<Film>)

    suspend fun getFilm(id: String): Film?

    suspend fun saveFilm(film: Film)
}
