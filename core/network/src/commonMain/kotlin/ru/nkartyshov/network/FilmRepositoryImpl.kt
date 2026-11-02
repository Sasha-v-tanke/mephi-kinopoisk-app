package ru.nkartyshov.network

import ru.nkartyshov.domain.Film
import ru.nkartyshov.domain.FilmRepository

internal class FilmRepositoryImpl(
    private val kinopoiskApi: KinopoiskApi
) : FilmRepository {

    override suspend fun getFilms(page: Int): List<Film> {
        val response = kinopoiskApi.getFilms(page)

        return response.items.map {
            Film(
                id = it.kinopoiskId,
                name = it.nameRu ?: it.nameOriginal.orEmpty(),
                genres = it.genres.map { v -> v.genre },
                countries = it.countries.map { v -> v.country },
                year = it.year,
                ratingKinopoisk = it.ratingKinopoisk,
                posterUrl = it.posterUrl,
            )
        }
    }

    override suspend fun getFilm(id: String): Film? {
        TODO("Not yet implemented")
    }

}