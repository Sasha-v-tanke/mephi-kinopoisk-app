package ru.nkartyshov.domain

data class FilmPage(
    val films: List<Film>,
    val totalPages: Int?,
)
