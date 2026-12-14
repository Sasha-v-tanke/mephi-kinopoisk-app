package ru.nkartyshov.db

import ru.nkartyshov.domain.Film

internal fun Film.toEntity(favorite: Boolean): FilmEntity = FilmEntity(
    id = id,
    name = name,
    genres = genres,
    countries = countries,
    year = year,
    ratingKinopoisk = ratingKinopoisk,
    posterUrl = posterUrl,
    description = description,
    favorite = favorite,
)

internal fun FilmEntity.toFilm(): Film = Film(
    id = id,
    name = name,
    genres = genres,
    countries = countries,
    year = year,
    ratingKinopoisk = ratingKinopoisk,
    posterUrl = posterUrl,
    description = description,
)
