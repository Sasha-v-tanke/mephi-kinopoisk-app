package ru.nkartyshov.domain

data class Film(
    val id: String,
    val name: String,
    val genres: List<String>,
    val countries: List<String>
)
