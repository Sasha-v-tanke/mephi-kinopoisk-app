package ru.nkartyshov.domain

interface FilmRemoteDataSource {

    suspend fun getFilms(page: Int): List<Film>

    suspend fun getFilm(id: String): Film?
}
