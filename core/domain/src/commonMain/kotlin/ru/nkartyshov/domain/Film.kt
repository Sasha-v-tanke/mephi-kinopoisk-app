package ru.nkartyshov.domain

data class Film(
    val id: String,
    val name: String,
    val genres: List<String>,
    val countries: List<String>,
    val year: Int? = null,
    val ratingKinopoisk: Double? = null,
    val posterUrl: String? = null,
    val description: String? = null,
)
