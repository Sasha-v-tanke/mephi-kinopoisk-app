package ru.nkartyshov.network

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FilmMapperTest {

    @Test
    fun mapsListItem() {
        val film = FilmDto(
            kinopoiskId = 123,
            nameRu = "Фильм",
            nameOriginal = "Film",
            year = 2000,
            ratingKinopoisk = 8.0,
            posterUrl = "https://example.com/poster.png",
            genres = listOf(GenreDto("драма")),
            countries = listOf(CountryDto("Россия")),
        ).toFilm()

        assertEquals("123", film.id)
        assertEquals("Фильм", film.name)
        assertEquals(2000, film.year)
        assertEquals(8.0, film.ratingKinopoisk)
        assertEquals("https://example.com/poster.png", film.posterUrl)
        assertEquals(listOf("драма"), film.genres)
        assertEquals(listOf("Россия"), film.countries)
        assertNull(film.description)
    }

    @Test
    fun prefersFullDescription() {
        val film = FilmDetailDto(
            kinopoiskId = 123,
            nameOriginal = "Film",
            description = "Full description",
            shortDescription = "Short description",
        ).toFilm()

        assertEquals("123", film.id)
        assertEquals("Film", film.name)
        assertEquals("Full description", film.description)
    }

    @Test
    fun fallsBackToShortDescription() {
        val film = FilmDetailDto(
            kinopoiskId = 123,
            nameRu = " ",
            nameOriginal = "Film",
            description = " ",
            shortDescription = "Short description",
        ).toFilm()

        assertEquals("Film", film.name)
        assertEquals("Short description", film.description)
    }

    @Test
    fun handlesMissingDescription() {
        assertNull(FilmDetailDto(kinopoiskId = 123).toFilm().description)
        assertNull(FilmDetailDto(kinopoiskId = 123, shortDescription = " ").toFilm().description)
    }
}
