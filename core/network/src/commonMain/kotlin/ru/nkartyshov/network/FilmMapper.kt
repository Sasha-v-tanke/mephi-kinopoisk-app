package ru.nkartyshov.network

import ru.nkartyshov.domain.Film

internal fun FilmDto.toFilm(): Film = Film(
    id = kinopoiskId.toString(),
    name = nameRu?.takeIf { it.isNotBlank() } ?: nameOriginal.orEmpty(),
    genres = genres.map { it.genre },
    countries = countries.map { it.country },
    year = year,
    ratingKinopoisk = ratingKinopoisk,
    posterUrl = posterUrl,
)

internal fun FilmDetailDto.toFilm(): Film = Film(
    id = kinopoiskId.toString(),
    name = nameRu?.takeIf { it.isNotBlank() } ?: nameOriginal.orEmpty(),
    genres = genres.map { it.genre },
    countries = countries.map { it.country },
    year = year,
    ratingKinopoisk = ratingKinopoisk,
    posterUrl = posterUrl,
    description = description?.takeIf { it.isNotBlank() }
        ?: shortDescription?.takeIf { it.isNotBlank() },
)
