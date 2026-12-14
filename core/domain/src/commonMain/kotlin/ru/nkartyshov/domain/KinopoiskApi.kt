package ru.nkartyshov.domain

interface KinopoiskApi {

    fun loadFilms(): List<Film>

    fun getFilm(id: String): Film?
}