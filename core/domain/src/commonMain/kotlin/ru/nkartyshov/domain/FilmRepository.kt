package ru.nkartyshov.domain

interface FilmRepository {

    suspend fun getFilms(page: Int): List<Film>

    suspend fun getFilm(id: String): Film?
}
