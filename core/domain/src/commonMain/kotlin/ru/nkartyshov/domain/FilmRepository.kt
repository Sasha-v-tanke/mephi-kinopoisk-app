package ru.nkartyshov.domain

interface FilmRepository {

    fun loadFilms(): List<Film>

    fun getFilm(id: String): Film?
}