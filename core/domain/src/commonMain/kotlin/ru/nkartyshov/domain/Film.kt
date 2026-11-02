package ru.nkartyshov.domain

data class Film(
    val id: Int,
    val name: String,
    val year: Int?,
    val ratingKinopoisk: Double?,
    val posterUrl: String?,
    val genres: List<String>,
    val countries: List<String>
)
