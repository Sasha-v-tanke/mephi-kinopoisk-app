package ru.nkartyshov.domain

interface FilmRemoteDataSource {

    suspend fun getFilms(page: Int): FilmPage

    suspend fun getFilm(id: String): Film?
}
