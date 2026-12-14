package ru.nkartyshov.network

import kotlinx.serialization.Serializable

@Serializable
data class FilmSearchResponseDto(
    val total: Int,
    val totalPages: Int,
    val items: List<FilmDto> = emptyList(),
)

@Serializable
data class FilmDto(
    val kinopoiskId: Int,
    val nameRu: String? = null,
    val nameOriginal: String? = null,
    val year: Int? = null,
    val ratingKinopoisk: Double? = null,
    val posterUrl: String? = null,
    val genres: List<GenreDto> = emptyList(),
    val countries: List<CountryDto> = emptyList(),
)

@Serializable
data class FilmDetailDto(
    val kinopoiskId: Int,
    val nameRu: String? = null,
    val nameOriginal: String? = null,
    val year: Int? = null,
    val ratingKinopoisk: Double? = null,
    val posterUrl: String? = null,
    val description: String? = null,
    val shortDescription: String? = null,
    val genres: List<GenreDto> = emptyList(),
    val countries: List<CountryDto> = emptyList(),
)

@Serializable
data class GenreDto(
    val genre: String,
)

@Serializable
data class CountryDto(
    val country: String,
)
