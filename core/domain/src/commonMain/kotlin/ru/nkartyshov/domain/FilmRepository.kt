package ru.nkartyshov.domain

interface FilmRepository {

    suspend fun getFilms(page: Int): FilmPage

    suspend fun getFilm(id: String): Film?
}
